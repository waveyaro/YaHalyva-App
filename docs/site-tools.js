/* YaHalyava Site Tools — Zero-account PWA, Error Monitor, Support Panel, Share, .ics & IndexNow (Chrome 109 / Win7 safe) */
(function () {
  var SITE_URL = "https://yahalyva.pp.ua/";
  var SUPPORT_EMAIL = "waveyaro@gmail.com";
  var INDEXNOW_KEY = "4ea700d3bf08e095514a8629d815a7d8";
  var ERR_KEY = "yahalyava_site_errors";
  var PWA_DISMISS_KEY = "yahalyava_pwa_dismissed";
  var MAX_ERRORS = 30;
  var deferredInstallPrompt = null;

  function getLang() {
    var l = "";
    try { l = String(document.documentElement.lang || "").toLowerCase(); } catch (e) {}
    if (!l) {
      try { l = String(localStorage.getItem("yahalyava_lang") || "").toLowerCase(); } catch (e) {}
    }
    if (l.indexOf("de") === 0) return "de";
    if (l.indexOf("en") === 0) return "en";
    if (l.indexOf("ru") === 0) return "ru";
    return "uk";
  }

  function tr(uk, de, en, ru) {
    var l = getLang();
    if (l === "de") return de || en || uk;
    if (l === "en") return en || uk;
    if (l === "ru") return ru || uk;
    return uk;
  }

  var INDEXNOW_URLS = [
    "https://yahalyva.pp.ua/",
    "https://yahalyva.pp.ua/about.html",
    "https://yahalyva.pp.ua/guides/index.html",
    "https://yahalyva.pp.ua/guides/bezkoshtovni-probnyky-ukraina.html",
    "https://yahalyva.pp.ua/guides/promokody-ta-keshbek.html",
    "https://yahalyva.pp.ua/guides/rozigrashi-bez-shahrayiv.html",
    "https://yahalyva.pp.ua/guides/ekonomiia-do-zarplaty.html",
    "https://yahalyva.pp.ua/guides/invertor-ta-akumuliator.html",
    "https://yahalyva.pp.ua/guides/soniachna-stantsiia-doma.html",
    "https://yahalyva.pp.ua/guides/rezervne-osvitlennia-ta-internet.html",
    "https://yahalyva.pp.ua/guides/perevirka-bu-tehniky.html",
    "https://yahalyva.pp.ua/guides/videonagliad-dlia-domu.html",
    "https://yahalyva.pp.ua/guides/faq.html"
  ];

  /* ── 1. Built-in Error Monitor (feeds existing Clarity + Admin Diagnostics) ── */
  function readErrors() {
    try {
      var raw = JSON.parse(localStorage.getItem(ERR_KEY) || "[]");
      return Array.isArray(raw) ? raw : [];
    } catch (e) {
      return [];
    }
  }

  function recordError(kind, message, source) {
    try {
      var msg = String(message || "Unknown error").slice(0, 220);
      var src = String(source || "").slice(0, 140);
      var list = readErrors();
      list.unshift({
        t: Date.now(),
        k: String(kind || "error").slice(0, 24),
        m: msg,
        s: src
      });
      if (list.length > MAX_ERRORS) list.length = MAX_ERRORS;
      localStorage.setItem(ERR_KEY, JSON.stringify(list));
      if (typeof window.clarity === "function") {
        window.clarity("event", "site_error_" + String(kind || "js").replace(/[^a-z0-9_]/gi, ""));
      }
    } catch (e) {}
  }

  function clearErrors() {
    try { localStorage.removeItem(ERR_KEY); } catch (e) {}
  }

  window.addEventListener("error", function (ev) {
    if (!ev) return;
    if (ev.target && ev.target !== window && ev.target.tagName) {
      var tag = String(ev.target.tagName).toLowerCase();
      if (tag === "script") {
        recordError("script", "Failed to load script", ev.target.src || "");
      }
      return;
    }
    recordError("js", ev.message || "Script error", (ev.filename || "") + (ev.lineno ? ":" + ev.lineno : ""));
  }, true);

  window.addEventListener("unhandledrejection", function (ev) {
    var reason = ev && ev.reason ? (ev.reason.message || String(ev.reason)) : "Unhandled rejection";
    recordError("promise", reason, "");
  });

  /* ── 2. PWA Service Worker & Install Prompt ── */
  function isStandalone() {
    try {
      return (window.matchMedia && window.matchMedia("(display-mode: standalone)").matches) ||
        window.navigator.standalone === true;
    } catch (e) {
      return false;
    }
  }

  function registerSW() {
    if (!("serviceWorker" in navigator)) return;
    var proto = window.location.protocol;
    var host = window.location.hostname;
    if (proto !== "https:" && host !== "localhost" && host !== "127.0.0.1") return;
    window.addEventListener("load", function () {
      navigator.serviceWorker.register("./sw.js").catch(function (err) {
        recordError("sw", err && err.message ? err.message : "SW register failed", "sw.js");
      });
    });
  }

  function removePwaBar() {
    var el = document.getElementById("yhPwaBar");
    if (el && el.parentNode) el.parentNode.removeChild(el);
  }

  function showPwaBar() {
    if (!deferredInstallPrompt || isStandalone()) return;
    try {
      if (localStorage.getItem(PWA_DISMISS_KEY) === "1") return;
    } catch (e) {}
    if (!document.body || document.getElementById("yhPwaBar")) return;

    var bar = document.createElement("div");
    bar.id = "yhPwaBar";
    bar.className = "yh-pwa-bar";
    bar.setAttribute("role", "region");
    bar.setAttribute("aria-label", tr("Встановити YaHalyava", "YaHalyava installieren", "Install YaHalyava", "Установить YaHalyava"));
    bar.innerHTML =
      '<span class="yh-pwa-text"><strong>📲 ' + tr("Встановити YaHalyava", "YaHalyava installieren", "Install YaHalyava", "Установить YaHalyava") + '</strong><small>' + tr("Швидкий доступ з екрана та офлайн-гайди", "Schnellzugriff & Offline-Guides", "Quick home-screen access & offline guides", "Быстрый доступ с экрана и офлайн-гайды") + '</small></span>' +
      '<div class="yh-pwa-actions">' +
      '<button type="button" class="primary-btn" id="yhPwaInstallBtn">' + tr("Встановити", "Installieren", "Install", "Установить") + '</button>' +
      '<button type="button" class="yh-pwa-close" id="yhPwaDismissBtn" aria-label="' + tr("Сховати", "Ausblenden", "Hide", "Скрыть") + '">✕</button>' +
      '</div>';
    document.body.appendChild(bar);

    document.getElementById("yhPwaInstallBtn").onclick = function () {
      promptInstall();
    };
    document.getElementById("yhPwaDismissBtn").onclick = function () {
      try { localStorage.setItem(PWA_DISMISS_KEY, "1"); } catch (e) {}
      removePwaBar();
    };
  }

  function promptInstall() {
    if (!deferredInstallPrompt) return Promise.resolve(false);
    var ev = deferredInstallPrompt;
    deferredInstallPrompt = null;
    removePwaBar();
    return ev.prompt().then(function () {
      return ev.userChoice ? ev.userChoice : { outcome: "dismissed" };
    }).then(function (choice) {
      if (choice && choice.outcome === "accepted" && typeof window.clarity === "function") {
        window.clarity("event", "pwa_installed");
      }
      return Boolean(choice && choice.outcome === "accepted");
    }).catch(function () {
      return false;
    });
  }

  window.addEventListener("beforeinstallprompt", function (e) {
    e.preventDefault();
    deferredInstallPrompt = e;
    showPwaBar();
  });

  window.addEventListener("appinstalled", function () {
    deferredInstallPrompt = null;
    removePwaBar();
  });

  /* ── 3. Native Share Helper ── */
  function fallbackCopy(text) {
    try {
      var ta = document.createElement("textarea");
      ta.value = text;
      ta.style.position = "fixed";
      ta.style.left = "-9999px";
      document.body.appendChild(ta);
      ta.focus();
      ta.select();
      document.execCommand("copy");
      document.body.removeChild(ta);
      return true;
    } catch (e) {
      return false;
    }
  }

  function showMiniToast(msg) {
    var toast = document.getElementById("toastBanner");
    if (!toast) return;
    toast.textContent = msg;
    toast.hidden = false;
    clearTimeout(toast._yhT);
    toast._yhT = setTimeout(function () { toast.hidden = true; }, 2600);
  }

  function shareItem(opts) {
    var title = (opts && opts.title) ? String(opts.title) : "YaHalyava";
    var text = (opts && opts.text) ? String(opts.text) : tr("Акції, пробники та промокоди на YaHalyava", "Gratisproben & Gutscheine auf YaHalyava", "Deals, free samples & promo codes on YaHalyava", "Акции, пробники и промокоды на YaHalyava");
    var url = (opts && opts.url) ? String(opts.url) : SITE_URL;
    if (navigator.share && typeof navigator.share === "function") {
      navigator.share({ title: title, text: text, url: url }).catch(function () {});
      return;
    }
    var payload = text + "\n" + url;
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(payload).then(function () {
        showMiniToast(tr("Посилання скопійовано для відправки!", "Link zum Teilen kopiert!", "Link copied to share!", "Ссылка скопирована для отправки!"));
      }).catch(function () {
        fallbackCopy(payload);
        showMiniToast(tr("Посилання скопійовано!", "Link kopiert!", "Link copied!", "Ссылка скопирована!"));
      });
    } else {
      fallbackCopy(payload);
      showMiniToast(tr("Посилання скопійовано!", "Link kopiert!", "Link copied!", "Ссылка скопирована!"));
    }
  }

  /* ── 4. Calendar .ics Reminder Export (for Giveaways) ── */
  function icsEscape(s) {
    return String(s || "").replace(/\\/g, "\\\\").replace(/;/g, "\\;").replace(/,/g, "\\,").replace(/\r?\n/g, "\\n");
  }

  function fmtIcsDate(d) {
    function p(n) { return n < 10 ? "0" + n : String(n); }
    return d.getUTCFullYear() + p(d.getUTCMonth() + 1) + p(d.getUTCDate()) + "T" +
      p(d.getUTCHours()) + p(d.getUTCMinutes()) + "00Z";
  }

  function downloadGiveawayIcs(gw) {
    if (!gw) return;
    var start = new Date(Date.now() + 24 * 60 * 60 * 1000);
    start.setMinutes(0, 0, 0);
    var end = new Date(start.getTime() + 30 * 60 * 1000);
    var now = new Date();
    var lines = [
      "BEGIN:VCALENDAR",
      "VERSION:2.0",
      "PRODID:-//YaHalyava//Giveaway Reminder//UK",
      "CALSCALE:GREGORIAN",
      "BEGIN:VEVENT",
      "UID:yh-" + Date.now() + "@yahalyva.pp.ua",
      "DTSTAMP:" + fmtIcsDate(now),
      "DTSTART:" + fmtIcsDate(start),
      "DTEND:" + fmtIcsDate(end),
      "SUMMARY:" + icsEscape("YaHalyava: " + (gw.title || tr("Розіграш", "Gewinnspiel", "Giveaway", "Розыгрыш"))),
      "DESCRIPTION:" + icsEscape((gw.prizeDescription || tr("Перевірте підсумки розіграшу", "Gewinnspiel-Ergebnisse prüfen", "Check giveaway results", "Проверьте итоги розыгрыша")) + " — " + SITE_URL),
      "URL:" + SITE_URL,
      "END:VEVENT",
      "END:VCALENDAR"
    ];
    var blob = new Blob([lines.join("\r\n")], { type: "text/calendar;charset=utf-8" });
    var url = URL.createObjectURL(blob);
    var a = document.createElement("a");
    a.href = url;
    a.download = "yahalyava-giveaway.ics";
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    setTimeout(function () { URL.revokeObjectURL(url); }, 1000);
    showMiniToast(tr("Файл нагадування .ics збережено!", "Kalender-Erinnerung (.ics) gespeichert!", "Calendar reminder (.ics) saved!", "Файл напоминания .ics сохранён!"));
  }

  /* ── 5. Browser Notification Opt-in Reminder ── */
  function requestReminderPermission() {
    if (!("Notification" in window)) {
      showMiniToast(tr("Цей браузер не підтримує сповіщення — підпишіться на RSS або Telegram.", "Dieser Browser unterstützt keine Benachrichtigungen — nutzen Sie RSS oder Telegram.", "This browser does not support notifications — try RSS or Telegram.", "Этот браузер не поддерживает уведомления — подпишитесь на RSS или Telegram."));
      return Promise.resolve("unsupported");
    }
    if (Notification.permission === "granted") {
      try {
        new Notification("YaHalyava", { body: tr("Сповіщення вже увімкнені! Заглядайте за свіжими акціями.", "Benachrichtigungen sind bereits aktiv!", "Notifications are already enabled! Check back for fresh deals.", "Уведомления уже включены! Заглядывайте за свежими акциями."), icon: "./icon.svg" });
      } catch (e) {}
      showMiniToast(tr("Сповіщення браузера вже увімкнені!", "Browser-Benachrichtigungen sind bereits aktiv!", "Browser notifications are already enabled!", "Уведомления браузера уже включены!"));
      return Promise.resolve("granted");
    }
    if (Notification.permission === "denied") {
      showMiniToast(tr("Сповіщення вимкнені в налаштуваннях браузера.", "Benachrichtigungen sind im Browser blockiert.", "Notifications are blocked in browser settings.", "Уведомления отключены в настройках браузера."));
      return Promise.resolve("denied");
    }
    return Notification.requestPermission().then(function (perm) {
      if (perm === "granted") {
        showMiniToast(tr("Сповіщення увімкнені! Дякуємо.", "Benachrichtigungen aktiviert! Danke.", "Notifications enabled! Thank you.", "Уведомления включены! Спасибо."));
      } else {
        showMiniToast(tr("Можна завжди користуватися RSS або Telegram.", "Sie können jederzeit RSS oder Telegram nutzen.", "You can always use RSS or Telegram.", "Можно всегда пользоваться RSS или Telegram."));
      }
      return perm;
    }).catch(function () {
      return "denied";
    });
  }

  /* ── 6. IndexNow Helper (reuses existing key file 4ea700d3bf08e095514a8629d815a7d8.txt) ── */
  function buildIndexNowPayload() {
    return {
      host: "yahalyva.pp.ua",
      key: INDEXNOW_KEY,
      keyLocation: "https://yahalyva.pp.ua/" + INDEXNOW_KEY + ".txt",
      urlList: INDEXNOW_URLS.slice()
    };
  }

  function submitIndexNow() {
    var payload = buildIndexNowPayload();
    return fetch("https://api.indexnow.org/indexnow", {
      method: "POST",
      headers: { "Content-Type": "application/json; charset=utf-8" },
      body: JSON.stringify(payload)
    }).then(function (res) {
      return { ok: res.ok || res.status === 202, status: res.status };
    }).catch(function () {
      return { ok: false, status: 0 };
    });
  }

  /* ── 7. Compact Zero-Account Support FAB & Panel ── */
  function getTelegramUrl() {
    try {
      var st = window.YaHalyavaStore;
      if (!st || typeof st.getSocialChannels !== "function") return "";
      var list = st.getSocialChannels() || [];
      for (var i = 0; i < list.length; i++) {
        var s = list[i];
        var u = String(s.url || "").trim();
        if (String(s.platformKey || "").toUpperCase() === "TELEGRAM" && /^https:\/\/t\.me\/.+/i.test(u) && u !== "https://t.me/") {
          return u;
        }
      }
    } catch (e) {}
    return "";
  }

  function openSupportModal() {
    var menuApi = window.YaHalyavaMenu;
    if (!menuApi || typeof menuApi.openModal !== "function") {
      window.location.href = "mailto:" + SUPPORT_EMAIL;
      return;
    }
    menuApi.openModal(tr("Підтримка YaHalyava", "YaHalyava Support", "YaHalyava Support", "Поддержка YaHalyava"), function (body, close) {
      var tg = getTelegramUrl();
      var canInst = Boolean(deferredInstallPrompt && !isStandalone());
      body.innerHTML =
        '<div class="stack-sm">' +
        '<p style="margin:0;font-size:0.9em;color:var(--text-muted);line-height:1.45;">' + tr("Швидкі способи зв'язатися з командою без зайвих реєстрацій і сторонніх чатів:", "Schneller Kontakt zum Team ohne zusätzliche Registrierung:", "Quick ways to reach the team without extra sign-ups:", "Быстрые способы связаться с командой без лишних регистраций:") + '</p>' +
        '<button type="button" class="primary-btn" id="supFeedbackBtn" style="width:100%;justify-content:center;">✉ ' + tr("Написати через форму на сайті", "Nachricht über Website-Formular", "Send message via website form", "Написать через форму на сайте") + '</button>' +
        '<a class="secondary-btn" style="text-decoration:none;justify-content:center;" href="mailto:' + SUPPORT_EMAIL + '?subject=YaHalyava%20Support">✉ ' + tr("Прямий Email: ", "Direkte E-Mail: ", "Direct Email: ", "Прямой Email: ") + SUPPORT_EMAIL + '</a>' +
        (tg ? '<a class="secondary-btn" style="text-decoration:none;justify-content:center;" href="' + tg.replace(/"/g, "&quot;") + '" target="_blank" rel="noopener noreferrer">↗ Telegram YaHalyava</a>' : "") +
        '<a class="secondary-btn" style="text-decoration:none;justify-content:center;" href="guides/faq.html">? ' + tr("Часті запитання (FAQ)", "Häufige Fragen (FAQ)", "FAQ", "Частые вопросы (FAQ)") + '</a>' +
        '<a class="secondary-btn" style="text-decoration:none;justify-content:center;" href="rss.xml" target="_blank" rel="noopener noreferrer">⚡ ' + tr("Підписатися через RSS", "Per RSS abonnieren", "Subscribe via RSS", "Подписаться через RSS") + '</a>' +
        '<a class="secondary-btn" style="text-decoration:none;justify-content:center;" href="https://github.com/waveyaro/YaHalyva-App/releases/latest/download/YaHalyava.apk" target="_blank" rel="noopener noreferrer">&#128737; ' + tr("Android APK (повний захист екрана)", "Android APK (voller Bildschirmschutz)", "Android APK (full screen protection)", "Android APK (полная защита экрана)") + '</a>' +
        (canInst ? '<button type="button" class="secondary-btn" id="supInstallBtn" style="width:100%;justify-content:center;">📲 ' + tr("Встановити сайт на екран", "Website installieren", "Install app on home screen", "Установить сайт на экран") + '</button>' : "") +
        '<p style="margin:2px 0 0;font-size:0.78em;color:var(--text-muted);line-height:1.4;text-align:center;">' + tr("У браузері працює водяний знак і розмиття при втраті фокусу. Повне блокування скріншотів і відео доступне в Android-додатку.", "Im Browser sind Wasserzeichen & Unschärfe aktiv. Vollständiger Screenshot-Schutz funktioniert in der Android-App.", "Browsers use watermark & blur shield. Full OS screenshot/video blocking is active in the Android app.", "В браузере работают водяной знак и размытие при потере фокуса. Полная блокировка скриншотов и видео доступна в Android-приложении.") + '</p>' +
        '</div>' +
        '<div class="modal-actions"><button class="secondary-btn" type="button" data-close-m="1">' + tr("Закрити", "Schließen", "Close", "Закрыть") + '</button></div>';

      body.querySelector("[data-close-m]").onclick = close;
      body.querySelector("#supFeedbackBtn").onclick = function () {
        close();
        var btn = document.getElementById("homeFeedbackBtn");
        if (btn) btn.click();
      };
      var instBtn = body.querySelector("#supInstallBtn");
      if (instBtn) {
        instBtn.onclick = function () {
          close();
          promptInstall();
        };
      }
    });
  }

  function refreshLang() {
    var fab = document.getElementById("yhSupportFab");
    if (fab) {
      var lbl = tr("Підтримка та допомога", "Support & Hilfe", "Support & Help", "Поддержка и помощь");
      fab.setAttribute("aria-label", lbl);
      fab.title = lbl;
    }
    var bar = document.getElementById("yhPwaBar");
    if (bar && bar.parentNode) {
      bar.parentNode.removeChild(bar);
      showPwaBar();
    }
  }

  function mountSupportFab() {
    if (!document.body || document.getElementById("yhSupportFab")) return;
    var btn = document.createElement("button");
    btn.id = "yhSupportFab";
    btn.type = "button";
    btn.className = "yh-support-fab focusable";
    var lbl = tr("Підтримка та допомога", "Support & Hilfe", "Support & Help", "Поддержка и помощь");
    btn.setAttribute("aria-label", lbl);
    btn.title = lbl;
    btn.textContent = "?";
    btn.onclick = openSupportModal;
    document.body.appendChild(btn);
  }

  registerSW();
  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", mountSupportFab);
  } else {
    mountSupportFab();
  }

  window.YaHalyavaMonitor = {
    getErrors: readErrors,
    clearErrors: clearErrors,
    recordError: recordError,
    getHealthUrl: function () { return "./health.json"; }
  };

  window.YaHalyavaPWA = {
    canInstall: function () { return Boolean(deferredInstallPrompt && !isStandalone()); },
    isStandalone: isStandalone,
    promptInstall: promptInstall
  };

  window.YaHalyavaTools = {
    shareItem: shareItem,
    downloadGiveawayIcs: downloadGiveawayIcs,
    requestReminderPermission: requestReminderPermission,
    buildIndexNowPayload: buildIndexNowPayload,
    submitIndexNow: submitIndexNow,
    openSupportModal: openSupportModal,
    refreshLang: refreshLang
  };
})();
