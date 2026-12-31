#!/usr/bin/env node
"use strict";

const crypto = require("crypto");
const fs = require("fs");
const path = require("path");

const OUT_DIR = path.resolve(process.argv[2] || "_site");
const OUT_FILE = path.join(OUT_DIR, "yatech-catalog.json");
const BASE_HOST = "viatec.ua";
const BASE_URL = `https://${BASE_HOST}`;
const REMOTE_FALLBACK_URL = "https://yahalyva.pp.ua/yatech-catalog.json";
const MAX_PRODUCTS = Number(process.env.YATECH_MAX_PRODUCTS || 2600);
const MAX_PER_SUBCATEGORY = Number(process.env.YATECH_PER_SUBCAT || 18);
const MAX_DETAIL_FETCH = Number(process.env.YATECH_MAX_DETAILS || 320);
const SPECIAL_PAGES_COUNT = Number(process.env.YATECH_SPECIAL_PAGES || 28);
const MAX_IMAGE_DOWNLOADS = Number(process.env.YATECH_IMAGE_LIMIT || 2200);
const SKIP_DETAILS = process.env.YATECH_SKIP_DETAILS === "1";
const SKIP_IMAGES = process.env.YATECH_SKIP_IMAGES === "1";
const CONCURRENCY = 16;
const REQUEST_TIMEOUT_MS = 12000;
const DETAIL_TIMEOUT_MS = 8000;
const MAX_IMAGE_BYTES = 320 * 1024;
const ASSETS_DIR = path.join(OUT_DIR, "assets");
const USER_AGENT =
  "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

// Strictly remove supplier brand/domain from every public-facing field
function scrubSupplier(text) {
  return String(text || "")
    .replace(/https?:\/\/(?:www\.)?viatec\.ua[^\s"'<>)]*/gi, "")
    .replace(/viatec\.ua/gi, "YaTech")
    .replace(/\bviatec\b/gi, "YaTech")
    .replace(/віатек|виатек/gi, "YaTech")
    .replace(/&nbsp;/gi, " ")
    .replace(/\s{2,}/g, " ")
    .trim();
}

function decodeHtml(str) {
  if (!str) return "";
  return String(str)
    .replace(/<br\s*\/?>/gi, " ")
    .replace(/<[^>]+>/g, " ")
    .replace(/&nbsp;/gi, " ")
    .replace(/&amp;/gi, "&")
    .replace(/&quot;/gi, '"')
    .replace(/&#039;|&apos;|&rsquo;|&lsquo;/gi, "'")
    .replace(/&laquo;/gi, "«")
    .replace(/&raquo;/gi, "»")
    .replace(/&mdash;/gi, "—")
    .replace(/&ndash;/gi, "–")
    .replace(/&hellip;/gi, "...")
    .replace(/&#x([0-9a-f]+);/gi, (_, hex) => {
      const c = parseInt(hex, 16);
      return Number.isFinite(c) ? String.fromCodePoint(c) : "";
    })
    .replace(/&#(\d+);/g, (_, num) => {
      const c = Number(num);
      return Number.isFinite(c) ? String.fromCodePoint(c) : "";
    })
    .replace(/\s+/g, " ")
    .trim();
}

function safePublicId(prefix, seed) {
  return `${prefix}_${crypto.createHash("sha1").update(String(seed)).digest("hex").slice(0, 12)}`;
}

function slugifyId(name) {
  const s = String(name || "")
    .toLowerCase()
    .replace(/[^a-z0-9а-яіїєґ]+/gi, "-")
    .replace(/^-+|-+$/g, "")
    .slice(0, 28);
  return s || safePublicId("br", name);
}

const CATEGORY_IMAGE_MAP = {
  special: "assets/yatech_energy.jpg",
  video: "assets/yatech_video.jpg",
  energy: "assets/yatech_energy.jpg",
  alarm: "assets/yatech_alarm.jpg",
  access: "assets/yatech_access.jpg",
  network: "assets/yatech_network.jpg",
  fire: "assets/yatech_alarm.jpg",
  mounting: "assets/yatech_network.jpg",
  tools: "assets/yatech_energy.jpg",
  thermal: "assets/yatech_video.jpg",
  equipment: "assets/yatech_alarm.jpg",
  audio: "assets/yatech_access.jpg",
  software: "assets/yatech_network.jpg",
  home: "assets/yatech_energy.jpg"
};

function categoryFallbackImage(categoryId) {
  return CATEGORY_IMAGE_MAP[categoryId] || CATEGORY_IMAGE_MAP.video;
}

function safeImageUrl(raw) {
  const s = String(raw || "").trim();
  if (!s) return "";
  if (/^assets\/[a-zA-Z0-9._-]+$/.test(s)) return s;
  if (/^https?:\/\//i.test(s)) {
    if (s.toLowerCase().includes(BASE_HOST)) return "";
    return s;
  }
  return "";
}

async function mapPool(items, limit, worker) {
  const out = new Array(items.length);
  let cursor = 0;
  const runners = Array.from({ length: Math.min(limit, Math.max(1, items.length)) }, async () => {
    while (true) {
      const idx = cursor++;
      if (idx >= items.length) return;
      out[idx] = await worker(items[idx], idx);
    }
  });
  await Promise.all(runners);
  return out;
}

async function downloadProductImage(rawUrl, productId) {
  if (SKIP_IMAGES) return "";
  const clean = String(rawUrl || "").trim();
  if (!clean) return "";
  if (/^assets\/[a-zA-Z0-9._-]+$/.test(clean)) return clean;
  if (!/^https?:\/\//i.test(clean)) return "";

  const hash = crypto.createHash("sha1").update(String(productId)).digest("hex").slice(0, 12);
  const existingExts = [".webp", ".jpg", ".png"];
  for (const ext of existingExts) {
    const fname = `yatech_${hash}${ext}`;
    if (fs.existsSync(path.join(ASSETS_DIR, fname))) {
      return `assets/${fname}`;
    }
  }

  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), REQUEST_TIMEOUT_MS);
  try {
    const res = await fetch(clean, {
      signal: ctrl.signal,
      headers: {
        "User-Agent": USER_AGENT,
        Accept: "image/jpeg,image/png;q=0.9,image/webp;q=0.5,*/*;q=0.2"
      }
    });
    if (!res.ok) return "";
    const ct = String(res.headers.get("content-type") || "").toLowerCase();
    if (!ct.startsWith("image/")) return "";
    const buf = Buffer.from(await res.arrayBuffer());
    if (!buf.length || buf.length > MAX_IMAGE_BYTES) return "";
    const ext = ct.includes("webp") ? ".webp" : ct.includes("png") ? ".png" : ".jpg";
    fs.mkdirSync(ASSETS_DIR, { recursive: true });
    const fileName = `yatech_${hash}${ext}`;
    fs.writeFileSync(path.join(ASSETS_DIR, fileName), buf);
    return `assets/${fileName}`;
  } catch (_) {
    return "";
  } finally {
    clearTimeout(timer);
  }
}

const DEFAULT_CATEGORIES = [
  {
    id: "special",
    nameUk: "Спецпропозиції",
    nameRu: "Спецпредложения",
    nameEn: "Special Offers",
    emoji: "🎁",
    taglineUk: "Акційні товари, спецціни, розпродаж та уцінка",
    sortOrder: 1,
    visible: true
  },
  {
    id: "energy",
    nameUk: "Енергетичне обладнання",
    nameRu: "Энергетическое оборудование",
    nameEn: "Energy & Backup",
    emoji: "⚡",
    taglineUk: "Інвертори, LiFePO4, BESS, зарядні станції, сонце та генератори",
    sortOrder: 2,
    visible: true
  },
  {
    id: "video",
    nameUk: "Відеоспостереження",
    nameRu: "Видеонаблюдение",
    nameEn: "Video Surveillance",
    emoji: "📹",
    taglineUk: "Камери, реєстратори, PTZ, монітори й аксесуари відеоспостереження",
    sortOrder: 3,
    visible: true
  },
  {
    id: "access",
    nameUk: "Домофони, контроль доступу",
    nameRu: "Домофоны, контроль доступа",
    nameEn: "Intercoms & Access",
    emoji: "🚪",
    taglineUk: "Відеодомофони, термінали обличчя, контролери, замки й турнікети",
    sortOrder: 4,
    visible: true
  },
  {
    id: "network",
    nameUk: "Мережеве обладнання",
    nameRu: "Сетевое оборудование",
    nameEn: "Networking",
    emoji: "📡",
    taglineUk: "Комутатори, роутери, Wi-Fi мости, шафи, патч-корди та PoE",
    sortOrder: 5,
    visible: true
  },
  {
    id: "alarm",
    nameUk: "Сигналізація",
    nameRu: "Сигнализация",
    nameEn: "Alarm Systems",
    emoji: "🚨",
    taglineUk: "Охоронні ПКП, датчики руху, сирени та захист від потопу",
    sortOrder: 6,
    visible: true
  },
  {
    id: "fire",
    nameUk: "Протипожежні системи",
    nameRu: "Пожарная безопасность",
    nameEn: "Fire Safety",
    emoji: "🔥",
    taglineUk: "Пожежні ПКП, модулі, датчики диму, сирени й табло",
    sortOrder: 7,
    visible: true
  },
  {
    id: "mounting",
    nameUk: "Все для монтажу",
    nameRu: "Все для монтажа",
    nameEn: "Mounting & Cables",
    emoji: "🔌",
    taglineUk: "Кабелі, тестери, монтажні бокси, коробки й подовжувачі",
    sortOrder: 8,
    visible: true
  },
  {
    id: "tools",
    nameUk: "Електрика, інструменти",
    nameRu: "Электрика, инструменты",
    nameEn: "Electrical & Tools",
    emoji: "🛠",
    taglineUk: "Ручний і електроінструмент, автомати, щитки й розетки",
    sortOrder: 9,
    visible: true
  },
  {
    id: "thermal",
    nameUk: "Тепловізори, рації, дрони",
    nameRu: "Тепловизоры, рации, дроны",
    nameEn: "Thermal, Radios & Drones",
    emoji: "🔭",
    taglineUk: "Тепловізори, ПНБ, радіостанції, квадрокоптери, приціли й ліхтарі",
    sortOrder: 10,
    visible: true
  },
  {
    id: "equipment",
    nameUk: "Екіпірування",
    nameRu: "Экипировка",
    nameEn: "Gear & Protection",
    emoji: "🛡",
    taglineUk: "Спорядження, захист, кемпінг, медицина, металодетектори та сейфи",
    sortOrder: 11,
    visible: true
  },
  {
    id: "audio",
    nameUk: "Системи озвучування та оповіщення",
    nameRu: "Системы озвучивания и оповещения",
    nameEn: "Audio & PA Systems",
    emoji: "📢",
    taglineUk: "Гучномовці, трансляційні системи й обладнання оповіщення",
    sortOrder: 12,
    visible: true
  },
  {
    id: "software",
    nameUk: "Програмне забезпечення",
    nameRu: "Программное обеспечение",
    nameEn: "Software & Licenses",
    emoji: "💻",
    taglineUk: "Ліцензії VMS, модулі аналітики, контролери та ПЗ для бізнесу",
    sortOrder: 13,
    visible: true
  },
  {
    id: "home",
    nameUk: "Пристрої для дому",
    nameRu: "Устройства для дома",
    nameEn: "Home Devices",
    emoji: "🏠",
    taglineUk: "Освітлення, обігрівачі, очищувачі води, ноутбуки та гаджети",
    sortOrder: 14,
    visible: true
  }
];

const DEFAULT_BRANDS = [
  { id: "hikvision", name: "Hikvision", categories: ["video", "access", "network", "thermal"], noteUk: "Світовий лідер IP-камер, реєстраторів і СКУД", visible: true },
  { id: "dahua", name: "Dahua", categories: ["video", "access", "network", "thermal"], noteUk: "Камери, NVR та домофонія з розумною аналітикою", visible: true },
  { id: "ajax", name: "Ajax", categories: ["alarm", "fire", "video", "home"], noteUk: "Українська легенда розумного захисту", visible: true },
  { id: "u-prox", name: "U-Prox", categories: ["alarm", "access"], noteUk: "Українські бездротові системи охорони та СКУД", visible: true },
  { id: "ezviz", name: "Ezviz", categories: ["video", "access", "home"], noteUk: "Стильні камери для дому, квартири та двору", visible: true },
  { id: "imou", name: "IMOU", categories: ["video", "home"], noteUk: "Домашнє відеоспостереження без складнощів", visible: true },
  { id: "bas-ip", name: "BAS-IP", categories: ["access"], noteUk: "Преміум IP-домофони та панелі виклику", visible: true },
  { id: "dnake", name: "Dnake", categories: ["access"], noteUk: "Сучасні термінали та IP-домофонія", visible: true },
  { id: "zkteco", name: "ZKTeco", categories: ["access"], noteUk: "Біометричні термінали та контроль доступу", visible: true },
  { id: "arny", name: "ARNY", categories: ["access"], noteUk: "Доступні відеодомофони та електрозамки", visible: true },
  { id: "atis", name: "Atis", categories: ["access", "video"], noteUk: "Практична домофонія та аксесуари СКУД", visible: true },
  { id: "commax", name: "Commax", categories: ["access"], noteUk: "Класика перевіреної часом домофонії", visible: true },
  { id: "tiso", name: "TiSO", categories: ["access"], noteUk: "Турнікети й рішення контролю доступу", visible: true },
  { id: "seven-systems", name: "SEVEN Systems", categories: ["access", "alarm"], noteUk: "Блоки живлення, контролери та замки", visible: true },
  { id: "dsc", name: "DSC", categories: ["alarm"], noteUk: "Надійна провідна й гібридна сигналізація", visible: true },
  { id: "jablotron", name: "Jablotron", categories: ["alarm"], noteUk: "Європейська система безпеки для дому та офісу", visible: true },
  { id: "tiras", name: "Tiras", categories: ["alarm", "fire"], noteUk: "Українські охоронні та пожежні ПКП", visible: true },
  { id: "deye", name: "Deye", categories: ["energy"], noteUk: "Гібридні інвертори для резервного живлення", visible: true },
  { id: "dyness", name: "Dyness", categories: ["energy"], noteUk: "LiFePO4 акумулятори для дому й бізнесу", visible: true },
  { id: "ecoflow", name: "EcoFlow", categories: ["energy"], noteUk: "Портативні зарядні станції та сонячні комплекти", visible: true },
  { id: "bluetti", name: "Bluetti", categories: ["energy"], noteUk: "Надійні портативні станції живлення", visible: true },
  { id: "victron", name: "Victron Energy", categories: ["energy"], noteUk: "Професійна енергетика для автономних об'єктів", visible: true },
  { id: "pylontech", name: "Pylontech", categories: ["energy"], noteUk: "Еталонні літієві модулі накопичення енергії", visible: true },
  { id: "growatt", name: "Growatt", categories: ["energy"], noteUk: "Мережеві та гібридні сонячні інвертори", visible: true },
  { id: "solis", name: "Solis", categories: ["energy"], noteUk: "Високоефективні інвертори для СЕС", visible: true },
  { id: "aiko-solar", name: "Aiko Solar", categories: ["energy"], noteUk: "Високоефективні сонячні панелі нового покоління", visible: true },
  { id: "jinko-solar", name: "Jinko Solar", categories: ["energy"], noteUk: "Перевірені PV-модулі для приватних і комерційних СЕС", visible: true },
  { id: "longi", name: "LONGi", categories: ["energy"], noteUk: "Надійні сонячні модулі Tier-1", visible: true },
  { id: "risen", name: "Risen", categories: ["energy"], noteUk: "Сонячні панелі з відмінною генерацією взимку", visible: true },
  { id: "logicpower", name: "LogicPower", categories: ["energy"], noteUk: "ДБЖ, стабілізатори та батареї на кожен день", visible: true },
  { id: "altek", name: "Altek", categories: ["energy"], noteUk: "Сонячні системи та інверторні комплекти", visible: true },
  { id: "ritar", name: "Ritar", categories: ["energy"], noteUk: "Акумулятори та ДБЖ для резерву", visible: true },
  { id: "full-energy", name: "Full Energy", categories: ["energy", "access"], noteUk: "Блоки живлення та АКБ для систем безпеки", visible: true },
  { id: "mikrotik", name: "MikroTik", categories: ["network"], noteUk: "Маршрутизатори й Wi-Fi для тих, хто любить контроль", visible: true },
  { id: "ubiquiti", name: "Ubiquiti", categories: ["network"], noteUk: "UniFi точки доступу, мости та маршрутизатори", visible: true },
  { id: "ruijie", name: "Ruijie", categories: ["network"], noteUk: "Корпоративні комутатори й хмарні точки доступу", visible: true },
  { id: "reyee", name: "Reyee", categories: ["network"], noteUk: "Швидкі Mesh Wi-Fi та PoE-свічі з додатком", visible: true },
  { id: "utepo", name: "Utepo", categories: ["network"], noteUk: "Спеціалізовані PoE-комутатори для камер", visible: true },
  { id: "tp-link", name: "TP-Link", categories: ["network"], noteUk: "Надійні роутери, адаптери й свічі для дому", visible: true },
  { id: "hikmicro", name: "Hikmicro", categories: ["thermal"], noteUk: "Професійні тепловізори та монокуляри", visible: true },
  { id: "nitecore", name: "Nitecore", categories: ["thermal", "energy"], noteUk: "Потужні ліхтарі та портативні зарядні рішення", visible: true },
  { id: "yato", name: "Yato", categories: ["tools"], noteUk: "Надійний ручний і монтажний інструмент", visible: true },
  { id: "bosch", name: "Bosch", categories: ["tools"], noteUk: "Електроінструмент і вимірювальна техніка", visible: true },
  { id: "makita", name: "Makita", categories: ["tools"], noteUk: "Акумуляторний та мережевий електроінструмент", visible: true },
  { id: "schneider", name: "Schneider Electric", categories: ["tools", "energy"], noteUk: "Автоматика, щитки та захист електромереж", visible: true }
];

// Real verified Ukrainian catalog endpoints on viatec.ua (all 14 sections + specials + discounted markdowns)
const PUBLIC_CATEGORY_PATHS = [
  // Energy & Backup
  { id: "energy", slug: "invertori", label: "Інвертори", limit: 18 },
  { id: "energy", slug: "litievi-akumuliatori", label: "Літієві акумулятори", limit: 18 },
  { id: "energy", slug: "sistemi-nakopichennia-energii", label: "Системи накопичення BESS", limit: 14 },
  { id: "energy", slug: "avtonomni-sistemi-zhivlennia", label: "Автономні системи", limit: 14 },
  { id: "energy", slug: "equipment-batteries", label: "Акумулятори", limit: 14 },
  { id: "energy", slug: "zariadnie-ustroistva", label: "Зарядні станції", limit: 18 },
  { id: "energy", slug: "avto-zariadni-pristroi", label: "Зарядні для електромобілів", limit: 14 },
  { id: "energy", slug: "soniachni-paneli", label: "Сонячні панелі", limit: 16 },
  { id: "energy", slug: "kontroleri", label: "Контролери заряду", limit: 12 },
  { id: "energy", slug: "soniachni-aksesuari", label: "Аксесуари для СЕС", limit: 12 },
  { id: "energy", slug: "soniachnii-kabel", label: "Кабель для СЕС", limit: 12 },
  { id: "energy", slug: "kriplennia-soniachnih-panelei", label: "Кріплення СЕС", limit: 12 },
  { id: "energy", slug: "generatori", label: "Генератори", limit: 16 },
  { id: "energy", slug: "batareiki-ta-akumuliatori", label: "Батарейки", limit: 12 },
  { id: "energy", slug: "poverbanki", label: "Повербанки та кабелі", limit: 16 },
  { id: "energy", slug: "istochniki-bespereboinogo-pitania-220v", label: "ДБЖ та стабілізатори", limit: 16 },
  { id: "energy", slug: "istochniki-bespereboinogo-pitania-12-24v", label: "ДБЖ 12-24В", limit: 14 },
  { id: "energy", slug: "zariadni-pristroi-dlia-akumuliatoriv", label: "Зарядні для АКБ", limit: 12 },
  { id: "energy", slug: "equipment-power-supply", label: "Блоки живлення", limit: 14 },
  { id: "energy", slug: "discounted-zariadnie-ustroistva", label: "Зарядні станції", condition: "DISCOUNTED", limit: 16 },
  { id: "energy", slug: "discounted-invertori", label: "Інвертори", condition: "DISCOUNTED", limit: 12 },
  { id: "energy", slug: "discounted-litievi-akumuliatori", label: "Літієві акумулятори", condition: "DISCOUNTED", limit: 12 },
  { id: "energy", slug: "discounted-poverbanki", label: "Повербанки", condition: "DISCOUNTED", limit: 12 },
  // Video Surveillance
  { id: "video", slug: "cameras", label: "Камери", limit: 18 },
  { id: "video", slug: "dvr", label: "Реєстратори", limit: 16 },
  { id: "video", slug: "ptz", label: "PTZ-камери", limit: 14 },
  { id: "video", slug: "display-monitors", label: "Монітори та дисплеї", limit: 14 },
  { id: "video", slug: "komplekti-videonabludenia", label: "Комплекти відео", limit: 12 },
  { id: "video", slug: "bracket", label: "Кронштейни", limit: 12 },
  { id: "video", slug: "hdd", label: "Жорсткі диски", limit: 12 },
  { id: "video", slug: "lens", label: "Об'єктиви", limit: 10 },
  { id: "video", slug: "microphone", label: "Мікрофони", limit: 12 },
  { id: "video", slug: "keyboard", label: "Пульти керування", limit: 10 },
  { id: "video", slug: "vibuhozahisheni-kameri", label: "Вибухозахищені камери", limit: 12 },
  { id: "video", slug: "termal-ptz", label: "Тепловізійні PTZ", limit: 10 },
  { id: "video", slug: "komputeri", label: "Комп'ютери", limit: 12 },
  { id: "video", slug: "discounted-cameras", label: "Камери", condition: "DISCOUNTED", limit: 16 },
  { id: "video", slug: "discounted-dvr", label: "Реєстратори", condition: "DISCOUNTED", limit: 12 },
  { id: "video", slug: "discounted-display-monitors", label: "Монітори та дисплеї", condition: "DISCOUNTED", limit: 10 },
  // Intercoms & Access Control
  { id: "access", slug: "video-intercoms", label: "Відеодомофони", limit: 16 },
  { id: "access", slug: "intercom-kits", label: "Комплекти домофонії", limit: 14 },
  { id: "access", slug: "vto", label: "Панелі виклику", limit: 14 },
  { id: "access", slug: "vth", label: "Монітори домофону", limit: 14 },
  { id: "access", slug: "intercom", label: "Аудіодомофони", limit: 10 },
  { id: "access", slug: "access-terminal", label: "Термінали", limit: 16 },
  { id: "access", slug: "access-controller", label: "Контролери СКУД", limit: 14 },
  { id: "access", slug: "access-reader", label: "Зчитувачі", limit: 14 },
  { id: "access", slug: "access-control-button", label: "Кнопки виходу", limit: 12 },
  { id: "access", slug: "access-control-lock", label: "Замки", limit: 14 },
  { id: "access", slug: "access-cart", label: "Картки та брелоки", limit: 12 },
  { id: "access", slug: "access-turnstile", label: "Турнікети", limit: 12 },
  { id: "access", slug: "access-closer", label: "Доводчики", limit: 12 },
  { id: "access", slug: "parking-systems", label: "Парковки та шлагбауми", limit: 10 },
  { id: "access", slug: "intercom-accessories", label: "Аксесуари домофонії", limit: 10 },
  { id: "access", slug: "access-accessories", label: "Аксесуари СКУД", limit: 10 },
  { id: "access", slug: "discounted-video-intercoms", label: "Відеодомофони", condition: "DISCOUNTED", limit: 12 },
  { id: "access", slug: "discounted-access-terminal", label: "Термінали", condition: "DISCOUNTED", limit: 12 },
  // Networking
  { id: "network", slug: "switches", label: "Комутатори", limit: 18 },
  { id: "network", slug: "network-routers", label: "Маршрутизатори", limit: 16 },
  { id: "network", slug: "wi-fi-mosti", label: "Wi-Fi мости", limit: 14 },
  { id: "network", slug: "network-ap", label: "Точки доступу", limit: 16 },
  { id: "network", slug: "network-injectors", label: "Інжектори та конвертори", limit: 12 },
  { id: "network", slug: "modemi", label: "Модеми", limit: 12 },
  { id: "network", slug: "network-storage", label: "Мережеві сховища NAS", limit: 10 },
  { id: "network", slug: "network-EoC", label: "EoC обладнання", limit: 10 },
  { id: "network", slug: "shkafi", label: "Серверні шафи", limit: 12 },
  { id: "network", slug: "setevie-aksessuari", label: "Мережеві аксесуари", limit: 12 },
  { id: "network", slug: "patch-kordi-45", label: "Патч-корди", limit: 12 },
  { id: "network", slug: "discounted-switches", label: "Комутатори", condition: "DISCOUNTED", limit: 12 },
  { id: "network", slug: "discounted-network-routers", label: "Маршрутизатори", condition: "DISCOUNTED", limit: 12 },
  // Alarms
  { id: "alarm", slug: "alarm-ppk", label: "Охоронні ПКП", limit: 16 },
  { id: "alarm", slug: "alarm-detector", label: "Сповіщувачі", limit: 16 },
  { id: "alarm", slug: "alarm-siren", label: "Охоронні сирени", limit: 12 },
  { id: "alarm", slug: "alarm-key", label: "Брелоки та клавіатури", limit: 12 },
  { id: "alarm", slug: "alarm-accessories", label: "Аксесуари охорони", limit: 12 },
  { id: "alarm", slug: "startovi-paketi", label: "Стартові комплекти", limit: 12 },
  { id: "alarm", slug: "zashita-ot-potopa", label: "Захист від потопу", limit: 14 },
  { id: "alarm", slug: "discounted-alarm-ppk", label: "Охоронні ПКП", condition: "DISCOUNTED", limit: 12 },
  { id: "alarm", slug: "discounted-alarm-detector", label: "Сповіщувачі", condition: "DISCOUNTED", limit: 12 },
  // Fire Safety
  { id: "fire", slug: "pozharnie-priemno-kontrolnie-pribori", label: "Пожежні ПКП", limit: 16 },
  { id: "fire", slug: "pozharnie-systemi-i-tablo", label: "Сирени і табло", limit: 14 },
  { id: "fire", slug: "moduli-ppkp", label: "Модулі ППКП", limit: 12 },
  { id: "fire", slug: "discounted-pozharnaia-signalizacia", label: "Пожежні системи", condition: "DISCOUNTED", limit: 10 },
  // Mounting & Cables
  { id: "mounting", slug: "equipment-cable", label: "Кабель", limit: 16 },
  { id: "mounting", slug: "equipment-testers", label: "Тестери мереж", limit: 14 },
  { id: "mounting", slug: "boksi-montazhni", label: "Монтажні бокси", limit: 14 },
  { id: "mounting", slug: "rozpodilchi-korobki", label: "Розподільчі коробки", limit: 12 },
  { id: "mounting", slug: "mounting-kit", label: "Кріплення", limit: 12 },
  { id: "mounting", slug: "mounting-equipment", label: "Монтажне обладнання", limit: 12 },
  { id: "mounting", slug: "montazh-optiki", label: "Монтаж оптики", limit: 12 },
  { id: "mounting", slug: "display-bracket", label: "Кронштейни для ТВ", limit: 12 },
  { id: "mounting", slug: "CCTV-IR", label: "ІЧ-прожектори", limit: 10 },
  { id: "mounting", slug: "setevie-udleniteli", label: "Мережеві подовжувачі", limit: 12 },
  { id: "mounting", slug: "discounted-boksi-montazhni", label: "Монтажні бокси", condition: "DISCOUNTED", limit: 10 },
  // Electrical & Tools (including ladders drabini!)
  { id: "tools", slug: "ruchnii-instrument", label: "Ручний інструмент", limit: 16 },
  { id: "tools", slug: "elektroinstrumenti", label: "Електроінструменти", limit: 16 },
  { id: "tools", slug: "drabini", label: "Драбини та стремянки", limit: 16 },
  { id: "tools", slug: "avtomatichni-vimikachi", label: "Автоматичні вимикачі", limit: 14 },
  { id: "tools", slug: "rozpodilni-shitki", label: "Розподільчі щитки", limit: 12 },
  { id: "tools", slug: "rozetki-vimikachi", label: "Розетки та вимикачі", limit: 14 },
  { id: "tools", slug: "sadovii-instrument", label: "Садовий інструмент", limit: 14 },
  { id: "tools", slug: "pini-germetiki", label: "Піни та герметики", limit: 10 },
  { id: "tools", slug: "ziz", label: "Спецодяг та ЗІЗ", limit: 12 },
  { id: "tools", slug: "chistiachi-zasobi", label: "Чистячі засоби", limit: 10 },
  { id: "tools", slug: "discounted-elektroinstrumenti", label: "Електроінструменти", condition: "DISCOUNTED", limit: 12 },
  // Thermal, Radios & Drones
  { id: "thermal", slug: "termal-handheld", label: "Тепловізори", limit: 16 },
  { id: "thermal", slug: "pribori-nichnogo-bachennia", label: "Прилади нічного бачення", limit: 14 },
  { id: "thermal", slug: "aksesuari-dlia-pnb", label: "Аксесуари для ПНБ", limit: 12 },
  { id: "thermal", slug: "radiostancii", label: "Радіостанції", limit: 16 },
  { id: "thermal", slug: "kvadrokopteri", label: "Квадрокоптери", limit: 16 },
  { id: "thermal", slug: "akumuliatori-droniv", label: "Акумулятори для дронів", limit: 12 },
  { id: "thermal", slug: "termal-cameras", label: "Тепловізійні камери", limit: 14 },
  { id: "thermal", slug: "pricili", label: "Приціли/цілевказівники", limit: 12 },
  { id: "thermal", slug: "discounted-termal-handheld", label: "Тепловізори", condition: "DISCOUNTED", limit: 12 },
  { id: "thermal", slug: "discounted-radiostancii", label: "Радіостанції", condition: "DISCOUNTED", limit: 10 },
  { id: "thermal", slug: "discounted-kvadrokopteri", label: "Квадрокоптери", condition: "DISCOUNTED", limit: 10 },
  // Equipment & Gear (full tree matching screenshot!)
  { id: "equipment", slug: "ekipiruvannia", label: "Екіпірування", limit: 16 },
  { id: "equipment", slug: "bronepliti", label: "Бронеплити", limit: 14 },
  { id: "equipment", slug: "plitonoski", label: "Плитоноски", limit: 14 },
  { id: "equipment", slug: "reb", label: "РЕБ", limit: 12 },
  { id: "equipment", slug: "sproriadzhennia", label: "Спорядження", limit: 14 },
  { id: "equipment", slug: "sholomi", label: "Шоломи та аксесуари", limit: 14 },
  { id: "equipment", slug: "zasobi-individualnogo-zahistu", label: "Засоби захисту", limit: 14 },
  { id: "equipment", slug: "medicina", label: "Медицина", limit: 12 },
  { id: "equipment", slug: "lihtari", label: "Ліхтарі", limit: 16 },
  { id: "equipment", slug: "multituli", label: "Мультитули, ножі", limit: 14 },
  { id: "equipment", slug: "kemping", label: "Кемпінг", limit: 14 },
  { id: "equipment", slug: "metalodetektori", label: "Металодетектори", limit: 12 },
  { id: "equipment", slug: "metalodotektor", label: "Металодетектори", limit: 12 },
  { id: "equipment", slug: "mobilni-boksi", label: "Мобільні бокси", limit: 12 },
  { id: "equipment", slug: "seifi", label: "Сейфи", limit: 12 },
  { id: "equipment", slug: "pnevmatichna-zbroia", label: "Пневматика", limit: 12 },
  { id: "equipment", slug: "discounted-ekipiruvannia", label: "Екіпірування", condition: "DISCOUNTED", limit: 14 },
  // Audio & PA Systems
  { id: "audio", slug: "systemi-ozvuchuvannia", label: "Системи озвучування", limit: 18 },
  { id: "audio", slug: "analogovi-guchnomovci", label: "Гучномовці", limit: 16 },
  { id: "audio", slug: "discounted-systemi-ozvuchuvannia", label: "Системи озвучування", condition: "DISCOUNTED", limit: 12 },
  // Software & Licenses
  { id: "software", slug: "programne-zabezpechennia", label: "Програмне забезпечення", limit: 18 },
  { id: "software", slug: "programnoe-obespechenie", label: "Ліцензії ПЗ", limit: 14 },
  { id: "software", slug: "kontroleri", label: "Контролери та ліцензії", limit: 12 },
  // Home Devices
  { id: "home", slug: "for-home", label: "Пристрої для дому", limit: 16 },
  { id: "home", slug: "osvitlennia", label: "Освітлення", limit: 16 },
  { id: "home", slug: "obigrivachi", label: "Обігрівачі", limit: 14 },
  { id: "home", slug: "ochishuvachi-dlia-vodi", label: "Очищувачі води", limit: 12 },
  { id: "home", slug: "noutbuki", label: "Ноутбуки та планшети", limit: 14 },
  { id: "home", slug: "elektrovelosipedi", label: "Електровелосипеди", limit: 12 },
  { id: "home", slug: "printeri-3d", label: "3D-принтери", limit: 12 },
  { id: "home", slug: "discounted-for-home", label: "Пристрої для дому", condition: "DISCOUNTED", limit: 12 },
  { id: "home", slug: "discounted-osvitlennia", label: "Освітлення", condition: "DISCOUNTED", limit: 10 }
];

// Compact curated fallback in case remote source is unreachable
const CURATED_PRODUCTS = [
  {
    id: "yt_ajax_hub2",
    sku: "AJX-HUB2-4G",
    title: "Централь охорони Ajax Hub 2 Plus",
    categoryId: "alarm",
    subCategory: "Охоронні ПКП",
    brandId: "ajax",
    brandName: "Ajax",
    priceUah: 13999,
    currency: "UAH",
    availability: "IN_STOCK",
    condition: "NEW",
    summary: "Керує безпекою через Ethernet, Wi-Fi та дві SIM-карти LTE.",
    description: "Флагманський мозок системи Ajax: підтримує до 200 пристроїв, фотопідтвердження тривог за 9 секунд і працює без світла до 15 годин.",
    specs: [
      { label: "Макс. пристроїв", value: "до 200" },
      { label: "Канали зв'язку", value: "Ethernet, Wi-Fi, 2×LTE" },
      { label: "Автономність", value: "до 15 год" }
    ],
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: true
  },
  {
    id: "yt_hik_ip4mp",
    sku: "HIK-2CD2043G2",
    title: "IP-камера Hikvision 4 МП AcuSense (PoE)",
    categoryId: "video",
    subCategory: "Камери",
    brandId: "hikvision",
    brandName: "Hikvision",
    priceUah: 4250,
    currency: "UAH",
    availability: "IN_STOCK",
    condition: "NEW",
    summary: "Розпізнає людей і авто, нічне підсвічування до 40 м.",
    description: "Всепогодна циліндрична камера IP67 з мікрофоном і розумним детектором AcuSense.",
    specs: [
      { label: "Роздільна здатність", value: "4 МП" },
      { label: "Захист", value: "IP67" },
      { label: "Живлення", value: "PoE / 12V DC" }
    ],
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: true
  },
  {
    id: "yt_deye_6kw",
    sku: "DEYE-SUN-6K",
    title: "Гібридний інвертор Deye 6 кВт (48V)",
    categoryId: "energy",
    subCategory: "Інвертори",
    brandId: "deye",
    brandName: "Deye",
    priceUah: 49900,
    currency: "UAH",
    availability: "IN_STOCK",
    condition: "NEW",
    summary: "2 MPPT-трекери, робота з LiFePO4, Wi-Fi моніторинг.",
    description: "Тягне котел, холодильник, світло й кавомашину. Швидке перемикання на резерв.",
    specs: [
      { label: "Потужність", value: "6 кВт" },
      { label: "Напруга АКБ", value: "48 В" },
      { label: "MPPT", value: "2 трекери" }
    ],
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: true
  },
  {
    id: "yt_mikrotik_hapax2",
    sku: "MTK-HAP-AX2",
    title: "Роутер MikroTik hAP ax² (Wi-Fi 6)",
    categoryId: "network",
    subCategory: "Маршрутизатори",
    brandId: "mikrotik",
    brandName: "MikroTik",
    priceUah: 4299,
    currency: "UAH",
    availability: "IN_STOCK",
    condition: "NEW",
    summary: "Wi-Fi 6, 5×Gigabit LAN, PoE In/Out, RouterOS v7.",
    description: "Тягне VPN, роздільні мережі та гігабіт без перегріву.",
    specs: [
      { label: "Wi-Fi", value: "Wi-Fi 6 (AX)" },
      { label: "Порти", value: "5 × 1 Гбіт/с" }
    ],
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: true
  }
];

function guessBrand(title, brandsList) {
  const low = String(title || "").toLowerCase();
  for (const b of brandsList) {
    if (low.includes(b.name.toLowerCase()) || low.includes(b.id.replace(/-/g, " "))) {
      return b;
    }
  }
  return { id: "partner", name: "YaTech", categories: [] };
}

function registerBrand(brandsMap, name, categoryId) {
  const clean = scrubSupplier(name).slice(0, 48);
  if (!clean || /^yatech$/i.test(clean)) return { id: "partner", name: "YaTech", categories: [] };
  const low = clean.toLowerCase();
  for (const b of brandsMap.values()) {
    if (b.name.toLowerCase() === low) {
      if (categoryId && Array.isArray(b.categories) && !b.categories.includes(categoryId)) {
        b.categories.push(categoryId);
      }
      return b;
    }
  }
  const id = slugifyId(clean);
  const created = {
    id,
    name: clean,
    categories: categoryId ? [categoryId] : [],
    noteUk: "Партнерський бренд каталогу YaTech",
    visible: true
  };
  brandsMap.set(id, created);
  return created;
}

async function fetchHtml(url, timeoutMs = REQUEST_TIMEOUT_MS) {
  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), timeoutMs);
  try {
    const res = await fetch(url, {
      signal: ctrl.signal,
      headers: {
        "User-Agent": USER_AGENT,
        "Accept-Language": "uk,ru;q=0.9,en;q=0.8",
        Accept: "text/html,application/xhtml+xml"
      }
    });
    if (!res.ok) return "";
    return await res.text();
  } catch (_) {
    return "";
  } finally {
    clearTimeout(timer);
  }
}

function parseAvailability(rawAvail, price) {
  const availStr = String(rawAvail || "").toLowerCase();
  if (availStr.includes("instock")) return "IN_STOCK";
  if (availStr.includes("preorder") || availStr.includes("backorder")) return "ON_ORDER";
  if (availStr.includes("outofstock") || availStr.includes("soldout")) return "OUT_OF_STOCK";
  return price > 0 ? "IN_STOCK" : "ASK";
}

function extractDomProductsFromHtml(html, catDef, brandsMap, maxItems) {
  const found = [];
  if (!html) return found;
  const blocks = html.split(/<li[^>]*class=["'][^"']*categories__item[^"']*["']/i).slice(1);
  for (const rawBlock of blocks) {
    const endIdx = rawBlock.indexOf("</li>");
    const block = endIdx >= 0 ? rawBlock.slice(0, endIdx) : rawBlock.slice(0, 4000);
    const openEnd = block.indexOf(">");
    if (openEnd < 0) continue;
    const attrs = block.slice(0, openEnd);

    const codeMatch = attrs.match(/data-code=["']([^"']+)["']/i);
    const priceMatch = attrs.match(/data-price=["']([^"']+)["']/i);
    const dataTitleMatch = attrs.match(/data-title=["']([^"']+)["']/i);
    const dataModelMatch = attrs.match(/data-model=["']([^"']+)["']/i);

    const linkMatch = block.match(/<a[^>]*href=["'](https?:\/\/viatec\.ua\/product\/[^"']+|\/product\/[^"']+)["'][^>]*class=["'][^"']*categories__item-link[^"']*["'][^>]*>([\s\S]*?)<\/a>/i)
      || block.match(/<a[^>]*class=["'][^"']*categories__item-link[^"']*["'][^>]*href=["'](https?:\/\/viatec\.ua\/product\/[^"']+|\/product\/[^"']+)["'][^>]*>([\s\S]*?)<\/a>/i);
    const imgWrapMatch = block.match(/<a[^>]*href=["'](https?:\/\/viatec\.ua\/product\/[^"']+|\/product\/[^"']+)["'][^>]*class=["'][^"']*categories__item-img-wrapper[^"']*["']/i);
    const imgMatch = block.match(/<img[^>]*class=["'][^"']*categories__item-img[^"']*["'][^>]*src=["']([^"']+)["']/i);

    const rawLinkTitle = linkMatch ? decodeHtml(linkMatch[2]) : "";
    const fallbackTitle = [dataTitleMatch ? decodeHtml(dataTitleMatch[1]) : "", dataModelMatch ? decodeHtml(dataModelMatch[1]) : ""].filter(Boolean).join(" ");
    const title = scrubSupplier(rawLinkTitle || fallbackTitle);
    if (!title || title.length < 3) continue;

    const sku = scrubSupplier(decodeHtml(codeMatch ? codeMatch[1] : "")).slice(0, 32);
    const rawPrice = Number(String(priceMatch ? priceMatch[1] : "").replace(/[^\d.]/g, ""));
    let detailUrl = linkMatch ? linkMatch[1] : (imgWrapMatch ? imgWrapMatch[1] : "");
    if (detailUrl.startsWith("/")) detailUrl = `${BASE_URL}${detailUrl}`;

    let rawImg = imgMatch ? imgMatch[1].trim() : "";
    if (rawImg.startsWith("/")) rawImg = `${BASE_URL}${rawImg}`;

    const isDiscountedCard = /categories__item-attention-label--discount|Уцінка|Уценка/i.test(block) ||
      catDef.condition === "DISCOUNTED" ||
      /^discounted-/i.test(String(catDef.slug || ""));
    const isSpecialCard = Boolean(catDef.isSpecial) ||
      /data-special-offer=["']speccina["']|Спецціна|Спеццена/i.test(block);

    let availability = "ASK";
    if (/card-header__card-status--in-stock|В наявності|В наличии/i.test(block)) {
      availability = "IN_STOCK";
    } else if (/preorder|backorder|під замовлення|под заказ/i.test(block)) {
      availability = "ON_ORDER";
    } else if (/out-of-stock|немає в наявності|нет в наличии/i.test(block)) {
      availability = "OUT_OF_STOCK";
    } else if (Number.isFinite(rawPrice) && rawPrice > 0) {
      availability = "IN_STOCK";
    }

    const brandObj = guessBrand(title, Array.from(brandsMap.values()));
    const stableKey = sku || detailUrl || `${catDef.id}_${title}`;

    found.push({
      id: safePublicId("yt_vt", stableKey),
      sku,
      title: title.slice(0, 120),
      categoryId: catDef.id,
      subCategory: scrubSupplier(catDef.label || "Спецціна").slice(0, 60),
      brandId: brandObj.id,
      brandName: brandObj.name,
      priceUah: Number.isFinite(rawPrice) && rawPrice > 0 ? Math.round(rawPrice) : null,
      currency: "UAH",
      availability,
      condition: isDiscountedCard ? "DISCOUNTED" : "NEW",
      summary: isDiscountedCard && isSpecialCard
        ? "Спецціна • Уцінка"
        : (isSpecialCard ? "Спецціна • Акційна пропозиція" : (catDef.label || "")),
      description: "",
      specs: [],
      _rawImageUrl: rawImg,
      _detailUrl: detailUrl,
      imageUrl: safeImageUrl(rawImg),
      origin: "AUTO",
      isPublished: true,
      isLinkApproved: false,
      isFeatured: found.length < 2 && isSpecialCard && rawPrice > 0,
      isSpecial: isSpecialCard
    });
    if (found.length >= maxItems) break;
  }
  return found;
}

function extractProductsFromHtml(html, catDef, brandsMap) {
  const found = [];
  if (!html) return found;
  const maxItems = catDef.limit || MAX_PER_SUBCATEGORY;

  const ldMatches = html.match(/<script[^>]*type=["']application\/ld\+json["'][^>]*>([\s\S]*?)<\/script>/gi) || [];
  for (const rawBlock of ldMatches) {
    const inner = rawBlock.replace(/^<script[^>]*>/i, "").replace(/<\/script>$/i, "").trim();
    try {
      const parsed = JSON.parse(inner);
      let list = [];
      let subLabel = catDef.label || "";
      if (Array.isArray(parsed)) {
        list = parsed;
      } else if (parsed && parsed["@type"] === "CollectionPage" && parsed.mainEntity) {
        subLabel = scrubSupplier(decodeHtml(parsed.mainEntity.name || subLabel));
        if (Array.isArray(parsed.mainEntity.itemListElement)) {
          list = parsed.mainEntity.itemListElement.map((x) => (x && x.item ? x.item : x));
        }
      } else if (parsed && parsed["@type"] === "ItemList" && Array.isArray(parsed.itemListElement)) {
        list = parsed.itemListElement.map((x) => (x && x.item ? x.item : x));
      } else if (parsed && parsed["@type"] === "Product") {
        list = [parsed];
      }

      for (const node of list) {
        if (!node || typeof node !== "object") continue;
        if (node["@type"] !== "Product") continue;
        const title = scrubSupplier(decodeHtml(node.name || ""));
        if (!title || title.length < 4) continue;
        const offers = Array.isArray(node.offers) ? node.offers[0] : (node.offers || {});
        const rawPrice = Number(String(offers.price || "").replace(/[^\d.]/g, ""));
        const sku = scrubSupplier(decodeHtml(offers.sku || node.sku || node.mpn || "")).slice(0, 32);
        const rawBrand = node.brand && (typeof node.brand === "string" ? node.brand : node.brand.name);
        const brandObj = rawBrand
          ? registerBrand(brandsMap, rawBrand, catDef.id)
          : guessBrand(title, Array.from(brandsMap.values()));
        const imgRaw = Array.isArray(node.image) ? node.image[0] : node.image;
        const detailUrl = typeof node["@id"] === "string" && /^https:\/\/viatec\.ua\/product\//i.test(node["@id"])
          ? node["@id"]
          : "";
        const stableKey = sku || detailUrl || `${catDef.id}_${title}`;

        const itemCondition =
          catDef.condition === "DISCOUNTED" || /^discounted-/i.test(String(catDef.slug || ""))
            ? "DISCOUNTED"
            : "NEW";

        found.push({
          id: safePublicId("yt_vt", stableKey),
          sku,
          title: title.slice(0, 120),
          categoryId: catDef.id,
          subCategory: subLabel.slice(0, 60),
          brandId: brandObj.id,
          brandName: brandObj.name,
          priceUah: Number.isFinite(rawPrice) && rawPrice > 0 ? Math.round(rawPrice) : null,
          currency: "UAH",
          availability: parseAvailability(offers.availability, rawPrice),
          condition: itemCondition,
          summary: scrubSupplier(decodeHtml(node.description || "")).slice(0, 180) || subLabel,
          description: scrubSupplier(decodeHtml(node.description || "")).slice(0, 900),
          specs: [],
          _rawImageUrl: String(imgRaw || "").trim(),
          _detailUrl: detailUrl,
          imageUrl: safeImageUrl(imgRaw),
          origin: "AUTO",
          isPublished: true,       // Visible on storefront with local photo & specs
          isLinkApproved: false,   // External link strictly locked until admin review
          isFeatured: found.length === 0 && rawPrice > 0 && itemCondition !== "DISCOUNTED",
          isSpecial: Boolean(catDef.isSpecial)
        });
        if (found.length >= maxItems) break;
      }
    } catch (_) {}
    if (found.length >= maxItems) break;
  }

  if (found.length === 0) {
    return extractDomProductsFromHtml(html, catDef, brandsMap, maxItems);
  }
  return found;
}

function extractProductSpecs(html) {
  const specs = [];
  if (!html) return specs;
  const itemRegex = /<div[^>]*class=["'][^"']*card-tabs__characteristic-content-item[^"']*["'][^>]*>\s*<span[^>]*>([\s\S]*?)<\/span>\s*<span[^>]*>([\s\S]*?)<\/span>/gi;
  let m;
  const seen = new Set();
  while ((m = itemRegex.exec(html)) !== null && specs.length < 16) {
    const label = scrubSupplier(decodeHtml(m[1])).slice(0, 64);
    const value = scrubSupplier(decodeHtml(m[2])).slice(0, 140);
    if (!label || !value) continue;
    const key = label.toLowerCase();
    if (seen.has(key)) continue;
    seen.add(key);
    specs.push({ label, value });
  }
  return specs;
}

function extractDetailJsonLd(html) {
  if (!html) return null;
  const ldMatches = html.match(/<script[^>]*type=["']application\/ld\+json["'][^>]*>([\s\S]*?)<\/script>/gi) || [];
  for (const rawBlock of ldMatches) {
    const inner = rawBlock.replace(/^<script[^>]*>/i, "").replace(/<\/script>$/i, "").trim();
    try {
      const parsed = JSON.parse(inner);
      if (parsed && parsed["@type"] === "ItemPage" && parsed.mainEntity) {
        return parsed.mainEntity;
      }
      if (parsed && parsed["@type"] === "Product") return parsed;
    } catch (_) {}
  }
  return null;
}

async function enrichProductDetail(item, brandsMap) {
  if (SKIP_DETAILS || !item._detailUrl) return;
  const html = await fetchHtml(item._detailUrl, DETAIL_TIMEOUT_MS);
  if (!html) return;

  const specs = extractProductSpecs(html);
  if (specs.length > 0) {
    item.specs = specs;
  }

  const prod = extractDetailJsonLd(html);
  if (prod) {
    const rawBrand = prod.brand && (typeof prod.brand === "string" ? prod.brand : prod.brand.name);
    if (rawBrand) {
      const b = registerBrand(brandsMap, rawBrand, item.categoryId);
      if (b && b.id !== "partner") {
        item.brandId = b.id;
        item.brandName = b.name;
      }
    }
    const desc = scrubSupplier(decodeHtml(prod.description || ""));
    if (desc && desc.length > (item.description || "").length) {
      item.description = desc.slice(0, 900);
    }
    const offers = Array.isArray(prod.offers) ? prod.offers[0] : prod.offers;
    if (offers) {
      const pVal = Number(String(offers.price || "").replace(/[^\d.]/g, ""));
      if (Number.isFinite(pVal) && pVal > 0) item.priceUah = Math.round(pVal);
      item.availability = parseAvailability(offers.availability, pVal || item.priceUah || 0);
      if (!item.sku && offers.sku) item.sku = scrubSupplier(decodeHtml(offers.sku)).slice(0, 32);
    }
  }

  if (specs.length > 0) {
    const topSpecLine = specs.slice(0, 3).map((s) => `${s.label}: ${s.value}`).join(" • ");
    if (!item.summary || item.summary === item.subCategory || item.summary.length < 24) {
      item.summary = topSpecLine.slice(0, 180);
    }
    if (!item.description || item.description.length < 40) {
      item.description = specs.map((s) => `${s.label}: ${s.value}`).join("\n").slice(0, 900);
    }
  }
}

async function readPreviousCatalog() {
  try {
    if (fs.existsSync(OUT_FILE)) {
      const raw = JSON.parse(fs.readFileSync(OUT_FILE, "utf8"));
      if (raw && Array.isArray(raw.products) && raw.products.length > 0) return raw;
    }
  } catch (_) {}
  try {
    const ctrl = new AbortController();
    const timer = setTimeout(() => ctrl.abort(), 8000);
    try {
      const res = await fetch(REMOTE_FALLBACK_URL, {
        signal: ctrl.signal,
        headers: { "User-Agent": USER_AGENT }
      });
      if (res.ok) {
        const raw = await res.json();
        if (raw && Array.isArray(raw.products) && raw.products.length > 0) return raw;
      }
    } finally {
      clearTimeout(timer);
    }
  } catch (_) {}
  return null;
}

function sanitizeSpecs(rawSpecs) {
  if (!Array.isArray(rawSpecs)) return [];
  const out = [];
  for (const s of rawSpecs) {
    if (!s || typeof s !== "object") continue;
    const label = scrubSupplier(s.label || "").slice(0, 64);
    const value = scrubSupplier(s.value || "").slice(0, 140);
    if (label && value) out.push({ label, value });
    if (out.length >= 16) break;
  }
  return out;
}

function sanitizeCatalog(catalog, brandsMap) {
  const cleanProducts = [];
  const seen = new Set();
  for (const p of catalog.products || []) {
    if (!p || !p.title) continue;
    const title = scrubSupplier(p.title);
    const key = (p.id || title.toLowerCase()).trim();
    if (!title || seen.has(key)) continue;
    seen.add(key);
    cleanProducts.push({
      id: p.id || safePublicId("yt", title),
      sku: scrubSupplier(p.sku || ""),
      title,
      categoryId: p.categoryId || "video",
      subCategory: scrubSupplier(p.subCategory || "").slice(0, 60),
      brandId: p.brandId || "partner",
      brandName: scrubSupplier(p.brandName || "YaTech") || "YaTech",
      priceUah: typeof p.priceUah === "number" && p.priceUah > 0 ? Math.round(p.priceUah) : null,
      currency: "UAH",
      availability: ["IN_STOCK", "ON_ORDER", "ASK", "OUT_OF_STOCK"].includes(p.availability)
        ? p.availability
        : "ASK",
      condition: ["NEW", "USED", "DISCOUNTED"].includes(p.condition)
        ? p.condition
        : "NEW",
      summary: scrubSupplier(p.summary || ""),
      description: scrubSupplier(p.description || ""),
      specs: sanitizeSpecs(p.specs),
      imageUrl: safeImageUrl(p.imageUrl || "") || categoryFallbackImage(p.categoryId || "video"),
      origin: p.origin === "AUTO" ? "AUTO" : (p.origin === "MANUAL" ? "MANUAL" : "CURATED"),
      isPublished: Boolean(p.isPublished),
      isLinkApproved: Boolean(p.isLinkApproved),
      isFeatured: Boolean(p.isFeatured),
      isSpecial: Boolean(p.isSpecial) || p.categoryId === "special"
    });
    if (cleanProducts.length >= MAX_PRODUCTS) break;
  }

  const brands = Array.from(brandsMap.values())
    .map((b) => ({
      id: b.id,
      name: scrubSupplier(b.name),
      categories: Array.isArray(b.categories) ? b.categories : [],
      noteUk: scrubSupplier(b.noteUk || "Партнерський бренд каталогу YaTech"),
      visible: b.visible !== false
    }))
    .filter((b) => b.name && b.id !== "partner")
    .sort((a, b) => a.name.localeCompare(b.name, "uk"));

  return {
    schemaVersion: 2,
    storeName: "YaTech",
    sellerLabel: "YaTech • Партнер YaHalyava",
    updatedAt: new Date().toISOString(),
    syncMode: catalog.syncMode || "CURATED_FALLBACK",
    autoCollectedCount: catalog.autoCollectedCount || 0,
    categories: DEFAULT_CATEGORIES,
    brands,
    products: cleanProducts
  };
}

async function main() {
  fs.mkdirSync(OUT_DIR, { recursive: true });
  const prev = await readPreviousCatalog();
  const brandsMap = new Map();
  for (const b of DEFAULT_BRANDS) {
    brandsMap.set(b.id, Object.assign({}, b, { categories: [...(b.categories || [])] }));
  }

  // 1) Dynamically fetch /akcijni-propozicii across pages 1..maxPage (up to SPECIAL_PAGES_COUNT pages)
  const specialFirstHtml = await fetchHtml(`${BASE_URL}/akcijni-propozicii`);
  const specialMaxPage = Math.max(
    1,
    ...[...specialFirstHtml.matchAll(/akcijni-propozicii\/page:(\d+)/gi)].map((m) => Number(m[1]) || 1)
  );
  const specialPageNums = new Set([1]);
  const headCount = Math.min(specialMaxPage, Math.max(10, Math.floor(SPECIAL_PAGES_COUNT * 0.65)));
  for (let p = 1; p <= headCount; p++) specialPageNums.add(p);
  if (specialMaxPage > headCount && SPECIAL_PAGES_COUNT > headCount) {
    const remainingSlots = SPECIAL_PAGES_COUNT - headCount;
    const span = specialMaxPage - headCount;
    for (let i = 1; i <= remainingSlots; i++) {
      const pn = Math.min(specialMaxPage, headCount + Math.round((span * i) / remainingSlots));
      specialPageNums.add(pn);
    }
  }
  const sortedSpecialPages = Array.from(specialPageNums).sort((a, b) => a - b);
  const specialPageLists = await mapPool(sortedSpecialPages, CONCURRENCY, async (pageNum) => {
    const html = pageNum === 1 ? specialFirstHtml : await fetchHtml(`${BASE_URL}/akcijni-propozicii/page:${pageNum}`);
    return extractProductsFromHtml(
      html,
      { id: "special", path: pageNum === 1 ? "/akcijni-propozicii" : `/akcijni-propozicii/page:${pageNum}`, label: "Спецціна", isSpecial: true, limit: 24 },
      brandsMap
    );
  });

  // 2) Fetch all category pages (including drabini & all equipment subcategories) in parallel batches
  const perCatLists = [
    ...specialPageLists,
    ...(await mapPool(PUBLIC_CATEGORY_PATHS, CONCURRENCY, async (cat) => {
      const targetUrl = cat.path ? `${BASE_URL}${cat.path}` : `${BASE_URL}/catalog/${cat.slug}`;
      const html = await fetchHtml(targetUrl);
      return extractProductsFromHtml(html, cat, brandsMap);
    }))
  ];

  // Deduplicate collected items in round-robin order so every category & special page is balanced
  const autoItems = [];
  const seenMap = new Map();
  const maxListLen = perCatLists.reduce((acc, list) => Math.max(acc, (list && list.length) || 0), 0);
  for (let round = 0; round < maxListLen && autoItems.length < MAX_PRODUCTS; round++) {
    for (const list of perCatLists) {
      if (!list || round >= list.length) continue;
      const item = list[round];
      if (!item) continue;
      if (seenMap.has(item.id)) {
        const existing = seenMap.get(item.id);
        if (item.condition === "DISCOUNTED" && existing.condition !== "DISCOUNTED") {
          existing.condition = "DISCOUNTED";
        }
        if (item.isSpecial && !existing.isSpecial) {
          existing.isSpecial = true;
        }
        continue;
      }
      seenMap.set(item.id, item);
      autoItems.push(item);
      if (autoItems.length >= MAX_PRODUCTS) break;
    }
  }

  // 3) Enrich top batch with real product specs, descriptions & brand metadata
  if (!SKIP_DETAILS && autoItems.length > 0) {
    const detailTargets = autoItems.slice(0, MAX_DETAIL_FETCH);
    await mapPool(detailTargets, CONCURRENCY, async (item) => {
      await enrichProductDetail(item, brandsMap);
    });
  }

  // 4) Download product images locally (zero external supplier leaks)
  if (!SKIP_IMAGES && autoItems.length > 0) {
    const imageTargets = autoItems.slice(0, MAX_IMAGE_DOWNLOADS);
    await mapPool(imageTargets, CONCURRENCY, async (item) => {
      if (!item.imageUrl && item._rawImageUrl) {
        const localized = await downloadProductImage(item._rawImageUrl, item.id);
        if (localized) item.imageUrl = localized;
      }
    });
    for (const item of autoItems) {
      delete item._rawImageUrl;
      delete item._detailUrl;
    }
  } else {
    for (const item of autoItems) {
      delete item._rawImageUrl;
      delete item._detailUrl;
    }
  }

  let syncMode = "CURATED_FALLBACK";
  let merged = [];
  if (autoItems.length > 0) {
    syncMode = "AUTO_LIVE_MERGED";
    merged = [...autoItems, ...CURATED_PRODUCTS];
  } else if (prev && Array.isArray(prev.products) && prev.products.length > 0) {
    syncMode = "PREVIOUS_SNAPSHOT_KEPT";
    merged = [...prev.products, ...CURATED_PRODUCTS];
  } else {
    merged = [...CURATED_PRODUCTS];
  }

  const finalCatalog = sanitizeCatalog(
    {
      products: merged,
      syncMode,
      autoCollectedCount: autoItems.length
    },
    brandsMap
  );

  // Final hard safety check: compact minified JSON + zero supplier mentions
  let jsonText = JSON.stringify(finalCatalog);
  jsonText = jsonText
    .replace(/https?:\/\/(?:www\.)?viatec\.ua[^\s"'<>)]*/gi, "")
    .replace(/viatec\.ua/gi, "YaTech")
    .replace(/\bviatec\b/gi, "YaTech")
    .replace(/віатек|виатек/gi, "YaTech");

  fs.writeFileSync(OUT_FILE, jsonText, "utf8");
  const sizeKb = Math.round(Buffer.byteLength(jsonText, "utf8") / 1024);
  const withImg = finalCatalog.products.filter((p) => /yatech_[0-9a-f]{12}\./.test(p.imageUrl)).length;
  const withSpecs = finalCatalog.products.filter((p) => Array.isArray(p.specs) && p.specs.length > 0).length;
  const discountedCount = finalCatalog.products.filter((p) => p.condition === "DISCOUNTED").length;
  const specialCount = finalCatalog.products.filter((p) => p.isSpecial || p.categoryId === "special").length;
  console.log(
    `[YaTech Sync] Saved ${finalCatalog.products.length} products (${sizeKb}KB, ${finalCatalog.categories.length} categories, ${finalCatalog.brands.length} brands), auto=${autoItems.length}, special=${specialCount}, specialPages=${sortedSpecialPages.length}/${specialMaxPage}, discounted=${discountedCount}, photos=${withImg}, specs=${withSpecs}, mode=${syncMode} -> ${OUT_FILE}`
  );
}

main().catch((err) => {
  console.error("[YaTech Sync] Error (preserving fallback):", (err && err.message) || err);
  process.exit(0);
});
