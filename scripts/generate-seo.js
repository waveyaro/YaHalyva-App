#!/usr/bin/env node
"use strict";

/**
 * Generates fresh sitemap.xml and injects up-to-date Schema.org JSON-LD @graph
 * into <outDir>/index.html for Google Search, Discover, and rich snippets.
 * Covers all 4 YaHalyava pillars: Deals/Promos, Humanitarian Aid, YaTech, YaGame.
 */

const fs = require("fs");
const path = require("path");

const SITE_URL = "https://yahalyva.pp.ua";
const FB_PAGE_URL = "https://www.facebook.com/profile.php?id=61598380733374";
const FB_GROUP_URL = "https://www.facebook.com/groups/1499259262360308";
const TG_CHANNEL_URL = "https://t.me/yahalyavaua";
const OG_IMAGE_URL = SITE_URL + "/assets/og-cover.jpg";

const OUT_DIR = path.resolve(process.argv[2] || "docs");
const LIVE_DEALS_PATH = path.join(OUT_DIR, "live-deals.json");
const BASE_DEALS_PATH = path.resolve("portal-feed.json");
const YATECH_OUT_PATH = path.join(OUT_DIR, "yatech-catalog.json");
const YATECH_FALLBACK_PATH = path.resolve("docs", "yatech-catalog.json");
const INDEX_PATH = path.join(OUT_DIR, "index.html");
const SITEMAP_PATH = path.join(OUT_DIR, "sitemap.xml");

const GRAPH_START = "<!-- YH-SEO-GRAPH-START -->";
const GRAPH_END = "<!-- YH-SEO-GRAPH-END -->";

function readJson(filePath) {
  try {
    if (!fs.existsSync(filePath)) return null;
    return JSON.parse(fs.readFileSync(filePath, "utf8"));
  } catch (err) {
    console.warn("SEO generator skipped JSON:", filePath, err.message);
    return null;
  }
}

function escapeXml(value) {
  return String(value == null ? "" : value)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&apos;");
}

function safeHttpsUrl(raw, fallback) {
  const s = String(raw || "").trim();
  if (/^https:\/\//i.test(s)) {
    try {
      const u = new URL(s);
      if (u.protocol === "https:") return u.toString();
    } catch (_) {}
  }
  if (s && /^[a-z0-9_./-]+$/i.test(s.replace(/^\.?\//, ""))) {
    return SITE_URL + "/" + s.replace(/^\.?\//, "");
  }
  return fallback || OG_IMAGE_URL;
}

function isoDate(filePathOrMs, fallbackIso) {
  if (typeof filePathOrMs === "number" && Number.isFinite(filePathOrMs)) {
    return new Date(filePathOrMs).toISOString().slice(0, 10);
  }
  if (typeof filePathOrMs === "string" && fs.existsSync(filePathOrMs)) {
    try {
      return fs.statSync(filePathOrMs).mtime.toISOString().slice(0, 10);
    } catch (_) {}
  }
  return fallbackIso || new Date().toISOString().slice(0, 10);
}

function collectSitemapUrls(todayIso) {
  const urls = [];
  const push = (loc, lastmod, changefreq, priority) => {
    if (!urls.some((u) => u.loc === loc)) {
      urls.push({ loc, lastmod: lastmod || todayIso, changefreq, priority });
    }
  };

  push(SITE_URL + "/", isoDate(INDEX_PATH, todayIso), "daily", "1.0");
  push(SITE_URL + "/games/kyiv-adventure.html", isoDate(path.join(OUT_DIR, "games", "kyiv-adventure.html"), todayIso), "weekly", "0.9");
  push(SITE_URL + "/rss.xml", isoDate(path.join(OUT_DIR, "rss.xml"), todayIso), "hourly", "0.6");
  push(SITE_URL + "/rss-facebook.xml", isoDate(path.join(OUT_DIR, "rss-facebook.xml"), todayIso), "hourly", "0.5");
  push(SITE_URL + "/yatech-google-feed.xml", isoDate(path.join(OUT_DIR, "yatech-google-feed.xml"), todayIso), "daily", "0.7");

  const techDir = path.join(OUT_DIR, "tech");
  if (fs.existsSync(techDir)) {
    const techFiles = fs.readdirSync(techDir).filter((f) => f.endsWith(".html")).sort();
    for (const f of techFiles) {
      const p = path.join(techDir, f);
      push(SITE_URL + "/tech/" + f, isoDate(p, todayIso), f === "index.html" ? "daily" : "weekly", f === "index.html" ? "0.9" : "0.8");
    }
  }

  const corePages = [
    ["calculators.html", "weekly", "0.9"],
    ["about.html", "monthly", "0.6"],
    ["return-policy.html", "monthly", "0.6"],
    ["privacy.html", "monthly", "0.5"],
    ["terms.html", "monthly", "0.4"],
    ["data-policy.html", "monthly", "0.4"],
    ["copyright.html", "monthly", "0.4"]
  ];
  for (const [name, freq, prio] of corePages) {
    const p = path.join(OUT_DIR, name);
    if (fs.existsSync(p)) {
      push(SITE_URL + "/" + name, isoDate(p, todayIso), freq, prio);
    }
  }

  const guidesDir = path.join(OUT_DIR, "guides");
  if (fs.existsSync(guidesDir)) {
    const files = fs.readdirSync(guidesDir).filter((f) => f.endsWith(".html")).sort();
    for (const f of files) {
      const p = path.join(guidesDir, f);
      const prio = f === "index.html" || f === "bezkoshtovni-probnyky-ukraina.html" ? "0.8" : "0.7";
      const freq = f === "index.html" ? "weekly" : "monthly";
      push(SITE_URL + "/guides/" + f, isoDate(p, todayIso), freq, prio);
    }
  }

  return urls;
}

function renderSitemap(urls) {
  const rows = urls.map((u) => [
    "  <url>",
    "    <loc>" + escapeXml(u.loc) + "</loc>",
    "    <lastmod>" + escapeXml(u.lastmod) + "</lastmod>",
    "    <changefreq>" + escapeXml(u.changefreq) + "</changefreq>",
    "    <priority>" + escapeXml(u.priority) + "</priority>",
    "  </url>"
  ].join("\n"));

  return [
    '<?xml version="1.0" encoding="UTF-8"?>',
    '<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">',
    rows.join("\n"),
    "</urlset>",
    ""
  ].join("\n");
}

function buildSchemaGraph(dealData, yaData) {
  const deals = (Array.isArray(dealData && dealData.deals) ? dealData.deals : [])
    .filter((d) => d && d.title && d.isPublished !== false)
    .slice(0, 10);

  const products = (Array.isArray(yaData && yaData.products) ? yaData.products : [])
    .filter((p) => p && p.title && p.isPublished !== false)
    .slice(0, 6);

  const graph = [
    {
      "@type": "Organization",
      "@id": SITE_URL + "/#organization",
      "name": "YaHalyava",
      "url": SITE_URL + "/",
      "logo": {
        "@type": "ImageObject",
        "url": SITE_URL + "/assets/yahalyava-badge-wm.png"
      },
      "sameAs": [
        FB_PAGE_URL,
        FB_GROUP_URL,
        TG_CHANNEL_URL
      ]
    },
    {
      "@type": "WebSite",
      "@id": SITE_URL + "/#website",
      "url": SITE_URL + "/",
      "name": "YaHalyava — Світ Халяви, Знижок і Промокодів",
      "description": "Безкоштовні пробники, промокоди, гуманітарна допомога, каталог техніки YaTech та власна гра YaGame.",
      "inLanguage": "uk",
      "publisher": { "@id": SITE_URL + "/#organization" },
      "potentialAction": {
        "@type": "SearchAction",
        "target": {
          "@type": "EntryPoint",
          "urlTemplate": SITE_URL + "/?q={search_term_string}"
        },
        "query-input": "required name=search_term_string"
      }
    },
    {
      "@type": "MobileApplication",
      "@id": SITE_URL + "/#android-app",
      "name": "YaHalyava",
      "operatingSystem": "Android",
      "applicationCategory": "ShoppingApplication",
      "url": SITE_URL + "/",
      "image": OG_IMAGE_URL,
      "offers": {
        "@type": "Offer",
        "price": "0",
        "priceCurrency": "UAH"
      },
      "publisher": { "@id": SITE_URL + "/#organization" }
    },
    {
      "@type": "VideoGame",
      "@id": SITE_URL + "/games/kyiv-adventure.html#game",
      "name": "Пригоди на дорогах Києва — YaGame",
      "url": SITE_URL + "/games/kyiv-adventure.html",
      "image": SITE_URL + "/assets/kyiv-adventure-thumb.jpg",
      "genre": ["Arcade", "Adventure"],
      "gamePlatform": ["Web browser", "Android"],
      "operatingSystem": "Web, Android",
      "inLanguage": "uk",
      "author": { "@id": SITE_URL + "/#organization" },
      "offers": {
        "@type": "Offer",
        "price": "0",
        "priceCurrency": "UAH",
        "availability": "https://schema.org/InStock"
      }
    },
    {
      "@type": "BreadcrumbList",
      "@id": SITE_URL + "/#breadcrumbs",
      "itemListElement": [
        { "@type": "ListItem", "position": 1, "name": "Шара та акції", "item": SITE_URL + "/" },
        { "@type": "ListItem", "position": 2, "name": "YaTech", "item": SITE_URL + "/#yatech" },
        { "@type": "ListItem", "position": 3, "name": "Допомога", "item": SITE_URL + "/#aid" },
        { "@type": "ListItem", "position": 4, "name": "YaGame", "item": SITE_URL + "/games/kyiv-adventure.html" }
      ]
    }
  ];

  if (deals.length > 0) {
    graph.push({
      "@type": "ItemList",
      "@id": SITE_URL + "/#deals-list",
      "name": "Актуальні акції, промокоди та допомога — YaHalyava",
      "numberOfItems": deals.length,
      "itemListElement": deals.map((d, idx) => ({
        "@type": "ListItem",
        "position": idx + 1,
        "name": String(d.title).trim(),
        "url": d.isLinkApproved === true && /^https:\/\//i.test(String(d.targetUrl || ""))
          ? String(d.targetUrl).trim()
          : SITE_URL + "/"
      }))
    });
  }

  for (const p of products) {
    const price = Number(p.priceUah);
    const hasPrice = Number.isFinite(price) && price > 0;
    const item = {
      "@type": "Product",
      "name": String(p.title).trim(),
      "description": String(p.summary || p.description || p.title).trim().slice(0, 220),
      "image": safeHttpsUrl(p.imageUrl, SITE_URL + "/assets/yatech-logo.png"),
      "sku": String(p.sku || p.id || "").trim() || undefined,
      "brand": {
        "@type": "Brand",
        "name": String(p.brandName || "YaTech").trim()
      },
      "url": SITE_URL + "/#yatech"
    };
    if (hasPrice) {
      item.offers = {
        "@type": "Offer",
        "priceCurrency": "UAH",
        "price": String(Math.round(price)),
        "availability": p.availability === "IN_STOCK"
          ? "https://schema.org/InStock"
          : "https://schema.org/OutOfStock",
        "url": SITE_URL + "/#yatech"
      };
    }
    graph.push(item);
  }

  return {
    "@context": "https://schema.org",
    "@graph": graph
  };
}

function injectGraphIntoIndex(graphObj) {
  if (!fs.existsSync(INDEX_PATH)) return false;
  const html = fs.readFileSync(INDEX_PATH, "utf8");
  const jsonText = JSON.stringify(graphObj, null, 2).replace(/<\//g, "<\\/");
  const block = GRAPH_START + "\n  <script type=\"application/ld+json\">\n" + jsonText + "\n  </script>\n  " + GRAPH_END;

  if (html.includes(GRAPH_START) && html.includes(GRAPH_END)) {
    const re = new RegExp(GRAPH_START + "[\\s\\S]*?" + GRAPH_END);
    const updated = html.replace(re, block);
    fs.writeFileSync(INDEX_PATH, updated, "utf8");
    return true;
  }
  console.warn("SEO markers not found in", INDEX_PATH);
  return false;
}

function main() {
  const todayIso = new Date().toISOString().slice(0, 10);
  const dealData = readJson(LIVE_DEALS_PATH) || readJson(BASE_DEALS_PATH) || { deals: [] };
  const yaData = readJson(YATECH_OUT_PATH) || readJson(YATECH_FALLBACK_PATH) || { products: [] };

  const urls = collectSitemapUrls(todayIso);
  fs.mkdirSync(OUT_DIR, { recursive: true });
  fs.writeFileSync(SITEMAP_PATH, renderSitemap(urls), "utf8");

  const graphObj = buildSchemaGraph(dealData, yaData);
  const injected = injectGraphIntoIndex(graphObj);

  console.log(
    "Generated SEO -> " + SITEMAP_PATH + " (" + urls.length + " URLs)" +
    " | Schema.org nodes: " + graphObj["@graph"].length +
    (injected ? " (injected into index.html)" : " (index.html unchanged)")
  );
}

main();
