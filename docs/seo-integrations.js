/* YaHalyava Web Integrations — Google Tag / GA4 helper (Chrome 109 / Win7 safe) */
(function () {
  "use strict";

  var CONFIG = {
    googleTagId: "",
    ga4MeasurementId: "G-PJ8YLZ4D4E"
  };

  function isValidGa4Id(id) {
    return /^G-[A-Z0-9]{6,15}$/.test(String(id || "").trim().toUpperCase());
  }

  function isValidGtmId(id) {
    return /^GTM-[A-Z0-9]{5,15}$/.test(String(id || "").trim().toUpperCase());
  }

  function hasTagScript(tagId) {
    try {
      return !!document.querySelector('script[src*="id=' + tagId + '"]');
    } catch (e) {
      return false;
    }
  }

  var gtmId = String(CONFIG.googleTagId || "").trim().toUpperCase();
  var gaId = String(CONFIG.ga4MeasurementId || "").trim().toUpperCase();
  var enabled = false;

  if (isValidGtmId(gtmId)) {
    enabled = true;
    window.dataLayer = window.dataLayer || [];
    if (typeof window.gtag !== "function") {
      window.gtag = function () { window.dataLayer.push(arguments); };
      window.gtag("js", new Date());
    }
    if (!hasTagScript(gtmId)) {
      var sGtm = document.createElement("script");
      sGtm.async = true;
      sGtm.src = "https://www.googletagmanager.com/gtm.js?id=" + encodeURIComponent(gtmId);
      (document.head || document.documentElement).appendChild(sGtm);
    }
  }

  if (isValidGa4Id(gaId)) {
    enabled = true;
    window.dataLayer = window.dataLayer || [];
    if (typeof window.gtag !== "function") {
      window.gtag = function () { window.dataLayer.push(arguments); };
      window.gtag("js", new Date());
    }
    if (!window.__yhGa4Configured) {
      window.gtag("config", gaId, {
        anonymize_ip: true,
        send_page_view: true
      });
      window.__yhGa4Configured = true;
    }
    if (!hasTagScript(gaId)) {
      var sGa = document.createElement("script");
      sGa.async = true;
      sGa.src = "https://www.googletagmanager.com/gtag/js?id=" + encodeURIComponent(gaId);
      (document.head || document.documentElement).appendChild(sGa);
    }
  }

  window.YaHalyavaGA = {
    enabled: enabled,
    googleTagId: isValidGtmId(gtmId) ? gtmId : "",
    measurementId: isValidGa4Id(gaId) ? gaId : "",
    event: function (name, params) {
      if (!enabled || typeof window.gtag !== "function") return;
      try {
        window.gtag("event", String(name || "custom_event").slice(0, 40), params || {});
      } catch (e) {}
    }
  };
})();
