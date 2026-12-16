(() => {
  const RAW_FEED_URL =
    "https://raw.githubusercontent.com/waveyaro/YaHalyava-/main/portal-feed.json";

  const I18N = {
    uk: {
      nav_home: "Шара",
      nav_saved: "Скарбничка",
      nav_partners: "Партнери",
      nav_apk: "Android APK",
      patriotic_sub: "Безкоштовні акції, пробники та локальні знижки UA & DE в реальному часі",
      brand_tagline: "Світ халяви, знижок і гумору • Мобільний, ПК і Smart TV",
      btn_refresh: "Оновити",
      btn_get_apk: "Завантажити APK",
      tv_hint_title: "Режим Smart TV активовано:",
      tv_hint_body: "керуйте стрілками пульта ◀ ▲ ▼ ▶ та кнопкою OK / Enter",
      btn_next_joke: "Ще жарт",
      featured_title: "Гаряча шара та партнери UA / DE 🔥",
      feed_title: "Свіжі пропозиції та халява",
      saved_title: "Моя скарбничка шари 🔖",
      partners_title: "Українські та німецькі партнерські мережі",
      install_subtitle: "Один портал для смартфонів Android, ПК, планшетів та Smart TV.",
      guide_android: "Завантажте актуальний APK напряму з GitHub Releases без Google Play або додайте сайт на головний екран.",
      guide_pc: "Відкривайте сайт у будь-якому браузері. Інтерфейс автоматично розширюється у 2–3 колонки з боковою панеллю.",
      guide_tv: "Працює у браузері Smart TV та як додаток на Android TV з підтримкою пульта (D-pad).",
      claim: "До акції →",
      copied: "Скопійовано: ",
      empty_saved: "У скарбничці поки порожньо. Натисніть 🔖 на будь-якій акції!"
    },
    de: {
      nav_home: "Deals",
      nav_saved: "Gemerkte",
      nav_partners: "Partner",
      nav_apk: "Android APK",
      patriotic_sub: "Gratisproben, Gewinnspiele & lokale UA/DE Partner-Deals in Echtzeit",
      brand_tagline: "Gratis-Welt, Rabatte & Humor • Mobil, PC & Smart TV",
      btn_refresh: "Aktualisieren",
      btn_get_apk: "APK laden",
      tv_hint_title: "Smart-TV-Modus aktiv:",
      tv_hint_body: "Navigation mit Fernbedienung ◀ ▲ ▼ ▶ & OK / Enter",
      btn_next_joke: "Nächster Witz",
      featured_title: "Top-Empfehlungen & Partner UA / DE 🔥",
      feed_title: "Aktuelle Aktionen & Gratis-Deals",
      saved_title: "Gespeicherte Aktionen 🔖",
      partners_title: "Ukrainische & deutsche Partnernetzwerke",
      install_subtitle: "Ein Portal für Android-Handys, PC, Tablets und Smart TV.",
      guide_android: "Aktuelle APK direkt über GitHub Releases ohne Google Play laden.",
      guide_pc: "In jedem Desktop-Browser öffnen — passt sich automatisch auf 2–3 Spalten an.",
      guide_tv: "Läuft auf Smart TVs & Android TV mit Fernbedienung (D-Pad).",
      claim: "Zum Deal →",
      copied: "Kopiert: ",
      empty_saved: "Noch keine Favoriten gespeichert."
    },
    en: {
      nav_home: "Deals",
      nav_saved: "Saved",
      nav_partners: "Partners",
      nav_apk: "Android APK",
      patriotic_sub: "Free samples, giveaways & local UA / DE partner offers in real time",
      brand_tagline: "Deals, freebies & humor • Mobile, PC & Smart TV",
      btn_refresh: "Refresh",
      btn_get_apk: "Download APK",
      tv_hint_title: "Smart TV Mode Active:",
      tv_hint_body: "Use remote arrows ◀ ▲ ▼ ▶ and OK / Enter",
      btn_next_joke: "Next Joke",
      featured_title: "Featured UA & DE Partner Picks 🔥",
      feed_title: "Latest Deals & Freebies",
      saved_title: "Saved Deals 🔖",
      partners_title: "Ukrainian & German Partner Networks",
      install_subtitle: "One responsive portal for Android phones, PCs, tablets, and Smart TVs.",
      guide_android: "Download the latest APK directly from GitHub Releases without Google Play.",
      guide_pc: "Open in any PC browser — automatically adapts into a 2-3 column layout.",
      guide_tv: "Works in Smart TV browsers & Android TV with full D-pad remote support.",
      claim: "Claim Offer →",
      copied: "Copied: ",
      empty_saved: "No saved deals yet. Tap 🔖 on any deal card!"
    },
    ru: {
      nav_home: "Акции",
      nav_saved: "Избранное",
      nav_partners: "Партнёры",
      nav_apk: "Android APK",
      patriotic_sub: "Бесплатные акции, пробники и локальные скидки UA & DE в реальном времени",
      brand_tagline: "Мир халявы, скидок и юмора • Смартфон, ПК и Smart TV",
      btn_refresh: "Обновить",
      btn_get_apk: "Скачать APK",
      tv_hint_title: "Режим Smart TV активен:",
      tv_hint_body: "управляйте стрелками пульта ◀ ▲ ▼ ▶ и кнопкой OK / Enter",
      btn_next_joke: "Ещё шутка",
      featured_title: "Топ предложения и партнёры UA / DE 🔥",
      feed_title: "Свежие акции и халява",
      saved_title: "Избранные акции 🔖",
      partners_title: "Украинские и немецкие партнёрские сети",
      install_subtitle: "Единый портал для смартфонов Android, ПК, планшетов и Smart TV.",
      guide_android: "Скачайте актуальный APK напрямую с GitHub Releases без Google Play.",
      guide_pc: "Открывается в любом браузере на ПК — автоматически строится сетка в 2–3 колонки.",
      guide_tv: "Адаптировано под Smart TV и Android TV с управлением с пульта (D-pad).",
      claim: "К акции →",
      copied: "Скопировано: ",
      empty_saved: "В избранном пока пусто. Нажмите 🔖 на любой карточке!"
    }
  };

  const CATEGORIES = [
    { key: "ALL", uk: "Усе на шару", de: "Alle", en: "All Deals", ru: "Все" },
    { key: "GRATISPROBEN", uk: "Пробники за так", de: "Gratisproben", en: "Free Samples", ru: "Пробники" },
    { key: "GEWINNSPIELE", uk: "Розіграші", de: "Gewinnspiele", en: "Giveaways", ru: "Розыгрыши" },
    { key: "PRODUKTTESTS", uk: "Тест-драйв", de: "Produkttests", en: "Product Tests", ru: "Тесты" },
    { key: "GUTSCHEINE", uk: "Промокоди", de: "Gutscheine", en: "Coupons", ru: "Промокоды" }
  ];

  const JOKES = [
    "На шару і оцет солодкий, а з промокодом YaHalyava — ще й доставка безкоштовна! 🇺🇦",
    "Хто рано встає — тому знижка 50 % і безкоштовна кава з Німеччини дістається! ☕",
    "Справжній мисливець за халявою бачить слово GRATIS навіть через зачинені штори 👀",
    "Порада дня: не купуй за повну ціну те, що можна протестувати за так 😉"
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
      title: "15 € Gutschein + 10 % кешбек «На пампушки вистачить!»",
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
    savedKeys: JSON.parse(localStorage.getItem("yahalyava_saved") || "[]")
  };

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
      mobile: "📱 Mobile",
      tablet: "📱 Tablet",
      pc: "💻 PC / Desktop",
      tv: "📺 Smart TV"
    };
    const label = badgeMap[resolvedDevice] || "💻 PC";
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
    if (k.startsWith("sponsored_ua_")) return "ua";
    if (k.startsWith("sponsored_de_")) return "de";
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
      pill.textContent = "🇺🇦 ПАРТНЕР UA • РЕКЛАМА";
    } else if (region === "de") {
      pill.hidden = false;
      pill.textContent = "🇩🇪 DE PARTNER • ANZEIGE";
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
      promoBtn.textContent = `📋 ${deal.promoCode}`;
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
           <span>✓ ${region === "ua" ? "🇺🇦 ПАРТНЕР UA • РЕКЛАМА" : "🇩🇪 DE PARTNER • ANZEIGE"}</span>
           <span class="ribbon-sub">${region === "ua" ? "Україна" : "Deutschland"}</span>
         </div>`
      : "";

    const promoHtml = deal.promoCode
      ? `<button class="promo-copy-btn focusable" type="button">📋 ${escapeHtml(deal.promoCode)}</button>`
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
          <button class="bookmark-btn focusable" type="button" aria-label="Save">${isSaved ? "🔖" : "📑"}</button>
        </div>
        <span class="visual-brand-pill">${escapeHtml(deal.brandName || "YaHalyava")}</span>
        <span class="watermark-pill">YaHalyava</span>
      </div>
      <div class="card-body">
        <h3 class="card-title">${escapeHtml(deal.title)}</h3>
        <p class="card-summary">${escapeHtml(deal.summary)}</p>
        <div class="card-footer">
          <span class="expiry-label">⏱ ${escapeHtml(deal.expiresAtLabel || "")}</span>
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
    document.getElementById("viewDownload").hidden = state.nav !== "download";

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
            <div style="font-size:0.75em;font-weight:800;color:var(--ua-gold);">РЕКЛАМА • УКРАЇНА 🇺🇦</div>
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
    const sources = [`${RAW_FEED_URL}?t=${Date.now()}`, `./portal-feed.json?t=${Date.now()}`];
    for (const url of sources) {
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
          badge.textContent = `● Live Sync v${data.feedVersion || 1}`;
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
    const modal = document.getElementById("dealModal");
    const activeTag = document.activeElement?.tagName;
    if (e.key === "Escape" || e.key === "Backspace") {
      if (!modal.hidden && activeTag !== "INPUT") {
        e.preventDefault();
        modal.hidden = true;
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
    showToast("🔄 Синхронізація...");
  });

  document.getElementById("modalCloseBtn").addEventListener("click", () => {
    document.getElementById("dealModal").hidden = true;
  });

  document.getElementById("dealModal").addEventListener("click", (e) => {
    if (e.target.id === "dealModal") e.target.hidden = true;
  });

  document.getElementById("copySiteLinkBtn").addEventListener("click", () => {
    navigator.clipboard?.writeText(window.location.href).catch(() => {});
    showToast("🔗 Посилання скопійовано!");
  });

  document.getElementById("activateTvModeBtn").addEventListener("click", () => {
    state.deviceMode = "tv";
    state.nav = "home";
    localStorage.setItem("yahalyava_device_mode", "tv");
    render();
    showToast("📺 Smart TV режим активовано");
  });

  window.addEventListener("resize", applyDeviceAndTheme);

  render();
  syncFeedFromGitHub();
})();
