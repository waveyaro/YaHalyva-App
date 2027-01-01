/* YaHalyava Admin Affiliate & Growth Panel — 0–100% Commission Rates, Sales Ledger & Expired Votes Queue */
/* Chrome 109 / Windows 7 safe — 100% inline SVGs */
(function () {
  "use strict";

  var state = {
    cfg: { enabled: false, defaultPercent: 0, attributionDays: 30, payoutNote: "" },
    partners: [],
    sales: [],
    clicks: [],
    voteStats: [],
    search: "",
    loading: false,
    error: ""
  };

  function G() { return window.YaHalyavaGrowth || null; }
  function CU() { return window.YaHalyavaCloudUsers || null; }
  function esc(s) {
    return String(s == null ? "" : s)
      .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;").replace(/'/g, "&#39;");
  }
  function toast(msg) {
    var el = document.getElementById("toastBanner");
    if (!el) return;
    el.textContent = msg;
    el.hidden = false;
    clearTimeout(el._yhTimer);
    el._yhTimer = setTimeout(function () { el.hidden = true; }, 3200);
  }

  function readJwtInfo(cu) {
    try {
      var s = cu && cu.readFbSession ? cu.readFbSession() : null;
      if (!s || !s.idToken) return "немає токена";
      var parts = String(s.idToken).split(".");
      if (parts.length < 2) return s.email || "некоректний токен";
      var b64 = parts[1].replace(/-/g, "+").replace(/_/g, "/");
      var json = JSON.parse(atob(b64));
      var expLeft = json.exp ? Math.round((json.exp * 1000 - Date.now()) / 60000) : 0;
      return (json.email || s.email || "?") +
        " • verified=" + String(json.email_verified) +
        " • aud=" + (json.aud || "?") +
        " • exp=" + (expLeft >= 0 ? expLeft + "хв" : "ПРОСТРОЧЕНО");
    } catch (e) {
      var s2 = cu && cu.readFbSession ? cu.readFbSession() : null;
      return s2 ? (s2.email + " • verified=" + s2.emailVerified) : "помилка токена";
    }
  }

  function explainError(e, cu, label) {
    var msg = (e && e.message) ? String(e.message) : String(e || "");
    var isPerm = e && (e.code === "AUTH_REQUIRED" || e.code === "PERMISSION_DENIED" || e.status === 401 || e.status === 403);
    if (isPerm) {
      return "Немає доступу (" + (label || "запит") + ", HTTP " + (e.status || 403) + "). Сесія: " + readJwtInfo(cu) +
        ". Натисніть «Перейти до входу Google» і увійдіть через waveyaro@gmail.com.";
    }
    return (label ? label + ": " : "") + msg;
  }

  async function refreshAll(container, ctx, ui) {
    var g = G();
    var cu = CU();
    if (!g || !cu || !cu.isAdminSignedIn()) return;
    state.loading = true;
    state.error = "";
    state.needAuth = false;
    draw(container, ctx, ui);
    var errs = [];
    try {
      var cfgRes = await g.fetchAffiliateConfig(true);
      state.cfg = cfgRes || state.cfg;
    } catch (e) {}

    var tasks = [
      { key: "partners", fn: function () { return g.adminListPartners(); } },
      { key: "sales", fn: function () { return g.adminListSales(); } },
      { key: "clicks", fn: function () { return g.adminListClicks(); } },
      { key: "votes", fn: function () { return g.fsListCollection("deal_vote_stats", false); } }
    ];
    for (var i = 0; i < tasks.length; i++) {
      var t = tasks[i];
      try {
        var val = await t.fn();
        if (t.key === "partners") state.partners = val || [];
        else if (t.key === "sales") state.sales = val || [];
        else if (t.key === "clicks") state.clicks = val || [];
        else if (t.key === "votes") {
          state.voteStats = (val || []).filter(function (v) { return (v.expiredCount || 0) > 0; })
            .sort(function (a, b) { return (b.expiredCount || 0) - (a.expiredCount || 0); });
        }
      } catch (e) {
        if (t.key !== "votes") {
          if (e && (e.code === "AUTH_REQUIRED" || e.code === "PERMISSION_DENIED" || e.status === 401 || e.status === 403)) {
            state.needAuth = true;
          }
          errs.push(t.key + ": " + ((e && e.status) ? "HTTP " + e.status : (e && e.message || e)));
        }
      }
    }
    if (state.needAuth) {
      state.error = "Немає доступу до даних партнерки (" + errs.join(", ") + "). Сесія: " + readJwtInfo(cu) + ". Перезайдіть через Google waveyaro@gmail.com у вкладці «Користувачі».";
    } else if (errs.length) {
      state.error = errs.join(" | ");
    }
    state.loading = false;
    draw(container, ctx, ui);
  }

  function render(container, ctx, ui) {
    var cu = CU();
    if (!cu || !cu.isAdminSignedIn()) {
      container.innerHTML =
        '<div class="info-note" style="padding:14px;">' +
        '<strong>Партнерка та комісії YaTech (0–100%)</strong>' +
        '<p style="margin:6px 0 0;font-size:0.9em;opacity:0.85;">Увійдіть через Google <b>waveyaro@gmail.com</b> у вкладці <b>Користувачі</b>, щоб керувати відсотками (від 0% до 100%), підтверджувати продажі техніки та переглядати баланси всіх партнерів.</p>' +
        '</div>';
      return;
    }
    if (!state.partners.length && !state.sales.length && !state.loading && !state.error) {
      refreshAll(container, ctx, ui);
      return;
    }
    draw(container, ctx, ui);
  }

  function draw(container, ctx, ui) {
    var g = G();
    var money = g ? g.fmtMoney : function (n) { return (Number(n) || 0) + " ₴"; };
    var totalPending = 0, totalApproved = 0, totalPaid = 0;
    state.partners.forEach(function (p) {
      totalPending += Number(p.pendingUah) || 0;
      totalApproved += Number(p.approvedUah) || 0;
      totalPaid += Number(p.paidOutUah) || 0;
    });
    var q = state.search.trim().toLowerCase();
    var filteredPartners = state.partners.filter(function (p) {
      if (!q) return true;
      return [p.displayName, p.email, p.refCode, p.payoutContact].join(" ").toLowerCase().includes(q);
    });

    var partnerOpts = state.partners.map(function (p) {
      var r = g ? g.effectiveRate(p, state.cfg) : state.cfg.defaultPercent;
      return '<option value="' + esc(p.userId) + '" data-ref="' + esc(p.refCode) + '" data-rate="' + r + '">' +
        esc(p.displayName || p.email || p.refCode) + ' (' + esc(p.refCode) + ' • ' + r + '%)</option>';
    }).join("");

    container.innerHTML =
      '<div style="display:flex;flex-wrap:wrap;justify-content:space-between;align-items:center;gap:8px;margin-bottom:10px;">' +
      '<strong>Партнерка та комісії YaTech (0–100%) <small style="opacity:0.55;font-weight:600;">v3</small></strong>' +
      '<div style="display:flex;gap:6px;flex-wrap:wrap;">' +
      '<button type="button" class="secondary-btn" id="affRefreshBtn">' + (state.loading ? "Оновлення..." : "Оновити") + '</button>' +
      '<button type="button" class="secondary-btn" id="affExportCsvBtn">Експорт CSV</button>' +
      '</div></div>' +
      (state.error
        ? '<div class="empty-inline-hint" style="border-color:rgba(255,87,34,0.5);margin-bottom:10px;">' +
          '<div>' + esc(state.error) + '</div>' +
          (state.needAuth && ui && ui.setCommunitySub
            ? '<div style="margin-top:8px;"><button type="button" class="primary-btn" id="affGoUsersBtn">Перейти до входу Google</button></div>'
            : '') +
          '</div>'
        : '') +

      '<div class="yh-kpi-grid">' +
      '<div class="yh-kpi-card"><small>Партнерів / Кліків</small><strong>' + state.partners.length + ' / ' + state.clicks.length + '</strong></div>' +
      '<div class="yh-kpi-card is-warn"><small>Очікує (усі)</small><strong>' + money(totalPending) + '</strong></div>' +
      '<div class="yh-kpi-card is-ok"><small>До виплати (усі)</small><strong>' + money(totalApproved) + '</strong></div>' +
      '<div class="yh-kpi-card is-gold"><small>Всього виплачено</small><strong>' + money(totalPaid) + '</strong></div>' +
      '</div>' +

      '<div class="admin-row-card is-column" style="padding:12px;margin-bottom:10px;">' +
      '<div style="font-weight:800;margin-bottom:8px;">Базові налаштування програми</div>' +
      '<div style="display:flex;flex-wrap:wrap;gap:10px;align-items:center;">' +
      '<label style="display:flex;align-items:center;gap:6px;font-weight:700;"><input type="checkbox" id="affEnabledCb" ' + (state.cfg.enabled ? "checked" : "") + ' /> Увімкнена</label>' +
      '<label>Базовий % (0–100): <input type="number" id="affDefPct" min="0" max="100" step="0.5" value="' + esc(state.cfg.defaultPercent) + '" class="admin-inline-input" style="width:76px;" /></label>' +
      '<label>Термін (днів): <input type="number" id="affAttrDays" min="1" max="90" value="' + esc(state.cfg.attributionDays || 30) + '" class="admin-inline-input" style="width:70px;" /></label>' +
      '</div>' +
      '<div style="display:flex;flex-wrap:wrap;gap:8px;margin-top:8px;">' +
      '<input type="text" id="affPayoutNote" class="admin-inline-input" style="flex:1;min-width:220px;" value="' + esc(state.cfg.payoutNote || "") + '" placeholder="Примітка про умови виплати (показується партнерам)" />' +
      '<button type="button" class="primary-btn" id="affSaveCfgBtn">Зберегти ставку</button>' +
      '</div></div>' +

      '<div class="admin-row-card is-column" style="padding:12px;margin-bottom:10px;">' +
      '<div style="font-weight:800;margin-bottom:8px;">Додати / підтвердити продаж техніки YaTech</div>' +
      (state.partners.length === 0
        ? '<div class="empty-inline-hint">Ще немає зареєстрованих партнерів. Щойно користувач відкриє «Заробіток YaTech», він з\'явиться тут.</div>'
        : '<div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(160px,1fr));gap:8px;">' +
          '<select id="affSalePartner" class="admin-inline-input">' + partnerOpts + '</select>' +
          '<input type="text" id="affSaleItem" class="admin-inline-input" placeholder="Товар (напр. EcoFlow DELTA 2)" />' +
          '<input type="text" id="affSaleBrand" class="admin-inline-input" placeholder="Бренд (напр. EcoFlow)" />' +
          '<input type="number" id="affSaleOrderUah" class="admin-inline-input" min="0" placeholder="Сума замовлення (₴)" />' +
          '<input type="number" id="affSalePct" class="admin-inline-input" min="0" max="100" step="0.5" placeholder="Ставка % (0–100)" />' +
          '<select id="affSaleStatus" class="admin-inline-input"><option value="PENDING">Очікує</option><option value="APPROVED" selected>Нараховано</option><option value="PAID">Виплачено</option></select>' +
          '</div>' +
          '<div style="display:flex;flex-wrap:wrap;gap:8px;align-items:center;margin-top:8px;">' +
          '<input type="text" id="affSaleNote" class="admin-inline-input" style="flex:1;min-width:200px;" placeholder="Коментар / контакт покупця (опційно)" />' +
          '<span id="affSalePreview" style="font-weight:800;color:var(--emerald);">Нарахування: 0 ₴</span>' +
          '<button type="button" class="primary-btn" id="affAddSaleBtn">Зберегти продаж</button>' +
          '</div>'
      ) + '</div>' +

      '<div class="admin-toolbar" style="margin:8px 0;">' +
      '<input type="search" id="affPartnerSearch" class="admin-inline-input" value="' + esc(state.search) + '" placeholder="Пошук партнера (ім\'я, email, код YH-...)" />' +
      '<span class="device-pill">Партнерів: ' + filteredPartners.length + '</span>' +
      '</div>' +
      '<div style="display:flex;flex-direction:column;gap:8px;margin-bottom:12px;">' +
      filteredPartners.map(function (p) {
        var curPct = p.useCustomPercent ? p.customPercent : state.cfg.defaultPercent;
        return '<div class="admin-row-card is-column" style="padding:10px;" data-aff-p="' + esc(p.userId) + '">' +
          '<div style="display:flex;flex-wrap:wrap;justify-content:space-between;gap:8px;">' +
          '<div><b>' + esc(p.displayName || p.email || p.userId) + '</b> • <code>' + esc(p.refCode) + '</code>' +
          '<div style="font-size:0.82em;opacity:0.8;">' + esc(p.email || "") + (p.payoutContact ? " • " + esc(p.payoutContact) : "") + ' • Замовлень: ' + (p.ordersCount || 0) + '</div></div>' +
          '<div style="text-align:right;font-size:0.84em;">' +
          'Очікує: <b>' + money(p.pendingUah) + '</b> • Доступно: <b style="color:var(--emerald);">' + money(p.approvedUah) + '</b> • Виплачено: <b>' + money(p.paidOutUah) + '</b>' +
          '</div></div>' +
          '<div style="display:flex;flex-wrap:wrap;gap:8px;align-items:center;margin-top:8px;">' +
          '<label style="font-size:0.84em;"><input type="checkbox" class="aff-use-custom" ' + (p.useCustomPercent ? "checked" : "") + ' /> Свій %:</label>' +
          '<input type="number" class="admin-inline-input aff-pct-inp" min="0" max="100" step="0.5" value="' + esc(curPct) + '" style="width:74px;" />' +
          '<label style="font-size:0.84em;"><input type="checkbox" class="aff-enabled-cb" ' + (p.partnerEnabled ? "checked" : "") + ' /> Активний</label>' +
          '<button type="button" class="secondary-btn aff-save-rate-btn">Застосувати %</button>' +
          '</div></div>';
      }).join("") +
      '</div>' +

      '<div style="font-weight:800;margin:10px 0 6px;">Журнал продажів YaTech (' + state.sales.length + ')</div>' +
      '<div style="display:flex;flex-direction:column;gap:6px;margin-bottom:12px;">' +
      (state.sales.length === 0 ? '<div class="empty-inline-hint">Продажів поки немає.</div>' : state.sales.slice(0, 60).map(function (s) {
        var cls = s.status === "PAID" ? "is-paid" : (s.status === "APPROVED" ? "is-approved" : (s.status === "CANCELLED" ? "is-cancelled" : "is-pending"));
        return '<div class="yh-ledger-row" data-sale-id="' + esc(s.saleId) + '">' +
          '<div><b>' + esc(s.itemTitle) + '</b> • <code>' + esc(s.refCode) + '</code>' +
          '<div style="font-size:0.84em;opacity:0.8;">Замовлення: ' + money(s.orderAmountUah) + ' • Ставка: ' + s.commissionPercent + '% = <b>' + money(s.commissionAmountUah) + '</b>' + (s.buyerNote ? " • " + esc(s.buyerNote) : "") + '</div></div>' +
          '<div style="display:flex;gap:5px;flex-wrap:wrap;align-items:center;">' +
          '<span class="yh-status-pill ' + cls + '">' + esc(s.status) + '</span>' +
          (s.status !== "APPROVED" ? '<button type="button" class="secondary-btn" data-sale-st="APPROVED">Нарахувати</button>' : '') +
          (s.status !== "PAID" ? '<button type="button" class="secondary-btn" data-sale-st="PAID">Виплачено</button>' : '') +
          (s.status !== "CANCELLED" ? '<button type="button" class="secondary-btn" data-sale-st="CANCELLED">Скасувати</button>' : '') +
          '</div></div>';
      }).join("")) +
      '</div>' +

      (state.voteStats.length > 0
        ? '<div class="admin-row-card" style="padding:10px;"><b>Скарги користувачів («Закінчилось»)</b>' +
          state.voteStats.slice(0, 15).map(function (v) {
            return '<div style="font-size:0.84em;padding:4px 0;border-bottom:1px dashed var(--outline);">' +
              esc(v.dealTitle || v.dealKey) + ' — <span style="color:var(--emerald);">Працює: ' + (v.worksCount || 0) + '</span> / <span style="color:#B91C1C;">Закінчилось: ' + (v.expiredCount || 0) + '</span></div>';
          }).join("") + '</div>'
        : '');

    var goUsersBtn = container.querySelector("#affGoUsersBtn");
    if (goUsersBtn && ui && ui.setCommunitySub) {
      goUsersBtn.onclick = function () { ui.setCommunitySub("users"); };
    }
    container.querySelector("#affRefreshBtn").onclick = function () { refreshAll(container, ctx, ui); };
    container.querySelector("#affExportCsvBtn").onclick = function () { g.adminExportLedgerCsv(state.partners, state.sales); toast("CSV завантажено!"); };
    container.querySelector("#affSaveCfgBtn").onclick = async function () {
      try {
        await g.adminSaveAffiliateConfig({
          enabled: container.querySelector("#affEnabledCb").checked,
          defaultPercent: Number(container.querySelector("#affDefPct").value),
          attributionDays: Number(container.querySelector("#affAttrDays").value),
          payoutNote: container.querySelector("#affPayoutNote").value
        });
        toast("Налаштування партнерки збережено!");
        refreshAll(container, ctx, ui);
      } catch (e) { state.needAuth = true; state.error = explainError(e, CU(), "Збереження ставки"); draw(container, ctx, ui); toast("Помилка збереження ставки"); }
    };

    var pSearch = container.querySelector("#affPartnerSearch");
    if (pSearch) pSearch.oninput = function () { state.search = pSearch.value; draw(container, ctx, ui); };

    var selP = container.querySelector("#affSalePartner");
    var pctInp = container.querySelector("#affSalePct");
    var ordInp = container.querySelector("#affSaleOrderUah");
    var prevEl = container.querySelector("#affSalePreview");
    function updatePreview() {
      if (!prevEl || !ordInp || !pctInp) return;
      var amt = Number(ordInp.value) || 0;
      var pct = Math.max(0, Math.min(100, Number(pctInp.value) || 0));
      prevEl.textContent = "Нарахування: " + money(Math.round(amt * pct) / 100);
    }
    if (selP && pctInp) {
      var syncPct = function () {
        var opt = selP.options[selP.selectedIndex];
        if (opt) pctInp.value = opt.dataset.rate || state.cfg.defaultPercent;
        updatePreview();
      };
      selP.onchange = syncPct;
      if (!pctInp.value) syncPct();
    }
    if (ordInp) ordInp.oninput = updatePreview;
    if (pctInp) pctInp.oninput = updatePreview;

    var addSaleBtn = container.querySelector("#affAddSaleBtn");
    if (addSaleBtn) addSaleBtn.onclick = async function () {
      var opt = selP.options[selP.selectedIndex];
      if (!opt) return;
      var itemTitle = String(container.querySelector("#affSaleItem").value || "").trim();
      var orderAmt = Number(ordInp.value) || 0;
      if (!itemTitle || orderAmt <= 0) { toast("Вкажіть товар і суму замовлення > 0."); return; }
      try {
        await g.adminCreateSale({
          partnerUid: opt.value,
          refCode: opt.dataset.ref,
          itemTitle: itemTitle,
          brandName: container.querySelector("#affSaleBrand").value,
          orderAmountUah: orderAmt,
          commissionPercent: Number(pctInp.value),
          status: container.querySelector("#affSaleStatus").value,
          buyerNote: container.querySelector("#affSaleNote").value
        });
        toast("Продаж додано й баланс партнера оновлено!");
        refreshAll(container, ctx, ui);
      } catch (e) { state.needAuth = true; state.error = explainError(e, CU(), "Додавання продажу"); draw(container, ctx, ui); toast("Помилка додавання продажу"); }
    };

    container.querySelectorAll("[data-aff-p]").forEach(function (row) {
      var uid = row.dataset.affP;
      row.querySelector(".aff-save-rate-btn").onclick = async function () {
        var useC = row.querySelector(".aff-use-custom").checked;
        var pct = Number(row.querySelector(".aff-pct-inp").value);
        var en = row.querySelector(".aff-enabled-cb").checked;
        try {
          await g.adminUpdatePartnerRate(uid, useC, pct, en);
          toast("Ставку партнера оновлено!");
          refreshAll(container, ctx, ui);
        } catch (e) { state.needAuth = true; state.error = explainError(e, CU(), "Ставка партнера"); draw(container, ctx, ui); toast("Помилка оновлення ставки"); }
      };
    });

    container.querySelectorAll("[data-sale-id]").forEach(function (row) {
      var sid = row.dataset.saleId;
      var sale = state.sales.find(function (x) { return x.saleId === sid; });
      if (!sale) return;
      row.querySelectorAll("[data-sale-st]").forEach(function (b) {
        b.onclick = async function () {
          try {
            await g.adminUpdateSaleStatus(sale, b.dataset.saleSt);
            toast("Статус змінено: " + b.dataset.saleSt);
            refreshAll(container, ctx, ui);
          } catch (e) { state.needAuth = true; state.error = explainError(e, CU(), "Статус продажу"); draw(container, ctx, ui); toast("Помилка зміни статусу"); }
        };
      });
    });
  }

  window.YaHalyavaAdminAffiliate = { render: render };
})();
