/* YaHalyava Growth Hub, Calculators, Voting & YaTech Partner Program (0-100% Admin-Controlled) */
/* Chrome 109 / Windows 7 safe — 100% inline SVGs, zero dependencies */
(function () {
  "use strict";

  var SITE_URL = "https://yahalyva.pp.ua";
  var REF_STORAGE_KEY = "yh_active_ref_v1";
  var RETENTION_LOCAL_KEY = "yh_retention_local_v1";
  var MY_VOTES_LOCAL_KEY = "yh_deal_votes_local_v1";
  var CLICK_DEDUPE_KEY = "yh_ref_clicks_sess_v1";
  var REWARD_LADDER = [10, 15, 20, 25, 30, 40, 100];

  var cachedAffConfig = null;
  var cachedVoteStats = {};
  var cachedPartner = null;
  var cachedRetention = null;

  var SVG = {
    flame: '<svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor" aria-hidden="true"><path d="M13.5.67s.74 2.65.74 4.8c0 2.06-1.35 3.73-3.41 3.73-2.07 0-3.63-1.67-3.63-3.73l.03-.36C5.21 7.51 4 10.62 4 14c0 4.42 3.58 8 8 8s8-3.58 8-8C20 8.61 17.41 3.8 13.5.67z"/></svg>',
    tag: '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"/><circle cx="7" cy="7" r="1.5" fill="currentColor"/></svg>',
    calc: '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><rect x="4" y="2" width="16" height="20" rx="2"/><line x1="8" y1="6" x2="16" y2="6"/><line x1="8" y1="11" x2="10" y2="11"/><line x1="14" y1="11" x2="16" y2="11"/><line x1="8" y1="15" x2="10" y2="15"/><line x1="14" y1="15" x2="16" y2="15"/><line x1="8" y1="19" x2="16" y2="19"/></svg>',
    wallet: '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M20 7H4a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2z"/><path d="M16 3H6a2 2 0 0 0-2 2v2h14V5a2 2 0 0 0-2-2z"/><circle cx="17" cy="13.5" r="1.5" fill="currentColor"/></svg>',
    thumbUp: '<svg viewBox="0 0 24 24" width="13" height="13" fill="currentColor" aria-hidden="true"><path d="M1 21h4V9H1v12zm22-11c0-1.1-.9-2-2-2h-6.31l.95-4.57.03-.32c0-.41-.17-.79-.44-1.06L14.17 1 7.59 7.59C7.22 7.95 7 8.45 7 9v10c0 1.1.9 2 2 2h9c.83 0 1.54-.5 1.84-1.22l3.02-7.05c.09-.23.14-.47.14-.73v-2z"/></svg>',
    thumbDown: '<svg viewBox="0 0 24 24" width="13" height="13" fill="currentColor" aria-hidden="true"><path d="M15 3H6c-.83 0-1.54.5-1.84 1.22l-3.02 7.05c-.09.23-.14.47-.14.73v2c0 1.1.9 2 2 2h6.31l-.95 4.57-.03.32c0 .41.17.79.44 1.06L9.83 23l6.59-6.59c.36-.36.58-.86.58-1.41V5c0-1.1-.9-2-2-2zm4 0v12h4V3h-4z"/></svg>',
    share: '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><line x1="8.59" y1="13.51" x2="15.42" y2="17.49"/><line x1="15.41" y1="6.51" x2="8.59" y2="10.49"/></svg>',
    shield: '<svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor" aria-hidden="true"><path d="M12 1L3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4z"/></svg>'
  };

  function CU() { return window.YaHalyavaCloudUsers || null; }
  function esc(s) {
    return String(s == null ? "" : s)
      .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;").replace(/'/g, "&#39;");
  }

  function showToast(msg) {
    var el = document.getElementById("toastBanner");
    if (!el) return;
    el.textContent = msg;
    el.hidden = false;
    clearTimeout(el._yhTimer);
    el._yhTimer = setTimeout(function () { el.hidden = true; }, 3200);
  }

  function todayIso() {
    var d = new Date();
    var m = String(d.getMonth() + 1).padStart(2, "0");
    var day = String(d.getDate()).padStart(2, "0");
    return d.getFullYear() + "-" + m + "-" + day;
  }

  function daysDiff(isoA, isoB) {
    if (!isoA || !isoB) return 999;
    var a = Date.parse(isoA + "T00:00:00Z");
    var b = Date.parse(isoB + "T00:00:00Z");
    if (isNaN(a) || isNaN(b)) return 999;
    return Math.round((b - a) / 86400000);
  }

  function fmtMoney(num) {
    var n = Math.round((Number(num) || 0) * 100) / 100;
    return n.toLocaleString("uk-UA", { minimumFractionDigits: n % 1 === 0 ? 0 : 2, maximumFractionDigits: 2 }) + " ₴";
  }

  function sanitizeId(raw) {
    return String(raw || "").replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 100) || "item";
  }

  function isValidRefCode(code) {
    return /^[A-Z0-9-]{4,24}$/.test(String(code || ""));
  }

  function randomRefCode(seed) {
    var clean = String(seed || "").toUpperCase().replace(/[^A-Z0-9]/g, "").slice(0, 6);
    var suffix = Math.random().toString(36).slice(2, 6).toUpperCase().replace(/[^A-Z0-9]/g, "X");
    var base = "YH-" + (clean.length >= 3 ? clean.slice(0, 3) + suffix : (clean + suffix).slice(0, 6));
    return base.slice(0, 12);
  }

  function toFsVal(v) {
    if (v === null || v === undefined) return { nullValue: null };
    if (typeof v === "boolean") return { booleanValue: v };
    if (typeof v === "number") {
      if (Number.isInteger(v)) return { integerValue: String(v) };
      return { doubleValue: v };
    }
    if (v instanceof Date) return { timestampValue: v.toISOString() };
    return { stringValue: String(v) };
  }

  function fromFsVal(cell) {
    if (!cell || typeof cell !== "object") return undefined;
    if ("stringValue" in cell) return cell.stringValue;
    if ("booleanValue" in cell) return cell.booleanValue;
    if ("integerValue" in cell) return Number(cell.integerValue);
    if ("doubleValue" in cell) return Number(cell.doubleValue);
    if ("timestampValue" in cell) return cell.timestampValue;
    if ("nullValue" in cell) return null;
    return undefined;
  }

  function fromFsDoc(doc) {
    if (!doc || !doc.fields) return null;
    var out = {};
    Object.keys(doc.fields).forEach(function (k) { out[k] = fromFsVal(doc.fields[k]); });
    out._name = doc.name || "";
    return out;
  }

  function fsFields(obj) {
    var f = {};
    Object.keys(obj).forEach(function (k) {
      if (obj[k] !== undefined && obj[k] !== null) f[k] = toFsVal(obj[k]);
    });
    return { fields: f };
  }

  function fsBase() {
    var c = CU();
    return c && c.FIRESTORE_BASE ? c.FIRESTORE_BASE : "https://firestore.googleapis.com/v1/projects/gen-lang-client-0180690735/databases/ai-studio-android-yahalyav-8c739cee-f8a4-4107-b17c-e111cec345a9/documents";
  }

  async function fsFetch(path, opts, useAuth) {
    var headers = { "Content-Type": "application/json" };
    if (useAuth) {
      var c = CU();
      var token = c && c.getValidIdToken ? await c.getValidIdToken() : "";
      if (!token) {
        var authErr = new Error("AUTH_REQUIRED: Потрібно повторно увійти через Google (waveyaro@gmail.com).");
        authErr.status = 401;
        authErr.code = "AUTH_REQUIRED";
        throw authErr;
      }
      headers.Authorization = "Bearer " + token;
    }
    var res = await fetch(fsBase() + path, Object.assign({}, opts || {}, { headers: Object.assign(headers, (opts && opts.headers) || {}) }));
    if (!res.ok) {
      var errTxt = "";
      try { errTxt = await res.text(); } catch (e) {}
      var err = new Error("FS_" + res.status + ": " + errTxt.slice(0, 180));
      err.status = res.status;
      if (res.status === 401 || res.status === 403) err.code = "PERMISSION_DENIED";
      throw err;
    }
    if (res.status === 204) return null;
    return res.json();
  }

  async function fsPatch(path, obj, useAuth) {
    var keys = Object.keys(obj).filter(function (k) { return obj[k] !== undefined && obj[k] !== null; });
    var qs = keys.map(function (k) { return "updateMask.fieldPaths=" + encodeURIComponent(k); }).join("&");
    return fsFetch(path + (qs ? "?" + qs : ""), { method: "PATCH", body: JSON.stringify(fsFields(obj)) }, useAuth);
  }

  async function fsListCollection(colPath, useAuth) {
    // Use structuredQuery (:runQuery) — on named Firestore DBs documents.list GET can return 403 even when list rules allow access.
    var rows = await fsFetch(":runQuery", {
      method: "POST",
      body: JSON.stringify({
        structuredQuery: {
          from: [{ collectionId: colPath }],
          limit: 300
        }
      })
    }, useAuth);
    var docs = [];
    (Array.isArray(rows) ? rows : []).forEach(function (r) {
      if (r && r.document) {
        var parsed = fromFsDoc(r.document);
        if (parsed) docs.push(parsed);
      }
    });
    return docs;
  }

  function getSession() {
    var c = CU();
    return c && c.readFbSession ? c.readFbSession() : null;
  }

  /* ── 1. Affiliate Config & Attribution (?ref=YH-XXXX) ── */
  async function fetchAffiliateConfig(force) {
    if (cachedAffConfig && !force) return cachedAffConfig;
    try {
      var doc = fromFsDoc(await fsFetch("/affiliate_config/global", { method: "GET" }, false));
      cachedAffConfig = doc || { enabled: false, defaultPercent: 0, attributionDays: 30, payoutNote: "" };
    } catch (e) {
      cachedAffConfig = { enabled: false, defaultPercent: 0, attributionDays: 30, payoutNote: "" };
    }
    return cachedAffConfig;
  }

  function getActiveRefEntry() {
    try {
      var raw = JSON.parse(localStorage.getItem(REF_STORAGE_KEY) || "null");
      if (!raw || !isValidRefCode(raw.code)) return null;
      var maxDays = (cachedAffConfig && cachedAffConfig.attributionDays) || 30;
      if (Date.now() - (raw.ts || 0) > maxDays * 86400000) {
        localStorage.removeItem(REF_STORAGE_KEY);
        return null;
      }
      return raw;
    } catch (e) {
      return null;
    }
  }

  function getActiveRefCode() {
    var e = getActiveRefEntry();
    return e ? e.code : "";
  }

  function extractRefFromLocation() {
    try {
      var sp = new URLSearchParams(window.location.search || "");
      var code = (sp.get("ref") || "").toUpperCase().trim();
      if (!code && window.location.hash && window.location.hash.indexOf("?") >= 0) {
        var hp = new URLSearchParams(window.location.hash.split("?")[1]);
        code = (hp.get("ref") || "").toUpperCase().trim();
      }
      return isValidRefCode(code) ? code : "";
    } catch (e) {
      return "";
    }
  }

  async function trackIncomingReferral() {
    var code = extractRefFromLocation();
    if (!code) return;
    var hashStr = (window.location.hash || "").toLowerCase();
    var pathStr = (window.location.pathname || "").toLowerCase();
    var scope = "PORTAL";
    var itemRef = "";
    try {
      var sp = new URLSearchParams(window.location.search || (window.location.hash.split("?")[1] || ""));
      if (hashStr.indexOf("yatech") >= 0 || pathStr.indexOf("/tech/") >= 0) {
        if (sp.get("product")) { scope = "YATECH_PRODUCT"; itemRef = sp.get("product").slice(0, 120); }
        else if (sp.get("brand")) { scope = "YATECH_BRAND"; itemRef = sp.get("brand").slice(0, 120); }
        else { scope = "YATECH_CATALOG"; itemRef = pathStr.slice(0, 120); }
      }
    } catch (e) {}

    try {
      var lookup = fromFsDoc(await fsFetch("/ref_codes/" + encodeURIComponent(code), { method: "GET" }, false));
      if (!lookup || lookup.active === false) return;
      var sess = getSession();
      if (sess && sess.uid && lookup.partnerUid === sess.uid) return; // Anti self-referral
      localStorage.setItem(REF_STORAGE_KEY, JSON.stringify({ code: code, ts: Date.now(), scope: scope }));
      var dedupeKey = code + "|" + scope + "|" + itemRef;
      var seen = {};
      try { seen = JSON.parse(sessionStorage.getItem(CLICK_DEDUPE_KEY) || "{}"); } catch (e) {}
      if (!seen[dedupeKey]) {
        seen[dedupeKey] = 1;
        sessionStorage.setItem(CLICK_DEDUPE_KEY, JSON.stringify(seen));
        var cid = "clk_" + Date.now() + "_" + Math.random().toString(36).slice(2, 8);
        await fsFetch("/affiliate_clicks/" + cid, {
          method: "PATCH",
          body: JSON.stringify(fsFields({
            clickId: cid,
            refCode: code,
            platform: "WEB",
            scope: scope,
            itemRef: itemRef || "",
            createdAtMillis: Date.now()
          }))
        }, false);
      }
      renderActiveRefBanner();
    } catch (e) {}
  }

  function renderActiveRefBanner() {
    var code = getActiveRefCode();
    var existing = document.getElementById("yhRefBanner");
    if (!code) { if (existing) existing.remove(); return; }
    var host = document.querySelector("main") || document.body;
    if (!host || existing) return;
    var el = document.createElement("div");
    el.id = "yhRefBanner";
    el.className = "yh-ref-banner";
    el.innerHTML = '<span>' + SVG.shield + ' Ви перейшли за запрошенням партнера YaHalyava (код <b>' + esc(code) + '</b>) — код автоматично додається до замовлення YaTech!</span>' +
      '<button type="button" class="yh-growth-btn" id="yhDismissRefBtn">Сховати</button>';
    host.insertBefore(el, host.firstChild);
    el.querySelector("#yhDismissRefBtn").onclick = function () { el.remove(); };
  }

  function appendRefToTelegramMessage(msg) {
    var code = getActiveRefCode();
    if (!code) return msg;
    if (String(msg).indexOf(code) >= 0) return msg;
    return msg + "\nКод партнера: " + code;
  }

  function buildPartnerLink(scope, refValue, overrideCode) {
    var code = overrideCode || (cachedPartner && cachedPartner.refCode) || getActiveRefCode();
    if (!code) return SITE_URL + "/#yatech";
    if (scope === "YATECH_CATALOG") return SITE_URL + "/#yatech?ref=" + encodeURIComponent(code);
    if (scope === "YATECH_BRAND") return SITE_URL + "/#yatech?brand=" + encodeURIComponent(refValue || "") + "&ref=" + encodeURIComponent(code);
    if (scope === "YATECH_PRODUCT") return SITE_URL + "/#yatech?product=" + encodeURIComponent(refValue || "") + "&ref=" + encodeURIComponent(code);
    return SITE_URL + "/?ref=" + encodeURIComponent(code);
  }

  /* ── 2. Partner Enrollment, Wallet & Sales ── */
  async function loadOrEnrollPartner(autoEnroll) {
    var sess = getSession();
    if (!sess || !sess.uid) return null;
    try {
      var doc = fromFsDoc(await fsFetch("/affiliate_partners/" + encodeURIComponent(sess.uid), { method: "GET" }, true));
      if (doc) { cachedPartner = doc; return doc; }
    } catch (e) {
      if (e.status !== 404 && !autoEnroll) return null;
    }
    if (!autoEnroll) return null;
    var code = randomRefCode(sess.uid);
    var nowMs = Date.now();
    var payload = {
      userId: sess.uid,
      refCode: code,
      partnerEnabled: true,
      displayName: (sess.displayName || sess.email || "Партнер YaHalyava").slice(0, 120),
      email: (sess.email || "").slice(0, 160),
      clicksCount: 0,
      ordersCount: 0,
      pendingUah: 0,
      approvedUah: 0,
      paidOutUah: 0,
      totalEarnedUah: 0,
      createdAtMillis: nowMs,
      updatedAtMillis: nowMs
    };
    await fsFetch("/affiliate_partners/" + encodeURIComponent(sess.uid), {
      method: "PATCH",
      body: JSON.stringify(fsFields(payload))
    }, true);
    try {
      await fsFetch("/ref_codes/" + encodeURIComponent(code), {
        method: "PATCH",
        body: JSON.stringify(fsFields({
          refCode: code,
          partnerUid: sess.uid,
          active: true,
          createdAtMillis: nowMs
        }))
      }, true);
    } catch (e) {}
    cachedPartner = payload;
    return payload;
  }

  async function fetchMyAffiliateSales() {
    var sess = getSession();
    if (!sess || !sess.uid) return [];
    var query = {
      structuredQuery: {
        from: [{ collectionId: "affiliate_sales" }],
        where: { fieldFilter: { field: { fieldPath: "partnerUid" }, op: "EQUAL", value: { stringValue: sess.uid } } },
        limit: 100
      }
    };
    var rows = await fsFetch(":runQuery", { method: "POST", body: JSON.stringify(query) }, true);
    var out = [];
    (rows || []).forEach(function (r) {
      if (r && r.document) {
        var d = fromFsDoc(r.document);
        if (d) out.push(d);
      }
    });
    out.sort(function (a, b) { return (b.createdAtMillis || 0) - (a.createdAtMillis || 0); });
    return out;
  }

  function effectiveRate(partner, cfg) {
    var c = cfg || cachedAffConfig || { enabled: false, defaultPercent: 0 };
    if (partner && partner.useCustomPercent === true && typeof partner.customPercent === "number") {
      return Math.max(0, Math.min(100, partner.customPercent));
    }
    return Math.max(0, Math.min(100, Number(c.defaultPercent) || 0));
  }

  /* ── 3. Daily Retention Streak & Watchlist Tags ── */
  function defaultRetention(uid) {
    return {
      userId: uid || "guest",
      currentStreak: 0,
      longestStreak: 0,
      totalCheckIns: 0,
      lastCheckInDay: "",
      freezeCharges: 0,
      bonusPoints: 0,
      totalSavedUah: 0,
      watchTags: "",
      referredByCode: getActiveRefCode() || "",
      updatedAtMillis: Date.now()
    };
  }

  function readLocalRetention() {
    try {
      var raw = JSON.parse(localStorage.getItem(RETENTION_LOCAL_KEY) || "null");
      return raw ? Object.assign(defaultRetention("guest"), raw) : defaultRetention("guest");
    } catch (e) {
      return defaultRetention("guest");
    }
  }

  function writeLocalRetention(state) {
    try { localStorage.setItem(RETENTION_LOCAL_KEY, JSON.stringify(state)); } catch (e) {}
  }

  async function loadRetentionState() {
    var sess = getSession();
    if (!sess || !sess.uid) {
      cachedRetention = readLocalRetention();
      return cachedRetention;
    }
    try {
      var doc = fromFsDoc(await fsFetch("/users/" + encodeURIComponent(sess.uid) + "/retention/state", { method: "GET" }, true));
      if (doc) {
        cachedRetention = Object.assign(defaultRetention(sess.uid), doc);
        return cachedRetention;
      }
    } catch (e) {}
    var local = readLocalRetention();
    local.userId = sess.uid;
    if (!local.referredByCode) local.referredByCode = getActiveRefCode() || "";
    cachedRetention = local;
    return cachedRetention;
  }

  async function saveRetentionState(next) {
    next.updatedAtMillis = Date.now();
    cachedRetention = next;
    writeLocalRetention(next);
    var sess = getSession();
    if (sess && sess.uid) {
      var clean = {
        userId: sess.uid,
        currentStreak: Math.max(0, Math.round(Number(next.currentStreak) || 0)),
        longestStreak: Math.max(0, Math.round(Number(next.longestStreak) || 0)),
        totalCheckIns: Math.max(0, Math.round(Number(next.totalCheckIns) || 0)),
        lastCheckInDay: String(next.lastCheckInDay || "").slice(0, 16),
        freezeCharges: Math.max(0, Math.min(5, Math.round(Number(next.freezeCharges) || 0))),
        bonusPoints: Math.max(0, Math.round(Number(next.bonusPoints) || 0)),
        totalSavedUah: Math.max(0, Number(next.totalSavedUah) || 0),
        watchTags: String(next.watchTags || "").slice(0, 400),
        updatedAtMillis: next.updatedAtMillis
      };
      if (next.referredByCode && isValidRefCode(next.referredByCode)) {
        clean.referredByCode = next.referredByCode;
      }
      try {
        await fsPatch("/users/" + encodeURIComponent(sess.uid) + "/retention/state", clean, true);
      } catch (e) {}
    }
    renderGrowthStrip();
    return next;
  }

  function getTodayReward(state) {
    var today = todayIso();
    if (state.lastCheckInDay === today) return 0;
    var diff = daysDiff(state.lastCheckInDay, today);
    var nextDay = (diff === 1 || (diff === 2 && state.freezeCharges > 0)) ? (state.currentStreak + 1) : 1;
    var idx = ((nextDay - 1) % 7);
    return REWARD_LADDER[idx];
  }

  async function claimDailyCheckIn() {
    var st = await loadRetentionState();
    var today = todayIso();
    if (st.lastCheckInDay === today) {
      showToast("Бонус за сьогодні вже забрано! Заходьте завтра.");
      return;
    }
    var diff = daysDiff(st.lastCheckInDay, today);
    var usedFreeze = false;
    var nextStreak = 1;
    if (diff === 1) {
      nextStreak = (st.currentStreak || 0) + 1;
    } else if (diff === 2 && (st.freezeCharges || 0) > 0) {
      nextStreak = (st.currentStreak || 0) + 1;
      st.freezeCharges = Math.max(0, st.freezeCharges - 1);
      usedFreeze = true;
    }
    var reward = REWARD_LADDER[(nextStreak - 1) % 7];
    st.currentStreak = nextStreak;
    st.longestStreak = Math.max(st.longestStreak || 0, nextStreak);
    st.totalCheckIns = (st.totalCheckIns || 0) + 1;
    st.lastCheckInDay = today;
    st.bonusPoints = (st.bonusPoints || 0) + reward;
    var gotFreeze = false;
    if (nextStreak % 7 === 0 && st.freezeCharges < 5) {
      st.freezeCharges += 1;
      gotFreeze = true;
    }
    await saveRetentionState(st);
    var extra = usedFreeze ? " (спрацювала заморозка серії!)" : (gotFreeze ? " + 1 заморозка серії!" : "");
    showToast("+" + reward + " балів! Серія: день " + nextStreak + extra);
  }

  function getWatchTagsArray() {
    var st = cachedRetention || readLocalRetention();
    return String(st.watchTags || "").split(",").map(function (x) { return x.trim(); }).filter(Boolean);
  }

  function countWatchMatches() {
    var tags = getWatchTagsArray().map(function (t) { return t.toLowerCase(); });
    if (!tags.length) return 0;
    var deals = (window.YaHalyavaStore && window.YaHalyavaStore.deals)
      ? window.YaHalyavaStore.deals
      : (typeof window.YaHalyavaPortalDeals === "function" ? window.YaHalyavaPortalDeals() : []);
    var hits = 0;
    deals.forEach(function (d) {
      var hay = [d.title, d.summary, d.brandName, d.category].join(" ").toLowerCase();
      if (tags.some(function (t) { return hay.indexOf(t) >= 0; })) hits += 1;
    });
    return hits;
  }

  /* ── 4. Freshness Voting («Працює / Закінчилось») ── */
  function readLocalVotes() {
    try { return JSON.parse(localStorage.getItem(MY_VOTES_LOCAL_KEY) || "{}"); } catch (e) { return {}; }
  }

  async function fetchDealVoteStats() {
    try {
      var list = await fsListCollection("deal_vote_stats", false);
      var map = {};
      list.forEach(function (d) { if (d.dealKey) map[d.dealKey] = d; });
      cachedVoteStats = map;
      return map;
    } catch (e) {
      return cachedVoteStats;
    }
  }

  async function castDealVote(dealKey, dealTitle, vote) {
    var sess = getSession();
    if (!sess || !sess.uid) {
      showToast("Увійдіть через Google у меню або кабінеті, щоб голосувати за актуальність акцій.");
      return;
    }
    var key = sanitizeId(dealKey);
    var myVotes = readLocalVotes();
    var prev = myVotes[key] || "";
    var cur = cachedVoteStats[key] || { dealKey: key, dealTitle: String(dealTitle || "").slice(0, 180), worksCount: 0, expiredCount: 0 };
    var nextWorks = Number(cur.worksCount) || 0;
    var nextExpired = Number(cur.expiredCount) || 0;
    var nextVote = prev === vote ? "" : vote;
    if (prev === "WORKS") nextWorks = Math.max(0, nextWorks - 1);
    if (prev === "EXPIRED") nextExpired = Math.max(0, nextExpired - 1);
    if (nextVote === "WORKS") nextWorks += 1;
    if (nextVote === "EXPIRED") nextExpired += 1;

    myVotes[key] = nextVote;
    try { localStorage.setItem(MY_VOTES_LOCAL_KEY, JSON.stringify(myVotes)); } catch (e) {}
    cachedVoteStats[key] = { dealKey: key, dealTitle: String(dealTitle || "").slice(0, 180), worksCount: nextWorks, expiredCount: nextExpired };

    try {
      var voteDocId = sanitizeId(key + "__" + sess.uid);
      if (nextVote) {
        await fsPatch("/deal_votes/" + voteDocId, {
          userId: sess.uid, dealKey: key, dealTitle: String(dealTitle || "").slice(0, 180),
          vote: nextVote, updatedAtMillis: Date.now()
        }, true);
      } else {
        await fsFetch("/deal_votes/" + voteDocId, { method: "DELETE" }, true).catch(function () {});
      }
      await fsPatch("/deal_vote_stats/" + key, {
        dealKey: key, dealTitle: String(dealTitle || "").slice(0, 180),
        worksCount: nextWorks, expiredCount: nextExpired, updatedAtMillis: Date.now()
      }, true);
      showToast(nextVote === "WORKS" ? "Дякуємо! Позначено: працює." : (nextVote === "EXPIRED" ? "Дякуємо! Адмін перевірить цю акцію." : "Голос знято."));
    } catch (e) {
      showToast("Не вдалося зберегти голос: " + (e.message || ""));
    }
  }

  function renderVoteBarHtml(dealKey, dealTitle) {
    var key = sanitizeId(dealKey);
    var st = cachedVoteStats[key] || { worksCount: 0, expiredCount: 0 };
    var mine = readLocalVotes()[key] || "";
    var warn = (st.expiredCount >= 3 && st.expiredCount > st.worksCount)
      ? '<span class="yh-vote-warn">Потребує перевірки</span>' : "";
    return '<div class="yh-vote-bar" data-vote-key="' + esc(key) + '" data-vote-title="' + esc(dealTitle || "") + '">' +
      '<button type="button" class="yh-vote-btn is-works ' + (mine === "WORKS" ? "is-active" : "") + '" data-vote-act="WORKS">' + SVG.thumbUp + ' Працює (' + (st.worksCount || 0) + ')</button>' +
      '<button type="button" class="yh-vote-btn is-expired ' + (mine === "EXPIRED" ? "is-active" : "") + '" data-vote-act="EXPIRED">' + SVG.thumbDown + ' Закінчилось (' + (st.expiredCount || 0) + ')</button>' +
      warn + '</div>';
  }

  /* ── 5. Modals: Watchlist Tags, Calculators & Partner Wallet ── */
  function openGrowthModal(title, html) {
    var modal = document.getElementById("toolModal");
    var t = document.getElementById("toolModalTitle");
    var b = document.getElementById("toolModalBody");
    if (!modal || !t || !b) return;
    t.textContent = title;
    b.innerHTML = html;
    modal.hidden = false;
  }

  async function openWatchTagsModal() {
    var st = await loadRetentionState();
    var suggestions = ["EcoFlow", "Deye", "Ajax", "АТБ", "промокод", "кава", "Допомога", "Hikvision"];
    openGrowthModal("Мої теги та сповіщення",
      '<p style="margin:0 0 10px;color:var(--text-muted);font-size:0.9em;">Збережіть до 15 слів або брендів. На головній покажемо кількість актуальних збігів!</p>' +
      '<input type="text" id="yhTagsInput" class="admin-inline-input" style="width:100%;margin-bottom:8px;" value="' + esc(st.watchTags || "") + '" placeholder="EcoFlow, Deye, АТБ, промокод" />' +
      '<div style="display:flex;flex-wrap:wrap;gap:6px;margin-bottom:12px;">' +
      suggestions.map(function (s) { return '<button type="button" class="yh-growth-btn" data-tag-add="' + esc(s) + '">+ ' + esc(s) + '</button>'; }).join("") +
      '</div>' +
      '<div class="btn-row"><button type="button" class="primary-btn" id="yhTagsSaveBtn">Зберегти теги</button>' +
      '<a class="secondary-btn" href="https://t.me/yahalyavaua" target="_blank" rel="noopener noreferrer" style="text-decoration:none;">Канал Telegram ↗</a></div>'
    );
    var inp = document.getElementById("yhTagsInput");
    document.querySelectorAll("[data-tag-add]").forEach(function (btn) {
      btn.onclick = function () {
        var cur = inp.value.split(",").map(function (x) { return x.trim(); }).filter(Boolean);
        if (cur.indexOf(btn.dataset.tagAdd) < 0 && cur.length < 15) cur.push(btn.dataset.tagAdd);
        inp.value = cur.join(", ");
      };
    });
    document.getElementById("yhTagsSaveBtn").onclick = async function () {
      var list = inp.value.split(",").map(function (x) { return x.trim(); }).filter(Boolean).slice(0, 15);
      st.watchTags = list.join(", ");
      await saveRetentionState(st);
      showToast("Теги збережено (" + list.length + ")");
      document.getElementById("toolModal").hidden = true;
    };
  }

  function openCalculatorsModal(startTab) {
    var tab = startTab === "discount" ? "discount" : "power";
    var appliances = [
      { id: "router", name: "Роутер + ONU", watts: 15, def: true },
      { id: "lights", name: "LED-освітлення", watts: 20, def: true },
      { id: "laptop", name: "Ноутбук", watts: 65, def: true },
      { id: "boiler", name: "Газовий котел", watts: 120, def: false },
      { id: "fridge", name: "Холодильник", watts: 150, def: false },
      { id: "tv", name: "Телевізор", watts: 90, def: false },
      { id: "phones", name: "Зарядка телефонів", watts: 20, def: true },
      { id: "cctv", name: "Камери / Охорона", watts: 25, def: false }
    ];

    function render() {
      var powerHtml =
        '<p style="margin:0 0 8px;color:var(--text-muted);font-size:0.88em;">Оберіть прилади та час без світла — розрахуємо ємність станції чи акумулятора LiFePO4 (з запасом 20% на втрати інвертора).</p>' +
        '<div class="yh-calc-grid">' +
        appliances.map(function (a) {
          return '<label class="yh-calc-item ' + (a.def ? "is-checked" : "") + '"><input type="checkbox" data-app-id="' + a.id + '" data-watts="' + a.watts + '" ' + (a.def ? "checked" : "") + ' /> <span>' + esc(a.name) + '</span><b>' + a.watts + ' Вт</b></label>';
        }).join("") +
        '</div>' +
        '<label style="display:block;font-size:0.88em;font-weight:700;margin:8px 0 4px;">Додаткове навантаження (Вт): <input type="number" id="yhExtraW" min="0" max="10000" value="0" style="width:90px;margin-left:6px;" /></label>' +
        '<label style="display:block;font-size:0.88em;font-weight:700;margin:8px 0 4px;">Час без світла: <span id="yhHoursLbl">6</span> год <input type="range" id="yhHoursRange" min="1" max="24" value="6" style="width:100%;" /></label>' +
        '<div class="yh-calc-result" id="yhPowerResult"></div>' +
        '<div class="btn-row"><button type="button" class="primary-btn" id="yhGoYaTechEnergy">Підібрати в YaTech (Енергетика) →</button></div>';

      var discountHtml =
        '<div class="yh-calc-grid">' +
        '<label><span>Звичайна ціна (₴)</span><input type="number" id="yhDPrice" class="admin-inline-input" value="1000" min="0" /></label>' +
        '<label><span>Знижка (%)</span><input type="number" id="yhDSale" class="admin-inline-input" value="15" min="0" max="100" /></label>' +
        '<label><span>Промокод (%)</span><input type="number" id="yhDPromo" class="admin-inline-input" value="10" min="0" max="100" /></label>' +
        '<label><span>Кешбек (%)</span><input type="number" id="yhDCash" class="admin-inline-input" value="5" min="0" max="100" /></label>' +
        '</div>' +
        '<div class="yh-calc-result" id="yhDiscountResult"></div>' +
        '<div class="btn-row"><button type="button" class="primary-btn" id="yhAddSavingsBtn">Додати економію в скарбничку</button></div>';

      openGrowthModal("Корисні калькулятори YaHalyava",
        '<div style="display:flex;gap:8px;margin-bottom:10px;flex-wrap:wrap;">' +
        '<button type="button" class="yh-growth-btn ' + (tab === "power" ? "is-primary" : "") + '" id="yhCalcTabPower">' + SVG.flame + ' Автономність (світло)</button>' +
        '<button type="button" class="yh-growth-btn ' + (tab === "discount" ? "is-primary" : "") + '" id="yhCalcTabDisc">' + SVG.calc + ' Реальна знижка</button>' +
        '</div>' + (tab === "power" ? powerHtml : discountHtml)
      );

      document.getElementById("yhCalcTabPower").onclick = function () { tab = "power"; render(); };
      document.getElementById("yhCalcTabDisc").onclick = function () { tab = "discount"; render(); };

      if (tab === "power") {
        var recalcPower = function () {
          var watts = Number(document.getElementById("yhExtraW").value) || 0;
          document.querySelectorAll("[data-app-id]").forEach(function (cb) {
            cb.parentElement.classList.toggle("is-checked", cb.checked);
            if (cb.checked) watts += Number(cb.dataset.watts) || 0;
          });
          var hours = Number(document.getElementById("yhHoursRange").value) || 6;
          document.getElementById("yhHoursLbl").textContent = hours;
          var rawWh = watts * hours;
          var needWh = Math.round(rawWh * 1.2);
          var ah12 = Math.ceil(needWh / 12.8);
          var ah48 = Math.ceil(needWh / 51.2);
          var rec = needWh <= 600 ? "Портативна станція 500–768 Вт·год"
            : (needWh <= 1500 ? "Станція EcoFlow / Bluetti 1–1.5 кВт·год"
              : (needWh <= 3500 ? "Інвертор 3 кВт + LiFePO4 2.4–5 кВт·год" : "Гібридний інвертор 5–6 кВт + АКБ 5+ кВт·год"));
          document.getElementById("yhPowerResult").innerHTML =
            '<strong>Навантаження: ' + watts + ' Вт</strong> • Потрібно з запасом 20%: <b>' + needWh + ' Вт·год (' + (needWh / 1000).toFixed(2) + ' кВт·год)</b>' +
            '<div style="font-size:0.86em;margin-top:4px;color:var(--text-muted);">Акумулятор LiFePO4: ~<b>' + ah12 + ' А·год (12V)</b> або ~<b>' + ah48 + ' А·год (48V)</b></div>' +
            '<div style="font-size:0.9em;margin-top:5px;color:var(--emerald);font-weight:800;">Рекомендація: ' + rec + '</div>';
        };
        document.querySelectorAll("[data-app-id]").forEach(function (cb) { cb.onchange = recalcPower; });
        document.getElementById("yhExtraW").oninput = recalcPower;
        document.getElementById("yhHoursRange").oninput = recalcPower;
        document.getElementById("yhGoYaTechEnergy").onclick = function () {
          document.getElementById("toolModal").hidden = true;
          var btn = document.getElementById("bottomYaTechBtn") || document.querySelector('[data-nav="yatech"]');
          if (btn) btn.click();
          else window.location.hash = "yatech";
        };
        recalcPower();
      } else {
        var lastSaved = 0;
        var recalcDisc = function () {
          var price = Math.max(0, Number(document.getElementById("yhDPrice").value) || 0);
          var sale = Math.min(100, Math.max(0, Number(document.getElementById("yhDSale").value) || 0));
          var promo = Math.min(100, Math.max(0, Number(document.getElementById("yhDPromo").value) || 0));
          var cash = Math.min(100, Math.max(0, Number(document.getElementById("yhDCash").value) || 0));
          var afterSale = price * (1 - sale / 100);
          var afterPromo = afterSale * (1 - promo / 100);
          var finalCost = afterPromo * (1 - cash / 100);
          lastSaved = Math.max(0, Math.round((price - finalCost) * 100) / 100);
          var realPct = price > 0 ? Math.round((lastSaved / price) * 1000) / 10 : 0;
          document.getElementById("yhDiscountResult").innerHTML =
            '<strong>До сплати: ' + fmtMoney(finalCost) + '</strong> • Реальна економія: <b style="color:var(--emerald);">' + fmtMoney(lastSaved) + ' (' + realPct + '%)</b>';
        };
        ["yhDPrice", "yhDSale", "yhDPromo", "yhDCash"].forEach(function (id) {
          document.getElementById(id).oninput = recalcDisc;
        });
        document.getElementById("yhAddSavingsBtn").onclick = async function () {
          var st = await loadRetentionState();
          st.totalSavedUah = Math.round(((Number(st.totalSavedUah) || 0) + lastSaved) * 100) / 100;
          await saveRetentionState(st);
          showToast("Додано " + fmtMoney(lastSaved) + " у скарбничку економії! Всього: " + fmtMoney(st.totalSavedUah));
        };
        recalcDisc();
      }
    }
    render();
  }

  async function openPartnerWalletModal() {
    var sess = getSession();
    var cfg = await fetchAffiliateConfig(true);
    if (!sess || !sess.uid) {
      openGrowthModal("Партнерський кабінет YaTech",
        '<p style="margin:0 0 12px;">Увійдіть через Google у розділі <b>Меню → Кабінет</b> або в шапці сайту, щоб отримати свою реф-ссылку <code>YH-XXXX</code> на каталог, бренди та товари <b>YaTech</b> і бачити баланс зароблених грошей.</p>' +
        '<div class="yh-kpi-grid"><div class="yh-kpi-card"><small>Базова ставка зараз</small><strong>' + (cfg.enabled ? cfg.defaultPercent + "%" : "Вимкнено") + '</strong></div>' +
        '<div class="yh-kpi-card"><small>Термін прив\'язки</small><strong>' + (cfg.attributionDays || 30) + ' днів</strong></div></div>'
      );
      return;
    }
    openGrowthModal("Заробіток і реф-посилання YaTech", '<p style="opacity:0.7;">Завантаження кабінету...</p>');
    var partner = null;
    var sales = [];
    try {
      partner = await loadOrEnrollPartner(true);
      sales = await fetchMyAffiliateSales();
    } catch (e) {
      openGrowthModal("Заробіток і реф-посилання YaTech", '<div class="empty-inline-hint">Не вдалося завантажити дані: ' + esc(e.message || "") + '</div>');
      return;
    }
    var rate = effectiveRate(partner, cfg);
    var catLink = buildPartnerLink("YATECH_CATALOG", "", partner.refCode);
    var portalLink = buildPartnerLink("PORTAL", "", partner.refCode);

    var salesHtml = sales.length === 0
      ? '<div class="empty-inline-hint">Поки немає підтверджених покупок за вашим кодом <b>' + esc(partner.refCode) + '</b>. Поділіться посиланням на каталог чи бренд YaTech!</div>'
      : '<div style="display:flex;flex-direction:column;gap:6px;margin-top:8px;">' + sales.map(function (s) {
          var cls = s.status === "PAID" ? "is-paid" : (s.status === "APPROVED" ? "is-approved" : (s.status === "CANCELLED" ? "is-cancelled" : "is-pending"));
          var lbl = s.status === "PAID" ? "Виплачено" : (s.status === "APPROVED" ? "Нараховано" : (s.status === "CANCELLED" ? "Скасовано" : "Очікує"));
          return '<div class="yh-ledger-row"><div><b>' + esc(s.itemTitle) + '</b>' +
            (s.brandName ? ' <span style="opacity:0.75;">(' + esc(s.brandName) + ')</span>' : '') +
            '<div style="font-size:0.86em;opacity:0.8;">Замовлення: ' + fmtMoney(s.orderAmountUah) + ' • Ставка: ' + s.commissionPercent + '%</div></div>' +
            '<div style="text-align:right;"><b>' + fmtMoney(s.commissionAmountUah) + '</b><br/><span class="yh-status-pill ' + cls + '">' + lbl + '</span></div></div>';
        }).join("") + '</div>';

    openGrowthModal("Заробіток YaTech • " + partner.refCode,
      '<div class="info-note" style="margin-bottom:10px;padding:10px;">' +
      '<b>Ваша партнерська ставка: ' + rate + '%</b> ' +
      (partner.useCustomPercent ? '(індивідуальна від адміна)' : '(базова ставка YaTech)') +
      ' • Програма: ' + (cfg.enabled && partner.partnerEnabled ? '<b style="color:var(--emerald);">Активна</b>' : '<b>На паузі</b>') +
      (cfg.payoutNote ? '<div style="font-size:0.85em;margin-top:4px;opacity:0.85;">' + esc(cfg.payoutNote) + '</div>' : '') +
      '</div>' +
      '<div class="yh-kpi-grid">' +
      '<div class="yh-kpi-card is-warn"><small>Очікує підтвердження</small><strong>' + fmtMoney(partner.pendingUah) + '</strong></div>' +
      '<div class="yh-kpi-card is-ok"><small>Доступно / Нараховано</small><strong>' + fmtMoney(partner.approvedUah) + '</strong></div>' +
      '<div class="yh-kpi-card"><small>Всього виплачено</small><strong>' + fmtMoney(partner.paidOutUah) + '</strong></div>' +
      '<div class="yh-kpi-card is-gold"><small>Усього зароблено</small><strong>' + fmtMoney(partner.totalEarnedUah) + '</strong></div>' +
      '</div>' +
      '<div style="font-weight:800;margin:10px 0 6px;">Ваші реферальні посилання</div>' +
      '<div style="display:flex;gap:6px;flex-wrap:wrap;margin-bottom:6px;">' +
      '<input type="text" readonly class="admin-inline-input" style="flex:1;min-width:200px;" value="' + esc(catLink) + '" id="yhPartnerCatUrl" />' +
      '<button type="button" class="primary-btn" id="yhCopyCatRef">' + SVG.share + ' YaTech</button>' +
      '<button type="button" class="secondary-btn" id="yhCopyPortalRef">Портал</button>' +
      '</div>' +
      '<div style="display:flex;gap:6px;flex-wrap:wrap;align-items:center;margin:10px 0;">' +
      '<input type="text" class="admin-inline-input" style="flex:1;min-width:190px;" id="yhPayoutContact" value="' + esc(partner.payoutContact || "") + '" placeholder="Контакт для зв\'язку (напр. @telegram)" />' +
      '<button type="button" class="secondary-btn" id="yhSavePayoutContact">Зберегти</button>' +
      '</div>' +
      '<div style="font-weight:800;margin:10px 0 4px;">Історія продажів і нарахувань (' + sales.length + ')</div>' +
      salesHtml
    );

    document.getElementById("yhCopyCatRef").onclick = function () {
      if (navigator.clipboard) navigator.clipboard.writeText(catLink).catch(function () {});
      showToast("Скопійовано реф-посилання на каталог YaTech!");
    };
    document.getElementById("yhCopyPortalRef").onclick = function () {
      if (navigator.clipboard) navigator.clipboard.writeText(portalLink).catch(function () {});
      showToast("Скопійовано реф-посилання на YaHalyava!");
    };
    document.getElementById("yhSavePayoutContact").onclick = async function () {
      var contact = String(document.getElementById("yhPayoutContact").value || "").trim().slice(0, 200);
      try {
        await fsPatch("/affiliate_partners/" + encodeURIComponent(sess.uid), { payoutContact: contact, updatedAtMillis: Date.now() }, true);
        partner.payoutContact = contact;
        showToast("Контакт збережено!");
      } catch (e) {
        showToast("Помилка збереження: " + (e.message || ""));
      }
    };
  }

  /* ── 6. Growth Strip on Home Feed ── */
  function renderGrowthStrip() {
    var main = document.querySelector("#viewHome") || document.querySelector(".feed-wrap") || document.querySelector("main");
    if (!main) return;
    var el = document.getElementById("yhGrowthStrip");
    if (!el) {
      el = document.createElement("div");
      el.id = "yhGrowthStrip";
      el.className = "yh-growth-strip";
      main.insertBefore(el, main.firstChild);
    }
    var st = cachedRetention || readLocalRetention();
    var reward = getTodayReward(st);
    var matches = countWatchMatches();
    var dots = "";
    for (var i = 1; i <= 7; i++) {
      var done = (st.currentStreak > 0 && ((st.currentStreak - 1) % 7 + 1) >= i);
      dots += '<span class="yh-streak-dot ' + (done ? (i === 7 ? "is-trophy" : "is-done") : "") + '"></span>';
    }
    el.innerHTML =
      '<div class="yh-growth-left">' +
      '<span class="yh-streak-badge">' + SVG.flame + ' Серія: ' + (st.currentStreak || 0) + ' дн. <span class="yh-streak-days">' + dots + '</span></span>' +
      (reward > 0
        ? '<button type="button" class="yh-growth-btn is-primary" id="yhClaimBtn">+' + reward + ' балів сьогодні</button>'
        : '<span style="font-size:0.8em;color:var(--emerald);font-weight:700;">Бонус забрано ✓</span>') +
      '</div>' +
      '<div class="yh-growth-actions">' +
      '<button type="button" class="yh-growth-btn" id="yhWatchTagsBtn">' + SVG.tag + ' Теги' + (matches > 0 ? ' (' + matches + ')' : '') + '</button>' +
      '<button type="button" class="yh-growth-btn is-emerald" id="yhCalcBtn">' + SVG.calc + ' Калькулятори</button>' +
      '<button type="button" class="yh-growth-btn is-gold" id="yhPartnerBtn">' + SVG.wallet + ' Заробіток YaTech</button>' +
      '</div>';

    var claim = document.getElementById("yhClaimBtn");
    if (claim) claim.onclick = claimDailyCheckIn;
    document.getElementById("yhWatchTagsBtn").onclick = openWatchTagsModal;
    document.getElementById("yhCalcBtn").onclick = function () { openCalculatorsModal("power"); };
    document.getElementById("yhPartnerBtn").onclick = openPartnerWalletModal;
  }

  /* ── 7. Admin APIs (0–100% Commission & Ledger) ── */
  async function adminSaveAffiliateConfig(cfg) {
    var pct = Number(cfg.defaultPercent);
    if (!isFinite(pct)) pct = 0;
    pct = Math.round(Math.max(0, Math.min(100, pct)) * 100) / 100;
    var payload = {
      enabled: Boolean(cfg.enabled),
      defaultPercent: pct,
      attributionDays: Math.max(1, Math.min(90, Math.round(Number(cfg.attributionDays) || 30))),
      payoutNote: String(cfg.payoutNote || "").slice(0, 400),
      updatedAtMillis: Date.now()
    };
    await fsFetch("/affiliate_config/global", {
      method: "PATCH",
      body: JSON.stringify(fsFields(payload))
    }, true);
    cachedAffConfig = payload;
    await adminLogAudit("AFFILIATE_CONFIG_UPDATE", payload.defaultPercent + "%", "enabled=" + payload.enabled + " days=" + payload.attributionDays);
    return payload;
  }

  async function adminListPartners() { return fsListCollection("affiliate_partners", true); }
  async function adminListSales() {
    var list = await fsListCollection("affiliate_sales", true);
    list.sort(function (a, b) { return (b.createdAtMillis || 0) - (a.createdAtMillis || 0); });
    return list;
  }
  async function adminListClicks() { return fsListCollection("affiliate_clicks", true); }

  async function adminUpdatePartnerRate(userId, useCustomPercent, customPercent, partnerEnabled) {
    var pct = Math.max(0, Math.min(100, Number(customPercent) || 0));
    var payload = {
      useCustomPercent: Boolean(useCustomPercent),
      customPercent: pct,
      partnerEnabled: Boolean(partnerEnabled),
      updatedAtMillis: Date.now()
    };
    await fsPatch("/affiliate_partners/" + encodeURIComponent(userId), payload, true);
    await adminLogAudit("AFFILIATE_RATE_UPDATE", userId, (useCustomPercent ? "custom=" + pct + "%" : "default") + " enabled=" + payload.partnerEnabled);
    return payload;
  }

  async function adminRecomputePartnerBalances(partnerUid, allSales) {
    var pending = 0, approved = 0, paid = 0, orders = 0;
    (allSales || []).forEach(function (s) {
      if (s.partnerUid !== partnerUid) return;
      var amt = Number(s.commissionAmountUah) || 0;
      if (s.status !== "CANCELLED") orders += 1;
      if (s.status === "PENDING") pending += amt;
      else if (s.status === "APPROVED") approved += amt;
      else if (s.status === "PAID") paid += amt;
    });
    pending = Math.round(pending * 100) / 100;
    approved = Math.round(approved * 100) / 100;
    paid = Math.round(paid * 100) / 100;
    var total = Math.round((approved + paid) * 100) / 100;
    await fsPatch("/affiliate_partners/" + encodeURIComponent(partnerUid), {
      ordersCount: orders,
      pendingUah: pending,
      approvedUah: approved,
      paidOutUah: paid,
      totalEarnedUah: total,
      updatedAtMillis: Date.now()
    }, true);
  }

  async function adminCreateSale(input) {
    var saleId = "sale_" + Date.now() + "_" + Math.random().toString(36).slice(2, 6);
    var orderAmt = Math.max(0, Number(input.orderAmountUah) || 0);
    var pct = Math.max(0, Math.min(100, Number(input.commissionPercent) || 0));
    var commAmt = Math.round(orderAmt * (pct / 100) * 100) / 100;
    var nowMs = Date.now();
    var doc = {
      saleId: saleId,
      partnerUid: String(input.partnerUid),
      refCode: String(input.refCode).toUpperCase(),
      itemTitle: String(input.itemTitle || "Товар YaTech").slice(0, 200),
      brandName: String(input.brandName || "").slice(0, 100),
      categoryId: String(input.categoryId || "").slice(0, 40),
      sku: String(input.sku || "").slice(0, 64),
      orderAmountUah: orderAmt,
      commissionPercent: pct,
      commissionAmountUah: commAmt,
      status: ["PENDING", "APPROVED", "PAID", "CANCELLED"].indexOf(input.status) >= 0 ? input.status : "PENDING",
      buyerNote: String(input.buyerNote || "").slice(0, 300),
      createdAtMillis: nowMs,
      updatedAtMillis: nowMs
    };
    await fsPatch("/affiliate_sales/" + saleId, doc, true);
    var allSales = await adminListSales();
    await adminRecomputePartnerBalances(doc.partnerUid, allSales);
    await adminLogAudit("AFFILIATE_SALE_ADD", doc.refCode, doc.itemTitle + " " + orderAmt + "UAH @" + pct + "%=" + commAmt + "UAH [" + doc.status + "]");
    return doc;
  }

  async function adminUpdateSaleStatus(sale, nextStatus) {
    await fsPatch("/affiliate_sales/" + encodeURIComponent(sale.saleId), {
      status: nextStatus,
      updatedAtMillis: Date.now()
    }, true);
    var allSales = await adminListSales();
    await adminRecomputePartnerBalances(sale.partnerUid, allSales);
    await adminLogAudit("AFFILIATE_SALE_STATUS", sale.saleId, sale.refCode + " -> " + nextStatus);
  }

  async function adminLogAudit(action, target, details) {
    var sess = getSession();
    var eid = "aud_" + Date.now() + "_" + Math.random().toString(36).slice(2, 7);
    try {
      await fsPatch("/security_audit/" + eid, {
        eventId: eid,
        action: action,
        actorEmail: (sess && sess.email) || "",
        actorUid: (sess && sess.uid) || "",
        target: String(target || "").slice(0, 180),
        details: String(details || "").slice(0, 500),
        platform: "WEB",
        createdAtMillis: Date.now()
      }, true);
    } catch (e) {}
  }

  function adminExportLedgerCsv(partners, sales) {
    var lines = ["TYPE,ID,REF_CODE,NAME_OR_ITEM,ORDER_UAH,PERCENT,COMMISSION_UAH,STATUS,EXTRA"];
    (partners || []).forEach(function (p) {
      lines.push(["PARTNER", p.userId, p.refCode, '"' + String(p.displayName || "").replace(/"/g, '""') + '"',
        "", p.useCustomPercent ? p.customPercent : "DEFAULT", p.totalEarnedUah || 0,
        p.partnerEnabled ? "ACTIVE" : "PAUSED", "avail=" + (p.approvedUah || 0) + ";paid=" + (p.paidOutUah || 0)].join(","));
    });
    (sales || []).forEach(function (s) {
      lines.push(["SALE", s.saleId, s.refCode, '"' + String(s.itemTitle || "").replace(/"/g, '""') + '"',
        s.orderAmountUah || 0, s.commissionPercent || 0, s.commissionAmountUah || 0,
        s.status, '"' + String(s.buyerNote || "").replace(/"/g, '""') + '"'].join(","));
    });
    var blob = new Blob(["\uFEFF" + lines.join("\n")], { type: "text/csv;charset=utf-8;" });
    var a = document.createElement("a");
    a.href = URL.createObjectURL(blob);
    a.download = "yatech-partner-ledger-" + todayIso() + ".csv";
    document.body.appendChild(a);
    a.click();
    a.remove();
  }

  function init() {
    fetchAffiliateConfig(false);
    fetchDealVoteStats();
    loadRetentionState().then(renderGrowthStrip);
    trackIncomingReferral();
  }

  if (document.readyState === "loading") document.addEventListener("DOMContentLoaded", init);
  else init();

  window.YaHalyavaGrowth = {
    SVG: SVG,
    fmtMoney: fmtMoney,
    effectiveRate: effectiveRate,
    fetchAffiliateConfig: fetchAffiliateConfig,
    getActiveRefCode: getActiveRefCode,
    appendRefToTelegramMessage: appendRefToTelegramMessage,
    buildPartnerLink: buildPartnerLink,
    loadOrEnrollPartner: loadOrEnrollPartner,
    fetchMyAffiliateSales: fetchMyAffiliateSales,
    openPartnerWalletModal: openPartnerWalletModal,
    openCalculatorsModal: openCalculatorsModal,
    openWatchTagsModal: openWatchTagsModal,
    renderGrowthStrip: renderGrowthStrip,
    renderVoteBarHtml: renderVoteBarHtml,
    castDealVote: castDealVote,
    fetchDealVoteStats: fetchDealVoteStats,
    claimDailyCheckIn: claimDailyCheckIn,
    adminSaveAffiliateConfig: adminSaveAffiliateConfig,
    adminListPartners: adminListPartners,
    adminListSales: adminListSales,
    adminListClicks: adminListClicks,
    adminUpdatePartnerRate: adminUpdatePartnerRate,
    adminCreateSale: adminCreateSale,
    adminUpdateSaleStatus: adminUpdateSaleStatus,
    adminExportLedgerCsv: adminExportLedgerCsv,
    fsListCollection: fsListCollection
  };
})();
