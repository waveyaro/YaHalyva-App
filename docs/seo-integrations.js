/* YaHalyava Web Integrations — Google Tag / GA4 helper (Chrome 109 / Win7 safe) */
(function () {
  "use strict";

  var CONFIG = {
    googleTagId: "",
    ga4MeasurementId: "G-PJ8YLZ4D4E",
    oneSignalAppId: "a52377de-8343-4ad9-a7c5-a4975aa619f9"
  };

  function isValidGa4Id(id) {
    return /^G-[A-Z0-9]{6,15}$/.test(String(id || "").trim().toUpperCase());
  }

  function isValidGtmId(id) {
    return /^GTM-[A-Z0-9]{5,15}$/.test(String(id || "").trim().toUpperCase());
  }

  function isValidUuid(id) {
    return /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(String(id || "").trim());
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
  var osId = String(CONFIG.oneSignalAppId || "").trim();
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

  var pushEnabled = false;
  if (isValidUuid(osId) && "serviceWorker" in navigator) {
    pushEnabled = true;
    window.OneSignalDeferred = window.OneSignalDeferred || [];
    window.OneSignalDeferred.push(async function (OneSignal) {
      try {
        await OneSignal.init({
          appId: osId,
          serviceWorkerPath: "push/onesignal/OneSignalSDKWorker.js",
          serviceWorkerParam: { scope: "/push/onesignal/" }
        });
      } catch (e) {}
    });
    if (!document.querySelector('script[src*="OneSignalSDK.page.js"]')) {
      var sOs = document.createElement("script");
      sOs.defer = true;
      sOs.src = "https://cdn.onesignal.com/sdks/web/v16/OneSignalSDK.page.js";
      (document.head || document.documentElement).appendChild(sOs);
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

  window.YaHalyavaPush = {
    enabled: pushEnabled,
    prompt: function () {
      if (!pushEnabled || !window.OneSignalDeferred) return;
      window.OneSignalDeferred.push(function (OneSignal) {
        try {
          if (OneSignal.Slidedown && typeof OneSignal.Slidedown.promptPush === "function") {
            OneSignal.Slidedown.promptPush();
          }
        } catch (e) {}
      });
    }
  };
})();
