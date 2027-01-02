/* YaHalyava Rotating Banner Carousel, Ad-Guard Feed Slot & Admin Editor (Chrome 109 / Win7 safe) */
(function () {
  "use strict";

  var DOC_PATH = "/banner_config/global";
  var FIRESTORE_FALLBACK = "https://firestore.googleapis.com/v1/projects/gen-lang-client-0180690735/databases/ai-studio-android-yahalyav-8c739cee-f8a4-4107-b17c-e111cec345a9/documents";
  var FALLBACK_IMG = "assets/yh-banner-deals-3d.jpg?v=1";

  var BUILTIN_IMAGES = {
    deals_3d: "assets/yh-banner-deals-3d.jpg?v=1",
    support_3d: "assets/yh-banner-support-3d.jpg?v=1",
    dark_hub: "assets/yh-hero-banner.jpg?v=1",
    light_hub: "assets/yh-banner-light.jpg?v=1",
    phone_raccoon: "assets/yh-banner-phone.jpg?v=1",
    chest_raccoon: "assets/yh-banner-chest.jpg?v=2",
    yarprint_robot: "assets/yh-banner-yarprint.jpg?v=2"
  };

  var DEFAULT_SLIDES = [
    { id: "deals_3d", title: "YaHalyava — світ халяви та подарунків (3D)", imageKey: "deals_3d", imageUrl: "", actionType: "JOKE", targetUrl: "", showInHero: true, showInFeed: true, enabled: true },
    { id: "light_hub", title: "Інтерактивний банер (світлий)", imageKey: "light_hub", imageUrl: "", actionType: "HOTSPOTS", targetUrl: "", showInHero: true, showInFeed: true, enabled: true },
    { id: "support_3d", title: "Підтримай проєкт — кава та добро (3D)", imageKey: "support_3d", imageUrl: "", actionType: "SUPPORT", targetUrl: "", showInHero: true, showInFeed: true, enabled: true },
    { id: "dark_hub", title: "Головний інтерактивний (темний)", imageKey: "dark_hub", imageUrl: "", actionType: "HOTSPOTS", targetUrl: "", showInHero: true, showInFeed: true, enabled: true },
    { id: "phone_raccoon", title: "Єнот зі смартфоном — акції й промокоди", imageKey: "phone_raccoon", imageUrl: "", actionType: "SUPPORT", targetUrl: "", showInHero: true, showInFeed: true, enabled: true },
    { id: "chest_raccoon", title: "Єнот у кріслі зі скринею знижок", imageKey: "chest_raccoon", imageUrl: "", actionType: "SUPPORT", targetUrl: "", showInHero: true, showInFeed: true, enabled: true },
    { id: "yarprint_robot", title: "YarPrint — ваш стиль у нас", imageKey: "yarprint_robot", imageUrl: "", actionType: "URL", targetUrl: "https://yarprint.pp.ua", showInHero: true, showInFeed: true, enabled: true }
  ];

  var DEFAULTS = {
    autoPlay: true,
    rotationSeconds: 7,
    heroCarouselEnabled: true,
    feedCarouselEnabled: true,
    feedAfterCard: 2,
    adGuardEnabled: true,
    slidesJson: JSON.stringify(DEFAULT_SLIDES)
  };

  var RACCOON_JOKES = [
    "Єнот перевірив: знижка 100% на усмішку діє цілодобово!",
    "Поки конкуренти думають, наш єнот уже знайшов халяву й сховав у скарбничку.",
    "Гаманець каже дякую, коли ти заходиш у YaHalyava перед покупкою!",
    "Одне натискання на єнота додає +10 до удачі в розіграшах (але це не точно)."
  ];

  var SVG = {
    prev: '<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><polyline points="15 18 9 12 15 6"/></svg>',
    next: '<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><polyline points="9 18 15 12 9 6"/></svg>',
    pause: '<svg viewBox="0 0 24 24" width="12" height="12" fill="currentColor" aria-hidden="true"><rect x="6" y="4" width="4" height="16"/><rect x="14" y="4" width="4" height="16"/></svg>',
    play: '<svg viewBox="0 0 24 24" width="12" height="12" fill="currentColor" aria-hidden="true"><polygon points="5,3 19,12 5,21"/></svg>',
    bolt: '<svg viewBox="0 0 24 24" width="13" height="13" fill="currentColor" aria-hidden="true"><path d="M7 2v11h3v9l7-12h-4l4-8z"/></svg>',
    game: '<svg viewBox="0 0 24 24" width="13" height="13" fill="currentColor" aria-hidden="true"><path d="M21 6H3c-1.1 0-2 .9-2 2v8c0 1.1.9 2 2 2h18c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm-10 7H8v3H6v-3H3v-2h3V8h2v3h3v2z"/></svg>',
    heart: '<svg viewBox="0 0 24 24" width="13" height="13" fill="currentColor" aria-hidden="true"><path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/></svg>',
    print: '<svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M6 9V2h12v7"/><path d="M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2"/><rect x="6" y="14" width="12" height="8"/></svg>',
    film: '<svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><rect x="2" y="4" width="20" height="16" rx="2"/><line x1="7" y1="4" x2="7" y2="20"/><line x1="17" y1="4" x2="17" y2="20"/></svg>'
  };

  var cfg = Object.assign({}, DEFAULTS);
  var jokeIdx = 0;
  var heroTimer = null;
  var feedTimer = null;
  var heroIdx = 0;
  var feedIdx = 0;
  var userPausedHero = false;
  var userPausedFeed = false;

  function esc(s) {
    return String(s == null ? "" : s)
      .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;").replace(/'/g, "&#39;");
  }

  function safeUrl(raw) {
    var u = String(raw || "").trim();
    if (/^https:\/\//i.test(u) || /^mailto:/i.test(u)) return u;
    return "";
  }

  function safeHttpsImage(raw) {
    var u = String(raw || "").trim();
    return /^https:\/\//i.test(u) ? u : "";
  }

  function CU() { return window.YaHalyavaCloudUsers || null; }

  function fsBase() {
    var c = CU();
    return (c && c.FIRESTORE_BASE) ? c.FIRESTORE_BASE : FIRESTORE_FALLBACK;
  }

  function toast(msg) {
    var el = document.getElementById("toastBanner");
    if (!el) return;
    el.textContent = msg;
    el.hidden = false;
    clearTimeout(el._yhBanTimer);
    el._yhBanTimer = setTimeout(function () { el.hidden = true; }, 3200);
  }

  function parseSlides(rawJson) {
    try {
      var arr = JSON.parse(String(rawJson || "[]"));
      if (!Array.isArray(arr) || !arr.length) return DEFAULT_SLIDES.slice();
      var out = arr.slice(0, 15).map(function (it, idx) {
        var key = String((it && it.imageKey) || "").trim();
        var url = safeHttpsImage((it && it.imageUrl) || "");
        var action = String((it && it.actionType) || "SUPPORT").toUpperCase();
        if (["HOTSPOTS", "SUPPORT", "URL", "YATECH", "YAGAME", "AID", "JOKE"].indexOf(action) === -1) action = "SUPPORT";
        return {
          id: String((it && it.id) || ("s_" + idx)).slice(0, 40),
          title: String((it && it.title) || ("Банер #" + (idx + 1))).trim().slice(0, 100),
          imageKey: BUILTIN_IMAGES[key] ? key : "",
          imageUrl: url.slice(0, 400),
          actionType: action,
          targetUrl: safeUrl((it && it.targetUrl) || "").slice(0, 400),
          showInHero: !it || it.showInHero !== false,
          showInFeed: !it || it.showInFeed !== false,
          enabled: !it || it.enabled !== false
        };
      }).filter(function (s) { return !!(s.imageKey || s.imageUrl); });
      return out.length ? out : DEFAULT_SLIDES.slice();
    } catch (e) {
      return DEFAULT_SLIDES.slice();
    }
  }

  function resolveSlideSrc(slide) {
    if (slide.imageUrl) {
      var cdn = window.YaHalyavaMediaCdn;
      return (cdn && typeof cdn.optimizeUrl === "function") ? cdn.optimizeUrl(slide.imageUrl) : slide.imageUrl;
    }
    if (slide.imageKey && BUILTIN_IMAGES[slide.imageKey]) return BUILTIN_IMAGES[slide.imageKey];
    return FALLBACK_IMG;
  }

  function fromFsDoc(doc) {
    if (!doc || !doc.fields) return null;
    var out = {};
    Object.keys(doc.fields).forEach(function (k) {
      var c = doc.fields[k];
      if (!c) return;
      if ("stringValue" in c) out[k] = c.stringValue;
      else if ("booleanValue" in c) out[k] = c.booleanValue;
      else if ("integerValue" in c) out[k] = Number(c.integerValue);
      else if ("doubleValue" in c) out[k] = Number(c.doubleValue);
    });
    return out;
  }

  function toFsFields(obj) {
    var f = {};
    Object.keys(obj).forEach(function (k) {
      var v = obj[k];
      if (v === undefined || v === null) return;
      if (typeof v === "boolean") f[k] = { booleanValue: v };
      else if (typeof v === "number") f[k] = Number.isInteger(v) ? { integerValue: String(v) } : { doubleValue: v };
      else if (v instanceof Date) f[k] = { timestampValue: v.toISOString() };
      else f[k] = { stringValue: String(v) };
    });
    return { fields: f };
  }

  async function loadConfig() {
    try {
      var res = await fetch(fsBase() + DOC_PATH, { method: "GET", cache: "no-store" });
      if (!res.ok) return cfg;
      var parsed = fromFsDoc(await res.json());
      if (parsed) cfg = Object.assign({}, DEFAULTS, parsed);
    } catch (e) {}
    return cfg;
  }

  function clickNav(id, navFallback) {
    var btn = document.getElementById(id);
    if (btn) { btn.click(); return; }
    var nav = document.querySelector('[data-nav="' + navFallback + '"]');
    if (nav) nav.click();
  }

  function handleAction(action, targetUrl) {
    if (action === "yatech" || action === "YATECH") clickNav("openYaTechHomeBtn", "yatech");
    else if (action === "yagame" || action === "YAGAME") clickNav("openYaGameHomeBtn", "yagame");
    else if (action === "aid" || action === "AID") clickNav("openAidBtn", "aid");
    else if (action === "yarprint") {
      window.open("https://yarprint.pp.ua", "_blank", "noopener,noreferrer");
    } else if (action === "URL") {
      var s = safeUrl(targetUrl);
      if (s) window.open(s, "_blank", "noopener,noreferrer");
    } else if (action === "studio") {
      if (window.YaHalyavaSupport) window.YaHalyavaSupport.openModal(true);
    } else if (action === "support" || action === "SUPPORT") {
      if (window.YaHalyavaSupport) window.YaHalyavaSupport.openModal(false);
    } else if (action === "joke" || action === "JOKE") {
      toast(RACCOON_JOKES[jokeIdx % RACCOON_JOKES.length]);
      jokeIdx++;
    }
  }

  function buildSlideInnerHtml(slide, isFeed) {
    var src = resolveSlideSrc(slide);
    var loadingAttr = isFeed ? 'loading="lazy" decoding="async"' : 'loading="eager" decoding="async"';
    var img = '<img class="yh-car-img" src="' + esc(src) + '" alt="' + esc(slide.title) + '" ' + loadingAttr + ' data-fallback="' + esc(FALLBACK_IMG) + '" />';
    if (slide.actionType === "HOTSPOTS") {
      return img +
        '<button type="button" class="yh-hotspot yh-hs-yatech" data-hs="yatech" aria-label="YaTech"><span class="yh-hotspot-label">YaTech</span></button>' +
        '<button type="button" class="yh-hotspot yh-hs-yagame" data-hs="yagame" aria-label="YaGame"><span class="yh-hotspot-label">YaGame</span></button>' +
        '<button type="button" class="yh-hotspot yh-hs-paypal" data-hs="support" aria-label="Підтримати проєкт"><span class="yh-hotspot-label">Підтримати</span></button>' +
        '<button type="button" class="yh-hotspot yh-hs-center" data-hs="joke" aria-label="Жарт від єнота"></button>' +
        '<button type="button" class="yh-hotspot yh-hs-aid" data-hs="aid" aria-label="YaDopoboga"><span class="yh-hotspot-label">Допомога</span></button>' +
        '<button type="button" class="yh-hotspot yh-hs-yarprint" data-hs="yarprint" aria-label="YarPrint"><span class="yh-hotspot-label">YarPrint ↗</span></button>' +
        '<button type="button" class="yh-hotspot yh-hs-studio" data-hs="studio" aria-label="Yarovoy Studio"><span class="yh-hotspot-label">Studio</span></button>';
    }
    return img + '<button type="button" class="yh-car-link-cover" data-act="' + esc(slide.actionType) + '" data-url="' + esc(slide.targetUrl || "") + '" aria-label="' + esc(slide.title) + '"></button>';
  }

  function wireCarousel(root, slides, stateGet, stateSet, pausedGet, pausedSet, setTimerFn) {
    var slideEls = root.querySelectorAll(".yh-car-slide");
    var dotEls = root.querySelectorAll(".yh-car-dot");
    var pauseBtn = root.querySelector(".yh-car-pause");
    var hovered = false;

    root.querySelectorAll("img[data-fallback]").forEach(function (img) {
      img.addEventListener("error", function () {
        if (img.getAttribute("data-fb-applied") === "1") return;
        img.setAttribute("data-fb-applied", "1");
        img.src = img.getAttribute("data-fallback");
      });
    });

    function show(idx) {
      var next = ((idx % slides.length) + slides.length) % slides.length;
      stateSet(next);
      slideEls.forEach(function (el, i) { el.classList.toggle("is-active", i === next); });
      dotEls.forEach(function (el, i) { el.classList.toggle("is-active", i === next); });
    }

    function updatePauseLabel() {
      if (!pauseBtn) return;
      var p = pausedGet();
      pauseBtn.innerHTML = (p ? SVG.play : SVG.pause) + (p ? " Пуск" : " Пауза");
      pauseBtn.setAttribute("aria-label", p ? "Відновити автозміну" : "Поставити на паузу");
    }

    function restartTimer() {
      var secs = Math.max(3, Math.min(60, Number(cfg.rotationSeconds) || 7));
      if (!cfg.autoPlay || slides.length <= 1) {
        setTimerFn(null);
        return;
      }
      setTimerFn(setInterval(function () {
        if (hovered || pausedGet() || document.hidden) return;
        var supModal = document.getElementById("yhSupportModal");
        if (supModal && !supModal.hidden) return;
        show(stateGet() + 1);
      }, secs * 1000));
    }

    var prevBtn = root.querySelector(".yh-car-prev");
    var nextBtn = root.querySelector(".yh-car-next");
    if (prevBtn) prevBtn.onclick = function () { show(stateGet() - 1); restartTimer(); };
    if (nextBtn) nextBtn.onclick = function () { show(stateGet() + 1); restartTimer(); };
    dotEls.forEach(function (d) {
      d.onclick = function () { show(Number(d.getAttribute("data-dot")) || 0); restartTimer(); };
    });
    if (pauseBtn) {
      pauseBtn.onclick = function () {
        pausedSet(!pausedGet());
        updatePauseLabel();
      };
    }

    root.addEventListener("mouseenter", function () { hovered = true; });
    root.addEventListener("mouseleave", function () { hovered = false; });
    root.querySelectorAll("[data-hs]").forEach(function (b) {
      b.onclick = function () { handleAction(b.getAttribute("data-hs"), ""); };
    });
    root.querySelectorAll("[data-act]").forEach(function (b) {
      b.onclick = function () { handleAction(b.getAttribute("data-act"), b.getAttribute("data-url")); };
    });

    updatePauseLabel();
    show(stateGet());
    restartTimer();
  }

  function buildCarouselChrome(slides, startIdx, isFeed) {
    var dots = slides.map(function (s, i) {
      return '<button type="button" class="yh-car-dot' + (i === startIdx ? " is-active" : "") + '" data-dot="' + i + '" aria-label="Слайд ' + (i + 1) + ': ' + esc(s.title) + '"></button>';
    }).join("");
    return '<div class="yh-car-stage">' +
      slides.map(function (s, i) {
        return '<div class="yh-car-slide' + (i === startIdx ? " is-active" : "") + '">' + buildSlideInnerHtml(s, !!isFeed) + '</div>';
      }).join("") +
      (slides.length > 1
        ? '<button type="button" class="yh-car-nav-btn yh-car-prev" aria-label="Попередній слайд">' + SVG.prev + '</button>' +
          '<button type="button" class="yh-car-nav-btn yh-car-next" aria-label="Наступний слайд">' + SVG.next + '</button>'
        : '') +
      '</div>' +
      (slides.length > 1
        ? '<div class="yh-car-controls"><div class="yh-car-dots">' + dots + '</div>' +
          '<button type="button" class="yh-car-pause"></button></div>'
        : '');
  }

  function mountHero() {
    if (heroTimer) { clearInterval(heroTimer); heroTimer = null; }
    var old = document.getElementById("yhHeroBannerWrap");
    if (old) old.remove();
    if (!cfg.heroCarouselEnabled) return;

    var searchBox = document.querySelector("#viewHome .search-box");
    if (!searchBox || !searchBox.parentNode) return;

    var slides = parseSlides(cfg.slidesJson).filter(function (s) { return s.enabled && s.showInHero; });
    if (!slides.length) return;
    if (heroIdx >= slides.length) heroIdx = 0;

    var supEnabled = !(window.YaHalyavaSupport && window.YaHalyavaSupport.getConfig && !window.YaHalyavaSupport.getConfig().enabled);
    var wrap = document.createElement("div");
    wrap.id = "yhHeroBannerWrap";
    wrap.className = "yh-hero-wrap";
    wrap.setAttribute("role", "region");
    wrap.setAttribute("aria-label", "Карусель банерів YaHalyava");
    wrap.innerHTML =
      buildCarouselChrome(slides, heroIdx) +
      '<div class="yh-hero-quickbar" aria-label="Швидкі кнопки банера">' +
      '<button type="button" class="yh-hq-btn is-yatech" data-hs="yatech"><span class="yh-hq-ico is-yatech">' + SVG.bolt + '</span><span>YaTech</span></button>' +
      '<button type="button" class="yh-hq-btn" data-hs="yagame"><span class="yh-hq-ico is-yagame">' + SVG.game + '</span><span>YaGame</span></button>' +
      (supEnabled ? '<button type="button" class="yh-hq-btn is-support" data-hs="support"><span class="yh-hq-ico is-support">' + SVG.heart + '</span><span>Підтримати</span></button>' : '') +
      '<button type="button" class="yh-hq-btn is-aid" data-hs="aid"><span class="yh-hq-ico is-aid">' + SVG.heart + '</span><span>Допомога</span></button>' +
      '<button type="button" class="yh-hq-btn" data-hs="yarprint"><span class="yh-hq-ico is-yarprint">' + SVG.print + '</span><span>YarPrint</span></button>' +
      '<button type="button" class="yh-hq-btn" data-hs="studio"><span class="yh-hq-ico is-studio">' + SVG.film + '</span><span>Studio</span></button>' +
      '</div>';

    searchBox.parentNode.insertBefore(wrap, searchBox.nextSibling);
    wireCarousel(
      wrap, slides,
      function () { return heroIdx; },
      function (v) { heroIdx = v; },
      function () { return userPausedHero; },
      function (v) { userPausedHero = v; },
      function (t) { if (heroTimer) clearInterval(heroTimer); heroTimer = t; }
    );
  }

  // Ad-Guard: pick a feed card index (0-based) where inserting the promo carousel
  // does NOT sit adjacent to any ad slot ((idx + 1) % adInterval === 0).
  function pickSafeFeedAfterIdx(totalCards, desiredAfterCard, adInterval, adGuardEnabled) {
    if (totalCards < 1) return -1;
    var safeInterval = Math.max(2, Math.min(6, Number(adInterval) || 3));
    var desiredIdx = Math.max(0, Math.min(totalCards - 1, (Number(desiredAfterCard) || 2) - 1));
    if (!adGuardEnabled) return desiredIdx;

    function hasAdAfter(i) {
      return i >= 0 && i < totalCards && ((i + 1) % safeInterval === 0);
    }
    function isSafe(i) {
      if (i < 0 || i >= totalCards) return false;
      return !hasAdAfter(i) && !hasAdAfter(i - 1) && !hasAdAfter(i + 1);
    }

    if (isSafe(desiredIdx)) return desiredIdx;
    for (var offset = 1; offset <= totalCards; offset++) {
      if (isSafe(desiredIdx + offset)) return desiredIdx + offset;
      if (isSafe(desiredIdx - offset)) return desiredIdx - offset;
    }
    // Fallback when interval is tight (e.g. 2): at least avoid sitting directly on an ad break
    for (var j = 0; j < totalCards; j++) {
      if (!hasAdAfter(j)) return j;
    }
    return -1;
  }

  function mountFeedCarousel(dealsGrid, adInterval, cardCount) {
    if (feedTimer) { clearInterval(feedTimer); feedTimer = null; }
    if (!dealsGrid || !cfg.feedCarouselEnabled) return;
    var existing = dealsGrid.querySelector("#yhFeedCarouselSlot");
    if (existing) existing.remove();

    var slides = parseSlides(cfg.slidesJson).filter(function (s) { return s.enabled && s.showInFeed; });
    if (!slides.length || cardCount < 1) return;
    if (feedIdx >= slides.length) feedIdx = 0;

    var cards = dealsGrid.querySelectorAll(".deal-card");
    var total = cards.length;
    var targetIdx = pickSafeFeedAfterIdx(total, cfg.feedAfterCard, adInterval, cfg.adGuardEnabled);
    if (targetIdx < 0 || !cards[targetIdx]) return;

    var slot = document.createElement("div");
    slot.id = "yhFeedCarouselSlot";
    slot.className = "yh-feed-carousel-slot";
    slot.setAttribute("role", "region");
    slot.setAttribute("aria-label", "Промо проєкту YaHalyava");
    slot.setAttribute("data-ad-skip", "true");
    slot.innerHTML =
      '<div class="yh-feed-carousel-head">' +
      '<span class="yh-feed-carousel-tag">ПРОМО ПРОЄКТУ • YaHalyava</span>' +
      '<span>' + (cfg.adGuardEnabled ? "Окремо від реклами Google" : "Карусель") + '</span>' +
      '</div>' +
      buildCarouselChrome(slides, feedIdx, true);

    var anchor = cards[targetIdx];
    if (anchor.nextSibling) dealsGrid.insertBefore(slot, anchor.nextSibling);
    else dealsGrid.appendChild(slot);

    wireCarousel(
      slot, slides,
      function () { return feedIdx; },
      function (v) { feedIdx = v; },
      function () { return userPausedFeed; },
      function (v) { userPausedFeed = v; },
      function (t) { if (feedTimer) clearInterval(feedTimer); feedTimer = t; }
    );
  }

  async function saveConfigAdmin(nextObj) {
    var cu = CU();
    var token = cu && cu.getValidIdToken ? await cu.getValidIdToken() : "";
    if (!token) throw new Error("AUTH_REQUIRED: Увійдіть через Google waveyaro@gmail.com у вкладці «Користувачі».");
    var nowMs = Date.now();
    var payload = {
      autoPlay: !!nextObj.autoPlay,
      rotationSeconds: Math.max(3, Math.min(60, Math.round(Number(nextObj.rotationSeconds) || 7))),
      heroCarouselEnabled: !!nextObj.heroCarouselEnabled,
      feedCarouselEnabled: !!nextObj.feedCarouselEnabled,
      feedAfterCard: Math.max(1, Math.min(20, Math.round(Number(nextObj.feedAfterCard) || 2))),
      adGuardEnabled: !!nextObj.adGuardEnabled,
      slidesJson: String(nextObj.slidesJson || "[]").slice(0, 12000),
      updatedAtMillis: nowMs,
      updatedAt: new Date(nowMs - 500)
    };
    var res = await fetch(fsBase() + DOC_PATH, {
      method: "PATCH",
      headers: {
        "Content-Type": "application/json",
        Authorization: "Bearer " + token
      },
      body: JSON.stringify(toFsFields(payload))
    });
    if (!res.ok) {
      var txt = "";
      try { txt = await res.text(); } catch (e) {}
      throw new Error("HTTP " + res.status + ": " + txt.slice(0, 160));
    }
    cfg = Object.assign({}, DEFAULTS, payload);
    mountHero();
    var dealsGrid = document.getElementById("dealsGrid");
    if (dealsGrid) mountFeedCarousel(dealsGrid, 3, dealsGrid.querySelectorAll(".deal-card").length);
    return cfg;
  }

  function getAdminGitHubToken(ui) {
    try {
      if (ui && typeof ui.getGitHubToken === "function") {
        var mem = String(ui.getGitHubToken() || "").trim();
        if (mem) return mem;
      }
      return String(localStorage.getItem("yahalyava_gh_token") || "").trim();
    } catch (e) {
      return "";
    }
  }

  function resizeImageToJpegBase64(file) {
    return new Promise(function (resolve, reject) {
      if (!file || !/^image\//i.test(file.type || "")) {
        reject(new Error("Оберіть файл зображення (JPG, PNG, WebP)."));
        return;
      }
      if (file.size > 15 * 1024 * 1024) {
        reject(new Error("Файл завеликий (макс. 15 МБ)."));
        return;
      }
      var reader = new FileReader();
      reader.onerror = function () { reject(new Error("Не вдалося прочитати файл.")); };
      reader.onload = function () {
        var img = new Image();
        img.onerror = function () { reject(new Error("Не вдалося відкрити картинку.")); };
        img.onload = function () {
          var maxW = 1280;
          var w = img.naturalWidth || img.width || 1280;
          var h = img.naturalHeight || img.height || 720;
          if (w > maxW) {
            h = Math.max(1, Math.round(h * (maxW / w)));
            w = maxW;
          }
          var canvas = document.createElement("canvas");
          canvas.width = w;
          canvas.height = h;
          var ctx2d = canvas.getContext("2d");
          ctx2d.fillStyle = "#0E2036";
          ctx2d.fillRect(0, 0, w, h);
          ctx2d.drawImage(img, 0, 0, w, h);
          var dataUrl = canvas.toDataURL("image/jpeg", 0.82);
          var comma = dataUrl.indexOf(",");
          resolve(comma >= 0 ? dataUrl.slice(comma + 1) : dataUrl);
        };
        img.src = reader.result;
      };
      reader.readAsDataURL(file);
    });
  }

  async function uploadBannerImageToGitHub(file, token) {
    var st = window.YaHalyavaStore || {};
    var owner = st.GITHUB_OWNER || "waveyaro";
    var repo = st.GITHUB_REPO || "YaHalyva-App";
    var branch = st.GITHUB_BRANCH || "main";
    var cleanToken = String(token || "").trim();
    if (!cleanToken) {
      throw new Error("NO_TOKEN");
    }
    var base64Content = await resizeImageToJpegBase64(file);
    var fileName = "yh-upload-" + Date.now() + ".jpg";
    var path = "docs/assets/" + fileName;
    var endpoint = "https://api.github.com/repos/" + owner + "/" + repo + "/contents/" + path;
    var res = await fetch(endpoint, {
      method: "PUT",
      headers: {
        Accept: "application/vnd.github+json",
        Authorization: "Bearer " + cleanToken,
        "X-GitHub-Api-Version": "2022-11-28",
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        message: "chore(banners): upload " + fileName + " from Web admin",
        content: base64Content,
        branch: branch
      })
    });
    if (!res.ok) {
      if (res.status === 401 || res.status === 403) {
        throw new Error("GitHub відхилив токен (HTTP " + res.status + "). Перевірте дозвіл Contents: Read and write.");
      }
      throw new Error("Помилка завантаження в GitHub (HTTP " + res.status + ").");
    }
    return "https://raw.githubusercontent.com/" + owner + "/" + repo + "/" + branch + "/" + path;
  }

  function renderAdminBanners(container, ctx, ui) {
    var cu = CU();
    if (!cu || !cu.isAdminSignedIn()) {
      container.innerHTML =
        '<div class="info-note" style="padding:14px;">' +
        '<strong>Карусель банерів та захист Google реклами</strong>' +
        '<p style="margin:6px 0 0;font-size:0.9em;opacity:0.85;">Увійдіть через Google <b>waveyaro@gmail.com</b> у вкладці <b>Користувачі</b>, щоб змінювати час перемикання, порядок слайдів і додавати нові картинки.</p>' +
        '</div>';
      return;
    }

    var draftSlides = parseSlides(cfg.slidesJson);

    container.innerHTML =
      '<div id="yhMediaCdnAdminSlot"></div>' +
      '<div class="admin-row-card is-column" style="padding:12px;">' +
      '<div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;margin-bottom:8px;">' +
      '<strong>Карусель банерів (головний + слот у стрічці)</strong>' +
      '<button type="button" class="secondary-btn" id="banAddSlideBtn">+ Додати банер</button>' +
      '</div>' +
      '<div class="info-note" style="margin:0 0 8px;padding:8px 10px;font-size:0.82em;line-height:1.45;">' +
      '<strong>Як додати свою картинку:</strong> 1) вставте пряме <b>https://</b> посилання, <em>або</em> 2) натисніть <b>«З ПК / телефону»</b> — якщо налаштовано <b>Cloudinary</b> вище, фото піде туди (без лімітів GitHub + авто-WebP), інакше завантажиться в GitHub (<code>docs/assets/</code>). Потім натисніть <b>«Зберегти карусель»</b>.' +
      '</div>' +
      '<div id="banAdmErr" class="empty-inline-hint" style="display:none;border-color:rgba(255,87,34,0.6);margin-bottom:8px;"></div>' +
      '<div style="display:flex;flex-wrap:wrap;gap:12px;margin:6px 0;">' +
      '<label style="font-weight:700;"><input type="checkbox" id="banAutoPlay" ' + (cfg.autoPlay ? "checked" : "") + ' /> Автозміна</label>' +
      '<label style="font-weight:700;"><input type="checkbox" id="banHeroEn" ' + (cfg.heroCarouselEnabled ? "checked" : "") + ' /> Головний банер</label>' +
      '<label style="font-weight:700;"><input type="checkbox" id="banFeedEn" ' + (cfg.feedCarouselEnabled ? "checked" : "") + ' /> Слот у стрічці</label>' +
      '<label style="font-weight:700;"><input type="checkbox" id="banAdGuard" ' + (cfg.adGuardEnabled ? "checked" : "") + ' /> Ad-Guard (не поруч із Google)</label>' +
      '</div>' +
      '<div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(170px,1fr));gap:8px;margin:8px 0 12px;">' +
      '<label style="font-size:0.84em;">Час зміни (3–60 сек)<input type="number" min="3" max="60" id="banSecs" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.rotationSeconds) + '" /></label>' +
      '<label style="font-size:0.84em;">Позиція в стрічці (після картки №)<input type="number" min="1" max="20" id="banFeedPos" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.feedAfterCard) + '" /></label>' +
      '</div>' +
      '<div id="banSlidesBox" style="display:flex;flex-direction:column;gap:8px;"></div>' +
      '<div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;margin-top:12px;">' +
      '<button type="button" class="secondary-btn" id="banRestoreDefaults">Повернути стартові (3D)</button>' +
      '<button type="button" class="primary-btn" id="banSaveBtn">Зберегти карусель</button>' +
      '</div></div>';

    var slidesBox = container.querySelector("#banSlidesBox");
    var errBox = container.querySelector("#banAdmErr");

    function showBannerErr(msg) {
      if (!errBox) return;
      errBox.textContent = msg;
      errBox.style.display = "block";
    }

    function renderSlidesEditor() {
      slidesBox.innerHTML = draftSlides.map(function (s, idx) {
        var thumb = resolveSlideSrc(s);
        var opts = ["HOTSPOTS", "SUPPORT", "URL", "YATECH", "YAGAME", "AID", "JOKE"].map(function (act) {
          var lbl = {
            HOTSPOTS: "6 інтерактивних кнопок",
            SUPPORT: "Вікно «Підтримати проєкт»",
            URL: "Перейти за https:// посиланням",
            YATECH: "Відкрити YaTech",
            YAGAME: "Відкрити YaGame",
            AID: "Відкрити Допомогу",
            JOKE: "Жарт від єнота"
          }[act];
          return '<option value="' + act + '"' + (s.actionType === act ? " selected" : "") + '>' + lbl + '</option>';
        }).join("");

        return '<div class="yh-ban-slide-row">' +
          '<div class="yh-ban-slide-top">' +
          '<img class="yh-ban-thumb" data-bs-thumb="' + idx + '" src="' + esc(thumb) + '" alt="" />' +
          '<div style="display:flex;flex-direction:column;gap:4px;">' +
          '<label style="font-weight:700;font-size:0.86em;"><input type="checkbox" data-bs-en="' + idx + '" ' + (s.enabled ? "checked" : "") + ' /> Слайд #' + (idx + 1) + ' активний</label>' +
          '<div style="display:flex;gap:10px;font-size:0.8em;">' +
          '<label><input type="checkbox" data-bs-hero="' + idx + '" ' + (s.showInHero ? "checked" : "") + ' /> Головний</label>' +
          '<label><input type="checkbox" data-bs-feed="' + idx + '" ' + (s.showInFeed ? "checked" : "") + ' /> Стрічка</label>' +
          '</div></div>' +
          '<div class="yh-ban-order-btns">' +
          '<button type="button" class="secondary-btn" data-bs-up="' + idx + '" style="padding:4px 8px;"' + (idx === 0 ? " disabled" : "") + '>↑</button>' +
          '<button type="button" class="secondary-btn" data-bs-dn="' + idx + '" style="padding:4px 8px;"' + (idx === draftSlides.length - 1 ? " disabled" : "") + '>↓</button>' +
          '<button type="button" class="secondary-btn" data-bs-del="' + idx + '" style="padding:4px 8px;">Вид.</button>' +
          '</div></div>' +
          '<div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(190px,1fr));gap:6px;">' +
          '<input type="text" class="admin-inline-input" data-bs-title="' + idx + '" placeholder="Назва слайда" value="' + esc(s.title) + '" />' +
          '<select class="admin-inline-input" data-bs-act="' + idx + '">' + opts + '</select>' +
          '<div style="display:flex;gap:6px;align-items:center;grid-column:1 / -1;flex-wrap:wrap;">' +
          '<input type="url" class="admin-inline-input" style="flex:1 1 220px;" data-bs-img="' + idx + '" placeholder="https:// посилання на нову картинку" value="' + esc(s.imageUrl) + '" />' +
          '<label class="secondary-btn" data-bs-uplbl="' + idx + '" style="cursor:pointer;white-space:nowrap;display:inline-flex;align-items:center;gap:5px;margin:0;">' +
          '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/></svg>' +
          '<span>З ПК / телефону</span>' +
          '<input type="file" accept="image/*" data-bs-file="' + idx + '" style="display:none;" />' +
          '</label>' +
          '</div>' +
          '<input type="url" class="admin-inline-input" style="grid-column:1 / -1;" data-bs-url="' + idx + '" placeholder="https:// посилання при кліку (необов’язково)" value="' + esc(s.targetUrl) + '" />' +
          '</div></div>';
      }).join("");

      slidesBox.querySelectorAll("[data-bs-en]").forEach(function (el) {
        el.onchange = function () { draftSlides[Number(el.getAttribute("data-bs-en"))].enabled = el.checked; };
      });
      slidesBox.querySelectorAll("[data-bs-hero]").forEach(function (el) {
        el.onchange = function () { draftSlides[Number(el.getAttribute("data-bs-hero"))].showInHero = el.checked; };
      });
      slidesBox.querySelectorAll("[data-bs-feed]").forEach(function (el) {
        el.onchange = function () { draftSlides[Number(el.getAttribute("data-bs-feed"))].showInFeed = el.checked; };
      });
      slidesBox.querySelectorAll("[data-bs-title]").forEach(function (el) {
        el.oninput = function () { draftSlides[Number(el.getAttribute("data-bs-title"))].title = el.value; };
      });
      slidesBox.querySelectorAll("[data-bs-act]").forEach(function (el) {
        el.onchange = function () { draftSlides[Number(el.getAttribute("data-bs-act"))].actionType = el.value; };
      });
      slidesBox.querySelectorAll("[data-bs-img]").forEach(function (el) {
        el.oninput = function () {
          var i = Number(el.getAttribute("data-bs-img"));
          draftSlides[i].imageUrl = el.value;
          var thumb = slidesBox.querySelector('[data-bs-thumb="' + i + '"]');
          if (thumb && /^https:\/\//i.test(el.value.trim())) thumb.src = el.value.trim();
        };
      });
      slidesBox.querySelectorAll("[data-bs-file]").forEach(function (el) {
        el.onchange = async function () {
          var i = Number(el.getAttribute("data-bs-file"));
          var file = el.files && el.files[0];
          el.value = "";
          if (!file) return;
          if (errBox) errBox.style.display = "none";
          var cdn = window.YaHalyavaMediaCdn;
          var useCloudinary = cdn && typeof cdn.isCloudinaryReady === "function" && cdn.isCloudinaryReady();
          var token = useCloudinary ? "" : getAdminGitHubToken(ui);
          if (!useCloudinary && !token) {
            showBannerErr("Вкажіть Cloudinary (картка вище — без лімітів GitHub) або вставте GitHub Token у розділі «Синхронізація». Також можна просто вставити готове https:// посилання.");
            return;
          }
          var lbl = slidesBox.querySelector('[data-bs-uplbl="' + i + '"] span');
          if (lbl) lbl.textContent = useCloudinary ? "Cloudinary…" : "GitHub…";
          try {
            var uploadedUrl = useCloudinary
              ? await cdn.uploadToCloudinary(file)
              : await uploadBannerImageToGitHub(file, token);
            draftSlides[i].imageUrl = uploadedUrl;
            var imgInput = slidesBox.querySelector('[data-bs-img="' + i + '"]');
            if (imgInput) imgInput.value = uploadedUrl;
            var thumb = slidesBox.querySelector('[data-bs-thumb="' + i + '"]');
            if (thumb) thumb.src = uploadedUrl;
            toast(useCloudinary
              ? "Завантажено в Cloudinary (авто-оптимізація)! Натисніть «Зберегти карусель»."
              : "Картинку завантажено в GitHub! Натисніть «Зберегти карусель».");
          } catch (e) {
            showBannerErr((e && e.message) ? e.message : "Не вдалося завантажити картинку.");
          } finally {
            if (lbl) lbl.textContent = "З ПК / телефону";
          }
        };
      });
      slidesBox.querySelectorAll("[data-bs-url]").forEach(function (el) {
        el.oninput = function () { draftSlides[Number(el.getAttribute("data-bs-url"))].targetUrl = el.value; };
      });
      slidesBox.querySelectorAll("[data-bs-up]").forEach(function (el) {
        el.onclick = function () {
          var i = Number(el.getAttribute("data-bs-up"));
          if (i <= 0) return;
          var tmp = draftSlides[i - 1]; draftSlides[i - 1] = draftSlides[i]; draftSlides[i] = tmp;
          renderSlidesEditor();
        };
      });
      slidesBox.querySelectorAll("[data-bs-dn]").forEach(function (el) {
        el.onclick = function () {
          var i = Number(el.getAttribute("data-bs-dn"));
          if (i >= draftSlides.length - 1) return;
          var tmp = draftSlides[i + 1]; draftSlides[i + 1] = draftSlides[i]; draftSlides[i] = tmp;
          renderSlidesEditor();
        };
      });
      slidesBox.querySelectorAll("[data-bs-del]").forEach(function (el) {
        el.onclick = function () {
          draftSlides.splice(Number(el.getAttribute("data-bs-del")), 1);
          renderSlidesEditor();
        };
      });
    }

    if (window.YaHalyavaMediaCdn && typeof window.YaHalyavaMediaCdn.renderAdminCard === "function") {
      window.YaHalyavaMediaCdn.renderAdminCard(container.querySelector("#yhMediaCdnAdminSlot"));
    }

    renderSlidesEditor();

    container.querySelector("#banAddSlideBtn").onclick = function () {
      if (draftSlides.length >= 15) return;
      draftSlides.push({
        id: "s_" + Date.now(),
        title: "Новий промо-банер",
        imageKey: "",
        imageUrl: "",
        actionType: "URL",
        targetUrl: "",
        showInHero: true,
        showInFeed: true,
        enabled: true
      });
      renderSlidesEditor();
    };

    container.querySelector("#banRestoreDefaults").onclick = function () {
      draftSlides = DEFAULT_SLIDES.map(function (s) { return Object.assign({}, s); });
      renderSlidesEditor();
    };

    var saveBtn = container.querySelector("#banSaveBtn");
    saveBtn.onclick = async function () {
      errBox.style.display = "none";
      var cleanSlides = draftSlides.map(function (s, i) {
        return {
          id: String(s.id || ("s_" + i)).slice(0, 40),
          title: String(s.title || ("Банер #" + (i + 1))).trim().slice(0, 100),
          imageKey: BUILTIN_IMAGES[s.imageKey] ? s.imageKey : "",
          imageUrl: safeHttpsImage(s.imageUrl || "").slice(0, 400),
          actionType: s.actionType || "SUPPORT",
          targetUrl: safeUrl(s.targetUrl || "").slice(0, 400),
          showInHero: s.showInHero !== false,
          showInFeed: s.showInFeed !== false,
          enabled: s.enabled !== false
        };
      }).filter(function (s) { return !!(s.imageKey || s.imageUrl); });

      if (!cleanSlides.length) {
        showBannerErr("Додайте хоча б 1 слайд із вбудованою картинкою або https:// посиланням.");
        return;
      }

      saveBtn.disabled = true;
      saveBtn.textContent = "Збереження...";
      try {
        await saveConfigAdmin({
          autoPlay: container.querySelector("#banAutoPlay").checked,
          rotationSeconds: container.querySelector("#banSecs").value,
          heroCarouselEnabled: container.querySelector("#banHeroEn").checked,
          feedCarouselEnabled: container.querySelector("#banFeedEn").checked,
          feedAfterCard: container.querySelector("#banFeedPos").value,
          adGuardEnabled: container.querySelector("#banAdGuard").checked,
          slidesJson: JSON.stringify(cleanSlides).slice(0, 12000)
        });
        toast("Карусель банерів збережено та оновлено!");
      } catch (e) {
        showBannerErr("Помилка збереження: " + (e && e.message ? e.message : String(e)));
      } finally {
        saveBtn.disabled = false;
        saveBtn.textContent = "Зберегти карусель";
      }
    };
  }

  window.YaHalyavaBannerCarousel = {
    mountHero: mountHero,
    mountFeedCarousel: mountFeedCarousel,
    getConfig: function () { return Object.assign({}, cfg); },
    refresh: function () { loadConfig().then(mountHero); }
  };

  window.YaHalyavaAdminBanners = {
    render: renderAdminBanners
  };

  function boot() {
    mountHero();
    loadConfig().then(function () {
      mountHero();
      var dealsGrid = document.getElementById("dealsGrid");
      if (dealsGrid) mountFeedCarousel(dealsGrid, 3, dealsGrid.querySelectorAll(".deal-card").length);
    });
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", boot);
  } else {
    boot();
  }
})();
