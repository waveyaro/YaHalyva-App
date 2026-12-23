#!/usr/bin/env node
"use strict";

const crypto = require("crypto");
const fs = require("fs");
const path = require("path");

const OUT_DIR = path.resolve(process.argv[2] || "_site");
const OUT_FILE = path.join(OUT_DIR, "yatech-catalog.json");
const BASE_HOST = "viatec.ua";
const BASE_URL = `https://${BASE_HOST}/ru`;
const MAX_PRODUCTS = 90;
const REQUEST_TIMEOUT_MS = 10000;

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

const CATEGORY_IMAGE_MAP = {
  video: "assets/yatech_video.jpg",
  energy: "assets/yatech_energy.jpg",
  alarm: "assets/yatech_alarm.jpg",
  access: "assets/yatech_access.jpg",
  network: "assets/yatech_network.jpg",
  fire: "assets/yatech_alarm.jpg"
};
const MAX_IMAGE_BYTES = 1500 * 1024;
const ASSETS_DIR = path.join(OUT_DIR, "assets");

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

async function downloadProductImage(rawUrl, productId) {
  const clean = String(rawUrl || "").trim();
  if (!clean) return "";
  if (/^assets\/[a-zA-Z0-9._-]+$/.test(clean)) return clean;
  if (!/^https?:\/\//i.test(clean)) return "";
  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), REQUEST_TIMEOUT_MS);
  try {
    const res = await fetch(clean, {
      signal: ctrl.signal,
      headers: { "User-Agent": "Mozilla/5.0 (compatible; YaTechCatalogSync/1.1; +https://yahalyva.pp.ua)" }
    });
    if (!res.ok) return "";
    const ct = String(res.headers.get("content-type") || "").toLowerCase();
    if (!ct.startsWith("image/")) return "";
    const buf = Buffer.from(await res.arrayBuffer());
    if (!buf.length || buf.length > MAX_IMAGE_BYTES) return "";
    const ext = ct.includes("webp") ? ".webp" : ct.includes("png") ? ".png" : ".jpg";
    fs.mkdirSync(ASSETS_DIR, { recursive: true });
    const fileName = `yatech_${crypto.createHash("sha1").update(String(productId)).digest("hex").slice(0, 12)}${ext}`;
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
    id: "video",
    nameUk: "Відеоспостереження",
    nameRu: "Видеонаблюдение",
    nameEn: "Video Surveillance",
    emoji: "📹",
    taglineUk: "Щоб навіть кіт сусіда не прослизнув непоміченим",
    sortOrder: 1,
    visible: true
  },
  {
    id: "energy",
    nameUk: "Енергетика та автономність",
    nameRu: "Энергетика и питание",
    nameEn: "Energy & Backup",
    emoji: "⚡",
    taglineUk: "Інвертори, акумулятори й сонце — блэкаути відпочивають",
    sortOrder: 2,
    visible: true
  },
  {
    id: "alarm",
    nameUk: "Охоронна сигналізація",
    nameRu: "Охранная сигнализация",
    nameEn: "Alarm Systems",
    emoji: "🚨",
    taglineUk: "Розумний захист, який спить чуткіше за тещу",
    sortOrder: 3,
    visible: true
  },
  {
    id: "access",
    nameUk: "Домофонія та СКУД",
    nameRu: "Домофония и СКУД",
    nameEn: "Intercoms & Access",
    emoji: "🚪",
    taglineUk: "Знайте, хто дзвонить, ще до того як підійдете до дверей",
    sortOrder: 4,
    visible: true
  },
  {
    id: "network",
    nameUk: "Мережеве обладнання",
    nameRu: "Сетевое оборудование",
    nameEn: "Networking",
    emoji: "📡",
    taglineUk: "Wi-Fi та PoE, що пробивають навіть бетонний оптимізм",
    sortOrder: 5,
    visible: true
  },
  {
    id: "fire",
    nameUk: "Протипожежні системи",
    nameRu: "Пожарная безопасность",
    nameEn: "Fire Safety",
    emoji: "🔥",
    taglineUk: "Чутливіші за кухонний тостер у понеділок зранку",
    sortOrder: 6,
    visible: true
  }
];

const DEFAULT_BRANDS = [
  { id: "hikvision", name: "Hikvision", categories: ["video", "access"], noteUk: "Світовий лідер IP-камер і реєстраторів", visible: true },
  { id: "dahua", name: "Dahua", categories: ["video", "access", "network"], noteUk: "Камери, NVR та домофонія з розумною аналітикою", visible: true },
  { id: "ajax", name: "Ajax", categories: ["alarm", "fire", "video"], noteUk: "Українська легенда розумного захисту", visible: true },
  { id: "u-prox", name: "U-Prox", categories: ["alarm", "access"], noteUk: "Українські бездротові системи охорони та СКУД", visible: true },
  { id: "ezviz", name: "Ezviz", categories: ["video"], noteUk: "Стильні камери для дому, квартири та двору", visible: true },
  { id: "imou", name: "IMOU", categories: ["video"], noteUk: "Домашнє відеоспостереження без складнощів", visible: true },
  { id: "bas-ip", name: "BAS-IP", categories: ["access"], noteUk: "Преміум IP-домофони та панелі виклику", visible: true },
  { id: "arny", name: "ARNY", categories: ["access"], noteUk: "Доступні відеодомофони та електрозамки", visible: true },
  { id: "atis", name: "Atis", categories: ["access", "video"], noteUk: "Практична домофонія та аксесуари СКУД", visible: true },
  { id: "commax", name: "Commax", categories: ["access"], noteUk: "Класика перевіреної часом домофонії", visible: true },
  { id: "tiso", name: "TiSO", categories: ["access"], noteUk: "Турнікети й рішення контролю доступу", visible: true },
  { id: "seven-systems", name: "SEVEN Systems", categories: ["access", "alarm"], noteUk: "Блоки живлення, контролери та замки", visible: true },
  { id: "dsc", name: "DSC", categories: ["alarm"], noteUk: "Надійна провідна й гібридна сигналізація", visible: true },
  { id: "jablotron", name: "Jablotron", categories: ["alarm"], noteUk: "Європейська система безпеки для дому та офісу", visible: true },
  { id: "deye", name: "Deye", categories: ["energy"], noteUk: "Гібридні інвертори для резервного живлення", visible: true },
  { id: "dyness", name: "Dyness", categories: ["energy"], noteUk: "LiFePO4 акумулятори для дому й бізнесу", visible: true },
  { id: "ecoflow", name: "EcoFlow", categories: ["energy"], noteUk: "Портативні зарядні станції та сонячні комплекти", visible: true },
  { id: "victron", name: "Victron Energy", categories: ["energy"], noteUk: "Професійна енергетика для автономних об'єктів", visible: true },
  { id: "pylontech", name: "Pylontech", categories: ["energy"], noteUk: "Еталонні літієві модулі накопичення енергії", visible: true },
  { id: "aiko-solar", name: "Aiko Solar", categories: ["energy"], noteUk: "Високоефективні сонячні панелі нового покоління", visible: true },
  { id: "jinko-solar", name: "Jinko Solar", categories: ["energy"], noteUk: "Перевірені PV-модулі для приватних і комерційних СЕС", visible: true },
  { id: "risen", name: "Risen", categories: ["energy"], noteUk: "Сонячні панелі з відмінною генерацією взимку", visible: true },
  { id: "logicpower", name: "LogicPower", categories: ["energy"], noteUk: "ДБЖ, стабілізатори та батареї на кожен день", visible: true },
  { id: "altek", name: "Altek", categories: ["energy"], noteUk: "Сонячні системи та інверторні комплекти", visible: true },
  { id: "mikrotik", name: "MikroTik", categories: ["network"], noteUk: "Маршрутизатори й Wi-Fi для тих, хто любить контроль", visible: true },
  { id: "ruijie", name: "Ruijie", categories: ["network"], noteUk: "Корпоративні комутатори й хмарні точки доступу", visible: true },
  { id: "reyee", name: "Reyee", categories: ["network"], noteUk: "Швидкі Mesh Wi-Fi та PoE-свічі з додатком", visible: true },
  { id: "utepo", name: "Utepo", categories: ["network"], noteUk: "Спеціалізовані PoE-комутатори для камер", visible: true },
  { id: "tp-link", name: "TP-Link", categories: ["network"], noteUk: "Надійні роутери, адаптери й свічі для дому", visible: true }
];

const CURATED_PRODUCTS = [
  {
    id: "yt_ajax_hub2",
    sku: "AJX-HUB2-4G",
    title: "Централь охорони Ajax Hub 2 Plus",
    categoryId: "alarm",
    brandId: "ajax",
    brandName: "Ajax",
    priceUah: 13999,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "Керує безпекою через Ethernet, Wi-Fi та дві SIM-карти LTE.",
    description: "Флагманський мозок системи Ajax: підтримує до 200 пристроїв, фотопідтвердження тривог за 9 секунд і працює без світла до 15 годин. Навіть коли Wi-Fi пішов у відпустку — Hub тримає оборону.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: true
  },
  {
    id: "yt_ajax_motioncam",
    sku: "AJX-MCAM-OUT",
    title: "Вуличний датчик руху Ajax MotionCam Outdoor",
    categoryId: "alarm",
    brandId: "ajax",
    brandName: "Ajax",
    priceUah: 7499,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "Робить фото тривоги й не реагує на сусідського кота.",
    description: "Подвійна оптика, інтелектуальний фільтр LISA та фотоверифікація вдень і вночі. Датчик чесно скаже: це злодій чи просто єнот прийшов на шашлик.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: false
  },
  {
    id: "yt_hik_ip4mp",
    sku: "HIK-2CD2043G2",
    title: "IP-камера Hikvision 4 МП AcuSense (PoE)",
    categoryId: "video",
    brandId: "hikvision",
    brandName: "Hikvision",
    priceUah: 4250,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "Розпізнає людей і авто, нічне підсвічування до 40 м.",
    description: "Всепогодна циліндрична камера IP67 з мікрофоном і розумним детектором AcuSense. Забуваєте про 100500 тривог через дощ, тіні та гілку абрикоси.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: true
  },
  {
    id: "yt_dahua_nvr8",
    sku: "DAH-NVR4108HS",
    title: "Мережевий відеореєстратор Dahua 8-канальний",
    categoryId: "video",
    brandId: "dahua",
    brandName: "Dahua",
    priceUah: 5890,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "Підтримка камер до 8 МП, Smart H.265+, HDMI/VGA.",
    description: "Тихий і витривалий реєстратор для дому, магазину чи офісу. Поки ви п'єте каву, він уважно пише архів і не плутає вчорашній день із сьогоднішнім.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: false
  },
  {
    id: "yt_ezviz_h8c",
    sku: "EZV-H8C-2K",
    title: "Поворотна Wi-Fi камера Ezviz H8c (2K)",
    categoryId: "video",
    brandId: "ezviz",
    brandName: "Ezviz",
    priceUah: 2499,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "Огляд 360°, автостеження та кольорове нічне бачення.",
    description: "Крутиться спритніше за турбіну вітру, бачить двір у 2K і сама надсилає сповіщення прямо у смартфон. Просте підключення за 5 хвилин.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: false
  },
  {
    id: "yt_imou_ranger2",
    sku: "IMU-RANGER2-4MP",
    title: "Кімнатна Wi-Fi камера IMOU Ranger 2 (4 МП)",
    categoryId: "video",
    brandId: "imou",
    brandName: "IMOU",
    priceUah: 1599,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "Двосторонній звук, режим приватності, сирена.",
    description: "Ідеальна для квартири, дитячої чи нагляду за улюбленцем. Можете сказати собаці «Фу, капці не їж!» навіть із іншого кінця міста.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: false
  },
  {
    id: "yt_deye_6kw",
    sku: "DEYE-SUN-6K",
    title: "Гібридний інвертор Deye 6 кВт (48V)",
    categoryId: "energy",
    brandId: "deye",
    brandName: "Deye",
    priceUah: 49900,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "2 MPPT-трекери, робота з LiFePO4, Wi-Fi моніторинг.",
    description: "Улюбленець українських будинків: тягне котел, холодильник, світло й кавомашину. Перемикання на резерв за мілісекунди — навіть роутер не кліпне.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: true
  },
  {
    id: "yt_dyness_b4850",
    sku: "DYN-B4850-24",
    title: "Акумулятор LiFePO4 Dyness 2.4 кВт·год (48V)",
    categoryId: "energy",
    brandId: "dyness",
    brandName: "Dyness",
    priceUah: 24500,
    currency: "UAH",
    availability: "ON_ORDER",
    summary: "Понад 6000 циклів, вбудована BMS, модульність.",
    description: "Довговічна літієва батарея з розумним захистом і можливістю нарощувати ємність у стійку. Спокійний сон під час будь-яких графіків відключень.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: false
  },
  {
    id: "yt_ecoflow_d2",
    sku: "ECO-DELTA2-1K",
    title: "Зарядна станція EcoFlow DELTA 2 (1024 Вт·год)",
    categoryId: "energy",
    brandId: "ecoflow",
    brandName: "EcoFlow",
    priceUah: 34999,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "1800 Вт, LiFePO4, зарядка 0–80% за 50 хвилин.",
    description: "Бліц-зарядка від розетки, підтримка сонячних панелей і керування з додатку. Коли у сусідів темрява — у вас чайник і мемчики.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: true
  },
  {
    id: "yt_victron_mppt",
    sku: "VIC-MPPT-100-30",
    title: "Контролер заряду Victron SmartSolar 100/30",
    categoryId: "energy",
    brandId: "victron",
    brandName: "Victron Energy",
    priceUah: 8200,
    currency: "UAH",
    availability: "ON_ORDER",
    summary: "Надточний MPPT, Bluetooth, європейська якість.",
    description: "Витискає максимум сонця навіть у похмурий день. Нідерландська інженерія, що служить роками без зайвих танців із бубном.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: false
  },
  {
    id: "yt_aiko_455",
    sku: "AIKO-455W-N",
    title: "Сонячна панель Aiko Solar 455 Вт (N-Type)",
    categoryId: "energy",
    brandId: "aiko-solar",
    brandName: "Aiko Solar",
    priceUah: 4950,
    currency: "UAH",
    availability: "ASK",
    summary: "ККД понад 22%, технологія ABC, висока надійність.",
    description: "Елегантна чорна панель, що дає більше кіловатів із кожного метра даху. Сонце працює на вас абсолютно на шару.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: false
  },
  {
    id: "yt_basip_at07",
    sku: "BAS-AT07L-BLK",
    title: "IP-відеодомофон BAS-IP AT-07L (7\")",
    categoryId: "access",
    brandId: "bas-ip",
    brandName: "BAS-IP",
    priceUah: 11200,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "IPS-дисплей, Android-меню, переадресація на смартфон.",
    description: "Стильний екран у передпокій: відкриває двері, показує камери двору й дозволяє відповісти кур'єру навіть тоді, коли ви ще їдете додому.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: false
  },
  {
    id: "yt_arny_kit",
    sku: "ARN-AVD740-KIT",
    title: "Комплект домофона ARNY AVD-740 + панель",
    categoryId: "access",
    brandId: "arny",
    brandName: "ARNY",
    priceUah: 4750,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "7-дюймовий екран, запис фото/відео, металева панель.",
    description: "Готове рішення «дістав із коробки — поставив — спокійно живеш». Не боїться дощу й непроханих візитерів.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: false
  },
  {
    id: "yt_mikrotik_hapax2",
    sku: "MTK-HAP-AX2",
    title: "Роутер MikroTik hAP ax² (Wi-Fi 6)",
    categoryId: "network",
    brandId: "mikrotik",
    brandName: "MikroTik",
    priceUah: 4299,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "Wi-Fi 6, 5×Gigabit LAN, PoE In/Out, RouterOS v7.",
    description: "Маленький звір із серйозним характером: тягне VPN, роздільні мережі та гігабіт без перегріву й регулярних перезавантажень.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: true
  },
  {
    id: "yt_reyee_poe8",
    sku: "REY-ES209GC-P",
    title: "PoE-комутатор Ruijie Reyee 8 портів + Uplink",
    categoryId: "network",
    brandId: "reyee",
    brandName: "Reyee",
    priceUah: 3890,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "Бюджет PoE 120 Вт, хмарне керування, автоперезапуск камер.",
    description: "Дає камерам і живлення, і інтернет по одному кабелю. Якщо якась камера задумається — сам її акуратно перезавантажить.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: false
  },
  {
    id: "yt_tplink_ax53",
    sku: "TPL-ARCHER-AX53",
    title: "Дводіапазонний Wi-Fi 6 роутер TP-Link Archer AX53",
    categoryId: "network",
    brandId: "tp-link",
    brandName: "TP-Link",
    priceUah: 2399,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "AX3000, гігабітні порти, OneMesh, захист HomeShield.",
    description: "Стабільний сигнал для фільмів у 4K, ігор і Zoom-дзвінків, коли всі вдома одночасно сидять онлайн.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: false
  },
  {
    id: "yt_ajax_fireprotect",
    sku: "AJX-FIRE2-HEAT",
    title: "Датчик диму й тепла Ajax FireProtect 2 RB",
    categoryId: "fire",
    brandId: "ajax",
    brandName: "Ajax",
    priceUah: 2899,
    currency: "UAH",
    availability: "IN_STOCK",
    summary: "Захищена камера диму, сирена 85 дБ, батарея до 7 років.",
    description: "Ловить реальний дим і різкий стрибок температури, не ображаючись на пару від борщу. Бездротове кріплення за пару хвилин.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: false
  },
  {
    id: "yt_uprox_mp",
    sku: "UPX-MP-WIFI-S",
    title: "Охоронний центр U-Prox MP Wi-Fi",
    categoryId: "alarm",
    brandId: "u-prox",
    brandName: "U-Prox",
    priceUah: 5200,
    currency: "UAH",
    availability: "ON_ORDER",
    summary: "Українська розробка, Wi-Fi + GSM, керування в додатку.",
    description: "Зручний і надійний центр охорони для дому, дачі чи невеликого магазину. Гнучкі сценарії та швидке налаштування.",
    imageUrl: "",
    origin: "CURATED",
    isPublished: true,
    isLinkApproved: false,
    isFeatured: false
  }
];

const PUBLIC_CATEGORY_PATHS = [
  { id: "video", url: `${BASE_URL}/catalog/videonablyudenie` },
  { id: "energy", url: `${BASE_URL}/catalog/energetika` },
  { id: "alarm", url: `${BASE_URL}/catalog/ohrannaya-signalizaciya` },
  { id: "access", url: `${BASE_URL}/catalog/domofoniya` },
  { id: "network", url: `${BASE_URL}/catalog/setevoe-oborudovanie` }
];

function guessBrand(title) {
  const low = String(title || "").toLowerCase();
  for (const b of DEFAULT_BRANDS) {
    if (low.includes(b.name.toLowerCase()) || low.includes(b.id.replace(/-/g, " "))) {
      return b;
    }
  }
  return { id: "partner", name: "YaTech", categories: [] };
}

async function fetchHtml(url) {
  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), REQUEST_TIMEOUT_MS);
  try {
    const res = await fetch(url, {
      signal: ctrl.signal,
      headers: {
        "User-Agent": "Mozilla/5.0 (compatible; YaTechCatalogSync/1.0; +https://yahalyva.pp.ua)",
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

function extractProductsFromHtml(html, categoryId) {
  const found = [];
  if (!html) return found;

  // Attempt 1: JSON-LD Product / ItemList blocks (most resilient to CSS changes)
  const ldMatches = html.match(/<script[^>]*type=["']application\/ld\+json["'][^>]*>([\s\S]*?)<\/script>/gi) || [];
  for (const rawBlock of ldMatches) {
    const inner = rawBlock.replace(/^<script[^>]*>/i, "").replace(/<\/script>$/i, "").trim();
    try {
      const parsed = JSON.parse(inner);
      const list = Array.isArray(parsed)
        ? parsed
        : parsed["@type"] === "ItemList" && Array.isArray(parsed.itemListElement)
          ? parsed.itemListElement.map((x) => x.item || x)
          : [parsed];
      for (const node of list) {
        if (!node || typeof node !== "object") continue;
        if (node["@type"] !== "Product") continue;
        const title = scrubSupplier(decodeHtml(node.name || ""));
        if (!title || title.length < 4) continue;
        const brandObj = guessBrand(title + " " + (node.brand && (node.brand.name || node.brand) || ""));
        const offers = Array.isArray(node.offers) ? node.offers[0] : (node.offers || {});
        const rawPrice = Number(String(offers.price || "").replace(/[^\d.]/g, ""));
        const availStr = String(offers.availability || "").toLowerCase();
        const availability = availStr.includes("instock")
          ? "IN_STOCK"
          : availStr.includes("preorder") || availStr.includes("backorder")
            ? "ON_ORDER"
            : rawPrice > 0 ? "IN_STOCK" : "ASK";
        const imgRaw = Array.isArray(node.image) ? node.image[0] : node.image;
        found.push({
          id: safePublicId("yt_auto", `${categoryId}_${title}`),
          sku: scrubSupplier(decodeHtml(node.sku || node.mpn || "")).slice(0, 32),
          title: title.slice(0, 110),
          categoryId,
          brandId: brandObj.id,
          brandName: brandObj.name,
          priceUah: Number.isFinite(rawPrice) && rawPrice > 0 ? Math.round(rawPrice) : null,
          currency: "UAH",
          availability,
          summary: scrubSupplier(decodeHtml(node.description || "")).slice(0, 180) || "Додано автоматично — очікує перевірки адміністратором.",
          description: scrubSupplier(decodeHtml(node.description || title)).slice(0, 600),
          _rawImageUrl: String(imgRaw || "").trim(),
          imageUrl: safeImageUrl(imgRaw),
          origin: "AUTO",
          isPublished: false,      // Hidden draft until admin review by default
          isLinkApproved: false,   // External link always locked until approved
          isFeatured: false
        });
        if (found.length >= 12) break;
      }
    } catch (_) {}
  }

  // Attempt 2: Generic data-product / product-title card fallback
  if (found.length === 0) {
    const titleRegex = /<a[^>]+class=["'][^"']*(?:product|item)[^"']*(?:title|name)[^"']*["'][^>]*>([\s\S]*?)<\/a>/gi;
    let m;
    while ((m = titleRegex.exec(html)) !== null && found.length < 10) {
      const title = scrubSupplier(decodeHtml(m[1]));
      if (!title || title.length < 6) continue;
      const brandObj = guessBrand(title);
      found.push({
        id: safePublicId("yt_auto", `${categoryId}_${title}`),
        sku: "",
        title: title.slice(0, 110),
        categoryId,
        brandId: brandObj.id,
        brandName: brandObj.name,
        priceUah: null,
        currency: "UAH",
        availability: "ASK",
        summary: "Нова позиція з автозбору — очікує перевірки адміністратором.",
        description: `${title}. Перевірте ціну, наявність та опис перед публікацією у вітрині YaTech.`,
        imageUrl: "",
        origin: "AUTO",
        isPublished: false,
        isLinkApproved: false,
        isFeatured: false
      });
    }
  }

  return found;
}

function readPreviousCatalog() {
  try {
    if (fs.existsSync(OUT_FILE)) {
      const raw = JSON.parse(fs.readFileSync(OUT_FILE, "utf8"));
      if (raw && Array.isArray(raw.products)) return raw;
    }
  } catch (_) {}
  return null;
}

function sanitizeCatalog(catalog) {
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
      brandId: p.brandId || "partner",
      brandName: scrubSupplier(p.brandName || "YaTech") || "YaTech",
      priceUah: typeof p.priceUah === "number" && p.priceUah > 0 ? Math.round(p.priceUah) : null,
      currency: "UAH",
      availability: ["IN_STOCK", "ON_ORDER", "ASK", "OUT_OF_STOCK"].includes(p.availability) ? p.availability : "ASK",
      summary: scrubSupplier(p.summary || ""),
      description: scrubSupplier(p.description || ""),
      imageUrl: safeImageUrl(p.imageUrl || "") || categoryFallbackImage(p.categoryId || "video"),
      origin: p.origin === "AUTO" ? "AUTO" : (p.origin === "MANUAL" ? "MANUAL" : "CURATED"),
      isPublished: Boolean(p.isPublished),
      isLinkApproved: Boolean(p.isLinkApproved),
      isFeatured: Boolean(p.isFeatured)
    });
    if (cleanProducts.length >= MAX_PRODUCTS) break;
  }
  return {
    schemaVersion: 1,
    storeName: "YaTech",
    sellerLabel: "YaTech • Партнер YaHalyava",
    updatedAt: new Date().toISOString(),
    syncMode: catalog.syncMode || "CURATED_FALLBACK",
    autoCollectedCount: catalog.autoCollectedCount || 0,
    categories: DEFAULT_CATEGORIES,
    brands: DEFAULT_BRANDS,
    products: cleanProducts
  };
}

async function main() {
  fs.mkdirSync(OUT_DIR, { recursive: true });
  const prev = readPreviousCatalog();
  const autoItems = [];

  for (const cat of PUBLIC_CATEGORY_PATHS) {
    const html = await fetchHtml(cat.url);
    const parsed = extractProductsFromHtml(html, cat.id);
    for (const item of parsed) {
      if (!item.imageUrl && item._rawImageUrl) {
        const localized = await downloadProductImage(item._rawImageUrl, item.id);
        if (localized) item.imageUrl = localized;
      }
      delete item._rawImageUrl;
      autoItems.push(item);
    }
  }

  let syncMode = "CURATED_FALLBACK";
  let merged = [];
  if (autoItems.length > 0) {
    syncMode = "AUTO_LIVE_MERGED";
    merged = [...autoItems, ...(prev ? prev.products : []), ...CURATED_PRODUCTS];
  } else if (prev && prev.products && prev.products.length > 0) {
    syncMode = "PREVIOUS_SNAPSHOT_KEPT";
    merged = [...prev.products, ...CURATED_PRODUCTS];
  } else {
    merged = [...CURATED_PRODUCTS];
  }

  const finalCatalog = sanitizeCatalog({
    products: merged,
    syncMode,
    autoCollectedCount: autoItems.length
  });

  // Final hard safety check: ensure zero supplier mentions slip into output JSON
  let jsonText = JSON.stringify(finalCatalog, null, 2);
  jsonText = jsonText
    .replace(/viatec\.ua/gi, "YaTech")
    .replace(/\bviatec\b/gi, "YaTech")
    .replace(/віатек|виатек/gi, "YaTech");

  fs.writeFileSync(OUT_FILE, jsonText, "utf8");
  console.log(`[YaTech Sync] Saved ${finalCatalog.products.length} products (${finalCatalog.categories.length} categories, ${finalCatalog.brands.length} brands), auto=${autoItems.length}, mode=${syncMode} -> ${OUT_FILE}`);
}

main().catch((err) => {
  console.error("[YaTech Sync] Error (preserving fallback):", err && err.message || err);
  process.exit(0);
});
