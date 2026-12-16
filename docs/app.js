(() => {
  const FEED_SOURCES = [
    "https://raw.githubusercontent.com/waveyaro/YaHalyva-App/main/portal-feed.json",
    "https://raw.githubusercontent.com/waveyaro/YaHalyava-/main/portal-feed.json",
    "./portal-feed.json"
  ];

  const I18N = {
    uk: {
      nav_home: "Шара",
      nav_saved: "Скарбничка",
      nav_partners: "Партнери",
      nav_menu: "Меню",
      patriotic_line1: "Немає війни • Слава Україні!",
      patriotic_line2: "Зроблено в Україні",
      auto_holiday: "Авто-свято",
      brand_subtop: "Світ халяви, знижок і гумору",
      btn_get_apk: "APK",
      search_placeholder: "Шукати шару, пробники, промокоди...",
      tool_match: "Підбір",
      tool_ai: "ІІ-Чат",
      tool_alerts: "Новини",
      tv_hint_title: "Режим Smart TV активовано:",
      tv_hint_body: "керуйте стрілками пульта ◀ ▲ ▼ ▶ та кнопкою OK / Enter",
      btn_next_joke: "Ще жарт",
      featured_title: "Гаряча шара та партнери UA / DE 🔥",
      feed_title: "Свіжі пропозиції та халява",
      saved_title: "Моя скарбничка шари 🔖",
      partners_title: "Українські та німецькі партнерські мережі",
      install_subtitle: "Один портал для смартфонів Android, ПК, планшетів та Smart TV.",
      guide_android: "Завантажте актуальний APK напряму з GitHub Releases без Google Play або додайте сайт на головний екран.",
      guide_pc: "Відкривайте сайт у будь-якому браузері або перемкніть вигляд прямо під мобільний інтерфейс, ПК чи Smart TV.",
      guide_tv: "Працює на смартфоні, планшеті, ПК та Smart TV за єдиною адресою yahalyva.pp.ua.",
      claim: "До акції →",
      copied: "Скопійовано: ",
      empty_saved: "У скарбничці поки порожньо. Натисніть закладку на будь-якій акції!"
    },
    de: {
      nav_home: "Deals",
      nav_saved: "Gemerkte",
      nav_partners: "Partner",
      nav_menu: "Menü",
      patriotic_line1: "Kein Krieg • Ruhm der Ukraine!",
      patriotic_line2: "Hergestellt in der Ukraine",
      auto_holiday: "Auto-Fest",
      brand_subtop: "Gratis-Welt, Rabatte & Humor",
      btn_get_apk: "APK",
      search_placeholder: "Aktionen, Gratisproben, Gutscheine suchen...",
      tool_match: "Suche",
      tool_ai: "KI-Chat",
      tool_alerts: "News",
      tv_hint_title: "Smart-TV-Modus aktiv:",
      tv_hint_body: "Navigation mit Fernbedienung ◀ ▲ ▼ ▶ & OK / Enter",
      btn_next_joke: "Nächster Witz",
      featured_title: "Top-Empfehlungen & Partner UA / DE 🔥",
      feed_title: "Aktuelle Aktionen & Gratis-Deals",
      saved_title: "Gespeicherte Aktionen 🔖",
      partners_title: "Ukrainische & deutsche Partnernetzwerke",
      install_subtitle: "Ein Portal für Android-Handys, PC, Tablets und Smart TV.",
      guide_android: "Aktuelle APK direkt über GitHub Releases ohne Google Play laden.",
      guide_pc: "Jederzeit zwischen Smartphone-, PC- und Smart-TV-Ansicht wechseln.",
      guide_tv: "Läuft auf Smartphone, Tablet, PC & Smart TV unter yahalyva.pp.ua.",
      claim: "Zum Deal →",
      copied: "Kopiert: ",
      empty_saved: "Noch keine Favoriten gespeichert."
    },
    en: {
      nav_home: "Deals",
      nav_saved: "Saved",
      nav_partners: "Partners",
      nav_menu: "Menu",
      patriotic_line1: "No War • Glory to Ukraine!",
      patriotic_line2: "Made in Ukraine",
      auto_holiday: "Auto Holiday",
      brand_subtop: "Freebies, discounts & humor",
      btn_get_apk: "APK",
      search_placeholder: "Search freebies, giveaways, coupons...",
      tool_match: "Match",
      tool_ai: "AI Chat",
      tool_alerts: "News",
      tv_hint_title: "Smart TV Mode Active:",
      tv_hint_body: "Use remote arrows ◀ ▲ ▼ ▶ and OK / Enter",
      btn_next_joke: "Next Joke",
      featured_title: "Featured UA & DE Partner Picks 🔥",
      feed_title: "Latest Deals & Freebies",
      saved_title: "Saved Deals 🔖",
      partners_title: "Ukrainian & German Partner Networks",
      install_subtitle: "One responsive portal for Android phones, PCs, tablets, and Smart TVs.",
      guide_android: "Download the latest APK directly from GitHub Releases without Google Play.",
      guide_pc: "Switch instantly between Mobile, PC, and Smart TV layouts in any browser.",
      guide_tv: "Works seamlessly across phone, tablet, PC & Smart TV at yahalyva.pp.ua.",
      claim: "Claim Offer →",
      copied: "Copied: ",
      empty_saved: "No saved deals yet. Tap the bookmark on any deal card!"
    },
    ru: {
      nav_home: "Акции",
      nav_saved: "Избранное",
      nav_partners: "Партнёры",
      nav_menu: "Меню",
      patriotic_line1: "Нет войне • Слава Украине!",
      patriotic_line2: "Сделано в Украине",
      auto_holiday: "Авто-праздник",
      brand_subtop: "Мир халявы, скидок и юмора",
      btn_get_apk: "APK",
      search_placeholder: "Поиск акций, пробников, промокодов...",
      tool_match: "Подбор",
      tool_ai: "ИИ-Чат",
      tool_alerts: "Новости",
      tv_hint_title: "Режим Smart TV активен:",
      tv_hint_body: "управляйте стрелками пульта ◀ ▲ ▼ ▶ и кнопкой OK / Enter",
      btn_next_joke: "Ещё шутка",
      featured_title: "Топ предложения и партнёры UA / DE 🔥",
      feed_title: "Свежие акции и халява",
      saved_title: "Избранные акции 🔖",
      partners_title: "Украинские и немецкие партнёрские сети",
      install_subtitle: "Единый портал для смартфонов Android, ПК, планшетов и Smart TV.",
      guide_android: "Скачайте актуальный APK напрямую с GitHub Releases без Google Play.",
      guide_pc: "Переключайте режим экрана под смартфон, ПК или Smart TV в один клик.",
      guide_tv: "Работает на смартфоне, ПК и Smart TV по адресу yahalyva.pp.ua.",
      claim: "К акции →",
      copied: "Скопировано: ",
      empty_saved: "В избранном пока пусто. Нажмите закладку на любой карточке!"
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

  let state = {
    lang: localStorage.getItem("yahalyava_lang") || "uk",
    theme: localStorage.getItem("yahalyava_theme") || "light",
    deviceMode: localStorage.getItem("yahalyava_device_mode") || "auto",
    nav: "home",
    category: "ALL",
    search: "",
    jokeIdx: 0,
    deals: [...STARTER_DEALS],
    announcement: null,
    feedVersion: 2,
    dismissedHoliday: sessionStorage.getItem("yahalyava_dismissed_holiday") || "",
    savedKeys: JSON.parse(localStorage.getItem("yahalyava_saved") || "[]")
  };

  function resolveActiveHoliday() {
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
      pc: "ПК / Desktop",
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
    document.getElementById("patrioticLangPill").textContent = (state.lang === "uk" ? "UA" : state.lang.toUpperCase());
    document.getElementById("searchInput").placeholder = dict.search_placeholder;
  }

  function resolveImageUrl(uri) {
    if (!uri) return "assets/img_hero_promo_1796315687994.jpg";
    if (uri.startsWith("http://") || uri.startsWith("https://")) return uri;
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
      const fileName = resolved.slice("assets/".length);
      return `../app/src/main/res/drawable/${fileName}`;
    }
    return "";
  }

  function resolveRawFallbackUrl(uri) {
    const resolved = resolveImageUrl(uri);
    if (resolved.startsWith("assets/")) {
      const fileName = resolved.slice("assets/".length);
      return `https://raw.githubusercontent.com/waveyaro/YaHalyava-/main/app/src/main/res/drawable/${fileName}`;
    }
    return "";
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
    showToast._t = setTimeout(() => { el.hidden = true; }, 2200);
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
    visual.innerHTML = `<img src="${resolveImageUrl(deal.imageUri)}" data-local-fallback="${escapeHtml(modalLocalFallback)}" data-raw-fallback="${escapeHtml(modalRawFallback)}" alt="${escapeHtml(deal.title)}" onerror="window.handleYaHalyavaImgError(this)" />`;

    document.getElementById("modalBrand").textContent = deal.brandName || "YaHalyava";
    document.getElementById("modalExpiry").textContent = deal.expiresAtLabel || "";
    document.getElementById("modalTitle").textContent = deal.title;
    document.getElementById("modalSummary").textContent = deal.summary || "";
    document.getElementById("modalDescription").textContent = deal.description || deal.summary || "";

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

  function copyPromo(code) {
    navigator.clipboard?.writeText(code).catch(() => {});
    const dict = I18N[state.lang] || I18N.uk;
    showToast(`${dict.copied}${code}`);
  }

  function escapeHtml(str) {
    return String(str || "")
      .replaceAll("&", "&amp;")
      .replaceAll("<", "&lt;")
      .replaceAll(">", "&gt;")
      .replaceAll('"', "&quot;");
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

    const cardLocalFallback = resolveLocalDrawableFallbackUrl(deal.imageUri);
    const cardRawFallback = resolveRawFallbackUrl(deal.imageUri);
    card.innerHTML = `
      ${ribbonHtml}
      <div class="card-visual">
        <img src="${resolveImageUrl(deal.imageUri)}" data-local-fallback="${escapeHtml(cardLocalFallback)}" data-raw-fallback="${escapeHtml(cardRawFallback)}" alt="${escapeHtml(deal.title)}" onerror="window.handleYaHalyavaImgError(this)" />
        <div class="visual-top-row">
          <div class="visual-badges">
            ${deal.badge ? `<span class="badge-pill">${escapeHtml(deal.badge)}</span>` : ""}
            <span class="badge-pill cat">${escapeHtml(deal.category)}</span>
          </div>
          <button class="bookmark-btn focusable ${isSaved ? "is-saved" : ""}" type="button" aria-label="Зберегти">${isSaved ? "★" : "☆"}</button>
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

  /* Interactive Tool Modals (Підбір / ІІ-Чат / Новини) */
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
        <div id="matchResultsList" style="display:flex;flex-direction:column;gap:8px;">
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
      body.querySelectorAll("[data-mc]").forEach((b) => {
        b.onclick = () => { filterCountry = b.dataset.mc; draw(); };
      });
      body.querySelector("#togglePromoMatch").onclick = () => { onlyPromo = !onlyPromo; draw(); };
      body.querySelectorAll("[data-copy]").forEach((b) => {
        b.onclick = () => copyPromo(b.dataset.copy);
      });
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
            (d.title + " " + d.summary + " " + d.brandName + " " + d.promoCode + " " + d.category).toLowerCase().includes(q)
          );
      const list = matched.length ? matched : state.deals.slice(0, 2);

      body.innerHTML = `
        <p style="margin:0;color:var(--text-muted);font-size:0.9em;">Оберіть швидке питання або напишіть, що шукаєте (кава, промокод, смартфон, Німеччина):</p>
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
      body.querySelectorAll("[data-q]").forEach((b) => {
        b.onclick = () => renderChat(b.dataset.q);
      });
      body.querySelector("#advisorAskBtn").onclick = () => renderChat(body.querySelector("#advisorInput").value);
      body.querySelector("#advisorInput").onkeydown = (e) => {
        if (e.key === "Enter") renderChat(e.target.value);
      };
      body.querySelectorAll("[data-copy]").forEach((b) => {
        b.onclick = () => copyPromo(b.dataset.copy);
      });
      body.querySelectorAll("[data-open-idx]").forEach((b) => {
        b.onclick = () => { modal.hidden = true; openDealModal(list[Number(b.dataset.openIdx)]); };
      });
    }
    renderChat("");
    modal.hidden = false;
  }

  function openAlertsModal() {
    const modal = document.getElementById("toolModal");
    document.getElementById("toolModalTitle").textContent = "Новини та оновлення YaHalyava";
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
        <strong>Синхронізація каталогу: Live Sync v${state.feedVersion}</strong>
        <span style="font-size:0.86em;color:var(--text-muted);">Активні акції автоматично оновлюються з GitHub. Для смартфонів доступне оновлення APK.</span>
        <div><a class="primary-btn" href="https://github.com/waveyaro/YaHalyava-/releases/latest/download/YaHalyava.apk" target="_blank" rel="noopener noreferrer">Завантажити свіжий APK</a></div>
      </div>
    `;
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

  function render() {
    applyDeviceAndTheme();
    applyI18n();
    renderHolidayBanner();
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
    document.getElementById("viewPartners").hidden = state.nav !== "partners";
    document.getElementById("viewMenu").hidden = state.nav !== "menu";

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
      if ((idx + 1) % 3 === 0) {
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
  }

  async function syncFeedFromGitHub() {
    const badge = document.getElementById("syncStatusBadge");
    for (const baseUrl of FEED_SOURCES) {
      const url = `${baseUrl}?t=${Date.now()}`;
      try {
        const resp = await fetch(url, { cache: "no-store" });
        if (!resp.ok) continue;
        const data = await resp.json();
        if (Array.isArray(data.deals) && data.deals.length > 0) {
          const merged = [...data.deals];
          STARTER_DEALS.forEach((seed) => {
            if (!merged.some((d) => d.syncKey === seed.syncKey)) {
              merged.push(seed);
            }
          });
          state.deals = merged;
          state.announcement = data.announcement || null;
          state.feedVersion = data.feedVersion || 2;
          badge.textContent = `● Live Sync v${state.feedVersion}`;
          render();
          return;
        }
      } catch (_) {
        // try next source
      }
    }
    badge.textContent = "● Offline Cache";
  }

  // Smart TV & Keyboard Spatial Navigation
  document.addEventListener("keydown", (e) => {
    const dealModal = document.getElementById("dealModal");
    const toolModal = document.getElementById("toolModal");
    const activeTag = document.activeElement?.tagName;
    if (e.key === "Escape" || e.key === "Backspace") {
      if (!dealModal.hidden && activeTag !== "INPUT") {
        e.preventDefault();
        dealModal.hidden = true;
        return;
      }
      if (!toolModal.hidden && activeTag !== "INPUT") {
        e.preventDefault();
        toolModal.hidden = true;
        return;
      }
    }
    if (e.key === "/" && activeTag !== "INPUT") {
      e.preventDefault();
      state.nav = "home";
      render();
      document.getElementById("searchInput").focus();
      return;
    }

    const activeMode = state.deviceMode === "auto" ? detectAutoDevice() : state.deviceMode;
    if (activeMode !== "tv" && !["ArrowDown", "ArrowUp"].includes(e.key)) return;
    if (activeTag === "INPUT" || activeTag === "SELECT") return;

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

  document.querySelectorAll(".mode-chip").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.deviceMode = btn.dataset.mode;
      localStorage.setItem("yahalyava_device_mode", state.deviceMode);
      applyDeviceAndTheme();
    });
  });

  document.querySelectorAll(".menu-device-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.deviceMode = btn.dataset.setDevice;
      state.nav = "home";
      localStorage.setItem("yahalyava_device_mode", state.deviceMode);
      render();
      showToast(state.deviceMode === "mobile" ? "Увімкнено вигляд як на смартфоні" : "Увімкнено ПК вигляд");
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
    syncFeedFromGitHub();
    showToast("Синхронізація каталогу...");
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

  document.getElementById("activateTvModeBtn").addEventListener("click", () => {
    state.deviceMode = "tv";
    state.nav = "home";
    localStorage.setItem("yahalyava_device_mode", "tv");
    render();
    showToast("Smart TV режим активовано");
  });

  window.addEventListener("resize", applyDeviceAndTheme);

  render();
  syncFeedFromGitHub();
})();
