/* YaHalyava Content Guard — ES5 / Windows 7 Chrome 109 / Firefox ESR 115 compatible */
(function () {
  var SITE_URL = "https://yahalyva.pp.ua/";
  var ADMIN_KEY = "yahalyava_admin_unlocked";
  var COPY_STAMP = "\n\n— Ctrl+C тут у відпустці! Оригінал і всі акції живуть на " + SITE_URL + " (YaHalyava)";

  var COPY_QUIPS = [
    "Ой! Ctrl+C пішов за кавою. А промокод бери кнопкою — yahalyva.pp.ua",
    "Хитрун! Текст охороняється, але промокоди копіюються кнопкою.",
    "Копіпаста заблокована — залишилось тільки посилання " + SITE_URL
  ];
  var SHOT_QUIPS = [
    "Клац! Принтскрін спіймано — водяний знак yahalyva.pp.ua уже в кадрі!",
    "Навіть якщо сфотографувати чи показати ШІ — yahalyva.pp.ua все одно видно."
  ];
  var CTX_QUIPS = [
    "Права кнопка тут відпочиває. Адміну можна все, гостям — лише кнопка промокоду!",
    "Тс-с! Секретів тут немає, але копіювати даємо тільки через кнопку промокоду."
  ];

  var allowPromoWrite = false;
  var toastTimer = null;
  var blurTimer = null;
  var quipIdx = 0;

  function isAdmin() {
    try {
      return sessionStorage.getItem(ADMIN_KEY) === "1";
    } catch (e) {
      return false;
    }
  }

  function isEditable(el) {
    if (!el) return false;
    var node = el.nodeType === 3 ? el.parentNode : el;
    while (node && node !== document) {
      var tag = (node.tagName || "").toUpperCase();
      if (tag === "INPUT" || tag === "TEXTAREA" || tag === "SELECT") return true;
      if (node.getAttribute && node.getAttribute("contenteditable") === "true") return true;
      if (node.className && typeof node.className === "string" && node.className.indexOf("yh-allow-select") !== -1) {
        return true;
      }
      node = node.parentNode;
    }
    return false;
  }

  function ensureOverlays() {
    if (!document.body) return;
    if (!document.getElementById("yhWatermarkLayer")) {
      var wm = document.createElement("div");
      wm.id = "yhWatermarkLayer";
      wm.className = "yh-watermark-layer";
      wm.setAttribute("aria-hidden", "true");
      var grid = document.createElement("div");
      grid.className = "yh-wm-badges";
      for (var i = 0; i < 12; i++) {
        if (i % 2 === 0) {
          var badge = document.createElement("img");
          var p = (window.location && window.location.pathname) ? window.location.pathname : "";
          badge.src = p.indexOf("/guides/") !== -1
            ? "../assets/yahalyava-badge-wm.png"
            : "assets/yahalyava-badge-wm.png";
          badge.alt = "";
          badge.setAttribute("aria-hidden", "true");
          grid.appendChild(badge);
        } else {
          grid.appendChild(document.createElement("span"));
        }
      }
      wm.appendChild(grid);
      document.body.appendChild(wm);
    }
    if (!document.getElementById("yhPrintBanner")) {
      var pb = document.createElement("div");
      pb.id = "yhPrintBanner";
      pb.className = "yh-print-banner";
      pb.textContent = "Джерело матеріалу: " + SITE_URL + " (YaHalyava — копіювання без посилання заборонено)";
      document.body.insertBefore(pb, document.body.firstChild);
    }
    if (!document.getElementById("yhBlurShield")) {
      var shield = document.createElement("div");
      shield.id = "yhBlurShield";
      shield.className = "yh-blur-shield";
      shield.setAttribute("aria-hidden", "true");
      shield.innerHTML =
        '<div class="yh-blur-shield-card">' +
        '<div class="yh-blur-shield-ico">&#128737;</div>' +
        '<div class="yh-blur-shield-title">YaHalyava • Контент захищено</div>' +
        '<div class="yh-blur-shield-sub">yahalyva.pp.ua</div>' +
        '</div>';
      document.body.appendChild(shield);
    }
    if (!document.getElementById("yhGuardToast")) {
      var toast = document.createElement("div");
      toast.id = "yhGuardToast";
      toast.className = "yh-guard-toast";
      toast.setAttribute("role", "status");
      toast.setAttribute("aria-live", "polite");
      document.body.appendChild(toast);
    }
  }

  function pick(list) {
    var item = list[quipIdx % list.length];
    quipIdx += 1;
    return item;
  }

  function showNotice(msg) {
    ensureOverlays();
    var toast = document.getElementById("yhGuardToast");
    if (!toast) return;
    toast.textContent = msg;
    toast.className = "yh-guard-toast is-visible";
    if (toastTimer) clearTimeout(toastTimer);
    toastTimer = setTimeout(function () {
      toast.className = "yh-guard-toast";
    }, 2600);
  }

  function setBlur(on) {
    var root = document.documentElement;
    if (on) {
      if (root.className.indexOf("yh-guard-blur") === -1) {
        root.className = (root.className ? root.className + " " : "") + "yh-guard-blur";
      }
    } else {
      root.className = root.className.replace(/\s*yh-guard-blur\b/g, "");
    }
  }

  function isIframeFocused() {
    try {
      var active = document.activeElement;
      return Boolean(active && (active.tagName || "").toUpperCase() === "IFRAME");
    } catch (e) {
      return false;
    }
  }

  function flashBlur() {
    setBlur(true);
    if (blurTimer) clearTimeout(blurTimer);
    blurTimer = setTimeout(function () {
      if (!document.hidden) setBlur(false);
    }, 1400);
  }

  function onVisibilityChange() {
    if (isAdmin()) {
      setBlur(false);
      return;
    }
    if (document.hidden) {
      if (blurTimer) clearTimeout(blurTimer);
      setBlur(true);
    } else {
      if (blurTimer) clearTimeout(blurTimer);
      blurTimer = setTimeout(function () {
        setBlur(false);
      }, 220);
    }
  }

  function onWindowBlur() {
    if (isAdmin()) {
      setBlur(false);
      return;
    }
    if (blurTimer) clearTimeout(blurTimer);
    blurTimer = setTimeout(function () {
      if (isAdmin()) return;
      if (isIframeFocused() || isEditable(document.activeElement)) return;
      setBlur(true);
    }, 40);
  }

  function onWindowFocus() {
    if (blurTimer) clearTimeout(blurTimer);
    blurTimer = setTimeout(function () {
      if (!document.hidden) setBlur(false);
    }, 160);
  }

  function onPageHide() {
    if (!isAdmin()) {
      if (blurTimer) clearTimeout(blurTimer);
      setBlur(true);
    }
  }

  function onPageShow() {
    if (blurTimer) clearTimeout(blurTimer);
    setBlur(false);
  }

  function applyState() {
    var root = document.documentElement;
    ensureOverlays();
    if (isAdmin()) {
      root.className = root.className.replace(/\s*yh-guard-active\b/g, "");
      root.className = root.className.replace(/\s*yh-guard-blur\b/g, "");
    } else if (root.className.indexOf("yh-guard-active") === -1) {
      root.className = (root.className ? root.className + " " : "") + "yh-guard-active";
    }
  }

  function fallbackCopyText(text) {
    try {
      var ta = document.createElement("textarea");
      ta.value = text;
      ta.style.position = "fixed";
      ta.style.left = "-9999px";
      ta.style.top = "0";
      document.body.appendChild(ta);
      ta.focus();
      ta.select();
      document.execCommand("copy");
      document.body.removeChild(ta);
    } catch (e) {}
  }

  function copyPromo(code) {
    var val = String(code || "");
    if (!val) return;
    allowPromoWrite = true;
    try {
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(val).catch(function () {
          allowPromoWrite = true;
          fallbackCopyText(val);
          allowPromoWrite = false;
        });
      } else {
        fallbackCopyText(val);
      }
    } catch (e) {
      fallbackCopyText(val);
    }
    setTimeout(function () {
      allowPromoWrite = false;
    }, 150);
  }

  function copyWithAttribution(text) {
    var clean = String(text || "").trim();
    var payload = clean ? clean + "\n\nДжерело: " + SITE_URL : "Джерело: " + SITE_URL;
    allowPromoWrite = true;
    try {
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(payload).catch(function () {
          allowPromoWrite = true;
          fallbackCopyText(payload);
          allowPromoWrite = false;
        });
      } else {
        fallbackCopyText(payload);
      }
    } catch (e) {
      fallbackCopyText(payload);
    }
    setTimeout(function () {
      allowPromoWrite = false;
    }, 150);
  }

  function onCopyOrCut(e) {
    if (isAdmin() || allowPromoWrite || isEditable(e.target)) return;
    e.preventDefault();
    if (e.clipboardData && e.clipboardData.setData) {
      try {
        e.clipboardData.setData(
          "text/plain",
          "Копіювання вимкнено для гостей." + COPY_STAMP
        );
      } catch (err) {}
    }
    showNotice(pick(COPY_QUIPS));
  }

  function onContextMenu(e) {
    if (isAdmin() || isEditable(e.target)) return;
    e.preventDefault();
    showNotice(pick(CTX_QUIPS));
  }

  function onDragStart(e) {
    if (isAdmin() || isEditable(e.target)) return;
    e.preventDefault();
  }

  function onSelectStart(e) {
    if (isAdmin() || isEditable(e.target)) return;
    e.preventDefault();
  }

  function onKeyDown(e) {
    if (isAdmin()) return;
    var key = e.key || "";
    var lower = key.toLowerCase();
    var code = e.keyCode || e.which || 0;
    var mod = e.ctrlKey || e.metaKey;

    if (key === "PrintScreen" || code === 44) {
      flashBlur();
      copyWithAttribution("Скріншот зі сторінки YaHalyava");
      showNotice(pick(SHOT_QUIPS));
      return;
    }

    if (key === "F12" || code === 123) {
      e.preventDefault();
      showNotice("Код сайту під охороною кави та здорового глузду — " + SITE_URL);
      return;
    }

    if (mod && e.shiftKey && (lower === "i" || lower === "j" || lower === "c" || lower === "s")) {
      e.preventDefault();
      flashBlur();
      showNotice(pick(SHOT_QUIPS));
      return;
    }

    if (mod && !isEditable(e.target)) {
      if (lower === "c" || lower === "x" || lower === "a") {
        e.preventDefault();
        copyWithAttribution("");
        showNotice(pick(COPY_QUIPS));
      } else if (lower === "u" || lower === "s") {
        e.preventDefault();
        showNotice("Зберігати сторінку не треба — вона завжди свіжа на " + SITE_URL);
      } else if (lower === "p") {
        showNotice("На друці автоматично додається посилання " + SITE_URL);
      }
    }
  }

  function onKeyUp(e) {
    if (isAdmin()) return;
    var key = e.key || "";
    var code = e.keyCode || e.which || 0;
    if (key === "PrintScreen" || code === 44) {
      flashBlur();
      copyWithAttribution("Скріншот зі сторінки YaHalyava");
      showNotice(pick(SHOT_QUIPS));
    }
  }

  document.addEventListener("copy", onCopyOrCut, true);
  document.addEventListener("cut", onCopyOrCut, true);
  document.addEventListener("contextmenu", onContextMenu, true);
  document.addEventListener("dragstart", onDragStart, true);
  document.addEventListener("selectstart", onSelectStart, true);
  document.addEventListener("keydown", onKeyDown, true);
  document.addEventListener("keyup", onKeyUp, true);
  document.addEventListener("visibilitychange", onVisibilityChange, true);
  window.addEventListener("blur", onWindowBlur, true);
  window.addEventListener("focus", onWindowFocus, true);
  window.addEventListener("pagehide", onPageHide, true);
  window.addEventListener("pageshow", onPageShow, true);

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", applyState);
  } else {
    applyState();
  }

  window.YaHalyavaGuard = {
    refresh: applyState,
    isAdmin: isAdmin,
    copyPromo: copyPromo,
    copyWithAttribution: copyWithAttribution
  };
})();
