/* YaHalyava Interactive Hero Banner, Humorous Support Modal & Admin Editor (Chrome 109 / Win7 safe) */
(function () {
  "use strict";

  var DOC_PATH = "/support_config/global";
  var DISMISS_KEY = "yh_support_card_hidden_v1";
  var FIRESTORE_FALLBACK = "https://firestore.googleapis.com/v1/projects/gen-lang-client-0180690735/databases/ai-studio-android-yahalyav-8c739cee-f8a4-4107-b17c-e111cec345a9/documents";

  var DEFAULTS = {
    enabled: true,
    heroBannerEnabled: true,
    feedCardEnabled: true,
    title: "Підтримай YaHalyava та Україну",
    subtitle: "Ми збираємо акції, промокоди й пробники так, щоб ваш гаманець посміхався, а не плакав у куточку. Якщо єнот уже зекономив вам на каву — можна пригостити проєкт на хостинг, світло й добру справу!",
    goalLabel: "На сервери, каву єноту та допомогу Україні",
    goalAmountUah: 10000,
    raisedAmountUah: 0,
    currencyLabel: "₴",
    paypalEmail: "family-radio@ua.fm",
    paypalUrl: "",
    monobankUrl: "",
    cardNumber: "",
    cardHolder: "Yarovoy Studio",
    cryptoLabel: "USDT TRC20",
    cryptoAddress: ""
  };

  var RACCOON_JOKES = [
    "Єнот перевірив: знижка 100% на усмішку діє цілодобово!",
    "Поки конкуренти думають, наш єнот уже знайшов халяву й сховав у скарбничку.",
    "Гаманець каже дякую, коли ти заходиш у YaHalyava перед покупкою!",
    "Одне натискання на єнота додає +10 до удачі в розіграшах (але це не точно)."
  ];

  var SVG = {
    heart: '<svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor" aria-hidden="true"><path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/></svg>',
    bolt: '<svg viewBox="0 0 24 24" width="13" height="13" fill="currentColor" aria-hidden="true"><path d="M7 2v11h3v9l7-12h-4l4-8z"/></svg>',
    game: '<svg viewBox="0 0 24 24" width="13" height="13" fill="currentColor" aria-hidden="true"><path d="M21 6H3c-1.1 0-2 .9-2 2v8c0 1.1.9 2 2 2h18c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm-10 7H8v3H6v-3H3v-2h3V8h2v3h3v2z"/></svg>',
    print: '<svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M6 9V2h12v7"/><path d="M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2"/><rect x="6" y="14" width="12" height="8"/></svg>',
    film: '<svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><rect x="2" y="4" width="20" height="16" rx="2"/><line x1="7" y1="4" x2="7" y2="20"/><line x1="17" y1="4" x2="17" y2="20"/></svg>',
    copy: '<svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><rect x="9" y="9" width="13" height="13" rx="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/></svg>',
    share: '<svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><line x1="8.59" y1="13.51" x2="15.42" y2="17.49"/><line x1="15.41" y1="6.51" x2="8.59" y2="10.49"/></svg>'
  };

  var cfg = Object.assign({}, DEFAULTS);
  var jokeIdx = 0;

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
    clearTimeout(el._yhSupTimer);
    el._yhSupTimer = setTimeout(function () { el.hidden = true; }, 3200);
  }

  function copyText(text, label) {
    if (!text) return;
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(text).then(function () {
        toast("Скопійовано: " + (label || text));
      }).catch(function () {
        fallbackCopy(text, label);
      });
    } else {
      fallbackCopy(text, label);
    }
  }

  function fallbackCopy(text, label) {
    try {
      var ta = document.createElement("textarea");
      ta.value = text;
      ta.style.position = "fixed";
      ta.style.opacity = "0";
      document.body.appendChild(ta);
      ta.select();
      document.execCommand("copy");
      document.body.removeChild(ta);
      toast("Скопійовано: " + (label || text));
    } catch (e) {
      toast(text);
    }
  }

  function fmtMoney(n, cur) {
    var val = Math.round((Number(n) || 0) * 100) / 100;
    return val.toLocaleString("uk-UA") + " " + (cur || "₴");
  }

  function getProgress(data) {
    var goal = Math.max(0, Number(data.goalAmountUah) || 0);
    var raised = Math.max(0, Number(data.raisedAmountUah) || 0);
    var pct = goal > 0 ? Math.round((raised / goal) * 100) : 0;
    var bar = Math.max(0, Math.min(100, pct));
    var joke;
    if (goal <= 0) joke = "Ціль ще росте, а добра справа працює щодня!";
    else if (pct >= 100) joke = "Ціль узято! Єнот уже танцює — резерв піде на нові плюшки!";
    else if (pct >= 75) joke = "Ще трошки — і хостинг заспіває від радості!";
    else if (pct >= 50) joke = "Екватор пройдено! Гаманець проєкту вже усміхається.";
    else if (pct >= 25) joke = "На першу пачку кави й патч-корд уже є!";
    else if (pct > 0) joke = "Перший почин є — єнот шанобливо знімає капелюх!";
    else joke = "Єнот ще тільки розкладає шапку — станьте першим добродієм!";
    return { goal: goal, raised: raised, pct: pct, bar: bar, joke: joke };
  }

  function buildProgressHtml(data) {
    var p = getProgress(data);
    var cur = data.currencyLabel || "₴";
    return '<div class="yh-prog-wrap">' +
      '<div class="yh-prog-meta">' +
      '<span>' + esc(data.goalLabel || DEFAULTS.goalLabel) + '</span>' +
      '<span><b>' + fmtMoney(p.raised, cur) + '</b> / ' + fmtMoney(p.goal, cur) + ' (' + p.pct + '%)</span>' +
      '</div>' +
      '<div class="yh-prog-track"><div class="yh-prog-fill" style="width:' + p.bar + '%;"></div></div>' +
      '<div class="yh-prog-joke">' + esc(p.joke) + '</div>' +
      '</div>';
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

  function openExternal(url) {
    var safe = safeUrl(url);
    if (!safe) return;
    window.open(safe, "_blank", "noopener,noreferrer");
  }

  function ensureModal() {
    var existing = document.getElementById("yhSupportModal");
    if (existing) return existing;
    var el = document.createElement("div");
    el.id = "yhSupportModal";
    el.className = "yh-support-backdrop";
    el.hidden = true;
    el.setAttribute("role", "dialog");
    el.setAttribute("aria-modal", "true");
    el.setAttribute("aria-label", "Підтримати проєкт YaHalyava");
    document.body.appendChild(el);
    el.addEventListener("click", function (e) {
      if (e.target === el) closeSupportModal();
    });
    document.addEventListener("keydown", function (e) {
      if (e.key === "Escape" && !el.hidden) closeSupportModal();
    });
    return el;
  }

  function closeSupportModal() {
    var el = document.getElementById("yhSupportModal");
    if (el) el.hidden = true;
  }

  function payRow(label, value, extraLink, extraLabel) {
    if (!value) return "";
    var safeLink = safeUrl(extraLink);
    return '<div class="yh-pay-row">' +
      '<div class="yh-pay-info"><small>' + esc(label) + '</small><span class="yh-pay-val">' + esc(value) + '</span></div>' +
      '<div class="yh-pay-btns">' +
      '<button type="button" class="secondary-btn" data-yh-copy="' + esc(value) + '" data-yh-lbl="' + esc(label) + '">' + SVG.copy + ' Копіювати</button>' +
      (safeLink ? '<a class="primary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="' + esc(safeLink) + '" target="_blank" rel="noopener noreferrer">' + esc(extraLabel || "Відкрити ↗") + '</a>' : '') +
      '</div></div>';
  }

  function openSupportModal(focusStudio) {
    var el = ensureModal();
    var rows = "";
    if (cfg.paypalEmail) {
      rows += payRow("PayPal", cfg.paypalEmail, cfg.paypalUrl || "", "PayPal ↗");
    } else if (safeUrl(cfg.paypalUrl)) {
      rows += '<div class="yh-pay-row"><div class="yh-pay-info"><small>PayPal</small><span class="yh-pay-val">' + esc(cfg.paypalUrl) + '</span></div>' +
        '<div class="yh-pay-btns"><a class="primary-btn" style="text-decoration:none;" href="' + esc(safeUrl(cfg.paypalUrl)) + '" target="_blank" rel="noopener noreferrer">PayPal ↗</a></div></div>';
    }
    if (safeUrl(cfg.monobankUrl)) {
      rows += '<div class="yh-pay-row"><div class="yh-pay-info"><small>Монобанка / Збір</small><span class="yh-pay-val">' + esc(cfg.monobankUrl) + '</span></div>' +
        '<div class="yh-pay-btns"><button type="button" class="secondary-btn" data-yh-copy="' + esc(cfg.monobankUrl) + '" data-yh-lbl="Монобанка">' + SVG.copy + ' Копіювати</button>' +
        '<a class="primary-btn" style="text-decoration:none;" href="' + esc(safeUrl(cfg.monobankUrl)) + '" target="_blank" rel="noopener noreferrer">Банка ↗</a></div></div>';
    }
    if (cfg.cardNumber) {
      rows += payRow("Картка" + (cfg.cardHolder ? " (" + cfg.cardHolder + ")" : ""), cfg.cardNumber);
    }
    if (cfg.cryptoAddress) {
      rows += payRow(cfg.cryptoLabel || "Crypto", cfg.cryptoAddress);
    }

    var title = focusStudio ? "Yarovoy Studio & Підтримка YaHalyava" : (cfg.title || DEFAULTS.title);
    el.innerHTML =
      '<div class="yh-support-dialog">' +
      '<div class="yh-support-head">' +
      '<strong>' + SVG.heart + ' ' + esc(title) + '</strong>' +
      '<button type="button" class="modal-close focusable" id="yhSupCloseBtn" aria-label="Закрити">✕</button>' +
      '</div>' +
      '<div class="yh-support-body">' +
      '<p style="margin:0 0 10px;line-height:1.45;font-size:0.93em;">' + esc(cfg.subtitle || DEFAULTS.subtitle) + '</p>' +
      (cfg.goalAmountUah > 0 ? buildProgressHtml(cfg) : "") +
      rows +
      '<div class="yh-support-actions" style="margin-top:14px;">' +
      '<button type="button" class="secondary-btn" id="yhSupShareBtn">' + SVG.share + ' Допомогти без грошей (поділитися)</button>' +
      '<a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="mailto:family-radio@ua.fm?subject=YaHalyava%20%2F%20Yarovoy%20Studio">Написати студії ↗</a>' +
      '</div>' +
      '<div class="yh-support-note">Добровільна підтримка розвитку безкоштовного порталу YaHalyava та ініціатив допомоги Україні. Дякуємо, що ви з нами!</div>' +
      '</div></div>';

    el.hidden = false;
    var closeBtn = el.querySelector("#yhSupCloseBtn");
    if (closeBtn) closeBtn.onclick = closeSupportModal;
    el.querySelectorAll("[data-yh-copy]").forEach(function (b) {
      b.onclick = function () { copyText(b.getAttribute("data-yh-copy"), b.getAttribute("data-yh-lbl")); };
    });
    var shareBtn = el.querySelector("#yhSupShareBtn");
    if (shareBtn) {
      shareBtn.onclick = function () {
        var shareText = "YaHalyava — безкоштовні пробники, промокоди, YaTech і гумор: https://yahalyva.pp.ua/";
        if (navigator.share) {
          navigator.share({ title: "YaHalyava", text: shareText, url: "https://yahalyva.pp.ua/" }).catch(function () {});
        } else {
          copyText(shareText, "посилання на YaHalyava");
        }
      };
    }
  }

  function mountHeroBanner() {
    var old = document.getElementById("yhHeroBannerWrap");
    if (old) old.remove();
    if (!cfg.heroBannerEnabled) return;

    var searchBox = document.querySelector("#viewHome .search-box");
    if (!searchBox || !searchBox.parentNode) return;

    var wrap = document.createElement("div");
    wrap.id = "yhHeroBannerWrap";
    wrap.className = "yh-hero-wrap";
    wrap.innerHTML =
      '<div class="yh-hero-stage" role="region" aria-label="Інтерактивний банер YaHalyava">' +
      '<img class="yh-hero-img" src="assets/yh-hero-banner.jpg?v=1" alt="YaHalyava — світ халяви, знижок і гумору" loading="eager" />' +
      '<button type="button" class="yh-hotspot yh-hs-yatech" data-hs="yatech" aria-label="Відкрити YaTech — каталог техніки" title="YaTech — каталог техніки"><span class="yh-hotspot-label">YaTech</span></button>' +
      '<button type="button" class="yh-hotspot yh-hs-yagame" data-hs="yagame" aria-label="Відкрити YaGame — безкоштовна гра" title="YaGame — перепочинь!"><span class="yh-hotspot-label">YaGame</span></button>' +
      '<button type="button" class="yh-hotspot yh-hs-paypal" data-hs="support" aria-label="Підтримати проєкт PayPal" title="Підтримати проєкт / PayPal"><span class="yh-hotspot-label">Підтримати</span></button>' +
      '<button type="button" class="yh-hotspot yh-hs-center" data-hs="joke" aria-label="Жарт від єнота YaHalyava" title="Натисни на єнота!"></button>' +
      '<button type="button" class="yh-hotspot yh-hs-aid" data-hs="aid" aria-label="Відкрити YaDopoboga — гуманітарна допомога" title="YaDopoboga — допомога й новини"><span class="yh-hotspot-label">Допомога</span></button>' +
      '<button type="button" class="yh-hotspot yh-hs-yarprint" data-hs="yarprint" aria-label="Перейти на yarprint.pp.ua" title="YarPrint — yarprint.pp.ua"><span class="yh-hotspot-label">YarPrint ↗</span></button>' +
      '<button type="button" class="yh-hotspot yh-hs-studio" data-hs="studio" aria-label="Контакти Yarovoy Studio" title="Yarovoy Studio"><span class="yh-hotspot-label">Studio</span></button>' +
      '</div>' +
      '<div class="yh-hero-quickbar" aria-label="Швидкі кнопки банера">' +
      '<button type="button" class="yh-hq-btn is-yatech" data-hs="yatech">' + SVG.bolt + ' YaTech</button>' +
      '<button type="button" class="yh-hq-btn" data-hs="yagame">' + SVG.game + ' YaGame</button>' +
      '<button type="button" class="yh-hq-btn is-aid" data-hs="aid">' + SVG.heart + ' Допомога</button>' +
      '<button type="button" class="yh-hq-btn" data-hs="yarprint">' + SVG.print + ' YarPrint ↗</button>' +
      '<button type="button" class="yh-hq-btn" data-hs="studio">' + SVG.film + ' Studio</button>' +
      (cfg.enabled ? '<button type="button" class="yh-hq-btn is-support" data-hs="support">' + SVG.heart + ' Підтримати</button>' : '') +
      '</div>';

    searchBox.parentNode.insertBefore(wrap, searchBox.nextSibling);
    wrap.querySelectorAll("[data-hs]").forEach(function (btn) {
      btn.addEventListener("click", function () {
        var action = btn.getAttribute("data-hs");
        if (action === "yatech") clickNav("openYaTechHomeBtn", "yatech");
        else if (action === "yagame") clickNav("openYaGameHomeBtn", "yagame");
        else if (action === "aid") clickNav("openAidBtn", "aid");
        else if (action === "yarprint") openExternal("https://yarprint.pp.ua");
        else if (action === "studio") openSupportModal(true);
        else if (action === "support") openSupportModal(false);
        else if (action === "joke") {
          toast(RACCOON_JOKES[jokeIdx % RACCOON_JOKES.length]);
          jokeIdx++;
        }
      });
    });
  }

  function mountFeedCard() {
    var old = document.getElementById("yhSupportFeedCard");
    if (old) old.remove();
    if (!cfg.enabled || !cfg.feedCardEnabled) return;
    try {
      if (sessionStorage.getItem(DISMISS_KEY) === "1") return;
    } catch (e) {}

    var anchor = document.getElementById("homeAdPromoBanner");
    if (!anchor || !anchor.parentNode) return;

    var card = document.createElement("div");
    card.id = "yhSupportFeedCard";
    card.className = "yh-support-card";
    card.setAttribute("role", "region");
    card.setAttribute("aria-label", "Підтримати проєкт YaHalyava");
    card.innerHTML =
      '<div class="yh-support-card-top">' +
      '<div>' +
      '<span class="yh-support-badge">' + SVG.heart + ' Підтримка проєкту</span>' +
      '<h3>' + esc(cfg.title || DEFAULTS.title) + '</h3>' +
      '<p>' + esc(cfg.subtitle || DEFAULTS.subtitle) + '</p>' +
      '</div>' +
      '<button type="button" class="yh-support-dismiss" id="yhFeedSupClose" aria-label="Сховати">✕</button>' +
      '</div>' +
      (cfg.goalAmountUah > 0 ? buildProgressHtml(cfg) : "") +
      '<div class="yh-support-actions">' +
      '<button type="button" class="primary-btn" id="yhFeedSupOpenBtn">' + SVG.heart + ' Підтримати проєкт →</button>' +
      (cfg.paypalEmail ? '<button type="button" class="secondary-btn" id="yhFeedSupCopyBtn">' + SVG.copy + ' ' + esc(cfg.paypalEmail) + '</button>' : '') +
      '</div>';

    anchor.parentNode.insertBefore(card, anchor.nextSibling);
    var closeBtn = card.querySelector("#yhFeedSupClose");
    if (closeBtn) {
      closeBtn.onclick = function () {
        try { sessionStorage.setItem(DISMISS_KEY, "1"); } catch (e) {}
        card.remove();
      };
    }
    var openBtn = card.querySelector("#yhFeedSupOpenBtn");
    if (openBtn) openBtn.onclick = function () { openSupportModal(false); };
    var copyBtn = card.querySelector("#yhFeedSupCopyBtn");
    if (copyBtn) copyBtn.onclick = function () { copyText(cfg.paypalEmail, "PayPal"); };
  }

  function mountRailButton() {
    if (document.getElementById("railSupportBtn")) return;
    var nav = document.querySelector(".rail-nav");
    if (!nav) return;
    var btn = document.createElement("button");
    btn.type = "button";
    btn.id = "railSupportBtn";
    btn.className = "rail-btn focusable yh-rail-support";
    btn.setAttribute("aria-label", "Підтримати проєкт YaHalyava");
    btn.innerHTML =
      '<span class="nav-ico" aria-hidden="true">' +
      '<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor"><path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/></svg>' +
      '</span><span class="nav-lbl">Підтримка</span>';
    btn.onclick = function () { openSupportModal(false); };
    var adminBtn = document.getElementById("railAdminBtn");
    if (adminBtn && adminBtn.parentNode === nav) nav.insertBefore(btn, adminBtn);
    else nav.appendChild(btn);
  }

  function rerenderAll() {
    mountHeroBanner();
    mountFeedCard();
    var rBtn = document.getElementById("railSupportBtn");
    if (rBtn) rBtn.hidden = !cfg.enabled;
  }

  async function saveConfigAdmin(nextObj) {
    var cu = CU();
    var token = cu && cu.getValidIdToken ? await cu.getValidIdToken() : "";
    if (!token) throw new Error("AUTH_REQUIRED: Увійдіть через Google waveyaro@gmail.com у вкладці «Користувачі».");
    var nowMs = Date.now();
    var payload = {
      enabled: !!nextObj.enabled,
      heroBannerEnabled: !!nextObj.heroBannerEnabled,
      feedCardEnabled: !!nextObj.feedCardEnabled,
      title: String(nextObj.title || DEFAULTS.title).trim().slice(0, 140),
      subtitle: String(nextObj.subtitle || "").trim().slice(0, 600),
      goalLabel: String(nextObj.goalLabel || "").trim().slice(0, 180),
      goalAmountUah: Math.max(0, Number(nextObj.goalAmountUah) || 0),
      raisedAmountUah: Math.max(0, Number(nextObj.raisedAmountUah) || 0),
      currencyLabel: String(nextObj.currencyLabel || "₴").trim().slice(0, 12) || "₴",
      paypalEmail: String(nextObj.paypalEmail || "").trim().slice(0, 160),
      paypalUrl: String(nextObj.paypalUrl || "").trim().slice(0, 400),
      monobankUrl: String(nextObj.monobankUrl || "").trim().slice(0, 400),
      cardNumber: String(nextObj.cardNumber || "").trim().slice(0, 64),
      cardHolder: String(nextObj.cardHolder || "").trim().slice(0, 120),
      cryptoLabel: String(nextObj.cryptoLabel || "USDT TRC20").trim().slice(0, 60),
      cryptoAddress: String(nextObj.cryptoAddress || "").trim().slice(0, 160),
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
    try { sessionStorage.removeItem(DISMISS_KEY); } catch (e) {}
    rerenderAll();
    return cfg;
  }

  function renderAdminSupport(container) {
    var cu = CU();
    if (!cu || !cu.isAdminSignedIn()) {
      container.innerHTML =
        '<div class="info-note" style="padding:14px;">' +
        '<strong>Підтримка проєкту та збір коштів</strong>' +
        '<p style="margin:6px 0 0;font-size:0.9em;opacity:0.85;">Увійдіть через Google <b>waveyaro@gmail.com</b> у вкладці <b>Користувачі</b>, щоб редагувати банер, ціль збору, PayPal, Монобанку, картку та криптогаманець.</p>' +
        '</div>';
      return;
    }

    container.innerHTML =
      '<div class="admin-row-card is-column" style="padding:12px;">' +
      '<div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;margin-bottom:8px;">' +
      '<strong>Банер та збір коштів «Підтримати проєкт»</strong>' +
      '<button type="button" class="secondary-btn" id="supAdmPreviewBtn">Відкрити вікно</button>' +
      '</div>' +
      '<div id="supAdmErr" class="empty-inline-hint" style="display:none;border-color:rgba(255,87,34,0.6);margin-bottom:8px;"></div>' +
      '<div id="supAdmProgPreview">' + buildProgressHtml(cfg) + '</div>' +
      '<div style="display:flex;flex-wrap:wrap;gap:12px;margin:8px 0;">' +
      '<label style="font-weight:700;"><input type="checkbox" id="supAdmEnabled" ' + (cfg.enabled ? "checked" : "") + ' /> Блок підтримки увімкнено</label>' +
      '<label style="font-weight:700;"><input type="checkbox" id="supAdmHero" ' + (cfg.heroBannerEnabled ? "checked" : "") + ' /> Банер під пошуком</label>' +
      '<label style="font-weight:700;"><input type="checkbox" id="supAdmFeed" ' + (cfg.feedCardEnabled ? "checked" : "") + ' /> Картка у стрічці</label>' +
      '</div>' +
      '<div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:8px;">' +
      '<label style="font-size:0.84em;">Заголовок<input type="text" id="supAdmTitle" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.title) + '" /></label>' +
      '<label style="font-size:0.84em;">Підпис цілі<input type="text" id="supAdmGoalLbl" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.goalLabel) + '" /></label>' +
      '</div>' +
      '<label style="display:block;font-size:0.84em;margin-top:8px;">Текст із гумором<textarea id="supAdmSub" class="admin-inline-input" style="width:100%;min-height:66px;margin-top:3px;">' + esc(cfg.subtitle) + '</textarea></label>' +
      '<div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(140px,1fr));gap:8px;margin-top:8px;">' +
      '<label style="font-size:0.84em;">Ціль (₴)<input type="number" min="0" id="supAdmGoal" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.goalAmountUah) + '" /></label>' +
      '<label style="font-size:0.84em;">Зібрано (₴)<input type="number" min="0" id="supAdmRaised" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.raisedAmountUah) + '" /></label>' +
      '<label style="font-size:0.84em;">Валюта<input type="text" id="supAdmCur" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.currencyLabel || "₴") + '" /></label>' +
      '</div>' +
      '<div style="display:flex;flex-wrap:wrap;gap:6px;margin-top:8px;">' +
      '<button type="button" class="secondary-btn" id="supAdd500">+500 ₴</button>' +
      '<button type="button" class="secondary-btn" id="supAdd1000">+1000 ₴</button>' +
      '<button type="button" class="secondary-btn" id="supResetRaised">Скинути суму</button>' +
      '</div>' +
      '<div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(210px,1fr));gap:8px;margin-top:10px;">' +
      '<label style="font-size:0.84em;">PayPal email<input type="email" id="supAdmPaypal" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.paypalEmail) + '" /></label>' +
      '<label style="font-size:0.84em;">PayPal.Me / посилання (https://)<input type="url" id="supAdmPaypalUrl" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.paypalUrl) + '" placeholder="https://www.paypal.me/..." /></label>' +
      '<label style="font-size:0.84em;">Монобанка / збір (https://)<input type="url" id="supAdmMono" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.monobankUrl) + '" placeholder="https://send.monobank.ua/jar/..." /></label>' +
      '<label style="font-size:0.84em;">Номер картки (опційно)<input type="text" id="supAdmCard" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.cardNumber) + '" placeholder="4441 ..." /></label>' +
      '<label style="font-size:0.84em;">Отримувач / банк<input type="text" id="supAdmHolder" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.cardHolder) + '" /></label>' +
      '<label style="font-size:0.84em;">Крипто мережа<input type="text" id="supAdmCryptoLbl" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.cryptoLabel) + '" placeholder="USDT TRC20" /></label>' +
      '<label style="font-size:0.84em;grid-column:1 / -1;">Криптогаманець (опційно)<input type="text" id="supAdmCryptoAddr" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.cryptoAddress) + '" /></label>' +
      '</div>' +
      '<div style="display:flex;justify-content:flex-end;margin-top:12px;">' +
      '<button type="button" class="primary-btn" id="supAdmSaveBtn">Зберегти підтримку проєкту</button>' +
      '</div></div>';

    var gEl = container.querySelector("#supAdmGoal");
    var rEl = container.querySelector("#supAdmRaised");
    var lEl = container.querySelector("#supAdmGoalLbl");
    var cEl = container.querySelector("#supAdmCur");
    var prev = container.querySelector("#supAdmProgPreview");
    function updatePrev() {
      prev.innerHTML = buildProgressHtml({
        goalLabel: lEl.value,
        goalAmountUah: Number(gEl.value) || 0,
        raisedAmountUah: Number(rEl.value) || 0,
        currencyLabel: cEl.value || "₴"
      });
    }
    [gEl, rEl, lEl, cEl].forEach(function (inp) { inp.addEventListener("input", updatePrev); });
    container.querySelector("#supAdd500").onclick = function () { rEl.value = String((Number(rEl.value) || 0) + 500); updatePrev(); };
    container.querySelector("#supAdd1000").onclick = function () { rEl.value = String((Number(rEl.value) || 0) + 1000); updatePrev(); };
    container.querySelector("#supResetRaised").onclick = function () { rEl.value = "0"; updatePrev(); };
    container.querySelector("#supAdmPreviewBtn").onclick = function () { openSupportModal(false); };

    var saveBtn = container.querySelector("#supAdmSaveBtn");
    var errBox = container.querySelector("#supAdmErr");
    saveBtn.onclick = async function () {
      errBox.style.display = "none";
      saveBtn.disabled = true;
      saveBtn.textContent = "Збереження...";
      try {
        await saveConfigAdmin({
          enabled: container.querySelector("#supAdmEnabled").checked,
          heroBannerEnabled: container.querySelector("#supAdmHero").checked,
          feedCardEnabled: container.querySelector("#supAdmFeed").checked,
          title: container.querySelector("#supAdmTitle").value,
          subtitle: container.querySelector("#supAdmSub").value,
          goalLabel: lEl.value,
          goalAmountUah: gEl.value,
          raisedAmountUah: rEl.value,
          currencyLabel: cEl.value,
          paypalEmail: container.querySelector("#supAdmPaypal").value,
          paypalUrl: container.querySelector("#supAdmPaypalUrl").value,
          monobankUrl: container.querySelector("#supAdmMono").value,
          cardNumber: container.querySelector("#supAdmCard").value,
          cardHolder: container.querySelector("#supAdmHolder").value,
          cryptoLabel: container.querySelector("#supAdmCryptoLbl").value,
          cryptoAddress: container.querySelector("#supAdmCryptoAddr").value
        });
        toast("Налаштування підтримки збережено та оновлено!");
      } catch (e) {
        errBox.textContent = "Помилка збереження: " + (e && e.message ? e.message : String(e));
        errBox.style.display = "block";
      } finally {
        saveBtn.disabled = false;
        saveBtn.textContent = "Зберегти підтримку проєкту";
      }
    };
  }

  window.YaHalyavaSupport = {
    openModal: openSupportModal,
    closeModal: closeSupportModal,
    getConfig: function () { return Object.assign({}, cfg); },
    refresh: function () { loadConfig().then(rerenderAll); }
  };

  window.YaHalyavaAdminSupport = {
    render: renderAdminSupport
  };

  function boot() {
    mountRailButton();
    rerenderAll();
    loadConfig().then(rerenderAll);
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", boot);
  } else {
    boot();
  }
})();
