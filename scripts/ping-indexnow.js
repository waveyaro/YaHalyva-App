#!/usr/bin/env node
"use strict";

const fs = require("fs");
const path = require("path");

const HOST = "yahalyva.pp.ua";
const INDEXNOW_KEY = "4ea700d3bf08e095514a8629d815a7d8";
const KEY_LOCATION = `https://${HOST}/${INDEXNOW_KEY}.txt`;
const ENDPOINT = "https://api.indexnow.org/indexnow";

function collectUrls() {
  const base = [
    `https://${HOST}/`,
    `https://${HOST}/sitemap.xml`,
    `https://${HOST}/games/kyiv-adventure.html`,
    `https://${HOST}/about.html`,
    `https://${HOST}/terms.html`,
    `https://${HOST}/data-policy.html`,
    `https://${HOST}/privacy.html`,
    `https://${HOST}/copyright.html`,
    `https://${HOST}/rss.xml`,
    `https://${HOST}/rss-facebook.xml`,
    `https://${HOST}/yatech-google-feed.xml`
  ];
  const guidesDir = path.resolve("docs", "guides");
  if (fs.existsSync(guidesDir)) {
    for (const f of fs.readdirSync(guidesDir).filter((n) => n.endsWith(".html")).sort()) {
      base.push(`https://${HOST}/guides/${f}`);
    }
  }
  const techDir = path.resolve("docs", "tech");
  if (fs.existsSync(techDir)) {
    for (const f of fs.readdirSync(techDir).filter((n) => n.endsWith(".html")).sort().slice(0, 60)) {
      base.push(`https://${HOST}/tech/${f}`);
    }
  }
  return Array.from(new Set(base));
}

async function main() {
  const urlList = collectUrls();
  const payload = {
    host: HOST,
    key: INDEXNOW_KEY,
    keyLocation: KEY_LOCATION,
    urlList
  };

  try {
    const res = await fetch(ENDPOINT, {
      method: "POST",
      headers: { "Content-Type": "application/json; charset=utf-8" },
      body: JSON.stringify(payload)
    });
    if (res.status === 200 || res.status === 202) {
      console.log(`IndexNow ping succeeded (HTTP ${res.status}) for ${urlList.length} URL(s).`);
    } else {
      const body = await res.text().catch(() => "");
      console.warn(`IndexNow returned HTTP ${res.status}: ${body.slice(0, 200)}`);
    }
  } catch (err) {
    console.warn("IndexNow ping skipped:", err && err.message ? err.message : err);
  }
}

main();
