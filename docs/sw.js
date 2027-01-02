/* YaHalyava Service Worker — lightweight offline shell & network-first data (Chrome 109 / Win7 safe) */
var CACHE_VERSION = "yahalyava-static-v28-media-cdn";
var OFFLINE_URL = "./offline.html";
var PRECACHE_URLS = [
  "./",
  "./index.html",
  "./offline.html",
  "./calculators.html",
  "./icon.svg",
  "./manifest.webmanifest",
  "./legal.css",
  "./content-guard.css",
  "./content-guard.js",
  "./growth-hub.css",
  "./growth-hub.js",
  "./web-admin-affiliate.js",
  "./support-hub.css",
  "./support-hub.js",
  "./banner-carousel.css",
  "./media-cdn.js",
  "./banner-carousel.js",
  "./assets/yh-banner-deals-3d.jpg",
  "./assets/yh-banner-support-3d.jpg",
  "./assets/yh-hero-banner.jpg",
  "./assets/yh-banner-light.jpg",
  "./assets/yh-banner-phone.jpg",
  "./assets/yh-banner-chest.jpg",
  "./assets/yh-banner-yarprint.jpg",
  "./seo-integrations.js",
  "./guides/index.html",
  "./guides/faq.html"
];

self.addEventListener("install", function (event) {
  event.waitUntil(
    caches.open(CACHE_VERSION).then(function (cache) {
      var tasks = PRECACHE_URLS.map(function (url) {
        return fetch(url, { cache: "no-cache" }).then(function (res) {
          if (res && res.ok) {
            return cache.put(url, res.clone());
          }
        }).catch(function () {});
      });
      return Promise.all(tasks);
    }).then(function () {
      return self.skipWaiting();
    })
  );
});

self.addEventListener("activate", function (event) {
  event.waitUntil(
    caches.keys().then(function (names) {
      return Promise.all(
        names.map(function (name) {
          if (name !== CACHE_VERSION) {
            return caches.delete(name);
          }
        })
      );
    }).then(function () {
      return self.clients.claim();
    })
  );
});

self.addEventListener("fetch", function (event) {
  var req = event.request;
  if (!req || req.method !== "GET") return;

  var url;
  try {
    url = new URL(req.url);
  } catch (e) {
    return;
  }

  // Never intercept third-party requests (AdSense, Clarity, Cloudflare, Firebase, GitHub raw, etc.)
  if (url.origin !== self.location.origin) return;

  var path = url.pathname || "";
  if (path.indexOf("/push/onesignal/") === 0) return;
  var isGameAsset = path.indexOf("/games/") !== -1;
  var isNavigation = req.mode === "navigate" || (req.headers.get("accept") || "").indexOf("text/html") !== -1;
  var isData = /\.(json|xml|txt)$/i.test(path);

  if (isGameAsset) {
    event.respondWith(
      caches.match(req, { ignoreSearch: true }).then(function (cached) {
        var netFetch = fetch(req).then(function (res) {
          if (res && res.ok) {
            var copy = res.clone();
            caches.open(CACHE_VERSION).then(function (cache) {
              cache.put(req, copy).catch(function () {});
            });
          }
          return res;
        }).catch(function () {
          return cached;
        });
        return cached || netFetch;
      })
    );
    return;
  }

  if (isNavigation || isData) {
    // Network-first so fresh deals, prices, and guides always win when online
    event.respondWith(
      fetch(req, { cache: "no-store" }).then(function (res) {
        if (res && res.ok) {
          var copy = res.clone();
          caches.open(CACHE_VERSION).then(function (cache) {
            cache.put(req, copy).catch(function () {});
          });
        }
        return res;
      }).catch(function () {
        return caches.match(req).then(function (cached) {
          if (cached) return cached;
          if (isNavigation) return caches.match(OFFLINE_URL);
        });
      })
    );
    return;
  }

  // Stale-while-revalidate for local CSS, JS, and images
  event.respondWith(
    caches.match(req).then(function (cached) {
      var networkFetch = fetch(req).then(function (res) {
        if (res && res.ok) {
          var copy = res.clone();
          caches.open(CACHE_VERSION).then(function (cache) {
            cache.put(req, copy).catch(function () {});
          });
        }
        return res;
      }).catch(function () {
        return cached;
      });
      return cached || networkFetch;
    })
  );
});
