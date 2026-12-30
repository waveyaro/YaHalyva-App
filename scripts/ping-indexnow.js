#!/usr/bin/env node
"use strict";

const HOST = "yahalyva.pp.ua";
const INDEXNOW_KEY = "4ea700d3bf08e095514a8629d815a7d8";
const KEY_LOCATION = `https://${HOST}/${INDEXNOW_KEY}.txt`;
const ENDPOINT = "https://api.indexnow.org/indexnow";

const URL_LIST = [
  `https://${HOST}/`,
  `https://${HOST}/about.html`,
  `https://${HOST}/terms.html`,
  `https://${HOST}/data-policy.html`,
  `https://${HOST}/privacy.html`,
  `https://${HOST}/copyright.html`,
  `https://${HOST}/rss.xml`,
  `https://${HOST}/rss-facebook.xml`
];

async function main() {
  const payload = {
    host: HOST,
    key: INDEXNOW_KEY,
    keyLocation: KEY_LOCATION,
    urlList: URL_LIST
  };

  try {
    const res = await fetch(ENDPOINT, {
      method: "POST",
      headers: { "Content-Type": "application/json; charset=utf-8" },
      body: JSON.stringify(payload)
    });
    if (res.status === 200 || res.status === 202) {
      console.log(`IndexNow ping succeeded (HTTP ${res.status}) for ${URL_LIST.length} URL(s).`);
    } else {
      const body = await res.text().catch(() => "");
      console.warn(`IndexNow returned HTTP ${res.status}: ${body.slice(0, 200)}`);
    }
  } catch (err) {
    console.warn("IndexNow ping skipped:", err && err.message ? err.message : err);
  }
}

main();
