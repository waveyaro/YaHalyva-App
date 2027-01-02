(() => {
  const S = () => window.YaHalyavaStore;

  function fmtDate(ts) {
    if (!ts) return "";
    try {
      return new Date(Number(ts)).toLocaleString("uk-UA", {
        day: "2-digit", month: "2-digit", year: "2-digit", hour: "2-digit", minute: "2-digit"
      });
    } catch (_) {
      return "";
    }
  }

  /* =========================================================
     TAB 4: PEOPLE & BUSINESS (Users / Advertisers / Submissions / Giveaways)
     ========================================================= */
  let userSearch = "";
  let cloudUsers = [];
  let cloudUsersLoaded = false;
  let cloudUsersLoading = false;
  let cloudUsersError = "";
  let cloudUsersNeedAdmin = false;
  let lastPubCommitUrl = "";
  let lastUiRef = null;

  function authMethodLabel(code) {
    switch (String(code || "EMAIL_PHONE").toUpperCase()) {
      case "GOOGLE": return "G Google";
      case "FACEBOOK": return "f Facebook";
      case "TELEGRAM": return "✈️ Telegram";
      case "WHATSAPP": return "💬 WhatsApp";
      case "VIBER": return "📞 Viber";
      default: return "✉️ Email / Тел";
    }
  }

  function resolveUserBanStatus(u) {
    if (!u) return { code: "ACTIVE", label: "Активний", pill: "st-resolved" };
    const now = Date.now();
    const until = Number(u.banUntilMillis) || 0;
    if (u.isActive === false) return { code: "PERM", label: "Заблокований", pill: "st-rejected" };
    if (until > now) {
      const CU = window.YaHalyavaCloudUsers;
      const left = CU ? CU.formatRemaining(until) : "тимчасово";
      return { code: "TEMP", label: `Бан (${left})`, pill: "st-pending" };
    }
    return { code: "ACTIVE", label: "Активний", pill: "st-resolved" };
  }

  function mergeAllUsers(ctx) {
    const map = new Map();
    const add = (u) => {
      if (!u) return;
      const key = u.docId
        ? "doc:" + u.docId
        : (u.email ? "em:" + String(u.email).trim().toLowerCase() : (u.phone ? "ph:" + String(u.phone).replace(/[^\d+]/g, "") : "id:" + String(u.id)));
      const prev = map.get(key);
      if (!prev || u._fromCloud) {
        map.set(key, Object.assign({}, prev || {}, u));
      }
    };
    (ctx.state.usersList || []).forEach(add);
    cloudUsers.forEach(add);
    const list = Array.from(map.values());
    list.sort((a, b) => (Number(b.lastLoginAt) || Number(b.createdAt) || 0) - (Number(a.lastLoginAt) || Number(a.createdAt) || 0));
    return list;
  }

  async function refreshCloudUsers(ui, force) {
    const CU = window.YaHalyavaCloudUsers;
    if (!CU) return;
    if (ui) lastUiRef = ui;
    if (cloudUsersLoading && !force) return;
    cloudUsersLoading = true;
    cloudUsersError = "";
    const res = await CU.adminListUsers();
    cloudUsersLoading = false;
    cloudUsersLoaded = true;
    if (res.ok) {
      cloudUsers = res.users || [];
      cloudUsersNeedAdmin = false;
    } else {
      cloudUsersNeedAdmin = Boolean(res.needAdminAuth);
      cloudUsersError = res.error || "";
    }
    const targetUi = ui || lastUiRef;
    if (targetUi && typeof targetUi.rerender === "function") targetUi.rerender();
  }

  function markCloudUsersStale(triggerRefresh) {
    cloudUsersLoaded = false;
    if (triggerRefresh && window.YaHalyavaCloudUsers && window.YaHalyavaCloudUsers.isAdminSignedIn()) {
      refreshCloudUsers(lastUiRef, true);
    }
  }

  function renderAccountsTab(panel, ctx, ui) {
    if (ui) lastUiRef = ui;
    const st = S();
    const sub = ui.getCommunitySub();
    const users = mergeAllUsers(ctx);
    const advertisers = st.local.advertisers || [];
    const submissions = st.local.submissions || [];
    const pendingSubs = submissions.filter((s) => (s.status || "PENDING") === "PENDING").length;
    const giveaways = st.getGiveaways();

    if (!cloudUsersLoaded && !cloudUsersLoading && window.YaHalyavaCloudUsers) {
      setTimeout(() => refreshCloudUsers(ui, false), 50);
    }

    panel.innerHTML = `
      <div class="admin-subtabs" role="tablist">
        <button class="cat-chip focusable ${sub === "users" ? "is-active" : ""}" data-csub="users" type="button">👤 Користувачі (${users.length})</button>
        <button class="cat-chip focusable ${sub === "security" ? "is-active" : ""}" data-csub="security" type="button"><svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor" aria-hidden="true" style="vertical-align:-2px;margin-right:4px;"><path d="M12 1L3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4z"/></svg>Безпека</button>
        <button class="cat-chip focusable ${sub === "affiliate" ? "is-active" : ""}" data-csub="affiliate" type="button"><svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true" style="vertical-align:-2px;margin-right:4px;"><path d="M20 7H4a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2z"/><circle cx="17" cy="13.5" r="1.5" fill="currentColor"/></svg>Партнерка %</button>
        <button class="cat-chip focusable ${sub === "support" ? "is-active" : ""}" data-csub="support" type="button"><svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor" aria-hidden="true" style="vertical-align:-2px;margin-right:4px;"><path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/></svg>Підтримка</button>
        <button class="cat-chip focusable ${sub === "banners" ? "is-active" : ""}" data-csub="banners" type="button"><svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true" style="vertical-align:-2px;margin-right:4px;"><rect x="3" y="5" width="18" height="14" rx="2"/><circle cx="8.5" cy="10" r="1.5"/><path d="M21 15l-5-5L5 21"/></svg>Банери</button>
        <button class="cat-chip focusable ${sub === "advertisers" ? "is-active" : ""}" data-csub="advertisers" type="button">🏢 Рекламодавці (${advertisers.length})</button>
        <button class="cat-chip focusable ${sub === "submissions" ? "is-active" : ""}" data-csub="submissions" type="button">📥 Заявки (${pendingSubs}/${submissions.length})</button>
        <button class="cat-chip focusable ${sub === "giveaways" ? "is-active" : ""}" data-csub="giveaways" type="button">🏆 Розіграші (${giveaways.length})</button>
      </div>
      <div id="communitySubBody" class="stack-sm"></div>
    `;

    panel.querySelectorAll("[data-csub]").forEach((b) => {
      b.onclick = () => ui.setCommunitySub(b.dataset.csub);
    });

    const body = panel.querySelector("#communitySubBody");
    if (sub === "users") renderUsersSub(body, ctx, ui);
    else if (sub === "security" && window.YaHalyavaAdminSecurity) window.YaHalyavaAdminSecurity.render(body, ctx, ui);
    else if (sub === "affiliate" && window.YaHalyavaAdminAffiliate) window.YaHalyavaAdminAffiliate.render(body, ctx, ui);
    else if (sub === "support" && window.YaHalyavaAdminSupport) window.YaHalyavaAdminSupport.render(body, ctx, ui);
    else if (sub === "banners" && window.YaHalyavaAdminBanners) window.YaHalyavaAdminBanners.render(body, ctx, ui);
    else if (sub === "advertisers") renderAdvertisersSub(body, ctx, ui);
    else if (sub === "submissions") renderSubmissionsSub(body, ctx, ui);
    else renderGiveawaysSub(body, ctx, ui);
  }

  function renderUsersSub(body, ctx, ui) {
    const st = S();
    const CU = window.YaHalyavaCloudUsers;
    const allUsers = mergeAllUsers(ctx);
    const q = userSearch.trim().toLowerCase();
    const list = allUsers.filter((u) => {
      if (!q) return true;
      return [
        u.fullName, u.email, u.phone, u.authProvider, u.lastLoginMethod,
        u.platform, u.lastIp, u.registrationIp, u.deviceId, u.deviceLabel, u.banReason
      ].join(" ").toLowerCase().includes(q);
    });

    const isCloudAdmin = Boolean(CU && CU.isAdminSignedIn());
    const authBanner = !isCloudAdmin ? `
      <div class="info-note" style="display:flex;flex-wrap:wrap;align-items:center;justify-content:space-between;gap:10px;padding:12px;">
        <div>
          <strong>☁️ Загальна база користувачів (Web + Android)</strong>
          <div style="font-size:0.86em;opacity:0.85;">Увійдіть через Google <b>waveyaro@gmail.com</b>, щоб побачити всіх зареєстрованих з усіх телефонів і сайту, їх IP, пристрої та керувати блокуванням.</div>
        </div>
        <div id="admGoogleAuthSlot"></div>
      </div>
    ` : `
      <div class="info-note" style="display:flex;flex-wrap:wrap;align-items:center;justify-content:space-between;gap:8px;padding:8px 12px;font-size:0.88em;">
        <span>✓ Підключено до хмарної бази (<b>${cloudUsers.length}</b> у хмарі • <b>${allUsers.length}</b> всього)</span>
        <button class="secondary-btn" id="admUsersRefreshBtn" type="button">${cloudUsersLoading ? "⏳ Оновлення..." : "🔄 Оновити з хмари"}</button>
      </div>
    `;

    body.innerHTML = `
      ${authBanner}
      ${cloudUsersError && !cloudUsersNeedAdmin ? `<div class="empty-inline-hint">⚠ Помилка хмари: ${st.escapeHtml(cloudUsersError)}</div>` : ""}
      <div class="admin-toolbar">
        <input type="search" id="admUserSearch" class="admin-inline-input" placeholder="Пошук (ім'я, email, тел., IP, пристрій, Google)..." />
        <span class="device-pill">Всього: ${list.length}</span>
      </div>
      ${list.map((u) => {
        const stInfo = resolveUserBanStatus(u);
        const uidKey = String(u.docId || u.id);
        const regLbl = authMethodLabel(u.authProvider);
        const loginLbl = authMethodLabel(u.lastLoginMethod || u.authProvider);
        const ipText = u.lastIp || u.registrationIp || "";
        const devText = u.deviceLabel || (u.deviceId ? u.deviceId.slice(0, 14) : "");
        const platBadge = u.platform === "ANDROID" ? "📱 Android" : (u.platform === "WEB" ? "💻 Web" : "");
        return `
          <div class="admin-row-card" data-u-row="${st.escapeHtml(uidKey)}">
            <div class="admin-row-main" data-u-view="${st.escapeHtml(uidKey)}">
              <div class="admin-row-title-line" style="flex-wrap:wrap;gap:6px;">
                <strong>${st.escapeHtml(u.fullName || "Без імені")}</strong>
                <span class="status-pill ${stInfo.pill}">${st.escapeHtml(stInfo.label)}</span>
                <span class="device-pill">${st.escapeHtml(regLbl)}</span>
                ${platBadge ? `<span class="device-pill">${st.escapeHtml(platBadge)}</span>` : ""}
                ${u._fromCloud ? `<span class="device-pill">☁️ Хмара</span>` : `<span class="device-pill">Лок.</span>`}
                ${stInfo.code !== "ACTIVE" && u.blockLinks ? `<span class="status-pill st-rejected">🔗 Посилання заборонено</span>` : ""}
              </div>
              <div class="admin-row-meta">
                ${st.escapeHtml(u.email || "—")}${u.phone ? " • " + st.escapeHtml(u.phone) : ""} • 🪙 ${Number(u.bonusPoints) || 0} • ${st.escapeHtml(u.region || "UA")}
              </div>
              <div class="admin-row-meta" style="font-size:0.8em;opacity:0.88;">
                Ост. вхід: <b>${st.escapeHtml(loginLbl)}</b>${u.lastLoginAt ? " (" + st.escapeHtml(fmtDate(u.lastLoginAt)) + ")" : ""}
                ${ipText ? ` • IP: <b>${st.escapeHtml(ipText)}</b>` : ""}
                ${devText ? ` • Пристрій: ${st.escapeHtml(devText)}` : ""}
              </div>
              ${stInfo.code !== "ACTIVE" && u.banReason ? `<div class="admin-row-meta" style="color:var(--danger,#d32f2f);">Причина: ${st.escapeHtml(u.banReason)}</div>` : ""}
            </div>
            <div class="admin-row-actions">
              <button class="secondary-btn" data-u-view="${st.escapeHtml(uidKey)}" type="button">Переглянути</button>
              ${stInfo.code !== "ACTIVE" ? `<button class="admin-toggle-btn is-on" data-u-unban="${st.escapeHtml(uidKey)}" type="button">✅ Дозволити</button>` : ""}
              <button class="secondary-btn" data-u-ban="${st.escapeHtml(uidKey)}" type="button">⛔ Бан / Доступ</button>
              <button class="secondary-btn" data-u-edit="${st.escapeHtml(uidKey)}" type="button">✏️ Ред.</button>
              <button class="danger-btn" data-u-del="${st.escapeHtml(uidKey)}" type="button">Видалити</button>
            </div>
          </div>
        `;
      }).join("") || `<div class="empty-inline-hint">${cloudUsersLoading ? "Завантаження з хмари..." : "Користувачів ще немає або нічого не знайдено."}</div>`}
    `;

    const gSlot = body.querySelector("#admGoogleAuthSlot");
    if (gSlot && typeof ctx.initWebGoogleSignIn === "function") {
      ctx.initWebGoogleSignIn(gSlot, 0);
    }
    const refBtn = body.querySelector("#admUsersRefreshBtn");
    if (refBtn) refBtn.onclick = () => refreshCloudUsers(ui, true);

    const searchEl = body.querySelector("#admUserSearch");
    searchEl.value = userSearch;
    searchEl.oninput = (e) => {
      userSearch = e.target.value;
      const pos = searchEl.selectionStart || userSearch.length;
      renderUsersSub(body, ctx, ui);
      const next = body.querySelector("#admUserSearch");
      if (next) { next.focus(); try { next.setSelectionRange(pos, pos); } catch (_) {} }
    };

    const findUser = (id) => allUsers.find((u) => String(u.docId || u.id) === String(id));
    body.querySelectorAll("[data-u-view]").forEach((el) => {
      el.onclick = () => {
        const u = findUser(el.dataset.uView);
        if (!u) return;
        const stInfo = resolveUserBanStatus(u);
        ui.openPreviewModal(u.fullName || "Користувач", [
          ["Статус", stInfo.label],
          ["Причина блокування", u.banReason || "—"],
          ["Блок посилань", u.blockLinks ? "Так (перегляд дозволено)" : "Ні"],
          ["Блок пристрою / IP", `${u.blockDevice ? "Пристрій ✓" : "Пристрій —"} / ${u.blockIp ? "IP ✓" : "IP —"}`],
          ["Email", u.email || "—"],
          ["Телефон", u.phone || "—"],
          ["Регіон", u.region || "UA"],
          ["Бонусні бали", String(Number(u.bonusPoints) || 0)],
          ["Титул", u.hunterBadge || "—"],
          ["Спосіб реєстрації", authMethodLabel(u.authProvider)],
          ["Останній вхід", `${authMethodLabel(u.lastLoginMethod || u.authProvider)}${u.lastLoginAt ? " • " + fmtDate(u.lastLoginAt) : ""}`],
          ["Платформа", u.platform || "—"],
          ["IP реєстрації", u.registrationIp || "—"],
          ["Останній IP", u.lastIp || "—"],
          ["Пристрій", u.deviceLabel || "—"],
          ["Device ID", u.deviceId || "—"],
          ["Зареєстровано", u.createdAt ? fmtDate(u.createdAt) : "—"]
        ]);
      };
    });

    body.querySelectorAll("[data-u-unban]").forEach((b) => {
      b.onclick = async () => {
        const u = findUser(b.dataset.uUnban);
        if (!u) return;
        if (CU && u.docId && CU.isAdminSignedIn()) {
          await CU.adminModerateUser(u, { allowLogin: true, banUntilMillis: 0 });
          await refreshCloudUsers(ui, true);
        }
        ctx.state.usersList = (ctx.state.usersList || []).map((x) =>
          String(x.docId || x.id) === String(u.docId || u.id)
            ? Object.assign({}, x, { isActive: true, banUntilMillis: 0, banReason: "", blockLinks: false, blockDevice: false, blockIp: false })
            : x
        );
        ctx.saveUsersList();
        ctx.showToast("Блокування знято, вхід і посилання дозволено");
        ui.rerender();
      };
    });

    body.querySelectorAll("[data-u-ban]").forEach((b) => {
      b.onclick = () => openUserBanModal(findUser(b.dataset.uBan), ctx, ui);
    });
    body.querySelectorAll("[data-u-edit]").forEach((b) => {
      b.onclick = () => openUserEditModal(findUser(b.dataset.uEdit), ctx, ui);
    });
    body.querySelectorAll("[data-u-del]").forEach((b) => {
      b.onclick = async () => {
        const u = findUser(b.dataset.uDel);
        if (!u) return;
        if (!window.confirm(`Видалити користувача «${u.fullName || u.email}»?`)) return;
        if (CU && u.docId && CU.isAdminSignedIn()) {
          await CU.adminDeleteUser(u);
          cloudUsers = cloudUsers.filter((x) => String(x.docId || x.id) !== String(u.docId || u.id));
        }
        ctx.state.usersList = (ctx.state.usersList || []).filter((x) => String(x.docId || x.id) !== String(u.docId || u.id));
        if (ctx.state.currentUser && String(ctx.state.currentUser.docId || ctx.state.currentUser.id) === String(u.docId || u.id)) {
          ctx.state.currentUser = null;
          localStorage.removeItem("yahalyava_current_user");
        }
        ctx.saveUsersList();
        ctx.showToast("Користувача видалено");
        ui.rerender();
      };
    });
  }

  function openUserBanModal(u, ctx, ui) {
    if (!u) return;
    const st = S();
    const CU = window.YaHalyavaCloudUsers;
    ui.openModal(`Доступ і блокування: ${u.fullName || "Користувач"}`, (mBody, close) => {
      mBody.innerHTML = `
        <div class="stack-sm">
          <div style="font-size:0.86em;opacity:0.85;">
            IP: <b>${st.escapeHtml(u.lastIp || u.registrationIp || "невідомо")}</b> • Пристрій: <b>${st.escapeHtml(u.deviceLabel || u.deviceId || "невідомо")}</b>
          </div>
          <label class="field-lbl">Оберіть строк обмеження</label>
          <select id="ubMode" class="form-input">
            <option value="unban">✅ Дозволити вхід (зняти всі блокування)</option>
            <option value="15m">⏳ Тимчасово — 15 хвилин</option>
            <option value="1h">⏳ Тимчасово — 1 година</option>
            <option value="24h" selected>⏳ Тимчасово — 24 години</option>
            <option value="7d">⏳ Тимчасово — 7 днів</option>
            <option value="30d">⏳ Тимчасово — 1 місяць (30 днів)</option>
            <option value="365d">⏳ Тимчасово — 1 рік (365 днів)</option>
            <option value="custom">🕒 Свій строк (вказати вручну)</option>
            <option value="perm">⛔ Заблокувати назавжди</option>
          </select>
          <div id="ubCustomRow" style="display:none;gap:8px;">
            <input id="ubCustomVal" class="form-input" type="number" min="1" value="1" style="flex:1;" />
            <select id="ubCustomUnit" class="form-input" style="flex:1;">
              <option value="hours">Годин</option>
              <option value="days" selected>Днів</option>
              <option value="months">Місяців</option>
              <option value="years">Років</option>
            </select>
          </div>
          <div id="ubOpts" class="stack-sm">
            <label style="display:flex;align-items:center;gap:8px;cursor:pointer;"><input type="checkbox" id="ubBlockDevice" checked /> <span>Заблокувати цей пристрій (Device ID)</span></label>
            <label style="display:flex;align-items:center;gap:8px;cursor:pointer;"><input type="checkbox" id="ubBlockIp" checked /> <span>Заблокувати цю IP-адресу</span></label>
            <label style="display:flex;align-items:center;gap:8px;cursor:pointer;"><input type="checkbox" id="ubBlockLinks" checked /> <span>Заборонити перехід по посиланнях (перегляд залишиться)</span></label>
            <label class="field-lbl" for="ubReason">Причина (видна користувачу)</label>
            <textarea id="ubReason" class="form-input" rows="2" placeholder="Наприклад: спам або порушення правил">${st.escapeHtml(u.banReason || "")}</textarea>
          </div>
          <div class="modal-actions">
            <button class="primary-btn" id="ubApplyBtn" type="button">Застосувати</button>
            <button class="secondary-btn" data-cm="1" type="button">Скасувати</button>
          </div>
        </div>
      `;
      const modeEl = mBody.querySelector("#ubMode");
      const customRow = mBody.querySelector("#ubCustomRow");
      const optsBox = mBody.querySelector("#ubOpts");
      const syncVis = () => {
        customRow.style.display = modeEl.value === "custom" ? "flex" : "none";
        optsBox.style.display = modeEl.value === "unban" ? "none" : "flex";
      };
      modeEl.onchange = syncVis;
      syncVis();
      mBody.querySelector("[data-cm]").onclick = close;
      mBody.querySelector("#ubApplyBtn").onclick = async () => {
        const mode = modeEl.value;
        const now = Date.now();
        let allowLogin = true;
        let banUntilMillis = 0;
        if (mode === "unban") { allowLogin = true; banUntilMillis = 0; }
        else if (mode === "15m") banUntilMillis = now + 15 * 60000;
        else if (mode === "1h") banUntilMillis = now + 3600000;
        else if (mode === "24h") banUntilMillis = now + 24 * 3600000;
        else if (mode === "7d") banUntilMillis = now + 7 * 86400000;
        else if (mode === "30d") banUntilMillis = now + 30 * 86400000;
        else if (mode === "365d") banUntilMillis = now + 365 * 86400000;
        else if (mode === "custom") {
          const n = Math.max(1, Number(mBody.querySelector("#ubCustomVal").value) || 1);
          const unit = mBody.querySelector("#ubCustomUnit").value;
          const mult = unit === "hours" ? 3600000 : unit === "days" ? 86400000 : unit === "months" ? 30 * 86400000 : 365 * 86400000;
          banUntilMillis = now + n * mult;
        } else if (mode === "perm") {
          allowLogin = false;
          banUntilMillis = 0;
        }
        const blockDevice = mode !== "unban" && mBody.querySelector("#ubBlockDevice").checked;
        const blockIp = mode !== "unban" && mBody.querySelector("#ubBlockIp").checked;
        const blockLinks = mode !== "unban" && mBody.querySelector("#ubBlockLinks").checked;
        const reason = mode === "unban" ? "" : mBody.querySelector("#ubReason").value.trim();

        if (CU && CU.isAdminSignedIn() && u.docId) {
          const r = await CU.adminModerateUser(u, { allowLogin, banUntilMillis, blockDevice, blockIp, blockLinks, reason });
          if (!r.ok) {
            ctx.showToast("Помилка збереження в хмарі: " + (r.error || ""));
            return;
          }
          await refreshCloudUsers(ui, true);
        }
        ctx.state.usersList = (ctx.state.usersList || []).map((x) =>
          String(x.docId || x.id) === String(u.docId || u.id)
            ? Object.assign({}, x, { isActive: allowLogin, banUntilMillis, banReason: reason, blockDevice, blockIp, blockLinks })
            : x
        );
        ctx.saveUsersList();
        ctx.showToast(mode === "unban" ? "Блокування знято" : "Обмеження застосовано (вхід, пристрій, IP, посилання)");
        close();
        ui.rerender();
      };
    });
  }

  function openUserEditModal(u, ctx, ui) {
    if (!u) return;
    const st = S();
    const CU = window.YaHalyavaCloudUsers;
    ui.openModal("Редагувати користувача", (mBody, close) => {
      mBody.innerHTML = `
        <div class="form-grid">
          <div class="form-field"><label for="euName">Ім'я</label><input id="euName" type="text" value="${st.escapeHtml(u.fullName || "")}" /></div>
          <div class="form-field"><label for="euEmail">Email</label><input id="euEmail" type="email" value="${st.escapeHtml(u.email || "")}" /></div>
          <div class="form-field"><label for="euPhone">Телефон</label><input id="euPhone" type="tel" value="${st.escapeHtml(u.phone || "")}" /></div>
          <div class="form-field"><label for="euReg">Регіон</label><input id="euReg" type="text" value="${st.escapeHtml(u.region || "UA")}" /></div>
          <div class="form-field"><label for="euPts">Бонусні бали</label><input id="euPts" type="number" min="0" value="${Number(u.bonusPoints) || 0}" /></div>
          <div class="form-field"><label for="euBadge">Титул</label><input id="euBadge" type="text" value="${st.escapeHtml(u.hunterBadge || "")}" /></div>
        </div>
        <div class="modal-actions">
          <button class="primary-btn" id="euSave" type="button">Зберегти</button>
          <button class="secondary-btn" data-cm="1" type="button">Скасувати</button>
        </div>
      `;
      mBody.querySelector("[data-cm]").onclick = close;
      mBody.querySelector("#euSave").onclick = async () => {
        const updates = {
          fullName: mBody.querySelector("#euName").value.trim() || u.fullName,
          email: mBody.querySelector("#euEmail").value.trim().toLowerCase(),
          phone: mBody.querySelector("#euPhone").value.trim(),
          region: mBody.querySelector("#euReg").value.trim() || "UA",
          bonusPoints: Math.max(0, Number(mBody.querySelector("#euPts").value) || 0),
          hunterBadge: mBody.querySelector("#euBadge").value.trim()
        };
        if (CU && CU.isAdminSignedIn() && u.docId) {
          await CU.adminUpdateUserProfile(u, updates);
          await refreshCloudUsers(ui, true);
        }
        ctx.state.usersList = (ctx.state.usersList || []).map((x) =>
          String(x.docId || x.id) === String(u.docId || u.id) ? Object.assign({}, x, updates) : x
        );
        if (ctx.state.currentUser && String(ctx.state.currentUser.docId || ctx.state.currentUser.id) === String(u.docId || u.id)) {
          ctx.state.currentUser = Object.assign({}, ctx.state.currentUser, updates);
          ctx.writeJsonStorage("yahalyava_current_user", ctx.state.currentUser);
        }
        ctx.saveUsersList();
        ctx.showToast("Профіль користувача оновлено");
        close();
        ui.rerender();
      };
    });
  }

  function renderAdvertisersSub(body, ctx, ui) {
    const st = S();
    const list = st.local.advertisers || [];
    body.innerHTML = `
      <div class="admin-toolbar">
        <button class="primary-btn" id="addAdvBtn" type="button">+ Додати рекламодавця</button>
      </div>
      ${list.map((a) => {
        const active = a.isActive !== false;
        return `
          <div class="admin-row-card">
            <div class="admin-row-main" data-a-view="${st.escapeHtml(a.id)}">
              <div class="admin-row-title-line">
                <strong>${st.escapeHtml(a.companyName)}</strong>
                <span class="status-pill ${active ? "st-resolved" : "st-rejected"}">${active ? "Активний" : "Вимкнено"}</span>
              </div>
              <div class="admin-row-meta">${st.escapeHtml(a.email || "—")}${a.phone ? " • " + st.escapeHtml(a.phone) : ""}${a.messengerHandle ? " • " + st.escapeHtml(a.messengerHandle) : ""}</div>
            </div>
            <div class="admin-row-actions">
              <button class="secondary-btn" data-a-view="${st.escapeHtml(a.id)}" type="button">Переглянути</button>
              <button class="admin-toggle-btn ${active ? "is-on" : ""}" data-a-tog="${st.escapeHtml(a.id)}" type="button">${active ? "Блокувати" : "Дозволити"}</button>
              <button class="secondary-btn" data-a-edit="${st.escapeHtml(a.id)}" type="button">✏️ Ред.</button>
              <button class="danger-btn" data-a-del="${st.escapeHtml(a.id)}" type="button">Видалити</button>
            </div>
          </div>
        `;
      }).join("") || `<div class="empty-inline-hint">Список рекламодавців порожній.</div>`}
    `;

    body.querySelector("#addAdvBtn").onclick = () => openAdvertiserModal(null, ctx, ui);
    const find = (id) => list.find((x) => x.id === id);
    body.querySelectorAll("[data-a-view]").forEach((el) => {
      el.onclick = () => {
        const a = find(el.dataset.aView);
        if (!a) return;
        ui.openPreviewModal(a.companyName, [
          ["Email", a.email || "—"],
          ["Телефон", a.phone || "—"],
          ["Месенджер", a.messengerHandle || "—"],
          ["Нотатка", a.notes || "—"],
          ["Статус", a.isActive !== false ? "Активний" : "Вимкнено"]
        ]);
      };
    });
    body.querySelectorAll("[data-a-tog]").forEach((b) => {
      b.onclick = () => {
        const a = find(b.dataset.aTog);
        if (!a) return;
        st.upsertInLocal("advertisers", "id", Object.assign({}, a, { isActive: a.isActive === false }));
        ui.rerender();
      };
    });
    body.querySelectorAll("[data-a-edit]").forEach((b) => {
      b.onclick = () => openAdvertiserModal(find(b.dataset.aEdit), ctx, ui);
    });
    body.querySelectorAll("[data-a-del]").forEach((b) => {
      b.onclick = () => {
        st.removeFromLocal("advertisers", "id", b.dataset.aDel);
        ctx.showToast("Рекламодавця видалено");
        ui.rerender();
      };
    });
  }

  function openAdvertiserModal(item, ctx, ui) {
    const st = S();
    ui.openModal(item ? "Редагувати рекламодавця" : "Новий рекламодавець", (mBody, close) => {
      mBody.innerHTML = `
        <div class="form-grid">
          <div class="form-field"><label for="avComp">Компанія / Бренд *</label><input id="avComp" type="text" value="${st.escapeHtml(item ? item.companyName : "")}" /></div>
          <div class="form-field"><label for="avEmail">Email</label><input id="avEmail" type="email" value="${st.escapeHtml(item ? (item.email || "") : "")}" /></div>
          <div class="form-field"><label for="avPhone">Телефон</label><input id="avPhone" type="tel" value="${st.escapeHtml(item ? (item.phone || "") : "")}" /></div>
          <div class="form-field"><label for="avMsg">Telegram / Месенджер</label><input id="avMsg" type="text" value="${st.escapeHtml(item ? (item.messengerHandle || "") : "")}" placeholder="@username" /></div>
        </div>
        <div class="form-field"><label for="avNotes">Нотатка</label><textarea id="avNotes" rows="2">${st.escapeHtml(item ? (item.notes || "") : "")}</textarea></div>
        <div class="modal-actions">
          <button class="primary-btn" id="avSave" type="button">Зберегти</button>
          <button class="secondary-btn" data-cm="1" type="button">Скасувати</button>
        </div>
      `;
      mBody.querySelector("[data-cm]").onclick = close;
      mBody.querySelector("#avSave").onclick = () => {
        const companyName = mBody.querySelector("#avComp").value.trim();
        if (!companyName) { ctx.showToast("Вкажіть назву компанії"); return; }
        st.upsertInLocal("advertisers", "id", {
          id: item ? item.id : st.makeId("adv"),
          companyName,
          email: mBody.querySelector("#avEmail").value.trim(),
          phone: mBody.querySelector("#avPhone").value.trim(),
          messengerHandle: mBody.querySelector("#avMsg").value.trim(),
          notes: mBody.querySelector("#avNotes").value.trim(),
          isActive: item ? item.isActive !== false : true,
          createdAt: item ? (item.createdAt || Date.now()) : Date.now()
        });
        ctx.showToast("Рекламодавця збережено");
        close();
        ui.rerender();
      };
    });
  }

  function renderSubmissionsSub(body, ctx, ui) {
    const st = S();
    const list = st.local.submissions || [];
    const statusLabels = { PENDING: "На перевірці", APPROVED: "Опубліковано", REJECTED: "Відхилено" };
    body.innerHTML = list.map((s) => {
      const status = s.status || "PENDING";
      return `
        <div class="admin-row-card">
          <div class="admin-row-main" data-s-view="${st.escapeHtml(s.id)}">
            <div class="admin-row-title-line">
              <strong>${st.escapeHtml(s.title)}</strong>
              <span class="status-pill st-${st.escapeHtml(status.toLowerCase())}">${st.escapeHtml(statusLabels[status] || status)}</span>
            </div>
            <div class="admin-row-meta">Від: ${st.escapeHtml(s.authorName || "Користувач")}${s.promoCode ? " • " + st.escapeHtml(s.promoCode) : ""} • ${fmtDate(s.createdAt)}</div>
          </div>
          <div class="admin-row-actions">
            <button class="secondary-btn" data-s-view="${st.escapeHtml(s.id)}" type="button">Переглянути</button>
            ${status !== "APPROVED" ? `<button class="primary-btn" data-s-app="${st.escapeHtml(s.id)}" type="button">✓ Схвалити</button>` : ""}
            ${status === "PENDING" ? `<button class="secondary-btn" data-s-rej="${st.escapeHtml(s.id)}" type="button">Відхилити</button>` : ""}
            <button class="danger-btn" data-s-del="${st.escapeHtml(s.id)}" type="button">Видалити</button>
          </div>
        </div>
      `;
    }).join("") || `<div class="empty-inline-hint">Заявок від користувачів поки немає. Вони потрапляють сюди з «Кабінету користувача → Запропонувати акцію».</div>`;

    const find = (id) => list.find((x) => x.id === id);
    body.querySelectorAll("[data-s-view]").forEach((el) => {
      el.onclick = () => {
        const s = find(el.dataset.sView);
        if (!s) return;
        ctx.openDealModal({
          title: s.title,
          summary: s.summary || s.description || "",
          description: s.description || s.summary || s.title,
          brandName: `${s.authorName || "Користувач"} • Заявка`,
          promoCode: s.promoCode || "",
          targetUrl: st.safeUrl(s.targetUrl) || "",
          isLinkApproved: false,
          imageUri: "assets/img_hero_promo_1796315687994.jpg",
          expiresAtLabel: "На модерації"
        });
      };
    });
    body.querySelectorAll("[data-s-app]").forEach((b) => {
      b.onclick = () => {
        const s = find(b.dataset.sApp);
        if (!s) return;
        const now = Date.now();
        st.upsertInLocal("submissions", "id", Object.assign({}, s, { status: "APPROVED", approvedAt: now }));
        const allApproved = (st.local.submissions || []).filter((x) => x && x.status === "APPROVED" && String(x.authorName || "").trim());
        const weekAgo = now - 7 * 24 * 60 * 60 * 1000;
        const pool = allApproved.filter((x) => Number(x.approvedAt || x.createdAt || 0) >= weekAgo);
        const targetName = String(s.authorName || "Користувач").trim();
        const myCount = pool.filter((x) => String(x.authorName || "").trim() === targetName).length;
        let maxCount = myCount;
        const tally = new Map();
        pool.forEach((x) => {
          const n = String(x.authorName || "").trim();
          const c = (tally.get(n) || 0) + 1;
          tally.set(n, c);
          if (c > maxCount) maxCount = c;
        });
        const isLeader = myCount > 0 && myCount === maxCount;
        ctx.publishDealFromSubmission({
          syncKey: `user_deal_${now}`,
          title: s.title,
          summary: s.summary || s.description || `Пропозиція від ${targetName}`,
          description: s.description || s.summary || s.title,
          category: s.category || "GUTSCHEINE",
          badge: s.category === "GRATISPROBEN" ? "GRATIS" : "NEU",
          brandName: isLeader ? `🏆 Мисливець тижня • ${targetName}` : `${targetName} • Спільнота`,
          promoCode: String(s.promoCode || "").toUpperCase(),
          targetUrl: st.safeUrl(s.targetUrl) || "https://yahalyva.pp.ua",
          imageUri: "assets/img_hero_promo_1796315687994.jpg",
          expiresAtLabel: "Від користувача",
          isFeatured: false,
          isPublished: true
        });
        ctx.showToast(isLeader
          ? `Заявку схвалено! ${targetName} — 🏆 Мисливець тижня!`
          : "Заявку схвалено та опубліковано в стрічці!");
        ui.rerender();
      };
    });
    body.querySelectorAll("[data-s-rej]").forEach((b) => {
      b.onclick = () => {
        const s = find(b.dataset.sRej);
        if (!s) return;
        st.upsertInLocal("submissions", "id", Object.assign({}, s, { status: "REJECTED" }));
        ctx.showToast("Заявку відхилено");
        ui.rerender();
      };
    });
    body.querySelectorAll("[data-s-del]").forEach((b) => {
      b.onclick = () => {
        st.removeFromLocal("submissions", "id", b.dataset.sDel);
        ui.rerender();
      };
    });
  }

  function renderGiveawaysSub(body, ctx, ui) {
    const st = S();
    const list = st.getGiveaways();
    const allEntries = st.local.giveawayEntries || [];
    body.innerHTML = `
      <div class="admin-toolbar">
        <button class="primary-btn" id="addGwBtn" type="button">+ Створити розіграш</button>
      </div>
      ${list.map((g) => {
        const key = g.syncKey || g.id;
        const active = g.isActive !== false;
        const count = allEntries.filter((e) => e.giveawayKey === key).length;
        return `
          <div class="admin-row-card">
            <div class="admin-row-main" data-g-view="${st.escapeHtml(key)}">
              <div class="admin-row-title-line">
                <strong>${st.escapeHtml(g.emoji || "🎁")} ${st.escapeHtml(g.title)}</strong>
                <span class="status-pill ${active ? "st-resolved" : "st-rejected"}">${active ? "Активний" : "Вимкнено"}</span>
                <span class="device-pill">${count} учасн.</span>
              </div>
              <div class="admin-row-meta">${st.escapeHtml(g.drawDateLabel || "Без дати")}${g.winnerName ? " • 🏆 " + st.escapeHtml(g.winnerName) : ""}</div>
            </div>
            <div class="admin-row-actions">
              <button class="secondary-btn" data-g-view="${st.escapeHtml(key)}" type="button">Переглянути</button>
              <button class="primary-btn" data-g-draw="${st.escapeHtml(key)}" type="button">🎲 Обрати переможця</button>
              <button class="admin-toggle-btn ${active ? "is-on" : ""}" data-g-tog="${st.escapeHtml(key)}" type="button">${active ? "Увімк." : "Вимк."}</button>
              <button class="secondary-btn" data-g-edit="${st.escapeHtml(key)}" type="button">✏️ Ред.</button>
              <button class="danger-btn" data-g-del="${st.escapeHtml(key)}" type="button">Видалити</button>
            </div>
          </div>
        `;
      }).join("") || `<div class="empty-inline-hint">Розіграшів ще немає.</div>`}
    `;

    body.querySelector("#addGwBtn").onclick = () => openGiveawayModal(null, ctx, ui);
    const find = (k) => list.find((g) => (g.syncKey || g.id) === k);
    body.querySelectorAll("[data-g-view]").forEach((el) => {
      el.onclick = () => {
        const g = find(el.dataset.gView);
        if (!g) return;
        const key = g.syncKey || g.id;
        const entries = allEntries.filter((e) => e.giveawayKey === key);
        const extra = document.createElement("div");
        extra.className = "stack-sm";
        extra.innerHTML = `
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
            <strong>Учасники (${entries.length})</strong>
            ${entries.length ? `<button class="secondary-btn" id="copyGwContacts" type="button">Копіювати контакти</button>` : ""}
          </div>
          ${entries.map((e) => `<div class="tool-result-item"><strong>${st.escapeHtml(e.userName)}</strong><span style="font-size:0.84em;color:var(--text-muted);">${st.escapeHtml(e.contactInfo || e.userEmail || "")}</span></div>`).join("") || `<span style="color:var(--text-muted);font-size:0.86em;">Поки немає заявок.</span>`}
        `;
        const cpBtn = extra.querySelector("#copyGwContacts");
        if (cpBtn) {
          cpBtn.onclick = () => ui.copyText(entries.map((e) => `${e.userName} <${e.contactInfo || e.userEmail}>`).join("\n"), "Контакти учасників скопійовано");
        }
        ui.openPreviewModal(`${g.emoji || "🎁"} ${g.title}`, [
          ["Приз", g.prizeDescription || "—"],
          ["Дата розіграшу", g.drawDateLabel || "—"],
          ["Мін. балів", String(Number(g.minPointsRequired) || 0)],
          ["Переможець", g.winnerName || "Ще не обрано"]
        ], extra);
      };
    });
    body.querySelectorAll("[data-g-draw]").forEach((b) => {
      b.onclick = () => {
        const g = find(b.dataset.gDraw);
        if (!g) return;
        const key = g.syncKey || g.id;
        const entries = allEntries.filter((e) => e.giveawayKey === key);
        if (!entries.length) { ctx.showToast("Ще немає учасників для розіграшу"); return; }
        const winner = entries[Math.floor(Math.random() * entries.length)];
        const winnerLabel = `${winner.userName} (${winner.contactInfo || winner.userEmail || ""})`;
        st.upsertInLocal("giveaways", "syncKey", Object.assign({}, g, { syncKey: key, winnerName: winnerLabel }), "hiddenGiveaways");
        ctx.showToast(`🏆 Переможець: ${winner.userName}!`);
        ui.rerender();
      };
    });
    body.querySelectorAll("[data-g-tog]").forEach((b) => {
      b.onclick = () => {
        const g = find(b.dataset.gTog);
        if (!g) return;
        const key = g.syncKey || g.id;
        st.upsertInLocal("giveaways", "syncKey", Object.assign({}, g, { syncKey: key, isActive: g.isActive === false }), "hiddenGiveaways");
        ui.rerender();
      };
    });
    body.querySelectorAll("[data-g-edit]").forEach((b) => {
      b.onclick = () => openGiveawayModal(find(b.dataset.gEdit), ctx, ui);
    });
    body.querySelectorAll("[data-g-del]").forEach((b) => {
      b.onclick = () => {
        st.removeFromLocal("giveaways", "syncKey", b.dataset.gDel, "hiddenGiveaways");
        ui.scheduleAutoPublish();
        ctx.showToast("Розіграш видалено");
        ui.rerender();
      };
    });
  }

  function openGiveawayModal(item, ctx, ui) {
    const st = S();
    ui.openModal(item ? "Редагувати розіграш" : "Новий розіграш", (mBody, close) => {
      mBody.innerHTML = `
        <div class="form-grid">
          <div class="form-field"><label for="gwTitle">Назва *</label><input id="gwTitle" type="text" value="${st.escapeHtml(item ? item.title : "")}" /></div>
          <div class="form-field"><label for="gwEmoji">Емодзі</label><input id="gwEmoji" type="text" value="${st.escapeHtml(item ? (item.emoji || "🎁") : "🎁")}" /></div>
          <div class="form-field"><label for="gwDate">Дата / термін</label><input id="gwDate" type="text" value="${st.escapeHtml(item ? (item.drawDateLabel || "") : "")}" placeholder="До 31.12.2026" /></div>
          <div class="form-field"><label for="gwPts">Мін. балів для участі</label><input id="gwPts" type="number" min="0" value="${Number(item ? item.minPointsRequired : 0) || 0}" /></div>
        </div>
        <div class="form-field"><label for="gwPrize">Опис призу</label><textarea id="gwPrize" rows="2">${st.escapeHtml(item ? (item.prizeDescription || "") : "")}</textarea></div>
        <label class="admin-check-line"><input type="checkbox" id="gwActive" ${!item || item.isActive !== false ? "checked" : ""} /> Активний</label>
        <div class="modal-actions">
          <button class="primary-btn" id="gwSave" type="button">Зберегти</button>
          <button class="secondary-btn" data-cm="1" type="button">Скасувати</button>
        </div>
      `;
      mBody.querySelector("[data-cm]").onclick = close;
      mBody.querySelector("#gwSave").onclick = () => {
        const title = mBody.querySelector("#gwTitle").value.trim();
        if (!title) { ctx.showToast("Вкажіть назву розіграшу"); return; }
        const syncKey = item ? (item.syncKey || item.id) : st.makeId("web_gw");
        st.upsertInLocal("giveaways", "syncKey", {
          syncKey,
          title,
          emoji: mBody.querySelector("#gwEmoji").value.trim() || "🎁",
          drawDateLabel: mBody.querySelector("#gwDate").value.trim(),
          minPointsRequired: Math.max(0, Number(mBody.querySelector("#gwPts").value) || 0),
          prizeDescription: mBody.querySelector("#gwPrize").value.trim(),
          winnerName: item ? (item.winnerName || "") : "",
          isActive: mBody.querySelector("#gwActive").checked,
          createdAt: item ? (item.createdAt || Date.now()) : Date.now()
        }, "hiddenGiveaways");
        ui.scheduleAutoPublish();
        ctx.showToast("Розіграш збережено");
        close();
        ui.rerender();
      };
    });
  }

  /* =========================================================
     TAB 5: SETTINGS (Holidays, Announcement, GitHub Sync, Password)
     ========================================================= */
  function renderSettingsTab(panel, ctx, ui) {
    const st = S();
    const customHolidays = st.getCustomHolidays();
    const ann = ctx.state.announcement || { title: "", message: "", targetUrl: "https://yahalyva.pp.ua", isActive: false };
    const cfgEmail = (ctx.state.webAdminConfig && ctx.state.webAdminConfig.email) || "yarovoycoffe@gmail.com";
    const hasToken = Boolean(ui.getGitHubToken());
    const pubStatus = ui.getPublishStatus();
    const adCfg = st.getAdConfig ? st.getAdConfig() : { googleAdsEnabled: true, feedInterval: 3, mixMode: "ALTERNATE", maxGoogleInFeed: 4, webInFeedSlotId: "", webDetailSlotId: "", androidNativeUnitId: "" };
    const ygCfg = st.getYaGameConfig ? st.getYaGameConfig() : { gamezopEnabled: false, gamezopUrl: "", gamezopTitle: "" };
    const fbApi = window.YaHalyavaFacebook;
    const fbCfg = fbApi ? fbApi.getConfig() : { enabled: false, pageUrl: "", groupUrl: "", defaultHashtags: "#YaHalyava #ХаляваUA #Промокоди", includeDeals: true, includeAid: true, includeYaTech: true, includeYaGame: true };
    const fbRssUrl = fbApi ? fbApi.RSS_FB_URL : "https://yahalyva.pp.ua/rss-facebook.xml";
    const hiddenCount = (ctx.state.hiddenDealKeys || []).length + (st.local.hiddenAds || []).length + (st.local.hiddenMenu || []).length + (st.local.hiddenGiveaways || []).length;

    panel.innerHTML = `
      <div class="device-guide-box stack-sm" id="adminSyncSection">
        <h3 style="margin:0;">☁️ Синхронізація (ПК ↔ Смартфон)</h3>
        <p style="margin:0;color:var(--text-muted);font-size:0.86em;">
          Зміни зберігаються спочатку у цьому браузері. Щоб оновити сайт для всіх і надіслати <strong>акції, рекламу, меню, розіграші та оголошення</strong> на смартфони — опублікуйте <code>portal-feed.json</code> у GitHub або завантажте файл вручну.
        </p>
        <div class="admin-toolbar">
          <button class="secondary-btn" id="stDlFeedBtn" type="button">⬇ Завантажити portal-feed.json</button>
          <button class="secondary-btn" id="stCopyFeedBtn" type="button"><svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:-2px;margin-right:4px;" aria-hidden="true"><rect x="9" y="9" width="13" height="13" rx="2"></rect><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"></path></svg>Скопіювати JSON</button>
          <label class="secondary-btn" style="cursor:pointer;">
            ⬆ Імпорт JSON
            <input id="stImportFeedInput" type="file" accept=".json,application/json" style="display:none;" />
          </label>
          <a class="secondary-btn" href="https://github.com/${st.GITHUB_OWNER}/${st.GITHUB_REPO}/edit/${st.GITHUB_BRANCH}/portal-feed.json" target="_blank" rel="noopener noreferrer">Відкрити на GitHub ↗</a>
        </div>
        <div class="menu-sub-divider"></div>
        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;">
          <strong>Опублікувати в GitHub (сайт ↔ додаток Android)</strong>
          ${hasToken ? `<span class="status-pill st-resolved">${ui.getRememberGitHubToken() ? "Збережено в цьому браузері" : "Токен у пам'яті вкладки"}</span>` : ""}
        </div>
        <div class="chat-input-row" style="flex-wrap:wrap;">
          <input id="ghTokenInput" type="password" autocomplete="off" spellcheck="false" placeholder="GitHub Token (Contents: Read and write)" style="min-width:220px;" />
          <button class="primary-btn" id="ghPublishBtn" type="button">🚀 Опублікувати в GitHub</button>
          ${hasToken ? `<button class="secondary-btn" id="ghClearTokBtn" type="button">Очистити токен</button>` : ""}
        </div>
        <div class="admin-toolbar" style="gap:14px;flex-wrap:wrap;">
          <label class="admin-check-line"><input type="checkbox" id="ghRememberChk" ${ui.getRememberGitHubToken() ? "checked" : ""} /> Запам'ятати токен у цьому браузері</label>
          <label class="admin-check-line"><input type="checkbox" id="ghAutoPubChk" ${ui.getAutoPublishEnabled() ? "checked" : ""} /> Автоматично публікувати правки в GitHub</label>
        </div>
        <small style="color:var(--text-muted);">Не вмикайте «Запам'ятати» на чужих комп'ютерах. З увімкненою авто-публікацією зміни одразу відправляються на GitHub, сайт і в додаток Android.</small>
        <div id="ghPublishStatus" style="font-size:0.86em;"></div>
      </div>

      <div class="device-guide-box stack-sm" id="adminQuickToolsSection">
        <h3 style="margin:0;">🧰 Інструменти адміна</h3>
        <p style="margin:0;font-size:0.84em;color:var(--text-muted);">Рекомендований розмір банера: <strong>1200×630</strong> (JPG / WebP до 300 КБ). Видно лише адміну.</p>
        <div class="btn-row" style="flex-wrap:wrap;gap:8px;">
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://www.canva.com/" target="_blank" rel="noopener noreferrer">🎨 Canva</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://www.capcut.com/" target="_blank" rel="noopener noreferrer">🎬 CapCut</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://squoosh.app/" target="_blank" rel="noopener noreferrer">⚡ Squoosh</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://www.remove.bg/" target="_blank" rel="noopener noreferrer">✂️ Remove.bg</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://www.virustotal.com/" target="_blank" rel="noopener noreferrer">🛡️ VirusTotal</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://urlscan.io/" target="_blank" rel="noopener noreferrer">🔍 URLScan.io</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://search.google.com/search-console" target="_blank" rel="noopener noreferrer">🔎 Search Console</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://www.bing.com/webmasters" target="_blank" rel="noopener noreferrer">🌐 Bing Webmaster</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://dashboard.uptimerobot.com/monitors" target="_blank" rel="noopener noreferrer">🟢 UptimeRobot</a>
          <!-- Microsoft Clarity admin links (rollback 13-52) -->
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://clarity.microsoft.com/projects/view/zx1a2awawi/" target="_blank" rel="noopener noreferrer">📊 Clarity Web</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://clarity.microsoft.com/projects/view/zx1p995pms/" target="_blank" rel="noopener noreferrer">📱 Clarity App</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://dash.cloudflare.com/?to=/:account/web-analytics" target="_blank" rel="noopener noreferrer">☁️ Cloudflare</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://yahalyva.pp.ua/rss.xml" target="_blank" rel="noopener noreferrer"><svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" style="margin-right:4px;" aria-hidden="true"><path d="M4 11a9 9 0 0 1 9 9"></path><path d="M4 4a16 16 0 0 1 16 16"></path><circle cx="5" cy="19" r="1"></circle></svg>RSS</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://t.me/yahalyavaua" target="_blank" rel="noopener noreferrer">Telegram @yahalyavaua</a>
        </div>
      </div>

      <div class="device-guide-box stack-sm" id="adminRssToolsSection">
        <h3 style="margin:0;display:flex;align-items:center;gap:6px;"><svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#FF5722" stroke-width="2" aria-hidden="true"><path d="M4 11a9 9 0 0 1 9 9"></path><path d="M4 4a16 16 0 0 1 16 16"></path><circle cx="5" cy="19" r="1"></circle></svg>RSS-стрічка та імпорт (з замком)</h3>
        <p style="margin:0;font-size:0.84em;color:var(--text-muted);">🔒 Усі імпортовані акції отримують <strong>заблоковане посилання</strong> — користувачі не зможуть перейти, доки ви не відредагуєте й не схвалите їх. У вихідний <code>rss.xml</code> неперевірені посилання також не потрапляють.</p>
        <div class="btn-row" style="flex-wrap:wrap;gap:8px;">
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="rss.xml" target="_blank" rel="noopener noreferrer"><svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" style="margin-right:4px;" aria-hidden="true"><path d="M4 11a9 9 0 0 1 9 9"></path><path d="M4 4a16 16 0 0 1 16 16"></path><circle cx="5" cy="19" r="1"></circle></svg>Відкрити наш rss.xml</a>
          <button class="secondary-btn" id="rssCopyOwnBtn" type="button"><svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:-2px;margin-right:4px;" aria-hidden="true"><rect x="9" y="9" width="13" height="13" rx="2"></rect><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"></path></svg>Копіювати посилання RSS</button>
        </div>
        <div class="form-field">
          <label for="rssUrlInput">URL зовнішньої RSS/Atom-стрічки</label>
          <input id="rssUrlInput" type="url" placeholder="https://promoter.in.ua/feed/" value="${st.escapeHtml((function(){ try { const saved = localStorage.getItem("yahalyava_last_rss_url") || ""; return /pravda\.com\.ua/i.test(saved) ? "https://promoter.in.ua/feed/" : (saved || "https://promoter.in.ua/feed/"); } catch (e) { return "https://promoter.in.ua/feed/"; } })())}" />
        </div>
        <div class="form-field">
          <label for="rssRawXmlInput">Або вставте XML-код стрічки вручну (якщо сайт блокує браузер через CORS)</label>
          <textarea id="rssRawXmlInput" rows="3" placeholder="&lt;rss&gt;...&lt;/rss&gt;"></textarea>
        </div>
        <label class="admin-check-line"><input type="checkbox" id="rssPubLockedChk" /> Одразу показувати в стрічці з замком 🔒 (інакше — схована чернетка)</label>
        <div class="btn-row" style="flex-wrap:wrap;gap:8px;">
          <button class="primary-btn" id="rssImportBtn" type="button">📥 Імпортувати RSS (з замком)</button>
          <button class="secondary-btn" id="rssPresetPromoterBtn" type="button">🎁 Підставити Promoter.in.ua</button>
          <button class="secondary-btn" id="rssPresetTo4kaBtn" type="button"><svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:-2px;margin-right:4px;" aria-hidden="true"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path></svg>Підставити новини допомоги</button>
          <button class="secondary-btn" id="rssClearDraftsBtn" type="button">Видалити чернетки RSS</button>
        </div>
        <div id="rssImportStatus" style="font-size:0.86em;color:var(--text-muted);"></div>
      </div>

      <div class="device-guide-box stack-sm" id="adminFacebookSection" style="border-color:rgba(24,119,242,0.4);">
        <h3 style="margin:0;display:flex;align-items:center;gap:7px;"><svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><rect x="2" y="2" width="20" height="20" rx="5" fill="#1877F2"></rect><path d="M15 8h-1.8c-.7 0-1.2.5-1.2 1.2V11h3l-.4 2.8H12V20H9.2v-6.2H7V11h2.2V8.8C9.2 6.8 10.6 5.4 12.8 5.4c1 0 1.9.1 2.2.2V8z" fill="#FFFFFF"></path></svg>Facebook (Meta) — Автопостинг і прив'язана група</h3>
        <p style="margin:0;font-size:0.84em;color:var(--text-muted);">
          Meta дозволяє автопостинг лише на <strong>публічні Сторінки (Facebook Page)</strong>. Підключіть стрічку <code>rss-facebook.xml</code> у Make.com або Zapier — усі 4 розділи публікуватимуться автоматично, а у <strong>прив'язану Групу</strong> можна копіювати пост в один клік.
        </p>
        <div class="btn-row" style="flex-wrap:wrap;gap:8px;">
          <button class="primary-btn" id="fbCopyRssBtn" type="button"><svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:-2px;margin-right:4px;" aria-hidden="true"><rect x="9" y="9" width="13" height="13" rx="2"></rect><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"></path></svg>Копіювати RSS для Facebook</button>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="rss-facebook.xml" target="_blank" rel="noopener noreferrer"><svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" style="margin-right:4px;" aria-hidden="true"><path d="M4 11a9 9 0 0 1 9 9"></path><path d="M4 4a16 16 0 0 1 16 16"></path><circle cx="5" cy="19" r="1"></circle></svg>Відкрити rss-facebook.xml</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://www.make.com/en" target="_blank" rel="noopener noreferrer">⚙ Make.com</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://zapier.com/apps/rss/integrations/facebook-pages" target="_blank" rel="noopener noreferrer">⚡ Zapier</a>
        </div>
        <div style="font-size:0.8em;color:var(--text-muted);background:var(--surface-alt);border:1px solid var(--outline);border-radius:10px;padding:8px 10px;line-height:1.45;">
          <strong>Пам'ятка полів у Make / Zapier:</strong><br />
          Feed URL: <code>${st.escapeHtml(fbRssUrl)}</code> • Message ← <code>description</code> • Link ← <code>link</code> • Photo ← <code>enclosure / media:content</code>
        </div>
        <label class="admin-check-line"><input type="checkbox" id="fbEnabledChk" ${fbCfg.enabled ? "checked" : ""} /> Показувати посилання Facebook відвідувачам у списку соцмереж</label>
        <div class="form-grid">
          <div class="form-field">
            <label for="fbPageUrlInput">URL публічної Сторінки Facebook (HTTPS)</label>
            <input id="fbPageUrlInput" type="url" value="${st.escapeHtml(fbCfg.pageUrl || "")}" placeholder="https://www.facebook.com/YaHalyava" />
          </div>
          <div class="form-field">
            <label for="fbGroupUrlInput">URL прив'язаної Групи Facebook (HTTPS)</label>
            <input id="fbGroupUrlInput" type="url" value="${st.escapeHtml(fbCfg.groupUrl || "")}" placeholder="https://www.facebook.com/groups/yahalyava" />
          </div>
        </div>
        <div class="form-field">
          <label for="fbTagsInput">Додаткові хештеги за замовчуванням</label>
          <input id="fbTagsInput" type="text" maxlength="180" value="${st.escapeHtml(fbCfg.defaultHashtags || "")}" placeholder="#YaHalyava #ХаляваUA #Промокоди" />
        </div>
        <div class="btn-row" style="flex-wrap:wrap;gap:12px;">
          <label class="admin-check-line"><input type="checkbox" id="fbIncDealsChk" ${fbCfg.includeDeals !== false ? "checked" : ""} /> 🔥 Акції</label>
          <label class="admin-check-line"><input type="checkbox" id="fbIncAidChk" ${fbCfg.includeAid !== false ? "checked" : ""} /> <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:-2px;" aria-hidden="true"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path></svg> Допомога</label>
          <label class="admin-check-line"><input type="checkbox" id="fbIncYaTechChk" ${fbCfg.includeYaTech !== false ? "checked" : ""} /> ⚡ YaTech</label>
          <label class="admin-check-line"><input type="checkbox" id="fbIncYaGameChk" ${fbCfg.includeYaGame !== false ? "checked" : ""} /> 🎮 YaGame</label>
        </div>
        <div class="btn-row" style="flex-wrap:wrap;gap:8px;">
          <button class="primary-btn" id="fbSaveCfgBtn" type="button">Зберегти Facebook</button>
          <button class="secondary-btn" id="fbSamplePostBtn" type="button"><svg viewBox="0 0 24 24" width="14" height="14" style="vertical-align:-2px;margin-right:4px;" aria-hidden="true"><rect x="2" y="2" width="20" height="20" rx="5" fill="#1877F2"></rect><path d="M15 8h-1.8c-.7 0-1.2.5-1.2 1.2V11h3l-.4 2.8H12V20H9.2v-6.2H7V11h2.2V8.8C9.2 6.8 10.6 5.4 12.8 5.4c1 0 1.9.1 2.2.2V8z" fill="#FFFFFF"></path></svg>Тестовий пост (YaGame)</button>
          <button class="secondary-btn" id="fbOpenPageBtn" type="button">↗ Відкрити Сторінку</button>
          <button class="secondary-btn" id="fbOpenGroupBtn" type="button"><svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:-2px;margin-right:4px;" aria-hidden="true"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path><circle cx="9" cy="7" r="4"></circle><path d="M23 21v-2a4 4 0 0 0-3-3.87"></path><path d="M16 3.13a4 4 0 0 1 0 7.75"></path></svg>Відкрити Групу</button>
        </div>
      </div>

      <div class="device-guide-box stack-sm" id="adminSeoSection" style="border-color:rgba(0,137,123,0.42);">
        <h3 style="margin:0;display:flex;align-items:center;gap:7px;"><svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="#00897B" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="11" cy="11" r="7"></circle><line x1="21" y1="21" x2="16.65" y2="16.65"></line></svg>SEO та індексація Google (усі 4 розділи)</h3>
        <p style="margin:0;font-size:0.84em;color:var(--text-muted);">
          Автоматично оновлюється кожні 4 години: <strong>sitemap.xml</strong> (Акції, YaTech, Допомога, YaGame, гайди, RSS), <strong>Schema.org JSON-LD</strong> (<code>Organization</code>, <code>SearchAction</code>, <code>Product</code>, <code>VideoGame</code>, <code>MobileApplication</code>), обкладинка <strong>og:image 1200×630</strong> та <strong>IndexNow</strong>.
        </p>
        <div style="display:flex;flex-wrap:wrap;gap:6px;">
          <span class="status-pill st-resolved">✓ sitemap.xml (auto)</span>
          <span class="status-pill st-resolved">✓ Schema.org @graph</span>
          <span class="status-pill st-resolved">✓ og:image 1200×630</span>
          <span class="status-pill st-resolved">✓ Google Merchant XML</span>
          <span class="status-pill st-resolved">✓ SEO-сторінки /tech/</span>
          <span class="status-pill st-resolved">✓ App Links</span>
          <span class="status-pill st-resolved">✓ IndexNow</span>
        </div>
        <div class="btn-row" style="flex-wrap:wrap;gap:8px;">
          <button class="primary-btn" id="seoCopySitemapBtn" type="button"><svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:-2px;margin-right:4px;" aria-hidden="true"><rect x="9" y="9" width="13" height="13" rx="2"></rect><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"></path></svg>Копіювати sitemap.xml</button>
          <button class="secondary-btn" id="seoCopyMerchantBtn" type="button">Копіювати Merchant XML</button>
          <button class="secondary-btn" id="seoCopyRobotsBtn" type="button">Копіювати robots.txt</button>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="sitemap.xml" target="_blank" rel="noopener noreferrer">↗ Відкрити sitemap.xml</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="tech/index.html" target="_blank" rel="noopener noreferrer">↗ SEO-вітрина /tech/</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="yatech-google-feed.xml" target="_blank" rel="noopener noreferrer">↗ Відкрити Merchant XML</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://merchants.google.com/" target="_blank" rel="noopener noreferrer">↗ Merchant Center</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://search.google.com/search-console/sitemaps" target="_blank" rel="noopener noreferrer">↗ Search Console</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://search.google.com/test/rich-results?url=https%3A%2F%2Fyahalyva.pp.ua%2F" target="_blank" rel="noopener noreferrer">↗ Rich Results Test</a>
          <a class="secondary-btn" style="text-decoration:none;display:inline-flex;align-items:center;" href="https://www.bing.com/webmasters" target="_blank" rel="noopener noreferrer">↗ Bing Webmaster</a>
        </div>
      </div>

      <div class="device-guide-box stack-sm" id="adminGoogleAdsSection">
        <h3 style="margin:0;display:flex;align-items:center;gap:6px;"><svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#FF5722" stroke-width="2" aria-hidden="true"><path d="M3 11v2a1 1 0 0 0 1 1h2l5 4V6L6 10H4a1 1 0 0 0-1 1z"></path><path d="M15.5 8.5a5 5 0 0 1 0 7"></path><path d="M18.5 5.5a9 9 0 0 1 0 13"></path></svg>Реклама Google (AdSense / AdMob)</h3>
        <label class="admin-check-line"><input type="checkbox" id="gaEnabledChk" ${adCfg.googleAdsEnabled ? "checked" : ""} /> Показувати рекламу Google у стрічці та деталях</label>
        <div class="form-grid">
          <div class="form-field">
            <label for="gaIntervalSel">Крок показу (через скільки акцій)</label>
            <select id="gaIntervalSel">
              ${[2, 3, 4, 5, 6].map((n) => `<option value="${n}" ${Number(adCfg.feedInterval) === n ? "selected" : ""}>Кожні ${n} акції</option>`).join("")}
            </select>
          </div>
          <div class="form-field">
            <label for="gaMixSel">Поєднання зі своєю рекламою</label>
            <select id="gaMixSel">
              <option value="ALTERNATE" ${adCfg.mixMode === "ALTERNATE" ? "selected" : ""}>Чергувати (своя ↔ Google)</option>
              <option value="OWN_FIRST" ${adCfg.mixMode === "OWN_FIRST" ? "selected" : ""}>Своя спочатку, потім Google</option>
            </select>
          </div>
          <div class="form-field">
            <label for="gaMaxSel">Макс. блоків Google у стрічці</label>
            <select id="gaMaxSel">
              ${[2, 3, 4, 6].map((n) => `<option value="${n}" ${Number(adCfg.maxGoogleInFeed) === n ? "selected" : ""}>До ${n}</option>`).join("")}
            </select>
          </div>
          <div class="form-field">
            <label for="gaInFeedSlot">AdSense In-Feed Slot ID (необов'язково)</label>
            <input id="gaInFeedSlot" type="text" inputmode="numeric" value="${st.escapeHtml(adCfg.webInFeedSlotId || "")}" placeholder="1234567890" />
          </div>
          <div class="form-field">
            <label for="gaDetailSlot">AdSense Detail Slot ID (необов'язково)</label>
            <input id="gaDetailSlot" type="text" inputmode="numeric" value="${st.escapeHtml(adCfg.webDetailSlotId || "")}" placeholder="1234567890" />
          </div>
          <div class="form-field">
            <label for="gaAndroidNative">AdMob Native Unit ID (необов'язково)</label>
            <input id="gaAndroidNative" type="text" value="${st.escapeHtml(adCfg.androidNativeUnitId || "")}" placeholder="ca-app-pub-.../..." />
          </div>
        </div>
        <small style="color:var(--text-muted);">Поки ручні Slot ID порожні, сайт не малює порожні рамки (працює Auto Ads), а Android використовує ваш поточний банерний ID AdMob.</small>
        <div>
          <button class="primary-btn" id="gaSaveBtn" type="button">Зберегти налаштування реклами</button>
        </div>
      </div>

      <div class="device-guide-box stack-sm" id="adminYaGameSection">
        <h3 style="margin:0;">🎮 YaGame / Gamezop (прихований партнерський слот)</h3>
        <p style="margin:0;color:var(--text-muted);font-size:0.86em;">
          Поки заявка на <strong>Gamezop Business</strong> на перевірці, тримайте перемикач вимкненим — користувачі бачитимуть лише вашу гру «Пригоди на дорогах Києва». Після схвалення вставте партнерське HTTPS-посилання та увімкніть блок.
        </p>
        <label class="admin-check-line"><input type="checkbox" id="ygEnabledChk" ${ygCfg.gamezopEnabled ? "checked" : ""} /> Показати каталог Gamezop користувачам у розділі YaGame</label>
        <div class="form-grid">
          <div class="form-field">
            <label for="ygUrlInput">Партнерське посилання Gamezop (HTTPS)</label>
            <input id="ygUrlInput" type="url" value="${st.escapeHtml(ygCfg.gamezopUrl || "")}" placeholder="https://xxxx.play.gamezop.com/" />
          </div>
          <div class="form-field">
            <label for="ygTitleInput">Назва картки (необов'язково)</label>
            <input id="ygTitleInput" type="text" maxlength="80" value="${st.escapeHtml(ygCfg.gamezopTitle || "")}" placeholder="Ще 250+ безкоштовних ігор (Gamezop)" />
          </div>
        </div>
        <div class="btn-row" style="flex-wrap:wrap;gap:8px;">
          <button class="primary-btn" id="ygSaveBtn" type="button">Зберегти YaGame / Gamezop</button>
          <button class="secondary-btn" id="ygPreviewBtn" type="button">↗ Перевірити посилання</button>
        </div>
      </div>

      <div class="install-grid">
        <div class="device-guide-box stack-sm">
          <h3 style="margin:0;">🎉 Святковий банер</h3>
          <div class="form-field">
            <label for="stHolidaySel">Активний режим</label>
            <select id="stHolidaySel">
              <option value="AUTO" ${ctx.state.holidayOverride === "AUTO" ? "selected" : ""}>Авто за датою</option>
              ${(ctx.HOLIDAY_PRESETS || []).map((h) => `<option value="${st.escapeHtml(h.code)}" ${ctx.state.holidayOverride === h.code ? "selected" : ""}>${st.escapeHtml(h.emoji)} ${st.escapeHtml(h.title[ctx.lang] || h.title.uk)}</option>`).join("")}
              ${customHolidays.map((h) => `<option value="CUSTOM:${st.escapeHtml(h.id)}" ${ctx.state.holidayOverride === "CUSTOM:" + h.id ? "selected" : ""}>${st.escapeHtml(h.emoji || "🎉")} ${st.escapeHtml(h.customTitle || "Свято")} (своє)</option>`).join("")}
              <option value="NONE" ${ctx.state.holidayOverride === "NONE" ? "selected" : ""}>Вимкнути банер</option>
            </select>
          </div>
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
            <strong style="font-size:0.9em;">Власні свята (${customHolidays.length})</strong>
            <button class="secondary-btn" id="stAddHolidayBtn" type="button">+ Додати свято</button>
          </div>
          ${customHolidays.map((h) => {
            const on = h.isEnabled !== false;
            return `
              <div class="admin-row-card is-compact">
                <div class="admin-row-main" data-h-view="${st.escapeHtml(h.id)}">
                  <strong>${st.escapeHtml(h.emoji || "🎉")} ${st.escapeHtml(h.customTitle)}</strong>
                  <div class="admin-row-meta">${Number(h.startDay) || 1}.${Number(h.startMonth) || 1} – ${Number(h.endDay) || 1}.${Number(h.endMonth) || 1}</div>
                </div>
                <div class="admin-row-actions">
                  <button class="secondary-btn" data-h-view="${st.escapeHtml(h.id)}" type="button">Перегляд</button>
                  <button class="admin-toggle-btn ${on ? "is-on" : ""}" data-h-tog="${st.escapeHtml(h.id)}" type="button">${on ? "Увімк." : "Вимк."}</button>
                  <button class="secondary-btn" data-h-edit="${st.escapeHtml(h.id)}" type="button">✏️</button>
                  <button class="danger-btn" data-h-del="${st.escapeHtml(h.id)}" type="button">✕</button>
                </div>
              </div>
            `;
          }).join("") || `<small style="color:var(--text-muted);">Власні свята ще не додані.</small>`}
        </div>

        <div class="device-guide-box stack-sm">
          <h3 style="margin:0;display:flex;align-items:center;gap:6px;"><svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#FF5722" stroke-width="2" aria-hidden="true"><path d="M3 11v2a1 1 0 0 0 1 1h2l5 4V6L6 10H4a1 1 0 0 0-1 1z"></path><path d="M15.5 8.5a5 5 0 0 1 0 7"></path></svg>Оголошення на головній (OTA)</h3>
          <div class="form-field"><label for="stAnnTitle">Заголовок</label><input id="stAnnTitle" type="text" value="${st.escapeHtml(ann.title || "")}" placeholder="🚀 Нова акція дня!" /></div>
          <div class="form-field"><label for="stAnnMsg">Текст</label><textarea id="stAnnMsg" rows="2" placeholder="Коротке повідомлення...">${st.escapeHtml(ann.message || "")}</textarea></div>
          <div class="form-field"><label for="stAnnUrl">Посилання (https://...)</label><input id="stAnnUrl" type="url" value="${st.escapeHtml(ann.targetUrl || "")}" placeholder="https://yahalyva.pp.ua" /></div>
          <div class="admin-toolbar">
            <label class="admin-check-line"><input type="checkbox" id="stAnnActive" ${ann.isActive ? "checked" : ""} /> Показувати банер</label>
            <button class="primary-btn" id="stAnnSaveBtn" type="button">Зберегти оголошення</button>
          </div>
        </div>
      </div>

      <div class="device-guide-box stack-sm">
        <div style="display:flex;justify-content:space-between;align-items:center;gap:12px;flex-wrap:wrap;">
          <div>
            <h3 style="margin:0;">🆘 Кнопка «До зарплати 3 дні»</h3>
            <small style="color:var(--text-muted);">Показує чіп-фільтр біля категорій із режимом 0 грн (лише пробники, «НА ШАРУ» та розіграші) і підтримкою єнота.</small>
          </div>
          <label class="admin-check-line" style="font-weight:700;cursor:pointer;">
            <input type="checkbox" id="stPanicBtnChk" ${ctx.state.showPanicButton !== false ? "checked" : ""} />
            Показувати на головній
          </label>
        </div>
      </div>

      <div class="install-grid">
        <div class="device-guide-box stack-sm">
          <h3 style="margin:0;">🔑 Змінити веб-пароль адміна</h3>
          <div class="form-field"><label for="stAdmEmail">Email адміністратора</label><input id="stAdmEmail" type="email" value="${st.escapeHtml(cfgEmail)}" /></div>
          <div class="form-field"><label for="stAdmPass">Новий пароль (мін. 6 символів)</label><input id="stAdmPass" type="password" autocomplete="new-password" placeholder="Новий пароль" /></div>
          <div><button class="secondary-btn" id="stAdmPassBtn" type="button">Оновити пароль</button></div>
        </div>

        <div class="device-guide-box stack-sm">
          <h3 style="margin:0;">♻️ Відновлення прихованих записів</h3>
          <p style="margin:0;color:var(--text-muted);font-size:0.86em;">Якщо ви приховали акції, банери, пункти меню або розіграші зі стрічки, їх можна повернути.</p>
          <div>
            <button class="secondary-btn" id="stRestoreAllBtn" type="button" ${hiddenCount ? "" : "disabled"}>Відновити приховані (${hiddenCount})</button>
          </div>
        </div>
      </div>

      <div class="device-guide-box stack-sm" id="adminDiagSection">
        <h3 style="margin:0;">⚡ Діагностика сайту, помилки та IndexNow</h3>
        <p style="margin:0;font-size:0.84em;color:var(--text-muted);">
          Працює без нових акаунтів: локальний журнал помилок браузера (до 30 записів) + події у ваш Microsoft Clarity + готовий ключ IndexNow для швидкої індексації гайдів.
        </p>
        <div class="admin-toolbar" style="flex-wrap:wrap;gap:8px;">
          <button class="secondary-btn" id="stHealthCheckBtn" type="button">✓ Перевірити health.json</button>
          <button class="secondary-btn" id="stClearErrsBtn" type="button">Очистити журнал помилок</button>
          <button class="primary-btn" id="stIndexNowBtn" type="button">↗ Відправити в IndexNow</button>
          <button class="secondary-btn" id="stIndexNowCopyBtn" type="button">Копіювати JSON IndexNow</button>
        </div>
        <div id="stDiagStatus" style="font-size:0.84em;color:var(--emerald);"></div>
        <div id="stErrList" class="stack-sm"></div>
      </div>
    `;

    const diagStatus = panel.querySelector("#stDiagStatus");
    const errListEl = panel.querySelector("#stErrList");
    function drawErrs() {
      const errs = (window.YaHalyavaMonitor && typeof window.YaHalyavaMonitor.getErrors === "function")
        ? window.YaHalyavaMonitor.getErrors()
        : [];
      if (!errListEl) return;
      if (!errs.length) {
        errListEl.innerHTML = `<div class="admin-diag-row">✓ Помилок у цьому браузері немає.</div>`;
        return;
      }
      errListEl.innerHTML = errs.map((e) => {
        const dt = e.t ? new Date(e.t).toLocaleString() : "";
        return `<div class="admin-diag-row"><strong>${st.escapeHtml(e.k || "err")}</strong> • ${st.escapeHtml(dt)}<br>${st.escapeHtml(e.m || "")}${e.s ? `<br><span style="color:var(--text-muted);">${st.escapeHtml(e.s)}</span>` : ""}</div>`;
      }).join("");
    }
    drawErrs();

    const hcBtn = panel.querySelector("#stHealthCheckBtn");
    if (hcBtn) {
      hcBtn.onclick = async () => {
        diagStatus.textContent = "Перевірка health.json...";
        try {
          const r = await fetch("./health.json", { cache: "no-store" });
          const j = await r.json();
          diagStatus.textContent = r.ok ? `✓ Статус: ${j.status || "ok"} (${j.service || "YaHalyava"})` : `⚠ HTTP ${r.status}`;
        } catch (_) {
          diagStatus.textContent = "⚠ Не вдалося зчитати health.json";
        }
      };
    }
    const clrBtn = panel.querySelector("#stClearErrsBtn");
    if (clrBtn) {
      clrBtn.onclick = () => {
        if (window.YaHalyavaMonitor) window.YaHalyavaMonitor.clearErrors();
        drawErrs();
        ctx.showToast("Журнал помилок очищено");
      };
    }
    const inBtn = panel.querySelector("#stIndexNowBtn");
    if (inBtn) {
      inBtn.onclick = async () => {
        if (!window.YaHalyavaTools || typeof window.YaHalyavaTools.submitIndexNow !== "function") return;
        diagStatus.textContent = "Надсилання 13 URL у IndexNow...";
        const res = await window.YaHalyavaTools.submitIndexNow();
        diagStatus.textContent = res.ok
          ? `✓ IndexNow прийняв список (HTTP ${res.status}).`
          : `⚠ Пряме надсилання заблоковане браузером/CORS (HTTP ${res.status}). Натисніть «Копіювати JSON IndexNow».`;
      };
    }
    const inCopyBtn = panel.querySelector("#stIndexNowCopyBtn");
    if (inCopyBtn) {
      inCopyBtn.onclick = () => {
        if (!window.YaHalyavaTools || typeof window.YaHalyavaTools.buildIndexNowPayload !== "function") return;
        ui.copyText(JSON.stringify(window.YaHalyavaTools.buildIndexNowPayload(), null, 2), "IndexNow JSON скопійовано");
      };
    }

    const tokInput = panel.querySelector("#ghTokenInput");
    tokInput.value = ui.getGitHubToken() || "";
    tokInput.oninput = () => ui.setGitHubToken(tokInput.value);
    const remChk = panel.querySelector("#ghRememberChk");
    if (remChk) {
      remChk.onchange = () => {
        ui.setRememberGitHubToken(remChk.checked);
        ctx.showToast(remChk.checked ? "Токен збережено у цьому браузері" : "Токен зберігається лише до закриття вкладки");
        ui.rerender();
      };
    }
    const autoChk = panel.querySelector("#ghAutoPubChk");
    if (autoChk) {
      autoChk.onchange = () => {
        ui.setAutoPublishEnabled(autoChk.checked);
        ctx.showToast(autoChk.checked ? "Авто-публікацію в GitHub увімкнено" : "Авто-публікацію вимкнено");
      };
    }

    const statusEl = panel.querySelector("#ghPublishStatus");
    if (pubStatus) {
      statusEl.textContent = "";
      const span = document.createElement("span");
      span.textContent = pubStatus + (lastPubCommitUrl ? " " : "");
      statusEl.appendChild(span);
      if (lastPubCommitUrl) {
        const link = document.createElement("a");
        link.href = lastPubCommitUrl;
        link.target = "_blank";
        link.rel = "noopener noreferrer";
        link.style.textDecoration = "underline";
        link.textContent = "Переглянути коміт ↗";
        statusEl.appendChild(link);
      }
    }

    const buildPayload = () => st.buildFullFeedPayload({
      allDealsForExport: ctx.state.allAdminDeals || ctx.state.deals,
      deals: ctx.state.deals,
      feedVersion: ctx.state.feedVersion,
      announcement: ctx.state.announcement
    });

    panel.querySelector("#stDlFeedBtn").onclick = () => {
      const json = JSON.stringify(buildPayload(), null, 2) + "\n";
      const blob = new Blob([json], { type: "application/json" });
      const url = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = "portal-feed.json";
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      setTimeout(() => URL.revokeObjectURL(url), 1000);
      ctx.showToast("portal-feed.json завантажено");
    };
    panel.querySelector("#stCopyFeedBtn").onclick = () => {
      ui.copyText(JSON.stringify(buildPayload(), null, 2), "JSON скопійовано у буфер обміну");
    };
    panel.querySelector("#stImportFeedInput").onchange = (e) => {
      const file = e.target.files && e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        try {
          const parsed = JSON.parse(String(reader.result || ""));
          st.importFeedPayload(parsed);
          ctx.importCoreFeedDeals(parsed);
          ctx.showToast("Файл portal-feed.json успішно імпортовано!");
          ui.rerender();
        } catch (_) {
          ctx.showToast("Помилка: невірний формат JSON файлу");
        }
      };
      reader.readAsText(file);
    };
    const clearTokBtn = panel.querySelector("#ghClearTokBtn");
    if (clearTokBtn) {
      clearTokBtn.onclick = () => {
        ui.setGitHubToken("");
        ui.setPublishStatus("");
        lastPubCommitUrl = "";
        tokInput.value = "";
        ctx.showToast("Токен очищено");
        ui.rerender();
      };
    }
    panel.querySelector("#ghPublishBtn").onclick = async () => {
      const btn = panel.querySelector("#ghPublishBtn");
      const token = tokInput.value.trim();
      ui.setGitHubToken(token);
      if (!token) { ctx.showToast("Введіть GitHub Token"); return; }
      btn.disabled = true;
      lastPubCommitUrl = "";
      statusEl.textContent = "Публікація у GitHub...";
      const payload = buildPayload();
      const res = await st.publishFeedToGitHub(token, payload);
      btn.disabled = false;
      if (res.ok) {
        const finalVer = Number(res.feedVersion) || payload.feedVersion;
        ctx.state.feedVersion = finalVer;
        try { localStorage.setItem("yahalyava_last_feed_ver", String(finalVer)); } catch (_) {}
        lastPubCommitUrl = res.commitUrl ? (st.safeUrl(res.commitUrl) || "") : "";
        ui.setPublishStatus(`✓ Опубліковано v${finalVer}!`);
        ctx.showToast("portal-feed.json опубліковано в GitHub!");
        ui.rerender();
      } else {
        lastPubCommitUrl = "";
        ui.setPublishStatus(res.error || "Помилка публікації");
        statusEl.textContent = "⚠ " + (res.error || "Помилка публікації");
        ctx.showToast(res.error || "Помилка публікації");
      }
    };

    panel.querySelector("#stHolidaySel").onchange = (e) => {
      ctx.state.holidayOverride = e.target.value;
      localStorage.setItem("yahalyava_holiday_override", e.target.value);
      ctx.state.dismissedHoliday = "";
      sessionStorage.removeItem("yahalyava_dismissed_holiday");
      ctx.renderHolidayBanner();
      ctx.showToast("Налаштування свята оновлено");
    };
    panel.querySelector("#stAddHolidayBtn").onclick = () => openHolidayModal(null, ctx, ui);
    const findH = (id) => customHolidays.find((h) => String(h.id) === String(id));
    panel.querySelectorAll("[data-h-view]").forEach((el) => {
      el.onclick = () => {
        const h = findH(el.dataset.hView);
        if (!h) return;
        ui.openPreviewModal(`${h.emoji || "🎉"} ${h.customTitle}`, [
          ["Привітання", h.customGreeting || "—"],
          ["Період", `${Number(h.startDay) || 1}.${Number(h.startMonth) || 1} – ${Number(h.endDay) || 1}.${Number(h.endMonth) || 1}`],
          ["Стиль", h.stylePreset || "ST_NICHOLAS"],
          ["Статус", h.isEnabled !== false ? "Увімкнено" : "Вимкнено"]
        ]);
      };
    });
    panel.querySelectorAll("[data-h-tog]").forEach((b) => {
      b.onclick = () => {
        st.ensureLocalSeeded("customHolidays", st.getCustomHolidays);
        const h = findH(b.dataset.hTog);
        if (!h) return;
        st.upsertInLocal("customHolidays", "id", Object.assign({}, h, { isEnabled: h.isEnabled === false }));
        ctx.renderHolidayBanner();
        ui.rerender();
      };
    });
    panel.querySelectorAll("[data-h-edit]").forEach((b) => {
      b.onclick = () => openHolidayModal(findH(b.dataset.hEdit), ctx, ui);
    });
    panel.querySelectorAll("[data-h-del]").forEach((b) => {
      b.onclick = () => {
        st.ensureLocalSeeded("customHolidays", st.getCustomHolidays);
        st.removeFromLocal("customHolidays", "id", b.dataset.hDel);
        if (ctx.state.holidayOverride === "CUSTOM:" + b.dataset.hDel) {
          ctx.state.holidayOverride = "AUTO";
          localStorage.setItem("yahalyava_holiday_override", "AUTO");
        }
        ctx.renderHolidayBanner();
        ui.rerender();
      };
    });

    panel.querySelector("#stAnnSaveBtn").onclick = () => {
      ctx.state.announcement = {
        id: `ota_${Date.now()}`,
        title: panel.querySelector("#stAnnTitle").value.trim() || "Оголошення YaHalyava",
        message: panel.querySelector("#stAnnMsg").value.trim(),
        targetUrl: st.safeUrl(panel.querySelector("#stAnnUrl").value) || "",
        isActive: panel.querySelector("#stAnnActive").checked
      };
      ctx.state.dismissedOtaId = "";
      sessionStorage.removeItem("yahalyava_dismissed_ota");
      ctx.writeJsonStorage("yahalyava_admin_announcement", ctx.state.announcement);
      ctx.renderOtaBanner();
      ui.scheduleAutoPublish();
      ctx.showToast("Оголошення збережено!");
    };

    panel.querySelector("#stAdmPassBtn").onclick = async () => {
      const email = panel.querySelector("#stAdmEmail").value.trim().toLowerCase();
      const pass = panel.querySelector("#stAdmPass").value;
      if (!email || !email.includes("@")) { ctx.showToast("Вкажіть коректний Email"); return; }
      if (pass.length < 6) { ctx.showToast("Пароль має бути від 6 символів"); return; }
      const hashed = await ctx.hashPbkdf2(pass);
      ctx.state.webAdminConfig = Object.assign({ email }, hashed);
      ctx.writeJsonStorage("yahalyava_web_admin_cfg", ctx.state.webAdminConfig);
      panel.querySelector("#stAdmPass").value = "";
      ctx.showToast("Веб-пароль адміна оновлено!");
    };

    panel.querySelector("#stRestoreAllBtn").onclick = () => {
      ctx.state.hiddenDealKeys = [];
      ctx.writeJsonStorage("yahalyava_hidden_deals", []);
      st.local.hiddenAds = []; st.save("hiddenAds");
      st.local.hiddenMenu = []; st.save("hiddenMenu");
      st.local.hiddenGiveaways = []; st.save("hiddenGiveaways");
      ctx.recomputeDeals();
      ctx.showToast("Усі приховані записи відновлено");
      ui.rerender();
    };

    const gaSaveBtn = panel.querySelector("#gaSaveBtn");
    if (gaSaveBtn && st.saveAdConfig) {
      gaSaveBtn.onclick = () => {
        st.saveAdConfig({
          googleAdsEnabled: panel.querySelector("#gaEnabledChk").checked,
          feedInterval: Number(panel.querySelector("#gaIntervalSel").value) || 3,
          mixMode: panel.querySelector("#gaMixSel").value,
          maxGoogleInFeed: Number(panel.querySelector("#gaMaxSel").value) || 4,
          webInFeedSlotId: panel.querySelector("#gaInFeedSlot").value,
          webDetailSlotId: panel.querySelector("#gaDetailSlot").value,
          androidNativeUnitId: panel.querySelector("#gaAndroidNative").value
        });
        ctx.render({ refreshUser: false, refreshAdmin: false });
        ui.scheduleAutoPublish();
        ctx.showToast("Налаштування реклами Google збережено!");
      };
    }

    const ygSaveBtn = panel.querySelector("#ygSaveBtn");
    if (ygSaveBtn && st.saveYaGameConfig) {
      ygSaveBtn.onclick = () => {
        const rawUrl = (panel.querySelector("#ygUrlInput").value || "").trim();
        if (rawUrl && !/^https:\/\//i.test(rawUrl)) {
          ctx.showToast("Посилання Gamezop має починатися з https://");
          return;
        }
        const saved = st.saveYaGameConfig({
          gamezopEnabled: panel.querySelector("#ygEnabledChk").checked,
          gamezopUrl: rawUrl,
          gamezopTitle: panel.querySelector("#ygTitleInput").value
        });
        panel.querySelector("#ygUrlInput").value = saved.gamezopUrl || "";
        ctx.render({ refreshUser: false, refreshAdmin: false });
        ui.scheduleAutoPublish();
        ctx.showToast(saved.gamezopEnabled && saved.gamezopUrl
          ? "Каталог Gamezop увімкнено у YaGame!"
          : "Налаштування YaGame збережено (Gamezop приховано).");
      };
    }

    const ygPreviewBtn = panel.querySelector("#ygPreviewBtn");
    if (ygPreviewBtn) {
      ygPreviewBtn.onclick = () => {
        const rawUrl = (panel.querySelector("#ygUrlInput").value || "").trim();
        if (!/^https:\/\//i.test(rawUrl)) {
          ctx.showToast("Спочатку вставте валідне HTTPS-посилання Gamezop");
          return;
        }
        window.open(rawUrl, "_blank", "noopener,noreferrer");
      };
    }

    const stPanicBtnChk = panel.querySelector("#stPanicBtnChk");
    if (stPanicBtnChk) {
      stPanicBtnChk.onchange = (e) => {
        const enabled = Boolean(e.target.checked);
        ctx.state.showPanicButton = enabled;
        if (!enabled) ctx.state.panicMode = false;
        try { localStorage.setItem("yahalyava_panic_button_enabled", enabled ? "1" : "0"); } catch (_) {}
        ctx.render({ refreshUser: false, refreshAdmin: false });
        ctx.showToast(enabled ? "Кнопку «До зарплати 3 дні» увімкнено!" : "Кнопку «До зарплати 3 дні» приховано");
      };
    }

    const rssCopyOwnBtn = panel.querySelector("#rssCopyOwnBtn");
    if (rssCopyOwnBtn) {
      rssCopyOwnBtn.onclick = () => {
        const ownUrl = "https://yahalyva.pp.ua/rss.xml";
        if (window.YaHalyavaGuard && typeof window.YaHalyavaGuard.copyPromo === "function") {
          window.YaHalyavaGuard.copyPromo(ownUrl);
        } else if (navigator.clipboard && navigator.clipboard.writeText) {
          navigator.clipboard.writeText(ownUrl).catch(() => {});
        }
        ctx.showToast("Скопійовано: " + ownUrl);
      };
    }

    const fbCopyRssBtn = panel.querySelector("#fbCopyRssBtn");
    if (fbCopyRssBtn) {
      fbCopyRssBtn.onclick = () => {
        if (window.YaHalyavaFacebook) {
          window.YaHalyavaFacebook.copyPostText(fbRssUrl);
        } else if (window.YaHalyavaGuard && typeof window.YaHalyavaGuard.copyPromo === "function") {
          window.YaHalyavaGuard.copyPromo(fbRssUrl);
        }
        ctx.showToast("Скопійовано: " + fbRssUrl);
      };
    }

    const fbSaveCfgBtn = panel.querySelector("#fbSaveCfgBtn");
    if (fbSaveCfgBtn && fbApi) {
      fbSaveCfgBtn.onclick = () => {
        const pUrl = (panel.querySelector("#fbPageUrlInput").value || "").trim();
        const gUrl = (panel.querySelector("#fbGroupUrlInput").value || "").trim();
        if (pUrl && !fbApi.isValidFacebookUrl(pUrl)) {
          ctx.showToast("URL Сторінки має починатися з https://facebook.com/...");
          return;
        }
        if (gUrl && !fbApi.isValidFacebookUrl(gUrl)) {
          ctx.showToast("URL Групи має починатися з https://facebook.com/groups/...");
          return;
        }
        fbApi.saveConfig({
          enabled: panel.querySelector("#fbEnabledChk").checked,
          pageUrl: pUrl,
          groupUrl: gUrl,
          defaultHashtags: panel.querySelector("#fbTagsInput").value,
          includeDeals: panel.querySelector("#fbIncDealsChk").checked,
          includeAid: panel.querySelector("#fbIncAidChk").checked,
          includeYaTech: panel.querySelector("#fbIncYaTechChk").checked,
          includeYaGame: panel.querySelector("#fbIncYaGameChk").checked
        });
        ctx.render({ refreshUser: false, refreshAdmin: false });
        ui.scheduleAutoPublish();
        ctx.showToast("Налаштування Facebook збережено!");
      };
    }

    const fbSamplePostBtn = panel.querySelector("#fbSamplePostBtn");
    if (fbSamplePostBtn && fbApi) {
      fbSamplePostBtn.onclick = () => {
        fbApi.openPostModal(fbApi.buildYaGameItem(), ctx.showToast);
      };
    }

    const fbOpenPageBtn = panel.querySelector("#fbOpenPageBtn");
    if (fbOpenPageBtn) {
      fbOpenPageBtn.onclick = () => {
        const u = (panel.querySelector("#fbPageUrlInput").value || "").trim();
        if (!u || !fbApi || !fbApi.isValidFacebookUrl(u)) {
          ctx.showToast("Спочатку вставте валідне HTTPS-посилання Сторінки Facebook");
          return;
        }
        window.open(u, "_blank", "noopener,noreferrer");
      };
    }

    const fbOpenGroupBtn = panel.querySelector("#fbOpenGroupBtn");
    if (fbOpenGroupBtn) {
      fbOpenGroupBtn.onclick = () => {
        const u = (panel.querySelector("#fbGroupUrlInput").value || "").trim();
        if (!u || !fbApi || !fbApi.isValidFacebookUrl(u)) {
          ctx.showToast("Спочатку вставте валідне HTTPS-посилання Групи Facebook");
          return;
        }
        window.open(u, "_blank", "noopener,noreferrer");
      };
    }

    const seoCopySitemapBtn = panel.querySelector("#seoCopySitemapBtn");
    if (seoCopySitemapBtn) {
      seoCopySitemapBtn.onclick = () => {
        const u = "https://yahalyva.pp.ua/sitemap.xml";
        if (window.YaHalyavaFacebook) window.YaHalyavaFacebook.copyPostText(u);
        else if (navigator.clipboard && navigator.clipboard.writeText) navigator.clipboard.writeText(u).catch(() => {});
        ctx.showToast("Скопійовано: " + u);
      };
    }

    const seoCopyMerchantBtn = panel.querySelector("#seoCopyMerchantBtn");
    if (seoCopyMerchantBtn) {
      seoCopyMerchantBtn.onclick = () => {
        const u = "https://yahalyva.pp.ua/yatech-google-feed.xml";
        if (window.YaHalyavaFacebook) window.YaHalyavaFacebook.copyPostText(u);
        else if (navigator.clipboard && navigator.clipboard.writeText) navigator.clipboard.writeText(u).catch(() => {});
        ctx.showToast("Скопійовано: " + u);
      };
    }

    const seoCopyRobotsBtn = panel.querySelector("#seoCopyRobotsBtn");
    if (seoCopyRobotsBtn) {
      seoCopyRobotsBtn.onclick = () => {
        const u = "https://yahalyva.pp.ua/robots.txt";
        if (window.YaHalyavaFacebook) window.YaHalyavaFacebook.copyPostText(u);
        else if (navigator.clipboard && navigator.clipboard.writeText) navigator.clipboard.writeText(u).catch(() => {});
        ctx.showToast("Скопійовано: " + u);
      };
    }

    const rssPresetPromoterBtn = panel.querySelector("#rssPresetPromoterBtn");
    if (rssPresetPromoterBtn) {
      rssPresetPromoterBtn.onclick = () => {
        const urlEl = panel.querySelector("#rssUrlInput");
        if (urlEl) urlEl.value = "https://promoter.in.ua/feed/";
        try { localStorage.setItem("yahalyava_last_rss_url", "https://promoter.in.ua/feed/"); } catch (e) {}
        ctx.showToast("Підставлено https://promoter.in.ua/feed/");
      };
    }

    const rssPresetTo4kaBtn = panel.querySelector("#rssPresetTo4kaBtn");
    if (rssPresetTo4kaBtn) {
      rssPresetTo4kaBtn.onclick = () => {
        const urlEl = panel.querySelector("#rssUrlInput");
        const aidFeedUrl = "https://to4ka.fun/category/novyny/feed/";
        if (urlEl) urlEl.value = aidFeedUrl;
        try { localStorage.setItem("yahalyava_last_rss_url", aidFeedUrl); } catch (e) {}
        ctx.showToast("Підставлено стрічку гуманітарної допомоги (з перевіркою 🔒)");
      };
    }

    const rssClearDraftsBtn = panel.querySelector("#rssClearDraftsBtn");
    if (rssClearDraftsBtn) {
      rssClearDraftsBtn.onclick = () => {
        const existing = Array.isArray(ctx.state.adminDeals) ? ctx.state.adminDeals : [];
        const kept = existing.filter((d) => !(
          d && String(d.syncKey || "").indexOf("rss_w_") === 0 &&
          d.isPublished === false && d.isLinkApproved === false
        ));
        const removed = existing.length - kept.length;
        const statusEl = panel.querySelector("#rssImportStatus");
        if (removed <= 0) {
          if (statusEl) statusEl.textContent = "Прихованих чернеток RSS не знайдено.";
          return;
        }
        ctx.writeJsonStorage("yahalyava_admin_deals", kept);
        ctx.state.adminDeals = kept;
        ctx.recomputeDeals();
        const msg = "Видалено чернеток RSS: " + removed + ". Усі схвалені акції на місці.";
        if (statusEl) statusEl.textContent = msg;
        ctx.showToast(msg);
      };
    }

    const rssImportBtn = panel.querySelector("#rssImportBtn");
    if (rssImportBtn) {
      rssImportBtn.onclick = () => {
        const urlEl = panel.querySelector("#rssUrlInput");
        const xmlEl = panel.querySelector("#rssRawXmlInput");
        const statusEl = panel.querySelector("#rssImportStatus");
        const pubLocked = Boolean(panel.querySelector("#rssPubLockedChk") && panel.querySelector("#rssPubLockedChk").checked);
        const feedUrl = String(urlEl ? urlEl.value : "").trim();
        const rawXml = String(xmlEl ? xmlEl.value : "").trim();

        const setStatus = (msg) => {
          if (statusEl) statusEl.textContent = msg;
        };
        const stripText = (input, maxLen) => {
          try {
            const doc = new DOMParser().parseFromString(String(input || ""), "text/html");
            const txt = String((doc.body && doc.body.textContent) || "").replace(/\s+/g, " ").trim();
            return txt.length > maxLen ? txt.slice(0, maxLen).trim() : txt;
          } catch (_) {
            return String(input || "").replace(/<[^>]+>/g, " ").replace(/\s+/g, " ").trim().slice(0, maxLen);
          }
        };
        const safeHttp = (raw) => {
          const s = String(raw || "").trim();
          return /^https?:\/\//i.test(s) ? st.normalizeUserUrl(s) : "";
        };
        const makeKey = (link, title) => {
          const base = (String(link || "").toLowerCase() + "|" + String(title || "").toLowerCase());
          let h = 2166136261;
          for (let i = 0; i < base.length; i++) {
            h ^= base.charCodeAt(i);
            h = (h * 16777619) >>> 0;
          }
          return "rss_w_" + h.toString(16);
        };
        const detectCat = (text) => {
          const s = String(text || "").toLowerCase();
          if (/to4ka\.fun|гуманітар|гуманитар|допомог|помощ|виплат|выплат|впо|переселен|субсид|продуктовий набір|червоний хрест|unhcr|unicef/.test(s)) return "HUMANITARIAN";
          if (/розіграш|вигра|приз|конкурс|giveaway|gewinn/.test(s)) return "GEWINNSPIELE";
          if (/тест|огляд|product test/.test(s)) return "PRODUKTTESTS";
          if (/пробник|зразк|безкоштовн|free|даром|0 грн/.test(s)) return "GRATISPROBEN";
          return "GUTSCHEINE";
        };
        const importFromXml = (xmlText, fallbackBrand) => {
          const cleanedXml = String(xmlText || "")
            .replace(/<!DOCTYPE[^>]*>/gi, "")
            .replace(/<!ENTITY[^>]*>/gi, "");
          const xmlDoc = new DOMParser().parseFromString(cleanedXml, "application/xml");
          if (xmlDoc.querySelector("parsererror")) {
            setStatus("Не вдалося розібрати XML. Перевірте формат RSS/Atom.");
            return;
          }
          const nodes = Array.prototype.slice.call(xmlDoc.querySelectorAll("item, entry")).slice(0, 20);
          if (!nodes.length) {
            setStatus("У стрічці не знайдено записів <item> або <entry>.");
            return;
          }
          const existing = Array.isArray(ctx.state.adminDeals) ? ctx.state.adminDeals.slice() : [];
          const seen = new Set();
          (ctx.state.allDeals || []).forEach((d) => { if (d && d.syncKey) seen.add(d.syncKey); });
          existing.forEach((d) => { if (d && d.syncKey) seen.add(d.syncKey); });

          let added = 0;
          let skipped = 0;
          nodes.forEach((node, idx) => {
            const titleNode = node.querySelector("title");
            const title = stripText(titleNode ? titleNode.textContent : "", 140);
            if (!title) return;
            let link = "";
            const linkNode = node.querySelector("link");
            if (linkNode) {
              link = (linkNode.getAttribute("href") || linkNode.textContent || "").trim();
            }
            const safeLink = safeHttp(link);
            const key = makeKey(safeLink, title);
            if (seen.has(key)) { skipped += 1; return; }
            seen.add(key);

            const descNode = node.querySelector("description, summary, content");
            const rawDesc = descNode ? descNode.textContent : "";
            const cleanBody = stripText(rawDesc, 1200);
            const summary = cleanBody.length > 180 ? (cleanBody.slice(0, 177).trim() + "...") : (cleanBody || "Імпортовано з RSS — очікує редагування адміном.");
            let imgUrl = "";
            const mediaNode = node.querySelector("enclosure[url]");
            if (mediaNode && (!mediaNode.getAttribute("type") || /^image\//i.test(mediaNode.getAttribute("type")))) {
              imgUrl = safeHttp(mediaNode.getAttribute("url"));
            }
            existing.unshift({
              syncKey: key,
              title: title,
              brandName: fallbackBrand || "RSS Source",
              category: detectCat((safeLink || "") + " " + (fallbackBrand || "") + " " + title + " " + cleanBody),
              badge: idx === 0 ? "NEU" : "TOP",
              promoCode: "",
              expiresAtLabel: "На перевірці",
              targetUrl: safeLink || "",
              previousTargetUrl: "",
              isLinkApproved: false,
              imageUri: imgUrl || "drawable:img_deal_samples",
              summary: summary,
              description: cleanBody || title,
              isFeatured: false,
              isPublished: pubLocked,
              createdAt: Date.now() - (idx * 1000)
            });
            added += 1;
          });
          if (added === 0) {
            setStatus("Нових акцій не знайдено (дублів пропущено: " + skipped + ").");
            return;
          }
          const ok = ctx.writeJsonStorage("yahalyava_admin_deals", existing);
          if (ok === false) {
            setStatus("Пам'ять браузера переповнена — очистіть старі чернетки.");
            return;
          }
          ctx.state.adminDeals = existing;
          ctx.recomputeDeals();
          if (xmlEl) xmlEl.value = "";
          const msg = "Готово! Додано " + added + " нових (дублів: " + skipped + "). Усі посилання заблоковано — відредагуйте у вкладці «Матеріали».";
          setStatus(msg);
          ctx.showToast(msg);
        };

        if (rawXml) {
          importFromXml(rawXml, "RSS Source");
          return;
        }
        const safeFeed = safeHttp(feedUrl);
        if (!safeFeed) {
          setStatus("Введіть https:// посилання або вставте XML-код стрічки.");
          return;
        }
        try { localStorage.setItem("yahalyava_last_rss_url", safeFeed); } catch (e) {}
        let host = "RSS Source";
        try { host = new URL(safeFeed).hostname.replace(/^www\./i, ""); } catch (e) {}
        rssImportBtn.disabled = true;
        setStatus("Завантажую RSS...");
        const saveImportedEntries = (entries, fallbackBrand) => {
          const existing = Array.isArray(ctx.state.adminDeals) ? ctx.state.adminDeals.slice() : [];
          const seen = new Set();
          (ctx.state.allDeals || []).forEach((d) => { if (d && d.syncKey) seen.add(d.syncKey); });
          existing.forEach((d) => { if (d && d.syncKey) seen.add(d.syncKey); });

          let added = 0;
          let skipped = 0;
          entries.slice(0, 20).forEach((e, idx) => {
            const title = stripText(e.title, 140);
            if (!title) return;
            const safeLink = safeHttp(e.link);
            const key = makeKey(safeLink, title);
            if (seen.has(key)) { skipped += 1; return; }
            seen.add(key);

            const cleanBody = stripText(e.description, 1200);
            const summary = cleanBody.length > 180 ? (cleanBody.slice(0, 177).trim() + "...") : (cleanBody || "Імпортовано з RSS — очікує редагування адміном.");
            const imgUrl = safeHttp(e.imageUrl);
            existing.unshift({
              syncKey: key,
              title: title,
              brandName: fallbackBrand || "RSS Source",
              category: detectCat((safeLink || "") + " " + (fallbackBrand || "") + " " + title + " " + cleanBody),
              badge: idx === 0 ? "NEU" : "TOP",
              promoCode: "",
              expiresAtLabel: "На перевірці",
              targetUrl: safeLink || "",
              previousTargetUrl: "",
              isLinkApproved: false,
              imageUri: imgUrl || "drawable:img_deal_samples",
              summary: summary,
              description: cleanBody || title,
              isFeatured: false,
              isPublished: pubLocked,
              createdAt: Date.now() - (idx * 1000)
            });
            added += 1;
          });
          if (added === 0) {
            setStatus("Нових акцій не знайдено (дублів пропущено: " + skipped + ").");
            return true;
          }
          const ok = ctx.writeJsonStorage("yahalyava_admin_deals", existing);
          if (ok === false) {
            setStatus("Пам'ять браузера переповнена — очистіть старі чернетки.");
            return false;
          }
          ctx.state.adminDeals = existing;
          ctx.recomputeDeals();
          if (xmlEl) xmlEl.value = "";
          const msg = "Готово! Додано " + added + " нових (дублів: " + skipped + "). Усі посилання заблоковано — відредагуйте у вкладці «Матеріали».";
          setStatus(msg);
          ctx.showToast(msg);
          return true;
        };

        const importFromRssJson = (payload, fallbackBrand) => {
          if (!payload || !Array.isArray(payload.items) || !payload.items.length) {
            return false;
          }
          const mapped = payload.items.map((it) => ({
            title: it && it.title,
            link: it && it.link,
            description: (it && (it.description || it.content)) || "",
            imageUrl: (it && (it.thumbnail || (it.enclosure && it.enclosure.link))) || ""
          }));
          saveImportedEntries(mapped, fallbackBrand);
          return true;
        };

        fetch(safeFeed, { credentials: "omit" })
          .then((res) => {
            if (!res.ok) throw new Error("HTTP " + res.status);
            return res.text();
          })
          .then((txt) => {
            if (!/<(?:item|entry)\b/i.test(txt)) throw new Error("Not XML");
            importFromXml(txt, host);
          })
          .catch(() => {
            setStatus("Браузер обмежений CORS — пробую безпечний RSS-міст...");
            const encoded = encodeURIComponent(safeFeed);
            return fetch("https://api.allorigins.win/raw?url=" + encoded, { credentials: "omit" })
              .then((res) => {
                if (!res.ok) throw new Error("Proxy HTTP " + res.status);
                return res.text();
              })
              .then((txt) => {
                if (!/<(?:item|entry)\b/i.test(txt)) throw new Error("Proxy non-XML");
                importFromXml(txt, host);
              })
              .catch(() => {
                return fetch("https://api.rss2json.com/v1/api.json?rss_url=" + encoded, { credentials: "omit" })
                  .then((res) => {
                    if (!res.ok) throw new Error("JSON proxy HTTP " + res.status);
                    return res.json();
                  })
                  .then((data) => {
                    if (!importFromRssJson(data, host)) {
                      throw new Error("Empty feed");
                    }
                  });
              });
          })
          .catch(() => {
            setStatus("Не вдалося завантажити стрічку автоматично. Відкрийте посилання, скопіюйте XML і вставте у поле вище — або імпортуйте через Android-додаток!");
          })
          .finally(() => {
            rssImportBtn.disabled = false;
          });
      };
    }
  }

  function openHolidayModal(item, ctx, ui) {
    const st = S();
    ui.openModal(item ? "Редагувати свято" : "Нове власне свято", (mBody, close) => {
      mBody.innerHTML = `
        <div class="form-grid">
          <div class="form-field"><label for="hlTitle">Назва *</label><input id="hlTitle" type="text" value="${st.escapeHtml(item ? item.customTitle : "")}" /></div>
          <div class="form-field"><label for="hlEmoji">Емодзі</label><input id="hlEmoji" type="text" value="${st.escapeHtml(item ? (item.emoji || "🎉") : "🎉")}" /></div>
          <div class="form-field"><label for="hlSd">День початку</label><input id="hlSd" type="number" min="1" max="31" value="${item ? (Number(item.startDay) || 1) : 1}" /></div>
          <div class="form-field"><label for="hlSm">Місяць початку</label><input id="hlSm" type="number" min="1" max="12" value="${item ? (Number(item.startMonth) || 1) : 1}" /></div>
          <div class="form-field"><label for="hlEd">День кінця</label><input id="hlEd" type="number" min="1" max="31" value="${item ? (Number(item.endDay) || 7) : 7}" /></div>
          <div class="form-field"><label for="hlEm">Місяць кінця</label><input id="hlEm" type="number" min="1" max="12" value="${item ? (Number(item.endMonth) || 1) : 1}" /></div>
          <div class="form-field">
            <label for="hlStyle">Стиль банера</label>
            <select id="hlStyle">
              ${st.HOLIDAY_STYLES.map((hs) => `<option value="${st.escapeHtml(hs.value)}" ${item && item.stylePreset === hs.value ? "selected" : ""}>${st.escapeHtml(hs.label)}</option>`).join("")}
            </select>
          </div>
        </div>
        <div class="form-field"><label for="hlGreet">Текст привітання</label><textarea id="hlGreet" rows="2">${st.escapeHtml(item ? (item.customGreeting || "") : "")}</textarea></div>
        <label class="admin-check-line"><input type="checkbox" id="hlOn" ${!item || item.isEnabled !== false ? "checked" : ""} /> Увімкнено</label>
        <div class="modal-actions">
          <button class="primary-btn" id="hlSave" type="button">Зберегти</button>
          <button class="secondary-btn" data-cm="1" type="button">Скасувати</button>
        </div>
      `;
      mBody.querySelector("[data-cm]").onclick = close;
      mBody.querySelector("#hlSave").onclick = () => {
        const customTitle = mBody.querySelector("#hlTitle").value.trim();
        if (!customTitle) { ctx.showToast("Вкажіть назву свята"); return; }
        st.ensureLocalSeeded("customHolidays", st.getCustomHolidays);
        const clamp = (v, lo, hi) => Math.max(lo, Math.min(hi, Number(v) || lo));
        st.upsertInLocal("customHolidays", "id", {
          id: item ? item.id : st.makeId("hol"),
          customTitle,
          emoji: mBody.querySelector("#hlEmoji").value.trim() || "🎉",
          customGreeting: mBody.querySelector("#hlGreet").value.trim(),
          startDay: clamp(mBody.querySelector("#hlSd").value, 1, 31),
          startMonth: clamp(mBody.querySelector("#hlSm").value, 1, 12),
          endDay: clamp(mBody.querySelector("#hlEd").value, 1, 31),
          endMonth: clamp(mBody.querySelector("#hlEm").value, 1, 12),
          stylePreset: mBody.querySelector("#hlStyle").value,
          isEnabled: mBody.querySelector("#hlOn").checked
        });
        ctx.renderHolidayBanner();
        ctx.showToast("Свято збережено");
        close();
        ui.rerender();
      };
    });
  }

  /* =========================================================
     TAB 6: FEEDBACK (Відгуки)
     ========================================================= */
  function renderFeedbackTab(panel, ctx, ui) {
    const st = S();
    const filter = ui.getFeedbackFilter();
    const all = st.local.feedbackItems || [];
    const list = filter === "ALL" ? all : all.filter((f) => (f.status || "NEW") === filter);
    const labels = { NEW: "Нове", IN_PROGRESS: "В роботі", RESOLVED: "Вирішено" };

    const channelLabels = { EMAIL: "Email", PHONE: "Телефон", EMAIL_PHONE: "Email / Тел" };

    panel.innerHTML = `
      <div class="admin-subtabs">
        ${[["ALL", "Усі"], ["NEW", "Нові"], ["IN_PROGRESS", "В роботі"], ["RESOLVED", "Вирішені"]].map(([k, lbl]) => {
          const cnt = k === "ALL" ? all.length : all.filter((f) => (f.status || "NEW") === k).length;
          return `<button class="cat-chip focusable ${filter === k ? "is-active" : ""}" data-ff="${k}" type="button">${lbl} (${cnt})</button>`;
        }).join("")}
      </div>
      <div class="stack-sm">
        ${list.map((f) => {
          const ico = f.type === "BUG" ? "🐞" : (f.type === "PARTNER" ? "🤝" : "💡");
          const status = labels[f.status] ? f.status : "NEW";
          const chLabel = channelLabels[f.authChannel] || "";
          return `
            <div class="admin-row-card is-column">
              <div class="admin-row-top">
                <div class="admin-row-main" data-fb-view="${st.escapeHtml(f.id)}">
                  <div class="admin-row-title-line">
                    <strong>${ico} ${st.escapeHtml(f.author || "Гість")}</strong>
                    ${chLabel ? `<span class="device-pill">${st.escapeHtml(chLabel)}</span>` : ""}
                    <span class="status-pill st-${st.escapeHtml(status.toLowerCase())}">${st.escapeHtml(labels[status] || status)}</span>
                    <span class="admin-row-meta">${st.escapeHtml(fmtDate(f.createdAt))}</span>
                  </div>
                  ${f.authorContact ? `<div class="admin-row-meta" style="margin-top:2px;">${st.escapeHtml(f.authorContact)}</div>` : ""}
                  ${f.title ? `<div style="margin-top:6px;font-weight:700;font-size:0.94em;">${st.escapeHtml(f.title)}</div>` : ""}
                  <p style="margin:4px 0 0;font-size:0.9em;">${st.escapeHtml(f.message)}</p>
                </div>
                <div class="admin-row-actions">
                  <button class="secondary-btn" data-fb-view="${st.escapeHtml(f.id)}" type="button">Переглянути</button>
                  <button class="danger-btn" data-fb-del="${st.escapeHtml(f.id)}" type="button">Видалити</button>
                </div>
              </div>
              <div class="chat-input-row" style="flex-wrap:wrap;margin-top:6px;">
                <select class="admin-inline-select" data-fb-st="${st.escapeHtml(f.id)}">
                  <option value="NEW" ${status === "NEW" ? "selected" : ""}>Нове</option>
                  <option value="IN_PROGRESS" ${status === "IN_PROGRESS" ? "selected" : ""}>В роботі</option>
                  <option value="RESOLVED" ${status === "RESOLVED" ? "selected" : ""}>Вирішено</option>
                </select>
                <input type="text" class="admin-inline-input" data-fb-rep="${st.escapeHtml(f.id)}" value="${st.escapeHtml(f.adminReply || "")}" placeholder="Відповідь адміна..." />
                <button class="primary-btn" data-fb-save="${st.escapeHtml(f.id)}" type="button">Зберегти</button>
              </div>
            </div>
          `;
        }).join("") || `<div class="empty-inline-hint">Звернень у цій категорії поки немає.</div>`}
      </div>
    `;

    panel.querySelectorAll("[data-ff]").forEach((b) => {
      b.onclick = () => ui.setFeedbackFilter(b.dataset.ff);
    });
    const find = (id) => all.find((x) => x.id === id);
    panel.querySelectorAll("[data-fb-view]").forEach((el) => {
      el.onclick = () => {
        const f = find(el.dataset.fbView);
        if (!f) return;
        const rows = [
          ["Автор", f.author || "Гість"],
          ["Контакт", f.authorContact || "—"],
          ["Спосіб входу", channelLabels[f.authChannel] || "—"],
          ["Тип", f.type || "IDEA"],
          ["Статус", labels[f.status || "NEW"] || f.status],
          ["Дата", fmtDate(f.createdAt) || "—"]
        ];
        if (f.title) rows.push(["Заголовок", f.title]);
        rows.push(["Повідомлення", f.message || ""]);
        rows.push(["Відповідь адміна", f.adminReply || "—"]);
        ui.openPreviewModal(`Звернення: ${f.author || "Гість"}`, rows);
      };
    });
    panel.querySelectorAll("[data-fb-save]").forEach((b) => {
      b.onclick = () => {
        const id = b.dataset.fbSave;
        const f = find(id);
        const card = b.closest(".admin-row-card");
        if (!f || !card) return;
        const statusSel = card.querySelector("[data-fb-st]");
        const replyInp = card.querySelector("[data-fb-rep]");
        const rawStatus = statusSel ? statusSel.value : "NEW";
        const status = labels[rawStatus] ? rawStatus : "NEW";
        const adminReply = replyInp ? replyInp.value.trim() : "";
        st.upsertInLocal("feedbackItems", "id", Object.assign({}, f, { status, adminReply }));
        ctx.showToast("Відповідь і статус збережено");
        ui.rerender();
      };
    });
    panel.querySelectorAll("[data-fb-del]").forEach((b) => {
      b.onclick = () => {
        st.removeFromLocal("feedbackItems", "id", b.dataset.fbDel);
        ui.rerender();
      };
    });
  }

  window.YaHalyavaAdminCommunity = {
    renderAccountsTab,
    renderSettingsTab,
    renderFeedbackTab,
    markCloudUsersStale
  };
})();
