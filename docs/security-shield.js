(() => {
  /* =====================================================================
     YaHalyava Security Shield — Guest & Registered Visitor Logging,
     Manual Country/IP Blocking, Full-Screen Block Overlay, Admin Audit,
     and Cyberpolice Evidence Export (Chrome 109 / Win7 safe, zero secrets).
     ===================================================================== */
  const GEO_CACHE_KEY = "yahalyava_geo_snapshot_v1";
  const CFG_CACHE_KEY = "yahalyava_sec_cfg_v1";
  const VISIT_SESSION_KEY = "yahalyava_visit_logged_v1";
  const BLOCK_LOG_KEY = "yahalyava_block_logged_v1";
  const CFG_TTL_MS = 5 * 60 * 1000;

  const DEFAULT_CONFIG = {
    loggingEnabled: true,
    countryBlockEnabled: false,
    fullScreenBlock: true,
    allowSearchBots: true,
    blockedCountries: "RU,BY",
    blockMessage: "Доступ до порталу YaHalyava з вашого регіону або IP тимчасово обмежено адміністратором з міркувань безпеки.",
    updatedAtMillis: 0
  };

  let geoPromise = null;
  let lastGeo = null;
  let lastConfig = Object.assign({}, DEFAULT_CONFIG);
  let lastBlockInfo = null;

  function CU() { return window.YaHalyavaCloudUsers || null; }

  function baseUrl() {
    const c = CU();
    return (c && c.FIRESTORE_BASE)
      ? c.FIRESTORE_BASE
      : "https://firestore.googleapis.com/v1/projects/gen-lang-client-0180690735/databases/ai-studio-android-yahalyav-8c739cee-f8a4-4107-b17c-e111cec345a9/documents";
  }

  function esc(v) {
    return String(v == null ? "" : v)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function toFsVal(v) {
    if (v === null || v === undefined) return { nullValue: null };
    if (typeof v === "boolean") return { booleanValue: v };
    if (typeof v === "number" && Number.isFinite(v)) return { integerValue: String(Math.round(v)) };
    return { stringValue: String(v) };
  }

  function toFsFields(obj) {
    const out = {};
    Object.keys(obj).forEach((k) => {
      if (obj[k] !== undefined && obj[k] !== null) out[k] = toFsVal(obj[k]);
    });
    return out;
  }

  function fromFsDoc(doc) {
    if (!doc || !doc.fields) return null;
    const out = {};
    const f = doc.fields;
    Object.keys(f).forEach((k) => {
      const v = f[k];
      if ("stringValue" in v) out[k] = v.stringValue;
      else if ("booleanValue" in v) out[k] = v.booleanValue;
      else if ("integerValue" in v) out[k] = Number(v.integerValue);
      else if ("doubleValue" in v) out[k] = Number(v.doubleValue);
      else if ("timestampValue" in v) out[k] = v.timestampValue;
      else if ("nullValue" in v) out[k] = null;
    });
    return out;
  }

  function authHdrs(token) {
    const h = { "Content-Type": "application/json" };
    if (token) h["Authorization"] = "Bearer " + token;
    return h;
  }

  function isSearchCrawler() {
    const ua = String(navigator.userAgent || "");
    return /Googlebot|AdsBot-Google|Mediapartners-Google|Google-InspectionTool|Storebot-Google|Bingbot|DuckDuckBot|facebookexternalhit|TelegramBot|Twitterbot|LinkedInBot|WhatsApp/i.test(ua);
  }

  function normalizeCountries(raw) {
    const parts = String(raw || "").toUpperCase().split(/[^A-Z]+/).filter((x) => x.length === 2);
    return Array.from(new Set(parts)).join(",");
  }

  function countriesList(raw) {
    return normalizeCountries(raw).split(",").filter(Boolean);
  }

  function randId(prefix) {
    const r = (window.crypto && crypto.randomUUID)
      ? crypto.randomUUID().replace(/-/g, "").slice(0, 14)
      : (Math.random().toString(36).slice(2) + Math.random().toString(36).slice(2)).slice(0, 14);
    return `${prefix}_${Date.now().toString(36)}_${r}`;
  }

  function formatKyivTime(ms) {
    if (!ms) return "—";
    try {
      return new Intl.DateTimeFormat("uk-UA", {
        timeZone: "Europe/Kyiv",
        year: "numeric", month: "2-digit", day: "2-digit",
        hour: "2-digit", minute: "2-digit", second: "2-digit",
        hour12: false
      }).format(new Date(ms)) + " (Kyiv)";
    } catch (_) {
      return new Date(ms).toISOString();
    }
  }

  function formatUtcTime(ms) {
    if (!ms) return "—";
    try { return new Date(ms).toISOString(); } catch (_) { return "—"; }
  }

  async function fetchJsonWithTimeout(url, ms) {
    const ctrl = typeof AbortController === "function" ? new AbortController() : null;
    const t = ctrl ? setTimeout(() => ctrl.abort(), ms || 5500) : null;
    try {
      const res = await fetch(url, { signal: ctrl ? ctrl.signal : undefined, cache: "no-store" });
      if (t) clearTimeout(t);
      if (!res.ok) return null;
      return await res.json();
    } catch (_) {
      if (t) clearTimeout(t);
      return null;
    }
  }

  async function fetchGeoSnapshot(force) {
    if (!force) {
      if (lastGeo && lastGeo.ip) return lastGeo;
      try {
        const cached = JSON.parse(sessionStorage.getItem(GEO_CACHE_KEY) || "null");
        if (cached && cached.ip) {
          lastGeo = cached;
          return cached;
        }
      } catch (_) {}
      if (geoPromise) return geoPromise;
    }

    geoPromise = (async () => {
      let snap = null;

      // 1) ipwho.is — rich free JSON (no key, HTTPS, ISP/ASN/org)
      const w = await fetchJsonWithTimeout("https://ipwho.is/", 5500);
      if (w && w.success !== false && w.ip) {
        const conn = w.connection || {};
        snap = {
          ip: String(w.ip || "").slice(0, 60),
          countryCode: String(w.country_code || "").toUpperCase().slice(0, 4),
          countryName: String(w.country || "").slice(0, 80),
          region: String(w.region || "").slice(0, 80),
          city: String(w.city || "").slice(0, 80),
          isp: String(conn.isp || conn.org || "").slice(0, 140),
          asn: conn.asn ? ("AS" + String(conn.asn).replace(/^AS/i, "")).slice(0, 40) : "",
          org: String(conn.org || "").slice(0, 140),
          timezone: String((w.timezone && w.timezone.id) || "").slice(0, 64),
          isProxyHint: Boolean(w.security && (w.security.proxy || w.security.vpn || w.security.tor || w.security.hosting))
        };
      }

      // 2) Fallback: geojs.io
      if (!snap) {
        const g = await fetchJsonWithTimeout("https://get.geojs.io/v1/ip/geo.json", 5500);
        if (g && g.ip) {
          snap = {
            ip: String(g.ip || "").slice(0, 60),
            countryCode: String(g.country_code || "").toUpperCase().slice(0, 4),
            countryName: String(g.country || "").slice(0, 80),
            region: String(g.region || "").slice(0, 80),
            city: String(g.city || "").slice(0, 80),
            isp: String(g.organization_name || g.organization || "").slice(0, 140),
            asn: g.asn ? ("AS" + String(g.asn).replace(/^AS/i, "")).slice(0, 40) : "",
            org: String(g.organization || "").slice(0, 140),
            timezone: String(g.timezone || "").slice(0, 64),
            isProxyHint: false
          };
        }
      }

      // 3) Fallback: ipapi.co
      if (!snap) {
        const a = await fetchJsonWithTimeout("https://ipapi.co/json/", 5500);
        if (a && a.ip && !a.error) {
          snap = {
            ip: String(a.ip || "").slice(0, 60),
            countryCode: String(a.country_code || "").toUpperCase().slice(0, 4),
            countryName: String(a.country_name || "").slice(0, 80),
            region: String(a.region || "").slice(0, 80),
            city: String(a.city || "").slice(0, 80),
            isp: String(a.org || "").slice(0, 140),
            asn: String(a.asn || "").slice(0, 40),
            org: String(a.org || "").slice(0, 140),
            timezone: String(a.timezone || "").slice(0, 64),
            isProxyHint: false
          };
        }
      }

      // 4) Minimal fallback: IP only via existing cloud-users helper
      if (!snap) {
        const c = CU();
        const ip = c && c.fetchPublicIp ? await c.fetchPublicIp(false) : "";
        snap = {
          ip: String(ip || "").slice(0, 60),
          countryCode: "", countryName: "", region: "", city: "",
          isp: "", asn: "", org: "", timezone: "", isProxyHint: false
        };
      }

      if (!snap.timezone) {
        try { snap.timezone = String(Intl.DateTimeFormat().resolvedOptions().timeZone || "").slice(0, 64); } catch (_) {}
      }

      lastGeo = snap;
      if (snap.ip) {
        try {
          sessionStorage.setItem(GEO_CACHE_KEY, JSON.stringify(snap));
          sessionStorage.setItem("yahalyava_last_ip", snap.ip);
        } catch (_) {}
      }
      return snap;
    })();
    return geoPromise;
  }

  async function fetchSecurityConfig(force) {
    if (!force) {
      try {
        const cached = JSON.parse(sessionStorage.getItem(CFG_CACHE_KEY) || "null");
        if (cached && cached.ts && (Date.now() - cached.ts) < CFG_TTL_MS && cached.cfg) {
          lastConfig = Object.assign({}, DEFAULT_CONFIG, cached.cfg);
          return lastConfig;
        }
      } catch (_) {}
    }
    try {
      const res = await fetch(`${baseUrl()}/security_config/global`, { cache: "no-store" });
      if (res.ok) {
        const doc = fromFsDoc(await res.json());
        if (doc) {
          lastConfig = {
            loggingEnabled: doc.loggingEnabled !== false,
            countryBlockEnabled: Boolean(doc.countryBlockEnabled),
            fullScreenBlock: doc.fullScreenBlock !== false,
            allowSearchBots: doc.allowSearchBots !== false,
            blockedCountries: normalizeCountries(doc.blockedCountries || ""),
            blockMessage: String(doc.blockMessage || DEFAULT_CONFIG.blockMessage).slice(0, 400),
            updatedAtMillis: Number(doc.updatedAtMillis) || 0
          };
          try { sessionStorage.setItem(CFG_CACHE_KEY, JSON.stringify({ ts: Date.now(), cfg: lastConfig })); } catch (_) {}
          return lastConfig;
        }
      }
    } catch (_) {}
    return lastConfig;
  }

  function getActiveUserSummary() {
    try {
      const st = window.YaHalyavaStore;
      const u = st && st.getCurrentUser ? st.getCurrentUser() : null;
      const fb = CU() && CU().readFbSession ? CU().readFbSession() : null;
      if (u && (u.email || u.phone || u.id || u.docId)) {
        return {
          isRegistered: true,
          accountDocId: String(u.docId || u.id || "").slice(0, 128),
          displayName: String(u.fullName || "").slice(0, 120),
          email: String(u.email || (fb && fb.email) || "").slice(0, 160),
          phone: String(u.phone || "").slice(0, 40)
        };
      }
      if (fb && fb.email) {
        return {
          isRegistered: true,
          accountDocId: String("uid_" + (fb.uid || "")).slice(0, 128),
          displayName: String(fb.displayName || "").slice(0, 120),
          email: String(fb.email || "").slice(0, 160),
          phone: ""
        };
      }
    } catch (_) {}
    return { isRegistered: false, accountDocId: "", displayName: "", email: "", phone: "" };
  }

  async function logEvent(eventType, opts) {
    const o = opts || {};
    const cfg = lastConfig || DEFAULT_CONFIG;
    if (!cfg.loggingEnabled && eventType === "VISIT") return false;
    if (isSearchCrawler() && eventType === "VISIT") return false;

    const c = CU();
    const geo = o.geo || await fetchGeoSnapshot(false);
    const usr = getActiveUserSummary();
    const visitId = randId("v");
    const screenStr = (window.screen ? `${window.screen.width}x${window.screen.height}` : "").slice(0, 40);
    const langStr = String((navigator.languages && navigator.languages[0]) || navigator.language || "").slice(0, 32);

    const doc = {
      visitId,
      eventType: String(eventType || "VISIT"),
      platform: "WEB",
      isRegistered: Boolean(o.isRegistered !== undefined ? o.isRegistered : usr.isRegistered),
      wasBlocked: Boolean(o.wasBlocked),
      isProxyHint: Boolean(geo.isProxyHint),
      accountDocId: String(o.accountDocId !== undefined ? o.accountDocId : usr.accountDocId).slice(0, 128),
      displayName: String(o.displayName !== undefined ? o.displayName : usr.displayName).slice(0, 120),
      email: String(o.email !== undefined ? o.email : usr.email).slice(0, 160),
      phone: String(o.phone !== undefined ? o.phone : usr.phone).slice(0, 40),
      ip: String(geo.ip || "").slice(0, 64),
      countryCode: String(geo.countryCode || "").slice(0, 8),
      countryName: String(geo.countryName || "").slice(0, 80),
      region: String(geo.region || "").slice(0, 80),
      city: String(geo.city || "").slice(0, 80),
      isp: String(geo.isp || "").slice(0, 140),
      asn: String(geo.asn || "").slice(0, 40),
      org: String(geo.org || "").slice(0, 140),
      userAgent: String(navigator.userAgent || "").slice(0, 350),
      deviceLabel: (c && c.getDeviceLabel ? c.getDeviceLabel() : "").slice(0, 160),
      deviceId: (c && c.getOrCreateDeviceId ? c.getOrCreateDeviceId() : "").slice(0, 128),
      screen: screenStr,
      language: langStr,
      timezone: String(geo.timezone || "").slice(0, 64),
      referrer: String(document.referrer || "").slice(0, 300),
      entryUrl: String(window.location.href || "").slice(0, 300),
      blockReason: String(o.blockReason || "").slice(0, 300),
      createdAtMillis: Date.now()
    };

    try {
      const res = await fetch(`${baseUrl()}/visitor_logs?documentId=${encodeURIComponent(visitId)}`, {
        method: "POST",
        headers: authHdrs(""),
        body: JSON.stringify({ fields: toFsFields(doc) })
      });
      return res.ok;
    } catch (_) {
      return false;
    }
  }

  function removeBlockOverlay() {
    const el = document.getElementById("yhFullBlockOverlay");
    if (el && el.parentNode) el.parentNode.removeChild(el);
    try { document.documentElement.style.overflow = ""; } catch (_) {}
  }

  function renderBlockOverlay(info) {
    lastBlockInfo = info;
    if (document.getElementById("yhFullBlockOverlay")) return;
    const shieldSvg = '<svg viewBox="0 0 24 24" width="44" height="44" fill="none" stroke="#FF7043" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 2L4 5v6c0 5.5 3.8 10.7 8 12 4.2-1.3 8-6.5 8-12V5l-8-3z"/><line x1="9" y1="9" x2="15" y2="15"/><line x1="15" y1="9" x2="9" y2="15"/></svg>';
    const overlay = document.createElement("div");
    overlay.id = "yhFullBlockOverlay";
    overlay.setAttribute("role", "alertdialog");
    overlay.setAttribute("aria-modal", "true");
    overlay.style.cssText = "position:fixed;inset:0;z-index:2147483640;display:flex;align-items:center;justify-content:center;padding:20px;background:rgba(15,23,42,0.97);color:#F8FAFC;font-family:system-ui,-apple-system,'Segoe UI',Roboto,Arial,sans-serif;text-align:center;";
    const incident = esc((info.incidentId || "").slice(0, 28));
    const countryTxt = info.countryCode ? ` (${esc(info.countryCode)}${info.countryName ? " • " + esc(info.countryName) : ""})` : "";
    const durTxt = info.untilMillis > 0 ? esc((CU() && CU().formatRemaining) ? CU().formatRemaining(info.untilMillis) : "") : (info.kind === "COUNTRY" ? "Постійне обмеження регіону" : "Назавжди");

    overlay.innerHTML = `
      <div style="max-width:460px;width:100%;background:#1E293B;border:1px solid rgba(255,112,67,0.45);border-radius:22px;padding:28px 24px;box-shadow:0 24px 60px rgba(0,0,0,0.45);">
        <div style="margin-bottom:12px;display:flex;justify-content:center;">${shieldSvg}</div>
        <h1 style="margin:0 0 10px;font-size:1.45rem;font-weight:800;color:#FFFFFF;">Доступ обмежено</h1>
        <p style="margin:0 0 14px;font-size:0.96rem;line-height:1.5;color:#CBD5E1;">${esc(info.message || DEFAULT_CONFIG.blockMessage)}</p>
        <div style="background:rgba(15,23,42,0.65);border:1px solid rgba(148,163,184,0.22);border-radius:12px;padding:12px;font-size:0.84rem;color:#E2E8F0;text-align:left;line-height:1.55;margin-bottom:16px;">
          <div><b>Причина:</b> ${esc(info.reason || "Політика безпеки")}${countryTxt}</div>
          <div><b>Термін:</b> ${durTxt}</div>
          ${info.ip ? `<div><b>IP:</b> ${esc(info.ip)}</div>` : ""}
          ${incident ? `<div><b>Код звернення:</b> ${incident}</div>` : ""}
        </div>
        <p style="margin:0 0 16px;font-size:0.84rem;color:#94A3B8;">Якщо ви вважаєте, що це помилка, напишіть нам: <a href="mailto:waveyaro@gmail.com?subject=YaHalyava%20Access%20Review%20${encodeURIComponent(info.incidentId || "")}" style="color:#5EEAD4;font-weight:700;">waveyaro@gmail.com</a></p>
        <div style="display:flex;flex-wrap:wrap;gap:8px;justify-content:center;">
          <button type="button" id="yhBlockRecheckBtn" style="min-height:44px;padding:10px 18px;border-radius:12px;border:1px solid rgba(148,163,184,0.35);background:transparent;color:#F8FAFC;font-weight:700;cursor:pointer;">Перевірити знову</button>
        </div>
      </div>
    `;
    try { document.documentElement.style.overflow = "hidden"; } catch (_) {}
    document.body.appendChild(overlay);
    const btn = overlay.querySelector("#yhBlockRecheckBtn");
    if (btn) btn.onclick = () => { runProtectionPass(true); };
  }

  async function runProtectionPass(force) {
    const c = CU();
    const isAdmin = Boolean(c && c.isAdminSignedIn && c.isAdminSignedIn());
    const crawler = isSearchCrawler();

    const [cfg, geo] = await Promise.all([
      fetchSecurityConfig(Boolean(force)),
      fetchGeoSnapshot(Boolean(force))
    ]);

    let blocked = false;
    let reason = "";
    let kind = "";
    let untilMillis = 0;

    if (c && c.checkAccessBlocked) {
      const guard = await c.checkAccessBlocked({ ip: geo.ip });
      if (guard && guard.blocked) {
        blocked = true;
        kind = guard.kind || "BAN";
        untilMillis = Number(guard.blockedUntilMillis) || 0;
        reason = guard.reason || `Блокування ${kind}`;
      }
    }

    if (!blocked && cfg.countryBlockEnabled && geo.countryCode) {
      const list = countriesList(cfg.blockedCountries);
      if (list.indexOf(geo.countryCode) !== -1) {
        blocked = true;
        kind = "COUNTRY";
        reason = `Регіон заблоковано (${geo.countryCode})`;
      }
    }

    const shouldOverlay = blocked && cfg.fullScreenBlock && !isAdmin && !(crawler && cfg.allowSearchBots);
    if (shouldOverlay) {
      const incidentId = randId("INC");
      renderBlockOverlay({
        incidentId,
        kind,
        reason,
        message: cfg.blockMessage || DEFAULT_CONFIG.blockMessage,
        untilMillis,
        ip: geo.ip,
        countryCode: geo.countryCode,
        countryName: geo.countryName
      });
      let alreadyLoggedBlock = "";
      try { alreadyLoggedBlock = sessionStorage.getItem(BLOCK_LOG_KEY) || ""; } catch (_) {}
      const sig = `${geo.ip}|${kind}|${geo.countryCode}`;
      if (alreadyLoggedBlock !== sig) {
        try { sessionStorage.setItem(BLOCK_LOG_KEY, sig); } catch (_) {}
        logEvent("BLOCKED_HIT", { geo, wasBlocked: true, blockReason: reason }).catch(() => {});
      }
    } else {
      removeBlockOverlay();
      let visitSig = "";
      try { visitSig = sessionStorage.getItem(VISIT_SESSION_KEY) || ""; } catch (_) {}
      const curSig = `${geo.ip}|${geo.countryCode}`;
      if (cfg.loggingEnabled && (!visitSig || visitSig !== curSig)) {
        try { sessionStorage.setItem(VISIT_SESSION_KEY, curSig); } catch (_) {}
        logEvent("VISIT", { geo, wasBlocked: false }).catch(() => {});
      }
    }

    return { cfg, geo, blocked, shouldOverlay, kind, reason };
  }

  /* ---- Admin APIs (verified waveyaro@gmail.com token required) ---- */
  async function requireAdminToken() {
    const c = CU();
    if (!c || !c.isAdminSignedIn || !c.isAdminSignedIn()) return "";
    return (await c.getValidIdToken()) || "";
  }

  async function adminLogAudit(action, target, details) {
    const token = await requireAdminToken();
    if (!token) return false;
    const c = CU();
    const fb = c && c.readFbSession ? c.readFbSession() : null;
    const geo = lastGeo || await fetchGeoSnapshot(false).catch(() => ({ ip: "", countryCode: "" }));
    const eventId = randId("aud");
    const doc = {
      eventId,
      action: String(action || "CONFIG_UPDATE"),
      actorEmail: String((fb && fb.email) || "waveyaro@gmail.com").slice(0, 160),
      actorUid: String((fb && fb.uid) || "").slice(0, 128),
      target: String(target || "").slice(0, 180),
      details: String(details || "").slice(0, 500),
      platform: "WEB",
      ip: String(geo.ip || "").slice(0, 64),
      countryCode: String(geo.countryCode || "").slice(0, 8),
      createdAtMillis: Date.now()
    };
    try {
      const res = await fetch(`${baseUrl()}/security_audit?documentId=${encodeURIComponent(eventId)}`, {
        method: "POST",
        headers: authHdrs(token),
        body: JSON.stringify({ fields: toFsFields(doc) })
      });
      return res.ok;
    } catch (_) {
      return false;
    }
  }

  async function adminSaveConfig(nextCfg) {
    const token = await requireAdminToken();
    if (!token) return { ok: false, error: "Потрібен вхід адміністратора Google." };
    const clean = {
      loggingEnabled: nextCfg.loggingEnabled !== false,
      countryBlockEnabled: Boolean(nextCfg.countryBlockEnabled),
      fullScreenBlock: nextCfg.fullScreenBlock !== false,
      allowSearchBots: nextCfg.allowSearchBots !== false,
      blockedCountries: normalizeCountries(nextCfg.blockedCountries || ""),
      blockMessage: String(nextCfg.blockMessage || DEFAULT_CONFIG.blockMessage).trim().slice(0, 400),
      updatedAtMillis: Date.now()
    };
    const res = await fetch(`${baseUrl()}/security_config/global`, {
      method: "PATCH",
      headers: authHdrs(token),
      body: JSON.stringify({ fields: toFsFields(clean) })
    });
    if (!res.ok) return { ok: false, error: `HTTP ${res.status}` };
    lastConfig = clean;
    try { sessionStorage.setItem(CFG_CACHE_KEY, JSON.stringify({ ts: Date.now(), cfg: clean })); } catch (_) {}
    await adminLogAudit("CONFIG_UPDATE", clean.blockedCountries || "—",
      `log=${clean.loggingEnabled}, geoBlock=${clean.countryBlockEnabled}, fullScreen=${clean.fullScreenBlock}, bots=${clean.allowSearchBots}`);
    return { ok: true, config: clean };
  }

  async function adminListVisitorLogs(limit) {
    const token = await requireAdminToken();
    if (!token) return { ok: false, needAdminAuth: true, logs: [] };
    const pageSize = Math.min(300, Math.max(20, Number(limit) || 150));
    try {
      const res = await fetch(`${baseUrl()}/visitor_logs?pageSize=${pageSize}`, {
        headers: authHdrs(token), cache: "no-store"
      });
      if (res.status === 401 || res.status === 403) return { ok: false, needAdminAuth: true, logs: [] };
      if (!res.ok) return { ok: false, error: `HTTP ${res.status}`, logs: [] };
      const data = await res.json();
      const logs = (data.documents || []).map(fromFsDoc).filter(Boolean);
      logs.sort((a, b) => (Number(b.createdAtMillis) || 0) - (Number(a.createdAtMillis) || 0));
      return { ok: true, logs };
    } catch (e) {
      return { ok: false, error: String(e && e.message || e), logs: [] };
    }
  }

  async function adminDeleteVisitorLog(visitId) {
    const token = await requireAdminToken();
    if (!token || !visitId) return { ok: false };
    const res = await fetch(`${baseUrl()}/visitor_logs/${encodeURIComponent(visitId)}`, {
      method: "DELETE", headers: authHdrs(token)
    });
    return { ok: res.ok };
  }

  async function adminPurgeOldLogs(daysOld) {
    const token = await requireAdminToken();
    if (!token) return { ok: false, deleted: 0 };
    const listRes = await adminListVisitorLogs(300);
    if (!listRes.ok) return { ok: false, deleted: 0 };
    const cutoff = Date.now() - Math.max(1, Number(daysOld) || 30) * 86400000;
    const old = listRes.logs.filter((l) => (Number(l.createdAtMillis) || 0) < cutoff && l.visitId);
    let deleted = 0;
    for (const item of old) {
      const r = await adminDeleteVisitorLog(item.visitId);
      if (r.ok) deleted += 1;
    }
    if (deleted > 0) await adminLogAudit("LOGS_PURGE", `${daysOld}d`, `Deleted ${deleted} records`);
    return { ok: true, deleted };
  }

  async function adminListAudit(limit) {
    const token = await requireAdminToken();
    if (!token) return { ok: false, needAdminAuth: true, events: [] };
    try {
      const res = await fetch(`${baseUrl()}/security_audit?pageSize=${Math.min(200, Number(limit) || 80)}`, {
        headers: authHdrs(token), cache: "no-store"
      });
      if (!res.ok) return { ok: false, error: `HTTP ${res.status}`, events: [] };
      const data = await res.json();
      const events = (data.documents || []).map(fromFsDoc).filter(Boolean);
      events.sort((a, b) => (Number(b.createdAtMillis) || 0) - (Number(a.createdAtMillis) || 0));
      return { ok: true, events };
    } catch (e) {
      return { ok: false, error: String(e && e.message || e), events: [] };
    }
  }

  async function adminListManualBans() {
    const token = await requireAdminToken();
    if (!token) return { ok: false, needAdminAuth: true, bans: [] };
    try {
      const res = await fetch(`${baseUrl()}/manual_bans?pageSize=200`, {
        headers: authHdrs(token), cache: "no-store"
      });
      if (!res.ok) return { ok: false, error: `HTTP ${res.status}`, bans: [] };
      const data = await res.json();
      const bans = (data.documents || []).map(fromFsDoc).filter(Boolean);
      bans.sort((a, b) => (Number(b.createdAtMillis) || 0) - (Number(a.createdAtMillis) || 0));
      return { ok: true, bans };
    } catch (e) {
      return { ok: false, error: String(e && e.message || e), bans: [] };
    }
  }

  async function adminAddManualBan(kind, rawValue, blockedUntilMillis, reason) {
    const token = await requireAdminToken();
    const c = CU();
    if (!token || !c) return { ok: false, error: "Потрібен вхід адміністратора Google." };
    const cleanKind = ["IP", "DEVICE", "ACCOUNT"].indexOf(kind) !== -1 ? kind : "IP";
    const cleanVal = String(rawValue || "").trim();
    if (!cleanVal) return { ok: false, error: "Вкажіть значення IP або ID пристрою." };

    const keyPrefix = cleanKind === "IP" ? "ip:" : (cleanKind === "DEVICE" ? "dev:" : "acct:");
    const normalized = cleanKind === "IP" ? cleanVal.toLowerCase() : (cleanKind === "ACCOUNT" ? cleanVal.toLowerCase() : cleanVal);
    const hashId = await c.sha256Hex(keyPrefix + normalized);
    const cleanReason = String(reason || "Підозріла активність / бот").trim().slice(0, 400);
    const until = Math.max(0, Math.round(Number(blockedUntilMillis) || 0));
    const fb = c.readFbSession ? c.readFbSession() : null;

    const blockRes = await fetch(`${baseUrl()}/blocked_access/${hashId}`, {
      method: "PATCH",
      headers: authHdrs(token),
      body: JSON.stringify({
        fields: toFsFields({
          active: true,
          blockedUntilMillis: until,
          blockLinks: true,
          reason: cleanReason,
          kind: cleanKind,
          ownerDocId: "manual"
        })
      })
    });
    if (!blockRes.ok) return { ok: false, error: `blocked_access HTTP ${blockRes.status}` };

    const banDoc = {
      hashId,
      kind: cleanKind,
      rawValue: cleanVal.slice(0, 160),
      active: true,
      blockedUntilMillis: until,
      reason: cleanReason,
      createdAtMillis: Date.now(),
      createdBy: String((fb && fb.email) || "waveyaro@gmail.com").slice(0, 160)
    };
    const metaRes = await fetch(`${baseUrl()}/manual_bans/${hashId}`, {
      method: "PATCH",
      headers: authHdrs(token),
      body: JSON.stringify({ fields: toFsFields(banDoc) })
    });
    if (!metaRes.ok) return { ok: false, error: `manual_bans HTTP ${metaRes.status}` };
    await adminLogAudit("BAN_ADD", `${cleanKind}:${cleanVal}`, cleanReason);
    return { ok: true, ban: banDoc };
  }

  async function adminRemoveManualBan(ban) {
    const token = await requireAdminToken();
    if (!token || !ban || !ban.hashId) return { ok: false };
    await fetch(`${baseUrl()}/blocked_access/${ban.hashId}`, { method: "DELETE", headers: authHdrs(token) }).catch(() => {});
    const res = await fetch(`${baseUrl()}/manual_bans/${ban.hashId}`, { method: "DELETE", headers: authHdrs(token) });
    if (res.ok) await adminLogAudit("BAN_REMOVE", `${ban.kind}:${ban.rawValue}`, "Manual unblock");
    return { ok: res.ok };
  }

  /* ---- Cyberpolice Evidence Export (TXT / CSV / JSON + SHA-256) ---- */
  function csvCell(v) {
    const s = String(v == null ? "" : v).replace(/\r?\n/g, " ");
    return `"${s.replace(/"/g, '""')}"`;
  }

  async function buildCyberpoliceReport(items, format) {
    const list = Array.isArray(items) ? items : [];
    const generatedAt = Date.now();
    const c = CU();
    let content = "";
    let mime = "text/plain;charset=utf-8";
    let ext = "txt";

    if (format === "csv") {
      const headers = [
        "Time (Kyiv)", "Time (UTC)", "Event", "Platform", "Registered", "Blocked",
        "IP", "Country Code", "Country", "Region", "City", "ISP", "ASN", "Org", "Proxy Hint",
        "Device Label", "Device ID", "User-Agent", "Screen", "Language", "Timezone",
        "Account Email", "Account Phone", "Display Name", "Referrer", "Entry URL", "Block Reason", "Visit ID"
      ];
      const rows = list.map((x) => [
        formatKyivTime(x.createdAtMillis), formatUtcTime(x.createdAtMillis),
        x.eventType, x.platform, x.isRegistered ? "YES" : "NO", x.wasBlocked ? "YES" : "NO",
        x.ip, x.countryCode, x.countryName, x.region, x.city, x.isp, x.asn, x.org, x.isProxyHint ? "YES" : "NO",
        x.deviceLabel, x.deviceId, x.userAgent, x.screen, x.language, x.timezone,
        x.email, x.phone, x.displayName, x.referrer, x.entryUrl, x.blockReason, x.visitId
      ].map(csvCell).join(","));
      content = "\uFEFF" + headers.map(csvCell).join(",") + "\r\n" + rows.join("\r\n");
      mime = "text/csv;charset=utf-8";
      ext = "csv";
    } else if (format === "json") {
      const bodyObj = {
        report: "YaHalyava Cyberpolice Security Incident Export",
        site: "https://yahalyva.pp.ua",
        ownerContact: "waveyaro@gmail.com",
        generatedAtKyiv: formatKyivTime(generatedAt),
        generatedAtUtc: formatUtcTime(generatedAt),
        recordCount: list.length,
        records: list
      };
      const rawJson = JSON.stringify(bodyObj, null, 2);
      const sha = c && c.sha256Hex ? await c.sha256Hex(rawJson) : "";
      content = JSON.stringify(Object.assign({}, bodyObj, { integritySha256: sha }), null, 2);
      mime = "application/json;charset=utf-8";
      ext = "json";
    } else {
      const blocks = list.map((x, idx) => [
        `--- ЗАПИС #${idx + 1} (${x.visitId || "—"}) ---`,
        `Час (Київ):    ${formatKyivTime(x.createdAtMillis)}`,
        `Час (UTC):     ${formatUtcTime(x.createdAtMillis)}`,
        `Подія:         ${x.eventType || "VISIT"} | Платформа: ${x.platform || "—"} | Заблоковано: ${x.wasBlocked ? "ТАК" : "НІ"}`,
        `Статус:        ${x.isRegistered ? "Зареєстрований" : "Гість (без реєстрації)"}${x.email ? " | Email: " + x.email : ""}${x.phone ? " | Тел: " + x.phone : ""}`,
        `IP-адреса:     ${x.ip || "—"}${x.isProxyHint ? " [МОЖЛИВИЙ VPN/PROXY/HOSTING]" : ""}`,
        `Локація:       ${[x.countryCode, x.countryName, x.region, x.city].filter(Boolean).join(", ") || "—"}`,
        `Провайдер/ISP: ${[x.isp, x.asn, x.org].filter(Boolean).join(" | ") || "—"}`,
        `Пристрій/ОС:   ${x.deviceLabel || "—"} | ID: ${x.deviceId || "—"}`,
        `User-Agent:    ${x.userAgent || "—"}`,
        `Екран/Мова/TZ: ${x.screen || "—"} | ${x.language || "—"} | ${x.timezone || "—"}`,
        `Реферер:       ${x.referrer || "—"}`,
        `Сторінка:      ${x.entryUrl || "—"}`,
        x.blockReason ? `Причина блоку: ${x.blockReason}` : ""
      ].filter(Boolean).join("\n"));

      const bodyText = [
        "============================================================",
        "ДОВІДКА ПРО ТЕХНІЧНУ АКТИВНІСТЬ / ІНЦИДЕНТ (ДЛЯ КІБЕРПОЛІЦІЇ)",
        "Портал: https://yahalyva.pp.ua  |  Контакт: waveyaro@gmail.com",
        `Сформовано (Київ): ${formatKyivTime(generatedAt)}`,
        `Сформовано (UTC):  ${formatUtcTime(generatedAt)}`,
        `Кількість записів: ${list.length}`,
        "============================================================",
        "",
        blocks.join("\n\n")
      ].join("\n");
      const sha = c && c.sha256Hex ? await c.sha256Hex(bodyText) : "";
      content = `${bodyText}\n\nSHA-256 (контрольна сума): ${sha}\n`;
    }

    const fileName = `yahalyava-security-report-${new Date(generatedAt).toISOString().slice(0, 10)}.${ext}`;
    const blob = new Blob([content], { type: mime });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = fileName;
    document.body.appendChild(a);
    a.click();
    setTimeout(() => { URL.revokeObjectURL(url); if (a.parentNode) a.parentNode.removeChild(a); }, 1000);
    adminLogAudit("EXPORT_REPORT", fileName, `${list.length} records (${ext.toUpperCase()})`).catch(() => {});
    return { ok: true, fileName, count: list.length };
  }

  // Kick off background protection & session visitor log cleanly
  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", () => { setTimeout(() => runProtectionPass(false), 900); });
  } else {
    setTimeout(() => runProtectionPass(false), 900);
  }

  window.YaHalyavaSecurity = {
    DEFAULT_CONFIG,
    formatKyivTime,
    formatUtcTime,
    normalizeCountries,
    fetchGeoSnapshot,
    fetchSecurityConfig,
    runProtectionPass,
    logEvent,
    getLastGeo: () => lastGeo,
    getLastConfig: () => lastConfig,
    getLastBlockInfo: () => lastBlockInfo,
    adminSaveConfig,
    adminListVisitorLogs,
    adminDeleteVisitorLog,
    adminPurgeOldLogs,
    adminListAudit,
    adminLogAudit,
    adminListManualBans,
    adminAddManualBan,
    adminRemoveManualBan,
    buildCyberpoliceReport
  };
})();
