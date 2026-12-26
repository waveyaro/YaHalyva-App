#!/usr/bin/env node
"use strict";

const crypto = require("crypto");
const fs = require("fs");
const path = require("path");

const OUT_DIR = path.resolve(process.argv[2] || "_site");
const ASSETS_DIR = path.join(OUT_DIR, "assets");
const MAX_IMAGE_BYTES = 2 * 1024 * 1024;
const MAX_LIVE_DEALS = 16;

function decodeHtml(str) {
  if (!str) return "";
  return String(str)
    .replace(/<[^>]+>/g, " ")
    .replace(/&nbsp;/gi, " ")
    .replace(/&amp;/gi, "&")
    .replace(/&quot;/gi, '"')
    .replace(/&#039;|&apos;|&rsquo;|&lsquo;/gi, "'")
    .replace(/&ldquo;|&rdquo;/gi, '"')
    .replace(/&lt;/gi, "<")
    .replace(/&gt;/gi, ">")
    .replace(/&laquo;/gi, "«")
    .replace(/&raquo;/gi, "»")
    .replace(/&mdash;/gi, "—")
    .replace(/&ndash;/gi, "–")
    .replace(/&hellip;/gi, "...")
    .replace(/&#x([0-9a-f]+);/gi, (_, hex) => {
      const code = parseInt(hex, 16);
      return Number.isFinite(code) ? String.fromCodePoint(code) : "";
    })
    .replace(/&#(\d+);/g, (_, num) => {
      const code = Number(num);
      return Number.isFinite(code) ? String.fromCodePoint(code) : "";
    })
    .replace(/\[\s*\.\.\.\s*\]|\[\s*…\s*\]/g, "...")
    .replace(/\s+/g, " ")
    .trim();
}

function scrubThirdPartyBrand(text) {
  return String(text || "")
    .replace(/https?:\/\/(?:www\.)?promoter\.in\.ua[^\s]*/gi, "YaHalyava")
    .replace(/promoter\.in\.ua/gi, "YaHalyava")
    .replace(/\bpromoter\b/gi, "YaHalyava")
    .replace(/yarprint\.pp\.ua/gi, "YaHalyava")
    .trim();
}

function detectCategory(signal) {
  const s = String(signal || "").toLowerCase();
  if (/промокод|купон|знижк|кешбек|cashback|gutschein|promo|sale|-\d+%|%\s*зниж/.test(s)) {
    return "GUTSCHEINE";
  }
  if (/розіграш|конкурс|вигра|приз|дару|giveaway|gewinnspiel|сертифікат/.test(s)) {
    return "GEWINNSPIELE";
  }
  if (/тест|огляд|produkttest|тестуван/.test(s)) {
    return "PRODUKTTESTS";
  }
  return "GRATISPROBEN";
}

function detectBadge(signal, idx) {
  const s = String(signal || "").toLowerCase();
  if (/безкоштовно|задарма|на шару|0\s*грн|gratis|free/.test(s)) return "GRATIS";
  if (/розіграш|вигра|супер|мега|приз/.test(s)) return "HOT";
  if (idx < 2) return "NEU";
  return "TOP";
}

function extractPromoCode(text) {
  const m = String(text || "").match(/(?:промокод|promo\s*code|код|gutscheincode|kupon)[:\s—-]+([A-Z0-9_-]{4,18})/i);
  if (m && m[1]) {
    const candidate = m[1].toUpperCase();
    if (!/^(HTTP|HTTPS|HTML|PROMO|CODE|FREE)$/.test(candidate)) return candidate;
  }
  return "";
}

function safeHttpUrl(raw, fallback) {
  const clean = String(raw || "").replace(/\\\//g, "/").trim();
  if (!/^https?:\/\//i.test(clean)) return fallback || "";
  return clean;
}

function normalizeRemoteImg(url) {
  const clean = safeHttpUrl(url, "");
  if (!clean) return "";
  if (/^http:\/\/(?:www\.)?promoter\.in\.ua/i.test(clean)) {
    return "https://" + clean.slice(7);
  }
  return clean;
}

function firstImageFromHtml(html) {
  const m = String(html || "").match(/<img[^>]+(?:data-lazy-src|data-src|data-original|src)=["']([^"']+)["']/i);
  return m && m[1] ? normalizeRemoteImg(m[1]) : "";
}

async function fetchWithTimeout(url, opts, timeoutMs) {
  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), timeoutMs || 10000);
  try {
    return await fetch(url, Object.assign({}, opts, {
      signal: ctrl.signal,
      headers: Object.assign({
        "User-Agent": "Mozilla/5.0 (compatible; YaHalyavaBot/2.1; +https://yahalyva.pp.ua)",
        Accept: "application/json, application/rss+xml, application/xml, text/html;q=0.9"
      }, (opts && opts.headers) || {})
    }));
  } finally {
    clearTimeout(timer);
  }
}

function extFromContentType(ct, url) {
  const low = String(ct || "").toLowerCase();
  if (low.includes("image/webp")) return ".webp";
  if (low.includes("image/png")) return ".png";
  if (low.includes("image/gif")) return ".gif";
  if (low.includes("image/jpeg") || low.includes("image/jpg")) return ".jpg";
  const u = String(url || "").toLowerCase().split("?")[0];
  if (u.endsWith(".webp")) return ".webp";
  if (u.endsWith(".png")) return ".png";
  if (u.endsWith(".gif")) return ".gif";
  return ".jpg";
}

async function downloadDealImage(imageUrl, syncKey, fallbackAsset) {
  const clean = normalizeRemoteImg(imageUrl);
  if (!clean) return fallbackAsset;
  try {
    const headers = { Accept: "image/avif,image/webp,image/png,image/jpeg,*/*;q=0.8" };
    if (clean.toLowerCase().includes("promoter.in.ua")) {
      headers.Referer = "https://promoter.in.ua/";
    }
    const res = await fetchWithTimeout(clean, { headers }, 8000);
    if (!res.ok) return clean;
    const ct = res.headers.get("content-type") || "";
    if (!ct.toLowerCase().startsWith("image/")) return fallbackAsset;
    const ab = await res.arrayBuffer();
    if (!ab || ab.byteLength === 0 || ab.byteLength > MAX_IMAGE_BYTES) return clean;
    const ext = extFromContentType(ct, clean);
    const hash = crypto.createHash("sha256").update(syncKey).digest("hex").slice(0, 12);
    const fileName = `live_${hash}${ext}`;
    fs.mkdirSync(ASSETS_DIR, { recursive: true });
    fs.writeFileSync(path.join(ASSETS_DIR, fileName), Buffer.from(ab));
    return `assets/${fileName}`;
  } catch (_) {
    return fallbackAsset;
  }
}

async function fetchPromoterWpJson() {
  const res = await fetchWithTimeout(`https://promoter.in.ua/wp-json/wp/v2/posts?per_page=${MAX_LIVE_DEALS}&_embed`, {}, 10000);
  if (!res.ok) throw new Error(`WP JSON HTTP ${res.status}`);
  const arr = await res.json();
  if (!Array.isArray(arr) || arr.length === 0) return [];
  const deals = [];
  for (let idx = 0; idx < arr.length; idx++) {
    const item = arr[idx];
    const titleRaw = scrubThirdPartyBrand(decodeHtml(item && item.title && item.title.rendered));
    if (!titleRaw) continue;
    const excerptRaw = scrubThirdPartyBrand(decodeHtml(item && item.excerpt && item.excerpt.rendered));
    const contentRaw = scrubThirdPartyBrand(decodeHtml(item && item.content && item.content.rendered));
    let rawImage = "";
    try {
      const media = item && item._embedded && item._embedded["wp:featuredmedia"];
      if (Array.isArray(media) && media[0] && media[0].source_url) rawImage = media[0].source_url;
    } catch (_) {}
    if (!rawImage && item && item.yoast_head_json && Array.isArray(item.yoast_head_json.og_image) && item.yoast_head_json.og_image[0]) {
      rawImage = item.yoast_head_json.og_image[0].url || "";
    }
    if (!rawImage) {
      rawImage = firstImageFromHtml(item && item.content && item.content.rendered) || firstImageFromHtml(item && item.excerpt && item.excerpt.rendered);
    }
    const signal = `${titleRaw} ${excerptRaw} ${contentRaw}`;
    const link = safeHttpUrl(item && item.link, "https://promoter.in.ua");
    const syncKey = "sponsored_ua_live_" + crypto.createHash("sha256").update(link || titleRaw).digest("hex").slice(0, 12);
    const fallbackAsset = idx % 2 === 0
      ? "assets/img_deal_samples_1796315687202.jpg"
      : "assets/img_deal_prizes_1796315688180.jpg";
    const imageUri = await downloadDealImage(rawImage, syncKey, fallbackAsset);
    deals.push({
      syncKey,
      title: titleRaw,
      summary: excerptRaw || contentRaw.slice(0, 160) || "Свіжа партнерська пропозиція UA на YaHalyava!",
      description: contentRaw || excerptRaw || titleRaw,
      category: detectCategory(signal),
      badge: detectBadge(signal, idx),
      brandName: "YaHalyava • Шара UA",
      promoCode: extractPromoCode(`${titleRaw}\n${contentRaw}`),
      targetUrl: link,
      previousTargetUrl: "",
      isLinkApproved: false,
      imageUri,
      expiresAtLabel: "Актуально зараз",
      isFeatured: idx < 3,
      isPublished: true
    });
  }
  return deals;
}

async function fetchPromoterRss() {
  const res = await fetchWithTimeout("https://promoter.in.ua/feed/", {}, 10000);
  if (!res.ok) throw new Error(`RSS HTTP ${res.status}`);
  const xml = await res.text();
  const items = [];
  const itemMatches = xml.match(/<item\b[\s\S]*?<\/item>/gi) || [];
  const limit = Math.min(MAX_LIVE_DEALS, itemMatches.length);
  for (let idx = 0; idx < limit; idx++) {
    const block = itemMatches[idx];
    const getTag = (tag) => {
      const m = block.match(new RegExp(`<${tag}[^>]*>([\\s\\S]*?)<\\/${tag}>`, "i"));
      return m ? m[1].replace(/<!\[CDATA\[|\]\]>/g, "") : "";
    };
    const titleRaw = scrubThirdPartyBrand(decodeHtml(getTag("title")));
    if (!titleRaw) continue;
    const link = safeHttpUrl(decodeHtml(getTag("link")), "https://promoter.in.ua");
    const descHtml = getTag("content:encoded") || getTag("description");
    const summaryRaw = scrubThirdPartyBrand(decodeHtml(getTag("description")));
    const bodyRaw = scrubThirdPartyBrand(decodeHtml(descHtml));
    const encMatch = block.match(/<(?:enclosure|media:content|media:thumbnail)[^>]+url=["']([^"']+)["']/i);
    const rawImage = normalizeRemoteImg(encMatch && encMatch[1]) || firstImageFromHtml(descHtml);
    const signal = `${titleRaw} ${summaryRaw} ${bodyRaw}`;
    const syncKey = "sponsored_ua_live_" + crypto.createHash("sha256").update(link || titleRaw).digest("hex").slice(0, 12);
    const fallbackAsset = idx % 2 === 0
      ? "assets/img_deal_samples_1796315687202.jpg"
      : "assets/img_deal_prizes_1796315688180.jpg";
    const imageUri = await downloadDealImage(rawImage, syncKey, fallbackAsset);
    items.push({
      syncKey,
      title: titleRaw,
      summary: summaryRaw || bodyRaw.slice(0, 160),
      description: bodyRaw || summaryRaw || titleRaw,
      category: detectCategory(signal),
      badge: detectBadge(signal, idx),
      brandName: "YaHalyava • Шара UA",
      promoCode: extractPromoCode(`${titleRaw}\n${bodyRaw}`),
      targetUrl: link,
      previousTargetUrl: "",
      isLinkApproved: false,
      imageUri,
      expiresAtLabel: "Актуально зараз",
      isFeatured: idx < 3,
      isPublished: true
    });
  }
  return items;
}

function readLocalPortalFeed() {
  const candidates = [
    path.join(OUT_DIR, "portal-feed.json"),
    path.resolve("portal-feed.json")
  ];
  for (const p of candidates) {
    try {
      if (fs.existsSync(p)) {
        const parsed = JSON.parse(fs.readFileSync(p, "utf8"));
        if (parsed && typeof parsed === "object") return parsed;
      }
    } catch (_) {}
  }
  return null;
}

async function fetchYarPrintHighlight() {
  let desc = "Футболки, худі, світшоти, чашки, кепки та еко-шопери з унікальними принтами. Власний дизайн або патріотичні колекції на будь-який смак.";
  try {
    const res = await fetchWithTimeout("https://yarprint.pp.ua/?lang=uk", {}, 5000);
    if (res.ok) {
      const html = await res.text();
      const m = html.match(/<meta[^>]+name=["']description["'][^>]+content=["']([^"']+)["']/i);
      if (m && m[1]) {
        const cleaned = scrubThirdPartyBrand(decodeHtml(m[1]));
        if (cleaned.length >= 24) desc = cleaned;
      }
    }
  } catch (_) {}
  return {
    syncKey: "gh_deal_yarprint_live",
    title: "YarPrint & YaHalyava: Стильний друк і бонуси на кожен день",
    summary: "Офіційний партнер: ексклюзивні принти, подарунки та промокод YARSTYLE.",
    description: `${desc}\n\n1. Перейди на сайт партнера.\n2. Обери принт та стиль.\n3. Використай промокод YARSTYLE у кошику!`,
    category: "GUTSCHEINE",
    badge: "TOP",
    brandName: "YarPrint Studio UA",
    promoCode: "YARSTYLE",
    targetUrl: "https://yarprint.pp.ua/?lang=uk",
    previousTargetUrl: "",
    isLinkApproved: true,
    imageUri: "assets/img_hero_promo_1796315687994.jpg",
    expiresAtLabel: "Постійна пропозиція",
    isFeatured: true,
    isPublished: true
  };
}

const MAX_HUMANITARIAN_NEWS = 14;
const TO4KA_NOVYNY_RSS = "https://to4ka.fun/feed/";
const TO4KA_HEADERS = {
  "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
  Accept: "application/json, application/rss+xml, application/xml, text/html;q=0.9",
  "Accept-Language": "uk-UA,uk;q=0.9,en;q=0.8"
};

function cleanTo4kaText(text) {
  return decodeHtml(text)
    .replace(/https?:\/\/(?:www\.)?to4ka\.fun[^\s]*/gi, "")
    .replace(/\bto4ka\.fun\b/gi, "")
    .replace(/\bto4ka\b/gi, "")
    .replace(/Читати далі\s*»?/gi, "")
    .replace(/The post .*? appeared first on .*?\.?$/i, "")
    .replace(/\s+/g, " ")
    .trim();
}

async function fetchTo4kaWpJson() {
  let categoryId = "449";
  try {
    const catRes = await fetchWithTimeout("https://to4ka.fun/wp-json/wp/v2/categories?slug=novyny", { headers: TO4KA_HEADERS }, 10000);
    if (catRes.ok) {
      const cats = await catRes.json();
      if (Array.isArray(cats) && cats[0] && cats[0].id) {
        categoryId = String(cats[0].id);
      }
    }
  } catch (_) {}

  let arr = null;
  const urls = [
    `https://to4ka.fun/wp-json/wp/v2/posts?categories=${encodeURIComponent(categoryId)}&per_page=${MAX_HUMANITARIAN_NEWS}&_embed`,
    `https://to4ka.fun/wp-json/wp/v2/posts?categories=${encodeURIComponent(categoryId)}&per_page=${MAX_HUMANITARIAN_NEWS}`,
    `https://to4ka.fun/wp-json/wp/v2/posts?per_page=${MAX_HUMANITARIAN_NEWS}`
  ];
  let lastErr = null;
  for (const postsUrl of urls) {
    try {
      const res = await fetchWithTimeout(postsUrl, { headers: TO4KA_HEADERS }, 15000);
      if (!res.ok) { lastErr = new Error(`to4ka WP JSON HTTP ${res.status}`); continue; }
      const parsed = await res.json();
      if (Array.isArray(parsed) && parsed.length > 0) {
        arr = parsed;
        break;
      }
    } catch (e) {
      lastErr = e;
    }
  }
  if (!arr || arr.length === 0) {
    if (lastErr) throw lastErr;
    return [];
  }

  const items = [];
  for (let idx = 0; idx < arr.length; idx++) {
    const item = arr[idx];
    const titleRaw = cleanTo4kaText(item && item.title && item.title.rendered);
    if (!titleRaw) continue;
    const excerptRaw = cleanTo4kaText(item && item.excerpt && item.excerpt.rendered);
    const contentRaw = cleanTo4kaText(item && item.content && item.content.rendered);
    let rawImage = "";
    try {
      const media = item && item._embedded && item._embedded["wp:featuredmedia"];
      if (Array.isArray(media) && media[0] && media[0].source_url) rawImage = media[0].source_url;
    } catch (_) {}
    if (!rawImage && item && item.yoast_head_json && Array.isArray(item.yoast_head_json.og_image) && item.yoast_head_json.og_image[0]) {
      rawImage = item.yoast_head_json.og_image[0].url || "";
    }
    if (!rawImage) {
      rawImage = firstImageFromHtml(item && item.content && item.content.rendered) || firstImageFromHtml(item && item.excerpt && item.excerpt.rendered);
    }
    const link = safeHttpUrl(item && item.link, "https://to4ka.fun/category/novyny/");
    const syncKey = "aid_news_" + crypto.createHash("sha256").update(link || titleRaw).digest("hex").slice(0, 12);
    const imageUri = await downloadDealImage(rawImage, syncKey, "assets/img_deal_samples_1796315687202.jpg");
    const createdAt = Date.parse(item && item.date_gmt ? `${item.date_gmt}Z` : (item && item.date ? item.date : "")) || (Date.now() - idx * 1000);
    items.push({
      syncKey,
      title: titleRaw,
      summary: excerptRaw || contentRaw.slice(0, 180) || "Новина про гуманітарну допомогу — очікує перевірки адміном.",
      description: contentRaw || excerptRaw || titleRaw,
      category: "HUMANITARIAN",
      badge: idx < 2 ? "NEU" : "TOP",
      brandName: "YaHalyava • Допомога",
      promoCode: "",
      targetUrl: link,
      previousTargetUrl: "",
      isLinkApproved: false,
      imageUri,
      expiresAtLabel: "На перевірці",
      isFeatured: false,
      isPublished: true,
      createdAt
    });
  }
  return items;
}

async function fetchTo4kaRss() {
  const res = await fetchWithTimeout(TO4KA_NOVYNY_RSS, { headers: TO4KA_HEADERS }, 15000);
  if (!res.ok) throw new Error(`to4ka RSS HTTP ${res.status}`);
  const xml = await res.text();
  if (!/<item\b/i.test(xml)) throw new Error("to4ka RSS returned non-XML body");
  const itemMatches = xml.match(/<item\b[\s\S]*?<\/item>/gi) || [];
  const limit = Math.min(MAX_HUMANITARIAN_NEWS, itemMatches.length);
  const items = [];
  for (let idx = 0; idx < limit; idx++) {
    const block = itemMatches[idx];
    const getTag = (tag) => {
      const m = block.match(new RegExp(`<${tag}[^>]*>([\\s\\S]*?)<\\/${tag}>`, "i"));
      return m ? m[1].replace(/<!\[CDATA\[|\]\]>/g, "") : "";
    };
    const titleRaw = cleanTo4kaText(getTag("title"));
    if (!titleRaw) continue;
    const link = safeHttpUrl(decodeHtml(getTag("link")), "https://to4ka.fun/category/novyny/");
    const descHtml = getTag("content:encoded") || getTag("description");
    const summaryRaw = cleanTo4kaText(getTag("description"));
    const bodyRaw = cleanTo4kaText(descHtml);
    const encMatch = block.match(/<(?:enclosure|media:content|media:thumbnail)[^>]+url=["']([^"']+)["']/i);
    const rawImage = normalizeRemoteImg(encMatch && encMatch[1]) || firstImageFromHtml(descHtml);
    const syncKey = "aid_news_" + crypto.createHash("sha256").update(link || titleRaw).digest("hex").slice(0, 12);
    const imageUri = await downloadDealImage(rawImage, syncKey, "assets/img_deal_samples_1796315687202.jpg");
    const createdAt = Date.parse(decodeHtml(getTag("pubDate"))) || (Date.now() - idx * 1000);
    items.push({
      syncKey,
      title: titleRaw,
      summary: summaryRaw || bodyRaw.slice(0, 180) || "Новина про гуманітарну допомогу — очікує перевірки адміном.",
      description: bodyRaw || summaryRaw || titleRaw,
      category: "HUMANITARIAN",
      badge: idx < 2 ? "NEU" : "TOP",
      brandName: "YaHalyava • Допомога",
      promoCode: "",
      targetUrl: link,
      previousTargetUrl: "",
      isLinkApproved: false,
      imageUri,
      expiresAtLabel: "На перевірці",
      isFeatured: false,
      isPublished: true,
      createdAt
    });
  }
  return items;
}

async function main() {
  let promoterDeals = [];
  let sourceUsed = "NONE";
  try {
    promoterDeals = await fetchPromoterWpJson();
    if (promoterDeals.length > 0) sourceUsed = "PROMOTER_WP";
  } catch (err) {
    console.warn("WP JSON sync failed:", err && err.message ? err.message : err);
  }
  if (promoterDeals.length === 0) {
    try {
      promoterDeals = await fetchPromoterRss();
      if (promoterDeals.length > 0) sourceUsed = "PROMOTER_RSS";
    } catch (err) {
      console.warn("RSS sync failed:", err && err.message ? err.message : err);
    }
  }

  let aidItems = [];
  let aidSourceUsed = "NONE";
  try {
    aidItems = await fetchTo4kaWpJson();
    if (aidItems.length > 0) aidSourceUsed = "TO4KA_WP";
  } catch (err) {
    console.warn("to4ka WP JSON sync failed:", err && err.message ? err.message : err);
  }
  if (aidItems.length === 0) {
    try {
      aidItems = await fetchTo4kaRss();
      if (aidItems.length > 0) aidSourceUsed = "TO4KA_RSS";
    } catch (err) {
      console.warn("to4ka RSS sync failed:", err && err.message ? err.message : err);
    }
  }
  if (aidItems.length === 0) {
    try {
      const prevRes = await fetchWithTimeout("https://yahalyva.pp.ua/live-deals.json", {}, 8000);
      if (prevRes.ok) {
        const prev = await prevRes.json();
        const prevAid = Array.isArray(prev && prev.deals)
          ? prev.deals.filter((d) => d && (d.category === "HUMANITARIAN" || String(d.syncKey || "").startsWith("aid_news_")))
          : [];
        if (prevAid.length > 0) {
          aidItems = prevAid;
          aidSourceUsed = "PREVIOUS_CACHE";
        }
      }
    } catch (_) {}
  }

  const baseFeed = readLocalPortalFeed() || {};
  const yarPrintDeal = await fetchYarPrintHighlight();
  const combined = [];
  const seen = new Set();
  const normUrl = (u) => String(u || "").trim().replace(/\/+$/, "").toLowerCase();
  const replacedUrls = new Set();
  const pushUnique = (deal, isFromBase) => {
    if (!deal || !deal.title) return;
    const key = deal.syncKey || deal.title;
    if (seen.has(key)) return;
    if (!isFromBase) {
      const targetNorm = normUrl(deal.targetUrl);
      if (targetNorm && replacedUrls.has(targetNorm)) return;
    }
    seen.add(key);
    if (isFromBase) {
      const prevNorm = normUrl(deal.previousTargetUrl);
      const targetNorm = normUrl(deal.targetUrl);
      if (prevNorm) replacedUrls.add(prevNorm);
      if (targetNorm) replacedUrls.add(targetNorm);
    }
    combined.push(deal);
  };

  if (Array.isArray(baseFeed.deals)) baseFeed.deals.forEach((d) => pushUnique(d, true));
  pushUnique(yarPrintDeal, true);
  promoterDeals.forEach((d) => pushUnique(d, false));
  aidItems.forEach((d) => pushUnique(d, false));

  const payload = {
    ok: true,
    sourceUsed,
    aidSourceUsed,
    feedVersion: baseFeed.feedVersion || 2,
    updatedAt: new Date().toISOString(),
    announcement: baseFeed.announcement || null,
    deals: combined,
    ads: Array.isArray(baseFeed.ads) ? baseFeed.ads : [],
    giveaways: Array.isArray(baseFeed.giveaways) ? baseFeed.giveaways : [],
    menuItems: Array.isArray(baseFeed.menuItems) ? baseFeed.menuItems : [],
    socialChannels: Array.isArray(baseFeed.socialChannels) ? baseFeed.socialChannels : [],
    categoryButtons: Array.isArray(baseFeed.categoryButtons) ? baseFeed.categoryButtons : [],
    pricingPlans: Array.isArray(baseFeed.pricingPlans) ? baseFeed.pricingPlans : [],
    holidays: Array.isArray(baseFeed.holidays) ? baseFeed.holidays : []
  };

  fs.mkdirSync(OUT_DIR, { recursive: true });
  const outPath = path.join(OUT_DIR, "live-deals.json");
  fs.writeFileSync(outPath, JSON.stringify(payload, null, 2), "utf8");
  console.log(`Synced ${combined.length} deals (source=${sourceUsed}, promoter=${promoterDeals.length}, aidSource=${aidSourceUsed}, aid=${aidItems.length}) -> ${outPath}`);
}

main().catch((err) => {
  console.error("Fatal sync error:", err);
  process.exitCode = 0;
});
