/* YaGame — Передохни! Hub & Isolated HTML5 Game Player (Win7 / Chrome 109 safe) */
(() => {
  const GAME_LOCAL_PATH = "games/kyiv-adventure.html";
  let activeSession = null; // { kind: "kyiv" | "gamezop", url: string, title: string }

  const COPY = {
    uk: {
      badge: "ІГРОВА ПАУЗА",
      title: "YaGame — Перепочинь!",
      subtitle: "Знижки нікуди не втечуть. Зроби ковток кави та переключись на пару хвилин!",
      backHome: "← На головну",
      backHub: "← До ігор",
      reload: "↻ Спочатку",
      fullscreen: "⛶ На весь екран",
      openTab: "↗ Окреме вікно",
      offlinePill: "Офлайн",
      freePill: "Безкоштовно",
      partnerPill: "Каталог партнерів",
      kyivTitle: "Пригоди на дорогах Києва",
      kyivTag: "Власна гра • Pixar Adventure — Yarovoy Game Studio",
      kyivDesc: "Весела бродилка Києвом: обходь ями, лови каву та трамваї! 8 мов, 3 етапи, працює навіть без інтернету.",
      kyivPlay: "▶ Грати зараз",
      kyivControls: "ПК: A/D або стрілки, Space — стрибок, F — турбо. Смартфон: екранні кнопки.",
      gzDefaultTitle: "Ще 250+ безкоштовних ігор (Gamezop)",
      gzDesc: "Миттєві HTML5-ігри без встановлення прямо у браузері. Безкоштовно для гравців!",
      gzPlay: "🎮 Відкрити каталог",
      gzOpenNote: "Якщо гра просить повний екран, натисніть «Окреме вікно».",
      toastPaused: "Гру призупинено"
    },
    de: {
      badge: "SPIELPAUSE",
      title: "YaGame — Kurz abschalten!",
      subtitle: "Die Deals laufen nicht weg. Gönn dir eine kurze Pause!",
      backHome: "← Startseite",
      backHub: "← Zur Auswahl",
      reload: "↻ Neu starten",
      fullscreen: "⛶ Vollbild",
      openTab: "↗ Neuer Tab",
      offlinePill: "Offline",
      freePill: "Gratis",
      partnerPill: "Partner-Katalog",
      kyivTitle: "Abenteuer auf Kiews Straßen",
      kyivTag: "Eigenes Spiel • Pixar Adventure — Yarovoy Game Studio",
      kyivDesc: "Witziges Jump’n’Run durch Kiew mit Kaffee, Straßenbahnen & 8 Sprachen. Läuft sogar offline!",
      kyivPlay: "▶ Jetzt spielen",
      kyivControls: "PC: A/D oder Pfeile, Space — Sprung, F — Turbo. Mobil: Touch-Tasten.",
      gzDefaultTitle: "Noch 250+ kostenlose Spiele (Gamezop)",
      gzDesc: "Sofortige HTML5-Spiele ohne Installation direkt im Browser!",
      gzPlay: "🎮 Katalog öffnen",
      gzOpenNote: "Für Vollbild kannst du auch «Neuer Tab» nutzen.",
      toastPaused: "Spiel pausiert"
    },
    en: {
      badge: "GAME BREAK",
      title: "YaGame — Take Five!",
      subtitle: "The deals aren't going anywhere. Grab a coffee and unwind for a few minutes!",
      backHome: "← Home",
      backHub: "← All Games",
      reload: "↻ Restart",
      fullscreen: "⛶ Fullscreen",
      openTab: "↗ New Tab",
      offlinePill: "Offline",
      freePill: "Free",
      partnerPill: "Partner Catalog",
      kyivTitle: "Kyiv Road Adventures",
      kyivTag: "Original Game • Pixar Adventure — Yarovoy Game Studio",
      kyivDesc: "A fun Kyiv runner dodging potholes, catching coffee & trams! 8 languages, 3 stages, works offline.",
      kyivPlay: "▶ Play Now",
      kyivControls: "PC: A/D or Arrows, Space — jump, F — turbo. Mobile: on-screen buttons.",
      gzDefaultTitle: "250+ More Free Games (Gamezop)",
      gzDesc: "Instant HTML5 games with no downloads right inside your browser!",
      gzPlay: "🎮 Open Catalog",
      gzOpenNote: "Prefer full viewport? Use «New Tab» anytime.",
      toastPaused: "Game paused"
    },
    ru: {
      badge: "ИГРОВАЯ ПАУЗА",
      title: "YaGame — Передохни!",
      subtitle: "Скидки никуда не убегут. Сделай глоток кофе и отвлекись на пару минут!",
      backHome: "← На главную",
      backHub: "← К играм",
      reload: "↻ Заново",
      fullscreen: "⛶ На весь экран",
      openTab: "↗ Новая вкладка",
      offlinePill: "Офлайн",
      freePill: "Бесплатно",
      partnerPill: "Каталог партнёров",
      kyivTitle: "Пригоди на дорогах Києва",
      kyivTag: "Наша игра • Pixar Adventure — Yarovoy Game Studio",
      kyivDesc: "Весёлая бродилка по Киеву: обходи ямы, лови кофе и трамваи! 8 языков, 3 этапа, работает даже без интернета.",
      kyivPlay: "▶ Играть сейчас",
      kyivControls: "ПК: A/D или стрелки, Space — прыжок, F — турбо. Телефон: экранные кнопки.",
      gzDefaultTitle: "Ещё 250+ бесплатных игр (Gamezop)",
      gzDesc: "Мгновенные HTML5-игры без установки прямо в браузере. Бесплатно для игроков!",
      gzPlay: "🎮 Открыть каталог",
      gzOpenNote: "Если удобнее на весь экран — нажмите «Новая вкладка».",
      toastPaused: "Игра на паузе"
    }
  };

  function getCopy(lang) {
    return COPY[lang] || COPY.uk;
  }

  function esc(str) {
    const st = window.YaHalyavaStore;
    if (st && typeof st.escapeHtml === "function") return st.escapeHtml(str);
    return String(str == null ? "" : str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  function getConfig() {
    const st = window.YaHalyavaStore;
    if (st && typeof st.getYaGameConfig === "function") {
      return st.getYaGameConfig();
    }
    return { gamezopEnabled: false, gamezopUrl: "", gamezopTitle: "" };
  }

  function safeHttpsUrl(raw) {
    const s = String(raw || "").trim();
    if (!s) return "";
    try {
      const u = new URL(s);
      if (u.protocol !== "https:") return "";
      return u.toString();
    } catch (_) {
      return "";
    }
  }

  function kyivGameUrl(lang) {
    const safeLang = ["uk", "de", "en", "ru", "fr", "he", "ar", "zh"].indexOf(lang) !== -1 ? lang : "uk";
    return GAME_LOCAL_PATH + "?lang=" + encodeURIComponent(safeLang);
  }

  function pauseActiveFrame() {
    try {
      const frame = document.getElementById("yagamePlayerFrame");
      if (frame && frame.contentWindow) {
        frame.contentWindow.postMessage({ type: "yagame:pause" }, "*");
      }
    } catch (_) {}
  }

  function syncLangToFrame(lang) {
    try {
      const frame = document.getElementById("yagamePlayerFrame");
      if (frame && frame.contentWindow && activeSession && activeSession.kind === "kyiv") {
        frame.contentWindow.postMessage({ type: "yagame:lang", lang: lang }, "*");
      }
    } catch (_) {}
  }

  function leaveView() {
    pauseActiveFrame();
    if (activeSession) {
      const frame = document.getElementById("yagamePlayerFrame");
      if (frame) frame.src = "about:blank";
      activeSession = null;
    }
  }

  function openFullscreen(el) {
    if (!el) return;
    const req = el.requestFullscreen || el.webkitRequestFullscreen || el.msRequestFullscreen;
    if (req) {
      try { req.call(el); } catch (_) {}
    }
  }

  function renderHub(container, ctx) {
    const lang = (ctx.state && ctx.state.lang) || "uk";
    const t = getCopy(lang);
    const cfg = getConfig();
    const gzUrl = safeHttpsUrl(cfg.gamezopUrl);
    const showGz = Boolean(cfg.gamezopEnabled && gzUrl);
    const gzTitle = (cfg.gamezopTitle && cfg.gamezopTitle.trim()) || t.gzDefaultTitle;

    container.innerHTML =
      '<div class="yagame-hub">' +
        '<div class="yagame-hero">' +
          '<div class="yagame-hero-brand">' +
            '<img class="yagame-hero-logo" src="assets/yagame-logo.png?v=1" alt="YaGame" />' +
            '<div class="yagame-hero-text">' +
              '<span class="yagame-badge">' + esc(t.badge) + '</span>' +
              '<h2 class="yagame-title">' + esc(t.title) + '</h2>' +
              '<p class="yagame-subtitle">' + esc(t.subtitle) + '</p>' +
            '</div>' +
          '</div>' +
          '<button class="secondary-btn focusable" id="ygBackHomeBtn" type="button">' + esc(t.backHome) + '</button>' +
        '</div>' +

        '<div class="yagame-cards-grid">' +
          '<article class="yagame-card is-featured">' +
            '<button type="button" class="yagame-thumb-wrap focusable" id="ygThumbPlayKyiv" aria-label="' + esc(t.kyivPlay + " — " + t.kyivTitle) + '">' +
              '<img class="yagame-thumb-img" src="assets/kyiv-adventure-thumb.jpg?v=1" alt="' + esc(t.kyivTitle) + '" loading="lazy" />' +
              '<div class="yagame-thumb-pills">' +
                '<span class="yagame-pill is-ok">' + esc(t.offlinePill) + '</span>' +
                '<span class="yagame-pill is-light">' + esc(t.freePill) + '</span>' +
              '</div>' +
              '<span class="yagame-thumb-play" aria-hidden="true">▶</span>' +
            '</button>' +
            '<div class="yagame-card-body">' +
              '<div class="yagame-card-tag">' + esc(t.kyivTag) + '</div>' +
              '<h3>' + esc(t.kyivTitle) + '</h3>' +
              '<p>' + esc(t.kyivDesc) + '</p>' +
              '<div class="yagame-controls-hint">' + esc(t.kyivControls) + '</div>' +
              '<div class="yagame-card-actions">' +
                '<button class="primary-btn focusable" id="ygPlayKyivBtn" type="button">' + esc(t.kyivPlay) + '</button>' +
                '<a class="secondary-btn focusable" href="' + esc(kyivGameUrl(lang)) + '" target="_blank" rel="noopener noreferrer">' + esc(t.openTab) + '</a>' +
              '</div>' +
            '</div>' +
          '</article>' +

          (showGz ? (
            '<article class="yagame-card is-partner">' +
              '<div class="yagame-card-body">' +
                '<div class="yagame-card-top">' +
                  '<span class="yagame-icon" aria-hidden="true">🕹️</span>' +
                  '<div class="yagame-pills">' +
                    '<span class="yagame-pill is-partner">' + esc(t.partnerPill) + '</span>' +
                    '<span class="yagame-pill">' + esc(t.freePill) + '</span>' +
                  '</div>' +
                '</div>' +
                '<div class="yagame-card-tag is-partner-tag">Gamezop HTML5</div>' +
                '<h3>' + esc(gzTitle) + '</h3>' +
                '<p>' + esc(t.gzDesc) + '</p>' +
                '<div class="yagame-controls-hint">' + esc(t.gzOpenNote) + '</div>' +
                '<div class="yagame-card-actions">' +
                  '<button class="primary-btn focusable" id="ygPlayGzBtn" type="button">' + esc(t.gzPlay) + '</button>' +
                  '<a class="secondary-btn focusable" href="' + esc(gzUrl) + '" target="_blank" rel="noopener noreferrer">' + esc(t.openTab) + '</a>' +
                '</div>' +
              '</div>' +
            '</article>'
          ) : '') +
        '</div>' +
      '</div>';

    const backBtn = container.querySelector("#ygBackHomeBtn");
    if (backBtn) {
      backBtn.onclick = () => {
        leaveView();
        ctx.goHome();
      };
    }

    const launchKyiv = () => {
      activeSession = {
        kind: "kyiv",
        url: kyivGameUrl(lang),
        title: t.kyivTitle
      };
      renderPlayer(container, ctx);
    };

    const playKyiv = container.querySelector("#ygPlayKyivBtn");
    if (playKyiv) playKyiv.onclick = launchKyiv;
    const thumbKyiv = container.querySelector("#ygThumbPlayKyiv");
    if (thumbKyiv) thumbKyiv.onclick = launchKyiv;

    const playGz = container.querySelector("#ygPlayGzBtn");
    if (playGz && showGz) {
      playGz.onclick = () => {
        activeSession = {
          kind: "gamezop",
          url: gzUrl,
          title: gzTitle
        };
        renderPlayer(container, ctx);
      };
    }
  }

  function renderPlayer(container, ctx) {
    const lang = (ctx.state && ctx.state.lang) || "uk";
    const t = getCopy(lang);
    if (!activeSession) {
      renderHub(container, ctx);
      return;
    }

    container.innerHTML =
      '<div class="yagame-player-shell" id="yagamePlayerShell">' +
        '<div class="yagame-player-bar">' +
          '<button class="secondary-btn focusable" id="ygBackHubBtn" type="button">' + esc(t.backHub) + '</button>' +
          '<strong class="yagame-player-title">' + esc(activeSession.title) + '</strong>' +
          '<div class="yagame-player-actions">' +
            '<button class="secondary-btn focusable" id="ygReloadBtn" type="button">' + esc(t.reload) + '</button>' +
            '<button class="secondary-btn focusable" id="ygFsBtn" type="button">' + esc(t.fullscreen) + '</button>' +
            '<a class="secondary-btn focusable" href="' + esc(activeSession.url) + '" target="_blank" rel="noopener noreferrer">' + esc(t.openTab) + '</a>' +
          '</div>' +
        '</div>' +
        '<div class="yagame-frame-wrap">' +
          '<iframe id="yagamePlayerFrame" class="yagame-frame" src="' + esc(activeSession.url) + '" title="' + esc(activeSession.title) + '" allow="autoplay; fullscreen; gamepad" referrerpolicy="no-referrer-when-downgrade"></iframe>' +
        '</div>' +
      '</div>';

    const backHubBtn = container.querySelector("#ygBackHubBtn");
    if (backHubBtn) {
      backHubBtn.onclick = () => {
        leaveView();
        renderHub(container, ctx);
      };
    }

    const reloadBtn = container.querySelector("#ygReloadBtn");
    if (reloadBtn) {
      reloadBtn.onclick = () => {
        const frame = container.querySelector("#yagamePlayerFrame");
        if (frame && activeSession) frame.src = activeSession.url;
      };
    }

    const fsBtn = container.querySelector("#ygFsBtn");
    if (fsBtn) {
      fsBtn.onclick = () => {
        openFullscreen(container.querySelector("#yagamePlayerShell") || container.querySelector("#yagamePlayerFrame"));
      };
    }
  }

  function render(container, ctx) {
    if (!container) return;
    if (activeSession) {
      syncLangToFrame((ctx.state && ctx.state.lang) || "uk");
      if (!container.querySelector("#yagamePlayerFrame")) {
        renderPlayer(container, ctx);
      }
      return;
    }
    renderHub(container, ctx);
  }

  window.YaGamePortal = {
    render,
    leaveView,
    pauseActiveFrame,
    syncLangToFrame,
    getCopy,
    getConfig,
    safeHttpsUrl
  };
})();
