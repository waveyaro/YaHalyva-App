#!/usr/bin/env node
"use strict";

/**
 * Generates:
 *   1) <outDir>/yatech-google-feed.xml — Google Merchant Center (Free Listings) RSS 2.0 XML feed
 *   2) <outDir>/tech/index.html        — Static crawlable YaTech SEO catalog hub
 *   3) <outDir>/tech/<slug>.html       — Dedicated static SEO landing page per product (Schema.org Product + Offer)
 *
 * Strictly zero-leak: reads only sanitized public fields from yatech-catalog.json.
 */

const fs = require("fs");
const path = require("path");

const SITE_URL = "https://yahalyva.pp.ua";
const DEFAULT_TG = "https://t.me/yahalyavaua";
const FALLBACK_IMG = SITE_URL + "/assets/yatech-logo.png";

const OUT_DIR = path.resolve(process.argv[2] || "docs");
const YATECH_OUT_PATH = path.join(OUT_DIR, "yatech-catalog.json");
const YATECH_FALLBACK_PATH = path.resolve("docs", "yatech-catalog.json");
const TECH_DIR = path.join(OUT_DIR, "tech");
const FEED_PATH = path.join(OUT_DIR, "yatech-google-feed.xml");

function readJson(filePath) {
  try {
    if (!fs.existsSync(filePath)) return null;
    return JSON.parse(fs.readFileSync(filePath, "utf8"));
  } catch (err) {
    console.warn("Could not read JSON:", filePath, err.message);
    return null;
  }
}

function escapeXml(value) {
  return String(value == null ? "" : value)
    .replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F]/g, "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&apos;");
}

function escapeHtml(value) {
  return String(value == null ? "" : value)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function stripHtml(raw) {
  return String(raw || "")
    .replace(/<[^>]*>/g, " ")
    .replace(/&nbsp;/gi, " ")
    .replace(/\s+/g, " ")
    .trim();
}

function slugify(raw, fallback) {
  const map = {
    а: "a", б: "b", в: "v", г: "h", ґ: "g", д: "d", е: "e", є: "ye", ж: "zh",
    з: "z", и: "y", і: "i", ї: "yi", й: "y", к: "k", л: "l", м: "m", н: "n",
    о: "o", п: "p", р: "r", с: "s", т: "t", у: "u", ф: "f", х: "kh", ц: "ts",
    ч: "ch", ш: "sh", щ: "shch", ь: "", ю: "yu", я: "ya", ы: "y", э: "e", ё: "yo", ъ: ""
  };
  const s = String(raw || "").toLowerCase().split("").map((ch) => (map[ch] !== undefined ? map[ch] : ch)).join("");
  const cleaned = s.replace(/[^a-z0-9]+/g, "-").replace(/^-+|-+$/g, "").slice(0, 64);
  return cleaned || String(fallback || "item").toLowerCase().replace(/[^a-z0-9_-]+/g, "-");
}

function resolveImg(raw) {
  const s = String(raw || "").trim();
  if (/^https:\/\//i.test(s)) {
    try {
      const u = new URL(s);
      if (u.protocol === "https:") return u.toString();
    } catch (_) {}
  }
  const rel = s.replace(/^\.?\//, "");
  if (rel && /^[a-z0-9_./-]+$/i.test(rel)) {
    return SITE_URL + "/" + rel;
  }
  return FALLBACK_IMG;
}

function mapAvailabilityGoogle(avail) {
  switch (String(avail || "").toUpperCase()) {
    case "IN_STOCK": return "in_stock";
    case "PREORDER":
    case "ON_ORDER": return "preorder";
    case "OUT_OF_STOCK": return "out_of_stock";
    default: return "in_stock";
  }
}

function mapAvailabilitySchema(avail) {
  switch (String(avail || "").toUpperCase()) {
    case "IN_STOCK": return "https://schema.org/InStock";
    case "PREORDER":
    case "ON_ORDER": return "https://schema.org/PreOrder";
    case "OUT_OF_STOCK": return "https://schema.org/OutOfStock";
    default: return "https://schema.org/InStock";
  }
}

function mapAvailabilityLabelUk(avail) {
  switch (String(avail || "").toUpperCase()) {
    case "IN_STOCK": return "В наявності";
    case "PREORDER":
    case "ON_ORDER": return "Під замовлення";
    case "OUT_OF_STOCK": return "Немає в наявності";
    default: return "Уточнюйте";
  }
}

function mapConditionGoogle(cond) {
  const c = String(cond || "").toUpperCase();
  if (c === "USED" || c === "SECOND_HAND") return "used";
  if (c === "REFURBISHED") return "refurbished";
  return "new";
}

function mapConditionSchema(cond) {
  const c = String(cond || "").toUpperCase();
  if (c === "USED" || c === "SECOND_HAND") return "https://schema.org/UsedCondition";
  if (c === "REFURBISHED") return "https://schema.org/RefurbishedCondition";
  return "https://schema.org/NewCondition";
}

function formatPriceUk(priceUah) {
  const n = Number(priceUah);
  if (!Number.isFinite(n) || n <= 0) return "Ціну уточнюйте";
  return Math.round(n).toString().replace(/\B(?=(\d{3})+(?!\d))/g, " ") + " грн";
}

function buildOrderTelegramUrl(p, tgBase) {
  const base = /^https:\/\/t\.me\//i.test(String(tgBase || "")) ? tgBase : DEFAULT_TG;
  const text = [
    "Вітаю! Цікавить товар у вітрині YaTech:",
    String(p.title || "").trim(),
    p.sku ? "SKU: " + p.sku : "",
    p.brandName ? "Бренд: " + p.brandName : "",
    p.priceUah > 0 ? "Ціна: " + formatPriceUk(p.priceUah) : ""
  ].filter(Boolean).join("\n");
  return base + (base.includes("?") ? "&" : "?") + "text=" + encodeURIComponent(text);
}

function renderGoogleMerchantFeed(items, updatedAt) {
  const xmlItems = items.filter((it) => Number(it.product.priceUah) > 0).map((it) => {
    const p = it.product;
    const desc = stripHtml(p.description || p.summary || p.title).slice(0, 4800);
    const priceStr = Number(p.priceUah).toFixed(2) + " UAH";
    const lines = [
      "    <item>",
      "      <g:id>" + escapeXml(String(p.id || p.sku || it.slug).slice(0, 50)) + "</g:id>",
      "      <g:title>" + escapeXml(String(p.title).trim().slice(0, 150)) + "</g:title>",
      "      <g:description>" + escapeXml(desc) + "</g:description>",
      "      <g:link>" + escapeXml(it.url) + "</g:link>",
      "      <g:image_link>" + escapeXml(it.imageUrl) + "</g:image_link>",
      "      <g:condition>" + mapConditionGoogle(p.condition) + "</g:condition>",
      "      <g:availability>" + mapAvailabilityGoogle(p.availability) + "</g:availability>",
      "      <g:price>" + escapeXml(priceStr) + "</g:price>",
      "      <g:brand>" + escapeXml(String(p.brandName || "YaTech").trim().slice(0, 70)) + "</g:brand>",
      "      <g:product_type>" + escapeXml(it.categoryName) + "</g:product_type>"
    ];
    if (p.sku) {
      lines.push("      <g:mpn>" + escapeXml(String(p.sku).trim().slice(0, 70)) + "</g:mpn>");
    }
    lines.push("      <g:identifier_exists>no</g:identifier_exists>");
    lines.push("    </item>");
    return lines.join("\n");
  });

  return [
    '<?xml version="1.0" encoding="UTF-8"?>',
    '<rss version="2.0" xmlns:g="http://base.google.com/ns/1.0">',
    "  <channel>",
    "    <title>YaTech — Каталог техніки та безпеки (YaHalyava)</title>",
    "    <link>" + SITE_URL + "/tech/index.html</link>",
    "    <description>Товари YaTech для безкоштовного показу в Google Покупках (Google Merchant Center).</description>",
    "    <lastBuildDate>" + escapeXml(new Date(updatedAt || Date.now()).toUTCString()) + "</lastBuildDate>",
    xmlItems.join("\n"),
    "  </channel>",
    "</rss>",
    ""
  ].join("\n");
}

function pageShellCss() {
  return [
    ":root{--bg:#F8F9FA;--surface:#FFFFFF;--ink:#1A1C1E;--muted:#5B626E;--line:#E5E7EB;--coral:#FF5722;--teal:#00897B;--radius:16px;}",
    "*{box-sizing:border-box}",
    "body{margin:0;font-family:system-ui,-apple-system,'Segoe UI',Roboto,Arial,sans-serif;background:var(--bg);color:var(--ink);line-height:1.5}",
    "a{color:var(--teal);text-decoration:none}",
    ".wrap{max-width:1040px;margin:0 auto;padding:18px 16px 48px}",
    ".topbar{display:flex;flex-wrap:wrap;align-items:center;justify-content:space-between;gap:10px;margin-bottom:18px;padding-bottom:12px;border-bottom:1px solid var(--line)}",
    ".brand{display:flex;align-items:center;gap:10px;font-weight:800;font-size:1.05rem;color:var(--ink)}",
    ".brand img{width:34px;height:34px;border-radius:10px}",
    ".crumbs{font-size:.86rem;color:var(--muted);margin-bottom:14px;display:flex;flex-wrap:wrap;gap:6px;align-items:center}",
    ".hero-card{display:grid;grid-template-columns:minmax(0,1fr) minmax(0,1.2fr);gap:22px;background:var(--surface);border:1px solid var(--line);border-radius:20px;padding:20px;box-shadow:0 4px 18px rgba(15,23,42,.05)}",
    ".photo-box{background:#fff;border:1px solid var(--line);border-radius:14px;display:flex;align-items:center;justify-content:center;padding:14px;min-height:260px}",
    ".photo-box img{max-width:100%;max-height:340px;object-fit:contain;border-radius:10px}",
    ".badges{display:flex;flex-wrap:wrap;gap:6px;margin-bottom:8px}",
    ".pill{font-size:.75rem;font-weight:700;padding:4px 10px;border-radius:999px;background:#E0F2F1;color:var(--teal)}",
    ".pill.out{background:#FEE2E2;color:#B91C1C}",
    ".pill.sku{background:#F3F4F6;color:var(--muted)}",
    "h1{margin:4px 0 10px;font-size:1.5rem;line-height:1.25}",
    ".price{font-size:1.55rem;font-weight:900;color:var(--coral);margin:10px 0 14px}",
    ".desc{color:#374151;margin:0 0 16px}",
    ".btns{display:flex;flex-wrap:wrap;gap:10px}",
    ".btn{display:inline-flex;align-items:center;justify-content:center;gap:6px;min-height:44px;padding:10px 16px;border-radius:12px;font-weight:700;font-size:.94rem;border:1px solid var(--line);background:#fff;color:var(--ink)}",
    ".btn.primary{background:var(--coral);border-color:var(--coral);color:#fff}",
    ".specs{margin-top:20px;background:var(--surface);border:1px solid var(--line);border-radius:16px;padding:18px}",
    ".specs h2{margin:0 0 10px;font-size:1.1rem}",
    ".specs table{width:100%;border-collapse:collapse}",
    ".specs th,.specs td{text-align:left;padding:9px 8px;border-bottom:1px solid var(--line);font-size:.92rem;vertical-align:top}",
    ".specs th{width:38%;color:var(--muted);font-weight:600}",
    ".grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(260px,1fr));gap:14px}",
    ".card{display:flex;flex-direction:column;background:var(--surface);border:1px solid var(--line);border-radius:16px;overflow:hidden;color:var(--ink)}",
    ".card-img{height:170px;background:#fff;display:flex;align-items:center;justify-content:center;padding:10px;border-bottom:1px solid var(--line)}",
    ".card-img img{max-width:100%;max-height:150px;object-fit:contain}",
    ".card-b{padding:14px 16px 16px;display:flex;flex-direction:column;gap:6px;flex:1}",
    ".card-t{font-weight:800;font-size:1rem;line-height:1.3}",
    ".card-m{font-size:.82rem;color:var(--muted)}",
    ".card-f{display:flex;justify-content:space-between;align-items:center;margin-top:auto;padding-top:8px}",
    ".card-p{font-weight:900;color:var(--coral);white-space:nowrap}",
    "@media(max-width:740px){.hero-card{grid-template-columns:1fr}.photo-box{min-height:210px}}"
  ].join("");
}

function renderProductPage(item, relatedItems, tgBase) {
  const p = item.product;
  const priceLabel = formatPriceUk(p.priceUah);
  const availLabel = mapAvailabilityLabelUk(p.availability);
  const isOut = String(p.availability || "").toUpperCase() === "OUT_OF_STOCK";
  const desc = stripHtml(p.description || p.summary || p.title);
  const metaDesc = (p.title + " — " + priceLabel + " (" + availLabel + "). " + desc).slice(0, 158);
  const orderUrl = buildOrderTelegramUrl(p, tgBase);

  const schemaGraph = {
    "@context": "https://schema.org",
    "@graph": [
      {
        "@type": "BreadcrumbList",
        "itemListElement": [
          { "@type": "ListItem", "position": 1, "name": "YaHalyava", "item": SITE_URL + "/" },
          { "@type": "ListItem", "position": 2, "name": "YaTech", "item": SITE_URL + "/tech/index.html" },
          { "@type": "ListItem", "position": 3, "name": String(p.title).trim(), "item": item.url }
        ]
      },
      {
        "@type": "Product",
        "name": String(p.title).trim(),
        "description": desc.slice(0, 500),
        "image": [item.imageUrl],
        "sku": p.sku ? String(p.sku) : undefined,
        "mpn": p.sku ? String(p.sku) : undefined,
        "brand": { "@type": "Brand", "name": String(p.brandName || "YaTech") },
        "offers": Number(p.priceUah) > 0 ? {
          "@type": "Offer",
          "url": item.url,
          "priceCurrency": "UAH",
          "price": String(Math.round(Number(p.priceUah))),
          "availability": mapAvailabilitySchema(p.availability),
          "itemCondition": mapConditionSchema(p.condition),
          "seller": { "@type": "Organization", "name": "YaTech • YaHalyava", "url": SITE_URL + "/" }
        } : undefined
      }
    ]
  };

  const specs = Array.isArray(p.specs) ? p.specs.filter((s) => s && s.label && s.value) : [];
  const specsHtml = specs.length > 0
    ? '<section class="specs"><h2>Характеристики</h2><table>' +
      specs.map((s) => "<tr><th>" + escapeHtml(s.label) + "</th><td>" + escapeHtml(s.value) + "</td></tr>").join("") +
      "</table></section>"
    : "";

  const relatedHtml = relatedItems.length > 0
    ? '<section class="specs"><h2>Інші товари YaTech</h2><div class="grid">' +
      relatedItems.slice(0, 3).map((r) => (
        '<a class="card" href="./' + escapeHtml(r.fileName) + '">' +
        '<div class="card-img"><img src="' + escapeHtml(r.imageUrl) + '" alt="' + escapeHtml(r.product.title) + '" loading="lazy" /></div>' +
        '<div class="card-b">' +
        '<div class="card-m">' + escapeHtml(r.product.brandName || "YaTech") + "</div>" +
        '<div class="card-t">' + escapeHtml(r.product.title) + "</div>" +
        '<div class="card-f"><span class="card-p">' + escapeHtml(formatPriceUk(r.product.priceUah)) + '</span><span>Деталі →</span></div>' +
        "</div></a>"
      )).join("") +
      "</div></section>"
    : "";

  return [
    "<!DOCTYPE html>",
    '<html lang="uk">',
    "<head>",
    '  <meta charset="UTF-8" />',
    '  <meta name="viewport" content="width=device-width, initial-scale=1.0" />',
    "  <title>" + escapeHtml(p.title) + " — ціна " + escapeHtml(priceLabel) + " | YaTech</title>",
    '  <meta name="description" content="' + escapeHtml(metaDesc) + '" />',
    '  <meta name="google-adsense-account" content="ca-pub-9602366387367665" />',
    '  <link rel="canonical" href="' + escapeHtml(item.url) + '" />',
    '  <link rel="icon" type="image/svg+xml" href="../icon.svg" />',
    '  <meta property="og:type" content="product" />',
    '  <meta property="og:site_name" content="YaHalyava • YaTech" />',
    '  <meta property="og:title" content="' + escapeHtml(p.title + " — " + priceLabel) + '" />',
    '  <meta property="og:description" content="' + escapeHtml(metaDesc) + '" />',
    '  <meta property="og:url" content="' + escapeHtml(item.url) + '" />',
    '  <meta property="og:image" content="' + escapeHtml(item.imageUrl) + '" />',
    Number(p.priceUah) > 0 ? '  <meta property="product:price:amount" content="' + Math.round(Number(p.priceUah)) + '" />' : "",
    Number(p.priceUah) > 0 ? '  <meta property="product:price:currency" content="UAH" />' : "",
    '  <meta name="twitter:card" content="summary_large_image" />',
    '  <meta name="twitter:image" content="' + escapeHtml(item.imageUrl) + '" />',
    '  <script type="application/ld+json">' + JSON.stringify(schemaGraph).replace(/<\//g, "<\\/") + "</script>",
    "  <style>" + pageShellCss() + "</style>",
    "</head>",
    "<body>",
    '  <div class="wrap">',
    '    <header class="topbar">',
    '      <a class="brand" href="../index.html"><img src="../icon.svg" alt="YaHalyava" /><span>YaHalyava • YaTech</span></a>',
    '      <div class="btns"><a class="btn" href="./index.html">← Усі товари YaTech</a><a class="btn" href="../#yatech">Інтерактивний каталог</a></div>',
    "    </header>",
    '    <nav class="crumbs" aria-label="Навігація">',
    '      <a href="../index.html">YaHalyava</a><span>/</span><a href="./index.html">YaTech</a><span>/</span><span>' + escapeHtml(item.categoryName) + "</span>",
    "    </nav>",
    '    <article class="hero-card">',
    '      <div class="photo-box"><img src="' + escapeHtml(item.imageUrl) + '" alt="' + escapeHtml(p.title) + '" /></div>',
    "      <div>",
    '        <div class="badges">',
    '          <span class="pill' + (isOut ? " out" : "") + '">' + escapeHtml(availLabel) + "</span>",
    '          <span class="pill sku">' + escapeHtml(p.brandName || "YaTech") + "</span>",
    p.sku ? '          <span class="pill sku">SKU: ' + escapeHtml(p.sku) + "</span>" : "",
    "        </div>",
    "        <h1>" + escapeHtml(p.title) + "</h1>",
    '        <div class="price">' + escapeHtml(priceLabel) + "</div>",
    '        <p class="desc">' + escapeHtml(desc) + "</p>",
    '        <div class="btns">',
    '          <a class="btn primary" href="' + escapeHtml(orderUrl) + '" target="_blank" rel="noopener noreferrer">Замовити / Запитати в Telegram ↗</a>',
    '          <a class="btn" href="../#yatech">Відкрити у YaHalyava</a>',
    "        </div>",
    "      </div>",
    "    </article>",
    specsHtml,
    relatedHtml,
    '    <footer class="crumbs" style="margin-top:24px;padding-top:14px;border-top:1px solid var(--line);justify-content:center;">',
    '      <a href="../return-policy.html">Повернення, обмін та доставка (14 днів)</a><span>•</span><a href="../terms.html">Умови використання</a><span>•</span><a href="mailto:waveyaro@gmail.com">waveyaro@gmail.com</a>',
    "    </footer>",
    "  </div>",
    "</body>",
    "</html>",
    ""
  ].filter(Boolean).join("\n");
}

function renderCatalogHub(items) {
  const cards = items.map((it) => {
    const p = it.product;
    return [
      '<a class="card" href="./' + escapeHtml(it.fileName) + '">',
      '  <div class="card-img"><img src="' + escapeHtml(it.imageUrl) + '" alt="' + escapeHtml(p.title) + '" loading="lazy" /></div>',
      '  <div class="card-b">',
      '    <div class="card-m">' + escapeHtml(p.brandName || "YaTech") + " • " + escapeHtml(it.categoryName) + "</div>",
      '    <div class="card-t">' + escapeHtml(p.title) + "</div>",
      '    <div class="card-f"><span class="card-p">' + escapeHtml(formatPriceUk(p.priceUah)) + "</span><span>Деталі →</span></div>",
      "  </div>",
      "</a>"
    ].join("\n");
  }).join("\n");

  const schemaList = {
    "@context": "https://schema.org",
    "@type": "ItemList",
    "name": "Каталог техніки YaTech — YaHalyava",
    "url": SITE_URL + "/tech/index.html",
    "numberOfItems": items.length,
    "itemListElement": items.map((it, idx) => ({
      "@type": "ListItem",
      "position": idx + 1,
      "url": it.url,
      "name": String(it.product.title).trim()
    }))
  };

  return [
    "<!DOCTYPE html>",
    '<html lang="uk">',
    "<head>",
    '  <meta charset="UTF-8" />',
    '  <meta name="viewport" content="width=device-width, initial-scale=1.0" />',
    "  <title>YaTech — Каталог техніки, безпеки та електрики | YaHalyava</title>",
    '  <meta name="description" content="Актуальний каталог техніки YaTech: відеоспостереження, охоронні системи, інвертори, інструменти та автоматика з цінами й характеристиками." />',
    '  <meta name="google-adsense-account" content="ca-pub-9602366387367665" />',
    '  <link rel="canonical" href="' + SITE_URL + '/tech/index.html" />',
    '  <link rel="icon" type="image/svg+xml" href="../icon.svg" />',
    '  <meta property="og:type" content="website" />',
    '  <meta property="og:title" content="YaTech — Каталог техніки та безпеки" />',
    '  <meta property="og:image" content="' + SITE_URL + '/assets/og-cover.jpg" />',
    '  <meta name="twitter:card" content="summary_large_image" />',
    '  <script type="application/ld+json">' + JSON.stringify(schemaList).replace(/<\//g, "<\\/") + "</script>",
    "  <style>" + pageShellCss() + "</style>",
    "</head>",
    "<body>",
    '  <div class="wrap">',
    '    <header class="topbar">',
    '      <a class="brand" href="../index.html"><img src="../icon.svg" alt="YaHalyava" /><span>YaHalyava • YaTech</span></a>',
    '      <div class="btns"><a class="btn primary" href="../#yatech">Інтерактивна вітрина</a><a class="btn" href="../yatech-google-feed.xml">Merchant XML</a></div>',
    "    </header>",
    "    <h1>Каталог техніки YaTech (" + items.length + ")</h1>",
    '    <p class="desc">Окремі SEO-сторінки товарів з цінами, характеристиками та наявністю — для зручного пошуку у Google.</p>',
    '    <div class="grid">' + cards + "</div>",
    '    <footer class="crumbs" style="margin-top:24px;padding-top:14px;border-top:1px solid var(--line);justify-content:center;">',
    '      <a href="../return-policy.html">Повернення, обмін та доставка (14 днів)</a><span>•</span><a href="../terms.html">Умови використання</a><span>•</span><a href="mailto:waveyaro@gmail.com">waveyaro@gmail.com</a>',
    "    </footer>",
    "  </div>",
    "</body>",
    "</html>",
    ""
  ].join("\n");
}

function main() {
  const yaData = readJson(YATECH_OUT_PATH) || readJson(YATECH_FALLBACK_PATH) || { categories: [], products: [] };
  const catsById = new Map();
  for (const c of (Array.isArray(yaData.categories) ? yaData.categories : [])) {
    if (c && c.id) catsById.set(c.id, c.nameUk || c.nameRu || c.nameEn || c.id);
  }
  const products = (Array.isArray(yaData.products) ? yaData.products : [])
    .filter((p) => p && p.title && p.isPublished !== false);

  const usedSlugs = new Set();
  const items = products.map((p, idx) => {
    let baseSlug = slugify(p.title, p.id || ("item-" + idx));
    let slug = baseSlug;
    let n = 2;
    while (usedSlugs.has(slug)) {
      slug = baseSlug + "-" + n;
      n += 1;
    }
    usedSlugs.add(slug);
    const fileName = slug + ".html";
    return {
      product: p,
      slug,
      fileName,
      url: SITE_URL + "/tech/" + fileName,
      imageUrl: resolveImg(p.imageUrl),
      categoryName: p.subCategory || catsById.get(p.categoryId) || "Техніка та безпека"
    };
  });

  fs.mkdirSync(TECH_DIR, { recursive: true });
  // Remove stale generated product pages so unpublished items don't linger.
  for (const f of fs.readdirSync(TECH_DIR)) {
    if (f.endsWith(".html") && f !== "index.html" && !items.some((it) => it.fileName === f)) {
      fs.unlinkSync(path.join(TECH_DIR, f));
    }
  }

  for (let i = 0; i < items.length; i += 1) {
    const related = items.filter((other) => other.slug !== items[i].slug);
    fs.writeFileSync(path.join(TECH_DIR, items[i].fileName), renderProductPage(items[i], related, DEFAULT_TG), "utf8");
  }
  fs.writeFileSync(path.join(TECH_DIR, "index.html"), renderCatalogHub(items), "utf8");
  fs.writeFileSync(FEED_PATH, renderGoogleMerchantFeed(items, yaData.updatedAt), "utf8");

  console.log(
    "Generated YaTech SEO -> " + FEED_PATH + " & " + TECH_DIR + " (" + items.length + " product pages + index)"
  );
}

main();
