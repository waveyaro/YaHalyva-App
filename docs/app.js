(() => {
  const LIVE_SYNC_ENDPOINT = "/.netlify/functions/sync-deals";
  const FEED_SOURCES = [
    "https://raw.githubusercontent.com/waveyaro/YaHalyva-App/main/portal-feed.json",
    "https://raw.githubusercontent.com/waveyaro/YaHalyava-/main/portal-feed.json",
    "./portal-feed.json"
  ];

  // Matches Android AdminPreferencesRepository PBKDF2-HMAC-SHA256 defaults
  const ANDROID_DEFAULT_ADMIN_EMAIL = "yarovoycoffe@gmail.com";
  const OWNER_RECOVERY_EMAIL = "waveyaro@gmail.com";
  const ANDROID_INITIAL_SALT_HEX = "7a91c4e208b53f16d490a2c7e8513b6f";
  const ANDROID_INITIAL_HASH_HEX = "e499c4c8ea763ec1edc11e240fca32383729f64a642a12e4b684c009e4fbd733";

  const I18N = {
    uk: {
      nav_home: "Шара",
      nav_saved: "Скарбничка",
      nav_menu: "Меню",
      nav_admin: "Адмінка",
      patriotic_line1: "Немає війни • Слава Україні!",
      patriotic_line2: "Зроблено в Україні",
      auto_holiday: "Авто-свято",
      brand_subtop: "Світ халяви, знижок і гумору",
      search_placeholder: "Шукати шару, пробники, промокоди...",
      tool_match: "Підбір",
      tool_ai: "ІІ-Чат",
      tv_hint_title: "Режим Smart TV активовано:",
      tv_hint_body: "керуйте стрілками пульта ◀ ▲ ▼ ▶ та кнопкою OK / Enter",
      btn_next_joke: "Ще жарт",
      featured_title: "Гаряча шара та партнери UA / DE 🔥",
      feed_title: "Свіжі пропозиції та халява",
      saved_title: "Моя скарбничка шари",
      partners_title: "Партнерські мережі UA / DE",
      install_subtitle: "Один портал для смартфонів Android, ПК, планшетів та Smart TV.",
      guide_android: "Завантажте актуальний APK напряму без Google Play.",
      guide_pc: "Перемикайте вигляд між смартфоном, ПК або Smart TV у будь-який момент.",
      claim: "До акції →",
      copied: "Скопійовано: ",
      empty_saved: "У скарбничці поки порожньо. Натисніть зірочку на будь-якій акції!"
    },
    de: {
      nav_home: "Deals",
      nav_saved: "Gemerkte",
      nav_menu: "Menü",
      nav_admin: "Admin",
      patriotic_line1: "Kein Krieg • Ruhm der Ukraine!",
      patriotic_line2: "Hergestellt in der Ukraine",
      auto_holiday: "Auto-Fest",
      brand_subtop: "Gratis-Welt, Rabatte & Humor",
      search_placeholder: "Aktionen, Gratisproben, Gutscheine suchen...",
      tool_match: "Suche",
      tool_ai: "KI-Chat",
      tv_hint_title: "Smart-TV-Modus aktiv:",
      tv_hint_body: "Navigation mit Fernbedienung ◀ ▲ ▼ ▶ & OK / Enter",
      btn_next_joke: "Nächster Witz",
      featured_title: "Top-Empfehlungen & Partner UA / DE 🔥",
      feed_title: "Aktuelle Aktionen & Gratis-Deals",
      saved_title: "Gespeicherte Aktionen",
      partners_title: "Partnernetzwerke UA / DE",
      install_subtitle: "Ein Portal für Android-Handys, PC, Tablets und Smart TV.",
      guide_android: "Aktuelle APK direkt über GitHub Releases ohne Google Play laden.",
      guide_pc: "Jederzeit zwischen Smartphone-, PC- und Smart-TV-Ansicht wechseln.",
      claim: "Zum Deal →",
      copied: "Kopiert: ",
      empty_saved: "Noch keine Favoriten gespeichert."
    },
    en: {
      nav_home: "Deals",
      nav_saved: "Saved",
      nav_menu: "Menu",
      nav_admin: "Admin",
      patriotic_line1: "No War • Glory to Ukraine!",
      patriotic_line2: "Made in Ukraine",
      auto_holiday: "Auto Holiday",
      brand_subtop: "Freebies, discounts & humor",
      search_placeholder: "Search freebies, giveaways, coupons...",
      tool_match: "Match",
      tool_ai: "AI Chat",
      tv_hint_title: "Smart TV Mode Active:",
      tv_hint_body: "Use remote arrows ◀ ▲ ▼ ▶ and OK / Enter",
      btn_next_joke: "Next Joke",
      featured_title: "Featured UA & DE Partner Picks 🔥",
      feed_title: "Latest Deals & Freebies",
      saved_title: "Saved Deals",
      partners_title: "Partner Networks UA / DE",
      install_subtitle: "One responsive portal for Android phones, PCs, tablets, and Smart TVs.",
      guide_android: "Download the latest APK directly from GitHub Releases without Google Play.",
      guide_pc: "Switch instantly between Mobile, PC, and Smart TV layouts in any browser.",
      claim: "Claim Offer →",
      copied: "Copied: ",
      empty_saved: "No saved deals yet. Tap the star on any deal card!"
    },
    ru: {
      nav_home: "Акции",
      nav_saved: "Избранное",
      nav_menu: "Меню",
      nav_admin: "Админка",
      patriotic_line1: "Нет войне • Слава Украине!",
      patriotic_line2: "Сделано в Украине",
      auto_holiday: "Авто-праздник",
      brand_subtop: "Мир халявы, скидок и юмора",
      search_placeholder: "Поиск акций, пробников, промокодов...",
      tool_match: "Подбор",
      tool_ai: "ИИ-Чат",
      tv_hint_title: "Режим Smart TV активен:",
      tv_hint_body: "управляйте стрелками пульта ◀ ▲ ▼ ▶ и кнопкой OK / Enter",
      btn_next_joke: "Ещё шутка",
      featured_title: "Топ предложения и партнёры UA / DE 🔥",
      feed_title: "Свежие акции и халява",
      saved_title: "Избранные акции",
      partners_title: "Партнёрские сети UA / DE",
      install_subtitle: "Единый портал для смартфонов Android, ПК, планшетов и Smart TV.",
      guide_android: "Скачайте актуальный APK напрямую без Google Play.",
      guide_pc: "Переключайте режим экрана под смартфон, ПК или Smart TV в один клик.",
      claim: "К акции →",
      copied: "Скопировано: ",
      empty_saved: "В избранном пока пусто. Нажмите звёздочку на любой карточке!"
    }
  };

  const CATEGORIES = [
    { key: "ALL", uk: "Усе на шару", de: "Alle", en: "All Deals", ru: "Все" },
    { key: "GRATISPROBEN", uk: "Пробники за так", de: "Gratisproben", en: "Free Samples", ru: "Пробники" },
    { key: "GEWINNSPIELE", uk: "Розіграші", de: "Gewinnspiele", en: "Giveaways", ru: "Розыгрыши" },
    { key: "PRODUKTTESTS", uk: "Тест-драйв", de: "Produkttests", en: "Product Tests", ru: "Тесты" },
    { key: "GUTSCHEINE", uk: "Промокоди", de: "Gutscheine", en: "Coupons", ru: "Промокоды" }
  ];

  const HOLIDAY_PRESETS = [
    {
      code: "ST_NICHOLAS",
      emoji: "🎅🎁",
      themeClass: "",
      matches: (m, d) => m === 12 && d >= 1 && d <= 19,
      title: { uk: "Святий Миколай", de: "Nikolaustag", en: "St. Nicholas Day", ru: "Святой Николай" },
      greeting: {
        uk: "Святий Миколай уже пакує шару під подушку — головне, щоб туди влізли всі промокоди та кава з бубликами!",
        de: "Der Nikolaus packt schon Gratis-Deals in die Stiefel — schnell Gutscheine abstauben!",
        en: "St. Nicholas is packing freebies under your pillow — grab every promo code before morning!",
        ru: "Святой Николай уже пакует халяву под подушку — главное, чтобы влезли все промокоды!"
      }
    },
    {
      code: "CHRISTMAS",
      emoji: "🎄⭐",
      themeClass: "theme-christmas",
      matches: (m, d) => m === 12 && d >= 20 && d <= 26,
      title: { uk: "Різдво Христове", de: "Weihnachten", en: "Christmas", ru: "Рождество" },
      greeting: {
        uk: "Різдвяне диво поруч: зірка сяє, колядка лунає, а знижки на YaHalyava падають самі, як пухкий сніг!",
        de: "Weihnachtszauber auf YaHalyava: Festliche Deals und Rabatte rieseln wie frischer Schnee!",
        en: "Christmas magic is here: festive stars shine bright and fresh deals fall like snow!",
        ru: "Рождественское чудо рядом: звезда сияет, а скидки на YaHalyava падают сами, как снег!"
      }
    },
    {
      code: "NEW_YEAR",
      emoji: "🎆🥂",
      themeClass: "theme-new-year",
      matches: (m, d) => (m === 12 && d >= 27) || (m === 1 && d <= 7),
      title: { uk: "Новий Рік", de: "Neujahr", en: "New Year", ru: "Новый год" },
      greeting: {
        uk: "З прийдешнім Новим Роком! Бажаємо, щоб у новому році ціни падали швидше за конфетті, а шара не закінчувалась!",
        de: "Frohes neues Jahr! Mögen die Preise schneller fallen als Konfetti und die Gratis-Deals nie enden!",
        en: "Happy New Year! May prices drop faster than confetti and freebies keep flowing all year!",
        ru: "С Новым годом! Пусть в новом году цены падают быстрее конфетти, а халява не кончается!"
      }
    },
    {
      code: "VALENTINE",
      emoji: "💘🌹",
      themeClass: "theme-valentine",
      matches: (m, d) => m === 2 && d >= 10 && d <= 16,
      title: { uk: "День закоханих", de: "Valentinstag", en: "Valentine's Day", ru: "День влюблённых" },
      greeting: {
        uk: "Кохання коханням, а безкоштовна кава та знижка 50% роблять серцебиття ще приємнішим!",
        de: "Liebe geht durch den Magen — und durch die besten Gratis-Deals des Tages!",
        en: "Love is in the air, and freebies make every heartbeat even sweeter!",
        ru: "Любовь любовью, а бесплатный кофе и скидки делают сердцебиение ещё приятнее!"
      }
    },
    {
      code: "EASTER",
      emoji: "🐣🌷",
      themeClass: "",
      matches: (m, d) => m === 4 && d >= 1 && d <= 20,
      title: { uk: "Великдень і Весна", de: "Ostern & Frühling", en: "Easter & Spring", ru: "Пасха и Весна" },
      greeting: {
        uk: "Весна розквітає! Смачної паски, сонячного настрою та найсвіжіших безкоштовних знахідок!",
        de: "Frühlingserwachen! Sonnige Grüße und die frischesten Gratis-Angebote der Saison!",
        en: "Spring is blooming! Wishing you warm sunshine and the freshest freebies!",
        ru: "Весна расцветает! Солнечного настроения и самых свежих бесплатных находок!"
      }
    },
    {
      code: "UKRAINE_DAY",
      emoji: "🌾💙",
      themeClass: "theme-ukraine",
      matches: (m, d) => m === 8 && d >= 20 && d <= 26,
      title: { uk: "День Незалежності України", de: "Unabhängigkeitstag", en: "Independence Day", ru: "День Независимости Украины" },
      greeting: {
        uk: "З Днем Незалежності, незламна Україно! Синьо-жовте серце б'ється в ритмі свободи!",
        de: "Alles Gute zum Unabhängigkeitstag der Ukraine! Blau-gelbe Solidarität!",
        en: "Happy Independence Day, Ukraine! Strong, free, and full of unbreakable spirit!",
        ru: "С Днём Независимости, несокрушимая Украина! Сине-жёлтое сердце бьётся в ритме свободы!"
      }
    },
    {
      code: "HALLOWEEN",
      emoji: "🎃🕯️",
      themeClass: "theme-halloween",
      matches: (m, d) => (m === 10 && d >= 25) || (m === 11 && d <= 2),
      title: { uk: "Гелловін", de: "Halloween", en: "Halloween", ru: "Хэллоуин" },
      greeting: {
        uk: "Цукерки або шара! Сьогодні страшні лише повні цінники без знижок!",
        de: "Süßes oder Gratis-Deals! Gruselig sind heute nur volle Preise ohne Rabatt!",
        en: "Trick or Freebie! The only scary thing today is paying full price!",
        ru: "Сладость или халява! Сегодня страшны только полные ценники без скидок!"
      }
    }
  ];

  const JOKES = [
    "На шару і оцет солодкий, а з промокодом YaHalyava — ще й доставка безкоштовна!",
    "Хто рано встає — тому знижка 50% і безкоштовна кава з Німеччини дістається!",
    "Справжній мисливець за халявою бачить слово GRATIS навіть через зачинені штори!",
    "Порада дня: не купуй за повну ціну те, що можна протестувати за так!"
  ];

  const STARTER_DEALS = [
    {
      syncKey: "sponsored_ua_seed_1",
      title: "На шару: Еспресо-набір + догляд «Аби сусід позаздрив!»",
      summary: "Локальний партнер UA: безкоштовний тест-бокс із кавою та сироваткою поштою!",
      description: "1. Тисни кнопку акції.\n2. Заповни форму доставки.\n3. Отримай подарунковий бокс та посмішку дня!",
      category: "GRATISPROBEN",
      badge: "GRATIS",
      brandName: "Aroma & Kozak UA",
      promoCode: "SHARA2026",
      targetUrl: "https://www.salesdoubler.com.ua",
      imageUri: "assets/img_deal_samples_1796315687202.jpg",
      expiresAtLabel: "Поки не розгребли",
      isFeatured: true
    },
    {
      syncKey: "sponsored_de_seed_1",
      title: "15 € Gutschein + 10% кешбек «На пампушки вистачить!»",
      summary: "Локальний партнер DE: секретний промокод для онлайн-шопінгу в Німеччині!",
      description: "1. Скопіюй промокод HALYAVA15.\n2. Перейди до німецького партнера.\n3. Застосуй у кошику та економ одразу!",
      category: "GUTSCHEINE",
      badge: "TOP",
      brandName: "SparFuchs Berlin DE",
      promoCode: "HALYAVA15",
      targetUrl: "https://www.google.com/search?q=gutscheine+deutschland",
      imageUri: "assets/img_ad_banner_de_1796315687784.jpg",
      expiresAtLabel: "До 30.12.2026",
      isFeatured: true
    },
    {
      syncKey: "seed_tech_club",
      title: "Мега-розіграш: 5G-смартфон + навушники «Шумодав від порад»",
      summary: "Виграй смартфон і топові навушники безкоштовно!",
      description: "Умови участі:\n1. Вік 18+ та гарний настрій.\n2. Залиш email для розіграшу.",
      category: "GEWINNSPIELE",
      badge: "HOT",
      brandName: "TechClub Kozak",
      promoCode: "",
      targetUrl: "https://www.google.com/search?q=gewinnspiel+technik+deutschland",
      imageUri: "assets/img_deal_prizes_1796315688180.jpg",
      expiresAtLabel: "До 31.12.2026",
      isFeatured: true
    },
    {
      syncKey: "seed_konsumtest",
      title: "Produkttest: Новинки для дому без жодної копійки",
      summary: "Тестуй гаджети безкоштовно — залишай товар собі за чесний відгук!",
      description: "1. Зареєструйся в клубі тестерів.\n2. Обери категорію та отримай посилку.",
      category: "PRODUKTTESTS",
      badge: "NEU",
      brandName: "KonsumTest DE",
      promoCode: "TESTER100",
      targetUrl: "https://www.google.com/search?q=produkttest+deutschland",
      imageUri: "assets/img_hero_promo_1796315687994.jpg",
      expiresAtLabel: "Набір до 20.12.2026",
      isFeatured: false
    }
  ];

  const PARTNER_NETWORKS = [
    { name: "SalesDoubler UA", badge: "UA CPA #1", url: "https://www.salesdoubler.com.ua", desc: "Топова українська CPA-мережа (фінанси, e-commerce, доставка, промокоди)." },
    { name: "Admitad UA", badge: "CPA & Купони", url: "https://www.admitad.com/ua/", desc: "Партнерки Rozetka, Comfy, Prom, AliExpress і європейських магазинів." },
    { name: "MGID", badge: "Native Ads UA", url: "https://www.mgid.com/uk", desc: "Міжнародна нативна реклама з українським корінням для мобільного та веб-трафіку." },
    { name: "Admixer", badge: "UA Programmatic", url: "https://admixer.ua", desc: "Українська программатик-платформа для банерних та відео-кампаній." },
    { name: "Promoter.in.ua", badge: "UA Промо", url: "https://promoter.in.ua", desc: "Український каталог промоакцій, підключений до автосинхронізації YaHalyava." }
  ];

  function readJsonStorage(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch (_) {
      return fallback;
    }
  }

  function writeJsonStorage(key, value) {
    try {
      localStorage.setItem(key, JSON.stringify(value));
    } catch (_) {}
  }

  function cleanDisplayText(str) {
    return String(str || "")
      .replace(/&hellip;/gi, "...")
      .replace(/\[\s*\.\.\.\s*\]|\[\s*…\s*\]/g, "...")
      .replace(/&nbsp;/gi, " ")
      .replace(/&quot;/gi, '"')
      .replace(/&#039;|&apos;|&rsquo;|&lsquo;/gi, "'")
      .trim();
  }

  let state = {
    lang: localStorage.getItem("yahalyava_lang") || "uk",
    theme: localStorage.getItem("yahalyava_theme") || "light",
    deviceMode: localStorage.getItem("yahalyava_device_mode") || "auto",
    holidayOverride: localStorage.getItem("yahalyava_holiday_override") || "AUTO",
    nav: "home",
    category: "ALL",
    search: "",
    jokeIdx: 0,
    liveDeals: [],
    adminDeals: readJsonStorage("yahalyava_admin_deals", []),
    dealOverrides: readJsonStorage("yahalyava_deal_overrides", {}),
    hiddenDealKeys: readJsonStorage("yahalyava_hidden_deals", []),
    deals: [...STARTER_DEALS],
    announcement: readJsonStorage("yahalyava_admin_announcement", null),
    dismissedOtaId: sessionStorage.getItem("yahalyava_dismissed_ota") || "",
    feedVersion: 2,
    syncSource: "Starter",
    dismissedHoliday: sessionStorage.getItem("yahalyava_dismissed_holiday") || "",
    savedKeys: readJsonStorage("yahalyava_saved", []),
    currentUser: readJsonStorage("yahalyava_current_user", null),
    usersList: readJsonStorage("yahalyava_users_list", []),
    userAuthTab: "login",
    userSubTab: "profile",
    userRecoveryTarget: "",
    userRecoveryCode: "",
    isAdminUnlocked: sessionStorage.getItem("yahalyava_admin_unlocked") === "1",
    adminAuthTab: "login",
    adminEditingKey: null,
    webAdminConfig: readJsonStorage("yahalyava_web_admin_cfg", null),
    adminStatusMsg: ""
  };

  function recomputeDeals() {
    const merged = [];
    const seen = new Set();
    const hiddenSet = new Set(state.hiddenDealKeys || []);
    const add = (rawDeal) => {
      if (!rawDeal || !rawDeal.title) return;
      const key = rawDeal.syncKey || rawDeal.title;
      if (hiddenSet.has(key) || seen.has(key)) return;
      seen.add(key);
      const override = state.dealOverrides && state.dealOverrides[key];
      const d = override ? { ...rawDeal, ...override, syncKey: key } : { ...rawDeal, syncKey: key };
      d.title = cleanDisplayText(d.title);
      d.summary = cleanDisplayText(d.summary);
      d.description = cleanDisplayText(d.description);
      merged.push(d);
    };
    state.adminDeals.forEach(add);
    state.liveDeals.forEach(add);
    STARTER_DEALS.forEach(add);
    state.deals = merged;
  }

  function resolveActiveHoliday() {
    if (state.holidayOverride === "NONE") return null;
    if (state.holidayOverride !== "AUTO") {
      return HOLIDAY_PRESETS.find((h) => h.code === state.holidayOverride) || null;
    }
    const now = new Date();
    const m = now.getMonth() + 1;
    const d = now.getDate();
    return HOLIDAY_PRESETS.find((h) => h.matches(m, d)) || null;
  }

  function renderHolidayBanner() {
    const el = document.getElementById("holidayBanner");
    const holiday = resolveActiveHoliday();
    if (!holiday || state.dismissedHoliday === holiday.code) {
      el.hidden = true;
      return;
    }
    el.className = "holiday-banner" + (holiday.themeClass ? ` ${holiday.themeClass}` : "");
    document.getElementById("holidayEmoji").textContent = holiday.emoji;
    document.getElementById("holidayTitle").textContent = holiday.title[state.lang] || holiday.title.uk;
    document.getElementById("holidayGreeting").textContent = holiday.greeting[state.lang] || holiday.greeting.uk;
    el.hidden = false;
  }

  function detectAutoDevice() {
    const ua = navigator.userAgent || "";
    const params = new URLSearchParams(window.location.search);
    if (params.get("tv") === "1") return "tv";
    const isTvUa = /(TV|SmartTV|Tizen|Web0S|WebOS|BRAVIA|AFT|GoogleTV|AppleTV|NetCast|Viera)/i.test(ua);
    const w = window.innerWidth;
    const coarseLarge = window.matchMedia("(hover: none) and (min-width: 1024px)").matches;
    if (isTvUa || coarseLarge) return "tv";
    if (w < 720) return "mobile";
    if (w < 1040) return "tablet";
    return "pc";
  }

  function applyDeviceAndTheme() {
    const resolvedDevice = state.deviceMode === "auto" ? detectAutoDevice() : state.deviceMode;
    document.documentElement.setAttribute("data-device", resolvedDevice);
    document.documentElement.setAttribute("data-theme", state.theme);
    const badgeMap = {
      mobile: "Смартфон",
      tablet: "Планшет",
      pc: "ПК / Web",
      tv: "Smart TV"
    };
    const label = badgeMap[resolvedDevice] || "ПК";
    document.getElementById("railDeviceBadge").textContent = label;
    document.getElementById("detectedDeviceTag").textContent = label;
    document.getElementById("themeToggleBtn").textContent = state.theme === "dark" ? "☀️" : "🌙";

    document.querySelectorAll(".mode-chip").forEach((btn) => {
      btn.classList.toggle("is-active", btn.dataset.mode === state.deviceMode);
    });
  }

  function applyI18n() {
    const dict = I18N[state.lang] || I18N.uk;
    document.documentElement.lang = state.lang;
    document.querySelectorAll("[data-i18n]").forEach((el) => {
      const key = el.getAttribute("data-i18n");
      if (dict[key]) el.textContent = dict[key];
    });
    document.getElementById("languageSelect").value = state.lang;
    document.getElementById("patrioticLangPill").textContent = state.lang === "uk" ? "UA" : state.lang.toUpperCase();
    document.getElementById("searchInput").placeholder = dict.search_placeholder;
  }

  function resolveImageUrl(uri) {
    if (!uri) return "assets/img_hero_promo_1796315687994.jpg";
    if (uri.startsWith("http://") || uri.startsWith("https://")) {
      if (/^http:\/\/(?:www\.)?promoter\.in\.ua/i.test(uri)) {
        return "https://" + uri.slice(7);
      }
      return uri;
    }
    const map = {
      "drawable:img_deal_samples": "assets/img_deal_samples_1796315687202.jpg",
      "drawable:img_deal_prizes": "assets/img_deal_prizes_1796315688180.jpg",
      "drawable:img_hero_promo": "assets/img_hero_promo_1796315687994.jpg",
      "drawable:img_ad_banner_de": "assets/img_ad_banner_de_1796315687784.jpg"
    };
    return map[uri] || uri;
  }

  function resolveLocalDrawableFallbackUrl(uri) {
    const resolved = resolveImageUrl(uri);
    if (resolved.startsWith("assets/")) {
      return `../app/src/main/res/drawable/${resolved.slice("assets/".length)}`;
    }
    return "assets/img_deal_samples_1796315687202.jpg";
  }

  function resolveRawFallbackUrl(uri) {
    const resolved = resolveImageUrl(uri);
    if (resolved.startsWith("assets/")) {
      return `https://raw.githubusercontent.com/waveyaro/YaHalyva-App/main/app/src/main/res/drawable/${resolved.slice("assets/".length)}`;
    }
    return "https://raw.githubusercontent.com/waveyaro/YaHalyva-App/main/app/src/main/res/drawable/img_deal_samples_1796315687202.jpg";
  }

  window.handleYaHalyavaImgError = function (img) {
    const step = Number(img.dataset.errStep || "0");
    if (step === 0 && img.dataset.localFallback) {
      img.dataset.errStep = "1";
      img.src = img.dataset.localFallback;
      return;
    }
    if (step <= 1 && img.dataset.rawFallback) {
      img.dataset.errStep = "2";
      img.src = img.dataset.rawFallback;
      return;
    }
    img.style.display = "none";
  };

  function partnerRegionOf(deal) {
    const k = (deal.syncKey || "").toLowerCase();
    if (k.startsWith("sponsored_ua_") || (deal.brandName || "").includes("UA")) return "ua";
    if (k.startsWith("sponsored_de_") || (deal.brandName || "").includes("DE")) return "de";
    return null;
  }

  function showToast(msg) {
    const el = document.getElementById("toastBanner");
    el.textContent = msg;
    el.hidden = false;
    clearTimeout(showToast._t);
    showToast._t = setTimeout(() => { el.hidden = true; }, 2400);
  }

  function toggleBookmark(syncKey) {
    if (state.savedKeys.includes(syncKey)) {
      state.savedKeys = state.savedKeys.filter((k) => k !== syncKey);
    } else {
      state.savedKeys = [...state.savedKeys, syncKey];
    }
    localStorage.setItem("yahalyava_saved", JSON.stringify(state.savedKeys));
    render();
  }

  function escapeHtml(str) {
    return String(str || "")
      .replaceAll("&", "&amp;")
      .replaceAll("<", "&lt;")
      .replaceAll(">", "&gt;")
      .replaceAll('"', "&quot;");
  }

  function copyPromo(code) {
    navigator.clipboard?.writeText(code).catch(() => {});
    const dict = I18N[state.lang] || I18N.uk;
    showToast(`${dict.copied}${code}`);
  }

  function openDealModal(deal) {
    const modal = document.getElementById("dealModal");
    const region = partnerRegionOf(deal);
    const pill = document.getElementById("modalRegionPill");
    if (region === "ua") {
      pill.hidden = false;
      pill.textContent = "ПАРТНЕР UA • РЕКЛАМА";
    } else if (region === "de") {
      pill.hidden = false;
      pill.textContent = "DE PARTNER • ANZEIGE";
    } else {
      pill.hidden = true;
    }

    const visual = document.getElementById("modalVisual");
    const modalLocalFallback = resolveLocalDrawableFallbackUrl(deal.imageUri);
    const modalRawFallback = resolveRawFallbackUrl(deal.imageUri);
    visual.innerHTML = `<img src="${escapeHtml(resolveImageUrl(deal.imageUri))}" referrerpolicy="no-referrer" data-local-fallback="${escapeHtml(modalLocalFallback)}" data-raw-fallback="${escapeHtml(modalRawFallback)}" alt="${escapeHtml(deal.title)}" onerror="window.handleYaHalyavaImgError(this)" />`;

    document.getElementById("modalBrand").textContent = deal.brandName || "YaHalyava";
    document.getElementById("modalExpiry").textContent = deal.expiresAtLabel || "";
    document.getElementById("modalTitle").textContent = cleanDisplayText(deal.title);

    const summaryClean = cleanDisplayText(deal.summary || "");
    const descClean = cleanDisplayText(deal.description || "");
    const normSummary = summaryClean.replace(/\.\.\.$/, "").slice(0, 60).toLowerCase();
    const isDuplicate = normSummary.length >= 20 && descClean.toLowerCase().startsWith(normSummary);
    const summaryEl = document.getElementById("modalSummary");
    summaryEl.textContent = summaryClean;
    summaryEl.hidden = !summaryClean || isDuplicate;
    document.getElementById("modalDescription").textContent = descClean || summaryClean;

    const promoBtn = document.getElementById("modalPromoBtn");
    if (deal.promoCode) {
      promoBtn.hidden = false;
      promoBtn.textContent = `Промокод: ${deal.promoCode}`;
      promoBtn.onclick = () => copyPromo(deal.promoCode);
    } else {
      promoBtn.hidden = true;
    }

    const urlBtn = document.getElementById("modalOpenUrlBtn");
    urlBtn.href = deal.targetUrl || "#";
    modal.hidden = false;
    document.getElementById("modalCloseBtn").focus();
  }

  function createDealCardElement(deal) {
    const region = partnerRegionOf(deal);
    const isSaved = state.savedKeys.includes(deal.syncKey);
    const dict = I18N[state.lang] || I18N.uk;

    const card = document.createElement("article");
    card.className = "deal-card focusable";
    if (region === "ua") card.classList.add("is-sponsored-ua");
    if (region === "de") card.classList.add("is-sponsored-de");
    card.tabIndex = 0;

    const ribbonHtml = region
      ? `<div class="partner-ribbon ${region}">
           <span>✓ ${region === "ua" ? "ПАРТНЕР UA • РЕКЛАМА" : "DE PARTNER • ANZEIGE"}</span>
           <span class="ribbon-sub">${region === "ua" ? "Україна" : "Deutschland"}</span>
         </div>`
      : "";

    const promoHtml = deal.promoCode
      ? `<button class="promo-copy-btn focusable" type="button">${escapeHtml(deal.promoCode)}</button>`
      : "";

    const cardEditBtnHtml = state.isAdminUnlocked
      ? `<button class="card-edit-btn focusable" type="button" title="Редагувати акцію" aria-label="Редагувати акцію">✎</button>`
      : "";

    const cardLocalFallback = resolveLocalDrawableFallbackUrl(deal.imageUri);
    const cardRawFallback = resolveRawFallbackUrl(deal.imageUri);
    card.innerHTML = `
      ${ribbonHtml}
      <div class="card-visual">
        <img src="${escapeHtml(resolveImageUrl(deal.imageUri))}" referrerpolicy="no-referrer" data-local-fallback="${escapeHtml(cardLocalFallback)}" data-raw-fallback="${escapeHtml(cardRawFallback)}" alt="${escapeHtml(deal.title)}" onerror="window.handleYaHalyavaImgError(this)" />
        <div class="visual-top-row">
          <div class="visual-badges">
            ${deal.badge ? `<span class="badge-pill">${escapeHtml(deal.badge)}</span>` : ""}
            <span class="badge-pill cat">${escapeHtml(deal.category)}</span>
          </div>
          <div style="display:flex;gap:6px;align-items:center;">
            ${cardEditBtnHtml}
            <button class="bookmark-btn focusable ${isSaved ? "is-saved" : ""}" type="button" aria-label="Зберегти">${isSaved ? "★" : "☆"}</button>
          </div>
        </div>
        <span class="visual-brand-pill">${escapeHtml(deal.brandName || "YaHalyava")}</span>
        <span class="watermark-pill">YaHalyava</span>
      </div>
      <div class="card-body">
        <h3 class="card-title">${escapeHtml(deal.title)}</h3>
        <p class="card-summary">${escapeHtml(deal.summary)}</p>
        <div class="card-footer">
          <span class="expiry-label">${escapeHtml(deal.expiresAtLabel || "")}</span>
          <div style="display:flex;gap:6px;align-items:center;">
            ${promoHtml}
            <button class="claim-btn focusable" type="button">${escapeHtml(dict.claim)}</button>
          </div>
        </div>
      </div>
    `;

    card.addEventListener("click", (e) => {
      if (e.target.closest(".card-edit-btn")) {
        e.stopPropagation();
        state.adminEditingKey = deal.syncKey;
        state.nav = "admin";
        render({ refreshUser: false, refreshAdmin: true });
        window.scrollTo({ top: 0, behavior: "smooth" });
        return;
      }
      if (e.target.closest(".bookmark-btn")) {
        e.stopPropagation();
        toggleBookmark(deal.syncKey);
        return;
      }
      if (e.target.closest(".promo-copy-btn")) {
        e.stopPropagation();
        copyPromo(deal.promoCode);
        return;
      }
      if (e.target.closest(".claim-btn") && deal.targetUrl) {
        e.stopPropagation();
        window.open(deal.targetUrl, "_blank", "noopener,noreferrer");
        return;
      }
      openDealModal(deal);
    });

    card.addEventListener("keydown", (e) => {
      if (e.key === "Enter" || e.key === " ") {
        if (document.activeElement === card) {
          e.preventDefault();
          openDealModal(deal);
        }
      }
    });

    return card;
  }

  /* =========================================================
     PASSWORD HELPERS (WebCrypto PBKDF2 + fallback)
     ========================================================= */
  function hexToBytes(hex) {
    const out = new Uint8Array(hex.length / 2);
    for (let i = 0; i < hex.length; i += 2) {
      out[i / 2] = parseInt(hex.slice(i, i + 2), 16);
    }
    return out;
  }

  function bytesToHex(buf) {
    return Array.from(new Uint8Array(buf)).map((b) => b.toString(16).padStart(2, "0")).join("");
  }

  function simpleSaltHash(password, saltHex) {
    const str = `${saltHex}:${password}`;
    let h1 = 0x811c9dc5;
    let h2 = 0x9e3779b9;
    for (let i = 0; i < str.length; i++) {
      const c = str.charCodeAt(i);
      h1 = Math.imul(h1 ^ c, 0x01000193) >>> 0;
      h2 = Math.imul(h2 ^ (c + i), 0x85ebca6b) >>> 0;
    }
    return `fb_${h1.toString(16).padStart(8, "0")}${h2.toString(16).padStart(8, "0")}`;
  }

  async function verifyPbkdf2(password, saltHex, expectedHashHex) {
    if (String(expectedHashHex || "").startsWith("fb_")) {
      return simpleSaltHash(password, saltHex) === expectedHashHex;
    }
    if (!window.crypto?.subtle) return false;
    const enc = new TextEncoder().encode(password);
    const keyMaterial = await window.crypto.subtle.importKey("raw", enc, "PBKDF2", false, ["deriveBits"]);
    const bits = await window.crypto.subtle.deriveBits(
      { name: "PBKDF2", salt: hexToBytes(saltHex), iterations: 10000, hash: "SHA-256" },
      keyMaterial,
      256
    );
    return bytesToHex(bits).toLowerCase() === expectedHashHex.toLowerCase();
  }

  async function hashPbkdf2(password) {
    const rand = new Uint8Array(16);
    if (window.crypto?.getRandomValues) {
      window.crypto.getRandomValues(rand);
    } else {
      for (let i = 0; i < 16; i++) rand[i] = Math.floor(Math.random() * 256);
    }
    const saltHex = bytesToHex(rand);
    if (!window.crypto?.subtle) {
      return { saltHex, hashHex: simpleSaltHash(password, saltHex) };
    }
    const enc = new TextEncoder().encode(password);
    const keyMaterial = await window.crypto.subtle.importKey("raw", enc, "PBKDF2", false, ["deriveBits"]);
    const bits = await window.crypto.subtle.deriveBits(
      { name: "PBKDF2", salt: rand, iterations: 10000, hash: "SHA-256" },
      keyMaterial,
      256
    );
    return { saltHex, hashHex: bytesToHex(bits) };
  }

  function wirePasswordToggles(root) {
    root.querySelectorAll("[data-toggle-pass]").forEach((btn) => {
      btn.onclick = () => {
        const input = root.querySelector(`#${btn.dataset.togglePass}`);
        if (!input) return;
        const show = input.type === "password";
        input.type = show ? "text" : "password";
        btn.textContent = show ? "🙈" : "👁️";
      };
    });
  }

  /* =========================================================
     USER CABINET (ВХІД / РЕЄСТРАЦІЯ / ВІДНОВЛЕННЯ / ПРОФІЛЬ)
     ========================================================= */
  function updateMenuUserSummary() {
    const userBtn = document.getElementById("openUserCabinetBtn");
    if (userBtn) userBtn.classList.toggle("is-active-user", Boolean(state.currentUser));
    const menuSummary = document.getElementById("menuUserSummary");
    if (menuSummary) {
      menuSummary.textContent = state.currentUser
        ? `${state.currentUser.fullName} • ${state.currentUser.bonusPoints || 0} бонусних балів`
        : "Реєструйтесь, збирайте бонусні бали та проходьте квіз мисливця за знижками.";
    }
  }

  function renderUserCabinet() {
    updateMenuUserSummary();
    if (state.nav !== "user") return;
    const box = document.getElementById("userCabinetContainer");

    if (!state.currentUser) {
      const tab = state.userAuthTab || "login";
      box.innerHTML = `
        <div class="section-heading-row">
          <h2>Кабінет мисливця за шарою</h2>
          <button class="secondary-btn" id="userBackBtn" type="button">← Назад</button>
        </div>

        <div class="cabinet-tabs" role="tablist">
          <button class="cabinet-tab ${tab === "login" ? "is-active" : ""}" data-utab="login" type="button">Вхід</button>
          <button class="cabinet-tab ${tab === "register" ? "is-active" : ""}" data-utab="register" type="button">Реєстрація</button>
          <button class="cabinet-tab ${tab === "recover" ? "is-active" : ""}" data-utab="recover" type="button">Відновлення</button>
        </div>

        ${tab === "login" ? `
          <p style="margin:0;color:var(--text-muted);font-size:0.9em;">Увійдіть за вашим Email або телефоном та паролем:</p>
          <div class="form-grid">
            <div class="form-field">
              <label for="userLoginContact">Email або номер телефону</label>
              <input id="userLoginContact" type="text" autocomplete="username" placeholder="example@gmail.com або +380..." />
            </div>
            <div class="form-field">
              <label for="userLoginPassword">Пароль</label>
              <div class="password-wrap">
                <input id="userLoginPassword" type="password" autocomplete="current-password" placeholder="Введіть пароль..." />
                <button class="password-toggle-btn" type="button" data-toggle-pass="userLoginPassword" aria-label="Показати пароль">👁️</button>
              </div>
            </div>
          </div>
          <div style="display:flex;gap:10px;flex-wrap:wrap;align-items:center;">
            <button class="primary-btn" id="userLoginSubmitBtn" type="button">Увійти в кабінет</button>
            <button class="secondary-btn" id="goRegisterHintBtn" type="button">Немає акаунту? Реєстрація (+50 балів)</button>
          </div>
        ` : ""}

        ${tab === "register" ? `
          <p style="margin:0;color:var(--text-muted);font-size:0.9em;">Створіть акаунт за 15 секунд і отримайте <strong>+50 бонусних балів</strong> на старті:</p>
          <div class="form-grid">
            <div class="form-field">
              <label for="regNameInput">Ім'я або нікнейм *</label>
              <input id="regNameInput" type="text" placeholder="Наприклад: Ярослав" />
            </div>
            <div class="form-field">
              <label for="regEmailInput">Email *</label>
              <input id="regEmailInput" type="email" autocomplete="email" placeholder="example@gmail.com" />
            </div>
            <div class="form-field">
              <label for="regPhoneInput">Телефон (необов'язково)</label>
              <input id="regPhoneInput" type="tel" autocomplete="tel" placeholder="+380..." />
            </div>
            <div class="form-field">
              <label for="regRegionSelect">Регіон акцій</label>
              <select id="regRegionSelect">
                <option value="UA">Україна (UA)</option>
                <option value="DE">Німеччина (DE)</option>
                <option value="ALL">Україна + Німеччина</option>
              </select>
            </div>
            <div class="form-field">
              <label for="regPassInput">Пароль (мін. 6 символів) *</label>
              <div class="password-wrap">
                <input id="regPassInput" type="password" autocomplete="new-password" placeholder="Придумайте пароль" />
                <button class="password-toggle-btn" type="button" data-toggle-pass="regPassInput" aria-label="Показати пароль">👁️</button>
              </div>
            </div>
            <div class="form-field">
              <label for="regPassConfirmInput">Повторіть пароль *</label>
              <div class="password-wrap">
                <input id="regPassConfirmInput" type="password" autocomplete="new-password" placeholder="Повторіть пароль" />
                <button class="password-toggle-btn" type="button" data-toggle-pass="regPassConfirmInput" aria-label="Показати пароль">👁️</button>
              </div>
            </div>
          </div>
          <div>
            <button class="primary-btn" id="userRegisterSubmitBtn" type="button">Зареєструватися (+50 балів)</button>
          </div>
        ` : ""}

        ${tab === "recover" ? `
          <p style="margin:0;color:var(--text-muted);font-size:0.9em;">Введіть ваш Email або телефон для отримання коду відновлення:</p>
          <div class="form-grid">
            <div class="form-field">
              <label for="recContactInput">Email або телефон</label>
              <input id="recContactInput" type="text" value="${escapeHtml(state.userRecoveryTarget || "")}" placeholder="example@gmail.com" />
            </div>
          </div>
          <div>
            <button class="secondary-btn" id="recRequestCodeBtn" type="button">Згенерувати код відновлення</button>
          </div>
          ${state.userRecoveryCode ? `
            <div class="tool-result-item">
              <strong>Код відновлення: ${escapeHtml(state.userRecoveryCode)}</strong>
              <span>Введіть цей код та новий пароль нижче:</span>
            </div>
            <div class="form-grid">
              <div class="form-field">
                <label for="recCodeInput">Код (6 цифр)</label>
                <input id="recCodeInput" type="text" placeholder="123456" />
              </div>
              <div class="form-field">
                <label for="recNewPassInput">Новий пароль (мін. 6 символів)</label>
                <div class="password-wrap">
                  <input id="recNewPassInput" type="password" placeholder="Новий пароль" />
                  <button class="password-toggle-btn" type="button" data-toggle-pass="recNewPassInput" aria-label="Показати пароль">👁️</button>
                </div>
              </div>
            </div>
            <div>
              <button class="primary-btn" id="recConfirmBtn" type="button">Змінити пароль і увійти</button>
            </div>
          ` : ""}
        ` : ""}
      `;

      wirePasswordToggles(box);
      box.querySelector("#userBackBtn").onclick = () => { state.nav = "home"; render({ refreshUser: false, refreshAdmin: false }); };
      box.querySelectorAll("[data-utab]").forEach((b) => {
        b.onclick = () => {
          state.userAuthTab = b.dataset.utab;
          renderUserCabinet();
        };
      });

      if (tab === "login") {
        box.querySelector("#goRegisterHintBtn").onclick = () => {
          state.userAuthTab = "register";
          renderUserCabinet();
        };
        const doUserLogin = async () => {
          const contact = box.querySelector("#userLoginContact").value.trim().toLowerCase();
          const pass = box.querySelector("#userLoginPassword").value;
          if (!contact || !pass) {
            showToast("Введіть Email/телефон та пароль");
            return;
          }
          const matched = state.usersList.find(
            (u) => (u.email || "").toLowerCase() === contact || (u.phone || "").replace(/\s+/g, "") === contact.replace(/\s+/g, "")
          );
          if (!matched) {
            showToast("Користувача не знайдено — перейдіть у «Реєстрація»");
            return;
          }
          const ok = matched.saltHex && matched.hashHex
            ? await verifyPbkdf2(pass, matched.saltHex, matched.hashHex)
            : true;
          if (!ok) {
            showToast("Невірний пароль");
            return;
          }
          state.currentUser = matched;
          state.userSubTab = "profile";
          writeJsonStorage("yahalyava_current_user", state.currentUser);
          showToast(`Вітаємо, ${matched.fullName}!`);
          render({ refreshUser: true, refreshAdmin: false });
        };
        box.querySelector("#userLoginSubmitBtn").onclick = doUserLogin;
        box.querySelector("#userLoginPassword").onkeydown = (e) => { if (e.key === "Enter") doUserLogin(); };
      }

      if (tab === "register") {
        const doUserRegister = async () => {
          const fullName = box.querySelector("#regNameInput").value.trim();
          const email = box.querySelector("#regEmailInput").value.trim().toLowerCase();
          const phone = box.querySelector("#regPhoneInput").value.trim();
          const region = box.querySelector("#regRegionSelect").value;
          const pass = box.querySelector("#regPassInput").value;
          const confirm = box.querySelector("#regPassConfirmInput").value;
          if (!fullName) { showToast("Вкажіть ваше ім'я або нікнейм"); return; }
          if (!email || !email.includes("@")) { showToast("Введіть коректний Email"); return; }
          if (pass.length < 6) { showToast("Пароль має містити мінімум 6 символів"); return; }
          if (pass !== confirm) { showToast("Паролі не співпадають"); return; }
          if (state.usersList.some((u) => (u.email || "").toLowerCase() === email)) {
            showToast("Цей Email вже зареєстровано — увійдіть у вкладці «Вхід»");
            return;
          }
          const hashed = await hashPbkdf2(pass);
          const created = {
            id: Date.now(),
            fullName,
            email,
            phone,
            region,
            bonusPoints: 50,
            lastCheckInDate: "",
            hunterBadge: "Новачок шари",
            ...hashed
          };
          state.usersList = [created, ...state.usersList];
          state.currentUser = created;
          state.userSubTab = "profile";
          writeJsonStorage("yahalyava_users_list", state.usersList);
          writeJsonStorage("yahalyava_current_user", created);
          showToast(`Акаунт створено! +50 балів нараховано!`);
          render({ refreshUser: true, refreshAdmin: false });
        };
        box.querySelector("#userRegisterSubmitBtn").onclick = doUserRegister;
        box.querySelector("#regPassConfirmInput").onkeydown = (e) => { if (e.key === "Enter") doUserRegister(); };
      }

      if (tab === "recover") {
        box.querySelector("#recRequestCodeBtn").onclick = () => {
          const contact = box.querySelector("#recContactInput").value.trim().toLowerCase();
          const found = state.usersList.find((u) => (u.email || "").toLowerCase() === contact || (u.phone || "") === contact);
          if (!found) { showToast("Акаунт з таким Email/телефоном не знайдено"); return; }
          state.userRecoveryTarget = contact;
          state.userRecoveryCode = String(Math.floor(100000 + Math.random() * 900000));
          renderUserCabinet();
        };
        const confirmBtn = box.querySelector("#recConfirmBtn");
        if (confirmBtn) {
          confirmBtn.onclick = async () => {
            const code = box.querySelector("#recCodeInput").value.trim();
            const newPass = box.querySelector("#recNewPassInput").value;
            if (code !== state.userRecoveryCode) { showToast("Невірний код"); return; }
            if (newPass.length < 6) { showToast("Пароль має бути від 6 символів"); return; }
            const hashed = await hashPbkdf2(newPass);
            state.usersList = state.usersList.map((u) => {
              if ((u.email || "").toLowerCase() === state.userRecoveryTarget || (u.phone || "") === state.userRecoveryTarget) {
                return { ...u, ...hashed };
              }
              return u;
            });
            const updatedUser = state.usersList.find((u) => (u.email || "").toLowerCase() === state.userRecoveryTarget || (u.phone || "") === state.userRecoveryTarget);
            state.currentUser = updatedUser || null;
            state.userRecoveryCode = "";
            state.userRecoveryTarget = "";
            writeJsonStorage("yahalyava_users_list", state.usersList);
            writeJsonStorage("yahalyava_current_user", state.currentUser);
            showToast("Пароль змінено, вхід виконано!");
            render({ refreshUser: true, refreshAdmin: false });
          };
        }
      }
      return;
    }

    // Logged-in User Cabinet
    const u = state.currentUser;
    const todayStr = new Date().toISOString().slice(0, 10);
    const checkedInToday = u.lastCheckInDate === todayStr;
    const subTab = state.userSubTab || "profile";

    box.innerHTML = `
      <div class="section-heading-row">
        <h2>Кабінет користувача</h2>
        <button class="secondary-btn" id="userHomeBackBtn" type="button">← На головну</button>
      </div>

      <div class="user-hero-card">
        <div>
          <div style="font-size:0.8em;opacity:0.9;">Статус: ${escapeHtml(u.hunterBadge || "Мисливець за шарою")}</div>
          <h2 style="margin:4px 0 0;">${escapeHtml(u.fullName)}</h2>
          <div style="font-size:0.85em;opacity:0.92;">${escapeHtml(u.email)} ${u.phone ? `• ${escapeHtml(u.phone)}` : ""} • ${escapeHtml(u.region || "UA")}</div>
        </div>
        <div style="text-align:right;">
          <div style="font-size:1.8em;font-weight:900;">${u.bonusPoints || 0}</div>
          <div style="font-size:0.78em;">бонусних балів</div>
        </div>
      </div>

      <div class="cabinet-tabs">
        <button class="cabinet-tab ${subTab === "profile" ? "is-active" : ""}" data-usub="profile" type="button">Бонуси та статус</button>
        <button class="cabinet-tab ${subTab === "edit" ? "is-active" : ""}" data-usub="edit" type="button">Редагувати профіль</button>
        <button class="cabinet-tab ${subTab === "submit" ? "is-active" : ""}" data-usub="submit" type="button">Запропонувати акцію</button>
      </div>

      ${subTab === "profile" ? `
        <div class="admin-stat-row">
          <div class="stat-box"><strong>${state.savedKeys.length}</strong><span>У скарбничці</span></div>
          <div class="stat-box"><strong>${state.deals.length}</strong><span>Доступно акцій</span></div>
        </div>
        <div style="display:flex;gap:10px;flex-wrap:wrap;">
          <button class="primary-btn" id="userCheckInBtn" type="button" ${checkedInToday ? "disabled" : ""}>
            ${checkedInToday ? "Бонус на сьогодні вже забрано ✓" : "Забрати щоденний бонус (+25 балів)"}
          </button>
          <button class="secondary-btn" id="userQuizBtn" type="button">Міні-тест: який ти мисливець?</button>
          <button class="secondary-btn" id="userOpenSavedBtn" type="button">Моя скарбничка</button>
          <button class="danger-btn" id="userLogoutBtn" type="button">Вийти</button>
        </div>
      ` : ""}

      ${subTab === "edit" ? `
        <div class="form-grid">
          <div class="form-field">
            <label for="editProfName">Ім'я</label>
            <input id="editProfName" type="text" value="${escapeHtml(u.fullName)}" />
          </div>
          <div class="form-field">
            <label for="editProfPhone">Телефон</label>
            <input id="editProfPhone" type="tel" value="${escapeHtml(u.phone || "")}" placeholder="+380..." />
          </div>
          <div class="form-field">
            <label for="editProfRegion">Регіон</label>
            <select id="editProfRegion">
              <option value="UA" ${u.region === "UA" ? "selected" : ""}>Україна (UA)</option>
              <option value="DE" ${u.region === "DE" ? "selected" : ""}>Німеччина (DE)</option>
              <option value="ALL" ${u.region === "ALL" ? "selected" : ""}>Україна + Німеччина</option>
            </select>
          </div>
        </div>
        <div><button class="primary-btn" id="saveUserProfileBtn" type="button">Зберегти профіль</button></div>
      ` : ""}

      ${subTab === "submit" ? `
        <p style="margin:0;color:var(--text-muted);font-size:0.88em;">Знайшли вигідну акцію чи промокод? Додайте в стрічку та отримайте <strong>+15 балів</strong>!</p>
        <div class="form-grid">
          <div class="form-field">
            <label for="subDealTitle">Назва акції *</label>
            <input id="subDealTitle" type="text" placeholder="Наприклад: Знижка -30% на каву" />
          </div>
          <div class="form-field">
            <label for="subDealPromo">Промокод (якщо є)</label>
            <input id="subDealPromo" type="text" placeholder="COFFEE30" />
          </div>
          <div class="form-field">
            <label for="subDealUrl">Посилання</label>
            <input id="subDealUrl" type="url" placeholder="https://..." />
          </div>
        </div>
        <div class="form-field">
          <label for="subDealDesc">Опис акції</label>
          <textarea id="subDealDesc" rows="2" placeholder="Як отримати знижку або подарунок..."></textarea>
        </div>
        <div><button class="primary-btn" id="submitUserDealBtn" type="button">Опублікувати пропозицію (+15 балів)</button></div>
      ` : ""}
    `;

    box.querySelector("#userHomeBackBtn").onclick = () => { state.nav = "home"; render({ refreshUser: false, refreshAdmin: false }); };
    box.querySelectorAll("[data-usub]").forEach((b) => {
      b.onclick = () => { state.userSubTab = b.dataset.usub; renderUserCabinet(); };
    });

    const syncUserToList = () => {
      state.usersList = state.usersList.map((item) => item.id === state.currentUser.id ? state.currentUser : item);
      writeJsonStorage("yahalyava_users_list", state.usersList);
      writeJsonStorage("yahalyava_current_user", state.currentUser);
    };

    if (subTab === "profile") {
      box.querySelector("#userCheckInBtn").onclick = () => {
        if (checkedInToday) return;
        state.currentUser.bonusPoints = (state.currentUser.bonusPoints || 0) + 25;
        state.currentUser.lastCheckInDate = todayStr;
        syncUserToList();
        showToast("+25 бонусних балів нараховано!");
        renderUserCabinet();
      };
      box.querySelector("#userQuizBtn").onclick = () => {
        const badges = ["Козацький Снайпер Промокодів", "Агент Безкоштовної Кави", "Король Тест-Драйвів DE/UA", "Магістр Розпродажів"];
        const picked = badges[Math.floor(Math.random() * badges.length)];
        state.currentUser.hunterBadge = picked;
        state.currentUser.bonusPoints = (state.currentUser.bonusPoints || 0) + 15;
        syncUserToList();
        showToast(`Твій титул: ${picked} (+15 балів)!`);
        renderUserCabinet();
      };
      box.querySelector("#userOpenSavedBtn").onclick = () => { state.nav = "saved"; render({ refreshUser: false, refreshAdmin: false }); };
      box.querySelector("#userLogoutBtn").onclick = () => {
        state.currentUser = null;
        localStorage.removeItem("yahalyava_current_user");
        showToast("Ви вийшли з кабінету");
        renderUserCabinet();
      };
    }

    if (subTab === "edit") {
      box.querySelector("#saveUserProfileBtn").onclick = () => {
        const name = box.querySelector("#editProfName").value.trim();
        if (!name) { showToast("Вкажіть ім'я"); return; }
        state.currentUser.fullName = name;
        state.currentUser.phone = box.querySelector("#editProfPhone").value.trim();
        state.currentUser.region = box.querySelector("#editProfRegion").value;
        syncUserToList();
        showToast("Профіль збережено!");
        state.userSubTab = "profile";
        renderUserCabinet();
      };
    }

    if (subTab === "submit") {
      box.querySelector("#submitUserDealBtn").onclick = () => {
        const title = box.querySelector("#subDealTitle").value.trim();
        if (!title) { showToast("Вкажіть назву акції"); return; }
        const deal = {
          syncKey: `user_deal_${Date.now()}`,
          title,
          summary: box.querySelector("#subDealDesc").value.trim() || `Пропозиція від ${u.fullName}`,
          description: box.querySelector("#subDealDesc").value.trim() || title,
          category: "GUTSCHEINE",
          badge: "NEU",
          brandName: `${u.fullName} • Спільнота`,
          promoCode: box.querySelector("#subDealPromo").value.trim().toUpperCase(),
          targetUrl: box.querySelector("#subDealUrl").value.trim() || "https://yahalyva.pp.ua",
          imageUri: "assets/img_hero_promo_1796315687994.jpg",
          expiresAtLabel: "Від користувача",
          isFeatured: false,
          isPublished: true
        };
        state.adminDeals = [deal, ...state.adminDeals];
        writeJsonStorage("yahalyava_admin_deals", state.adminDeals);
        state.currentUser.bonusPoints = (state.currentUser.bonusPoints || 0) + 15;
        syncUserToList();
        recomputeDeals();
        showToast("Акцію додано! +15 бонусних балів!");
        state.userSubTab = "profile";
        render({ refreshUser: true, refreshAdmin: false });
      };
    }
  }

  /* =========================================================
     ADMIN CABINET (ВХІД / ПОВНЕ РЕДАГУВАННЯ / ПУБЛІКАЦІЯ)
     ========================================================= */
  function buildPortalFeedPayload() {
    return {
      feedVersion: (state.feedVersion || 2) + 1,
      updatedAt: new Date().toISOString(),
      announcement: state.announcement || {
        id: `ota_${Date.now()}`,
        title: "🚀 Живі оновлення YaHalyava",
        message: "Свіжі акції та промокоди оновлено!",
        targetUrl: "https://yahalyva.pp.ua",
        isActive: false
      },
      deals: state.deals.slice(0, 24),
      ads: [],
      giveaways: [],
      menuItems: []
    };
  }

  function renderAdminCabinet() {
    if (state.nav !== "admin") return;
    const box = document.getElementById("adminCabinetContainer");

    if (!state.isAdminUnlocked) {
      const cfg = state.webAdminConfig;
      const registeredEmail = (cfg && cfg.email) ? cfg.email : ANDROID_DEFAULT_ADMIN_EMAIL;
      const authTab = state.adminAuthTab || "login";

      box.innerHTML = `
        <div class="section-heading-row">
          <h2>Вхід у Кабінет Адміна</h2>
          <button class="secondary-btn" id="adminBackBtn" type="button">← Назад</button>
        </div>

        <div class="cabinet-tabs">
          <button class="cabinet-tab ${authTab === "login" ? "is-active" : ""}" data-atab="login" type="button">Вхід адміна</button>
          <button class="cabinet-tab ${authTab === "setup" ? "is-active" : ""}" data-atab="setup" type="button">Встановити / Змінити пароль</button>
        </div>

        ${authTab === "login" ? `
          <p style="margin:0;color:var(--text-muted);font-size:0.9em;">
            Увійдіть з вашим адмін-email (<strong>${escapeHtml(registeredEmail)}</strong>) і паролем. Якщо міняли пароль на смартфоні — встановіть веб-пароль у сусідній вкладці.
          </p>
          <div class="form-grid">
            <div class="form-field">
              <label for="adminLoginEmail">Email адміністратора</label>
              <input id="adminLoginEmail" type="email" autocomplete="username" value="${escapeHtml(registeredEmail)}" />
            </div>
            <div class="form-field">
              <label for="adminLoginPass">Пароль</label>
              <div class="password-wrap">
                <input id="adminLoginPass" type="password" autocomplete="current-password" placeholder="Введіть пароль..." />
                <button class="password-toggle-btn" type="button" data-toggle-pass="adminLoginPass" aria-label="Показати пароль">👁️</button>
              </div>
            </div>
          </div>
          <div style="display:flex;gap:10px;flex-wrap:wrap;">
            <button class="primary-btn" id="adminSignInBtn" type="button">Увійти в адмінку</button>
            <button class="secondary-btn" id="adminGoSetupBtn" type="button">Забули / Встановити веб-пароль</button>
          </div>
        ` : `
          <p style="margin:0;font-size:0.88em;color:var(--text-muted);">
            Для безпеки підтвердіть ваш email власника (<strong>${escapeHtml(ANDROID_DEFAULT_ADMIN_EMAIL)}</strong> або <strong>${escapeHtml(OWNER_RECOVERY_EMAIL)}</strong>) та задайте новий пароль для веб-адмінки (мін. 6 символів):
          </p>
          <div class="form-grid">
            <div class="form-field">
              <label for="resetEmailInput">Email власника</label>
              <input id="resetEmailInput" type="email" value="${escapeHtml(OWNER_RECOVERY_EMAIL)}" placeholder="${escapeHtml(OWNER_RECOVERY_EMAIL)}" />
            </div>
            <div class="form-field">
              <label for="resetPassInput">Новий пароль веб-адмінки</label>
              <div class="password-wrap">
                <input id="resetPassInput" type="password" autocomplete="new-password" placeholder="Мінімум 6 символів" />
                <button class="password-toggle-btn" type="button" data-toggle-pass="resetPassInput" aria-label="Показати пароль">👁️</button>
              </div>
            </div>
          </div>
          <div><button class="primary-btn" id="saveNewAdminPassBtn" type="button">Зберегти пароль і увійти</button></div>
        `}
      `;

      wirePasswordToggles(box);
      box.querySelector("#adminBackBtn").onclick = () => { state.nav = "home"; render({ refreshUser: false, refreshAdmin: false }); };
      box.querySelectorAll("[data-atab]").forEach((b) => {
        b.onclick = () => { state.adminAuthTab = b.dataset.atab; renderAdminCabinet(); };
      });

      if (authTab === "login") {
        box.querySelector("#adminGoSetupBtn").onclick = () => {
          state.adminAuthTab = "setup";
          renderAdminCabinet();
        };
        const doAdminLogin = async () => {
          const email = box.querySelector("#adminLoginEmail").value.trim().toLowerCase();
          const pass = box.querySelector("#adminLoginPass").value;
          if (!pass) { showToast("Введіть пароль"); return; }

          let ok = false;
          if (cfg && cfg.saltHex && cfg.hashHex && (email === (cfg.email || "").toLowerCase() || email === ANDROID_DEFAULT_ADMIN_EMAIL.toLowerCase() || email === OWNER_RECOVERY_EMAIL.toLowerCase())) {
            ok = await verifyPbkdf2(pass, cfg.saltHex, cfg.hashHex);
          }
          if (!ok && (email === ANDROID_DEFAULT_ADMIN_EMAIL.toLowerCase() || email === OWNER_RECOVERY_EMAIL.toLowerCase())) {
            ok = await verifyPbkdf2(pass, ANDROID_INITIAL_SALT_HEX, ANDROID_INITIAL_HASH_HEX);
          }
          if (ok) {
            state.isAdminUnlocked = true;
            sessionStorage.setItem("yahalyava_admin_unlocked", "1");
            showToast("Вітаємо в Адмін-панелі!");
            render({ refreshUser: false, refreshAdmin: true });
          } else {
            showToast("Невірний пароль — спробуйте вкладку «Встановити пароль»");
          }
        };
        box.querySelector("#adminSignInBtn").onclick = doAdminLogin;
        box.querySelector("#adminLoginPass").onkeydown = (e) => { if (e.key === "Enter") doAdminLogin(); };
      } else {
        const doSaveAdminPass = async () => {
          const email = box.querySelector("#resetEmailInput").value.trim().toLowerCase();
          const newPass = box.querySelector("#resetPassInput").value;
          if (email !== ANDROID_DEFAULT_ADMIN_EMAIL.toLowerCase() && email !== OWNER_RECOVERY_EMAIL.toLowerCase()) {
            showToast("Email не співпадає з власником порталу");
            return;
          }
          if (newPass.length < 6) {
            showToast("Пароль має бути від 6 символів");
            return;
          }
          const hashed = await hashPbkdf2(newPass);
          state.webAdminConfig = { email, ...hashed };
          writeJsonStorage("yahalyava_web_admin_cfg", state.webAdminConfig);
          state.isAdminUnlocked = true;
          sessionStorage.setItem("yahalyava_admin_unlocked", "1");
          showToast("Пароль збережено, вхід виконано!");
          render({ refreshUser: false, refreshAdmin: true });
        };
        box.querySelector("#saveNewAdminPassBtn").onclick = doSaveAdminPass;
        box.querySelector("#resetPassInput").onkeydown = (e) => { if (e.key === "Enter") doSaveAdminPass(); };
      }
      return;
    }

    // Unlocked Admin Dashboard
    const editingDeal = state.adminEditingKey
      ? state.deals.find((d) => d.syncKey === state.adminEditingKey) || null
      : null;
    const ann = state.announcement || { title: "", message: "", targetUrl: "https://yahalyva.pp.ua", isActive: false };

    box.innerHTML = `
      <div class="section-heading-row">
        <h2>Адмін-панель YaHalyava</h2>
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          <button class="secondary-btn" id="adminSyncNowBtn" type="button">Оновити акції (Promoter + YarPrint)</button>
          <button class="danger-btn" id="adminLockBtn" type="button">Вийти</button>
        </div>
      </div>

      ${state.adminStatusMsg ? `<div class="tool-result-item"><strong>${escapeHtml(state.adminStatusMsg)}</strong></div>` : ""}

      <div class="admin-stat-row">
        <div class="stat-box"><strong>${state.deals.length}</strong><span>Активних акцій</span></div>
        <div class="stat-box"><strong>${state.deals.filter((d) => d.isFeatured).length}</strong><span>У топі (Featured)</span></div>
        <div class="stat-box"><strong>${state.usersList.length}</strong><span>Користувачів (веб)</span></div>
        <div class="stat-box"><strong>${escapeHtml(state.syncSource)}</strong><span>Джерело стрічки</span></div>
      </div>

      <!-- Add OR Edit Deal Form -->
      <div class="device-guide-box" id="adminDealEditorBox" style="display:flex;flex-direction:column;gap:12px;border-color:${editingDeal ? "var(--coral)" : "var(--outline)"};">
        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;">
          <h3 style="margin:0;">${editingDeal ? `✏️ Редагування: ${escapeHtml(editingDeal.title.slice(0, 48))}` : "+ Додати нову акцію"}</h3>
          ${editingDeal ? `<button class="secondary-btn" id="cancelEditDealBtn" type="button">Скасувати</button>` : ""}
        </div>
        <div class="form-grid">
          <div class="form-field">
            <label for="newDealTitle">Заголовок акції</label>
            <input id="newDealTitle" type="text" value="${escapeHtml(editingDeal ? editingDeal.title : "")}" placeholder="Наприклад: Безкоштовна кава та десерт" />
          </div>
          <div class="form-field">
            <label for="newDealBrand">Бренд / Партнер</label>
            <input id="newDealBrand" type="text" value="${escapeHtml(editingDeal ? (editingDeal.brandName || "") : "")}" placeholder="Наприклад: Rozetka UA або Berlin DE" />
          </div>
          <div class="form-field">
            <label for="newDealCategory">Категорія</label>
            <select id="newDealCategory">
              <option value="GRATISPROBEN" ${editingDeal?.category === "GRATISPROBEN" ? "selected" : ""}>Пробники за так</option>
              <option value="GEWINNSPIELE" ${editingDeal?.category === "GEWINNSPIELE" ? "selected" : ""}>Розіграші</option>
              <option value="PRODUKTTESTS" ${editingDeal?.category === "PRODUKTTESTS" ? "selected" : ""}>Тест-драйв</option>
              <option value="GUTSCHEINE" ${editingDeal?.category === "GUTSCHEINE" ? "selected" : ""}>Промокоди</option>
            </select>
          </div>
          <div class="form-field">
            <label for="newDealBadge">Мітка</label>
            <select id="newDealBadge">
              <option value="TOP" ${editingDeal?.badge === "TOP" ? "selected" : ""}>TOP</option>
              <option value="GRATIS" ${editingDeal?.badge === "GRATIS" ? "selected" : ""}>GRATIS</option>
              <option value="HOT" ${editingDeal?.badge === "HOT" ? "selected" : ""}>HOT</option>
              <option value="NEU" ${editingDeal?.badge === "NEU" ? "selected" : ""}>NEU</option>
            </select>
          </div>
          <div class="form-field">
            <label for="newDealPromo">Промокод (необов'язково)</label>
            <input id="newDealPromo" type="text" value="${escapeHtml(editingDeal ? (editingDeal.promoCode || "") : "")}" placeholder="SHARA2026" />
          </div>
          <div class="form-field">
            <label for="newDealExpiry">Термін дії</label>
            <input id="newDealExpiry" type="text" value="${escapeHtml(editingDeal ? (editingDeal.expiresAtLabel || "") : "Актуально зараз")}" placeholder="До 31.12.2026" />
          </div>
          <div class="form-field">
            <label for="newDealUrl">Посилання на акцію</label>
            <input id="newDealUrl" type="url" value="${escapeHtml(editingDeal ? (editingDeal.targetUrl || "") : "")}" placeholder="https://..." />
          </div>
          <div class="form-field">
            <label for="newDealImg">URL картинки або банер</label>
            <input id="newDealImg" type="text" value="${escapeHtml(editingDeal ? (editingDeal.imageUri || "") : "assets/img_hero_promo_1796315687994.jpg")}" placeholder="https://..." />
          </div>
        </div>
        <div style="display:flex;gap:6px;flex-wrap:wrap;">
          <button class="secondary-btn" data-preset-img="assets/img_hero_promo_1796315687994.jpg" type="button">Банер: Хіт</button>
          <button class="secondary-btn" data-preset-img="assets/img_deal_samples_1796315687202.jpg" type="button">Банер: Пробники</button>
          <button class="secondary-btn" data-preset-img="assets/img_deal_prizes_1796315688180.jpg" type="button">Банер: Призи</button>
          <button class="secondary-btn" data-preset-img="assets/img_ad_banner_de_1796315687784.jpg" type="button">Банер: DE</button>
        </div>
        <div class="form-field">
          <label for="newDealSummary">Короткий опис (для картки)</label>
          <textarea id="newDealSummary" rows="2" placeholder="Як отримати та у чому вигода...">${escapeHtml(editingDeal ? (editingDeal.summary || "") : "")}</textarea>
        </div>
        <div class="form-field">
          <label for="newDealDesc">Повний опис (для детального вікна)</label>
          <textarea id="newDealDesc" rows="3" placeholder="Детальні умови акції...">${escapeHtml(editingDeal ? (editingDeal.description || "") : "")}</textarea>
        </div>
        <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;">
          <label style="display:flex;gap:6px;align-items:center;font-weight:700;font-size:0.88em;">
            <input type="checkbox" id="newDealFeatured" ${editingDeal ? (editingDeal.isFeatured ? "checked" : "") : "checked"} /> Показати в «Гарячій шарі»
          </label>
          <button class="primary-btn" id="adminSaveDealBtn" type="button">${editingDeal ? "Зберегти зміни" : "Опублікувати акцію"}</button>
        </div>
      </div>

      <!-- Holiday & Live Announcement Settings -->
      <div class="install-grid">
        <div class="device-guide-box" style="display:flex;flex-direction:column;gap:10px;">
          <h3 style="margin:0;">Святковий банер</h3>
          <div class="form-field">
            <label for="adminHolidaySelect">Режим свята</label>
            <select id="adminHolidaySelect">
              <option value="AUTO" ${state.holidayOverride === "AUTO" ? "selected" : ""}>Авто за датою</option>
              <option value="ST_NICHOLAS" ${state.holidayOverride === "ST_NICHOLAS" ? "selected" : ""}>Святий Миколай</option>
              <option value="CHRISTMAS" ${state.holidayOverride === "CHRISTMAS" ? "selected" : ""}>Різдво Христове</option>
              <option value="NEW_YEAR" ${state.holidayOverride === "NEW_YEAR" ? "selected" : ""}>Новий Рік</option>
              <option value="VALENTINE" ${state.holidayOverride === "VALENTINE" ? "selected" : ""}>День закоханих</option>
              <option value="UKRAINE_DAY" ${state.holidayOverride === "UKRAINE_DAY" ? "selected" : ""}>День Незалежності</option>
              <option value="NONE" ${state.holidayOverride === "NONE" ? "selected" : ""}>Вимкнути банер</option>
            </select>
          </div>
        </div>

        <div class="device-guide-box" style="display:flex;flex-direction:column;gap:10px;">
          <h3 style="margin:0;">Оголошення на головній</h3>
          <div class="form-field">
            <label for="annTitleInput">Заголовок</label>
            <input id="annTitleInput" type="text" value="${escapeHtml(ann.title || "")}" placeholder="🚀 Нова акція дня!" />
          </div>
          <div class="form-field">
            <label for="annMsgInput">Текст</label>
            <input id="annMsgInput" type="text" value="${escapeHtml(ann.message || "")}" placeholder="Коротке повідомлення..." />
          </div>
          <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;">
            <label style="display:flex;gap:6px;align-items:center;font-size:0.86em;font-weight:700;">
              <input type="checkbox" id="annActiveCheck" ${ann.isActive ? "checked" : ""} /> Показувати банер
            </label>
            <button class="secondary-btn" id="saveAnnBtn" type="button">Зберегти оголошення</button>
          </div>
        </div>
      </div>

      <!-- Feed List with Edit & Hide/Delete on EVERY Deal -->
      <div style="display:flex;flex-direction:column;gap:8px;">
        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;">
          <h3 style="margin:0;">Усі акції у стрічці (${state.deals.length})</h3>
          ${state.hiddenDealKeys.length > 0 ? `<button class="secondary-btn" id="restoreHiddenDealsBtn" type="button">Відновити приховані (${state.hiddenDealKeys.length})</button>` : ""}
        </div>
        ${state.deals.map((d, idx) => `
          <div class="admin-deal-row">
            <div style="min-width:0;flex:1;">
              <strong>${escapeHtml(d.title)}</strong>
              <div style="font-size:0.8em;color:var(--text-muted);">
                ${escapeHtml(d.brandName || "YaHalyava")} • ${escapeHtml(d.category)} ${d.promoCode ? `• ${escapeHtml(d.promoCode)}` : ""}
              </div>
            </div>
            <div style="display:flex;gap:6px;flex-wrap:wrap;">
              <button class="secondary-btn" data-admin-open="${idx}" type="button">Перегляд</button>
              <button class="secondary-btn" data-admin-edit="${escapeHtml(d.syncKey)}" type="button">✏️ Редагувати</button>
              <button class="danger-btn" data-admin-del="${escapeHtml(d.syncKey)}" type="button">${state.adminDeals.some((ad) => ad.syncKey === d.syncKey) ? "Видалити" : "Приховати"}</button>
            </div>
          </div>
        `).join("")}
      </div>

      <!-- Export / GitHub Sync -->
      <div class="device-guide-box" style="display:flex;flex-direction:column;gap:10px;">
        <h3 style="margin:0;">Синхронізація акцій з GitHub (сайт ↔ смартфон)</h3>
        <p style="margin:0;color:var(--text-muted);font-size:0.85em;">
          Щоб усі зміни з ПК-адмінки бачилися на інших пристроях і на смартфоні — скопіюйте або завантажте <code>portal-feed.json</code> і оновіть файл у репозиторії GitHub.
        </p>
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          <button class="secondary-btn" id="adminDownloadFeedBtn" type="button">Завантажити portal-feed.json</button>
          <button class="secondary-btn" id="adminCopyFeedBtn" type="button">Скопіювати JSON</button>
          <a class="primary-btn" href="https://github.com/waveyaro/YaHalyva-App/edit/main/portal-feed.json" target="_blank" rel="noopener noreferrer">Оновити на GitHub ↗</a>
        </div>
      </div>
    `;

    box.querySelector("#adminLockBtn").onclick = () => {
      state.isAdminUnlocked = false;
      state.adminEditingKey = null;
      sessionStorage.removeItem("yahalyava_admin_unlocked");
      showToast("Адмінку заблоковано");
      render({ refreshUser: false, refreshAdmin: true });
    };
    box.querySelector("#adminSyncNowBtn").onclick = async () => {
      state.adminStatusMsg = "Синхронізація з Promoter.in.ua, YarPrint та GitHub...";
      renderAdminCabinet();
      await syncDealsFromAllSources(true);
      renderAdminCabinet();
    };
    box.querySelector("#adminHolidaySelect").onchange = (e) => {
      state.holidayOverride = e.target.value;
      localStorage.setItem("yahalyava_holiday_override", state.holidayOverride);
      state.dismissedHoliday = "";
      sessionStorage.removeItem("yahalyava_dismissed_holiday");
      renderHolidayBanner();
      showToast("Налаштування свята оновлено");
    };
    box.querySelector("#saveAnnBtn").onclick = () => {
      state.announcement = {
        id: `ota_${Date.now()}`,
        title: box.querySelector("#annTitleInput").value.trim() || "Оголошення YaHalyava",
        message: box.querySelector("#annMsgInput").value.trim(),
        targetUrl: "https://yahalyva.pp.ua",
        isActive: box.querySelector("#annActiveCheck").checked
      };
      state.dismissedOtaId = "";
      writeJsonStorage("yahalyava_admin_announcement", state.announcement);
      renderOtaBanner();
      showToast("Оголошення оновлено!");
    };
    box.querySelectorAll("[data-preset-img]").forEach((b) => {
      b.onclick = () => { box.querySelector("#newDealImg").value = b.dataset.presetImg; };
    });
    const cancelBtn = box.querySelector("#cancelEditDealBtn");
    if (cancelBtn) {
      cancelBtn.onclick = () => { state.adminEditingKey = null; renderAdminCabinet(); };
    }
    box.querySelector("#adminSaveDealBtn").onclick = () => {
      const title = box.querySelector("#newDealTitle").value.trim();
      if (!title) { showToast("Вкажіть заголовок акції"); return; }
      const summaryVal = box.querySelector("#newDealSummary").value.trim();
      const descVal = box.querySelector("#newDealDesc").value.trim();
      const payload = {
        title,
        brandName: box.querySelector("#newDealBrand").value.trim() || "YaHalyava UA",
        category: box.querySelector("#newDealCategory").value,
        badge: box.querySelector("#newDealBadge").value,
        promoCode: box.querySelector("#newDealPromo").value.trim().toUpperCase(),
        expiresAtLabel: box.querySelector("#newDealExpiry").value.trim() || "Актуально зараз",
        targetUrl: box.querySelector("#newDealUrl").value.trim() || "https://yahalyva.pp.ua",
        imageUri: box.querySelector("#newDealImg").value.trim() || "assets/img_hero_promo_1796315687994.jpg",
        summary: summaryVal || "Спеціальна акція YaHalyava!",
        description: descVal || summaryVal || title,
        isFeatured: box.querySelector("#newDealFeatured").checked,
        isPublished: true
      };

      if (state.adminEditingKey) {
        const key = state.adminEditingKey;
        const isLocalAdminDeal = state.adminDeals.some((d) => d.syncKey === key);
        if (isLocalAdminDeal) {
          state.adminDeals = state.adminDeals.map((d) => (d.syncKey === key ? { ...d, ...payload } : d));
          writeJsonStorage("yahalyava_admin_deals", state.adminDeals);
        } else {
          state.dealOverrides = { ...(state.dealOverrides || {}), [key]: payload };
          writeJsonStorage("yahalyava_deal_overrides", state.dealOverrides);
        }
        state.adminEditingKey = null;
        state.adminStatusMsg = `Зміни у «${title}» збережено!`;
        showToast("Зміни збережено!");
      } else {
        const deal = { syncKey: `web_admin_${Date.now()}`, ...payload };
        state.adminDeals = [deal, ...state.adminDeals];
        writeJsonStorage("yahalyava_admin_deals", state.adminDeals);
        state.adminStatusMsg = `Акцію «${title}» додано в стрічку!`;
        showToast("Акцію додано!");
      }
      recomputeDeals();
      render({ refreshUser: false, refreshAdmin: true });
    };
    const restoreBtn = box.querySelector("#restoreHiddenDealsBtn");
    if (restoreBtn) {
      restoreBtn.onclick = () => {
        state.hiddenDealKeys = [];
        writeJsonStorage("yahalyava_hidden_deals", []);
        recomputeDeals();
        showToast("Приховані акції відновлено");
        render({ refreshUser: false, refreshAdmin: true });
      };
    }
    box.querySelector("#adminDownloadFeedBtn").onclick = () => {
      const json = JSON.stringify(buildPortalFeedPayload(), null, 2);
      const blob = new Blob([json], { type: "application/json" });
      const a = document.createElement("a");
      a.href = URL.createObjectURL(blob);
      a.download = "portal-feed.json";
      a.click();
      showToast("portal-feed.json завантажено");
    };
    box.querySelector("#adminCopyFeedBtn").onclick = () => {
      const json = JSON.stringify(buildPortalFeedPayload(), null, 2);
      navigator.clipboard?.writeText(json).catch(() => {});
      showToast("JSON скопійовано у буфер обміну");
    };
    box.querySelectorAll("[data-admin-open]").forEach((b) => {
      b.onclick = () => openDealModal(state.deals[Number(b.dataset.adminOpen)]);
    });
    box.querySelectorAll("[data-admin-edit]").forEach((b) => {
      b.onclick = () => {
        state.adminEditingKey = b.dataset.adminEdit;
        renderAdminCabinet();
        box.querySelector("#adminDealEditorBox")?.scrollIntoView({ behavior: "smooth", block: "start" });
      };
    });
    box.querySelectorAll("[data-admin-del]").forEach((b) => {
      b.onclick = () => {
        const key = b.dataset.adminDel;
        if (state.adminDeals.some((d) => d.syncKey === key)) {
          state.adminDeals = state.adminDeals.filter((d) => d.syncKey !== key);
          writeJsonStorage("yahalyava_admin_deals", state.adminDeals);
        } else {
          state.hiddenDealKeys = Array.from(new Set([...(state.hiddenDealKeys || []), key]));
          writeJsonStorage("yahalyava_hidden_deals", state.hiddenDealKeys);
        }
        if (state.adminEditingKey === key) state.adminEditingKey = null;
        recomputeDeals();
        showToast("Акцію прибрано зі стрічки");
        render({ refreshUser: false, refreshAdmin: true });
      };
    });
  }

  /* =========================================================
     SMART TOOLS MODALS (Підбір / ІІ-Чат / FCM)
     ========================================================= */
  function openSmartMatchModal() {
    const modal = document.getElementById("toolModal");
    document.getElementById("toolModalTitle").textContent = "Розумний підбір халяви";
    const body = document.getElementById("toolModalBody");
    let filterCountry = "ALL";
    let onlyPromo = false;

    function draw() {
      const items = state.deals.filter((d) => {
        const reg = partnerRegionOf(d);
        const okCountry = filterCountry === "ALL" || (filterCountry === "UA" && reg === "ua") || (filterCountry === "DE" && reg === "de");
        const okPromo = !onlyPromo || Boolean(d.promoCode);
        return okCountry && okPromo;
      });
      body.innerHTML = `
        <div class="tool-chip-row">
          <button class="cat-chip ${filterCountry === "ALL" ? "is-active" : ""}" data-mc="ALL">Усі країни</button>
          <button class="cat-chip ${filterCountry === "UA" ? "is-active" : ""}" data-mc="UA">Україна (UA)</button>
          <button class="cat-chip ${filterCountry === "DE" ? "is-active" : ""}" data-mc="DE">Німеччина (DE)</button>
          <button class="cat-chip ${onlyPromo ? "is-active" : ""}" id="togglePromoMatch">Тільки з промокодом</button>
        </div>
        <div style="display:flex;flex-direction:column;gap:8px;">
          ${items.map((d, i) => `
            <div class="tool-result-item">
              <div class="tool-result-top">
                <strong>${escapeHtml(d.title)}</strong>
                ${d.promoCode ? `<button class="promo-copy-btn" data-copy="${escapeHtml(d.promoCode)}">${escapeHtml(d.promoCode)}</button>` : ""}
              </div>
              <span style="font-size:0.84em;color:var(--text-muted);">${escapeHtml(d.summary)}</span>
              <div><button class="claim-btn" data-open-deal="${i}">Відкрити →</button></div>
            </div>
          `).join("") || `<p>Нічого не знайдено за цим фільтром.</p>`}
        </div>
      `;
      body.querySelectorAll("[data-mc]").forEach((b) => { b.onclick = () => { filterCountry = b.dataset.mc; draw(); }; });
      body.querySelector("#togglePromoMatch").onclick = () => { onlyPromo = !onlyPromo; draw(); };
      body.querySelectorAll("[data-copy]").forEach((b) => { b.onclick = () => copyPromo(b.dataset.copy); });
      body.querySelectorAll("[data-open-deal]").forEach((b) => {
        b.onclick = () => { modal.hidden = true; openDealModal(items[Number(b.dataset.openDeal)]); };
      });
    }
    draw();
    modal.hidden = false;
  }

  function openAdvisorModal() {
    const modal = document.getElementById("toolModal");
    document.getElementById("toolModalTitle").textContent = "Помічник YaHalyava (ІІ-Чат)";
    const body = document.getElementById("toolModalBody");

    function renderChat(queryText) {
      const q = (queryText || "").trim().toLowerCase();
      const matched = !q
        ? state.deals.slice(0, 3)
        : state.deals.filter((d) =>
            `${d.title} ${d.summary} ${d.brandName} ${d.promoCode} ${d.category}`.toLowerCase().includes(q)
          );
      const list = matched.length ? matched : state.deals.slice(0, 2);

      body.innerHTML = `
        <p style="margin:0;color:var(--text-muted);font-size:0.9em;">Оберіть тему або напишіть, що шукаєте (кава, промокод, смартфон, Німеччина):</p>
        <div class="tool-chip-row">
          <button class="cat-chip" data-q="промокод">Промокоди на знижку</button>
          <button class="cat-chip" data-q="кава">Пробники та кава</button>
          <button class="cat-chip" data-q="смартфон">Розіграші техніки</button>
          <button class="cat-chip" data-q="de">Акції Німеччини</button>
        </div>
        <div class="chat-input-row">
          <input type="text" id="advisorInput" placeholder="Наприклад: промокод або тест-бокс..." value="${escapeHtml(queryText || "")}" />
          <button class="primary-btn" id="advisorAskBtn" type="button">Знайти</button>
        </div>
        <div style="display:flex;flex-direction:column;gap:8px;">
          ${list.map((d, i) => `
            <div class="tool-result-item">
              <div class="tool-result-top">
                <strong>${escapeHtml(d.title)}</strong>
                ${d.promoCode ? `<button class="promo-copy-btn" data-copy="${escapeHtml(d.promoCode)}">${escapeHtml(d.promoCode)}</button>` : ""}
              </div>
              <span style="font-size:0.84em;color:var(--text-muted);">${escapeHtml(d.summary)}</span>
              <div><button class="claim-btn" data-open-idx="${i}">Детальніше →</button></div>
            </div>
          `).join("")}
        </div>
      `;
      body.querySelectorAll("[data-q]").forEach((b) => { b.onclick = () => renderChat(b.dataset.q); });
      body.querySelector("#advisorAskBtn").onclick = () => renderChat(body.querySelector("#advisorInput").value);
      body.querySelector("#advisorInput").onkeydown = (e) => { if (e.key === "Enter") renderChat(e.target.value); };
      body.querySelectorAll("[data-copy]").forEach((b) => { b.onclick = () => copyPromo(b.dataset.copy); });
      body.querySelectorAll("[data-open-idx]").forEach((b) => {
        b.onclick = () => { modal.hidden = true; openDealModal(list[Number(b.dataset.openIdx)]); };
      });
    }
    renderChat("");
    modal.hidden = false;
  }

  function openAlertsModal() {
    const modal = document.getElementById("toolModal");
    document.getElementById("toolModalTitle").textContent = "FCM Сповіщення та Оновлення";
    const body = document.getElementById("toolModalBody");
    const ann = state.announcement;
    const holiday = resolveActiveHoliday();
    body.innerHTML = `
      ${ann ? `
        <div class="tool-result-item">
          <strong>${escapeHtml(ann.title || "Оновлення YaHalyava")}</strong>
          <span style="font-size:0.86em;color:var(--text-muted);">${escapeHtml(ann.message || "")}</span>
          ${ann.targetUrl ? `<div><a class="claim-btn" href="${escapeHtml(ann.targetUrl)}" target="_blank" rel="noopener noreferrer">Відкрити →</a></div>` : ""}
        </div>
      ` : ""}
      ${holiday ? `
        <div class="tool-result-item">
          <strong>${holiday.emoji} ${escapeHtml(holiday.title[state.lang] || holiday.title.uk)}</strong>
          <span style="font-size:0.86em;color:var(--text-muted);">${escapeHtml(holiday.greeting[state.lang] || holiday.greeting.uk)}</span>
        </div>
      ` : ""}
      <div class="tool-result-item">
        <strong>Синхронізація акцій: ${escapeHtml(state.syncSource)} (всього ${state.deals.length})</strong>
        <span style="font-size:0.86em;color:var(--text-muted);">Акції підтягуються автоматично з Promoter.in.ua, YarPrint та GitHub.</span>
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          <button class="secondary-btn" id="modalSyncRefreshBtn" type="button">Оновити акції зараз</button>
          <a class="primary-btn" href="https://github.com/waveyaro/YaHalyva-App/releases/latest/download/YaHalyava.apk" target="_blank" rel="noopener noreferrer">Скачати APK</a>
        </div>
      </div>
    `;
    body.querySelector("#modalSyncRefreshBtn").onclick = async () => {
      await syncDealsFromAllSources(true);
      modal.hidden = true;
    };
    document.getElementById("alertsBadge").hidden = true;
    modal.hidden = false;
  }

  function renderCategories() {
    const container = document.getElementById("categoryChips");
    container.innerHTML = "";
    CATEGORIES.forEach((cat) => {
      const btn = document.createElement("button");
      btn.className = "cat-chip focusable" + (state.category === cat.key ? " is-active" : "");
      btn.textContent = cat[state.lang] || cat.uk;
      btn.onclick = () => {
        state.category = cat.key;
        render();
      };
      container.appendChild(btn);
    });
  }

  function renderPartners() {
    const grid = document.getElementById("partnersGrid");
    grid.innerHTML = "";
    PARTNER_NETWORKS.forEach((p) => {
      const box = document.createElement("div");
      box.className = "partner-card";
      box.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;">
          <strong>${escapeHtml(p.name)}</strong>
          <span class="device-pill">${escapeHtml(p.badge)}</span>
        </div>
        <p style="margin:0 0 12px;color:var(--text-muted);font-size:0.88em;">${escapeHtml(p.desc)}</p>
        <a class="primary-btn focusable" href="${escapeHtml(p.url)}" target="_blank" rel="noopener noreferrer">Відкрити кабінет ↗</a>
      `;
      grid.appendChild(box);
    });
  }

  function renderOtaBanner() {
    const el = document.getElementById("otaBanner");
    if (!el) return;
    const ann = state.announcement;
    if (!ann || !ann.isActive || state.dismissedOtaId === ann.id) {
      el.hidden = true;
      return;
    }
    el.innerHTML = `
      <div style="min-width:0;flex:1;">
        <strong>${escapeHtml(ann.title || "Оголошення YaHalyava")}</strong>
        ${ann.message ? `<div style="font-size:0.86em;color:var(--text-muted);margin-top:2px;">${escapeHtml(ann.message)}</div>` : ""}
      </div>
      <div style="display:flex;gap:8px;align-items:center;">
        ${ann.targetUrl ? `<a class="claim-btn" href="${escapeHtml(ann.targetUrl)}" target="_blank" rel="noopener noreferrer">Відкрити →</a>` : ""}
        <button class="secondary-btn" id="closeOtaBannerBtn" type="button" aria-label="Закрити">✕</button>
      </div>
    `;
    el.hidden = false;
    el.querySelector("#closeOtaBannerBtn").onclick = () => {
      state.dismissedOtaId = ann.id || "1";
      sessionStorage.setItem("yahalyava_dismissed_ota", state.dismissedOtaId);
      el.hidden = true;
    };
  }

  function render(opts = {}) {
    const refreshUser = opts.refreshUser !== false;
    const refreshAdmin = opts.refreshAdmin !== false;

    applyDeviceAndTheme();
    applyI18n();
    renderHolidayBanner();
    renderOtaBanner();
    renderCategories();

    document.getElementById("humorQuoteText").textContent = JOKES[state.jokeIdx % JOKES.length];

    const savedCountEl = document.getElementById("railSavedCount");
    savedCountEl.textContent = String(state.savedKeys.length);
    savedCountEl.hidden = state.savedKeys.length === 0;

    // Navigation visibility
    document.querySelectorAll("[data-nav]").forEach((btn) => {
      btn.classList.toggle("is-active", btn.dataset.nav === state.nav);
    });
    document.getElementById("viewHome").hidden = state.nav !== "home";
    document.getElementById("viewSaved").hidden = state.nav !== "saved";
    document.getElementById("viewMenu").hidden = state.nav !== "menu";
    document.getElementById("viewUser").hidden = state.nav !== "user";
    document.getElementById("viewAdmin").hidden = state.nav !== "admin";

    const q = state.search.trim().toLowerCase();
    const filtered = state.deals.filter((d) => {
      const matchesCat = state.category === "ALL" || d.category === state.category;
      const matchesSearch =
        !q ||
        (d.title || "").toLowerCase().includes(q) ||
        (d.summary || "").toLowerCase().includes(q) ||
        (d.brandName || "").toLowerCase().includes(q) ||
        (d.promoCode || "").toLowerCase().includes(q);
      return matchesCat && matchesSearch;
    });

    const featured = state.deals.filter((d) => d.isFeatured);
    const featuredGrid = document.getElementById("featuredGrid");
    featuredGrid.innerHTML = "";
    const showFeatured = state.category === "ALL" && !q && featured.length > 0;
    document.getElementById("featuredSectionHeader").hidden = !showFeatured;
    featuredGrid.hidden = !showFeatured;
    if (showFeatured) {
      featured.forEach((d) => featuredGrid.appendChild(createDealCardElement(d)));
    }

    const dealsGrid = document.getElementById("dealsGrid");
    dealsGrid.innerHTML = "";
    document.getElementById("dealCountPill").textContent = String(filtered.length);
    filtered.forEach((d, idx) => {
      dealsGrid.appendChild(createDealCardElement(d));
      if ((idx + 1) % 4 === 0) {
        const ad = document.createElement("div");
        ad.className = "ad-banner-card";
        ad.innerHTML = `
          <div>
            <div style="font-size:0.75em;font-weight:800;color:var(--ua-gold);">РЕКЛАМА • УКРАЇНА</div>
            <strong style="font-size:1.05em;">Підключайте SalesDoubler / Admitad UA або замовляйте банер у YaHalyava</strong>
          </div>
          <a class="claim-btn focusable" href="https://www.salesdoubler.com.ua" target="_blank" rel="noopener noreferrer">Детальніше →</a>
        `;
        dealsGrid.appendChild(ad);
      }
    });

    // Saved grid
    const savedDeals = state.deals.filter((d) => state.savedKeys.includes(d.syncKey));
    const savedGrid = document.getElementById("savedGrid");
    savedGrid.innerHTML = "";
    document.getElementById("savedCountPill").textContent = String(savedDeals.length);
    if (savedDeals.length === 0) {
      const dict = I18N[state.lang] || I18N.uk;
      savedGrid.innerHTML = `<div class="partner-card" style="grid-column:1/-1;text-align:center;">${escapeHtml(dict.empty_saved)}</div>`;
    } else {
      savedDeals.forEach((d) => savedGrid.appendChild(createDealCardElement(d)));
    }

    renderPartners();
    updateMenuUserSummary();
    if (refreshUser) renderUserCabinet();
    if (refreshAdmin) renderAdminCabinet();
  }

  async function syncDealsFromAllSources(manual = false) {
    const badge = document.getElementById("syncStatusBadge");
    badge.textContent = "● Sync...";

    // 1. Try Netlify serverless live aggregator (Promoter.in.ua + YarPrint + GitHub)
    try {
      const res = await fetch(`${LIVE_SYNC_ENDPOINT}?t=${Date.now()}`, { cache: "no-store" });
      if (res.ok) {
        const data = await res.json();
        if (Array.isArray(data.deals) && data.deals.length > 0) {
          state.liveDeals = data.deals;
          if (!state.announcement?.isActive && data.announcement) {
            state.announcement = data.announcement;
          }
          state.feedVersion = data.feedVersion || 2;
          state.syncSource = data.sourceUsed && data.sourceUsed !== "NONE" ? `Live ${data.sourceUsed}` : "Live Cloud";
          recomputeDeals();
          badge.textContent = `● ${state.deals.length} акцій`;
          state.adminStatusMsg = `Оновлено! Завантажено ${data.deals.length} актуальних акцій (${state.syncSource}).`;
          if (manual) showToast(`Оновлено ${state.deals.length} акцій!`);
          render({ refreshUser: false, refreshAdmin: false });
          return;
        }
      }
    } catch (_) {}

    // 2. Fallback to GitHub raw / local portal-feed.json
    for (const baseUrl of FEED_SOURCES) {
      try {
        const resp = await fetch(`${baseUrl}?t=${Date.now()}`, { cache: "no-store" });
        if (!resp.ok) continue;
        const data = await resp.json();
        if (Array.isArray(data.deals) && data.deals.length > 0) {
          state.liveDeals = data.deals;
          if (!state.announcement?.isActive && data.announcement) {
            state.announcement = data.announcement;
          }
          state.feedVersion = data.feedVersion || 2;
          state.syncSource = "GitHub Feed";
          recomputeDeals();
          badge.textContent = `● Sync v${state.feedVersion}`;
          if (manual) showToast(`Оновлено ${state.deals.length} акцій!`);
          render({ refreshUser: false, refreshAdmin: false });
          return;
        }
      } catch (_) {}
    }

    recomputeDeals();
    badge.textContent = "● Offline";
    if (manual) showToast("Використано локальний кеш акцій");
    render({ refreshUser: false, refreshAdmin: false });
  }

  // Smart TV & Keyboard Navigation
  document.addEventListener("keydown", (e) => {
    const dealModal = document.getElementById("dealModal");
    const toolModal = document.getElementById("toolModal");
    const activeTag = document.activeElement?.tagName;
    if (e.key === "Escape" || e.key === "Backspace") {
      if (!dealModal.hidden && activeTag !== "INPUT" && activeTag !== "TEXTAREA") {
        e.preventDefault();
        dealModal.hidden = true;
        return;
      }
      if (!toolModal.hidden && activeTag !== "INPUT" && activeTag !== "TEXTAREA") {
        e.preventDefault();
        toolModal.hidden = true;
        return;
      }
    }
    if (e.key === "/" && activeTag !== "INPUT" && activeTag !== "TEXTAREA") {
      e.preventDefault();
      state.nav = "home";
      render();
      document.getElementById("searchInput").focus();
      return;
    }

    const activeMode = state.deviceMode === "auto" ? detectAutoDevice() : state.deviceMode;
    if (activeMode !== "tv" && !["ArrowDown", "ArrowUp"].includes(e.key)) return;
    if (activeTag === "INPUT" || activeTag === "SELECT" || activeTag === "TEXTAREA") return;

    const focusables = Array.from(document.querySelectorAll(".focusable")).filter(
      (el) => el.offsetParent !== null && !el.closest("[hidden]")
    );
    const idx = focusables.indexOf(document.activeElement);
    if (e.key === "ArrowRight" || e.key === "ArrowDown") {
      e.preventDefault();
      const next = focusables[(idx + 1) % focusables.length];
      next?.focus();
    } else if (e.key === "ArrowLeft" || e.key === "ArrowUp") {
      e.preventDefault();
      const prev = focusables[(idx - 1 + focusables.length) % focusables.length];
      prev?.focus();
    }
  });

  // Wire Event Listeners
  document.querySelectorAll("[data-nav]").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.nav = btn.dataset.nav;
      render();
      window.scrollTo({ top: 0, behavior: "smooth" });
    });
  });

  document.querySelector("[data-nav-trigger='home']")?.addEventListener("click", () => {
    state.nav = "home";
    render();
  });

  document.getElementById("openUserCabinetBtn").addEventListener("click", () => {
    state.nav = "user";
    render();
    window.scrollTo({ top: 0, behavior: "smooth" });
  });

  document.getElementById("menuOpenUserBtn").addEventListener("click", () => {
    state.nav = "user";
    render();
    window.scrollTo({ top: 0, behavior: "smooth" });
  });

  document.getElementById("openAdminBtn").addEventListener("click", () => {
    state.nav = "admin";
    render();
    window.scrollTo({ top: 0, behavior: "smooth" });
  });

  document.querySelectorAll(".mode-chip").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.deviceMode = btn.dataset.mode;
      localStorage.setItem("yahalyava_device_mode", state.deviceMode);
      applyDeviceAndTheme();
      showToast(`Режим екрана: ${btn.textContent.trim()}`);
    });
  });

  document.getElementById("holidayCloseBtn").addEventListener("click", () => {
    const holiday = resolveActiveHoliday();
    if (holiday) {
      state.dismissedHoliday = holiday.code;
      sessionStorage.setItem("yahalyava_dismissed_holiday", holiday.code);
    }
    document.getElementById("holidayBanner").hidden = true;
  });

  document.getElementById("openSmartMatchBtn").addEventListener("click", openSmartMatchModal);
  document.getElementById("openAdvisorBtn").addEventListener("click", openAdvisorModal);
  document.getElementById("openAlertsBtn").addEventListener("click", openAlertsModal);

  document.getElementById("themeToggleBtn").addEventListener("click", () => {
    state.theme = state.theme === "dark" ? "light" : "dark";
    localStorage.setItem("yahalyava_theme", state.theme);
    applyDeviceAndTheme();
  });

  document.getElementById("languageSelect").addEventListener("change", (e) => {
    state.lang = e.target.value;
    localStorage.setItem("yahalyava_lang", state.lang);
    render();
  });

  document.getElementById("searchInput").addEventListener("input", (e) => {
    state.search = e.target.value;
    document.getElementById("clearSearchBtn").hidden = !state.search;
    render();
  });

  document.getElementById("clearSearchBtn").addEventListener("click", () => {
    state.search = "";
    document.getElementById("searchInput").value = "";
    document.getElementById("clearSearchBtn").hidden = true;
    render();
  });

  document.getElementById("nextJokeBtn").addEventListener("click", () => {
    state.jokeIdx = (state.jokeIdx + 1) % JOKES.length;
    render();
  });

  document.getElementById("syncRefreshBtn").addEventListener("click", () => {
    syncDealsFromAllSources(true);
  });

  document.getElementById("menuSyncNowBtn").addEventListener("click", () => {
    syncDealsFromAllSources(true);
  });

  document.getElementById("modalCloseBtn").addEventListener("click", () => {
    document.getElementById("dealModal").hidden = true;
  });

  document.getElementById("dealModal").addEventListener("click", (e) => {
    if (e.target.id === "dealModal") e.target.hidden = true;
  });

  document.getElementById("toolModalCloseBtn").addEventListener("click", () => {
    document.getElementById("toolModal").hidden = true;
  });

  document.getElementById("toolModal").addEventListener("click", (e) => {
    if (e.target.id === "toolModal") e.target.hidden = true;
  });

  document.getElementById("copySiteLinkBtn").addEventListener("click", () => {
    navigator.clipboard?.writeText(window.location.href).catch(() => {});
    showToast("Посилання yahalyva.pp.ua скопійовано!");
  });

  window.addEventListener("resize", applyDeviceAndTheme);

  recomputeDeals();
  render();
  syncDealsFromAllSources(false);
})();
