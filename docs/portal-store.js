(() => {
  const GITHUB_OWNER = "waveyaro";
  const GITHUB_REPO = "YaHalyva-App";
  const GITHUB_BRANCH = "main";
  const GITHUB_FEED_PATH = "portal-feed.json";

  const STORAGE_KEYS = {
    ads: "yahalyava_web_ads",
    pricingPlans: "yahalyava_web_pricing_plans",
    adOrders: "yahalyava_web_ad_orders",
    categoryButtons: "yahalyava_web_category_buttons",
    menuItems: "yahalyava_web_menu_items",
    socialChannels: "yahalyava_web_social_channels",
    advertisers: "yahalyava_web_advertisers",
    submissions: "yahalyava_web_submissions",
    giveaways: "yahalyava_web_giveaways",
    giveawayEntries: "yahalyava_web_giveaway_entries",
    customHolidays: "yahalyava_web_custom_holidays",
    feedbackItems: "yahalyava_web_feedback_items",
    hiddenAds: "yahalyava_web_hidden_ads",
    hiddenMenu: "yahalyava_web_hidden_menu",
    hiddenGiveaways: "yahalyava_web_hidden_giveaways",
    adConfig: "yahalyava_web_ad_config"
  };

  const DEFAULT_AD_CONFIG = {
    googleAdsEnabled: true,
    feedInterval: 3,
    mixMode: "ALTERNATE",
    maxGoogleInFeed: 4,
    webInFeedSlotId: "",
    webDetailSlotId: "",
    androidNativeUnitId: ""
  };

  const IMAGE_PRESETS = [
    { label: "Хіт / Hero", value: "assets/img_hero_promo_1796315687994.jpg", drawable: "drawable:img_hero_promo" },
    { label: "Пробники", value: "assets/img_deal_samples_1796315687202.jpg", drawable: "drawable:img_deal_samples" },
    { label: "Призи / Розіграш", value: "assets/img_deal_prizes_1796315688180.jpg", drawable: "drawable:img_deal_prizes" },
    { label: "Банер DE", value: "assets/img_ad_banner_de_1796315687784.jpg", drawable: "drawable:img_ad_banner_de" }
  ];

  const AD_TYPES = [
    { value: "TEXT_AD", uk: "Текстова реклама", de: "Text-Anzeige", en: "Text Ad", ru: "Текстовая реклама" },
    { value: "IMAGE_BANNER", uk: "Картинка-банер", de: "Bild-Banner", en: "Image Banner", ru: "Картинка-баннер" },
    { value: "HTML_CODE", uk: "HTML-код (безпечний)", de: "HTML-Code (Sandbox)", en: "HTML Code (Sandboxed)", ru: "HTML-код (безопасный)" }
  ];

  const AD_SLOTS = [
    { value: "HEADER_BANNER", uk: "Верхній банер (Головна)", de: "Top-Banner", en: "Top Banner (Home)", ru: "Верхний баннер" },
    { value: "FEED_INLINE", uk: "У стрічці (Між акціями)", de: "Im Feed", en: "In Feed (Between Deals)", ru: "В ленте (Между акциями)" },
    { value: "DETAIL_BOTTOM", uk: "Внизу сторінки акції", de: "Detailseite Unten", en: "Deal Detail Bottom", ru: "Внизу страницы акции" }
  ];

  const AD_DURATION_UNITS = [
    { value: "UNLIMITED", uk: "Без ліміту (∞)", de: "Unbegrenzt (∞)", en: "Unlimited (∞)", ru: "Без лимита (∞)" },
    { value: "MINUTES", uk: "Хвилини", de: "Minuten", en: "Minutes", ru: "Минуты" },
    { value: "HOURS", uk: "Години", de: "Stunden", en: "Hours", ru: "Часы" },
    { value: "MONTHS", uk: "Місяці", de: "Monate", en: "Months", ru: "Месяцы" },
    { value: "YEARS", uk: "Роки", de: "Jahre", en: "Years", ru: "Годы" }
  ];

  const AD_ACCENTS = [
    { value: "CORAL", label: "Coral (Помаранчевий)" },
    { value: "EMERALD", label: "Emerald (Зелений)" },
    { value: "BLUE", label: "UA Blue (Синій)" },
    { value: "GOLD", label: "Gold (Золотий)" },
    { value: "DARK", label: "Dark (Темний)" }
  ];

  const AD_CURRENCIES = [
    { code: "UAH", symbol: "₴", label: "UAH (₴)" },
    { code: "EUR", symbol: "€", label: "EUR (€)" },
    { code: "USD", symbol: "$", label: "USD ($)" },
    { code: "BTC", symbol: "₿", label: "BTC (₿)" }
  ];

  const AD_ORDER_STATUSES = {
    PENDING: { uk: "На модерації", de: "In Prüfung", en: "Pending", ru: "На модерации" },
    APPROVED: { uk: "Схвалено • В ефірі", de: "Aktiviert", en: "Approved • Live", ru: "Одобрено • В эфире" },
    REJECTED: { uk: "Відхилено", de: "Abgelehnt", en: "Rejected", ru: "Отклонено" }
  };

  const MENU_ACTION_TYPES = [
    { value: "SUBMENU_GROUP", uk: "Розділ з підменю", de: "Menü-Gruppe", en: "Group with Submenus", ru: "Раздел с подменю" },
    { value: "INFO_PAGE", uk: "Інфо-сторінка (фото + текст + сайт)", de: "Infoseite", en: "Info Page", ru: "Инфо-страница" },
    { value: "CATEGORY_FILTER", uk: "Фільтр категорії", de: "Kategorie filtern", en: "Filter Category", ru: "Фильтр категории" },
    { value: "SEARCH_QUERY", uk: "Пошук за словом", de: "Nach Stichwort suchen", en: "Search Keyword", ru: "Поиск по слову" },
    { value: "EXTERNAL_URL", uk: "Зовнішнє посилання", de: "Externer Link", en: "External Link", ru: "Внешняя ссылка" }
  ];

  const MENU_ICON_KEYS = [
    { value: "LOCAL_OFFER", emoji: "🎁", label: "Подарунок" },
    { value: "AUTO_AWESOME", emoji: "🔥", label: "Хіт / Вогонь" },
    { value: "STOREFRONT", emoji: "🛍️", label: "Магазин" },
    { value: "STAR", emoji: "⭐", label: "Зірка" },
    { value: "CARD_GIFT", emoji: "🎉", label: "Свято / Приз" },
    { value: "LINK", emoji: "🔗", label: "Посилання" },
    { value: "SEARCH", emoji: "🔎", label: "Пошук" },
    { value: "CATEGORY", emoji: "📂", label: "Розділ" }
  ];

  const SOCIAL_CHANNEL_TYPES = [
    { value: "SHARE_SOCIAL", uk: "Соцмережа (охоплення)", de: "Social Network", en: "Social Network", ru: "Соцсеть (охват)" },
    { value: "CHAT_MESSENGER", uk: "Месенджер зв'язку 💬", de: "Messenger / Chat 💬", en: "Messenger / Chat 💬", ru: "Мессенджер связи 💬" },
    { value: "CALL_ONLY_MESSENGER", uk: "Месенджер (тільки дзвінки 📞)", de: "Nur Anrufe 📞", en: "Calls Only 📞", ru: "Только звонки 📞" }
  ];

  const SOCIAL_PLATFORMS = [
    { value: "TELEGRAM", label: "Telegram", emoji: "✈️" },
    { value: "WHATSAPP", label: "WhatsApp", emoji: "🟢" },
    { value: "VIBER", label: "Viber", emoji: "🟣" },
    { value: "FACEBOOK", label: "Facebook", emoji: "📘" },
    { value: "INSTAGRAM", label: "Instagram", emoji: "📸" },
    { value: "TIKTOK", label: "TikTok", emoji: "🎵" },
    { value: "YOUTUBE", label: "YouTube", emoji: "▶️" },
    { value: "X_TWITTER", label: "X / Twitter", emoji: "✖️" },
    { value: "DHIVE_CALL", label: "D-Hive 📞", emoji: "📞" },
    { value: "FAMILY_RADIO", label: "mFamily-Radio 💬", emoji: "📻" },
    { value: "CUSTOM", label: "Інше 🌐", emoji: "🌐" }
  ];

  const HOLIDAY_STYLES = [
    { value: "ST_NICHOLAS", label: "Миколай (Синьо-золотий)", themeClass: "" },
    { value: "CHRISTMAS", label: "Різдво (Смарагд-червоний)", themeClass: "theme-christmas" },
    { value: "NEW_YEAR", label: "Новий Рік (Індиго-золото)", themeClass: "theme-new-year" },
    { value: "VALENTINE", label: "Валентин (Рожевий)", themeClass: "theme-valentine" },
    { value: "UKRAINE_DAY", label: "Україна (Синьо-жовтий)", themeClass: "theme-ukraine" },
    { value: "HALLOWEEN", label: "Гелловін (Фіолетово-рудий)", themeClass: "theme-halloween" }
  ];

  const DEFAULT_CATEGORY_BUTTONS = [
    { categoryKey: "ALL", customLabel: "", emoji: "✨", filterKeyword: "", sortOrder: 0, isVisible: true, isBuiltIn: true },
    { categoryKey: "GRATISPROBEN", customLabel: "", emoji: "🎁", filterKeyword: "", sortOrder: 1, isVisible: true, isBuiltIn: true },
    { categoryKey: "GEWINNSPIELE", customLabel: "", emoji: "🏆", filterKeyword: "", sortOrder: 2, isVisible: true, isBuiltIn: true },
    { categoryKey: "PRODUKTTESTS", customLabel: "", emoji: "🧪", filterKeyword: "", sortOrder: 3, isVisible: true, isBuiltIn: true },
    { categoryKey: "GUTSCHEINE", customLabel: "", emoji: "🏷️", filterKeyword: "", sortOrder: 4, isVisible: true, isBuiltIn: true },
    { categoryKey: "HUMANITARIAN", customLabel: "", emoji: "🤝", filterKeyword: "", sortOrder: 5, isVisible: true, isBuiltIn: true }
  ];

  const DEFAULT_PRICING_PLANS = [
    {
      id: "plan_top_24h",
      title: "Верхній банер • 24 години",
      description: "Максимальне охоплення на головному екрані порталу UA / DE.",
      slot: "HEADER_BANNER",
      durationValue: 24,
      durationUnit: "HOURS",
      priceUah: "490",
      priceEur: "11",
      priceUsd: "12",
      priceBtc: "0.00013",
      isActive: true,
      sortOrder: 1
    },
    {
      id: "plan_feed_1m",
      title: "Банер у стрічці • 1 місяць",
      description: "Постійна поява між акціями та промокодами протягом 30 днів.",
      slot: "FEED_INLINE",
      durationValue: 1,
      durationUnit: "MONTHS",
      priceUah: "1900",
      priceEur: "45",
      priceUsd: "49",
      priceBtc: "0.00052",
      isActive: true,
      sortOrder: 2
    }
  ];

  const DEFAULT_SOCIAL_CHANNELS = [
    {
      id: "soc_telegram",
      title: "Telegram канал YaHalyava",
      subtitle: "Швидкі повідомлення про нові промокоди та пробники",
      channelType: "SHARE_SOCIAL",
      platformKey: "TELEGRAM",
      url: "https://t.me/",
      callsOnly: false,
      sortOrder: 1,
      isVisible: true
    }
  ];

  function tr(lang, uk, de, en, ru) {
    if (lang === "ru") return ru || uk;
    if (lang === "de") return de || en || uk;
    if (lang === "en") return en || uk;
    return uk;
  }

  function escapeHtml(str) {
    return String(str == null ? "" : str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function safeUrl(raw) {
    const val = String(raw == null ? "" : raw).trim();
    if (!val) return "";
    if (/^http:\/\/(?:www\.)?promoter\.in\.ua/i.test(val)) {
      return "https://" + val.slice(7);
    }
    try {
      const parsed = new URL(val);
      if (parsed.protocol === "https:" || parsed.protocol === "http:") {
        return parsed.href;
      }
    } catch (_) {
      return "";
    }
    return "";
  }

  function normalizeUserUrl(raw) {
    const val = String(raw == null ? "" : raw).trim();
    if (!val) return "";
    if (/^https?:\/\//i.test(val)) return safeUrl(val);
    if (/^[a-z0-9-]+(\.[a-z0-9-]+)+([/?#].*)?$/i.test(val)) {
      return safeUrl("https://" + val);
    }
    return safeUrl(val);
  }

  function normalizeCloudImageUrl(raw) {
    let val = String(raw == null ? "" : raw).trim();
    if (!val) return "";
    if (/^drawable:/i.test(val)) return val;
    if (/^assets\/[a-zA-Z0-9._-]+$/.test(val)) return val;
    if (/^data:image\/(?:jpeg|jpg|png|webp|gif);base64,[A-Za-z0-9+/=]+$/i.test(val)) return val;
    if (/^data:/i.test(val)) return "";
    if (!/^https?:\/\//i.test(val) && /^[a-z0-9-]+(\.[a-z0-9-]+)+([/?#].*)?$/i.test(val)) {
      val = "https://" + val;
    }
    const http = safeUrl(val);
    if (!http) return "";
    const driveFile = http.match(/^https?:\/\/drive\.google\.com\/file\/d\/([a-zA-Z0-9_-]+)/i);
    if (driveFile) {
      return `https://drive.google.com/thumbnail?id=${driveFile[1]}&sz=w1000`;
    }
    if (/^https?:\/\/drive\.google\.com\/(?:open|uc)\b/i.test(http)) {
      const idMatch = http.match(/[?&]id=([a-zA-Z0-9_-]+)/);
      if (idMatch) {
        return `https://drive.google.com/thumbnail?id=${idMatch[1]}&sz=w1000`;
      }
    }
    if (/dropbox\.com\//i.test(http)) {
      if (/[?&]dl=0\b/i.test(http)) return http.replace(/dl=0\b/i, "raw=1");
      if (/[?&](?:raw|dl)=1\b/i.test(http)) return http;
      return http.indexOf("?") >= 0 ? `${http}&raw=1` : `${http}?raw=1`;
    }
    return http;
  }

  function safeImageUrl(raw, fallback) {
    const fb = fallback || "";
    const val = String(raw == null ? "" : raw).trim();
    if (!val) return fb;
    const drawableMap = {
      "drawable:img_deal_samples": "assets/img_deal_samples_1796315687202.jpg",
      "drawable:img_deal_prizes": "assets/img_deal_prizes_1796315688180.jpg",
      "drawable:img_hero_promo": "assets/img_hero_promo_1796315687994.jpg",
      "drawable:img_ad_banner_de": "assets/img_ad_banner_de_1796315687784.jpg"
    };
    if (drawableMap[val]) return drawableMap[val];
    if (/^assets\/[a-zA-Z0-9._-]+$/.test(val)) return val;
    if (/^data:image\/(?:jpeg|jpg|png|webp|gif);base64,[A-Za-z0-9+/=]+$/i.test(val)) return val;
    const normalized = normalizeCloudImageUrl(val);
    return normalized && !/^drawable:/i.test(normalized) ? normalized : fb;
  }

  function makeId(prefix) {
    return `${prefix}_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`;
  }

  function readStorage(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      if (!raw) return cloneFallback(fallback);
      const parsed = JSON.parse(raw);
      return Array.isArray(fallback) ? (Array.isArray(parsed) ? parsed : cloneFallback(fallback)) : parsed;
    } catch (_) {
      return cloneFallback(fallback);
    }
  }

  function writeStorage(key, value) {
    try {
      localStorage.setItem(key, JSON.stringify(value));
    } catch (_) {}
  }

  function cloneFallback(val) {
    return JSON.parse(JSON.stringify(val));
  }

  function menuIconEmoji(iconKey) {
    const hit = MENU_ICON_KEYS.find((i) => i.value === iconKey);
    return hit ? hit.emoji : "⭐";
  }

  function socialPlatformEmoji(platformKey) {
    const hit = SOCIAL_PLATFORMS.find((p) => p.value === platformKey);
    return hit ? hit.emoji : "🌐";
  }

  function formatCurrencyAmount(currencyCode, amount) {
    const clean = String(amount == null ? "0" : amount).trim() || "0";
    if (currencyCode === "EUR") return `€${clean}`;
    if (currencyCode === "USD") return `$${clean}`;
    if (currencyCode === "BTC") return `${clean} BTC ₿`;
    return `${clean} ₴`;
  }

  function labelFromList(list, value, lang) {
    const hit = list.find((item) => item.value === value);
    if (!hit) return String(value || "");
    return tr(lang, hit.uk, hit.de, hit.en, hit.ru);
  }

  function computeExpiresAt(durationValue, durationUnit) {
    const num = Number(durationValue) || 0;
    if (!num || num <= 0 || durationUnit === "UNLIMITED") return null;
    const now = Date.now();
    if (durationUnit === "MINUTES") return now + num * 60000;
    if (durationUnit === "HOURS") return now + num * 3600000;
    if (durationUnit === "MONTHS") return now + num * 30 * 86400000;
    if (durationUnit === "YEARS") return now + num * 365 * 86400000;
    return null;
  }

  function isAdLive(ad) {
    if (!ad || ad.isActive === false) return false;
    if (ad.expiresAtMillis && Number(ad.expiresAtMillis) <= Date.now()) return false;
    return true;
  }

  const remote = {
    ads: [],
    menuItems: [],
    giveaways: [],
    socialChannels: [],
    categoryButtons: [],
    pricingPlans: [],
    holidays: [],
    adConfig: null
  };

  const local = {
    ads: readStorage(STORAGE_KEYS.ads, []),
    pricingPlans: readStorage(STORAGE_KEYS.pricingPlans, DEFAULT_PRICING_PLANS),
    adOrders: readStorage(STORAGE_KEYS.adOrders, []),
    categoryButtons: readStorage(STORAGE_KEYS.categoryButtons, DEFAULT_CATEGORY_BUTTONS),
    menuItems: readStorage(STORAGE_KEYS.menuItems, []),
    socialChannels: readStorage(STORAGE_KEYS.socialChannels, DEFAULT_SOCIAL_CHANNELS),
    advertisers: readStorage(STORAGE_KEYS.advertisers, []),
    submissions: readStorage(STORAGE_KEYS.submissions, []),
    giveaways: readStorage(STORAGE_KEYS.giveaways, []),
    giveawayEntries: readStorage(STORAGE_KEYS.giveawayEntries, []),
    customHolidays: readStorage(STORAGE_KEYS.customHolidays, []),
    feedbackItems: readStorage(STORAGE_KEYS.feedbackItems, []),
    hiddenAds: readStorage(STORAGE_KEYS.hiddenAds, []),
    hiddenMenu: readStorage(STORAGE_KEYS.hiddenMenu, []),
    hiddenGiveaways: readStorage(STORAGE_KEYS.hiddenGiveaways, [])
  };

  function save(collectionName) {
    if (STORAGE_KEYS[collectionName]) {
      writeStorage(STORAGE_KEYS[collectionName], local[collectionName]);
    }
  }

  function mergeByKey(localList, remoteList, keyFn, hiddenList) {
    const hidden = new Set(hiddenList || []);
    const seen = new Set();
    const out = [];
    const push = (item, fromRemote) => {
      if (!item || typeof item !== "object") return;
      const k = String(keyFn(item) || "").trim();
      if (!k || hidden.has(k) || seen.has(k)) return;
      seen.add(k);
      out.push(Object.assign({}, item, { _remote: Boolean(fromRemote) }));
    };
    (localList || []).forEach((it) => push(it, false));
    (remoteList || []).forEach((it) => push(it, true));
    return out;
  }

  function getAds() {
    return mergeByKey(local.ads, remote.ads, (a) => a.syncKey || a.id || a.title, local.hiddenAds)
      .slice()
      .sort((a, b) => (Number(b.createdAt) || 0) - (Number(a.createdAt) || 0));
  }

  function getMenuItems() {
    return mergeByKey(local.menuItems, remote.menuItems, (m) => m.syncKey || m.id || m.title, local.hiddenMenu)
      .slice()
      .sort((a, b) => (Number(a.sortOrder) || 0) - (Number(b.sortOrder) || 0));
  }

  function getGiveaways() {
    return mergeByKey(local.giveaways, remote.giveaways, (g) => g.syncKey || g.id || g.title, local.hiddenGiveaways)
      .slice()
      .sort((a, b) => (Number(b.createdAt) || 0) - (Number(a.createdAt) || 0));
  }

  function getCategoryButtons() {
    const hasLocalCustom = localStorage.getItem(STORAGE_KEYS.categoryButtons) !== null;
    const raw = hasLocalCustom ? local.categoryButtons : (remote.categoryButtons.length ? remote.categoryButtons : DEFAULT_CATEGORY_BUTTONS);
    const list = Array.isArray(raw) ? raw.slice() : DEFAULT_CATEGORY_BUTTONS.slice();
    if (!list.some((b) => b && b.categoryKey === "HUMANITARIAN")) {
      list.push({ categoryKey: "HUMANITARIAN", customLabel: "", emoji: "🤝", filterKeyword: "", sortOrder: list.length, isVisible: true, isBuiltIn: true });
    }
    return list.sort((a, b) => (Number(a.sortOrder) || 0) - (Number(b.sortOrder) || 0));
  }

  function getSocialChannels() {
    const hasLocalCustom = localStorage.getItem(STORAGE_KEYS.socialChannels) !== null;
    const base = hasLocalCustom ? local.socialChannels : (remote.socialChannels.length ? remote.socialChannels : DEFAULT_SOCIAL_CHANNELS);
    return base.slice().sort((a, b) => (Number(a.sortOrder) || 0) - (Number(b.sortOrder) || 0));
  }

  function getPricingPlans() {
    const hasLocalCustom = localStorage.getItem(STORAGE_KEYS.pricingPlans) !== null;
    const base = hasLocalCustom ? local.pricingPlans : (remote.pricingPlans.length ? remote.pricingPlans : DEFAULT_PRICING_PLANS);
    return base.slice().sort((a, b) => (Number(a.sortOrder) || 0) - (Number(b.sortOrder) || 0));
  }

  function getCustomHolidays() {
    const hasLocalCustom = localStorage.getItem(STORAGE_KEYS.customHolidays) !== null;
    const base = hasLocalCustom ? local.customHolidays : remote.holidays;
    return base.slice().sort((a, b) => (Number(a.sortOrder) || 0) - (Number(b.sortOrder) || 0));
  }

  function ensureLocalSeeded(collectionName, getterFn) {
    const key = STORAGE_KEYS[collectionName];
    if (key && localStorage.getItem(key) === null && typeof getterFn === "function") {
      local[collectionName] = getterFn().map(stripInternal);
      save(collectionName);
    }
  }

  function upsertInLocal(collectionName, keyField, item, hiddenCollectionName) {
    const list = (local[collectionName] || []).slice();
    const keyVal = item[keyField];
    const clean = stripInternal(item);
    const idx = list.findIndex((x) => x[keyField] === keyVal);
    if (idx >= 0) {
      list[idx] = Object.assign({}, list[idx], clean);
    } else {
      list.unshift(clean);
    }
    local[collectionName] = list;
    save(collectionName);
    if (hiddenCollectionName && Array.isArray(local[hiddenCollectionName])) {
      local[hiddenCollectionName] = local[hiddenCollectionName].filter((k) => String(k) !== String(keyVal));
      save(hiddenCollectionName);
    }
  }

  function removeFromLocal(collectionName, keyField, keyVal, hiddenCollectionName) {
    const target = String(keyVal);
    local[collectionName] = (local[collectionName] || []).filter((x) => String(x[keyField]) !== target);
    save(collectionName);
    const remoteList = Array.isArray(remote[collectionName]) ? remote[collectionName] : [];
    const existsInRemote = remoteList.some((x) => String(x.syncKey || x[keyField] || x.id || x.title) === target);
    if (hiddenCollectionName && existsInRemote) {
      const set = new Set(local[hiddenCollectionName] || []);
      set.add(target);
      local[hiddenCollectionName] = Array.from(set);
      save(hiddenCollectionName);
    }
  }

  function normalizeAdConfig(raw) {
    const src = raw && typeof raw === "object" ? raw : {};
    const interval = Number(src.feedInterval);
    const maxG = Number(src.maxGoogleInFeed);
    const mode = String(src.mixMode || "ALTERNATE").toUpperCase();
    return {
      googleAdsEnabled: src.googleAdsEnabled !== false,
      feedInterval: Math.max(2, Math.min(6, Number.isFinite(interval) && interval > 0 ? Math.round(interval) : 3)),
      mixMode: mode === "OWN_FIRST" ? "OWN_FIRST" : "ALTERNATE",
      maxGoogleInFeed: Math.max(1, Math.min(8, Number.isFinite(maxG) && maxG > 0 ? Math.round(maxG) : 4)),
      webInFeedSlotId: String(src.webInFeedSlotId || "").replace(/[^0-9]/g, "").slice(0, 24),
      webDetailSlotId: String(src.webDetailSlotId || "").replace(/[^0-9]/g, "").slice(0, 24),
      androidNativeUnitId: String(src.androidNativeUnitId || "").trim().slice(0, 80)
    };
  }

  function getAdConfig() {
    const hasLocal = localStorage.getItem(STORAGE_KEYS.adConfig) !== null;
    if (hasLocal) {
      return normalizeAdConfig(readStorage(STORAGE_KEYS.adConfig, DEFAULT_AD_CONFIG));
    }
    if (remote.adConfig) {
      return normalizeAdConfig(remote.adConfig);
    }
    return normalizeAdConfig(DEFAULT_AD_CONFIG);
  }

  function saveAdConfig(cfg) {
    const clean = normalizeAdConfig(cfg);
    writeStorage(STORAGE_KEYS.adConfig, clean);
    remote.adConfig = clean;
    return clean;
  }

  function computeFeedAdSlot(breakIndex, ownAdsCount, rawCfg) {
    if (breakIndex < 0) return null;
    const cfg = normalizeAdConfig(rawCfg || getAdConfig());
    const hasOwn = ownAdsCount > 0;
    const pickGoogle = (googleIdx) => {
      if (!cfg.googleAdsEnabled || googleIdx >= cfg.maxGoogleInFeed) return null;
      return {
        type: googleIdx % 2 === 0 ? "GOOGLE_BANNER" : "GOOGLE_NATIVE",
        googleIndex: googleIdx
      };
    };
    if (!hasOwn) return pickGoogle(breakIndex);
    if (cfg.mixMode === "OWN_FIRST") {
      if (breakIndex < ownAdsCount) return { type: "OWN_AD", adIndex: breakIndex };
      return pickGoogle(breakIndex - ownAdsCount) || { type: "OWN_AD", adIndex: breakIndex % ownAdsCount };
    }
    if (breakIndex % 2 === 0) {
      return { type: "OWN_AD", adIndex: Math.floor(breakIndex / 2) % ownAdsCount };
    }
    const gIdx = Math.floor(breakIndex / 2);
    return pickGoogle(gIdx) || { type: "OWN_AD", adIndex: (gIdx + Math.floor(ownAdsCount / 2)) % ownAdsCount };
  }

  function applyRemoteFeed(data) {
    if (!data || typeof data !== "object") return;
    if (Array.isArray(data.ads)) remote.ads = data.ads;
    if (Array.isArray(data.menuItems)) remote.menuItems = data.menuItems;
    if (Array.isArray(data.giveaways)) remote.giveaways = data.giveaways;
    if (Array.isArray(data.socialChannels)) remote.socialChannels = data.socialChannels;
    if (Array.isArray(data.categoryButtons)) remote.categoryButtons = data.categoryButtons;
    if (Array.isArray(data.pricingPlans)) remote.pricingPlans = data.pricingPlans;
    if (Array.isArray(data.holidays)) remote.holidays = data.holidays;
    if (data.adConfig && typeof data.adConfig === "object") {
      remote.adConfig = normalizeAdConfig(data.adConfig);
    }
  }

  function stripInternal(item) {
    const copy = Object.assign({}, item);
    delete copy._remote;
    return copy;
  }

  function toAndroidImageUri(uri) {
    const val = String(uri || "").trim();
    const hit = IMAGE_PRESETS.find((p) => p.value === val || p.drawable === val);
    if (hit) return hit.drawable;
    if (/^assets\/[a-zA-Z0-9._-]+$/.test(val)) return `https://yahalyva.pp.ua/${val}`;
    if (/^data:image\/(?:jpeg|jpg|png|webp|gif);base64,[A-Za-z0-9+/=]+$/i.test(val)) return val;
    return normalizeCloudImageUrl(val) || safeUrl(val) || val;
  }

  function buildFullFeedPayload(coreState) {
    const allDeals = (coreState && Array.isArray(coreState.allDealsForExport) ? coreState.allDealsForExport : (coreState.deals || []));
    const deals = allDeals
      .filter((d) => d && d.title && d.isPublished !== false)
      .slice(0, 60)
      .map((d) => ({
        syncKey: String(d.syncKey || makeId("web_deal")),
        title: String(d.title || "").trim(),
        summary: String(d.summary || "").trim(),
        description: String(d.description || "").trim(),
        category: String(d.category || "GRATISPROBEN"),
        badge: String(d.badge || "NEU"),
        brandName: String(d.brandName || "YaHalyava").trim(),
        promoCode: String(d.promoCode || "").trim(),
        targetUrl: safeUrl(d.targetUrl) || "",
        previousTargetUrl: safeUrl(d.previousTargetUrl) || "",
        isLinkApproved: d.isLinkApproved !== false,
        imageUri: toAndroidImageUri(d.imageUri) || "drawable:img_deal_samples",
        expiresAtLabel: String(d.expiresAtLabel || "").trim(),
        isFeatured: Boolean(d.isFeatured),
        isPublished: d.isPublished !== false,
        createdAt: Number(d.createdAt) || Date.now()
      }));

    const ads = getAds().map((a) => ({
      syncKey: String(a.syncKey || a.id || makeId("web_ad")),
      title: String(a.title || "").trim(),
      adType: String(a.adType || "TEXT_AD"),
      slot: String(a.slot || "FEED_INLINE"),
      imageUri: toAndroidImageUri(a.imageUri) || "",
      targetUrl: safeUrl(a.targetUrl) || "",
      htmlCode: String(a.htmlCode || ""),
      textHeadline: String(a.textHeadline || a.title || "").trim(),
      textBody: String(a.textBody || "").trim(),
      textCtaLabel: String(a.textCtaLabel || "Детальніше →").trim(),
      textAccentColor: String(a.textAccentColor || "CORAL"),
      heightDp: Math.max(72, Math.min(260, Number(a.heightDp) || 120)),
      isActive: a.isActive !== false,
      durationValue: Math.max(0, Number(a.durationValue) || 0),
      durationUnit: String(a.durationUnit || "UNLIMITED"),
      expiresAtMillis: a.expiresAtMillis ? Number(a.expiresAtMillis) : null,
      createdAt: Number(a.createdAt) || Date.now()
    }));

    const giveaways = getGiveaways().map((g) => ({
      syncKey: String(g.syncKey || g.id || makeId("web_gw")),
      title: String(g.title || "").trim(),
      prizeDescription: String(g.prizeDescription || "").trim(),
      emoji: String(g.emoji || "🎁"),
      drawDateLabel: String(g.drawDateLabel || "").trim(),
      minPointsRequired: Math.max(0, Number(g.minPointsRequired) || 0),
      isActive: g.isActive !== false,
      winnerName: String(g.winnerName || ""),
      createdAt: Number(g.createdAt) || Date.now()
    }));

    const menuItems = getMenuItems().map((m) => ({
      syncKey: String(m.syncKey || m.id || makeId("web_menu")),
      parentKey: m.parentKey ? String(m.parentKey) : null,
      title: String(m.title || "").trim(),
      subtitle: String(m.subtitle || "").trim(),
      iconKey: String(m.iconKey || "STAR"),
      customIconUri: safeUrl(m.customIconUri) || "",
      actionType: String(m.actionType || "INFO_PAGE"),
      actionValue: m.actionType === "EXTERNAL_URL" ? safeUrl(m.actionValue) : String(m.actionValue || "").trim(),
      imageUri: toAndroidImageUri(m.imageUri) || "",
      bodyText: String(m.bodyText || "").trim(),
      ctaLabel: String(m.ctaLabel || "").trim(),
      sortOrder: Number(m.sortOrder) || 0,
      isVisible: m.isVisible !== false,
      isPublished: m.isPublished !== false
    }));

    const rawAnn = coreState && coreState.announcement;
    const cleanAnn = rawAnn && typeof rawAnn === "object"
      ? {
          id: String(rawAnn.id || `ota_${Date.now()}`),
          title: String(rawAnn.title || "").trim(),
          message: String(rawAnn.message || "").trim(),
          targetUrl: safeUrl(rawAnn.targetUrl) || "",
          isActive: Boolean(rawAnn.isActive)
        }
      : {
          id: `ota_${Date.now()}`,
          title: "🚀 Живі оновлення YaHalyava",
          message: "Свіжі акції, реклама, меню та розіграші оновлено!",
          targetUrl: "https://yahalyva.pp.ua",
          isActive: false
        };

    return {
      feedVersion: (Number(coreState && coreState.feedVersion) || 2) + 1,
      updatedAt: new Date().toISOString(),
      announcement: cleanAnn,
      deals,
      ads,
      giveaways,
      menuItems,
      socialChannels: getSocialChannels().map((s) => Object.assign(stripInternal(s), { url: safeUrl(s.url) || "" })),
      categoryButtons: getCategoryButtons().map(stripInternal),
      pricingPlans: getPricingPlans().map(stripInternal),
      holidays: getCustomHolidays().map(stripInternal),
      adConfig: getAdConfig()
    };
  }

  function importFeedPayload(parsed) {
    if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) {
      throw new Error("INVALID_JSON_ROOT");
    }
    if (Array.isArray(parsed.ads)) {
      local.ads = parsed.ads.filter((x) => x && x.title).map((a) => Object.assign({}, a, { syncKey: a.syncKey || makeId("imp_ad"), targetUrl: safeUrl(a.targetUrl) }));
      local.hiddenAds = [];
      save("ads");
      save("hiddenAds");
    }
    if (Array.isArray(parsed.menuItems)) {
      local.menuItems = parsed.menuItems.filter((x) => x && x.title).map((m) => Object.assign({}, m, {
        syncKey: m.syncKey || makeId("imp_menu"),
        actionValue: m.actionType === "EXTERNAL_URL" ? safeUrl(m.actionValue) : String(m.actionValue || "").trim(),
        customIconUri: safeUrl(m.customIconUri) || ""
      }));
      local.hiddenMenu = [];
      save("menuItems");
      save("hiddenMenu");
    }
    if (Array.isArray(parsed.giveaways)) {
      local.giveaways = parsed.giveaways.filter((x) => x && x.title).map((g) => Object.assign({}, g, { syncKey: g.syncKey || makeId("imp_gw") }));
      local.hiddenGiveaways = [];
      save("giveaways");
      save("hiddenGiveaways");
    }
    if (Array.isArray(parsed.socialChannels)) {
      local.socialChannels = parsed.socialChannels.filter((x) => x && x.title).map((s) => Object.assign({}, s, { id: s.id || makeId("imp_soc"), url: safeUrl(s.url) }));
      save("socialChannels");
    }
    if (Array.isArray(parsed.categoryButtons) && parsed.categoryButtons.length) {
      local.categoryButtons = parsed.categoryButtons.filter((x) => x && x.categoryKey);
      save("categoryButtons");
    }
    if (Array.isArray(parsed.pricingPlans)) {
      local.pricingPlans = parsed.pricingPlans.filter((x) => x && x.title);
      save("pricingPlans");
    }
    if (Array.isArray(parsed.holidays)) {
      local.customHolidays = parsed.holidays.filter((x) => x && (x.customTitle || x.code));
      save("customHolidays");
    }
    if (parsed.adConfig && typeof parsed.adConfig === "object") {
      saveAdConfig(parsed.adConfig);
    }
  }

  function utf8ToBase64(text) {
    const bytes = new TextEncoder().encode(String(text));
    let binary = "";
    const chunk = 0x8000;
    for (let i = 0; i < bytes.length; i += chunk) {
      binary += String.fromCharCode.apply(null, Array.from(bytes.subarray(i, i + chunk)));
    }
    return btoa(binary);
  }

  function base64ToUtf8(b64) {
    try {
      const clean = String(b64 || "").replace(/\s+/g, "");
      const binary = atob(clean);
      const bytes = new Uint8Array(binary.length);
      for (let i = 0; i < binary.length; i++) bytes[i] = binary.charCodeAt(i);
      return new TextDecoder().decode(bytes);
    } catch (_) {
      return "";
    }
  }

  async function publishFeedToGitHub(token, payload) {
    const cleanToken = String(token || "").trim();
    if (!cleanToken) return { ok: false, error: "Введіть GitHub Token (з правом Contents: Read and write)." };
    const endpoint = `https://api.github.com/repos/${GITHUB_OWNER}/${GITHUB_REPO}/contents/${GITHUB_FEED_PATH}`;
    const headers = {
      Accept: "application/vnd.github+json",
      Authorization: `Bearer ${cleanToken}`,
      "X-GitHub-Api-Version": "2022-11-28"
    };
    try {
      for (let attempt = 0; attempt < 2; attempt++) {
        let existingSha;
        let remoteVersion = 0;
        const getRes = await fetch(`${endpoint}?ref=${encodeURIComponent(GITHUB_BRANCH)}&t=${Date.now()}`, { headers, cache: "no-store" });
        if (getRes.ok) {
          const meta = await getRes.json();
          if (meta && meta.sha) existingSha = meta.sha;
          if (meta && meta.content) {
            try {
              const decoded = JSON.parse(base64ToUtf8(meta.content));
              if (decoded && Number(decoded.feedVersion) > 0) {
                remoteVersion = Number(decoded.feedVersion);
              }
            } catch (_) {}
          }
        } else if (getRes.status === 401 || getRes.status === 403) {
          return { ok: false, error: `GitHub відхилив токен (HTTP ${getRes.status}). Перевірте права Contents: Read and write.` };
        } else if (getRes.status !== 404) {
          return { ok: false, error: `Помилка читання GitHub (HTTP ${getRes.status}).` };
        }

        const effectiveVersion = Math.max(Number(payload && payload.feedVersion) || 2, remoteVersion + 1, 2);
        const effectivePayload = Object.assign({}, payload, {
          feedVersion: effectiveVersion,
          updatedAt: new Date().toISOString()
        });
        const jsonText = JSON.stringify(effectivePayload, null, 2) + "\n";
        const body = {
          message: `chore(feed): update portal-feed.json v${effectiveVersion} from web admin`,
          content: utf8ToBase64(jsonText),
          branch: GITHUB_BRANCH
        };
        if (existingSha) body.sha = existingSha;

        const putRes = await fetch(endpoint, {
          method: "PUT",
          headers: Object.assign({}, headers, { "Content-Type": "application/json" }),
          body: JSON.stringify(body)
        });
        if (putRes.status === 409 && attempt === 0) {
          continue;
        }
        if (!putRes.ok) {
          let detail = "";
          try {
            const errJson = await putRes.json();
            detail = errJson && errJson.message ? `: ${errJson.message}` : "";
          } catch (_) {}
          return { ok: false, error: `Не вдалося зберегти (HTTP ${putRes.status})${detail}` };
        }
        const saved = await putRes.json();
        const commitUrl = saved && saved.commit && saved.commit.html_url ? safeUrl(saved.commit.html_url) : "";
        return { ok: true, commitUrl, feedVersion: effectiveVersion };
      }
      return { ok: false, error: "Конфлікт версій на GitHub — спробуйте ще раз." };
    } catch (err) {
      return { ok: false, error: "Помилка мережі при підключенні до GitHub." };
    }
  }

  function resolveCustomHolidayMatch(overrideCode) {
    const list = getCustomHolidays().filter((h) => h.isEnabled !== false);
    if (overrideCode && String(overrideCode).startsWith("CUSTOM:")) {
      const targetId = String(overrideCode).slice("CUSTOM:".length);
      return list.find((h) => String(h.id) === targetId) || null;
    }
    if (overrideCode && overrideCode !== "AUTO") return null;
    const now = new Date();
    const cur = (now.getMonth() + 1) * 100 + now.getDate();
    return list.find((h) => {
      const sm = Math.max(1, Math.min(12, Number(h.startMonth) || 1));
      const sd = Math.max(1, Math.min(31, Number(h.startDay) || 1));
      const em = Math.max(1, Math.min(12, Number(h.endMonth) || 12));
      const ed = Math.max(1, Math.min(31, Number(h.endDay) || 31));
      const start = sm * 100 + sd;
      const end = em * 100 + ed;
      return start <= end ? (cur >= start && cur <= end) : (cur >= start || cur <= end);
    }) || null;
  }

  window.YaHalyavaStore = {
    GITHUB_OWNER,
    GITHUB_REPO,
    GITHUB_BRANCH,
    IMAGE_PRESETS,
    AD_TYPES,
    AD_SLOTS,
    AD_DURATION_UNITS,
    AD_ACCENTS,
    AD_CURRENCIES,
    AD_ORDER_STATUSES,
    MENU_ACTION_TYPES,
    MENU_ICON_KEYS,
    SOCIAL_CHANNEL_TYPES,
    SOCIAL_PLATFORMS,
    HOLIDAY_STYLES,
    DEFAULT_CATEGORY_BUTTONS,
    tr,
    escapeHtml,
    safeUrl,
    normalizeUserUrl,
    normalizeCloudImageUrl,
    safeImageUrl,
    makeId,
    menuIconEmoji,
    socialPlatformEmoji,
    formatCurrencyAmount,
    labelFromList,
    computeExpiresAt,
    isAdLive,
    local,
    save,
    getAds,
    getMenuItems,
    getGiveaways,
    getCategoryButtons,
    getSocialChannels,
    getPricingPlans,
    getCustomHolidays,
    getAdConfig,
    saveAdConfig,
    normalizeAdConfig,
    computeFeedAdSlot,
    ensureLocalSeeded,
    upsertInLocal,
    removeFromLocal,
    applyRemoteFeed,
    buildFullFeedPayload,
    importFeedPayload,
    publishFeedToGitHub,
    resolveCustomHolidayMatch
  };
})();
