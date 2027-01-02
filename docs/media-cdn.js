/* YaHalyava Free Media CDN (Cloudinary unsigned upload + Cloudinary/ImageKit auto-optimization, Chrome 109 / Win7 safe) */
(function () {
  "use strict";

  var DOC_PATH = "/media_config/global";
  var FIRESTORE_FALLBACK = "https://firestore.googleapis.com/v1/projects/gen-lang-client-0180690735/databases/ai-studio-android-yahalyav-8c739cee-f8a4-4107-b17c-e111cec345a9/documents";

  var DEFAULTS = {
    provider: "CLOUDINARY",
    cloudinaryCloudName: "",
    cloudinaryUploadPreset: "",
    imagekitEndpoint: "",
    autoOptimize: true,
    defaultMaxWidth: 1280
  };

  var cfg = Object.assign({}, DEFAULTS);

  function esc(s) {
    return String(s == null ? "" : s)
      .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;").replace(/'/g, "&#39;");
  }

  function CU() { return window.YaHalyavaCloudUsers || null; }

  function fsBase() {
    var c = CU();
    return (c && c.FIRESTORE_BASE) ? c.FIRESTORE_BASE : FIRESTORE_FALLBACK;
  }

  function fromFsDoc(doc) {
    if (!doc || !doc.fields) return null;
    var out = {};
    Object.keys(doc.fields).forEach(function (k) {
      var c = doc.fields[k];
      if (!c) return;
      if ("stringValue" in c) out[k] = c.stringValue;
      else if ("booleanValue" in c) out[k] = c.booleanValue;
      else if ("integerValue" in c) out[k] = Number(c.integerValue);
      else if ("doubleValue" in c) out[k] = Number(c.doubleValue);
    });
    return out;
  }

  function toFsFields(obj) {
    var f = {};
    Object.keys(obj).forEach(function (k) {
      var v = obj[k];
      if (v === undefined || v === null) return;
      if (typeof v === "boolean") f[k] = { booleanValue: v };
      else if (typeof v === "number") f[k] = Number.isInteger(v) ? { integerValue: String(v) } : { doubleValue: v };
      else if (v instanceof Date) f[k] = { timestampValue: v.toISOString() };
      else f[k] = { stringValue: String(v) };
    });
    return { fields: f };
  }

  function cleanCloudName(raw) {
    return String(raw || "").trim().toLowerCase().replace(/[^a-z0-9_-]/g, "").slice(0, 64);
  }

  function cleanPreset(raw) {
    return String(raw || "").trim().replace(/[^A-Za-z0-9_-]/g, "").slice(0, 80);
  }

  function cleanImageKitEndpoint(raw) {
    var t = String(raw || "").trim();
    if (!t) return "";
    if (!/^https:\/\/ik\.imagekit\.io\/[A-Za-z0-9_/-]+/i.test(t)) return "";
    return t.replace(/\/+$/, "").slice(0, 200);
  }

  function isCloudinaryReady() {
    return cfg.provider === "CLOUDINARY" &&
      cleanCloudName(cfg.cloudinaryCloudName).length > 0 &&
      cleanPreset(cfg.cloudinaryUploadPreset).length > 0;
  }

  // Automatically optimize Cloudinary and ImageKit image URLs for speed (WebP/AVIF + compression + resize)
  function optimizeUrl(rawUrl, maxWidth) {
    var u = String(rawUrl || "").trim();
    if (!u || !/^https:\/\//i.test(u) || !cfg.autoOptimize) return u;
    var w = Math.max(640, Math.min(1920, Number(maxWidth || cfg.defaultMaxWidth) || 1280));

    // Cloudinary transform injection
    if (/^https:\/\/res\.cloudinary\.com\/[^/]+\/image\/upload\//i.test(u)) {
      if (/\/image\/upload\/[^/]*f_auto/i.test(u)) return u;
      return u.replace(/\/image\/upload\//i, "/image/upload/f_auto,q_auto,w_" + w + ",c_limit/");
    }

    // ImageKit transform query param
    if (/^https:\/\/ik\.imagekit\.io\//i.test(u)) {
      if (/[?&]tr=/i.test(u)) return u;
      return u + (u.indexOf("?") === -1 ? "?" : "&") + "tr=w-" + w + ",q-82,f-auto";
    }

    return u;
  }

  async function loadConfig() {
    try {
      var res = await fetch(fsBase() + DOC_PATH, { method: "GET", cache: "no-store" });
      if (!res.ok) return cfg;
      var parsed = fromFsDoc(await res.json());
      if (parsed) cfg = Object.assign({}, DEFAULTS, parsed);
    } catch (e) {}
    return cfg;
  }

  async function saveConfigAdmin(nextObj) {
    var cu = CU();
    var token = cu && cu.getValidIdToken ? await cu.getValidIdToken() : "";
    if (!token) throw new Error("Увійдіть через Google waveyaro@gmail.com у вкладці «Користувачі».");
    var nowMs = Date.now();
    var provider = String(nextObj.provider || "CLOUDINARY").toUpperCase();
    if (["CLOUDINARY", "GITHUB", "URL_ONLY"].indexOf(provider) === -1) provider = "CLOUDINARY";
    var payload = {
      provider: provider,
      cloudinaryCloudName: cleanCloudName(nextObj.cloudinaryCloudName),
      cloudinaryUploadPreset: cleanPreset(nextObj.cloudinaryUploadPreset),
      imagekitEndpoint: cleanImageKitEndpoint(nextObj.imagekitEndpoint),
      autoOptimize: !!nextObj.autoOptimize,
      defaultMaxWidth: Math.max(640, Math.min(1920, Math.round(Number(nextObj.defaultMaxWidth) || 1280))),
      updatedAtMillis: nowMs,
      updatedAt: new Date(nowMs - 500)
    };
    var res = await fetch(fsBase() + DOC_PATH, {
      method: "PATCH",
      headers: {
        "Content-Type": "application/json",
        Authorization: "Bearer " + token
      },
      body: JSON.stringify(toFsFields(payload))
    });
    if (!res.ok) {
      var txt = "";
      try { txt = await res.text(); } catch (e) {}
      throw new Error("HTTP " + res.status + ": " + txt.slice(0, 140));
    }
    cfg = Object.assign({}, DEFAULTS, payload);
    return cfg;
  }

  async function uploadToCloudinary(blobOrFile) {
    var cloudName = cleanCloudName(cfg.cloudinaryCloudName);
    var preset = cleanPreset(cfg.cloudinaryUploadPreset);
    if (!cloudName || !preset) {
      throw new Error("CLOUDINARY_NOT_CONFIGURED");
    }
    var fd = new FormData();
    fd.append("file", blobOrFile);
    fd.append("upload_preset", preset);
    fd.append("folder", "yahalyava/banners");

    var endpoint = "https://api.cloudinary.com/v1_1/" + encodeURIComponent(cloudName) + "/image/upload";
    var res = await fetch(endpoint, { method: "POST", body: fd });
    var data = {};
    try { data = await res.json(); } catch (e) {}
    if (!res.ok || !data.secure_url) {
      var msg = (data && data.error && data.error.message) ? data.error.message : ("HTTP " + res.status);
      throw new Error("Cloudinary: " + msg);
    }
    return optimizeUrl(data.secure_url, cfg.defaultMaxWidth);
  }

  function renderAdminCard(container) {
    if (!container) return;
    var ready = isCloudinaryReady();
    var statusText = ready
      ? "Cloudinary підключено (" + esc(cfg.cloudinaryCloudName) + ") — ліміти GitHub не витрачаються."
      : "Зараз використовується GitHub. Вкажіть Cloudinary, щоб завантажувати картинки без витрати лімітів GitHub.";

    container.innerHTML =
      '<div class="admin-row-card is-column" style="padding:12px;margin-bottom:10px;border:1px solid rgba(0,112,186,0.3);background:var(--surface-alt,rgba(0,112,186,0.04));">' +
      '<div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:6px;">' +
      '<strong>Хмарні зображення та швидкість (Cloudinary / ImageKit)</strong>' +
      '<span style="font-size:0.78em;font-weight:700;padding:2px 8px;border-radius:999px;background:' + (ready ? "rgba(0,137,123,0.16);color:#00695C" : "rgba(255,152,0,0.16);color:#E65100") + ';">' +
      (ready ? "CDN активний" : "GitHub режим") +
      '</span></div>' +
      '<p style="margin:6px 0 8px;font-size:0.82em;opacity:0.88;line-height:1.45;">' + statusText + '</p>' +
      '<div id="yhMediaErr" class="empty-inline-hint" style="display:none;border-color:rgba(255,87,34,0.6);margin-bottom:8px;"></div>' +
      '<div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(175px,1fr));gap:8px;">' +
      '<label style="font-size:0.82em;">Куди завантажувати' +
      '<select id="yhMediaProvider" class="admin-inline-input" style="width:100%;margin-top:3px;">' +
      '<option value="CLOUDINARY"' + (cfg.provider === "CLOUDINARY" ? " selected" : "") + '>Cloudinary (безкоштовний CDN)</option>' +
      '<option value="GITHUB"' + (cfg.provider === "GITHUB" ? " selected" : "") + '>GitHub (docs/assets/)</option>' +
      '<option value="URL_ONLY"' + (cfg.provider === "URL_ONLY" ? " selected" : "") + '>Тільки https:// посилання</option>' +
      '</select></label>' +
      '<label style="font-size:0.82em;">Cloudinary Cloud Name<input type="text" id="yhMediaCloud" class="admin-inline-input" style="width:100%;margin-top:3px;" placeholder="напр. dxy123abc" value="' + esc(cfg.cloudinaryCloudName) + '" /></label>' +
      '<label style="font-size:0.82em;">Unsigned Upload Preset<input type="text" id="yhMediaPreset" class="admin-inline-input" style="width:100%;margin-top:3px;" placeholder="напр. yh_unsigned" value="' + esc(cfg.cloudinaryUploadPreset) + '" /></label>' +
      '<label style="font-size:0.82em;">ImageKit Endpoint (необов’язково)<input type="url" id="yhMediaIk" class="admin-inline-input" style="width:100%;margin-top:3px;" placeholder="https://ik.imagekit.io/..." value="' + esc(cfg.imagekitEndpoint) + '" /></label>' +
      '<label style="font-size:0.82em;">Макс. ширина фото (px)<input type="number" min="640" max="1920" id="yhMediaMaxW" class="admin-inline-input" style="width:100%;margin-top:3px;" value="' + esc(cfg.defaultMaxWidth) + '" /></label>' +
      '</div>' +
      '<div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;margin-top:10px;">' +
      '<label style="font-size:0.84em;font-weight:700;"><input type="checkbox" id="yhMediaOpt" ' + (cfg.autoOptimize ? "checked" : "") + ' /> Авто-оптимізація швидкості (WebP/AVIF + стиснення)</label>' +
      '<button type="button" class="secondary-btn" id="yhMediaSaveBtn">Зберегти CDN</button>' +
      '</div>' +
      '<p style="margin:6px 0 0;font-size:0.78em;opacity:0.78;line-height:1.4;">Налаштування Cloudinary (без картки): <b>cloudinary.com</b> → Dashboard → скопіюйте <b>Cloud Name</b> → Settings → Upload → Add upload preset → <b>Signing Mode: Unsigned</b> → збережіть.</p>' +
      '</div>';

    var saveBtn = container.querySelector("#yhMediaSaveBtn");
    var errBox = container.querySelector("#yhMediaErr");
    saveBtn.onclick = async function () {
      errBox.style.display = "none";
      saveBtn.disabled = true;
      saveBtn.textContent = "Збереження...";
      try {
        await saveConfigAdmin({
          provider: container.querySelector("#yhMediaProvider").value,
          cloudinaryCloudName: container.querySelector("#yhMediaCloud").value,
          cloudinaryUploadPreset: container.querySelector("#yhMediaPreset").value,
          imagekitEndpoint: container.querySelector("#yhMediaIk").value,
          defaultMaxWidth: container.querySelector("#yhMediaMaxW").value,
          autoOptimize: container.querySelector("#yhMediaOpt").checked
        });
        renderAdminCard(container);
        var toastEl = document.getElementById("toastBanner");
        if (toastEl) {
          toastEl.textContent = "Налаштування CDN збережено!";
          toastEl.hidden = false;
          setTimeout(function () { toastEl.hidden = true; }, 3000);
        }
      } catch (e) {
        errBox.textContent = "Помилка збереження: " + (e && e.message ? e.message : String(e));
        errBox.style.display = "block";
      } finally {
        if (saveBtn) {
          saveBtn.disabled = false;
          saveBtn.textContent = "Зберегти CDN";
        }
      }
    };
  }

  window.YaHalyavaMediaCdn = {
    loadConfig: loadConfig,
    getConfig: function () { return Object.assign({}, cfg); },
    isCloudinaryReady: isCloudinaryReady,
    optimizeUrl: optimizeUrl,
    uploadToCloudinary: uploadToCloudinary,
    renderAdminCard: renderAdminCard
  };

  loadConfig();
})();
