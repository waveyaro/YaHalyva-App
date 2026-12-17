const crypto = require("crypto");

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
  const s = signal.toLowerCase();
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
  const s = signal.toLowerCase();
  if (/безкоштовно|задарма|на шару|0\s*грн|gratis|free/.test(s)) return "GRATIS";
  if (/розіграш|вигра|супер|мега|приз/.test(s)) return "HOT";
  if (idx < 2) return "NEU";
  return "TOP";
}

function extractPromoCode(text) {
  const explicitMatch = String(text || "").match(/(?:промокод|promo\s*code|код|gutscheincode|kupon)[:\s—-]+([A-Z0-9_-]{4,18})/i);
  if (explicitMatch && explicitMatch[1]) {
    const candidate = explicitMatch[1].toUpperCase();
    if (!/^(HTTP|HTTPS|HTML|PROMO|CODE|FREE)$/.test(candidate)) {
      return candidate;
    }
  }
  return "";
}

function safeHttpUrl(raw, fallback = "") {
  const clean = String(raw || "").replace(/\\\//g, "/").trim();
  if (!/^https?:\/\//i.test(clean)) return fallback;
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

async function fetchWithTimeout(url, opts = {}, timeoutMs = 6000) {
  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), timeoutMs);
  try {
    const res = await fetch(url, {
      ...opts,
      signal: ctrl.signal,
      headers: {
        "User-Agent": "Mozilla/5.0 (compatible; YaHalyavaBot/2.0; +https://yahalyva.pp.ua)",
        Accept: "application/json, application/rss+xml, application/xml, text/html;q=0.9",
        ...(opts.headers || {})
      }
    });
    return res;
  } finally {
    clearTimeout(timer);
  }
}

async function fetchPromoterWpJson() {
  const res = await fetchWithTimeout("https://promoter.in.ua/wp-json/wp/v2/posts?per_page=12&_embed");
  if (!res.ok) throw new Error(`WP JSON HTTP ${res.status}`);
  const arr = await res.json();
  if (!Array.isArray(arr) || arr.length === 0) return [];
  return arr.map((item, idx) => {
    const titleRaw = scrubThirdPartyBrand(decodeHtml(item?.title?.rendered || ""));
    const excerptRaw = scrubThirdPartyBrand(decodeHtml(item?.excerpt?.rendered || ""));
    const contentRaw = scrubThirdPartyBrand(decodeHtml(item?.content?.rendered || ""));
    let imageUrl = "";
    try {
      const media = item?._embedded?.["wp:featuredmedia"];
      if (Array.isArray(media) && media[0]?.source_url) {
        imageUrl = media[0].source_url;
      }
    } catch (_) {}
    if (!imageUrl) {
      imageUrl = item?.yoast_head_json?.og_image?.[0]?.url || "";
    }
    if (!imageUrl) {
      imageUrl = firstImageFromHtml(item?.content?.rendered || "") || firstImageFromHtml(item?.excerpt?.rendered || "");
    }
    imageUrl = normalizeRemoteImg(imageUrl);
    const signal = `${titleRaw} ${excerptRaw} ${contentRaw}`;
    const category = detectCategory(signal);
    const badge = detectBadge(signal, idx);
    const promoCode = extractPromoCode(`${titleRaw}\n${contentRaw}`);
    const link = safeHttpUrl(item?.link, "https://promoter.in.ua");
    const syncKey = "sponsored_ua_live_" + crypto.createHash("sha256").update(link || titleRaw).digest("hex").slice(0, 12);

    return {
      syncKey,
      title: titleRaw,
      summary: excerptRaw || contentRaw.slice(0, 160) || "Свіжа партнерська пропозиція UA на YaHalyava!",
      description: contentRaw || excerptRaw || titleRaw,
      category,
      badge,
      brandName: "YaHalyava • Шара UA",
      promoCode,
      targetUrl: link,
      imageUri: imageUrl || (idx % 2 === 0 ? "assets/img_deal_samples_1796315687202.jpg" : "assets/img_deal_prizes_1796315688180.jpg"),
      expiresAtLabel: "Актуально зараз",
      isFeatured: idx < 3,
      isPublished: true
    };
  }).filter((d) => d.title);
}

async function fetchPromoterRss() {
  const res = await fetchWithTimeout("https://promoter.in.ua/feed/");
  if (!res.ok) throw new Error(`RSS HTTP ${res.status}`);
  const xml = await res.text();
  const items = [];
  const itemMatches = xml.match(/<item\b[\s\S]*?<\/item>/gi) || [];
  for (let idx = 0; idx < Math.min(12, itemMatches.length); idx++) {
    const block = itemMatches[idx];
    const getTag = (tag) => {
      const m = block.match(new RegExp(`<${tag}[^>]*>([\\s\\S]*?)<\\/${tag}>`, "i"));
      return m ? m[1].replace(/<!\[CDATA\[|\]\]>/g, "") : "";
    };
    const titleRaw = scrubThirdPartyBrand(decodeHtml(getTag("title")));
    const link = safeHttpUrl(decodeHtml(getTag("link")), "https://promoter.in.ua");
    const descHtml = getTag("content:encoded") || getTag("description");
    const summaryRaw = scrubThirdPartyBrand(decodeHtml(getTag("description")));
    const bodyRaw = scrubThirdPartyBrand(decodeHtml(descHtml));
    const encMatch = block.match(/<(?:enclosure|media:content|media:thumbnail)[^>]+url=["']([^"']+)["']/i);
    const imageUrl = normalizeRemoteImg(encMatch && encMatch[1]) || firstImageFromHtml(descHtml);
    if (!titleRaw) continue;
    const signal = `${titleRaw} ${summaryRaw} ${bodyRaw}`;
    const syncKey = "sponsored_ua_live_" + crypto.createHash("sha256").update(link || titleRaw).digest("hex").slice(0, 12);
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
      imageUri: imageUrl || "assets/img_deal_samples_1796315687202.jpg",
      expiresAtLabel: "Актуально зараз",
      isFeatured: idx < 3,
      isPublished: true
    });
  }
  return items;
}

async function fetchYarPrintHighlight() {
  let desc = "Футболки, худі, світшоти, чашки, кепки та еко-шопери з унікальними принтами. Власний дизайн або патріотичні колекції на будь-який смак.";
  try {
    const res = await fetchWithTimeout("https://yarprint.pp.ua/?lang=uk", {}, 4000);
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
    title: "YarPrint & YaHalyava: Кастомні худі, футболки та чашки зі знижкою",
    summary: "Офіційний партнер: ексклюзивні принти, подарунки та промокод YARSTYLE.",
    description: `${desc}\n\n1. Перейди на сайт партнера.\n2. Обери принт та стиль.\n3. Використай промокод YARSTYLE у кошику!`,
    category: "GUTSCHEINE",
    badge: "TOP",
    brandName: "YarPrint Studio UA",
    promoCode: "YARSTYLE",
    targetUrl: "https://yarprint.pp.ua/?lang=uk",
    imageUri: "assets/img_hero_promo_1796315687994.jpg",
    expiresAtLabel: "Постійна пропозиція",
    isFeatured: true,
    isPublished: true
  };
}

async function fetchGitHubFeed() {
  const urls = [
    `https://raw.githubusercontent.com/waveyaro/YaHalyva-App/main/portal-feed.json?t=${Date.now()}`,
    `https://raw.githubusercontent.com/waveyaro/YaHalyava-/main/portal-feed.json?t=${Date.now()}`
  ];
  for (const url of urls) {
    try {
      const res = await fetchWithTimeout(url, {}, 4000);
      if (!res.ok) continue;
      const data = await res.json();
      if (data && Array.isArray(data.deals)) return data;
    } catch (_) {}
  }
  return null;
}

exports.handler = async function () {
  let promoterDeals = [];
  let promoterSource = "NONE";
  try {
    promoterDeals = await fetchPromoterWpJson();
    if (promoterDeals.length > 0) promoterSource = "PROMOTER_WP";
  } catch (_) {}

  if (promoterDeals.length === 0) {
    try {
      promoterDeals = await fetchPromoterRss();
      if (promoterDeals.length > 0) promoterSource = "PROMOTER_RSS";
    } catch (_) {}
  }

  const [ghFeed, yarPrintDeal] = await Promise.all([
    fetchGitHubFeed(),
    fetchYarPrintHighlight()
  ]);

  const combined = [];
  const seen = new Set();
  const pushUnique = (deal) => {
    if (!deal || !deal.title) return;
    const key = deal.syncKey || deal.title;
    if (seen.has(key)) return;
    seen.add(key);
    combined.push(deal);
  };

  if (ghFeed && Array.isArray(ghFeed.deals)) {
    ghFeed.deals.forEach(pushUnique);
  }
  pushUnique(yarPrintDeal);
  promoterDeals.forEach(pushUnique);

  return {
    statusCode: 200,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "Access-Control-Allow-Origin": "*",
      "Cache-Control": "public, max-age=300"
    },
    body: JSON.stringify({
      ok: true,
      sourceUsed: promoterSource,
      feedVersion: ghFeed?.feedVersion || 2,
      updatedAt: new Date().toISOString(),
      announcement: ghFeed?.announcement || null,
      deals: combined,
      ads: Array.isArray(ghFeed?.ads) ? ghFeed.ads : [],
      giveaways: Array.isArray(ghFeed?.giveaways) ? ghFeed.giveaways : [],
      menuItems: Array.isArray(ghFeed?.menuItems) ? ghFeed.menuItems : [],
      socialChannels: Array.isArray(ghFeed?.socialChannels) ? ghFeed.socialChannels : [],
      categoryButtons: Array.isArray(ghFeed?.categoryButtons) ? ghFeed.categoryButtons : [],
      pricingPlans: Array.isArray(ghFeed?.pricingPlans) ? ghFeed.pricingPlans : [],
      holidays: Array.isArray(ghFeed?.holidays) ? ghFeed.holidays : []
    })
  };
};
