#!/usr/bin/env node
"use strict";

const fs = require("fs");
const path = require("path");

const SITE_URL = "https://yahalyva.pp.ua";
const FEED_URL = SITE_URL + "/rss.xml";
const MAX_ITEMS = 40;

const OUT_DIR = path.resolve(process.argv[2] || "docs");
const LIVE_PATH = path.join(OUT_DIR, "live-deals.json");
const BASE_PATH = path.resolve("portal-feed.json");
const OUT_RSS = path.join(OUT_DIR, "rss.xml");

function escapeXml(value) {
  return String(value == null ? "" : value)
    .replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F]/g, "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&apos;");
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

function main() {
  const data = readJson(LIVE_PATH) || readJson(BASE_PATH) || { deals: [] };
  const fallbackTs = Date.parse(data.updatedAt || "") || Date.now();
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
  const deals = [];
  for (const d of rawPublished) {
    const key = normTitle(d.title);
    if (key && seenTitles.has(key)) continue;
    if (key) seenTitles.add(key);
    deals.push(d);
    if (deals.length >= MAX_ITEMS) break;
  }
  deals.sort((a, b) => {
    const tsA = Number(a.createdAt) || fallbackTs;
    const tsB = Number(b.createdAt) || fallbackTs;
    return tsB - tsA;
  });

  const itemsXml = deals.map((d, idx) => {
    const title = String(d.title || "Акція YaHalyava").trim();
    const isApproved = d.isLinkApproved === true;
    const approvedUrl = isApproved ? safeHttpUrl(d.targetUrl) : "";
    const itemLink = approvedUrl || (SITE_URL + "/");
    const guid = String(d.syncKey || ("yahalyava_deal_" + idx + "_" + (Number(d.createdAt) || 0)));

    const descParts = [];
    if (d.summary) descParts.push(String(d.summary).trim());
    if (d.brandName) descParts.push("Партнер: " + String(d.brandName).trim());
    if (d.promoCode) descParts.push("Промокод: " + String(d.promoCode).trim());
    if (d.expiresAtLabel) descParts.push("Термін: " + String(d.expiresAtLabel).trim());
    if (!isApproved) {
      descParts.push("Посилання на перевірці адміністратором — перехід відкриється після перевірки на yahalyva.pp.ua.");
    } else if (approvedUrl) {
      descParts.push("Перехід: " + approvedUrl);
    }

    const category = String(d.category || "DEALS").trim();
    const pubDate = toRfc822(d.createdAt || data.updatedAt);

    return [
      "    <item>",
      "      <title>" + escapeXml(title) + "</title>",
      "      <link>" + escapeXml(itemLink) + "</link>",
      "      <guid isPermaLink=\"false\">" + escapeXml(guid) + "</guid>",
      "      <category>" + escapeXml(category) + "</category>",
      "      <pubDate>" + escapeXml(pubDate) + "</pubDate>",
      "      <description>" + escapeXml(descParts.join(" • ")) + "</description>",
      "    </item>"
    ].join("\n");
  }).join("\n");

  const rss = [
    '<?xml version="1.0" encoding="UTF-8"?>',
    '<?xml-stylesheet type="text/xsl" href="rss.xsl"?>',
    '<rss version="2.0" xmlns:atom="http://www.w3.org/2005/Atom">',
    "  <channel>",
    "    <title>YaHalyava — Акції, Промокоди та Халява UA / DE</title>",
    "    <link>" + SITE_URL + "/</link>",
    '    <atom:link href="' + FEED_URL + '" rel="self" type="application/rss+xml" />',
    "    <description>Свіжі акції, промокоди, розіграші та пробники від YaHalyava (лише перевірені посилання).</description>",
    "    <language>uk</language>",
    "    <lastBuildDate>" + escapeXml(toRfc822(data.updatedAt)) + "</lastBuildDate>",
    itemsXml,
    "  </channel>",
    "</rss>",
    ""
  ].join("\n");

  fs.mkdirSync(OUT_DIR, { recursive: true });
  fs.writeFileSync(OUT_RSS, rss, "utf8");
  console.log("Generated RSS feed with " + deals.length + " item(s) -> " + OUT_RSS);
}

main();
