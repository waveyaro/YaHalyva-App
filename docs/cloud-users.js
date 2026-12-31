(() => {
  /* =====================================================================
     YaHalyava Shared Cloud User Registry & Access Guard (Web <-> Android)
     Uses lightweight Firebase Auth & Firestore REST APIs (Chrome 109 / Win7 safe).
     Zero PII is exposed publicly:
       - portal_users: list/edit/delete/ban strictly admin-only (waveyaro@gmail.com)
       - blocked_access/{sha256}: zero-PII hash lookup for device/IP/account bans
     ===================================================================== */
  const FIREBASE_PROJECT_ID = "gen-lang-client-0180690735";
  const FIREBASE_DB_ID = "ai-studio-android-yahalyav-8c739cee-f8a4-4107-b17c-e111cec345a9";
  const FIREBASE_WEB_API_KEY = "AIzaSyDkWclg0AhOKj6lCNDQ7cEDEbTX4YSw-30";
  const ADMIN_EMAIL = "waveyaro@gmail.com";

  const FIRESTORE_BASE = `https://firestore.googleapis.com/v1/projects/${FIREBASE_PROJECT_ID}/databases/${FIREBASE_DB_ID}/documents`;
  const AUTH_IDP_URL = `https://identitytoolkit.googleapis.com/v1/accounts:signInWithIdp?key=${FIREBASE_WEB_API_KEY}`;
  const AUTH_REFRESH_URL = `https://securetoken.googleapis.com/v1/token?key=${FIREBASE_WEB_API_KEY}`;

  const DEVICE_ID_KEY = "yahalyava_device_id";
  const IP_CACHE_KEY = "yahalyava_last_ip";
  const FB_SESSION_KEY = "yahalyava_fb_session";
  const GUARD_CACHE_KEY = "yahalyava_access_guard";

  let publicIpPromise = null;
  let guardState = { blocked: false, blockedUntilMillis: 0, blockLinks: false, reason: "", kind: "" };

  try {
    const cached = JSON.parse(localStorage.getItem(GUARD_CACHE_KEY) || "null");
    if (cached && typeof cached === "object") guardState = cached;
  } catch (_) {}

  function getOrCreateDeviceId() {
    try {
      let id = localStorage.getItem(DEVICE_ID_KEY);
      if (id && /^web_[a-zA-Z0-9_-]{8,64}$/.test(id)) return id;
      const rand = (window.crypto && crypto.randomUUID)
        ? crypto.randomUUID().replace(/-/g, "")
        : (Date.now().toString(36) + Math.random().toString(36).slice(2) + Math.random().toString(36).slice(2)).slice(0, 24);
      id = "web_" + rand;
      localStorage.setItem(DEVICE_ID_KEY, id);
      return id;
    } catch (_) {
      return "web_tmp_" + Date.now().toString(36);
    }
  }

  function getDeviceLabel() {
    const ua = String(navigator.userAgent || "");
    let os = "Unknown OS";
    if (/Windows NT 6\.1/i.test(ua)) os = "Windows 7";
    else if (/Windows NT 10\.0/i.test(ua)) os = "Windows 10/11";
    else if (/Windows/i.test(ua)) os = "Windows";
    else if (/Android\s+([\d.]+)/i.test(ua)) os = "Android " + (ua.match(/Android\s+([\d.]+)/i)?.[1] || "");
    else if (/iPhone|iPad/i.test(ua)) os = "iOS";
    else if (/Mac OS X/i.test(ua)) os = "macOS";
    else if (/Linux/i.test(ua)) os = "Linux";

    let br = "Browser";
    if (/Edg\//i.test(ua)) br = "Edge";
    else if (/OPR\//i.test(ua) || /Opera/i.test(ua)) br = "Opera";
    else if (/Firefox\/([\d]+)/i.test(ua)) br = "Firefox " + (ua.match(/Firefox\/([\d]+)/i)?.[1] || "");
    else if (/Chrome\/([\d]+)/i.test(ua)) br = "Chrome " + (ua.match(/Chrome\/([\d]+)/i)?.[1] || "");
    else if (/Safari\//i.test(ua)) br = "Safari";

    return `${br} / ${os}`.trim().slice(0, 140);
  }

  async function fetchPublicIp(force) {
    if (!force) {
      try {
        const cached = sessionStorage.getItem(IP_CACHE_KEY);
        if (cached && cached.length >= 3) return cached;
      } catch (_) {}
      if (publicIpPromise) return publicIpPromise;
    }
    publicIpPromise = (async () => {
      const urls = [
        { u: "https://api.ipify.org?format=json", json: true },
        { u: "https://api64.ipify.org?format=json", json: true },
        { u: "https://checkip.amazonaws.com", json: false },
        { u: "https://icanhazip.com", json: false }
      ];
      for (const item of urls) {
        try {
          const ctrl = typeof AbortController === "function" ? new AbortController() : null;
          const timer = ctrl ? setTimeout(() => ctrl.abort(), 5000) : null;
          const res = await fetch(item.u, { signal: ctrl ? ctrl.signal : undefined, cache: "no-store" });
          if (timer) clearTimeout(timer);
          if (!res.ok) continue;
          const raw = item.json
            ? String(((await res.json()) || {}).ip || "")
            : String((await res.text()) || "").split(/\r?\n/)[0];
          const ip = raw.trim().slice(0, 60);
          if (ip && (ip.includes(".") || ip.includes(":"))) {
            try { sessionStorage.setItem(IP_CACHE_KEY, ip); } catch (_) {}
            return ip;
          }
        } catch (_) {}
      }
      return "";
    })();
    return publicIpPromise;
  }

  // SHA-256 hex digest (Web Crypto when available, compact fallback for non-secure contexts)
  async function sha256Hex(input) {
    const str = String(input || "");
    if (window.crypto && crypto.subtle && typeof TextEncoder === "function") {
      try {
        const buf = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(str));
        return Array.from(new Uint8Array(buf)).map((b) => b.toString(16).padStart(2, "0")).join("");
      } catch (_) {}
    }
    // Pure JS SHA-256 fallback
    function rr(n, x) { return (x >>> n) | (x << (32 - n)); }
    const K = [
      0x428a2f98,0x71374491,0xb5c0fbcf,0xe9b5dba5,0x3956c25b,0x59f111f1,0x923f82a4,0xab1c5ed5,
      0xd807aa98,0x12835b01,0x243185be,0x550c7dc3,0x72be5d74,0x80deb1fe,0x9bdc06a7,0xc19bf174,
      0xe49b69c1,0xefbe4786,0x0fc19dc6,0x240ca1cc,0x2de92c6f,0x4a7484aa,0x5cb0a9dc,0x76f988da,
      0x983e5152,0xa831c66d,0xb00327c8,0xbf597fc7,0xc6e00bf3,0xd5a79147,0x06ca6351,0x14292967,
      0x27b70a85,0x2e1b2138,0x4d2c6dfc,0x53380d13,0x650a7354,0x766a0abb,0x81c2c92e,0x92722c85,
      0xa2bfe8a1,0xa81a664b,0xc24b8b70,0xc76c51a3,0xd192e819,0xd6990624,0xf40e3585,0x106aa070,
      0x19a4c116,0x1e376c08,0x2748774c,0x34b0bcb5,0x391c0cb3,0x4ed8aa4a,0x5b9cca4f,0x682e6ff3,
      0x748f82ee,0x78a5636f,0x84c87814,0x8cc70208,0x90befffa,0xa4506ceb,0xbef9a3f7,0xc67178f2
    ];
    let bytes = [];
    for (let i = 0; i < str.length; i++) {
      let c = str.charCodeAt(i);
      if (c < 128) bytes.push(c);
      else if (c < 2048) bytes.push(192 | (c >> 6), 128 | (c & 63));
      else bytes.push(224 | (c >> 12), 128 | ((c >> 6) & 63), 128 | (c & 63));
    }
    const bitLen = bytes.length * 8;
    bytes.push(0x80);
    while ((bytes.length % 64) !== 56) bytes.push(0);
    const hi = Math.floor(bitLen / 0x100000000), lo = bitLen >>> 0;
    bytes.push((hi>>>24)&255,(hi>>>16)&255,(hi>>>8)&255,hi&255,(lo>>>24)&255,(lo>>>16)&255,(lo>>>8)&255,lo&255);
    let H = [0x6a09e667,0xbb67ae85,0x3c6ef372,0xa54ff53a,0x510e527f,0x9b05688c,0x1f83d9ab,0x5be0cd19];
    const W = new Array(64);
    for (let i = 0; i < bytes.length; i += 64) {
      for (let t = 0; t < 16; t++) {
        W[t] = (bytes[i+t*4]<<24)|(bytes[i+t*4+1]<<16)|(bytes[i+t*4+2]<<8)|bytes[i+t*4+3];
      }
      for (let t = 16; t < 64; t++) {
        const s0 = rr(7,W[t-15])^rr(18,W[t-15])^(W[t-15]>>>3);
        const s1 = rr(17,W[t-2])^rr(19,W[t-2])^(W[t-2]>>>10);
        W[t] = (W[t-16]+s0+W[t-7]+s1)|0;
      }
      let [a,b,c,d,e,f,g,h] = H;
      for (let t = 0; t < 64; t++) {
        const S1 = rr(6,e)^rr(11,e)^rr(25,e);
        const ch = (e&f)^((~e)&g);
        const t1 = (h+S1+ch+K[t]+W[t])|0;
        const S0 = rr(2,a)^rr(13,a)^rr(22,a);
        const maj = (a&b)^(a&c)^(b&c);
        const t2 = (S0+maj)|0;
        h=g; g=f; f=e; e=(d+t1)|0; d=c; c=b; b=a; a=(t1+t2)|0;
      }
      H = [(H[0]+a)|0,(H[1]+b)|0,(H[2]+c)|0,(H[3]+d)|0,(H[4]+e)|0,(H[5]+f)|0,(H[6]+g)|0,(H[7]+h)|0];
    }
    return H.map((x) => (x>>>0).toString(16).padStart(8,"0")).join("");
  }

  /* ---- Firebase Auth session (Google ID token -> Firebase ID token) ---- */
  function readFbSession() {
    try {
      const s = JSON.parse(sessionStorage.getItem(FB_SESSION_KEY) || "null");
      return s && s.idToken ? s : null;
    } catch (_) {
      return null;
    }
  }

  function saveFbSession(s) {
    try {
      if (s && s.idToken) sessionStorage.setItem(FB_SESSION_KEY, JSON.stringify(s));
      else sessionStorage.removeItem(FB_SESSION_KEY);
    } catch (_) {}
  }

  async function signInWithGoogleIdToken(googleIdToken) {
    if (!googleIdToken) return null;
    const res = await fetch(AUTH_IDP_URL, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        postBody: `id_token=${encodeURIComponent(googleIdToken)}&providerId=google.com`,
        requestUri: window.location.origin || "https://yahalyva.pp.ua",
        returnIdpCredential: true,
        returnSecureToken: true
      })
    });
    if (!res.ok) {
      const txt = await res.text().catch(() => "");
      throw new Error("Firebase Google auth failed: " + (txt || res.status));
    }
    const data = await res.json();
    const session = {
      uid: data.localId || "",
      email: String(data.email || "").toLowerCase(),
      emailVerified: Boolean(data.emailVerified),
      displayName: data.displayName || "",
      idToken: data.idToken,
      refreshToken: data.refreshToken || "",
      expiresAt: Date.now() + ((Number(data.expiresIn) || 3500) - 60) * 1000
    };
    saveFbSession(session);
    return session;
  }

  async function getValidIdToken() {
    const s = readFbSession();
    if (!s) return "";
    if (s.expiresAt && s.expiresAt > Date.now()) return s.idToken;
    if (!s.refreshToken) { saveFbSession(null); return ""; }
    try {
      const res = await fetch(AUTH_REFRESH_URL, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: `grant_type=refresh_token&refresh_token=${encodeURIComponent(s.refreshToken)}`
      });
      if (!res.ok) { saveFbSession(null); return ""; }
      const d = await res.json();
      const updated = {
        ...s,
        idToken: d.id_token,
        refreshToken: d.refresh_token || s.refreshToken,
        expiresAt: Date.now() + ((Number(d.expires_in) || 3500) - 60) * 1000
      };
      saveFbSession(updated);
      return updated.idToken;
    } catch (_) {
      return "";
    }
  }

  function isAdminSignedIn() {
    const s = readFbSession();
    return Boolean(s && s.email === ADMIN_EMAIL);
  }

  /* ---- Firestore REST encoding helpers ---- */
  function toFsValue(v) {
    if (v === null || v === undefined) return { nullValue: null };
    if (typeof v === "boolean") return { booleanValue: v };
    if (typeof v === "number" && Number.isFinite(v)) return { integerValue: String(Math.round(v)) };
    return { stringValue: String(v) };
  }

  function toFsFields(obj) {
    const fields = {};
    Object.keys(obj).forEach((k) => {
      if (obj[k] !== undefined && obj[k] !== null) fields[k] = toFsValue(obj[k]);
    });
    return fields;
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

  function makeSafeDocId(raw) {
    return String(raw || "").replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 120);
  }

  function authHeaders(token) {
    const h = { "Content-Type": "application/json" };
    if (token) h["Authorization"] = "Bearer " + token;
    return h;
  }

  /* ---- Zero-PII Blocklist Lookup & Global Link Guard ---- */
  function isActiveBan(entry) {
    if (!entry || entry.active !== true) return false;
    const until = Number(entry.blockedUntilMillis) || 0;
    if (until > 0 && until <= Date.now()) return false;
    return true;
  }

  function formatRemaining(untilMillis) {
    const until = Number(untilMillis) || 0;
    if (until <= 0) return "назавжди";
    const diff = Math.max(0, until - Date.now());
    if (diff <= 0) return "0 хв";
    const mins = Math.ceil(diff / 60000);
    if (mins < 60) return `ще ${mins} хв`;
    const hours = Math.floor(mins / 60);
    if (hours < 48) return `ще ${hours} год`;
    const days = Math.floor(hours / 24);
    if (days < 60) return `ще ${days} дн.`;
    if (days < 365) return `ще ~${Math.round(days / 30)} міс.`;
    return `ще ~${(days / 365).toFixed(1)} р.`;
  }

  function saveGuardState(next) {
    guardState = next;
    try { localStorage.setItem(GUARD_CACHE_KEY, JSON.stringify(guardState)); } catch (_) {}
  }

  async function lookupBlockHash(hash) {
    try {
      const res = await fetch(`${FIRESTORE_BASE}/blocked_access/${hash}`, { cache: "no-store" });
      if (res.status === 404 || !res.ok) return null;
      const data = fromFsDoc(await res.json());
      return isActiveBan(data) ? data : null;
    } catch (_) {
      return null;
    }
  }

  async function checkAccessBlocked(opts) {
    const o = opts || {};
    const deviceId = getOrCreateDeviceId();
    const ip = o.ip !== undefined ? o.ip : await fetchPublicIp(false);
    const candidates = [
      { key: "dev:" + deviceId, label: "DEVICE" }
    ];
    if (ip) candidates.push({ key: "ip:" + ip.trim().toLowerCase(), label: "IP" });
    if (o.email) candidates.push({ key: "acct:" + String(o.email).trim().toLowerCase(), label: "ACCOUNT" });
    if (o.phone) candidates.push({ key: "acct:" + String(o.phone).replace(/[^\d+]/g, ""), label: "ACCOUNT" });
    if (o.uid) candidates.push({ key: "acct:uid:" + String(o.uid).trim(), label: "ACCOUNT" });

    const hits = await Promise.all(candidates.map(async (c) => {
      const h = await sha256Hex(c.key);
      const entry = await lookupBlockHash(h);
      return entry ? { entry, kind: c.label } : null;
    }));

    const matched = hits.find(Boolean);
    if (matched) {
      const next = {
        blocked: true,
        blockedUntilMillis: Number(matched.entry.blockedUntilMillis) || 0,
        blockLinks: matched.entry.blockLinks !== false,
        reason: String(matched.entry.reason || ""),
        kind: matched.kind
      };
      saveGuardState(next);
      return next;
    }
    const clear = { blocked: false, blockedUntilMillis: 0, blockLinks: false, reason: "", kind: "" };
    saveGuardState(clear);
    return clear;
  }

  function isGuardActive() {
    if (!guardState || !guardState.blocked) return false;
    const until = Number(guardState.blockedUntilMillis) || 0;
    if (until > 0 && until <= Date.now()) {
      saveGuardState({ blocked: false, blockedUntilMillis: 0, blockLinks: false, reason: "", kind: "" });
      return false;
    }
    return true;
  }

  function isLinksBlocked() {
    return isGuardActive() && guardState.blockLinks !== false;
  }

  function buildBlockMessage(prefix) {
    const dur = formatRemaining(guardState.blockedUntilMillis);
    const reason = guardState.reason ? ` Причина: ${guardState.reason}` : "";
    return `⛔ ${prefix || "Доступ обмежено адміністратором"} (${dur}).${reason}`;
  }

  function showBlockedToast(msg) {
    const el = document.getElementById("toastBanner");
    if (!el) return;
    el.textContent = msg;
    el.hidden = false;
    clearTimeout(el._yhTimer);
    el._yhTimer = setTimeout(() => { el.hidden = true; }, 4200);
  }

  function isExternalHttpUrl(rawUrl) {
    if (!rawUrl) return false;
    try {
      const u = new URL(rawUrl, window.location.href);
      if (u.protocol !== "http:" && u.protocol !== "https:") return false;
      const host = u.hostname.toLowerCase();
      if (host === window.location.hostname.toLowerCase() || host === "yahalyva.pp.ua" || host.endsWith(".yahalyva.pp.ua")) {
        return false;
      }
      return true;
    } catch (_) {
      return false;
    }
  }

  // Global outbound link blocker (keeps site browsing 100% open!)
  document.addEventListener("click", (e) => {
    if (!isLinksBlocked()) return;
    const a = e.target && e.target.closest ? e.target.closest("a[href]") : null;
    if (!a) return;
    if (isExternalHttpUrl(a.getAttribute("href"))) {
      e.preventDefault();
      e.stopPropagation();
      if (typeof e.stopImmediatePropagation === "function") e.stopImmediatePropagation();
      showBlockedToast(buildBlockMessage("Перехід за посиланнями заблоковано"));
    }
  }, true);

  const origWindowOpen = window.open;
  if (typeof origWindowOpen === "function") {
    window.open = function (url, target, features) {
      if (isLinksBlocked() && isExternalHttpUrl(String(url || ""))) {
        showBlockedToast(buildBlockMessage("Перехід за посиланнями заблоковано"));
        return null;
      }
      return origWindowOpen.call(window, url, target, features);
    };
  }

  /* ---- Sync user registration / login to shared Firestore portal_users ---- */
  async function syncUserToCloud(user, loginMethod, isRegistration) {
    if (!user) return null;
    const ip = await fetchPublicIp(false);
    const deviceId = getOrCreateDeviceId();
    const deviceLabel = getDeviceLabel();
    const fb = readFbSession();
    const cleanEmail = String(user.email || "").trim().toLowerCase().slice(0, 160);
    const method = String(loginMethod || user.authProvider || "EMAIL_PHONE").toUpperCase();
    const regMethod = String(user.authProvider || method).toUpperCase();

    // CRITICAL: Only bind firebaseUid when THIS account itself is the signed-in Google account.
    // Otherwise a direct Email/Phone signup made while another Google account (e.g. admin)
    // is signed in would overwrite that Google user's single uid_... document!
    const matchesFbUser = Boolean(
      fb && fb.uid && (
        (method === "GOOGLE" && (!cleanEmail || !fb.email || fb.email === cleanEmail)) ||
        (user.firebaseUid && user.firebaseUid === fb.uid && method === "GOOGLE")
      )
    );
    const uid = matchesFbUser ? String(fb.uid).trim() : "";

    let docId = "";
    if (user.docId && (!user.docId.startsWith("uid_") || matchesFbUser)) {
      docId = makeSafeDocId(user.docId);
    }
    if (!docId) {
      if (uid) docId = makeSafeDocId("uid_" + uid);
      else if (cleanEmail) docId = makeSafeDocId("em_" + (await sha256Hex(cleanEmail)).slice(0, 24));
      else if (user.phone) docId = makeSafeDocId("ph_" + (await sha256Hex(String(user.phone).replace(/[^\d+]/g, ""))).slice(0, 24));
      else docId = makeSafeDocId("web_" + String(user.id || Date.now()));
    }

    const now = Date.now();
    const payload = {
      docId,
      firebaseUid: uid,
      fullName: String(user.fullName || "Користувач").trim().slice(0, 120),
      email: cleanEmail,
      phone: String(user.phone || "").trim().slice(0, 40),
      region: String(user.region || "UA").trim().slice(0, 16),
      bonusPoints: Math.max(0, Math.round(Number(user.bonusPoints) || 0)),
      hunterBadge: String(user.hunterBadge || "").trim().slice(0, 80),
      authProvider: regMethod,
      lastLoginMethod: method,
      platform: "WEB",
      deviceId: deviceId.slice(0, 128),
      deviceLabel,
      registrationIp: String(user.registrationIp || ip || "").slice(0, 64),
      lastIp: String(ip || user.lastIp || "").slice(0, 64),
      isActive: true,
      banUntilMillis: 0,
      banReason: "",
      blockLinks: false,
      blockDevice: false,
      blockIp: false,
      createdAtMillis: Math.round(Number(user.createdAt) || now),
      lastLoginAtMillis: now
    };

    const token = await getValidIdToken();
    try {
      if (isAdminSignedIn() || (token && uid)) {
        const patchFields = {
          fullName: payload.fullName,
          email: payload.email,
          phone: payload.phone,
          region: payload.region,
          bonusPoints: payload.bonusPoints,
          hunterBadge: payload.hunterBadge,
          lastLoginMethod: payload.lastLoginMethod,
          platform: "WEB",
          deviceId: payload.deviceId,
          deviceLabel: payload.deviceLabel,
          lastIp: payload.lastIp,
          lastLoginAtMillis: payload.lastLoginAtMillis
        };
        const mask = Object.keys(patchFields).map((k) => `updateMask.fieldPaths=${encodeURIComponent(k)}`).join("&");
        const getRes = await fetch(`${FIRESTORE_BASE}/portal_users/${encodeURIComponent(docId)}`, { headers: authHeaders(token) });
        if (getRes.ok) {
          const patchRes = await fetch(`${FIRESTORE_BASE}/portal_users/${encodeURIComponent(docId)}?${mask}`, {
            method: "PATCH",
            headers: authHeaders(token),
            body: JSON.stringify({ fields: toFsFields(patchFields) })
          });
          if (!patchRes.ok) console.warn("portal_users PATCH failed:", patchRes.status);
          return { docId, ip, deviceId, deviceLabel, firebaseUid: uid, ok: patchRes.ok };
        }
      }
      const postRes = await fetch(`${FIRESTORE_BASE}/portal_users?documentId=${encodeURIComponent(docId)}`, {
        method: "POST",
        headers: authHeaders(token),
        body: JSON.stringify({ fields: toFsFields(payload) })
      });
      if (!postRes.ok && postRes.status !== 409) {
        console.warn("portal_users POST failed:", postRes.status, await postRes.text().catch(() => ""));
      }
      return { docId, ip, deviceId, deviceLabel, firebaseUid: uid, ok: postRes.ok || postRes.status === 409 };
    } catch (e) {
      console.warn("portal_users sync error:", e);
    }
    return { docId, ip, deviceId, deviceLabel, firebaseUid: uid, ok: false };
  }

  /* ---- Admin Cloud APIs (strictly requires verified waveyaro@gmail.com token) ---- */
  async function adminListUsers() {
    const token = await getValidIdToken();
    if (!token || !isAdminSignedIn()) return { ok: false, needAdminAuth: true, users: [] };
    try {
      const res = await fetch(`${FIRESTORE_BASE}/portal_users?pageSize=300`, {
        headers: authHeaders(token),
        cache: "no-store"
      });
      if (res.status === 401 || res.status === 403) {
        return { ok: false, needAdminAuth: true, error: "Потрібен вхід адміністратора Google (waveyaro@gmail.com)", users: [] };
      }
      if (!res.ok) return { ok: false, error: `HTTP ${res.status}`, users: [] };
      const data = await res.json();
      const users = (data.documents || []).map(fromFsDoc).filter(Boolean).map((d) => ({
        id: d.docId,
        docId: d.docId,
        firebaseUid: d.firebaseUid || "",
        fullName: d.fullName || "Користувач",
        email: d.email || "",
        phone: d.phone || "",
        region: d.region || "UA",
        bonusPoints: Number(d.bonusPoints) || 0,
        hunterBadge: d.hunterBadge || "",
        authProvider: d.authProvider || "EMAIL_PHONE",
        lastLoginMethod: d.lastLoginMethod || d.authProvider || "EMAIL_PHONE",
        platform: d.platform || "UNKNOWN",
        deviceId: d.deviceId || "",
        deviceLabel: d.deviceLabel || "",
        registrationIp: d.registrationIp || "",
        lastIp: d.lastIp || "",
        isActive: d.isActive !== false,
        banUntilMillis: Number(d.banUntilMillis) || 0,
        banReason: d.banReason || "",
        blockLinks: Boolean(d.blockLinks),
        blockDevice: Boolean(d.blockDevice),
        blockIp: Boolean(d.blockIp),
        createdAt: Number(d.createdAtMillis) || 0,
        lastLoginAt: Number(d.lastLoginAtMillis) || 0,
        _fromCloud: true
      }));
      users.sort((a, b) => (b.lastLoginAt || b.createdAt || 0) - (a.lastLoginAt || a.createdAt || 0));
      return { ok: true, users };
    } catch (e) {
      return { ok: false, error: String(e && e.message || e), users: [] };
    }
  }

  async function adminUpdateUserProfile(user, updates) {
    const token = await getValidIdToken();
    if (!token || !isAdminSignedIn() || !user || !user.docId) return { ok: false };
    const patch = {
      docId: user.docId,
      fullName: String(updates.fullName || user.fullName || "Користувач").slice(0, 120),
      email: String(updates.email !== undefined ? updates.email : (user.email || "")).trim().toLowerCase().slice(0, 160),
      phone: String(updates.phone !== undefined ? updates.phone : (user.phone || "")).trim().slice(0, 40),
      region: String(updates.region || user.region || "UA").slice(0, 16),
      bonusPoints: Math.max(0, Math.round(Number(updates.bonusPoints) || 0)),
      hunterBadge: String(updates.hunterBadge || "").trim().slice(0, 80),
      authProvider: user.authProvider || "EMAIL_PHONE",
      isActive: user.isActive !== false
    };
    const mask = Object.keys(patch).map((k) => `updateMask.fieldPaths=${encodeURIComponent(k)}`).join("&");
    const res = await fetch(`${FIRESTORE_BASE}/portal_users/${encodeURIComponent(user.docId)}?${mask}`, {
      method: "PATCH",
      headers: authHeaders(token),
      body: JSON.stringify({ fields: toFsFields(patch) })
    });
    return { ok: res.ok };
  }

  async function writeBlockEntry(token, rawKey, kind, ownerDocId, active, blockedUntilMillis, blockLinks, reason) {
    const hash = await sha256Hex(rawKey);
    if (!active) {
      await fetch(`${FIRESTORE_BASE}/blocked_access/${hash}`, {
        method: "DELETE",
        headers: authHeaders(token)
      }).catch(() => {});
      return;
    }
    const fields = toFsFields({
      active: true,
      blockedUntilMillis: Math.max(0, Math.round(Number(blockedUntilMillis) || 0)),
      blockLinks: blockLinks !== false,
      reason: String(reason || "").trim().slice(0, 400),
      kind,
      ownerDocId: String(ownerDocId || "").slice(0, 128)
    });
    await fetch(`${FIRESTORE_BASE}/blocked_access/${hash}`, {
      method: "PATCH",
      headers: authHeaders(token),
      body: JSON.stringify({ fields })
    });
  }

  async function adminModerateUser(user, opts) {
    const token = await getValidIdToken();
    if (!token || !isAdminSignedIn()) return { ok: false, error: "Потрібен вхід адміністратора Google." };
    const docId = user.docId || makeSafeDocId(user.id);
    const isUnban = Boolean(opts.allowLogin) && (!opts.banUntilMillis || Number(opts.banUntilMillis) <= 0);
    const banUntilMillis = isUnban ? 0 : Math.round(Number(opts.banUntilMillis) || 0);
    const isActive = isUnban ? true : Boolean(opts.allowLogin);
    const blockLinks = !isUnban && opts.blockLinks !== false;
    const blockDevice = !isUnban && Boolean(opts.blockDevice);
    const blockIp = !isUnban && Boolean(opts.blockIp);
    const reason = isUnban ? "" : String(opts.reason || "").trim().slice(0, 400);

    const patch = {
      docId,
      fullName: String(user.fullName || "Користувач").slice(0, 120),
      authProvider: user.authProvider || "EMAIL_PHONE",
      isActive,
      banUntilMillis,
      banReason: reason,
      blockLinks,
      blockDevice,
      blockIp
    };
    const mask = Object.keys(patch).map((k) => `updateMask.fieldPaths=${encodeURIComponent(k)}`).join("&");
    const res = await fetch(`${FIRESTORE_BASE}/portal_users/${encodeURIComponent(docId)}?${mask}`, {
      method: "PATCH",
      headers: authHeaders(token),
      body: JSON.stringify({ fields: toFsFields(patch) })
    });
    if (!res.ok) return { ok: false, error: `HTTP ${res.status}` };

    const targets = [];
    if (user.email) targets.push({ key: "acct:" + String(user.email).trim().toLowerCase(), kind: "ACCOUNT", active: !isUnban });
    if (user.phone) targets.push({ key: "acct:" + String(user.phone).replace(/[^\d+]/g, ""), kind: "ACCOUNT", active: !isUnban });
    if (user.firebaseUid) targets.push({ key: "acct:uid:" + String(user.firebaseUid).trim(), kind: "ACCOUNT", active: !isUnban });
    if (user.deviceId) targets.push({ key: "dev:" + String(user.deviceId).trim(), kind: "DEVICE", active: blockDevice });
    if (user.lastIp) targets.push({ key: "ip:" + String(user.lastIp).trim().toLowerCase(), kind: "IP", active: blockIp });
    if (user.registrationIp && user.registrationIp !== user.lastIp) {
      targets.push({ key: "ip:" + String(user.registrationIp).trim().toLowerCase(), kind: "IP", active: blockIp });
    }

    await Promise.all(targets.map((t) =>
      writeBlockEntry(token, t.key, t.kind, docId, t.active, banUntilMillis, blockLinks, reason)
    ));
    return { ok: true, isActive, banUntilMillis, banReason: reason, blockLinks, blockDevice, blockIp };
  }

  async function adminDeleteUser(user) {
    const token = await getValidIdToken();
    if (!token || !isAdminSignedIn() || !user || !user.docId) return { ok: false };
    await adminModerateUser(user, { allowLogin: true, banUntilMillis: 0 }).catch(() => {});
    const res = await fetch(`${FIRESTORE_BASE}/portal_users/${encodeURIComponent(user.docId)}`, {
      method: "DELETE",
      headers: authHeaders(token)
    });
    return { ok: res.ok };
  }

  // Run lightweight access guard check on page load (never blocks viewing content!)
  setTimeout(() => { checkAccessBlocked({}).catch(() => {}); }, 800);

  window.YaHalyavaCloudUsers = {
    ADMIN_EMAIL,
    FIRESTORE_BASE,
    getValidIdToken,
    getOrCreateDeviceId,
    getDeviceLabel,
    fetchPublicIp,
    sha256Hex,
    signInWithGoogleIdToken,
    isAdminSignedIn,
    readFbSession,
    signOutFirebase: () => saveFbSession(null),
    checkAccessBlocked,
    isBlocked: isGuardActive,
    isLinksBlocked,
    getGuardState: () => guardState,
    formatRemaining,
    buildBlockMessage,
    syncUserToCloud,
    adminListUsers,
    adminUpdateUserProfile,
    adminModerateUser,
    adminDeleteUser
  };
})();
