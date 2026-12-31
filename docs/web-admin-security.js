(() => {
  /* =====================================================================
     YaHalyava Web Admin — Security Center (Win7-safe inline SVGs)
     Guest & registered visitor logs, country/IP blocking, master toggles,
     admin audit log, and Cyberpolice TXT/CSV/JSON evidence export.
     ===================================================================== */
  const SVG_SHIELD = '<svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor" aria-hidden="true" style="vertical-align:-3px;"><path d="M12 1L3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4z"/></svg>';
  const SVG_GLOBE = '<svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true" style="vertical-align:-3px;"><circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3a14 14 0 0 1 0 18M12 3a14 14 0 0 0 0 18"/></svg>';
  const SVG_BAN = '<svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true" style="vertical-align:-3px;"><circle cx="12" cy="12" r="9"/><path d="M5.6 5.6l12.8 12.8"/></svg>';
  const SVG_DL = '<svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true" style="vertical-align:-3px;"><path d="M12 3v12m0 0l-4-4m4 4l4-4M4 19h16"/></svg>';
  const SVG_REFRESH = '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true" style="vertical-align:-2px;"><path d="M21 12a9 9 0 1 1-2.6-6.4L21 8m0-5v5h-5"/></svg>';
  const SVG_LIST = '<svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true" style="vertical-align:-3px;"><path d="M8 6h13M8 12h13M8 18h13M3 6h.01M3 12h.01M3 18h.01"/></svg>';

  let loaded = false;
  let loading = false;
  let errorMsg = "";
  let cfg = null;
  let logs = [];
  let bans = [];
  let audit = [];
  let filterKind = "ALL"; // ALL | GUEST | REG | BLOCKED | AUTH_FAIL
  let searchText = "";
  let showAudit = false;

  function esc(v) {
    return String(v == null ? "" : v)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function S() { return window.YaHalyavaStore; }
  function CU() { return window.YaHalyavaCloudUsers; }
  function SEC() { return window.YaHalyavaSecurity; }

  function toast(msg) {
    if (S() && S().showToast) S().showToast(msg);
  }

  function fmtDur(ms) {
    const cu = CU();
    if (cu && cu.formatRemaining) return cu.formatRemaining(ms);
    return ms > 0 ? new Date(ms).toLocaleDateString() : "назавжди";
  }

  async function loadAll(body, ctx, ui, force) {
    const sec = SEC();
    const cu = CU();
    if (!sec || !cu || !cu.isAdminSignedIn()) return;
    if (loading && !force) return;
    loading = true;
    errorMsg = "";
    render(body, ctx, ui);
    try {
      const [cRes, lRes, bRes, aRes] = await Promise.all([
        sec.fetchSecurityConfig(true),
        sec.adminListVisitorLogs(180),
        sec.adminListManualBans(),
        sec.adminListAudit(60)
      ]);
      cfg = cRes || Object.assign({}, sec.DEFAULT_CONFIG);
      if (lRes.ok) logs = lRes.logs || [];
      else if (lRes.error) errorMsg = lRes.error;
      if (bRes.ok) bans = bRes.bans || [];
      if (aRes.ok) audit = aRes.events || [];
      loaded = true;
    } catch (e) {
      errorMsg = String(e && e.message || e);
    }
    loading = false;
    render(body, ctx, ui);
  }

  function filterLogs() {
    const q = searchText.trim().toLowerCase();
    return logs.filter((l) => {
      if (filterKind === "GUEST" && l.isRegistered) return false;
      if (filterKind === "REG" && !l.isRegistered) return false;
      if (filterKind === "BLOCKED" && !l.wasBlocked) return false;
      if (filterKind === "AUTH_FAIL" && l.eventType !== "ADMIN_AUTH_FAIL") return false;
      if (!q) return true;
      return [
        l.ip, l.countryCode, l.countryName, l.city, l.isp, l.asn,
        l.email, l.phone, l.displayName, l.deviceId, l.deviceLabel,
        l.userAgent, l.referrer, l.entryUrl, l.blockReason, l.eventType
      ].join(" ").toLowerCase().includes(q);
    });
  }

  function render(body, ctx, ui) {
    const cu = CU();
    const sec = SEC();
    if (!sec || !cu) {
      body.innerHTML = `<div class="empty-inline-hint">Модуль безпеки ще завантажується...</div>`;
      return;
    }
    const isAdmin = cu.isAdminSignedIn();
    if (!isAdmin) {
      body.innerHTML = `
        <div class="device-guide-box stack-sm" style="border-color:rgba(255,87,34,0.45);">
          <div style="display:flex;align-items:center;gap:8px;font-weight:800;">
            <span style="color:#FF5722;">${SVG_SHIELD}</span>
            <span>Центр безпеки YaHalyava (Потрібен вхід Google)</span>
          </div>
          <p style="margin:0;font-size:0.9em;opacity:0.9;">
            Щоб бачити журнал усіх відвідувачів (гостей і зареєстрованих), країни, провайдерів, вмикати/вимикати захист, блокувати країни/IP та завантажувати довідку для кіберполіції, увійдіть у вкладці <b>Користувачі</b> через Google <b>waveyaro@gmail.com</b>.
          </p>
          <div class="admin-toolbar">
            <button class="primary-btn" id="secGoUsersAuthBtn" type="button">Перейти до входу Google</button>
          </div>
        </div>
      `;
      const go = body.querySelector("#secGoUsersAuthBtn");
      if (go) go.onclick = () => ui.setCommunitySub("users");
      return;
    }

    if (!loaded && !loading) {
      setTimeout(() => loadAll(body, ctx, ui, true), 40);
    }

    const activeCfg = cfg || sec.getLastConfig() || sec.DEFAULT_CONFIG;
    const countryCodes = String(activeCfg.blockedCountries || "").split(",").filter(Boolean);
    const todayStart = new Date();
    todayStart.setHours(0, 0, 0, 0);
    const todayCount = logs.filter((l) => (Number(l.createdAtMillis) || 0) >= todayStart.getTime()).length;
    const guestCount = logs.filter((l) => !l.isRegistered).length;
    const blockedCount = logs.filter((l) => l.wasBlocked).length;
    const filtered = filterLogs();

    body.innerHTML = `
      <div class="device-guide-box stack-sm" style="border-color:rgba(0,137,123,0.45);">
        <div style="display:flex;flex-wrap:wrap;align-items:center;justify-content:space-between;gap:8px;">
          <div style="display:flex;align-items:center;gap:8px;font-weight:800;">
            <span style="color:#00897B;">${SVG_SHIELD}</span>
            <span>Центр безпеки: ${activeCfg.loggingEnabled ? "Журнал УВІМК" : "Журнал ВИМК"} • ${activeCfg.countryBlockEnabled ? "Геоблок УВІМК (" + esc(countryCodes.join(", ") || "—") + ")" : "Геоблок ВИМК"}</span>
          </div>
          <button class="secondary-btn" id="secRefreshBtn" type="button">${SVG_REFRESH} ${loading ? "Оновлення..." : "Оновити"}</button>
        </div>
        ${errorMsg ? `<div class="empty-inline-hint">Помилка завантаження: ${esc(errorMsg)}</div>` : ""}
        <div style="display:flex;flex-wrap:wrap;gap:8px;font-size:0.86em;">
          <span class="cat-chip">Сьогодні: <b>${todayCount}</b></span>
          <span class="cat-chip">Всього в журналі: <b>${logs.length}</b></span>
          <span class="cat-chip">Гостей: <b>${guestCount}</b></span>
          <span class="cat-chip">Заблоковано: <b>${blockedCount}</b></span>
          <span class="cat-chip">Ручних банів: <b>${bans.length}</b></span>
        </div>

        <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(210px,1fr));gap:8px;padding-top:4px;">
          <label style="display:flex;align-items:center;gap:8px;cursor:pointer;font-size:0.9em;">
            <input type="checkbox" id="secToggleLogging" ${activeCfg.loggingEnabled ? "checked" : ""} />
            <span>Записувати всіх відвідувачів</span>
          </label>
          <label style="display:flex;align-items:center;gap:8px;cursor:pointer;font-size:0.9em;">
            <input type="checkbox" id="secToggleCountry" ${activeCfg.countryBlockEnabled ? "checked" : ""} />
            <span>Блокувати вибрані країни</span>
          </label>
          <label style="display:flex;align-items:center;gap:8px;cursor:pointer;font-size:0.9em;">
            <input type="checkbox" id="secToggleFull" ${activeCfg.fullScreenBlock ? "checked" : ""} />
            <span>Повноекранний екран блоку</span>
          </label>
          <label style="display:flex;align-items:center;gap:8px;cursor:pointer;font-size:0.9em;">
            <input type="checkbox" id="secToggleBots" ${activeCfg.allowSearchBots ? "checked" : ""} />
            <span>Пропускати Googlebot (SEO)</span>
          </label>
        </div>
      </div>

      <div class="device-guide-box stack-sm">
        <div style="font-weight:800;">${SVG_GLOBE} Блокування країн (вручну, ISO-коди)</div>
        <div style="display:flex;flex-wrap:wrap;gap:6px;align-items:center;">
          ${["RU", "BY", "IR", "KP"].map((cc) => {
            const on = countryCodes.indexOf(cc) !== -1;
            return `<button class="cat-chip focusable ${on ? "is-active" : ""}" data-sec-cc="${cc}" type="button">${on ? "✕ " : "+ "}${cc}</button>`;
          }).join("")}
        </div>
        <div class="admin-toolbar">
          <input class="search-input" id="secCountriesInput" type="text" placeholder="RU,BY (через кому)" value="${esc(activeCfg.blockedCountries)}" />
          <input class="search-input" id="secBlockMsgInput" type="text" placeholder="Текст на екрані блокування" value="${esc(activeCfg.blockMessage)}" />
          <button class="primary-btn" id="secSaveCfgBtn" type="button">Зберегти налаштування</button>
        </div>
      </div>

      <div class="device-guide-box stack-sm">
        <div style="font-weight:800;">${SVG_BAN} Ручне блокування IP або ID пристрою</div>
        <div class="admin-toolbar">
          <select class="search-input" id="secBanKind" style="max-width:130px;">
            <option value="IP">IP-адреса</option>
            <option value="DEVICE">ID пристрою</option>
            <option value="ACCOUNT">Email / тел</option>
          </select>
          <input class="search-input" id="secBanValue" type="text" placeholder="Наприклад: 185.x.x.x" />
          <select class="search-input" id="secBanDur" style="max-width:140px;">
            <option value="3600000">1 година</option>
            <option value="86400000">24 години</option>
            <option value="604800000">7 днів</option>
            <option value="2592000000" selected>30 днів</option>
            <option value="31536000000">1 рік</option>
            <option value="0">Назавжди</option>
          </select>
          <input class="search-input" id="secBanReason" type="text" placeholder="Причина (бот, троль, шахрай)" />
          <button class="primary-btn" id="secAddBanBtn" type="button">Заблокувати</button>
        </div>
        ${bans.length ? `<div class="stack-sm" style="max-height:190px;overflow:auto;">${bans.map((b, i) => `
          <div style="display:flex;flex-wrap:wrap;align-items:center;justify-content:space-between;gap:8px;padding:8px 10px;border:1px solid rgba(148,163,184,0.28);border-radius:10px;font-size:0.86em;">
            <div><b>[${esc(b.kind)}] ${esc(b.rawValue)}</b> • ${fmtDur(b.blockedUntilMillis)} ${b.reason ? "• " + esc(b.reason) : ""}</div>
            <button class="secondary-btn" data-sec-unban="${i}" type="button">Зняти блок</button>
          </div>
        `).join("")}</div>` : `<div class="empty-inline-hint">Активних ручних блокувань поки немає.</div>`}
      </div>

      <div class="device-guide-box stack-sm">
        <div style="display:flex;flex-wrap:wrap;align-items:center;justify-content:space-between;gap:8px;">
          <div style="font-weight:800;">${SVG_LIST} Журнал відвідувачів (${filtered.length} / ${logs.length})</div>
          <div style="display:flex;flex-wrap:wrap;gap:6px;">
            <button class="secondary-btn" id="secExpTxt" type="button">${SVG_DL} TXT (Кіберполіція)</button>
            <button class="secondary-btn" id="secExpCsv" type="button">${SVG_DL} CSV</button>
            <button class="secondary-btn" id="secExpJson" type="button">${SVG_DL} JSON</button>
            <button class="secondary-btn" id="secPurgeBtn" type="button">Очистити &gt;30 дн.</button>
          </div>
        </div>
        <div style="display:flex;flex-wrap:wrap;gap:6px;">
          ${[
            ["ALL", "Всі"],
            ["GUEST", "Гості"],
            ["REG", "Зареєстровані"],
            ["BLOCKED", "Заблоковані"],
            ["AUTH_FAIL", "Помилки адмінки"]
          ].map(([k, lbl]) => `<button class="cat-chip focusable ${filterKind === k ? "is-active" : ""}" data-sec-flt="${k}" type="button">${lbl}</button>`).join("")}
        </div>
        <input class="search-input" id="secSearchInput" type="text" placeholder="Пошук по IP, країні, місту, провайдеру, email, пристрою..." value="${esc(searchText)}" />
        <div class="stack-sm" style="max-height:460px;overflow:auto;">
          ${filtered.slice(0, 120).map((l, idx) => `
            <div style="border:1px solid ${l.wasBlocked ? "rgba(239,68,68,0.5)" : "rgba(148,163,184,0.28)"};border-radius:12px;padding:10px 12px;font-size:0.84em;line-height:1.45;">
              <div style="display:flex;flex-wrap:wrap;justify-content:space-between;gap:6px;margin-bottom:4px;">
                <div>
                  <b>${esc(l.countryCode || "??")}</b> ${esc(l.city || l.countryName || "")} •
                  <b>${esc(l.ip || "—")}</b>
                  ${l.isProxyHint ? `<span style="color:#D97706;font-weight:700;"> [VPN/Proxy?]</span>` : ""}
                  ${l.wasBlocked ? `<span style="color:#DC2626;font-weight:700;"> [ЗАБЛОКОВАНО]</span>` : ""}
                  <span style="opacity:0.78;"> • ${esc(l.eventType)} • ${esc(l.platform)}</span>
                </div>
                <span style="opacity:0.78;">${esc(sec.formatKyivTime(l.createdAtMillis))}</span>
              </div>
              <div><b>Провайдер:</b> ${esc([l.isp, l.asn].filter(Boolean).join(" ") || "—")} | <b>Пристрій:</b> ${esc(l.deviceLabel || "—")} ${l.screen ? "(" + esc(l.screen) + ")" : ""}</div>
              <div><b>Статус:</b> ${l.isRegistered ? "Зареєстрований (" + esc(l.email || l.phone || l.displayName || l.accountDocId) + ")" : "Гість"} | <b>Мова/TZ:</b> ${esc(l.language || "—")} / ${esc(l.timezone || "—")}</div>
              ${l.referrer ? `<div style="word-break:break-all;"><b>Звідки прийшов:</b> ${esc(l.referrer)}</div>` : ""}
              ${l.blockReason ? `<div style="color:#DC2626;"><b>Причина:</b> ${esc(l.blockReason)}</div>` : ""}
              <div style="display:flex;flex-wrap:wrap;gap:6px;margin-top:8px;">
                ${l.ip ? `<button class="secondary-btn" data-sec-banip="${idx}" type="button">Бан IP</button>` : ""}
                ${l.countryCode ? `<button class="secondary-btn" data-sec-bancc="${idx}" type="button">Бан ${esc(l.countryCode)}</button>` : ""}
                <button class="secondary-btn" data-sec-expone="${idx}" type="button">${SVG_DL} Довідка TXT</button>
              </div>
            </div>
          `).join("") || `<div class="empty-inline-hint">${loading ? "Завантаження журналу..." : "Записів за цим фільтром поки немає."}</div>`}
        </div>
      </div>

      <div class="device-guide-box stack-sm">
        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
          <div style="font-weight:800;">${SVG_SHIELD} Журнал входів та дій адміна (${audit.length})</div>
          <button class="secondary-btn" id="secToggleAuditBtn" type="button">${showAudit ? "Згорнути" : "Показати"}</button>
        </div>
        ${showAudit ? `<div class="stack-sm" style="max-height:240px;overflow:auto;font-size:0.83em;">
          ${audit.map((a) => `
            <div style="padding:6px 10px;border-bottom:1px solid rgba(148,163,184,0.2);">
              <b>${esc(a.action)}</b> • ${esc(a.target || "—")} • ${esc(a.actorEmail || "—")} • ${esc(a.platform || "")} ${a.ip ? "(" + esc(a.ip) + ")" : ""} — ${esc(sec.formatKyivTime(a.createdAtMillis))}
              ${a.details ? `<div style="opacity:0.8;">${esc(a.details)}</div>` : ""}
            </div>
          `).join("") || `<div class="empty-inline-hint">Поки порожньо.</div>`}
        </div>` : ""}
      </div>

      <div class="info-note" style="font-size:0.85em;line-height:1.5;">
        <b>Важливі поради після інциденту з Google:</b><br/>
        1) Увімкни <b>2FA / Passkey</b> на <b>waveyaro@gmail.com</b> та вийди з незнайомих пристроїв у налаштуваннях Google.<br/>
        2) Для жорсткої мережевої блокировки країн (ще до завантаження сторінки) можна безкоштовно увімкнути <b>Cloudflare WAF → Geo-Block</b> перед доменом <code>yahalyva.pp.ua</code>.
      </div>
    `;

    body.querySelector("#secRefreshBtn").onclick = () => loadAll(body, ctx, ui, true);

    body.querySelectorAll("[data-sec-cc]").forEach((btn) => {
      btn.onclick = () => {
        const cc = btn.dataset.secCc;
        const inp = body.querySelector("#secCountriesInput");
        const cur = sec.normalizeCountries(inp.value).split(",").filter(Boolean);
        const i = cur.indexOf(cc);
        if (i === -1) cur.push(cc);
        else cur.splice(i, 1);
        inp.value = cur.join(",");
      };
    });

    body.querySelector("#secSaveCfgBtn").onclick = async () => {
      const next = {
        loggingEnabled: body.querySelector("#secToggleLogging").checked,
        countryBlockEnabled: body.querySelector("#secToggleCountry").checked,
        fullScreenBlock: body.querySelector("#secToggleFull").checked,
        allowSearchBots: body.querySelector("#secToggleBots").checked,
        blockedCountries: sec.normalizeCountries(body.querySelector("#secCountriesInput").value),
        blockMessage: body.querySelector("#secBlockMsgInput").value
      };
      const r = await sec.adminSaveConfig(next);
      if (r.ok) {
        cfg = r.config;
        toast("✓ Налаштування безпеки збережено");
        render(body, ctx, ui);
      } else {
        toast("⚠ Помилка: " + (r.error || "не вдалося зберегти"));
      }
    };

    body.querySelector("#secAddBanBtn").onclick = async () => {
      const kind = body.querySelector("#secBanKind").value;
      const val = body.querySelector("#secBanValue").value.trim();
      const dur = Number(body.querySelector("#secBanDur").value) || 0;
      const reason = body.querySelector("#secBanReason").value.trim();
      if (!val) { toast("Введи IP або ID пристрою"); return; }
      const until = dur > 0 ? Date.now() + dur : 0;
      const r = await sec.adminAddManualBan(kind, val, until, reason);
      if (r.ok) {
        toast("✓ Блокування додано");
        loadAll(body, ctx, ui, true);
      } else {
        toast("⚠ " + (r.error || "Помилка блокування"));
      }
    };

    body.querySelectorAll("[data-sec-unban]").forEach((btn) => {
      btn.onclick = async () => {
        const b = bans[Number(btn.dataset.secUnban)];
        if (!b) return;
        const r = await sec.adminRemoveManualBan(b);
        if (r.ok) { toast("✓ Блокування знято"); loadAll(body, ctx, ui, true); }
      };
    });

    body.querySelectorAll("[data-sec-flt]").forEach((btn) => {
      btn.onclick = () => { filterKind = btn.dataset.secFlt; render(body, ctx, ui); };
    });

    const si = body.querySelector("#secSearchInput");
    if (si) si.oninput = () => { searchText = si.value; render(body, ctx, ui); };

    body.querySelector("#secExpTxt").onclick = () => sec.buildCyberpoliceReport(filtered, "txt");
    body.querySelector("#secExpCsv").onclick = () => sec.buildCyberpoliceReport(filtered, "csv");
    body.querySelector("#secExpJson").onclick = () => sec.buildCyberpoliceReport(filtered, "json");

    body.querySelector("#secPurgeBtn").onclick = async () => {
      if (!confirm("Видалити записи журналу старші за 30 днів?")) return;
      const r = await sec.adminPurgeOldLogs(30);
      toast(`✓ Видалено старих записів: ${r.deleted || 0}`);
      loadAll(body, ctx, ui, true);
    };

    body.querySelectorAll("[data-sec-banip]").forEach((btn) => {
      btn.onclick = async () => {
        const l = filtered[Number(btn.dataset.secBanip)];
        if (!l || !l.ip) return;
        const r = await sec.adminAddManualBan("IP", l.ip, Date.now() + 30 * 86400000, "Блокування з журналу безпеки");
        if (r.ok) { toast(`✓ IP ${l.ip} заблоковано на 30 дн.`); loadAll(body, ctx, ui, true); }
      };
    });

    body.querySelectorAll("[data-sec-bancc]").forEach((btn) => {
      btn.onclick = async () => {
        const l = filtered[Number(btn.dataset.secBancc)];
        if (!l || !l.countryCode) return;
        const cur = sec.normalizeCountries(activeCfg.blockedCountries).split(",").filter(Boolean);
        if (cur.indexOf(l.countryCode) === -1) cur.push(l.countryCode);
        const r = await sec.adminSaveConfig(Object.assign({}, activeCfg, { countryBlockEnabled: true, blockedCountries: cur.join(",") }));
        if (r.ok) { cfg = r.config; toast(`✓ Країну ${l.countryCode} додано у блок`); render(body, ctx, ui); }
      };
    });

    body.querySelectorAll("[data-sec-expone]").forEach((btn) => {
      btn.onclick = () => {
        const l = filtered[Number(btn.dataset.secExpone)];
        if (l) sec.buildCyberpoliceReport([l], "txt");
      };
    });

    body.querySelector("#secToggleAuditBtn").onclick = () => {
      showAudit = !showAudit;
      render(body, ctx, ui);
    };
  }

  window.YaHalyavaAdminSecurity = { render };
})();
