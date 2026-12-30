/* YaHalyava Facebook Autopost (Page RSS + Linked Group 1-tap copy) — ES5 / Win7 Chrome 109 compatible */
(function () {
  var SITE_URL = "https://yahalyva.pp.ua";
  var RSS_FB_URL = SITE_URL + "/rss-facebook.xml";
  var STORAGE_KEY = "yahalyava_web_facebook_config";

  var DEFAULT_CONFIG = {
    enabled: false,
    pageUrl: "",
    groupUrl: "",
    defaultHashtags: "#YaHalyava #ХаляваUA #Промокоди",
    includeDeals: true,
    includeAid: true,
    includeYaTech: true,
    includeYaGame: true
  };

  function isValidFacebookUrl(raw) {
    var s = String(raw || "").trim();
    if (!s) return true;
    try {
      var u = new URL(s);
      if (u.protocol !== "https:") return false;
      var host = (u.hostname || "").toLowerCase();
      return (
        host === "facebook.com" ||
        host === "www.facebook.com" ||
        host === "m.facebook.com" ||
        host === "web.facebook.com" ||
        host === "fb.com" ||
        host === "www.fb.com"
      );
    } catch (e) {
      return false;
    }
  }

  function cleanFbUrl(raw) {
    var s = String(raw || "").trim().slice(0, 300);
    if (!s || !isValidFacebookUrl(s)) return "";
    return s;
  }

  function normalizeConfig(raw) {
    var src = raw && typeof raw === "object" ? raw : {};
    return {
      enabled: Boolean(src.enabled),
      pageUrl: cleanFbUrl(src.pageUrl),
      groupUrl: cleanFbUrl(src.groupUrl),
      defaultHashtags: String(src.defaultHashtags != null ? src.defaultHashtags : DEFAULT_CONFIG.defaultHashtags)
        .replace(/[\r\n]+/g, " ")
        .trim()
        .slice(0, 180),
      includeDeals: src.includeDeals !== false,
      includeAid: src.includeAid !== false,
      includeYaTech: src.includeYaTech !== false,
      includeYaGame: src.includeYaGame !== false
    };
  }

  function getConfig() {
    try {
      var raw = localStorage.getItem(STORAGE_KEY);
      if (raw) return normalizeConfig(JSON.parse(raw));
    } catch (e) {}
    return normalizeConfig(DEFAULT_CONFIG);
  }

  function saveConfig(raw) {
    var clean = normalizeConfig(raw);
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(clean));
    } catch (e) {}
    syncSocialLinks(clean);
    return clean;
  }

  function syncSocialLinks(cfg) {
    try {
      var st = window.YaHalyavaStore;
      if (!st || typeof st.upsertInLocal !== "function" || typeof st.removeFromLocal !== "function") return;
      if (typeof st.ensureLocalSeeded === "function" && typeof st.getSocialChannels === "function") {
        st.ensureLocalSeeded("socialChannels", st.getSocialChannels);
      }
      if (cfg.enabled && cfg.pageUrl) {
        st.upsertInLocal("socialChannels", "id", {
          id: "fb_page_yh",
          title: "Facebook — Сторінка YaHalyava",
          subtitle: "Свіжі акції, допомога, YaTech та YaGame",
          channelType: "SHARE_SOCIAL",
          platformKey: "FACEBOOK",
          url: cfg.pageUrl,
          callsOnly: false,
          sortOrder: 3,
          isVisible: true
        });
      } else {
        st.removeFromLocal("socialChannels", "id", "fb_page_yh");
      }
      if (cfg.enabled && cfg.groupUrl) {
        st.upsertInLocal("socialChannels", "id", {
          id: "fb_group_yh",
          title: "Facebook — Група YaHalyava",
          subtitle: "Спільнота, обговорення та бонуси",
          channelType: "CHAT_MESSENGER",
          platformKey: "FACEBOOK",
          url: cfg.groupUrl,
          callsOnly: false,
          sortOrder: 4,
          isVisible: true
        });
      } else {
        st.removeFromLocal("socialChannels", "id", "fb_group_yh");
      }
    } catch (e) {}
  }

  function stripHtml(raw) {
    return String(raw || "")
      .replace(/<[^>]*>/g, " ")
      .replace(/&nbsp;/gi, " ")
      .replace(/&amp;/gi, "&")
      .replace(/&quot;/gi, '"')
      .replace(/&#39;|&apos;/gi, "'")
      .replace(/\s+/g, " ")
      .trim();
  }

  function sectionBadge(section) {
    if (section === "HUMANITARIAN_AID") return "🤝 ГУМАНІТАРНА ДОПОМОГА";
    if (section === "YATECH") return "⚡ YaTech";
    if (section === "YAGAME") return "🎮 YaGame";
    return "🔥 АКЦІЯ";
  }

  function sectionTags(section) {
    if (section === "HUMANITARIAN_AID") return ["#YaHalyava", "#ДопомогаUA", "#ГуманітарнаДопомога", "#YaDopoboga"];
    if (section === "YATECH") return ["#YaHalyava", "#YaTech", "#ТехнікаUA", "#Безпека"];
    if (section === "YAGAME") return ["#YaHalyava", "#YaGame", "#YarovoyGameStudio", "#ІгриUA"];
    return ["#YaHalyava", "#ХаляваUA", "#Промокоди", "#Знижки"];
  }

  function mergeHashtags(baseTags, extraRaw) {
    var seen = {};
    var out = [];
    var pushTag = function (t) {
      var clean = String(t || "").trim();
      if (!clean) return;
      if (clean.charAt(0) !== "#") clean = "#" + clean.replace(/^#+/, "");
      var key = clean.toLowerCase();
      if (seen[key]) return;
      seen[key] = true;
      out.push(clean);
    };
    for (var i = 0; i < baseTags.length; i++) pushTag(baseTags[i]);
    var parts = String(extraRaw || "").split(/\s+/);
    for (var j = 0; j < parts.length; j++) {
      if (parts[j]) pushTag(parts[j]);
    }
    return out.join(" ");
  }

  function detectDealSection(deal) {
    if (!deal) return "DEALS";
    var cat = String(deal.category || "").toUpperCase();
    var sk = String(deal.syncKey || "");
    if (cat === "HUMANITARIAN" || /^(aid_news_|to4ka_aid_)/i.test(sk)) {
      return "HUMANITARIAN_AID";
    }
    return "DEALS";
  }

  function safeHttpsLink(raw) {
    var s = String(raw || "").trim();
    if (!/^https?:\/\//i.test(s)) return "";
    try {
      var u = new URL(s);
      if (u.protocol !== "https:" && u.protocol !== "http:") return "";
      return u.toString();
    } catch (e) {
      return "";
    }
  }

  function dealToItem(deal) {
    var d = deal || {};
    var section = detectDealSection(d);
    var approved = d.isLinkApproved === true ? safeHttpsLink(d.targetUrl) : "";
    return {
      section: section,
      title: String(d.title || "Акція YaHalyava").trim(),
      summary: String(d.summary || "").trim(),
      brandName: String(d.brandName || "").trim(),
      priceLabel: "",
      promoCode: String(d.promoCode || "").trim(),
      expiresAtLabel: String(d.expiresAtLabel || "").trim(),
      isLinkApproved: Boolean(approved),
      approvedUrl: approved,
      link: approved || (SITE_URL + "/")
    };
  }

  function buildYaGameItem() {
    return {
      section: "YAGAME",
      title: "Пригоди на дорогах Києва — YaGame • Передохни!",
      summary: "Власна гра • Pixar Adventure від Yarovoy Game Studio! Грайте безкоштовно прямо на сайті або офлайн у додатку YaHalyava.",
      brandName: "Yarovoy Game Studio",
      priceLabel: "",
      promoCode: "",
      expiresAtLabel: "Безкоштовно • 24/7",
      isLinkApproved: true,
      approvedUrl: SITE_URL + "/games/kyiv-adventure.html",
      link: SITE_URL + "/games/kyiv-adventure.html"
    };
  }

  function formatPost(item, customCfg) {
    var it = item || {};
    var cfg = customCfg ? normalizeConfig(customCfg) : getConfig();
    var section = String(it.section || "DEALS");
    var title = String(it.title || "YaHalyava").trim();
    var lines = [sectionBadge(section), title];

    var summary = stripHtml(it.summary || "").slice(0, 240);
    if (summary && summary.toLowerCase() !== title.toLowerCase()) {
      lines.push("", summary);
    }

    var meta = [];
    if (it.brandName) meta.push("🏪 Партнер: " + String(it.brandName).trim());
    if (it.priceLabel) meta.push("💰 Ціна: " + String(it.priceLabel).trim());
    if (it.promoCode) meta.push("🎟 Промокод: " + String(it.promoCode).trim());
    if (it.expiresAtLabel) meta.push("⏳ Термін: " + String(it.expiresAtLabel).trim());
    if (meta.length) {
      lines.push("", meta.join("\n"));
    }

    if (it.isLinkApproved && it.approvedUrl) {
      lines.push("", "👉 Перехід: " + it.approvedUrl);
    } else if (section === "YAGAME") {
      lines.push("", "👉 Грати безкоштовно: " + (it.link || SITE_URL + "/games/kyiv-adventure.html"));
    } else {
      lines.push("", "👉 Деталі на YaHalyava: " + SITE_URL + "/");
    }

    lines.push("", mergeHashtags(sectionTags(section), cfg.defaultHashtags));
    return lines.join("\n");
  }

  function copyPostText(text) {
    var val = String(text || "");
    if (!val) return;
    if (window.YaHalyavaGuard && typeof window.YaHalyavaGuard.copyPromo === "function") {
      window.YaHalyavaGuard.copyPromo(val);
      return;
    }
    try {
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(val).catch(function () {});
        return;
      }
    } catch (e) {}
    try {
      var ta = document.createElement("textarea");
      ta.value = val;
      ta.style.position = "fixed";
      ta.style.left = "-9999px";
      document.body.appendChild(ta);
      ta.focus();
      ta.select();
      document.execCommand("copy");
      document.body.removeChild(ta);
    } catch (e) {}
  }

  function escapeHtml(raw) {
    return String(raw || "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  function openPostModal(item, notifyFn) {
    var notify = typeof notifyFn === "function" ? notifyFn : function () {};
    var cfg = getConfig();
    var text = formatPost(item, cfg);
    var shareTarget = (item && item.isLinkApproved && item.approvedUrl) ? item.approvedUrl : (SITE_URL + "/");
    var sharerUrl = "https://www.facebook.com/sharer/sharer.php?u=" + encodeURIComponent(shareTarget);
    var menuApi = window.YaHalyavaMenu;

    if (!menuApi || typeof menuApi.openModal !== "function") {
      copyPostText(text);
      window.open(cfg.groupUrl || cfg.pageUrl || sharerUrl, "_blank", "noopener,noreferrer");
      notify("Текст поста скопійовано — вставте його у Facebook!");
      return;
    }

    menuApi.openModal("Пост для Facebook (YaHalyava)", function (body, close) {
      var linkNote = (!cfg.groupUrl && !cfg.pageUrl)
        ? '<p style="margin:0;font-size:0.82em;color:var(--text-muted);">Порада: вкажіть посилання на Сторінку та Групу Facebook у розділі «Адмінка → Налаштування → Facebook», щоб відкривати їх прямо звідси.</p>'
        : "";
      body.innerHTML =
        '<div class="stack-sm">' +
        '<p style="margin:0;font-size:0.86em;color:var(--text-muted);">Готовий текст (можна відредагувати перед публікацією в прив\'язаній Групі або на Сторінці):</p>' +
        '<textarea id="fbPostDraftArea" class="yh-allow-select" rows="9" style="width:100%;font-family:inherit;font-size:0.9em;line-height:1.4;padding:10px 12px;border-radius:12px;border:1px solid var(--outline);background:var(--surface-alt);color:var(--text);">' + escapeHtml(text) + '</textarea>' +
        linkNote +
        '<div class="btn-row" style="flex-wrap:wrap;gap:8px;">' +
        '<button type="button" class="primary-btn" id="fbCopyOnlyBtn">📋 Скопіювати пост</button>' +
        (cfg.groupUrl ? '<button type="button" class="secondary-btn" id="fbCopyGroupBtn">👥 Скопіювати і відкрити Групу</button>' : "") +
        (cfg.pageUrl ? '<button type="button" class="secondary-btn" id="fbCopyPageBtn">📘 Скопіювати і відкрити Сторінку</button>' : "") +
        '<button type="button" class="secondary-btn" id="fbCopySharerBtn">↗ Поділитися (Sharer)</button>' +
        '</div>' +
        '</div>' +
        '<div class="modal-actions"><button type="button" class="secondary-btn" data-close-fb="1">Закрити</button></div>';

      var area = body.querySelector("#fbPostDraftArea");
      var getVal = function () { return area ? area.value : text; };

      body.querySelector("[data-close-fb]").onclick = close;
      body.querySelector("#fbCopyOnlyBtn").onclick = function () {
        copyPostText(getVal());
        notify("Текст поста скопійовано!");
      };
      var grpBtn = body.querySelector("#fbCopyGroupBtn");
      if (grpBtn) {
        grpBtn.onclick = function () {
          copyPostText(getVal());
          window.open(cfg.groupUrl, "_blank", "noopener,noreferrer");
          notify("Скопійовано! Вставте пост у Групу Facebook.");
        };
      }
      var pageBtn = body.querySelector("#fbCopyPageBtn");
      if (pageBtn) {
        pageBtn.onclick = function () {
          copyPostText(getVal());
          window.open(cfg.pageUrl, "_blank", "noopener,noreferrer");
          notify("Скопійовано! Вставте пост на Сторінку Facebook.");
        };
      }
      body.querySelector("#fbCopySharerBtn").onclick = function () {
        copyPostText(getVal());
        window.open(sharerUrl, "_blank", "noopener,noreferrer");
        notify("Текст скопійовано, відкрито Facebook Share.");
      };
    });
  }

  window.YaHalyavaFacebook = {
    RSS_FB_URL: RSS_FB_URL,
    getConfig: getConfig,
    saveConfig: saveConfig,
    isValidFacebookUrl: isValidFacebookUrl,
    formatPost: formatPost,
    copyPostText: copyPostText,
    dealToItem: dealToItem,
    buildYaGameItem: buildYaGameItem,
    openPostModal: openPostModal,
    syncSocialLinks: syncSocialLinks
  };
})();
