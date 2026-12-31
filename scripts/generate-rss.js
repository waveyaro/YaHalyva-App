#!/usr/bin/env node
"use strict";

const fs = require("fs");
const path = require("path");

const SITE_URL = "https://yahalyva.pp.ua";
const FEED_URL = SITE_URL + "/rss.xml";
const FB_FEED_URL = SITE_URL + "/rss-facebook.xml";
const MAX_DEALS = 40;
const MAX_YATECH = 12;
const MAX_FB_ITEMS = 50;

const OUT_DIR = path.resolve(process.argv[2] || "docs");
const LIVE_PATH = path.join(OUT_DIR, "live-deals.json");
const BASE_PATH = path.resolve("portal-feed.json");
const YATECH_OUT_PATH = path.join(OUT_DIR, "yatech-catalog.json");
const YATECH_FALLBACK_PATH = path.resolve("docs", "yatech-catalog.json");
const OUT_RSS = path.join(OUT_DIR, "rss.xml");
const OUT_FB_RSS = path.join(OUT_DIR, "rss-facebook.xml");

const FALLBACK_COVERS = {
  DEALS: SITE_URL + "/assets/yahalyava-badge-wm.png",
  HUMANITARIAN_AID: SITE_URL + "/assets/yadopoboga-logo.png",
  YATECH: SITE_URL + "/assets/yatech-logo.png",
  YAGAME: SITE_URL + "/assets/kyiv-adventure-thumb.jpg"
};

function escapeXml(value) {
  return String(value == null ? "" : value)
    .replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F]/g, "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&apos;");
}

function stripHtml(raw) {
  return String(raw || "")
    .replace(/<[^>]*>/g, " ")
    .replace(/&nbsp;/gi, " ")
    .replace(/&amp;/gi, "&")
    .replace(/&quot;/gi, '"')
    .replace(/&#39;|&apos;/gi, "'")
    .replace(/\s+/g, " ")
    .trim();
}

function safeHttpUrl(raw) {
  const s = String(raw || "").trim();
  if (!/^https?:\/\//i.test(s)) return "";
  try {
    const parsed = new URL(s);
    if (parsed.protocol !== "http:" && parsed.protocol !== "https:") return "";
    return parsed.toString();
  } catch (_) {
    return "";
  }
}

function resolveCoverUrl(raw, section) {
  const s = String(raw || "").trim();
  if (/^https:\/\//i.test(s)) return safeHttpUrl(s) || FALLBACK_COVERS[section] || FALLBACK_COVERS.DEALS;
  if (s && !/^javascript:/i.test(s) && !/^data:/i.test(s)) {
    const rel = s.replace(/^\.?\//, "");
    if (/^[a-z0-9_./-]+$/i.test(rel)) {
      return SITE_URL + "/" + rel;
    }
  }
  return FALLBACK_COVERS[section] || FALLBACK_COVERS.DEALS;
}

const YATECH_FB_COVERS = {
  special: SITE_URL + "/assets/yatech_energy.jpg",
  energy: SITE_URL + "/assets/yatech_energy.jpg",
  video: SITE_URL + "/assets/yatech_video.jpg",
  alarm: SITE_URL + "/assets/yatech_alarm.jpg",
  access: SITE_URL + "/assets/yatech_access.jpg",
  network: SITE_URL + "/assets/yatech_network.jpg",
  fire: SITE_URL + "/assets/yatech_alarm.jpg",
  mounting: SITE_URL + "/assets/yatech_network.jpg",
  tools: SITE_URL + "/assets/yatech_energy.jpg",
  thermal: SITE_URL + "/assets/yatech_video.jpg",
  equipment: SITE_URL + "/assets/yatech_alarm.jpg",
  audio: SITE_URL + "/assets/yatech_access.jpg",
  software: SITE_URL + "/assets/yatech_network.jpg",
  home: SITE_URL + "/assets/yatech_energy.jpg"
};

function guessMimeType(url) {
  const lower = String(url || "").toLowerCase().split("?")[0];
  if (lower.endsWith(".png")) return "image/png";
  if (lower.endsWith(".gif")) return "image/gif";
  if (lower.endsWith(".webp")) return "image/webp";
  return "image/jpeg";
}

function isFacebookSafeImageUrl(url) {
  const clean = safeHttpUrl(url);
  if (!clean || !/^https:\/\//i.test(clean)) return false;
  const pathname = clean.toLowerCase().split("?")[0].split("#")[0];
  return /\.(jpe?g|png|gif)$/.test(pathname);
}

function resolveFacebookCoverUrl(item) {
  if (isFacebookSafeImageUrl(item && item.imageUrl)) {
    return item.imageUrl;
  }
  if (item && item.section === "YATECH") {
    const cat = String(item.categoryId || "").toLowerCase();
    return YATECH_FB_COVERS[cat] || SITE_URL + "/assets/yatech_energy.jpg";
  }
  return FALLBACK_COVERS[item && item.section] || FALLBACK_COVERS.DEALS;
}

function readJson(filePath) {
  try {
    if (!fs.existsSync(filePath)) return null;
    return JSON.parse(fs.readFileSync(filePath, "utf8"));
  } catch (err) {
    console.warn("Could not read JSON:", filePath, err.message);
    return null;
  }
}

function toRfc822(msOrIso) {
  const dt = msOrIso ? new Date(msOrIso) : new Date();
  return Number.isNaN(dt.getTime()) ? new Date().toUTCString() : dt.toUTCString();
}

function isAidDeal(d) {
  if (!d) return false;
  const cat = String(d.category || "").toUpperCase();
  const sk = String(d.syncKey || "");
  return cat === "HUMANITARIAN" || /^(aid_news_|to4ka_aid_)/i.test(sk);
}

function sectionBadge(section) {
  switch (section) {
    case "HUMANITARIAN_AID": return "🤝 ГУМАНІТАРНА ДОПОМОГА";
    case "YATECH": return "⚡ YaTech";
    case "YAGAME": return "🎮 YaGame";
    default: return "🔥 АКЦІЯ";
  }
}

function sectionHashtags(section) {
  switch (section) {
    case "HUMANITARIAN_AID": return "#YaHalyava #ДопомогаUA #ГуманітарнаДопомога #YaDopoboga";
    case "YATECH": return "#YaHalyava #YaTech #ТехнікаUA #Безпека";
    case "YAGAME": return "#YaHalyava #YaGame #YarovoyGameStudio #ІгриUA";
    default: return "#YaHalyava #ХаляваUA #Промокоди #Знижки";
  }
}

function formatFacebookText(item) {
  const lines = [sectionBadge(item.section)];
  lines.push(item.title);

  const summary = stripHtml(item.summary || "").slice(0, 240);
  if (summary && summary.toLowerCase() !== item.title.toLowerCase()) {
    lines.push("", summary);
  }

  const meta = [];
  if (item.brandName) meta.push("🏪 Партнер: " + item.brandName);
  if (item.priceLabel) meta.push("💰 Ціна: " + item.priceLabel);
  if (item.promoCode) meta.push("🎟 Промокод: " + item.promoCode);
  if (item.expiresAtLabel) meta.push("⏳ Термін: " + item.expiresAtLabel);

  if (meta.length) {
    lines.push("", meta.join("\n"));
  }

  if (item.isLinkApproved && item.approvedUrl) {
    lines.push("", "👉 Перехід: " + item.approvedUrl);
  } else if (item.section === "YAGAME") {
    lines.push("", "👉 Грати безкоштовно: " + item.link);
  } else {
    lines.push("", "👉 Деталі на YaHalyava: " + SITE_URL + "/");
  }

  lines.push("", sectionHashtags(item.section));
  return lines.join("\n");
}

function normalizeDeals(data, fallbackTs) {
  const normTitle = (t) => String(t || "")
    .toLowerCase()
    .replace(/[^\p{L}\p{N}]+/gu, " ")
    .trim();

  const rawPublished = (Array.isArray(data.deals) ? data.deals : [])
    .filter((d) => d && d.title && d.isPublished !== false)
    .sort((a, b) => {
      const appDiff = (b.isLinkApproved === true ? 1 : 0) - (a.isLinkApproved === true ? 1 : 0);
      if (appDiff !== 0) return appDiff;
      const tsA = Number(a.createdAt) || fallbackTs;
      const tsB = Number(b.createdAt) || fallbackTs;
      return tsB - tsA;
    });

  const seenTitles = new Set();
  const list = [];
  for (const d of rawPublished) {
    const key = normTitle(d.title);
    if (key && seenTitles.has(key)) continue;
    if (key) seenTitles.add(key);

    const section = isAidDeal(d) ? "HUMANITARIAN_AID" : "DEALS";
    const isApproved = d.isLinkApproved === true;
    const approvedUrl = isApproved ? safeHttpUrl(d.targetUrl) : "";
    const ts = Number(d.createdAt) || fallbackTs;

    list.push({
      section: section,
      rawCategory: String(d.category || section).trim(),
      guid: String(d.syncKey || ("yahalyava_deal_" + list.length + "_" + ts)),
      title: String(d.title || "Акція YaHalyava").trim(),
      summary: String(d.summary || "").trim(),
      brandName: String(d.brandName || "").trim(),
      promoCode: String(d.promoCode || "").trim(),
      expiresAtLabel: String(d.expiresAtLabel || "").trim(),
      priceLabel: "",
      isLinkApproved: Boolean(isApproved && approvedUrl),
      approvedUrl: approvedUrl,
      link: approvedUrl || (SITE_URL + "/"),
      imageUrl: resolveCoverUrl(d.imageUrl || d.coverUrl || d.thumbnailUrl, section),
      pubTs: ts,
      pubDate: toRfc822(ts)
    });
    if (list.length >= MAX_DEALS) break;
  }
  return list;
}

function normalizeYaTech(yaData, fallbackTs) {
  const products = Array.isArray(yaData && yaData.products) ? yaData.products : [];
  const baseTs = Date.parse((yaData && yaData.updatedAt) || "") || fallbackTs;
  const visible = products
    .filter((p) => p && p.title && p.isPublished !== false)
    .sort((a, b) => (b.isFeatured === true ? 1 : 0) - (a.isFeatured === true ? 1 : 0))
    .slice(0, MAX_YATECH);

  return visible.map((p, idx) => {
    const priceNum = Number(p.priceUah);
    const priceLabel = Number.isFinite(priceNum) && priceNum > 0
      ? Math.round(priceNum).toString().replace(/\B(?=(\d{3})+(?!\d))/g, " ") + " ₴"
      : "";
    const isApproved = p.isLinkApproved === true;
    const approvedUrl = isApproved ? safeHttpUrl(p.targetUrl || p.url) : "";
    const link = approvedUrl || (SITE_URL + "/#yatech");
    return {
      section: "YATECH",
      categoryId: String(p.categoryId || "").toLowerCase(),
      rawCategory: "YATECH",
      guid: "yatech_" + String(p.id || p.sku || idx),
      title: String(p.title).trim(),
      summary: String(p.summary || p.description || "").trim(),
      brandName: String(p.brandName || "YaTech").trim(),
      promoCode: "",
      expiresAtLabel: p.availability === "IN_STOCK" ? "В наявності" : "",
      priceLabel: priceLabel,
      isLinkApproved: Boolean(isApproved && approvedUrl),
      approvedUrl: approvedUrl,
      link: link,
      imageUrl: resolveCoverUrl(p.imageUrl, "YATECH"),
      pubTs: baseTs - idx * 1000,
      pubDate: toRfc822(baseTs - idx * 1000)
    };
  });
}

function buildYaGameItem(fallbackTs) {
  return {
    section: "YAGAME",
    rawCategory: "YAGAME",
    guid: "yagame_kyiv_adventure_v1",
    title: "Пригоди на дорогах Києва — YaGame • Передохни!",
    summary: "Власна гра • Pixar Adventure від Yarovoy Game Studio! Грайте безкоштовно прямо на сайті або офлайн у додатку YaHalyava.",
    brandName: "Yarovoy Game Studio",
    promoCode: "",
    expiresAtLabel: "Безкоштовно • 24/7",
    priceLabel: "",
    isLinkApproved: true,
    approvedUrl: SITE_URL + "/games/kyiv-adventure.html",
    link: SITE_URL + "/games/kyiv-adventure.html",
    imageUrl: FALLBACK_COVERS.YAGAME,
    pubTs: fallbackTs,
    pubDate: toRfc822(fallbackTs)
  };
}

function renderStandardRss(deals, updatedAt) {
  const itemsXml = deals.map((item) => {
    const descParts = [];
    if (item.summary) descParts.push(stripHtml(item.summary));
    if (item.brandName) descParts.push("Партнер: " + item.brandName);
    if (item.priceLabel) descParts.push("Ціна: " + item.priceLabel);
    if (item.promoCode) descParts.push("Промокод: " + item.promoCode);
    if (item.expiresAtLabel) descParts.push("Термін: " + item.expiresAtLabel);
    if (!item.isLinkApproved && item.section !== "YAGAME") {
      descParts.push("Посилання на перевірці адміністратором — перехід відкриється після перевірки на yahalyva.pp.ua.");
    } else if (item.link) {
      descParts.push("Перехід: " + item.link);
    }

    const mime = guessMimeType(item.imageUrl);
    return [
      "    <item>",
      "      <title>" + escapeXml(item.title) + "</title>",
      "      <link>" + escapeXml(item.link) + "</link>",
      "      <guid isPermaLink=\"false\">" + escapeXml(item.guid) + "</guid>",
      "      <category>" + escapeXml(item.rawCategory) + "</category>",
      "      <pubDate>" + escapeXml(item.pubDate) + "</pubDate>",
      "      <description>" + escapeXml(descParts.join(" • ")) + "</description>",
      "      <enclosure url=\"" + escapeXml(item.imageUrl) + "\" type=\"" + mime + "\" length=\"0\" />",
      "      <media:content url=\"" + escapeXml(item.imageUrl) + "\" medium=\"image\" type=\"" + mime + "\" />",
      "    </item>"
    ].join("\n");
  }).join("\n");

  return [
    '<?xml version="1.0" encoding="UTF-8"?>',
    '<?xml-stylesheet type="text/xsl" href="rss.xsl"?>',
    '<rss version="2.0" xmlns:atom="http://www.w3.org/2005/Atom" xmlns:media="http://search.yahoo.com/mrss/">',
    "  <channel>",
    "    <title>YaHalyava — Акції, Промокоди, Допомога, YaTech і YaGame</title>",
    "    <link>" + SITE_URL + "/</link>",
    '    <atom:link href="' + FEED_URL + '" rel="self" type="application/rss+xml" />',
    "    <description>Свіжі акції, промокоди, гуманітарна допомога, новинки YaTech та ігри YaGame від YaHalyava (лише перевірені посилання).</description>",
    "    <language>uk</language>",
    "    <lastBuildDate>" + escapeXml(toRfc822(updatedAt)) + "</lastBuildDate>",
    itemsXml,
    "  </channel>",
    "</rss>",
    ""
  ].join("\n");
}

function renderFacebookRss(allItems, updatedAt) {
  const sorted = allItems
    .slice()
    .sort((a, b) => (b.pubTs || 0) - (a.pubTs || 0))
    .slice(0, MAX_FB_ITEMS);

  const itemsXml = sorted.map((item) => {
    const fbTitle = sectionBadge(item.section) + " — " + item.title;
    const fbMessage = formatFacebookText(item);
    const fbImageUrl = resolveFacebookCoverUrl(item);
    const mime = guessMimeType(fbImageUrl);
    return [
      "    <item>",
      "      <title>" + escapeXml(fbTitle) + "</title>",
      "      <link>" + escapeXml(item.link) + "</link>",
      "      <guid isPermaLink=\"false\">fb_" + escapeXml(item.guid) + "</guid>",
      "      <category>" + escapeXml(item.section) + "</category>",
      "      <pubDate>" + escapeXml(item.pubDate) + "</pubDate>",
      "      <description>" + escapeXml(fbMessage) + "</description>",
      "      <enclosure url=\"" + escapeXml(fbImageUrl) + "\" type=\"" + mime + "\" length=\"0\" />",
      "      <media:content url=\"" + escapeXml(fbImageUrl) + "\" medium=\"image\" type=\"" + mime + "\" />",
      "    </item>"
    ].join("\n");
  }).join("\n");

  return [
    '<?xml version="1.0" encoding="UTF-8"?>',
    '<?xml-stylesheet type="text/xsl" href="rss.xsl"?>',
    '<rss version="2.0" xmlns:atom="http://www.w3.org/2005/Atom" xmlns:media="http://search.yahoo.com/mrss/">',
    "  <channel>",
    "    <title>YaHalyava — Facebook Page Autopost RSS (Make / Zapier)</title>",
    "    <link>" + SITE_URL + "/</link>",
    '    <atom:link href="' + FB_FEED_URL + '" rel="self" type="application/rss+xml" />',
    "    <description>Готові пости для публічної Сторінки Facebook YaHalyava (Акції, Гуманітарна допомога, YaTech, YaGame) з обкладинками, промокодами та перевіреними посиланнями.</description>",
    "    <language>uk</language>",
    "    <lastBuildDate>" + escapeXml(toRfc822(updatedAt)) + "</lastBuildDate>",
    itemsXml,
    "  </channel>",
    "</rss>",
    ""
  ].join("\n");
}

function main() {
  const dealData = readJson(LIVE_PATH) || readJson(BASE_PATH) || { deals: [] };
  const yaData = readJson(YATECH_OUT_PATH) || readJson(YATECH_FALLBACK_PATH) || { products: [] };
  const fallbackTs = Date.parse(dealData.updatedAt || "") || Date.now();

  const dealItems = normalizeDeals(dealData, fallbackTs).sort((a, b) => (b.pubTs || 0) - (a.pubTs || 0));
  const yaTechItems = normalizeYaTech(yaData, fallbackTs);
  const yaGameItems = [buildYaGameItem(fallbackTs)];

  const combinedForRss = dealItems.concat(yaTechItems).concat(yaGameItems);

  fs.mkdirSync(OUT_DIR, { recursive: true });
  fs.writeFileSync(OUT_RSS, renderStandardRss(combinedForRss, dealData.updatedAt), "utf8");
  fs.writeFileSync(OUT_FB_RSS, renderFacebookRss(combinedForRss, dealData.updatedAt), "utf8");

  console.log(
    "Generated RSS feeds -> " + OUT_RSS + " (" + combinedForRss.length + " items: " +
    dealItems.length + " deals/aid, " + yaTechItems.length + " YaTech, " + yaGameItems.length + " YaGame)" +
    " & " + OUT_FB_RSS
  );
}

main();
