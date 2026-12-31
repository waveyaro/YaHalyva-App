(() => {
  const S = () => window.YaHalyavaStore;

  let activeTab = "deals";
  let adsSub = "banners";
  let menuSub = "items";
  let communitySub = "users";
  let feedbackFilter = "ALL";
  let dealSearch = "";
  let dealFilter = "ALL";
  let sessionSeconds = 900; // null = unlimited
  let sessionInterval = null;
  let lastCtx = null;
  const GH_TOKEN_STORAGE_KEY = "yahalyava_gh_token";
  const GH_REMEMBER_STORAGE_KEY = "yahalyava_gh_remember";
  const GH_AUTOPUB_STORAGE_KEY = "yahalyava_gh_autopub";

  let rememberGitHubToken = false;
  let autoPublishEnabled = true;
  let inMemoryGitHubToken = "";
  let publishStatus = "";
  let autoPublishTimer = null;
  let publishInFlight = false;
  let publishQueued = false;

  try {
    rememberGitHubToken = localStorage.getItem(GH_REMEMBER_STORAGE_KEY) === "1";
    const autoRaw = localStorage.getItem(GH_AUTOPUB_STORAGE_KEY);
    autoPublishEnabled = autoRaw !== "0";
    if (rememberGitHubToken) {
      inMemoryGitHubToken = String(localStorage.getItem(GH_TOKEN_STORAGE_KEY) || "").trim();
    }
  } catch (_) {}

  function setStoredGitHubToken(val) {
    inMemoryGitHubToken = String(val || "").trim();
    try {
      if (rememberGitHubToken && inMemoryGitHubToken) {
        localStorage.setItem(GH_TOKEN_STORAGE_KEY, inMemoryGitHubToken);
      } else {
        localStorage.removeItem(GH_TOKEN_STORAGE_KEY);
      }
    } catch (_) {}
  }

  function setRememberGitHubToken(flag) {
    rememberGitHubToken = Boolean(flag);
    try {
      localStorage.setItem(GH_REMEMBER_STORAGE_KEY, rememberGitHubToken ? "1" : "0");
      if (rememberGitHubToken && inMemoryGitHubToken) {
        localStorage.setItem(GH_TOKEN_STORAGE_KEY, inMemoryGitHubToken);
      } else {
        localStorage.removeItem(GH_TOKEN_STORAGE_KEY);
      }
    } catch (_) {}
  }

  function setAutoPublishEnabled(flag) {
    autoPublishEnabled = Boolean(flag);
    try {
      localStorage.setItem(GH_AUTOPUB_STORAGE_KEY, autoPublishEnabled ? "1" : "0");
    } catch (_) {}
  }

  function updateSyncStatusDom() {
    const el = document.getElementById("ghPublishStatus");
    if (el && publishStatus) el.textContent = publishStatus;
    const bar = document.getElementById("adminLiveSyncBarText");
    if (bar) {
      if (publishInFlight) {
        bar.textContent = "⏳ Авто-синхронізація правок з GitHub та додатком...";
      } else if (publishStatus) {
        bar.textContent = publishStatus;
      } else if (inMemoryGitHubToken && autoPublishEnabled) {
        bar.textContent = "✓ Авто-публікація увімкнена: правки автоматично підуть на сайт і в додаток Android.";
      } else {
        bar.textContent = "Локальна чернетка браузера. Щоб оновити сайт і смартфони — опублікуйте стрічку в GitHub.";
      }
    }
  }

  async function runQueuedGitHubPublish(ctx) {
    if (!ctx || !inMemoryGitHubToken) return;
    if (publishInFlight) {
      publishQueued = true;
      return;
    }
    publishInFlight = true;
    publishStatus = "⏳ Публікація змін у GitHub...";
    updateSyncStatusDom();
    try {
      const st = S();
      const payload = st.buildFullFeedPayload({
        allDealsForExport: ctx.state.allAdminDeals || ctx.state.deals,
        deals: ctx.state.deals,
        feedVersion: ctx.state.feedVersion,
        announcement: ctx.state.announcement
      });
      const res = await st.publishFeedToGitHub(inMemoryGitHubToken, payload);
      if (res.ok) {
        const ver = Number(res.feedVersion) || payload.feedVersion;
        ctx.state.feedVersion = ver;
        try { localStorage.setItem("yahalyava_last_feed_ver", String(ver)); } catch (_) {}
        publishStatus = `✓ Авто-синхронізовано з GitHub v${ver} (сайт + додаток)`;
        ctx.showToast(`Авто-опубліковано в GitHub v${ver}!`);
      } else {
        publishStatus = `⚠ ${res.error || "Помилка авто-публікації"}`;
      }
    } catch (_) {
      publishStatus = "⚠ Помилка мережі при авто-публікації в GitHub.";
    } finally {
      publishInFlight = false;
      updateSyncStatusDom();
      if (publishQueued) {
        publishQueued = false;
        runQueuedGitHubPublish(lastCtx || ctx);
      }
    }
  }

  function scheduleAutoPublish(ctx) {
    const targetCtx = ctx || lastCtx;
    if (!targetCtx || !autoPublishEnabled || !inMemoryGitHubToken) return;
    if (autoPublishTimer) clearTimeout(autoPublishTimer);
    publishStatus = "⏳ Підготовка авто-публікації в GitHub...";
    updateSyncStatusDom();
    autoPublishTimer = setTimeout(() => {
      autoPublishTimer = null;
      runQueuedGitHubPublish(targetCtx);
    }, 1500);
  }

  function formatTimer(sec) {
    if (sec === null) return "Сесія: ∞";
    const m = Math.floor(sec / 60);
    const s = sec % 60;
    return `${String(m).padStart(2, "0")}:${String(s).padStart(2, "0")}`;
  }

  function updateTimerDom() {
    const el = document.getElementById("adminSessionTimer");
    if (el) el.textContent = formatTimer(sessionSeconds);
  }

  function onUnlock(ctx) {
    lastCtx = ctx;
    if (sessionInterval) return;
    sessionInterval = setInterval(() => {
      if (!lastCtx || !lastCtx.state.isAdminUnlocked) {
        onLock();
        return;
      }
      if (sessionSeconds === null) return;
      sessionSeconds -= 1;
      updateTimerDom();
      if (sessionSeconds <= 0) {
        const ref = lastCtx;
        onLock();
        ref.showToast("Час адмін-сесії вичерпано");
        ref.lockAdmin();
      }
    }, 1000);
  }

  function onLock() {
    if (sessionInterval) {
      clearInterval(sessionInterval);
      sessionInterval = null;
    }
    if (autoPublishTimer) {
      clearTimeout(autoPublishTimer);
      autoPublishTimer = null;
    }
    if (!rememberGitHubToken) {
      inMemoryGitHubToken = "";
    }
    publishStatus = "";
    sessionSeconds = 900;
  }

  function copyText(text, okMsg, showToast) {
    const val = String(text || "");
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(val).then(
        () => showToast(okMsg),
        () => fallbackCopy(val, okMsg, showToast)
      );
      return;
    }
    fallbackCopy(val, okMsg, showToast);
  }

  function fallbackCopy(val, okMsg, showToast) {
    try {
      const ta = document.createElement("textarea");
      ta.value = val;
      ta.setAttribute("readonly", "");
      ta.style.position = "fixed";
      ta.style.opacity = "0";
      document.body.appendChild(ta);
      ta.select();
      document.execCommand("copy");
      document.body.removeChild(ta);
      showToast(okMsg);
    } catch (_) {
      showToast("Не вдалося скопіювати");
    }
  }

  function presetChipsHtml(targetInputId) {
    const st = S();
    return `<div class="tool-chip-row">${st.IMAGE_PRESETS.map((p) =>
      `<button class="secondary-btn" data-preset-to="${targetInputId}" data-preset-val="${st.escapeHtml(p.value)}" type="button">${st.escapeHtml(p.label)}</button>`
    ).join("")}</div>`;
  }

  function wirePresetChips(root, onPick) {
    root.querySelectorAll("[data-preset-to]").forEach((b) => {
      b.onclick = () => {
        const inp = root.querySelector(`#${b.dataset.presetTo}`);
        if (inp) {
          inp.value = b.dataset.presetVal;
          if (typeof onPick === "function") onPick(b.dataset.presetVal);
        }
      };
    });
  }

  function compressImageFileToDataUrl(file, maxDim, quality) {
    return new Promise((resolve, reject) => {
      if (!file || !/^image\//i.test(file.type || "")) {
        reject(new Error("NOT_IMAGE"));
        return;
      }
      const reader = new FileReader();
      reader.onerror = () => reject(new Error("READ_FAILED"));
      reader.onload = () => {
        const img = new Image();
        img.onerror = () => reject(new Error("DECODE_FAILED"));
        img.onload = () => {
          const w = img.naturalWidth || img.width || 1;
          const h = img.naturalHeight || img.height || 1;
          const limit = maxDim || 720;
          const scale = Math.min(1, limit / Math.max(w, h));
          const tw = Math.max(1, Math.round(w * scale));
          const th = Math.max(1, Math.round(h * scale));
          const canvas = document.createElement("canvas");
          canvas.width = tw;
          canvas.height = th;
          const g = canvas.getContext("2d");
          if (!g) { reject(new Error("CANVAS_FAILED")); return; }
          g.fillStyle = "#ffffff";
          g.fillRect(0, 0, tw, th);
          g.drawImage(img, 0, 0, tw, th);
          const dataUrl = canvas.toDataURL("image/jpeg", quality || 0.72);
          resolve(dataUrl);
        };
        img.src = String(reader.result || "");
      };
      reader.readAsDataURL(file);
    });
  }

  function openPreviewModal(title, rows, extraEl) {
    const st = S();
    window.YaHalyavaMenu.openModal(title || "Перегляд", (body, close) => {
      body.innerHTML = `
        <div class="stack-sm">
          ${(rows || []).map(([k, v]) => `
            <div class="tool-result-item">
              <small style="color:var(--text-muted);font-weight:700;">${st.escapeHtml(k)}</small>
              <div style="white-space:pre-wrap;word-break:break-word;">${st.escapeHtml(v)}</div>
            </div>
          `).join("")}
        </div>
        <div id="pvExtra"></div>
        <div class="modal-actions">
          <button class="secondary-btn" data-cm="1" type="button">Закрити</button>
        </div>
      `;
      if (extraEl) body.querySelector("#pvExtra").appendChild(extraEl);
      body.querySelector("[data-cm]").onclick = close;
    });
  }

  function makeUiHelpers(ctx) {
    return {
      getCommunitySub: () => communitySub,
      setCommunitySub: (v) => { communitySub = v; ctx.render({ refreshUser: false, refreshAdmin: true }); },
      getFeedbackFilter: () => feedbackFilter,
      setFeedbackFilter: (v) => { feedbackFilter = v; ctx.render({ refreshUser: false, refreshAdmin: true }); },
      getGitHubToken: () => inMemoryGitHubToken,
      setGitHubToken: setStoredGitHubToken,
      getRememberGitHubToken: () => rememberGitHubToken,
      setRememberGitHubToken,
      getAutoPublishEnabled: () => autoPublishEnabled,
      setAutoPublishEnabled,
      scheduleAutoPublish: () => scheduleAutoPublish(ctx),
      getPublishStatus: () => publishStatus,
      setPublishStatus: (v) => { publishStatus = String(v || ""); updateSyncStatusDom(); },
      openModal: (title, fn) => window.YaHalyavaMenu.openModal(title, fn),
      openPreviewModal,
      copyText: (text, msg) => copyText(text, msg, ctx.showToast),
      rerender: () => ctx.render({ refreshUser: false, refreshAdmin: true })
    };
  }

  function renderDashboard(box, ctx) {
    const st = S();
    lastCtx = ctx;
    onUnlock(ctx);
    const ui = makeUiHelpers(ctx);

    const allDeals = ctx.state.allAdminDeals || ctx.state.deals || [];
    const ads = st.getAds();
    const pendingOrders = (st.local.adOrders || []).filter((o) => (o.status || "PENDING") === "PENDING").length;
    const menuItems = st.getMenuItems();
    const socials = st.getSocialChannels();
    const pendingSubs = (st.local.submissions || []).filter((s) => (s.status || "PENDING") === "PENDING").length;
    const giveaways = st.getGiveaways();
    const newFb = (st.local.feedbackItems || []).filter((f) => (f.status || "NEW") === "NEW").length;

    if (ctx.state.adminEditingKey) {
      const targetKey = ctx.state.adminEditingKey;
      ctx.state.adminEditingKey = null;
      activeTab = "deals";
      const targetDeal = allDeals.find((d) => d.syncKey === targetKey) || null;
      setTimeout(() => openDealEditModal(targetDeal, ctx, ui), 0);
    }

    const tabs = [
      { id: "deals", label: "📦 Матеріали", count: allDeals.length },
      { id: "yatech", label: "⚡ YaTech", count: window.YaTechPortal ? (window.YaTechPortal.getCatalog().products || []).length : "" },
      { id: "ads", label: "📣 Реклама", count: ads.length + (pendingOrders ? `+${pendingOrders}` : "") },
      { id: "menu", label: "☰ Меню", count: menuItems.length },
      { id: "social", label: "🌐 Соцмережі", count: socials.length },
      { id: "community", label: `<svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:-2px;margin-right:3px;" aria-hidden="true"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path><circle cx="9" cy="7" r="4"></circle></svg>Люди й бізнес`, count: (ctx.state.usersList || []).length + (pendingSubs ? `+${pendingSubs}` : "") },
      { id: "settings", label: "⚙️ Налаштування", count: "" },
      { id: "feedback", label: "💬 Відгуки", count: newFb || (st.local.feedbackItems || []).length }
    ];

    box.innerHTML = `
      <div class="section-heading-row">
        <h2>Адмін-панель YaHalyava</h2>
        <div class="admin-row-actions">
          <button class="secondary-btn focusable" id="admSyncBtn" type="button">🔄 Оновити акції</button>
          <button class="danger-btn focusable" id="admLockBtn" type="button">Вийти</button>
        </div>
      </div>

      <div class="admin-session-bar">
        <span class="device-pill" id="adminSessionTimer">${formatTimer(sessionSeconds)}</span>
        <div class="admin-row-actions">
          <button class="secondary-btn" data-sess="300" type="button">+5m</button>
          <button class="secondary-btn" data-sess="900" type="button">+15m</button>
          <button class="secondary-btn ${sessionSeconds === null ? "is-active" : ""}" data-sess="inf" type="button">∞</button>
          <span class="device-pill">Web Portal</span>
        </div>
      </div>

      <div class="admin-sync-note">
        <span id="adminLiveSyncBarText">${st.escapeHtml(publishStatus || (inMemoryGitHubToken && autoPublishEnabled ? "✓ Авто-публікація увімкнена: правки автоматично підуть на сайт і в додаток Android." : "Локальна чернетка браузера. Щоб оновити сайт і смартфони — опублікуйте стрічку в GitHub."))}</span>
        <button class="secondary-btn" id="admJumpSyncBtn" type="button">☁️ Синхронізувати →</button>
      </div>

      <div class="admin-stat-row">
        <div class="stat-box"><strong>${ctx.state.deals.length}/${allDeals.length}</strong><span>Акції (опубл./всі)</span></div>
        <div class="stat-box"><strong>${ads.filter(st.isAdLive).length}</strong><span>Активна реклама</span></div>
        <div class="stat-box"><strong>${menuItems.length} / ${giveaways.length}</strong><span>Меню / Розіграші</span></div>
        <div class="stat-box"><strong>${st.escapeHtml(ctx.state.syncSource)}</strong><span>Джерело стрічки</span></div>
      </div>

      <div class="admin-tabs-bar" role="tablist">
        ${tabs.map((t) => `
          <button class="admin-tab-btn focusable ${activeTab === t.id ? "is-active" : ""}" data-at="${t.id}" type="button" role="tab" aria-selected="${activeTab === t.id}">
            ${t.label}${t.count !== "" && t.count !== 0 ? ` <span class="tab-cnt">${st.escapeHtml(String(t.count))}</span>` : ""}
          </button>
        `).join("")}
      </div>

      <div id="adminTabPanel" class="stack-sm"></div>
    `;

    box.querySelector("#admLockBtn").onclick = () => { onLock(); ctx.lockAdmin(); };
    box.querySelector("#admSyncBtn").onclick = async () => {
      await ctx.syncNow();
      ctx.render({ refreshUser: false, refreshAdmin: true });
    };
    box.querySelector("#admJumpSyncBtn").onclick = () => {
      activeTab = "settings";
      ctx.render({ refreshUser: false, refreshAdmin: true });
      setTimeout(() => {
        const sec = document.getElementById("adminSyncSection");
        if (sec) sec.scrollIntoView({ behavior: "smooth", block: "start" });
      }, 40);
    };
    box.querySelectorAll("[data-sess]").forEach((b) => {
      b.onclick = () => {
        const v = b.dataset.sess;
        if (v === "inf") sessionSeconds = null;
        else sessionSeconds = (sessionSeconds === null ? 0 : sessionSeconds) + Number(v);
        updateTimerDom();
        box.querySelectorAll("[data-sess]").forEach((x) => x.classList.toggle("is-active", x.dataset.sess === "inf" && sessionSeconds === null));
      };
    });
    box.querySelectorAll("[data-at]").forEach((b) => {
      b.onclick = () => {
        activeTab = b.dataset.at;
        ctx.render({ refreshUser: false, refreshAdmin: true });
      };
    });

    const panel = box.querySelector("#adminTabPanel");
    if (activeTab === "deals") renderDealsTab(panel, ctx, ui);
    else if (activeTab === "yatech" && window.YaTechPortal) window.YaTechPortal.renderAdminTab(panel, ctx, ui);
    else if (activeTab === "ads") renderAdsTab(panel, ctx, ui);
    else if (activeTab === "menu") renderMenuTab(panel, ctx, ui);
    else if (activeTab === "social") renderSocialTab(panel, ctx, ui);
    else if (window.YaHalyavaAdminCommunity) {
      if (activeTab === "community") window.YaHalyavaAdminCommunity.renderAccountsTab(panel, ctx, ui);
      else if (activeTab === "settings") window.YaHalyavaAdminCommunity.renderSettingsTab(panel, ctx, ui);
      else window.YaHalyavaAdminCommunity.renderFeedbackTab(panel, ctx, ui);
    }
  }

  /* =========================================================
     TAB 0: DEALS (Матеріали)
     ========================================================= */
  function renderDealsTab(panel, ctx, ui) {
    const st = S();
    const allDeals = ctx.state.allAdminDeals || ctx.state.deals || [];
    const q = dealSearch.trim().toLowerCase();
    const isAidDeal = (d) => d && (d.category === "HUMANITARIAN" || String(d.syncKey || "").indexOf("aid_news_") === 0 || String(d.syncKey || "").indexOf("to4ka_aid_") === 0);
    const aidCount = allDeals.filter(isAidDeal).length;
    const lockedCount = allDeals.filter((d) => d && d.isLinkApproved === false).length;
    const filtered = allDeals.filter((d) => {
      if (dealFilter === "HUMANITARIAN" && !isAidDeal(d)) return false;
      if (dealFilter === "LOCKED" && d.isLinkApproved !== false) return false;
      if (!q) return true;
      return `${d.title || ""} ${d.brandName || ""} ${d.promoCode || ""} ${d.category || ""}`.toLowerCase().includes(q);
    });
    const hiddenLen = (ctx.state.hiddenDealKeys || []).length;
    const localCount = (ctx.state.adminDeals || []).length + Object.keys(ctx.state.dealOverrides || {}).length;

    panel.innerHTML = `
      ${localCount ? `
        <div class="device-guide-box" style="display:flex;justify-content:space-between;align-items:center;gap:10px;flex-wrap:wrap;border-color:rgba(255,107,53,0.45);">
          <span style="font-size:0.88em;">✎ Є збережені правки (${localCount}). У цьому браузері вони вже застосовані — щоб оновити сайт для всіх і додаток Android, опублікуйте <code>portal-feed.json</code>.</span>
          <button class="primary-btn" id="admPublishDealsHintBtn" type="button">☁️ Опублікувати →</button>
        </div>
      ` : ""}
      <div class="admin-toolbar">
        <button class="primary-btn" id="admAddDealBtn" type="button">+ Додати акцію</button>
        <input type="search" id="admDealSearch" class="admin-inline-input" placeholder="Пошук акцій (назва, бренд, промокод)..." />
        ${hiddenLen ? `<button class="secondary-btn" id="admRestoreDealsBtn" type="button">Відновити приховані (${hiddenLen})</button>` : ""}
      </div>
      <div class="btn-row" style="flex-wrap:wrap;gap:8px;margin-bottom:10px;">
        <button class="cat-chip ${dealFilter === "ALL" ? "is-active" : ""}" data-d-filter="ALL" type="button">Усі (${allDeals.length})</button>
        <button class="cat-chip ${dealFilter === "HUMANITARIAN" ? "is-active" : ""}" data-d-filter="HUMANITARIAN" type="button"><svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:-2px;margin-right:3px;" aria-hidden="true"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path></svg>Допомога (${aidCount})</button>
        <button class="cat-chip ${dealFilter === "LOCKED" ? "is-active" : ""}" data-d-filter="LOCKED" type="button">🔒 На перевірці (${lockedCount})</button>
      </div>
      ${filtered.map((d) => {
        const pub = d.isPublished !== false;
        const linkOk = d.isLinkApproved !== false;
        const hasBackup = Boolean(d.previousTargetUrl && String(d.previousTargetUrl).trim().toLowerCase() !== String(d.targetUrl || "").trim().toLowerCase());
        const isLocal = (ctx.state.adminDeals || []).some((x) => x.syncKey === d.syncKey);
        return `
          <div class="admin-row-card">
            <div class="admin-row-main" data-d-view="${st.escapeHtml(d.syncKey)}">
              <div class="admin-row-title-line">
                <strong>${st.escapeHtml(d.title)}</strong>
                ${d.isFeatured ? `<span class="device-pill">🔥 ТОП</span>` : ""}
                <span class="status-pill ${pub ? "st-resolved" : "st-rejected"}">${pub ? "Увімк." : "Приховано"}</span>
                <span class="status-pill ${linkOk ? "st-resolved" : "st-pending"}">${linkOk ? "✓ Посилання відкрито" : "🔒 На перевірці"}</span>
              </div>
              <div class="admin-row-meta">${st.escapeHtml(d.brandName || "YaHalyava")} • ${st.escapeHtml(d.category || "")}${d.promoCode ? " • " + st.escapeHtml(d.promoCode) : ""}</div>
              ${hasBackup ? `<div class="admin-row-meta" style="opacity:0.75;text-decoration:line-through;">Неактивне: ${st.escapeHtml(d.previousTargetUrl)}</div>` : ""}
            </div>
            <div class="admin-row-actions">
              <button class="secondary-btn" data-d-view="${st.escapeHtml(d.syncKey)}" type="button">Переглянути</button>
              <button class="secondary-btn" data-d-fb="${st.escapeHtml(d.syncKey)}" type="button" title="Сформувати пост для Facebook"><svg viewBox="0 0 24 24" width="13" height="13" style="vertical-align:-2px;margin-right:4px;" aria-hidden="true"><rect x="2" y="2" width="20" height="20" rx="5" fill="#1877F2"></rect><path d="M15 8h-1.8c-.7 0-1.2.5-1.2 1.2V11h3l-.4 2.8H12V20H9.2v-6.2H7V11h2.2V8.8C9.2 6.8 10.6 5.4 12.8 5.4c1 0 1.9.1 2.2.2V8z" fill="#FFFFFF"></path></svg>Пост FB</button>
              <button class="secondary-btn" data-d-link-tog="${st.escapeHtml(d.syncKey)}" type="button">${linkOk ? "🔒 Закрити" : "✓ Схвалити"}</button>
              ${hasBackup ? `<button class="secondary-btn" data-d-link-rev="${st.escapeHtml(d.syncKey)}" type="button">↩ Повернути</button>` : ""}
              <button class="admin-toggle-btn ${pub ? "is-on" : ""}" data-d-tog="${st.escapeHtml(d.syncKey)}" type="button">${pub ? "Увімк." : "Вимк."}</button>
              <button class="secondary-btn" data-d-edit="${st.escapeHtml(d.syncKey)}" type="button">✏️ Ред.</button>
              <button class="danger-btn" data-d-del="${st.escapeHtml(d.syncKey)}" type="button">${isLocal ? "Видалити" : "Приховати"}</button>
            </div>
          </div>
        `;
      }).join("") || `<div class="empty-inline-hint">Акцій не знайдено.</div>`}
    `;

    const searchEl = panel.querySelector("#admDealSearch");
    searchEl.value = dealSearch;
    searchEl.oninput = (e) => {
      dealSearch = e.target.value;
      const pos = searchEl.selectionStart || dealSearch.length;
      renderDealsTab(panel, ctx, ui);
      const next = panel.querySelector("#admDealSearch");
      if (next) { next.focus(); try { next.setSelectionRange(pos, pos); } catch (_) {} }
    };

    panel.querySelectorAll("[data-d-filter]").forEach((btn) => {
      btn.onclick = () => {
        dealFilter = btn.dataset.dFilter || "ALL";
        renderDealsTab(panel, ctx, ui);
      };
    });
    panel.querySelector("#admAddDealBtn").onclick = () => openDealEditModal(null, ctx, ui);
    const pubHintBtn = panel.querySelector("#admPublishDealsHintBtn");
    if (pubHintBtn) {
      pubHintBtn.onclick = () => {
        activeTab = "settings";
        ctx.render({ refreshUser: false, refreshAdmin: true });
        setTimeout(() => {
          const sec = document.getElementById("adminSyncSection");
          if (sec) sec.scrollIntoView({ behavior: "smooth", block: "start" });
        }, 40);
      };
    }
    const restoreBtn = panel.querySelector("#admRestoreDealsBtn");
    if (restoreBtn) {
      restoreBtn.onclick = () => {
        ctx.state.hiddenDealKeys = [];
        ctx.writeJsonStorage("yahalyava_hidden_deals", []);
        ctx.recomputeDeals();
        ctx.showToast("Приховані акції відновлено");
        ui.rerender();
      };
    }

    const find = (k) => allDeals.find((d) => d.syncKey === k);
    panel.querySelectorAll("[data-d-view]").forEach((el) => {
      el.onclick = () => { const d = find(el.dataset.dView); if (d) ctx.openDealModal(d); };
    });
    panel.querySelectorAll("[data-d-fb]").forEach((el) => {
      el.onclick = () => {
        const d = find(el.dataset.dFb);
        if (d && window.YaHalyavaFacebook) {
          window.YaHalyavaFacebook.openPostModal(window.YaHalyavaFacebook.dealToItem(d), ctx.showToast);
        } else {
          ctx.showToast("Модуль Facebook ще завантажується");
        }
      };
    });
    const promoteDealPatch = (key, patch) => {
      const d = find(key);
      if (!d) return false;
      const promoted = Object.assign({}, d, patch, { syncKey: key, createdAt: d.createdAt || Date.now() });
      const list = Array.isArray(ctx.state.adminDeals) ? ctx.state.adminDeals.slice() : [];
      const idx = list.findIndex((x) => x.syncKey === key);
      if (idx >= 0) list[idx] = promoted;
      else list.unshift(promoted);
      ctx.state.adminDeals = list;
      ctx.writeJsonStorage("yahalyava_admin_deals", ctx.state.adminDeals);
      if (ctx.state.dealOverrides && ctx.state.dealOverrides[key]) {
        const nextOv = Object.assign({}, ctx.state.dealOverrides);
        delete nextOv[key];
        ctx.state.dealOverrides = nextOv;
        ctx.writeJsonStorage("yahalyava_deal_overrides", ctx.state.dealOverrides);
      }
      ctx.recomputeDeals();
      return true;
    };
    panel.querySelectorAll("[data-d-tog]").forEach((b) => {
      b.onclick = () => {
        const d = find(b.dataset.dTog);
        if (!d) return;
        promoteDealPatch(b.dataset.dTog, { isPublished: d.isPublished === false });
        ui.scheduleAutoPublish();
        ui.rerender();
      };
    });
    panel.querySelectorAll("[data-d-link-tog]").forEach((b) => {
      b.onclick = () => {
        const d = find(b.dataset.dLinkTog);
        if (!d) return;
        const nextOk = d.isLinkApproved === false;
        promoteDealPatch(b.dataset.dLinkTog, { isLinkApproved: nextOk });
        ui.scheduleAutoPublish();
        ctx.showToast(
          nextOk
            ? (inMemoryGitHubToken && autoPublishEnabled ? "Схвалено! Відправляємо в GitHub для всіх пристроїв..." : "Перехід за посиланням схвалено! Опублікуйте в GitHub для всіх пристроїв.")
            : "Перехід за посиланням тимчасово закрито."
        );
        ui.rerender();
      };
    });
    panel.querySelectorAll("[data-d-link-rev]").forEach((b) => {
      b.onclick = () => {
        const d = find(b.dataset.dLinkRev);
        if (!d || !d.previousTargetUrl) return;
        promoteDealPatch(b.dataset.dLinkRev, {
          targetUrl: d.previousTargetUrl,
          previousTargetUrl: d.targetUrl || ""
        });
        ui.scheduleAutoPublish();
        ctx.showToast(
          inMemoryGitHubToken && autoPublishEnabled
            ? "Попереднє посилання повернено! Відправляємо в GitHub..."
            : "Попереднє посилання повернено! Опублікуйте в GitHub для всіх пристроїв."
        );
        ui.rerender();
      };
    });
    panel.querySelectorAll("[data-d-edit]").forEach((b) => {
      b.onclick = () => openDealEditModal(find(b.dataset.dEdit), ctx, ui);
    });
    panel.querySelectorAll("[data-d-del]").forEach((b) => {
      b.onclick = () => {
        const key = b.dataset.dDel;
        if ((ctx.state.adminDeals || []).some((x) => x.syncKey === key)) {
          ctx.state.adminDeals = ctx.state.adminDeals.filter((x) => x.syncKey !== key);
          ctx.writeJsonStorage("yahalyava_admin_deals", ctx.state.adminDeals);
        } else {
          ctx.state.hiddenDealKeys = Array.from(new Set((ctx.state.hiddenDealKeys || []).concat([key])));
          ctx.writeJsonStorage("yahalyava_hidden_deals", ctx.state.hiddenDealKeys);
        }
        ctx.recomputeDeals();
        ui.scheduleAutoPublish();
        ctx.showToast("Акцію прибрано зі стрічки");
        ui.rerender();
      };
    });
  }

  function openDealEditModal(deal, ctx, ui) {
    const st = S();
    const cats = st.getCategoryButtons().filter((c) => c.categoryKey !== "ALL");
    const defaultImg = "assets/img_hero_promo_1796315687994.jpg";
    const initialImg = deal ? (deal.imageUri || defaultImg) : defaultImg;
    ui.openModal(deal ? "Редагувати акцію" : "Нова акція", (mBody, close) => {
      mBody.innerHTML = `
        <div class="form-grid">
          <div class="form-field"><label for="edTitle">Заголовок *</label><input id="edTitle" type="text" value="${st.escapeHtml(deal ? deal.title : "")}" /></div>
          <div class="form-field"><label for="edBrand">Бренд / Партнер</label><input id="edBrand" type="text" value="${st.escapeHtml(deal ? (deal.brandName || "") : "")}" placeholder="YaHalyava UA" /></div>
          <div class="form-field">
            <label for="edCat">Категорія</label>
            <select id="edCat">
              ${cats.map((c) => {
                const lbl = (c.customLabel || "").trim() || ctx.getBuiltInCategoryLabel(c.categoryKey) || c.categoryKey;
                return `<option value="${st.escapeHtml(c.categoryKey)}" ${deal && deal.category === c.categoryKey ? "selected" : ""}>${st.escapeHtml(lbl)}</option>`;
              }).join("")}
            </select>
          </div>
          <div class="form-field">
            <label for="edBadge">Мітка</label>
            <select id="edBadge">
              ${["TOP", "GRATIS", "HOT", "NEU"].map((bg) => `<option value="${bg}" ${deal && deal.badge === bg ? "selected" : ""}>${bg}</option>`).join("")}
            </select>
          </div>
          <div class="form-field"><label for="edPromo">Промокод</label><input id="edPromo" type="text" value="${st.escapeHtml(deal ? (deal.promoCode || "") : "")}" /></div>
          <div class="form-field"><label for="edExp">Термін дії</label><input id="edExp" type="text" value="${st.escapeHtml(deal ? (deal.expiresAtLabel || "") : "Актуально зараз")}" /></div>
          <div class="form-field"><label for="edUrl">Активне посилання (https://...)</label><input id="edUrl" type="text" inputmode="url" value="${st.escapeHtml(deal ? (deal.targetUrl || "") : "")}" placeholder="https://cb.run/SYPF" /></div>
          <div class="form-field"><label for="edImg">Картинка (URL, Google Drive, Dropbox, банер або фото)</label><input id="edImg" type="text" value="${st.escapeHtml(initialImg)}" placeholder="https://..., Google Drive або Dropbox" /></div>
        </div>
        <div id="edPrevUrlBox" class="device-guide-box" hidden style="margin:6px 0 10px;display:flex;justify-content:space-between;align-items:center;gap:10px;flex-wrap:wrap;opacity:0.9;">
          <div style="min-width:0;flex:1;">
            <div style="font-size:0.78em;font-weight:700;color:var(--text-muted);">Попереднє посилання • <span class="status-pill st-rejected" style="font-size:0.85em;">НЕАКТИВНЕ</span></div>
            <div id="edPrevUrlText" style="font-size:0.85em;color:var(--text-muted);text-decoration:line-through;word-break:break-all;"></div>
          </div>
          <button class="secondary-btn" id="edRevertUrlBtn" type="button">↩ Повернути це посилання</button>
        </div>
        <div class="admin-toolbar" style="align-items:center;">
          <img id="edImgPreview" src="${st.escapeHtml(st.safeImageUrl(initialImg, defaultImg))}" alt="" style="width:96px;height:60px;object-fit:cover;border-radius:10px;border:1px solid var(--border-subtle);" />
          <label class="secondary-btn" style="cursor:pointer;">
            📷 Обрати фото з ПК / телефону
            <input id="edImgFile" type="file" accept="image/jpeg,image/png,image/webp,image/gif" style="display:none;" />
          </label>
          <small id="edImgHint" style="color:var(--text-muted);">Підтримуються фото з пристрою, ImgBB/Imgur, Google Drive та Dropbox («Усім за посиланням»).</small>
        </div>
        ${presetChipsHtml("edImg")}
        <div class="form-field"><label for="edSum">Короткий опис</label><textarea id="edSum" rows="2">${st.escapeHtml(deal ? (deal.summary || "") : "")}</textarea></div>
        <div class="form-field"><label for="edDesc">Повний опис</label><textarea id="edDesc" rows="3">${st.escapeHtml(deal ? (deal.description || "") : "")}</textarea></div>
        <div class="admin-toolbar">
          <label class="admin-check-line"><input type="checkbox" id="edFeat" ${!deal || deal.isFeatured ? "checked" : ""} /> У «Гарячій шарі»</label>
          <label class="admin-check-line"><input type="checkbox" id="edPub" ${!deal || deal.isPublished !== false ? "checked" : ""} /> Опубліковано</label>
          <label class="admin-check-line"><input type="checkbox" id="edLinkApproved" ${!deal || deal.isLinkApproved !== false ? "checked" : ""} /> Дозволити перехід за посиланням (перевірено)</label>
        </div>
        <small style="color:var(--text-muted);display:block;margin-bottom:8px;">Після збереження правки відразу з'являться у цьому браузері. Щоб оновити сайт для всіх та додаток Android — опублікуйте <code>portal-feed.json</code> у вкладці «⚙️ Налаштування».</small>
        <div class="modal-actions">
          <button class="primary-btn" id="edSave" type="button">Зберегти</button>
          <button class="secondary-btn" data-cm="1" type="button">Скасувати</button>
        </div>
      `;
      const imgInput = mBody.querySelector("#edImg");
      const imgPreview = mBody.querySelector("#edImgPreview");
      const imgHint = mBody.querySelector("#edImgHint");
      const updatePreview = (raw) => {
        imgPreview.src = st.safeImageUrl(raw, defaultImg);
      };
      imgInput.oninput = () => {
        const raw = imgInput.value;
        updatePreview(raw);
        if (/drive\.google\.com|dropbox\.com/i.test(raw)) {
          imgHint.textContent = "✓ Хмарне посилання автоматично перетворюється у прямий формат картинки (перевірте доступ «Усім за посиланням»).";
        }
      };
      wirePresetChips(mBody, (pickedVal) => {
        updatePreview(pickedVal);
        imgHint.textContent = "Обрано стандартний банер.";
      });
      const fileInput = mBody.querySelector("#edImgFile");
      fileInput.onchange = async () => {
        const file = fileInput.files && fileInput.files[0];
        if (!file) return;
        imgHint.textContent = "Стискаємо фото...";
        try {
          const dataUrl = await compressImageFileToDataUrl(file, 720, 0.72);
          imgInput.value = dataUrl;
          updatePreview(dataUrl);
          const kb = Math.round((dataUrl.length * 0.75) / 1024);
          imgHint.textContent = `✓ Фото завантажено (~${kb} КБ). Натисніть «Зберегти».`;
        } catch (_) {
          imgHint.textContent = "⚠ Не вдалося прочитати фото. Спробуйте JPG або PNG.";
          ctx.showToast("Не вдалося завантажити фото");
        }
      };
      const urlInput = mBody.querySelector("#edUrl");
      const prevUrlBox = mBody.querySelector("#edPrevUrlBox");
      const prevUrlText = mBody.querySelector("#edPrevUrlText");
      const revertUrlBtn = mBody.querySelector("#edRevertUrlBtn");
      const linkApprovedCheck = mBody.querySelector("#edLinkApproved");
      const originalTargetUrl = String(deal ? (deal.targetUrl || "") : "").trim();
      let backupPrevUrl = String(deal ? (deal.previousTargetUrl || "") : "").trim();
      const getDisplayedPrevUrl = () => {
        const cur = urlInput.value.trim();
        if (originalTargetUrl && originalTargetUrl.toLowerCase() !== cur.toLowerCase() && cur.toLowerCase() !== backupPrevUrl.toLowerCase()) {
          return originalTargetUrl;
        }
        if (backupPrevUrl && backupPrevUrl.toLowerCase() !== cur.toLowerCase()) {
          return backupPrevUrl;
        }
        return "";
      };
      const syncPrevUrlUi = () => {
        const prev = getDisplayedPrevUrl();
        if (prev) {
          prevUrlText.textContent = prev;
          prevUrlBox.hidden = false;
        } else {
          prevUrlText.textContent = "";
          prevUrlBox.hidden = true;
        }
      };
      urlInput.oninput = () => {
        const cur = urlInput.value.trim();
        if (originalTargetUrl && cur && cur.toLowerCase() !== originalTargetUrl.toLowerCase()) {
          backupPrevUrl = originalTargetUrl;
          linkApprovedCheck.checked = true;
        }
        syncPrevUrlUi();
      };
      revertUrlBtn.onclick = () => {
        const prev = getDisplayedPrevUrl();
        if (!prev) return;
        const oldActive = urlInput.value.trim();
        urlInput.value = prev;
        backupPrevUrl = oldActive;
        syncPrevUrlUi();
      };
      syncPrevUrlUi();

      mBody.querySelector("[data-cm]").onclick = close;
      mBody.querySelector("#edSave").onclick = () => {
        const title = mBody.querySelector("#edTitle").value.trim();
        if (!title) { ctx.showToast("Вкажіть заголовок акції"); return; }
        const rawUrl = urlInput.value.trim();
        const normalizedUrl = rawUrl ? st.normalizeUserUrl(rawUrl) : "https://yahalyva.pp.ua";
        if (rawUrl && !normalizedUrl) {
          ctx.showToast("Перевірте посилання — воно має починатися з https:// (наприклад, https://cb.run/SYPF)");
          return;
        }
        const finalPrevUrl = (originalTargetUrl && originalTargetUrl.toLowerCase() !== normalizedUrl.toLowerCase())
          ? originalTargetUrl
          : ((backupPrevUrl && backupPrevUrl.toLowerCase() !== normalizedUrl.toLowerCase()) ? backupPrevUrl : "");
        const sum = mBody.querySelector("#edSum").value.trim();
        const desc = mBody.querySelector("#edDesc").value.trim();
        const payload = {
          title,
          brandName: mBody.querySelector("#edBrand").value.trim() || "YaHalyava UA",
          category: mBody.querySelector("#edCat").value,
          badge: mBody.querySelector("#edBadge").value,
          promoCode: mBody.querySelector("#edPromo").value.trim().toUpperCase(),
          expiresAtLabel: mBody.querySelector("#edExp").value.trim() || "Актуально зараз",
          targetUrl: normalizedUrl,
          previousTargetUrl: finalPrevUrl,
          isLinkApproved: linkApprovedCheck.checked,
          imageUri: st.safeImageUrl(imgInput.value, defaultImg),
          summary: sum || "Спеціальна акція YaHalyava!",
          description: desc || sum || title,
          isFeatured: mBody.querySelector("#edFeat").checked,
          isPublished: mBody.querySelector("#edPub").checked
        };
        const prevAdminDeals = Array.isArray(ctx.state.adminDeals) ? ctx.state.adminDeals.slice() : [];
        let nextAdminDeals = prevAdminDeals.slice();
        let editedKey = "";
        if (deal && deal.syncKey) {
          editedKey = deal.syncKey;
          const promoted = Object.assign({}, deal, payload, {
            syncKey: editedKey,
            createdAt: deal.createdAt || Date.now()
          });
          const existingIdx = nextAdminDeals.findIndex((x) => x.syncKey === editedKey);
          if (existingIdx >= 0) {
            nextAdminDeals[existingIdx] = promoted;
          } else {
            nextAdminDeals.unshift(promoted);
          }
        } else {
          editedKey = `web_admin_${Date.now()}`;
          nextAdminDeals.unshift(Object.assign({ syncKey: editedKey, createdAt: Date.now() }, payload));
        }
        const savedOk = ctx.writeJsonStorage("yahalyava_admin_deals", nextAdminDeals);
        if (savedOk === false) {
          ctx.showToast("Пам'ять браузера переповнена — зменште фото або вкажіть https:// посилання на картинку");
          return;
        }
        ctx.state.adminDeals = nextAdminDeals;
        if (editedKey && ctx.state.dealOverrides && ctx.state.dealOverrides[editedKey]) {
          const nextOv = Object.assign({}, ctx.state.dealOverrides);
          delete nextOv[editedKey];
          ctx.state.dealOverrides = nextOv;
          ctx.writeJsonStorage("yahalyava_deal_overrides", nextOv);
        }
        ctx.recomputeDeals();
        ui.scheduleAutoPublish();
        const autoNote = inMemoryGitHubToken && autoPublishEnabled;
        ctx.showToast(
          deal && deal.syncKey
            ? (autoNote ? "Зміни збережено! Авто-відправка в GitHub..." : "Зміни збережено! Опублікуйте в GitHub, щоб оновити сайт для всіх і додаток.")
            : (autoNote ? "Акцію додано! Авто-відправка в GitHub..." : "Акцію додано! Опублікуйте в GitHub, щоб оновити сайт для всіх і додаток.")
        );
        close();
        ui.rerender();
      };
    });
  }

  /* =========================================================
     TAB 1: ADS (Банери / Тарифи / Замовлення)
     ========================================================= */
  function renderAdsTab(panel, ctx, ui) {
    const st = S();
    const ads = st.getAds();
    const plans = st.getPricingPlans();
    const orders = st.local.adOrders || [];
    const pending = orders.filter((o) => (o.status || "PENDING") === "PENDING").length;

    panel.innerHTML = `
      <div class="admin-subtabs">
        <button class="cat-chip focusable ${adsSub === "banners" ? "is-active" : ""}" data-asub="banners" type="button">Банери (${ads.length})</button>
        <button class="cat-chip focusable ${adsSub === "plans" ? "is-active" : ""}" data-asub="plans" type="button">Тарифи (${plans.length})</button>
        <button class="cat-chip focusable ${adsSub === "orders" ? "is-active" : ""}" data-asub="orders" type="button">Замовлення (${pending}/${orders.length})</button>
      </div>
      <div id="adsSubBody" class="stack-sm"></div>
    `;
    panel.querySelectorAll("[data-asub]").forEach((b) => {
      b.onclick = () => { adsSub = b.dataset.asub; ui.rerender(); };
    });
    const body = panel.querySelector("#adsSubBody");
    if (adsSub === "banners") renderAdBannersSub(body, ctx, ui, ads);
    else if (adsSub === "plans") renderAdPlansSub(body, ctx, ui, plans);
    else renderAdOrdersSub(body, ctx, ui, orders);
  }

  function renderAdBannersSub(body, ctx, ui, ads) {
    const st = S();
    body.innerHTML = `
      <div class="admin-toolbar"><button class="primary-btn" id="addAdBtn" type="button">+ Додати банер / оголошення</button></div>
      ${ads.map((a) => {
        const key = a.syncKey || a.id;
        const live = st.isAdLive(a);
        return `
          <div class="admin-row-card">
            <div class="admin-row-main" data-ad-view="${st.escapeHtml(key)}">
              <div class="admin-row-title-line">
                <strong>${st.escapeHtml(a.title)}</strong>
                <span class="status-pill ${live ? "st-resolved" : "st-rejected"}">${live ? "В ефірі" : (a.isActive === false ? "Вимк." : "Минув термін")}</span>
              </div>
              <div class="admin-row-meta">${st.escapeHtml(st.labelFromList(st.AD_TYPES, a.adType, ctx.lang))} • ${st.escapeHtml(st.labelFromList(st.AD_SLOTS, a.slot, ctx.lang))}</div>
            </div>
            <div class="admin-row-actions">
              <button class="secondary-btn" data-ad-view="${st.escapeHtml(key)}" type="button">Переглянути</button>
              <button class="admin-toggle-btn ${a.isActive !== false ? "is-on" : ""}" data-ad-tog="${st.escapeHtml(key)}" type="button">${a.isActive !== false ? "Увімк." : "Вимк."}</button>
              <button class="secondary-btn" data-ad-edit="${st.escapeHtml(key)}" type="button">✏️ Ред.</button>
              <button class="danger-btn" data-ad-del="${st.escapeHtml(key)}" type="button">Видалити</button>
            </div>
          </div>
        `;
      }).join("") || `<div class="empty-inline-hint">Рекламних банерів ще немає.</div>`}
    `;
    body.querySelector("#addAdBtn").onclick = () => openAdModal(null, ctx, ui);
    const find = (k) => ads.find((a) => (a.syncKey || a.id) === k);
    body.querySelectorAll("[data-ad-view]").forEach((el) => {
      el.onclick = () => {
        const a = find(el.dataset.adView);
        if (!a) return;
        openPreviewModal(`Перегляд реклами: ${a.title}`, [
          ["Тип", st.labelFromList(st.AD_TYPES, a.adType, ctx.lang)],
          ["Позиція", st.labelFromList(st.AD_SLOTS, a.slot, ctx.lang)],
          ["Посилання", a.targetUrl || "—"]
        ], window.YaHalyavaMenu.renderAdBannerElement(a));
      };
    });
    body.querySelectorAll("[data-ad-tog]").forEach((b) => {
      b.onclick = () => {
        const a = find(b.dataset.adTog);
        if (!a) return;
        const key = a.syncKey || a.id;
        st.upsertInLocal("ads", "syncKey", Object.assign({}, a, { syncKey: key, isActive: a.isActive === false }), "hiddenAds");
        ui.rerender();
      };
    });
    body.querySelectorAll("[data-ad-edit]").forEach((b) => {
      b.onclick = () => openAdModal(find(b.dataset.adEdit), ctx, ui);
    });
    body.querySelectorAll("[data-ad-del]").forEach((b) => {
      b.onclick = () => {
        st.removeFromLocal("ads", "syncKey", b.dataset.adDel, "hiddenAds");
        ui.scheduleAutoPublish();
        ctx.showToast("Банер видалено");
        ui.rerender();
      };
    });
  }

  function openAdModal(item, ctx, ui) {
    const st = S();
    ui.openModal(item ? "Редагувати рекламу" : "Нова реклама", (mBody, close) => {
      const sel = (list, cur) => list.map((x) => `<option value="${st.escapeHtml(x.value)}" ${cur === x.value ? "selected" : ""}>${st.escapeHtml(x.label || st.tr(ctx.lang, x.uk, x.de, x.en, x.ru))}</option>`).join("");
      mBody.innerHTML = `
        <div class="form-grid">
          <div class="form-field"><label for="adTitle">Назва *</label><input id="adTitle" type="text" value="${st.escapeHtml(item ? item.title : "")}" /></div>
          <div class="form-field"><label for="adType">Тип</label><select id="adType">${sel(st.AD_TYPES, item ? item.adType : "TEXT_AD")}</select></div>
          <div class="form-field"><label for="adSlot">Позиція</label><select id="adSlot">${sel(st.AD_SLOTS, item ? item.slot : "HEADER_BANNER")}</select></div>
          <div class="form-field"><label for="adAcc">Колір акценту</label><select id="adAcc">${sel(st.AD_ACCENTS, item ? item.textAccentColor : "CORAL")}</select></div>
          <div class="form-field"><label for="adHead">Заголовок тексту</label><input id="adHead" type="text" value="${st.escapeHtml(item ? (item.textHeadline || "") : "")}" /></div>
          <div class="form-field"><label for="adCta">Текст кнопки</label><input id="adCta" type="text" value="${st.escapeHtml(item ? (item.textCtaLabel || "Детальніше →") : "Детальніше →")}" /></div>
          <div class="form-field"><label for="adUrl">Посилання (https://...)</label><input id="adUrl" type="url" value="${st.escapeHtml(item ? (item.targetUrl || "") : "")}" /></div>
          <div class="form-field"><label for="adImg">Картинка (для банера)</label><input id="adImg" type="text" value="${st.escapeHtml(item ? (item.imageUri || "") : "")}" /></div>
          <div class="form-field"><label for="adH">Висота (px, 72–260)</label><input id="adH" type="number" min="72" max="260" value="${Number(item ? item.heightDp : 120) || 120}" /></div>
          <div class="form-field"><label for="adDurVal">Тривалість (число)</label><input id="adDurVal" type="number" min="0" value="${Number(item ? item.durationValue : 0) || 0}" /></div>
          <div class="form-field"><label for="adDurUnit">Одиниця часу</label><select id="adDurUnit">${sel(st.AD_DURATION_UNITS, item ? item.durationUnit : "UNLIMITED")}</select></div>
        </div>
        ${presetChipsHtml("adImg")}
        <div class="form-field"><label for="adBody">Текст оголошення</label><textarea id="adBody" rows="2">${st.escapeHtml(item ? (item.textBody || "") : "")}</textarea></div>
        <div class="form-field"><label for="adHtml">HTML-код (тільки для типу HTML, без скриптів)</label><textarea id="adHtml" rows="3">${st.escapeHtml(item ? (item.htmlCode || "") : "")}</textarea></div>
        <label class="admin-check-line"><input type="checkbox" id="adOn" ${!item || item.isActive !== false ? "checked" : ""} /> Активна</label>
        <div class="modal-actions">
          <button class="primary-btn" id="adSave" type="button">Зберегти</button>
          <button class="secondary-btn" data-cm="1" type="button">Скасувати</button>
        </div>
      `;
      wirePresetChips(mBody);
      mBody.querySelector("[data-cm]").onclick = close;
      mBody.querySelector("#adSave").onclick = () => {
        const title = mBody.querySelector("#adTitle").value.trim();
        if (!title) { ctx.showToast("Вкажіть назву реклами"); return; }
        const durVal = Math.max(0, Number(mBody.querySelector("#adDurVal").value) || 0);
        const durUnit = mBody.querySelector("#adDurUnit").value;
        const syncKey = item ? (item.syncKey || item.id) : st.makeId("web_ad");
        st.upsertInLocal("ads", "syncKey", {
          syncKey,
          title,
          adType: mBody.querySelector("#adType").value,
          slot: mBody.querySelector("#adSlot").value,
          textAccentColor: mBody.querySelector("#adAcc").value,
          textHeadline: mBody.querySelector("#adHead").value.trim() || title,
          textBody: mBody.querySelector("#adBody").value.trim(),
          textCtaLabel: mBody.querySelector("#adCta").value.trim() || "Детальніше →",
          targetUrl: st.safeUrl(mBody.querySelector("#adUrl").value) || "",
          imageUri: st.safeImageUrl(mBody.querySelector("#adImg").value, ""),
          htmlCode: mBody.querySelector("#adHtml").value,
          heightDp: Math.max(72, Math.min(260, Number(mBody.querySelector("#adH").value) || 120)),
          durationValue: durVal,
          durationUnit: durUnit,
          expiresAtMillis: st.computeExpiresAt(durVal, durUnit),
          isActive: mBody.querySelector("#adOn").checked,
          createdAt: item ? (item.createdAt || Date.now()) : Date.now()
        }, "hiddenAds");
        ui.scheduleAutoPublish();
        ctx.showToast("Рекламу збережено");
        close();
        ui.rerender();
      };
    });
  }

  function renderAdPlansSub(body, ctx, ui, plans) {
    const st = S();
    body.innerHTML = `
      <div class="admin-toolbar"><button class="primary-btn" id="addPlanBtn" type="button">+ Додати тариф</button></div>
      ${plans.map((p) => `
        <div class="admin-row-card">
          <div class="admin-row-main" data-pl-view="${st.escapeHtml(p.id)}">
            <div class="admin-row-title-line">
              <strong>${st.escapeHtml(p.title)}</strong>
              <span class="price-tag">${st.escapeHtml(p.priceUah || "0")} ₴ / €${st.escapeHtml(p.priceEur || "0")}</span>
            </div>
            <div class="admin-row-meta">${st.escapeHtml(st.labelFromList(st.AD_SLOTS, p.slot, ctx.lang))} • USD $${st.escapeHtml(p.priceUsd || "0")} • BTC ${st.escapeHtml(p.priceBtc || "0")}</div>
          </div>
          <div class="admin-row-actions">
            <button class="secondary-btn" data-pl-view="${st.escapeHtml(p.id)}" type="button">Переглянути</button>
            <button class="admin-toggle-btn ${p.isActive !== false ? "is-on" : ""}" data-pl-tog="${st.escapeHtml(p.id)}" type="button">${p.isActive !== false ? "Увімк." : "Вимк."}</button>
            <button class="secondary-btn" data-pl-edit="${st.escapeHtml(p.id)}" type="button">✏️ Ред.</button>
            <button class="danger-btn" data-pl-del="${st.escapeHtml(p.id)}" type="button">Видалити</button>
          </div>
        </div>
      `).join("") || `<div class="empty-inline-hint">Тарифів ще немає.</div>`}
    `;
    body.querySelector("#addPlanBtn").onclick = () => openPlanModal(null, ctx, ui);
    const find = (id) => plans.find((p) => p.id === id);
    body.querySelectorAll("[data-pl-view]").forEach((el) => {
      el.onclick = () => {
        const p = find(el.dataset.plView);
        if (!p) return;
        openPreviewModal(p.title, [
          ["Опис", p.description || "—"],
          ["Позиція", st.labelFromList(st.AD_SLOTS, p.slot, ctx.lang)],
          ["Ціни", `${p.priceUah} ₴ | €${p.priceEur} | $${p.priceUsd} | ${p.priceBtc} BTC`]
        ]);
      };
    });
    body.querySelectorAll("[data-pl-tog]").forEach((b) => {
      b.onclick = () => {
        st.ensureLocalSeeded("pricingPlans", st.getPricingPlans);
        const p = find(b.dataset.plTog);
        if (!p) return;
        st.upsertInLocal("pricingPlans", "id", Object.assign({}, p, { isActive: p.isActive === false }));
        ui.rerender();
      };
    });
    body.querySelectorAll("[data-pl-edit]").forEach((b) => {
      b.onclick = () => openPlanModal(find(b.dataset.plEdit), ctx, ui);
    });
    body.querySelectorAll("[data-pl-del]").forEach((b) => {
      b.onclick = () => {
        st.ensureLocalSeeded("pricingPlans", st.getPricingPlans);
        st.removeFromLocal("pricingPlans", "id", b.dataset.plDel);
        ui.rerender();
      };
    });
  }

  function openPlanModal(item, ctx, ui) {
    const st = S();
    ui.openModal(item ? "Редагувати тариф" : "Новий тариф", (mBody, close) => {
      mBody.innerHTML = `
        <div class="form-grid">
          <div class="form-field"><label for="plTitle">Назва *</label><input id="plTitle" type="text" value="${st.escapeHtml(item ? item.title : "")}" /></div>
          <div class="form-field"><label for="plSlot">Позиція</label><select id="plSlot">${st.AD_SLOTS.map((s) => `<option value="${s.value}" ${item && item.slot === s.value ? "selected" : ""}>${st.escapeHtml(s.uk)}</option>`).join("")}</select></div>
          <div class="form-field"><label for="plDv">Тривалість</label><input id="plDv" type="number" min="0" value="${Number(item ? item.durationValue : 24) || 0}" /></div>
          <div class="form-field"><label for="plDu">Одиниця</label><select id="plDu">${st.AD_DURATION_UNITS.map((u) => `<option value="${u.value}" ${item && item.durationUnit === u.value ? "selected" : ""}>${st.escapeHtml(u.uk)}</option>`).join("")}</select></div>
          <div class="form-field"><label for="plUah">Ціна UAH (₴)</label><input id="plUah" type="text" value="${st.escapeHtml(item ? (item.priceUah || "0") : "500")}" /></div>
          <div class="form-field"><label for="plEur">Ціна EUR (€)</label><input id="plEur" type="text" value="${st.escapeHtml(item ? (item.priceEur || "0") : "12")}" /></div>
          <div class="form-field"><label for="plUsd">Ціна USD ($)</label><input id="plUsd" type="text" value="${st.escapeHtml(item ? (item.priceUsd || "0") : "13")}" /></div>
          <div class="form-field"><label for="plBtc">Ціна BTC (₿)</label><input id="plBtc" type="text" value="${st.escapeHtml(item ? (item.priceBtc || "0") : "0.00015")}" /></div>
          <div class="form-field"><label for="plSort">Порядок</label><input id="plSort" type="number" value="${Number(item ? item.sortOrder : 1) || 0}" /></div>
        </div>
        <div class="form-field"><label for="plDesc">Опис</label><textarea id="plDesc" rows="2">${st.escapeHtml(item ? (item.description || "") : "")}</textarea></div>
        <label class="admin-check-line"><input type="checkbox" id="plOn" ${!item || item.isActive !== false ? "checked" : ""} /> Активний</label>
        <div class="modal-actions">
          <button class="primary-btn" id="plSave" type="button">Зберегти</button>
          <button class="secondary-btn" data-cm="1" type="button">Скасувати</button>
        </div>
      `;
      mBody.querySelector("[data-cm]").onclick = close;
      mBody.querySelector("#plSave").onclick = () => {
        const title = mBody.querySelector("#plTitle").value.trim();
        if (!title) { ctx.showToast("Вкажіть назву тарифу"); return; }
        st.ensureLocalSeeded("pricingPlans", st.getPricingPlans);
        st.upsertInLocal("pricingPlans", "id", {
          id: item ? item.id : st.makeId("plan"),
          title,
          description: mBody.querySelector("#plDesc").value.trim(),
          slot: mBody.querySelector("#plSlot").value,
          durationValue: Math.max(0, Number(mBody.querySelector("#plDv").value) || 0),
          durationUnit: mBody.querySelector("#plDu").value,
          priceUah: mBody.querySelector("#plUah").value.trim() || "0",
          priceEur: mBody.querySelector("#plEur").value.trim() || "0",
          priceUsd: mBody.querySelector("#plUsd").value.trim() || "0",
          priceBtc: mBody.querySelector("#plBtc").value.trim() || "0",
          sortOrder: Number(mBody.querySelector("#plSort").value) || 0,
          isActive: mBody.querySelector("#plOn").checked
        });
        ui.scheduleAutoPublish();
        ctx.showToast("Тариф збережено");
        close();
        ui.rerender();
      };
    });
  }

  function renderAdOrdersSub(body, ctx, ui, orders) {
    const st = S();
    body.innerHTML = orders.map((o) => {
      const status = o.status || "PENDING";
      const stInfo = st.AD_ORDER_STATUSES[status] || { uk: status };
      return `
        <div class="admin-row-card">
          <div class="admin-row-main" data-o-view="${st.escapeHtml(o.id)}">
            <div class="admin-row-title-line">
              <strong>${st.escapeHtml(o.companyName)} — ${st.escapeHtml(o.adTitle || "")}</strong>
              <span class="status-pill st-${st.escapeHtml(status.toLowerCase())}">${st.escapeHtml(stInfo.uk)}</span>
            </div>
            <div class="admin-row-meta">${st.escapeHtml(o.planTitle || "")} • ${st.escapeHtml(st.formatCurrencyAmount(o.currency, o.quotedPrice))} • ${st.escapeHtml(o.advertiserEmail || "")}</div>
          </div>
          <div class="admin-row-actions">
            <button class="secondary-btn" data-o-view="${st.escapeHtml(o.id)}" type="button">Переглянути</button>
            ${status !== "APPROVED" ? `<button class="primary-btn" data-o-app="${st.escapeHtml(o.id)}" type="button">✓ Схвалити</button>` : ""}
            ${status === "PENDING" ? `<button class="secondary-btn" data-o-rej="${st.escapeHtml(o.id)}" type="button">Відхилити</button>` : ""}
            <button class="danger-btn" data-o-del="${st.escapeHtml(o.id)}" type="button">Видалити</button>
          </div>
        </div>
      `;
    }).join("") || `<div class="empty-inline-hint">Замовлень на рекламу ще немає. Вони надходять через «Меню → Замовити рекламу».</div>`;

    const find = (id) => orders.find((o) => o.id === id);
    body.querySelectorAll("[data-o-view]").forEach((el) => {
      el.onclick = () => {
        const o = find(el.dataset.oView);
        if (!o) return;
        openPreviewModal(`Замовлення: ${o.companyName}`, [
          ["Контакт", o.advertiserEmail || "—"],
          ["Тариф", o.planTitle || "—"],
          ["Сума", st.formatCurrencyAmount(o.currency, o.quotedPrice)],
          ["Заголовок", o.adTextHeadline || o.adTitle || "—"],
          ["Текст", o.adTextBody || "—"],
          ["Посилання", o.targetUrl || "—"]
        ]);
      };
    });
    body.querySelectorAll("[data-o-app]").forEach((b) => {
      b.onclick = () => {
        const o = find(b.dataset.oApp);
        if (!o) return;
        st.upsertInLocal("adOrders", "id", Object.assign({}, o, { status: "APPROVED" }));
        st.upsertInLocal("ads", "syncKey", {
          syncKey: st.makeId("ord_ad"),
          title: `${o.companyName}: ${o.adTitle}`,
          adType: "TEXT_AD",
          slot: o.slot || "FEED_INLINE",
          textHeadline: o.adTextHeadline || o.adTitle,
          textBody: o.adTextBody || "",
          textCtaLabel: "Детальніше →",
          textAccentColor: "GOLD",
          targetUrl: st.safeUrl(o.targetUrl) || "",
          heightDp: 120,
          durationValue: Number(o.durationValue) || 24,
          durationUnit: o.durationUnit || "HOURS",
          expiresAtMillis: st.computeExpiresAt(o.durationValue, o.durationUnit),
          isActive: true,
          createdAt: Date.now()
        }, "hiddenAds");
        ctx.showToast("Схвалено! Рекламу автоматично запущено в ефір.");
        ui.rerender();
      };
    });
    body.querySelectorAll("[data-o-rej]").forEach((b) => {
      b.onclick = () => {
        const o = find(b.dataset.oRej);
        if (!o) return;
        st.upsertInLocal("adOrders", "id", Object.assign({}, o, { status: "REJECTED" }));
        ui.rerender();
      };
    });
    body.querySelectorAll("[data-o-del]").forEach((b) => {
      b.onclick = () => {
        st.removeFromLocal("adOrders", "id", b.dataset.oDel);
        ui.rerender();
      };
    });
  }

  /* =========================================================
     TAB 2: MENU (Пункти меню / Кнопки категорій)
     ========================================================= */
  function renderMenuTab(panel, ctx, ui) {
    const st = S();
    const items = st.getMenuItems();
    const cats = st.getCategoryButtons();
    panel.innerHTML = `
      <div class="admin-subtabs">
        <button class="cat-chip focusable ${menuSub === "items" ? "is-active" : ""}" data-msub="items" type="button">Пункти меню (${items.length})</button>
        <button class="cat-chip focusable ${menuSub === "categories" ? "is-active" : ""}" data-msub="categories" type="button">Кнопки категорій (${cats.length})</button>
      </div>
      <div id="menuSubBody" class="stack-sm"></div>
    `;
    panel.querySelectorAll("[data-msub]").forEach((b) => {
      b.onclick = () => { menuSub = b.dataset.msub; ui.rerender(); };
    });
    const body = panel.querySelector("#menuSubBody");
    if (menuSub === "items") renderMenuItemsSub(body, ctx, ui, items);
    else renderCategoriesSub(body, ctx, ui, cats);
  }

  function renderMenuItemsSub(body, ctx, ui, items) {
    const st = S();
    const roots = items.filter((m) => !m.parentKey);
    const kidsOf = (k) => items.filter((m) => m.parentKey === k);
    const rowHtml = (m, isChild) => {
      const key = m.syncKey || m.id;
      const vis = m.isVisible !== false;
      return `
        <div class="admin-row-card ${isChild ? "is-child" : ""}">
          <div class="admin-row-main" data-m-view="${st.escapeHtml(key)}">
            <div class="admin-row-title-line">
              <strong>${st.escapeHtml(st.menuIconEmoji(m.iconKey))} ${st.escapeHtml(m.title)}</strong>
              <span class="status-pill ${vis ? "st-resolved" : "st-rejected"}">${vis ? "Видно" : "Приховано"}</span>
            </div>
            <div class="admin-row-meta">${st.escapeHtml(st.labelFromList(st.MENU_ACTION_TYPES, m.actionType, ctx.lang))}${m.subtitle ? " • " + st.escapeHtml(m.subtitle) : ""}</div>
          </div>
          <div class="admin-row-actions">
            ${!isChild && m.actionType === "SUBMENU_GROUP" ? `<button class="secondary-btn" data-m-addchild="${st.escapeHtml(key)}" type="button">+ Підменю</button>` : ""}
            <button class="secondary-btn" data-m-view="${st.escapeHtml(key)}" type="button">Переглянути</button>
            <button class="admin-toggle-btn ${vis ? "is-on" : ""}" data-m-tog="${st.escapeHtml(key)}" type="button">${vis ? "Увімк." : "Вимк."}</button>
            <button class="secondary-btn" data-m-edit="${st.escapeHtml(key)}" type="button">✏️ Ред.</button>
            <button class="danger-btn" data-m-del="${st.escapeHtml(key)}" type="button">Видалити</button>
          </div>
        </div>
      `;
    };

    body.innerHTML = `
      <div class="admin-toolbar"><button class="primary-btn" id="addMenuBtn" type="button">+ Додати пункт меню</button></div>
      ${roots.map((r) => rowHtml(r, false) + kidsOf(r.syncKey || r.id).map((c) => rowHtml(c, true)).join("")).join("") || `<div class="empty-inline-hint">Пунктів меню ще немає.</div>`}
    `;

    body.querySelector("#addMenuBtn").onclick = () => openMenuItemModal(null, null, ctx, ui, roots);
    const find = (k) => items.find((m) => (m.syncKey || m.id) === k);
    body.querySelectorAll("[data-m-addchild]").forEach((b) => {
      b.onclick = () => openMenuItemModal(null, b.dataset.mAddchild, ctx, ui, roots);
    });
    body.querySelectorAll("[data-m-view]").forEach((el) => {
      el.onclick = () => { const m = find(el.dataset.mView); if (m) window.YaHalyavaMenu.openMenuInfoModal(m, ctx.lang); };
    });
    body.querySelectorAll("[data-m-tog]").forEach((b) => {
      b.onclick = () => {
        const m = find(b.dataset.mTog);
        if (!m) return;
        const key = m.syncKey || m.id;
        st.upsertInLocal("menuItems", "syncKey", Object.assign({}, m, { syncKey: key, isVisible: m.isVisible === false }), "hiddenMenu");
        ui.rerender();
      };
    });
    body.querySelectorAll("[data-m-edit]").forEach((b) => {
      b.onclick = () => openMenuItemModal(find(b.dataset.mEdit), null, ctx, ui, roots);
    });
    body.querySelectorAll("[data-m-del]").forEach((b) => {
      b.onclick = () => {
        const key = b.dataset.mDel;
        kidsOf(key).forEach((ch) => st.removeFromLocal("menuItems", "syncKey", ch.syncKey || ch.id, "hiddenMenu"));
        st.removeFromLocal("menuItems", "syncKey", key, "hiddenMenu");
        ui.scheduleAutoPublish();
        ctx.showToast("Пункт меню видалено");
        ui.rerender();
      };
    });
  }

  function openMenuItemModal(item, defaultParent, ctx, ui, roots) {
    const st = S();
    const curKey = item ? (item.syncKey || item.id) : "";
    const parentVal = item ? (item.parentKey || "") : (defaultParent || "");
    const groups = (roots || []).filter((r) => (r.syncKey || r.id) !== curKey);
    ui.openModal(item ? "Редагувати пункт меню" : "Новий пункт меню", (mBody, close) => {
      mBody.innerHTML = `
        <div class="form-grid">
          <div class="form-field"><label for="miTitle">Назва *</label><input id="miTitle" type="text" value="${st.escapeHtml(item ? item.title : "")}" /></div>
          <div class="form-field"><label for="miSub">Підзаголовок</label><input id="miSub" type="text" value="${st.escapeHtml(item ? (item.subtitle || "") : "")}" /></div>
          <div class="form-field">
            <label for="miParent">Батьківський розділ</label>
            <select id="miParent">
              <option value="">— Кореневий пункт —</option>
              ${groups.map((g) => `<option value="${st.escapeHtml(g.syncKey || g.id)}" ${parentVal === (g.syncKey || g.id) ? "selected" : ""}>${st.escapeHtml(g.title)}</option>`).join("")}
            </select>
          </div>
          <div class="form-field">
            <label for="miIcon">Іконка</label>
            <select id="miIcon">${st.MENU_ICON_KEYS.map((ic) => `<option value="${ic.value}" ${item && item.iconKey === ic.value ? "selected" : ""}>${ic.emoji} ${st.escapeHtml(ic.label)}</option>`).join("")}</select>
          </div>
          <div class="form-field">
            <label for="miAct">Тип дії</label>
            <select id="miAct">${st.MENU_ACTION_TYPES.map((a) => `<option value="${a.value}" ${item && item.actionType === a.value ? "selected" : ""}>${st.escapeHtml(a.uk)}</option>`).join("")}</select>
          </div>
          <div class="form-field"><label for="miVal">Значення (URL / категорія / слово)</label><input id="miVal" type="text" value="${st.escapeHtml(item ? (item.actionValue || "") : "")}" /></div>
          <div class="form-field"><label for="miCta">Текст кнопки (для інфо-сторінки)</label><input id="miCta" type="text" value="${st.escapeHtml(item ? (item.ctaLabel || "") : "")}" /></div>
          <div class="form-field"><label for="miSort">Порядок</label><input id="miSort" type="number" value="${Number(item ? item.sortOrder : 0) || 0}" /></div>
          <div class="form-field"><label for="miImg">Картинка (URL або банер)</label><input id="miImg" type="text" value="${st.escapeHtml(item ? (item.imageUri || "") : "")}" /></div>
        </div>
        ${presetChipsHtml("miImg")}
        <div class="form-field"><label for="miBody">Текст сторінки</label><textarea id="miBody" rows="3">${st.escapeHtml(item ? (item.bodyText || "") : "")}</textarea></div>
        <label class="admin-check-line"><input type="checkbox" id="miVis" ${!item || item.isVisible !== false ? "checked" : ""} /> Показувати в меню</label>
        <div class="modal-actions">
          <button class="primary-btn" id="miSave" type="button">Зберегти</button>
          <button class="secondary-btn" data-cm="1" type="button">Скасувати</button>
        </div>
      `;
      wirePresetChips(mBody);
      mBody.querySelector("[data-cm]").onclick = close;
      mBody.querySelector("#miSave").onclick = () => {
        const title = mBody.querySelector("#miTitle").value.trim();
        if (!title) { ctx.showToast("Вкажіть назву пункту"); return; }
        const actionType = mBody.querySelector("#miAct").value;
        const rawVal = mBody.querySelector("#miVal").value.trim();
        const syncKey = curKey || st.makeId("web_menu");
        st.upsertInLocal("menuItems", "syncKey", {
          syncKey,
          parentKey: mBody.querySelector("#miParent").value || null,
          title,
          subtitle: mBody.querySelector("#miSub").value.trim(),
          iconKey: mBody.querySelector("#miIcon").value,
          actionType,
          actionValue: actionType === "EXTERNAL_URL" ? st.safeUrl(rawVal) : rawVal,
          imageUri: st.safeImageUrl(mBody.querySelector("#miImg").value, ""),
          bodyText: mBody.querySelector("#miBody").value.trim(),
          ctaLabel: mBody.querySelector("#miCta").value.trim(),
          sortOrder: Number(mBody.querySelector("#miSort").value) || 0,
          isVisible: mBody.querySelector("#miVis").checked,
          isPublished: true
        }, "hiddenMenu");
        ui.scheduleAutoPublish();
        ctx.showToast("Пункт меню збережено");
        close();
        ui.rerender();
      };
    });
  }

  function renderCategoriesSub(body, ctx, ui, cats) {
    const st = S();
    body.innerHTML = `
      <div class="admin-toolbar"><button class="primary-btn" id="addCatBtn" type="button">+ Додати кнопку категорії</button></div>
      ${cats.map((c) => {
        const lbl = (c.customLabel || "").trim() || ctx.getBuiltInCategoryLabel(c.categoryKey) || c.categoryKey;
        const vis = c.isVisible !== false;
        return `
          <div class="admin-row-card">
            <div class="admin-row-main" data-c-view="${st.escapeHtml(c.categoryKey)}">
              <div class="admin-row-title-line">
                <strong>${st.escapeHtml(c.emoji || "")} ${st.escapeHtml(lbl)}</strong>
                <span class="device-pill">${st.escapeHtml(c.categoryKey)}</span>
              </div>
              <div class="admin-row-meta">Порядок: ${Number(c.sortOrder) || 0}${c.filterKeyword ? " • Фільтр: " + st.escapeHtml(c.filterKeyword) : ""}</div>
            </div>
            <div class="admin-row-actions">
              <button class="secondary-btn" data-c-view="${st.escapeHtml(c.categoryKey)}" type="button">Переглянути</button>
              <button class="admin-toggle-btn ${vis ? "is-on" : ""}" data-c-tog="${st.escapeHtml(c.categoryKey)}" type="button">${vis ? "Увімк." : "Вимк."}</button>
              <button class="secondary-btn" data-c-edit="${st.escapeHtml(c.categoryKey)}" type="button">✏️ Ред.</button>
              ${!c.isBuiltIn ? `<button class="danger-btn" data-c-del="${st.escapeHtml(c.categoryKey)}" type="button">Видалити</button>` : ""}
            </div>
          </div>
        `;
      }).join("")}
    `;
    body.querySelector("#addCatBtn").onclick = () => openCategoryModal(null, ctx, ui);
    const find = (k) => cats.find((c) => c.categoryKey === k);
    body.querySelectorAll("[data-c-view]").forEach((el) => {
      el.onclick = () => {
        const c = find(el.dataset.cView);
        if (!c) return;
        openPreviewModal(`${c.emoji || ""} ${c.customLabel || c.categoryKey}`, [
          ["Ключ", c.categoryKey],
          ["Ключове слово фільтра", c.filterKeyword || "—"],
          ["Порядок", String(Number(c.sortOrder) || 0)]
        ]);
      };
    });
    body.querySelectorAll("[data-c-tog]").forEach((b) => {
      b.onclick = () => {
        st.ensureLocalSeeded("categoryButtons", st.getCategoryButtons);
        const c = find(b.dataset.cTog);
        if (!c) return;
        st.upsertInLocal("categoryButtons", "categoryKey", Object.assign({}, c, { isVisible: c.isVisible === false }));
        ui.rerender();
      };
    });
    body.querySelectorAll("[data-c-edit]").forEach((b) => {
      b.onclick = () => openCategoryModal(find(b.dataset.cEdit), ctx, ui);
    });
    body.querySelectorAll("[data-c-del]").forEach((b) => {
      b.onclick = () => {
        st.ensureLocalSeeded("categoryButtons", st.getCategoryButtons);
        st.removeFromLocal("categoryButtons", "categoryKey", b.dataset.cDel);
        ui.rerender();
      };
    });
  }

  function openCategoryModal(item, ctx, ui) {
    const st = S();
    ui.openModal(item ? "Редагувати категорію" : "Нова категорія", (mBody, close) => {
      mBody.innerHTML = `
        <div class="form-grid">
          <div class="form-field"><label for="ctKey">Ключ (латиницею) *</label><input id="ctKey" type="text" value="${st.escapeHtml(item ? item.categoryKey : "")}" ${item && item.isBuiltIn ? "disabled" : ""} placeholder="COFFEE" /></div>
          <div class="form-field"><label for="ctEmoji">Емодзі</label><input id="ctEmoji" type="text" value="${st.escapeHtml(item ? (item.emoji || "") : "✨")}" /></div>
          <div class="form-field"><label for="ctLbl">Власна назва</label><input id="ctLbl" type="text" value="${st.escapeHtml(item ? (item.customLabel || "") : "")}" placeholder="Кава та напої" /></div>
          <div class="form-field"><label for="ctKw">Ключове слово пошуку</label><input id="ctKw" type="text" value="${st.escapeHtml(item ? (item.filterKeyword || "") : "")}" placeholder="кава" /></div>
          <div class="form-field"><label for="ctSort">Порядок</label><input id="ctSort" type="number" value="${Number(item ? item.sortOrder : 10) || 0}" /></div>
        </div>
        <label class="admin-check-line"><input type="checkbox" id="ctVis" ${!item || item.isVisible !== false ? "checked" : ""} /> Видима</label>
        <div class="modal-actions">
          <button class="primary-btn" id="ctSave" type="button">Зберегти</button>
          <button class="secondary-btn" data-cm="1" type="button">Скасувати</button>
        </div>
      `;
      mBody.querySelector("[data-cm]").onclick = close;
      mBody.querySelector("#ctSave").onclick = () => {
        const rawKey = item && item.isBuiltIn ? item.categoryKey : mBody.querySelector("#ctKey").value.trim().toUpperCase().replace(/[^A-Z0-9_]/g, "");
        if (!rawKey) { ctx.showToast("Вкажіть ключ категорії"); return; }
        st.ensureLocalSeeded("categoryButtons", st.getCategoryButtons);
        st.upsertInLocal("categoryButtons", "categoryKey", {
          categoryKey: rawKey,
          emoji: mBody.querySelector("#ctEmoji").value.trim(),
          customLabel: mBody.querySelector("#ctLbl").value.trim(),
          filterKeyword: mBody.querySelector("#ctKw").value.trim(),
          sortOrder: Number(mBody.querySelector("#ctSort").value) || 0,
          isVisible: mBody.querySelector("#ctVis").checked,
          isBuiltIn: Boolean(item && item.isBuiltIn)
        });
        ui.scheduleAutoPublish();
        ctx.showToast("Категорію збережено");
        close();
        ui.rerender();
      };
    });
  }

  /* =========================================================
     TAB 3: SOCIALS (Соцмережі та месенджери)
     ========================================================= */
  function renderSocialTab(panel, ctx, ui) {
    const st = S();
    const list = st.getSocialChannels();
    panel.innerHTML = `
      <div class="admin-toolbar"><button class="primary-btn" id="addSocBtn" type="button">+ Додати канал / месенджер</button></div>
      ${list.map((s) => {
        const vis = s.isVisible !== false;
        const callsOnly = s.callsOnly || s.channelType === "CALL_ONLY_MESSENGER";
        return `
          <div class="admin-row-card">
            <div class="admin-row-main" data-sc-view="${st.escapeHtml(s.id)}">
              <div class="admin-row-title-line">
                <strong>${st.escapeHtml(st.socialPlatformEmoji(s.platformKey))} ${st.escapeHtml(s.title)}</strong>
                ${callsOnly ? `<span class="calls-only-badge">📞 Тільки дзвінки</span>` : ""}
              </div>
              <div class="admin-row-meta">${st.escapeHtml(st.labelFromList(st.SOCIAL_CHANNEL_TYPES, s.channelType, ctx.lang))}${s.url ? " • " + st.escapeHtml(s.url) : ""}</div>
            </div>
            <div class="admin-row-actions">
              <button class="secondary-btn" data-sc-view="${st.escapeHtml(s.id)}" type="button">Переглянути</button>
              <button class="admin-toggle-btn ${vis ? "is-on" : ""}" data-sc-tog="${st.escapeHtml(s.id)}" type="button">${vis ? "Увімк." : "Вимк."}</button>
              <button class="secondary-btn" data-sc-edit="${st.escapeHtml(s.id)}" type="button">✏️ Ред.</button>
              <button class="danger-btn" data-sc-del="${st.escapeHtml(s.id)}" type="button">Видалити</button>
            </div>
          </div>
        `;
      }).join("") || `<div class="empty-inline-hint">Каналів соцмереж ще немає.</div>`}
    `;
    panel.querySelector("#addSocBtn").onclick = () => openSocialModal(null, ctx, ui);
    const find = (id) => list.find((s) => s.id === id);
    panel.querySelectorAll("[data-sc-view]").forEach((el) => {
      el.onclick = () => {
        const s = find(el.dataset.scView);
        if (!s) return;
        openPreviewModal(`${st.socialPlatformEmoji(s.platformKey)} ${s.title}`, [
          ["Підзаголовок", s.subtitle || "—"],
          ["Тип", st.labelFromList(st.SOCIAL_CHANNEL_TYPES, s.channelType, ctx.lang)],
          ["Посилання", s.url || "—"],
          ["Режим дзвінків", s.callsOnly || s.channelType === "CALL_ONLY_MESSENGER" ? "📞 Тільки дзвінки" : "Звичайний"]
        ]);
      };
    });
    panel.querySelectorAll("[data-sc-tog]").forEach((b) => {
      b.onclick = () => {
        st.ensureLocalSeeded("socialChannels", st.getSocialChannels);
        const s = find(b.dataset.scTog);
        if (!s) return;
        st.upsertInLocal("socialChannels", "id", Object.assign({}, s, { isVisible: s.isVisible === false }));
        ui.rerender();
      };
    });
    panel.querySelectorAll("[data-sc-edit]").forEach((b) => {
      b.onclick = () => openSocialModal(find(b.dataset.scEdit), ctx, ui);
    });
    panel.querySelectorAll("[data-sc-del]").forEach((b) => {
      b.onclick = () => {
        st.ensureLocalSeeded("socialChannels", st.getSocialChannels);
        st.removeFromLocal("socialChannels", "id", b.dataset.scDel);
        ui.rerender();
      };
    });
  }

  function openSocialModal(item, ctx, ui) {
    const st = S();
    ui.openModal(item ? "Редагувати канал" : "Новий канал", (mBody, close) => {
      mBody.innerHTML = `
        <div class="form-grid">
          <div class="form-field"><label for="scTitle">Назва *</label><input id="scTitle" type="text" value="${st.escapeHtml(item ? item.title : "")}" /></div>
          <div class="form-field"><label for="scSub">Опис</label><input id="scSub" type="text" value="${st.escapeHtml(item ? (item.subtitle || "") : "")}" /></div>
          <div class="form-field"><label for="scType">Тип</label><select id="scType">${st.SOCIAL_CHANNEL_TYPES.map((t) => `<option value="${t.value}" ${item && item.channelType === t.value ? "selected" : ""}>${st.escapeHtml(t.uk)}</option>`).join("")}</select></div>
          <div class="form-field"><label for="scPlat">Платформа</label><select id="scPlat">${st.SOCIAL_PLATFORMS.map((p) => `<option value="${p.value}" ${item && item.platformKey === p.value ? "selected" : ""}>${p.emoji} ${st.escapeHtml(p.label)}</option>`).join("")}</select></div>
          <div class="form-field"><label for="scUrl">Посилання (https://...)</label><input id="scUrl" type="url" value="${st.escapeHtml(item ? (item.url || "") : "")}" /></div>
          <div class="form-field"><label for="scSort">Порядок</label><input id="scSort" type="number" value="${Number(item ? item.sortOrder : 1) || 0}" /></div>
        </div>
        <div class="admin-toolbar">
          <label class="admin-check-line"><input type="checkbox" id="scCalls" ${item && (item.callsOnly || item.channelType === "CALL_ONLY_MESSENGER") ? "checked" : ""} /> 📞 Тільки дзвінки</label>
          <label class="admin-check-line"><input type="checkbox" id="scVis" ${!item || item.isVisible !== false ? "checked" : ""} /> Видимий</label>
        </div>
        <div class="modal-actions">
          <button class="primary-btn" id="scSave" type="button">Зберегти</button>
          <button class="secondary-btn" data-cm="1" type="button">Скасувати</button>
        </div>
      `;
      mBody.querySelector("[data-cm]").onclick = close;
      mBody.querySelector("#scSave").onclick = () => {
        const title = mBody.querySelector("#scTitle").value.trim();
        if (!title) { ctx.showToast("Вкажіть назву каналу"); return; }
        st.ensureLocalSeeded("socialChannels", st.getSocialChannels);
        const channelType = mBody.querySelector("#scType").value;
        st.upsertInLocal("socialChannels", "id", {
          id: item ? item.id : st.makeId("soc"),
          title,
          subtitle: mBody.querySelector("#scSub").value.trim(),
          channelType,
          platformKey: mBody.querySelector("#scPlat").value,
          url: st.safeUrl(mBody.querySelector("#scUrl").value) || "",
          callsOnly: mBody.querySelector("#scCalls").checked || channelType === "CALL_ONLY_MESSENGER",
          sortOrder: Number(mBody.querySelector("#scSort").value) || 0,
          isVisible: mBody.querySelector("#scVis").checked
        });
        ui.scheduleAutoPublish();
        ctx.showToast("Канал збережено");
        close();
        ui.rerender();
      };
    });
  }

  function openDealsFilter(filterKey) {
    activeTab = "deals";
    dealFilter = filterKey || "ALL";
    if (lastCtx && typeof lastCtx.render === "function") {
      lastCtx.render({ refreshUser: false, refreshAdmin: true });
    }
  }

  function openTab(tabId) {
    activeTab = tabId || "deals";
    if (lastCtx && typeof lastCtx.render === "function") {
      lastCtx.render({ refreshUser: false, refreshAdmin: true });
    }
  }

  window.YaHalyavaAdmin = {
    onUnlock,
    onLock,
    renderDashboard,
    openDealsFilter,
    openTab
  };
})();
