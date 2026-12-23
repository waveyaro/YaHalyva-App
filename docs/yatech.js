(() => {
  "use strict";

  const CATALOG_KEY = "yahalyava_yatech_catalog_v1";
  const SETTINGS_KEY = "yahalyava_yatech_settings_v1";
  const FEED_URL = "yatech-catalog.json";

  const TECH_JOKES = [
    "Камера все бачить, інвертор не спить, а єнот шукає найкращу ціну!",
    "Коли у сусідів темрява — у власника EcoFlow чайник, світло і мемчики.",
    "Хороший Wi-Fi пробиває три бетонні стіни. Поганий — здається перед фікусом.",
    "Датчик руху чесно скаже: це злодій чи кіт знову перевіряє холодильник.",
    "Резервне живлення — це коли ти спокійніший за графік відключень.",
    "Найкращий пароль від роутера — не «12345678», а той, що знає лише єнот."
  ];

  const AVAIL_META = {
    IN_STOCK: { label: "В наявності", fun: "Є на складі — хоч зараз у коробку", color: "#00897B" },
    ON_ORDER: { label: "Під замовлення", fun: "Привеземо швидше, ніж кава охолоне", color: "#B45309" },
    ASK: { label: "Уточнюйте", fun: "Наявність і ціна — у чаті за хвилину", color: "#1D4ED8" },
    OUT_OF_STOCK: { label: "Немає в наявності", fun: "Розібрали, як павербанки взимку", color: "#64748B" }
  };

  const CAT_GRADIENTS = {
    video: "linear-gradient(135deg, #0F172A 0%, #0284C7 100%)",
    energy: "linear-gradient(135deg, #064E3B 0%, #F59E0B 100%)",
    alarm: "linear-gradient(135deg, #7F1D1D 0%, #FF5722 100%)",
    access: "linear-gradient(135deg, #1E3A8A 0%, #6366F1 100%)",
    network: "linear-gradient(135deg, #134E4A 0%, #14B8A6 100%)",
    fire: "linear-gradient(135deg, #7C2D12 0%, #EF4444 100%)"
  };

  function scrubSupplier(text) {
    return String(text || "")
      .replace(/https?:\/\/(?:www\.)?viatec\.ua[^\s"'<>)]*/gi, "")
      .replace(/viatec\.ua/gi, "YaTech")
      .replace(/\bviatec\b/gi, "YaTech")
      .replace(/віатек|виатек/gi, "YaTech")
      .replace(/\s{2,}/g, " ")
      .trim();
  }

  function esc(str) {
    return String(str == null ? "" : str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function defaultSettings() {
    return {
      isEnabled: true,
      showPrices: true,
      markupPercent: 0,
      orderTelegram: "yahalyavaua",
      orderPhone: "",
      orderNote: "Офіційний партнерський підбір YaTech • гарантія та консультація",
      draftUntilApproved: true
    };
  }

  function loadSettings() {
    try {
      const raw = JSON.parse(localStorage.getItem(SETTINGS_KEY) || "null");
      if (raw && typeof raw === "object") {
        return Object.assign(defaultSettings(), raw, {
          markupPercent: Math.max(-50, Math.min(300, Number(raw.markupPercent) || 0))
        });
      }
    } catch (_) {}
    return defaultSettings();
  }

  function saveSettings(next) {
    const clean = Object.assign(defaultSettings(), next, {
      markupPercent: Math.max(-50, Math.min(300, Number(next.markupPercent) || 0)),
      orderTelegram: String(next.orderTelegram || "").replace(/^@+/, "").trim(),
      orderPhone: String(next.orderPhone || "").trim(),
      orderNote: scrubSupplier(next.orderNote || "")
    });
    settings = clean;
    try { localStorage.setItem(SETTINGS_KEY, JSON.stringify(clean)); } catch (_) {}
    applyNavVisibility();
    return clean;
  }

  function loadLocalCatalog() {
    try {
      const raw = JSON.parse(localStorage.getItem(CATALOG_KEY) || "null");
      if (raw && Array.isArray(raw.products) && Array.isArray(raw.categories) && Array.isArray(raw.brands)) {
        return raw;
      }
    } catch (_) {}
    return {
      schemaVersion: 1,
      storeName: "YaTech",
      sellerLabel: "YaTech • Партнер YaHalyava",
      updatedAt: "",
      syncMode: "LOCAL_EMPTY",
      categories: [],
      brands: [],
      products: []
    };
  }

  function persistCatalog() {
    try { localStorage.setItem(CATALOG_KEY, JSON.stringify(catalog)); } catch (_) {}
  }

  let settings = loadSettings();
  let catalog = loadLocalCatalog();
  let syncInFlight = false;
  let lastSyncNote = "";
  let jokeIdx = Math.floor(Math.random() * TECH_JOKES.length);
  let viewMode = "all"; // all | categories | brands | instock
  let selectedCatId = "";
  let selectedBrandId = "";
  let searchQuery = "";
  let adminSub = "products"; // products | categories | brands
  let adminProdFilter = "ALL"; // ALL | REVIEW | IN_STOCK | HIDDEN
  let adminSearch = "";

  function applyNavVisibility() {
    const enabled = settings.isEnabled !== false;
    ["railYaTechBtn", "bottomYaTechBtn", "openYaTechHomeBtn"].forEach((id) => {
      const el = document.getElementById(id);
      if (el) el.hidden = !enabled;
    });
  }

  function computeDisplayPrice(basePrice) {
    const num = Number(basePrice);
    if (!Number.isFinite(num) || num <= 0) return null;
    const mult = 1 + (Number(settings.markupPercent) || 0) / 100;
    return Math.max(1, Math.round(num * mult));
  }

  function formatPrice(basePrice) {
    if (!settings.showPrices) return "Ціна за запитом";
    const finalPrice = computeDisplayPrice(basePrice);
    if (!finalPrice) return "Ціна за запитом";
    return finalPrice.toString().replace(/\B(?=(\d{3})+(?!\d))/g, " ") + " грн";
  }

  function getCategory(id) {
    return (catalog.categories || []).find((c) => c.id === id) || null;
  }

  function getBrand(id) {
    return (catalog.brands || []).find((b) => b.id === id) || null;
  }

  function mergeRemoteCatalog(remote) {
    if (!remote || typeof remote !== "object") return 0;
    const prevCats = Array.isArray(catalog.categories) ? catalog.categories : [];
    const prevBrands = Array.isArray(catalog.brands) ? catalog.brands : [];
    const prevProds = Array.isArray(catalog.products) ? catalog.products : [];

    // Merge categories (preserve user edits)
    const catMap = new Map();
    prevCats.forEach((c) => catMap.set(c.id, c));
    (remote.categories || []).forEach((c) => {
      if (!catMap.has(c.id)) {
        catMap.set(c.id, Object.assign({}, c, {
          nameUk: scrubSupplier(c.nameUk || c.nameRu || c.id),
          taglineUk: scrubSupplier(c.taglineUk || ""),
          visible: c.visible !== false
        }));
      }
    });

    // Merge brands (preserve user edits)
    const brandMap = new Map();
    prevBrands.forEach((b) => brandMap.set(b.id, b));
    (remote.brands || []).forEach((b) => {
      if (!brandMap.has(b.id)) {
        brandMap.set(b.id, Object.assign({}, b, {
          name: scrubSupplier(b.name || b.id),
          noteUk: scrubSupplier(b.noteUk || ""),
          visible: b.visible !== false
        }));
      }
    });

    // Merge products (preserve MANUAL and already-reviewed items!)
    const prodMap = new Map();
    prevProds.forEach((p) => prodMap.set(p.id, p));
    let added = 0;
    (remote.products || []).forEach((rp) => {
      if (!rp || !rp.title) return;
      const id = String(rp.id || ("yt_" + rp.title.toLowerCase().slice(0, 16)));
      if (prodMap.has(id)) return;
      added += 1;
      prodMap.set(id, {
        id,
        sku: scrubSupplier(rp.sku || ""),
        title: scrubSupplier(rp.title),
        categoryId: rp.categoryId || "video",
        brandId: rp.brandId || "partner",
        brandName: scrubSupplier(rp.brandName || "YaTech") || "YaTech",
        priceUah: typeof rp.priceUah === "number" && rp.priceUah > 0 ? Math.round(rp.priceUah) : null,
        currency: "UAH",
        availability: AVAIL_META[rp.availability] ? rp.availability : "ASK",
        summary: scrubSupplier(rp.summary || ""),
        description: scrubSupplier(rp.description || ""),
        imageUrl: typeof rp.imageUrl === "string" && !/viatec/i.test(rp.imageUrl) ? rp.imageUrl : "",
        origin: rp.origin === "AUTO" ? "AUTO" : (rp.origin === "MANUAL" ? "MANUAL" : "CURATED"),
        isPublished: rp.origin === "AUTO" ? (settings.draftUntilApproved ? false : true) : Boolean(rp.isPublished),
        isLinkApproved: Boolean(rp.isLinkApproved),
        isFeatured: Boolean(rp.isFeatured)
      });
    });

    catalog = {
      schemaVersion: 1,
      storeName: "YaTech",
      sellerLabel: "YaTech • Партнер YaHalyava",
      updatedAt: remote.updatedAt || new Date().toISOString(),
      syncMode: remote.syncMode || "SYNCED",
      categories: Array.from(catMap.values()).sort((a, b) => (a.sortOrder || 99) - (b.sortOrder || 99)),
      brands: Array.from(brandMap.values()),
      products: Array.from(prodMap.values())
    };
    persistCatalog();
    return added;
  }

  async function syncCatalog(manual, onDone) {
    if (syncInFlight) return;
    syncInFlight = true;
    if (manual) lastSyncNote = "⏳ Оновлюємо каталог YaTech...";
    try {
      const res = await fetch(`${FEED_URL}?t=${Date.now()}`, { cache: "no-store" });
      if (!res.ok) throw new Error("HTTP " + res.status);
      const data = await res.json();
      const added = mergeRemoteCatalog(data);
      lastSyncNote = added > 0
        ? `✓ Оновлено: додано ${added} нових позицій`
        : `✓ Каталог актуальний (${catalog.products.length} товарів, ${catalog.brands.length} брендів)`;
      if (typeof onDone === "function") onDone(true, lastSyncNote);
    } catch (_) {
      lastSyncNote = catalog.products.length > 0
        ? "⚠ Мережа недоступна — показано збережений каталог."
        : "⚠ Не вдалося завантажити каталог. Спробуйте пізніше.";
      if (typeof onDone === "function") onDone(false, lastSyncNote);
    } finally {
      syncInFlight = false;
    }
  }

  function buildOrderUrl(product) {
    const tg = String(settings.orderTelegram || "yahalyavaua").replace(/^@+/, "").trim() || "yahalyavaua";
    const priceText = formatPrice(product.priceUah);
    const skuText = product.sku ? ` (SKU: ${product.sku})` : "";
    const msg = `Вітаю! Цікавить товар у вітрині YaTech:\n${product.title}${skuText}\nБренд: ${product.brandName}\nЦіна: ${priceText}`;
    return `https://t.me/${encodeURIComponent(tg)}?text=${encodeURIComponent(msg)}`;
  }

  function openProductModal(product, ctx) {
    const cat = getCategory(product.categoryId);
    const av = AVAIL_META[product.availability] || AVAIL_META.ASK;
    const grad = CAT_GRADIENTS[product.categoryId] || CAT_GRADIENTS.video;
    const visual = product.imageUrl
      ? `<img src="${esc(product.imageUrl)}" alt="${esc(product.title)}" style="width:100%;height:200px;object-fit:contain;background:#fff;border-radius:14px;" />`
      : `<div style="width:100%;height:170px;border-radius:14px;background:${grad};display:flex;flex-direction:column;align-items:center;justify-content:center;color:#fff;text-align:center;padding:12px;">
          <span style="font-size:44px;line-height:1;">${esc(cat ? cat.emoji : "⚡")}</span>
          <strong style="margin-top:8px;font-size:1.05em;">${esc(product.brandName)}</strong>
          <span style="font-size:0.8em;opacity:0.88;">${esc(cat ? cat.nameUk : "YaTech")}</span>
        </div>`;
    const priceLabel = formatPrice(product.priceUah);
    const orderUrl = buildOrderUrl(product);
    const phoneHtml = settings.orderPhone
      ? `<a class="secondary-btn focusable" href="tel:${esc(settings.orderPhone.replace(/[^\d+]/g, ""))}" style="text-decoration:none;">📞 ${esc(settings.orderPhone)}</a>`
      : "";
    const skuBtn = product.sku
      ? `<button class="secondary-btn focusable" id="ytCopySkuBtn" type="button">📋 SKU: ${esc(product.sku)}</button>`
      : "";
    const adminEditBtn = ctx && ctx.state && ctx.state.isAdminUnlocked
      ? `<button class="secondary-btn focusable" id="ytModalAdminEditBtn" type="button">✏️ Редагувати в Адмінці</button>`
      : "";

    const bodyHtml = `
      ${visual}
      <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;margin-top:12px;">
        <span style="font-size:0.86em;font-weight:700;color:var(--primary,#FF5722);">${esc(product.brandName)} • ${esc(cat ? cat.nameUk : "YaTech")}</span>
        <span style="font-size:0.8em;font-weight:700;padding:4px 10px;border-radius:99px;background:${av.color}1F;color:${av.color};">${esc(av.label)}</span>
      </div>
      <h2 style="margin:8px 0 6px;font-size:1.25em;">${esc(product.title)}</h2>
      <div style="font-size:1.35em;font-weight:800;margin-bottom:4px;">${esc(priceLabel)}</div>
      <div style="font-size:0.84em;color:var(--text-muted);margin-bottom:10px;">${esc(av.fun)}</div>
      ${product.summary ? `<p style="margin:0 0 8px;font-weight:600;">${esc(product.summary)}</p>` : ""}
      ${product.description ? `<p style="margin:0 0 12px;color:var(--text-muted);line-height:1.45;">${esc(product.description)}</p>` : ""}
      <div style="font-size:0.82em;padding:8px 10px;border-radius:10px;background:rgba(0,137,123,0.09);margin-bottom:12px;">
        🛡️ ${esc(settings.orderNote || "Офіційний партнерський підбір YaTech")}
      </div>
      <div class="btn-row" style="flex-wrap:wrap;gap:8px;">
        <a class="primary-btn focusable" href="${esc(orderUrl)}" target="_blank" rel="noopener noreferrer" style="text-decoration:none;">💬 Замовити / Запитати в Telegram ↗</a>
        ${phoneHtml}
        ${skuBtn}
        ${adminEditBtn}
      </div>
      ${!product.isLinkApproved ? `<p style="margin:8px 0 0;font-size:0.8em;color:var(--text-muted);">🔒 Пряме зовнішнє посилання на товар заблоковано до перевірки адміністратором. Заявка йде напряму в YaTech.</p>` : ""}
    `;
    openModal("YaTech • " + product.brandName, bodyHtml);
    document.getElementById("ytCopySkuBtn")?.addEventListener("click", () => {
      try { navigator.clipboard.writeText(product.sku); } catch (_) {}
      if (ctx && ctx.showToast) ctx.showToast("Артикул скопійовано: " + product.sku);
    });
    document.getElementById("ytModalAdminEditBtn")?.addEventListener("click", () => {
      closeModal();
      openProductEditor(product, ctx, () => {
        if (ctx && typeof ctx.rerender === "function") ctx.rerender();
      });
    });
  }

  function openModal(title, bodyHtml) {
    const modal = document.getElementById("adminModal");
    const t = document.getElementById("adminModalTitle");
    const b = document.getElementById("adminModalBody");
    if (!modal || !t || !b) return;
    t.textContent = title;
    b.innerHTML = bodyHtml;
    modal.hidden = false;
  }

  function closeModal() {
    const modal = document.getElementById("adminModal");
    if (modal) modal.hidden = true;
  }

  function createProductCard(product, ctx) {
    const cat = getCategory(product.categoryId);
    const av = AVAIL_META[product.availability] || AVAIL_META.ASK;
    const grad = CAT_GRADIENTS[product.categoryId] || CAT_GRADIENTS.video;
    const card = document.createElement("article");
    card.className = "deal-card focusable";
    card.tabIndex = 0;
    card.style.cursor = "pointer";
    card.innerHTML = `
      <div class="deal-visual" style="background:${grad};position:relative;min-height:132px;display:flex;align-items:center;justify-content:center;color:#fff;overflow:hidden;">
        ${product.imageUrl
          ? `<img src="${esc(product.imageUrl)}" alt="${esc(product.title)}" loading="lazy" style="width:100%;height:132px;object-fit:cover;background:#fff;" />`
          : `<div style="text-align:center;padding:12px;">
              <div style="font-size:36px;line-height:1;">${esc(cat ? cat.emoji : "⚡")}</div>
              <div style="font-weight:800;font-size:0.95em;margin-top:6px;letter-spacing:0.3px;">${esc(product.brandName)}</div>
            </div>`
        }
        ${product.isFeatured ? `<span style="position:absolute;top:8px;left:8px;background:#FFB300;color:#1F1600;font-size:0.72em;font-weight:800;padding:3px 8px;border-radius:99px;">ТОП</span>` : ""}
        <span style="position:absolute;top:8px;right:8px;background:rgba(0,0,0,0.62);color:#fff;font-size:0.7em;font-weight:700;padding:3px 8px;border-radius:99px;">${esc(av.label)}</span>
      </div>
      <div class="deal-body">
        <div class="deal-brand-row" style="display:flex;justify-content:space-between;align-items:center;gap:6px;font-size:0.78em;color:var(--text-muted);">
          <span><strong>${esc(product.brandName)}</strong> • ${esc(cat ? cat.nameUk : "YaTech")}</span>
          ${product.sku ? `<span style="opacity:0.75;">${esc(product.sku)}</span>` : ""}
        </div>
        <h3 class="deal-title" style="margin:6px 0 4px;">${esc(product.title)}</h3>
        <p class="deal-summary" style="margin:0 0 8px;">${esc(product.summary || av.fun)}</p>
        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-top:auto;">
          <strong style="font-size:1.06em;color:var(--primary,#FF5722);">${esc(formatPrice(product.priceUah))}</strong>
          <span style="font-size:0.8em;font-weight:700;color:#00897B;">Детальніше →</span>
        </div>
      </div>
    `;
    const open = () => openProductModal(product, ctx);
    card.addEventListener("click", open);
    card.addEventListener("keydown", (e) => {
      if (e.key === "Enter" || e.key === " ") {
        e.preventDefault();
        open();
      }
    });
    return card;
  }

  function renderStorefront(container, ctx) {
    if (!container) return;
    if (catalog.products.length === 0 && !syncInFlight) {
      syncCatalog(false, () => renderStorefront(container, ctx));
    }

    const visibleCats = (catalog.categories || []).filter((c) => c.visible !== false);
    const visibleBrands = (catalog.brands || []).filter((b) => b.visible !== false);
    const publicProds = (catalog.products || []).filter((p) => p.isPublished !== false);
    const q = searchQuery.trim().toLowerCase();

    const filtered = publicProds.filter((p) => {
      if (viewMode === "instock" && p.availability !== "IN_STOCK") return false;
      if (selectedCatId && p.categoryId !== selectedCatId) return false;
      if (selectedBrandId && p.brandId !== selectedBrandId) return false;
      if (!q) return true;
      const hay = `${p.title} ${p.sku} ${p.brandName} ${p.summary} ${p.description} ${(getCategory(p.categoryId)?.nameUk || "")}`.toLowerCase();
      return hay.includes(q);
    });

    const activeCat = selectedCatId ? getCategory(selectedCatId) : null;
    const activeBrand = selectedBrandId ? getBrand(selectedBrandId) : null;
    const isAdmin = Boolean(ctx && ctx.state && ctx.state.isAdminUnlocked);

    container.innerHTML = `
      <div class="cabinet-card" style="margin-bottom:14px;background:linear-gradient(135deg, rgba(255,87,34,0.12) 0%, rgba(0,137,123,0.12) 100%);border-color:rgba(255,87,34,0.35);">
        <div style="display:flex;justify-content:space-between;align-items:flex-start;flex-wrap:wrap;gap:10px;">
          <div>
            <div style="display:inline-flex;align-items:center;gap:6px;background:#FF5722;color:#fff;font-size:0.75em;font-weight:800;padding:3px 10px;border-radius:99px;margin-bottom:6px;">⚡ ЯTECH • ВІТРИНА ТЕХНІКИ</div>
            <h2 style="margin:0 0 4px;">YaTech — каталог і бренди</h2>
            <p style="margin:0;color:var(--text-muted);font-size:0.93em;">${esc(TECH_JOKES[jokeIdx % TECH_JOKES.length])}</p>
          </div>
          <span class="deal-count-pill">${publicProds.length} товарів • ${visibleBrands.length} брендів</span>
        </div>
        <div class="btn-row" style="flex-wrap:wrap;gap:8px;margin-top:12px;">
          <button class="secondary-btn focusable" id="ytNextJokeBtn" type="button">😄 Ще жарт</button>
          <button class="secondary-btn focusable" id="ytSyncBtn" type="button">🔄 Оновити</button>
          ${isAdmin ? `<button class="primary-btn focusable" id="ytOpenAdminBtn" type="button">🛡️ Керувати YaTech</button>` : ""}
        </div>
        ${lastSyncNote ? `<div style="margin-top:8px;font-size:0.82em;color:var(--text-muted);">${esc(lastSyncNote)}</div>` : ""}
      </div>

      <div class="search-box" style="margin-bottom:10px;">
        <span class="search-icon" aria-hidden="true">🔎</span>
        <input type="search" id="ytSearchInput" class="focusable" value="${esc(searchQuery)}" placeholder="Пошук техніки, моделі, SKU або бренду..." autocomplete="off" />
        ${searchQuery ? `<button class="clear-search-btn focusable" id="ytClearSearchBtn" type="button" aria-label="Очистити">✕</button>` : ""}
      </div>

      <div class="category-chips" style="margin-bottom:12px;">
        <button class="cat-chip focusable ${viewMode === "all" && !selectedCatId && !selectedBrandId ? "is-active" : ""}" data-yt-mode="all" type="button">Усі (${publicProds.length})</button>
        <button class="cat-chip focusable ${viewMode === "categories" ? "is-active" : ""}" data-yt-mode="categories" type="button">📂 Категорії (${visibleCats.length})</button>
        <button class="cat-chip focusable ${viewMode === "brands" ? "is-active" : ""}" data-yt-mode="brands" type="button">🏷️ Бренди (${visibleBrands.length})</button>
        <button class="cat-chip focusable ${viewMode === "instock" ? "is-active" : ""}" data-yt-mode="instock" type="button">✅ В наявності</button>
      </div>

      ${(activeCat || activeBrand) ? `
        <div class="btn-row" style="flex-wrap:wrap;gap:8px;margin-bottom:12px;align-items:center;">
          ${activeCat ? `<span class="deal-count-pill">${esc(activeCat.emoji)} ${esc(activeCat.nameUk)}</span>` : ""}
          ${activeBrand ? `<span class="deal-count-pill">🏷️ ${esc(activeBrand.name)}</span>` : ""}
          <button class="secondary-btn focusable" id="ytResetFilterBtn" type="button">✕ Скинути фільтри</button>
        </div>
      ` : ""}

      <div id="ytMainArea"></div>
    `;

    const mainArea = container.querySelector("#ytMainArea");
    if (viewMode === "categories" && !selectedCatId) {
      const grid = document.createElement("div");
      grid.className = "deals-grid";
      visibleCats.forEach((c) => {
        const count = publicProds.filter((p) => p.categoryId === c.id).length;
        const grad = CAT_GRADIENTS[c.id] || CAT_GRADIENTS.video;
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "cabinet-card focusable";
        btn.style.cssText = "text-align:left;cursor:pointer;padding:0;overflow:hidden;border:1px solid var(--border,rgba(0,0,0,0.08));";
        btn.innerHTML = `
          <div style="background:${grad};color:#fff;padding:14px 16px;display:flex;justify-content:space-between;align-items:center;">
            <span style="font-size:28px;">${esc(c.emoji || "⚡")}</span>
            <span style="background:rgba(255,255,255,0.22);padding:3px 9px;border-radius:99px;font-size:0.78em;font-weight:700;">${count} поз.</span>
          </div>
          <div style="padding:12px 14px;">
            <strong style="display:block;font-size:1.03em;margin-bottom:4px;">${esc(c.nameUk)}</strong>
            <span style="font-size:0.86em;color:var(--text-muted);">${esc(c.taglineUk || "")}</span>
          </div>
        `;
        btn.addEventListener("click", () => {
          selectedCatId = c.id;
          selectedBrandId = "";
          viewMode = "all";
          renderStorefront(container, ctx);
        });
        grid.appendChild(btn);
      });
      mainArea.appendChild(grid);
    } else if (viewMode === "brands" && !selectedBrandId) {
      const grid = document.createElement("div");
      grid.className = "partners-grid";
      visibleBrands.forEach((b) => {
        const count = publicProds.filter((p) => p.brandId === b.id).length;
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "cabinet-card focusable";
        btn.style.cssText = "text-align:left;cursor:pointer;padding:12px 14px;";
        btn.innerHTML = `
          <div style="display:flex;justify-content:space-between;align-items:center;gap:6px;margin-bottom:4px;">
            <strong style="font-size:1.02em;">${esc(b.name)}</strong>
            <span class="deal-count-pill" style="font-size:0.74em;">${count}</span>
          </div>
          <div style="font-size:0.83em;color:var(--text-muted);">${esc(b.noteUk || "Партнерський бренд YaTech")}</div>
        `;
        btn.addEventListener("click", () => {
          selectedBrandId = b.id;
          selectedCatId = "";
          viewMode = "all";
          renderStorefront(container, ctx);
        });
        grid.appendChild(btn);
      });
      mainArea.appendChild(grid);
    } else {
      if (filtered.length === 0) {
        mainArea.innerHTML = `
          <div class="cabinet-card" style="text-align:center;">
            <div style="font-size:34px;margin-bottom:6px;">🦝</div>
            <p style="margin:0 0 6px;"><strong>Нічого не знайдено</strong></p>
            <p style="margin:0 0 12px;color:var(--text-muted);font-size:0.9em;">Єнот усе перерив, але за таким фільтром порожньо. Спробуйте скинути фільтри або змінити запит.</p>
            <button class="secondary-btn focusable" id="ytEmptyResetBtn" type="button">Показати весь каталог</button>
          </div>
        `;
        mainArea.querySelector("#ytEmptyResetBtn")?.addEventListener("click", () => {
          searchQuery = "";
          selectedCatId = "";
          selectedBrandId = "";
          viewMode = "all";
          renderStorefront(container, ctx);
        });
      } else {
        const grid = document.createElement("div");
        grid.className = "deals-grid";
        filtered.forEach((p) => grid.appendChild(createProductCard(p, ctx)));
        mainArea.appendChild(grid);
      }
    }

    container.querySelector("#ytNextJokeBtn")?.addEventListener("click", () => {
      jokeIdx = (jokeIdx + 1) % TECH_JOKES.length;
      renderStorefront(container, ctx);
    });
    container.querySelector("#ytSyncBtn")?.addEventListener("click", () => {
      syncCatalog(true, (_, msg) => {
        if (ctx && ctx.showToast) ctx.showToast(msg);
        renderStorefront(container, ctx);
      });
    });
    container.querySelector("#ytOpenAdminBtn")?.addEventListener("click", () => {
      if (window.YaHalyavaAdmin && typeof window.YaHalyavaAdmin.openTab === "function") {
        ctx.state.nav = "admin";
        window.YaHalyavaAdmin.openTab("yatech");
      }
    });
    container.querySelector("#ytSearchInput")?.addEventListener("input", (e) => {
      searchQuery = e.target.value;
      renderStorefront(container, ctx);
      const inp = container.querySelector("#ytSearchInput");
      if (inp) { inp.focus(); inp.setSelectionRange(searchQuery.length, searchQuery.length); }
    });
    container.querySelector("#ytClearSearchBtn")?.addEventListener("click", () => {
      searchQuery = "";
      renderStorefront(container, ctx);
    });
    container.querySelector("#ytResetFilterBtn")?.addEventListener("click", () => {
      selectedCatId = "";
      selectedBrandId = "";
      renderStorefront(container, ctx);
    });
    container.querySelectorAll("[data-yt-mode]").forEach((btn) => {
      btn.addEventListener("click", () => {
        viewMode = btn.dataset.ytMode;
        if (viewMode === "categories") { selectedCatId = ""; selectedBrandId = ""; }
        if (viewMode === "brands") { selectedBrandId = ""; selectedCatId = ""; }
        renderStorefront(container, ctx);
      });
    });
  }

  function openProductEditor(existing, ctx, onSaved) {
    if (!ctx || !ctx.state || !ctx.state.isAdminUnlocked) return;
    const isNew = !existing;
    const p = existing || {
      id: "yt_man_" + Date.now(),
      sku: "",
      title: "",
      categoryId: (catalog.categories[0] && catalog.categories[0].id) || "video",
      brandId: (catalog.brands[0] && catalog.brands[0].id) || "hikvision",
      brandName: (catalog.brands[0] && catalog.brands[0].name) || "Hikvision",
      priceUah: null,
      availability: "IN_STOCK",
      summary: "",
      description: "",
      imageUrl: "",
      origin: "MANUAL",
      isPublished: true,
      isLinkApproved: true,
      isFeatured: false
    };

    const catOpts = (catalog.categories || []).map((c) =>
      `<option value="${esc(c.id)}" ${p.categoryId === c.id ? "selected" : ""}>${esc(c.emoji)} ${esc(c.nameUk)}</option>`
    ).join("");
    const brandOpts = (catalog.brands || []).map((b) =>
      `<option value="${esc(b.id)}" ${p.brandId === b.id ? "selected" : ""}>${esc(b.name)}</option>`
    ).join("");

    openModal(isNew ? "Новий товар YaTech" : "Редагувати товар YaTech", `
      <form id="ytProdForm" style="display:flex;flex-direction:column;gap:10px;">
        <label class="field-lbl">Назва товару *
          <input class="form-input" name="title" required value="${esc(p.title)}" placeholder="Наприклад: Камера 4 МП IP" />
        </label>
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">
          <label class="field-lbl">Категорія
            <select class="form-input" name="categoryId">${catOpts}</select>
          </label>
          <label class="field-lbl">Бренд
            <select class="form-input" name="brandId">${brandOpts}</select>
          </label>
        </div>
        <div style="display:grid;grid-template-columns:1fr 1fr 1fr;gap:8px;">
          <label class="field-lbl">Базова ціна (грн)
            <input class="form-input" name="priceUah" type="number" min="0" value="${p.priceUah || ""}" placeholder="По запиту" />
          </label>
          <label class="field-lbl">Артикул (SKU)
            <input class="form-input" name="sku" value="${esc(p.sku || "")}" />
          </label>
          <label class="field-lbl">Наявність
            <select class="form-input" name="availability">
              <option value="IN_STOCK" ${p.availability === "IN_STOCK" ? "selected" : ""}>В наявності</option>
              <option value="ON_ORDER" ${p.availability === "ON_ORDER" ? "selected" : ""}>Під замовлення</option>
              <option value="ASK" ${p.availability === "ASK" ? "selected" : ""}>Уточнюйте</option>
              <option value="OUT_OF_STOCK" ${p.availability === "OUT_OF_STOCK" ? "selected" : ""}>Немає</option>
            </select>
          </label>
        </div>
        <label class="field-lbl">Фото (https://...)
          <input class="form-input" name="imageUrl" value="${esc(p.imageUrl || "")}" placeholder="Залиште порожнім для стильної картки" />
        </label>
        <label class="field-lbl">Короткий опис
          <input class="form-input" name="summary" value="${esc(p.summary || "")}" />
        </label>
        <label class="field-lbl">Детальний опис / характеристики
          <textarea class="form-input" name="description" rows="3">${esc(p.description || "")}</textarea>
        </label>
        <div style="display:flex;flex-wrap:wrap;gap:14px;">
          <label style="display:inline-flex;align-items:center;gap:6px;"><input type="checkbox" name="isPublished" ${p.isPublished ? "checked" : ""} /> Опубліковано</label>
          <label style="display:inline-flex;align-items:center;gap:6px;"><input type="checkbox" name="isLinkApproved" ${p.isLinkApproved ? "checked" : ""} /> Схвалено</label>
          <label style="display:inline-flex;align-items:center;gap:6px;"><input type="checkbox" name="isFeatured" ${p.isFeatured ? "checked" : ""} /> ТОП</label>
        </div>
        <div class="btn-row" style="justify-content:flex-end;gap:8px;margin-top:6px;">
          <button class="secondary-btn focusable" id="ytProdCancelBtn" type="button">Скасувати</button>
          <button class="primary-btn focusable" type="submit">💾 Зберегти</button>
        </div>
      </form>
    `);

    document.getElementById("ytProdCancelBtn")?.addEventListener("click", closeModal);
    document.getElementById("ytProdForm")?.addEventListener("submit", (e) => {
      e.preventDefault();
      const fd = new FormData(e.target);
      const title = scrubSupplier(fd.get("title"));
      if (!title) return;
      const brandId = String(fd.get("brandId") || "partner");
      const brandObj = getBrand(brandId);
      const rawPrice = Number(fd.get("priceUah"));
      const img = String(fd.get("imageUrl") || "").trim();
      const saved = {
        id: p.id,
        sku: scrubSupplier(fd.get("sku")),
        title,
        categoryId: String(fd.get("categoryId") || "video"),
        brandId,
        brandName: brandObj ? brandObj.name : "YaTech",
        priceUah: Number.isFinite(rawPrice) && rawPrice > 0 ? Math.round(rawPrice) : null,
        currency: "UAH",
        availability: String(fd.get("availability") || "ASK"),
        summary: scrubSupplier(fd.get("summary")),
        description: scrubSupplier(fd.get("description")),
        imageUrl: /^https?:\/\//i.test(img) && !/viatec/i.test(img) ? img : "",
        origin: isNew ? "MANUAL" : p.origin,
        isPublished: fd.get("isPublished") === "on",
        isLinkApproved: fd.get("isLinkApproved") === "on",
        isFeatured: fd.get("isFeatured") === "on"
      };
      const idx = catalog.products.findIndex((x) => x.id === saved.id);
      if (idx >= 0) catalog.products[idx] = saved;
      else catalog.products.unshift(saved);
      persistCatalog();
      closeModal();
      if (ctx.showToast) ctx.showToast("Товар YaTech збережено!");
      if (typeof onSaved === "function") onSaved();
    });
  }

  function openSimpleEditor(kind, existing, ctx, onSaved) {
    if (!ctx || !ctx.state || !ctx.state.isAdminUnlocked) return;
    const isCat = kind === "category";
    const isNew = !existing;
    const item = existing || (isCat
      ? { id: "cat_" + Date.now(), nameUk: "", emoji: "⚡", taglineUk: "", sortOrder: catalog.categories.length + 1, visible: true }
      : { id: "br_" + Date.now(), name: "", noteUk: "", categories: [], visible: true });

    openModal(
      isCat ? (isNew ? "Нова категорія YaTech" : "Редагувати категорію") : (isNew ? "Новий бренд YaTech" : "Редагувати бренд"),
      `
      <form id="ytSimpleForm" style="display:flex;flex-direction:column;gap:10px;">
        <label class="field-lbl">${isCat ? "Назва категорії *" : "Назва бренду *"}
          <input class="form-input" name="name" required value="${esc(isCat ? item.nameUk : item.name)}" />
        </label>
        ${isCat ? `<label class="field-lbl">Емодзі <input class="form-input" name="emoji" value="${esc(item.emoji || "⚡")}" /></label>` : ""}
        <label class="field-lbl">Короткий опис
          <input class="form-input" name="note" value="${esc(isCat ? (item.taglineUk || "") : (item.noteUk || ""))}" />
        </label>
        <label style="display:inline-flex;align-items:center;gap:6px;"><input type="checkbox" name="visible" ${item.visible !== false ? "checked" : ""} /> Відображати на вітрині</label>
        <div class="btn-row" style="justify-content:flex-end;gap:8px;margin-top:6px;">
          <button class="secondary-btn focusable" id="ytSimpleCancel" type="button">Скасувати</button>
          <button class="primary-btn focusable" type="submit">💾 Зберегти</button>
        </div>
      </form>
      `
    );
    document.getElementById("ytSimpleCancel")?.addEventListener("click", closeModal);
    document.getElementById("ytSimpleForm")?.addEventListener("submit", (e) => {
      e.preventDefault();
      const fd = new FormData(e.target);
      const name = scrubSupplier(fd.get("name"));
      if (!name) return;
      if (isCat) {
        const next = Object.assign({}, item, {
          nameUk: name,
          emoji: String(fd.get("emoji") || "⚡").trim().slice(0, 4),
          taglineUk: scrubSupplier(fd.get("note")),
          visible: fd.get("visible") === "on"
        });
        const idx = catalog.categories.findIndex((c) => c.id === next.id);
        if (idx >= 0) catalog.categories[idx] = next;
        else catalog.categories.push(next);
      } else {
        const next = Object.assign({}, item, {
          name,
          noteUk: scrubSupplier(fd.get("note")),
          visible: fd.get("visible") === "on"
        });
        const idx = catalog.brands.findIndex((b) => b.id === next.id);
        if (idx >= 0) catalog.brands[idx] = next;
        else catalog.brands.push(next);
      }
      persistCatalog();
      closeModal();
      if (ctx.showToast) ctx.showToast("Збережено!");
      if (typeof onSaved === "function") onSaved();
    });
  }

  function renderAdminTab(panel, ctx) {
    if (!panel || !ctx || !ctx.state || !ctx.state.isAdminUnlocked) return;
    if (catalog.products.length === 0 && !syncInFlight) {
      syncCatalog(false, () => renderAdminTab(panel, ctx));
    }

    const total = catalog.products.length;
    const reviewCount = catalog.products.filter((p) => !p.isPublished || !p.isLinkApproved).length;
    const inStockCount = catalog.products.filter((p) => p.availability === "IN_STOCK").length;
    const hiddenCount = catalog.products.filter((p) => !p.isPublished).length;

    const q = adminSearch.trim().toLowerCase();
    const list = catalog.products.filter((p) => {
      if (adminProdFilter === "REVIEW" && p.isPublished && p.isLinkApproved) return false;
      if (adminProdFilter === "IN_STOCK" && p.availability !== "IN_STOCK") return false;
      if (adminProdFilter === "HIDDEN" && p.isPublished) return false;
      if (!q) return true;
      return `${p.title} ${p.sku} ${p.brandName}`.toLowerCase().includes(q);
    });

    panel.innerHTML = `
      <div class="cabinet-card" style="margin-bottom:12px;">
        <h3 style="margin:0 0 8px;">⚡ Керування вітриною YaTech</h3>
        <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(120px,1fr));gap:8px;margin-bottom:12px;">
          <div class="stat-pill"><strong>${total}</strong><small>Товарів</small></div>
          <div class="stat-pill"><strong>${catalog.brands.length}</strong><small>Брендів</small></div>
          <div class="stat-pill"><strong>${catalog.categories.length}</strong><small>Категорій</small></div>
          <div class="stat-pill"><strong>${reviewCount}</strong><small>На перевірці</small></div>
        </div>
        <div style="display:flex;flex-wrap:wrap;gap:14px;align-items:center;margin-bottom:10px;">
          <label style="display:inline-flex;align-items:center;gap:6px;font-weight:600;">
            <input type="checkbox" id="ytSetEnabled" ${settings.isEnabled !== false ? "checked" : ""} /> Показувати YaTech на сайті
          </label>
          <label style="display:inline-flex;align-items:center;gap:6px;font-weight:600;">
            <input type="checkbox" id="ytSetShowPrices" ${settings.showPrices !== false ? "checked" : ""} /> Показувати ціни
          </label>
          <label style="display:inline-flex;align-items:center;gap:6px;">
            <input type="checkbox" id="ytSetDraftAuto" ${settings.draftUntilApproved !== false ? "checked" : ""} /> Автозбір у чернетку
          </label>
        </div>
        <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(160px,1fr));gap:8px;margin-bottom:10px;">
          <label class="field-lbl">Націнка (%)
            <input class="form-input" id="ytSetMarkup" type="number" min="-50" max="300" value="${Number(settings.markupPercent) || 0}" />
          </label>
          <label class="field-lbl">Telegram для заявок
            <input class="form-input" id="ytSetTg" value="${esc(settings.orderTelegram || "")}" placeholder="yahalyavaua" />
          </label>
          <label class="field-lbl">Телефон (необов'язково)
            <input class="form-input" id="ytSetPhone" value="${esc(settings.orderPhone || "")}" placeholder="+380..." />
          </label>
        </div>
        <div class="btn-row" style="flex-wrap:wrap;gap:8px;">
          <button class="primary-btn focusable" id="ytSaveSettingsBtn" type="button">💾 Зберегти налаштування</button>
          <button class="secondary-btn focusable" id="ytAdminSyncBtn" type="button">🔄 Оновити каталог зараз</button>
          <button class="secondary-btn focusable" id="ytApproveAllBtn" type="button">✓ Схвалити всі товари</button>
        </div>
        ${lastSyncNote ? `<div style="margin-top:8px;font-size:0.82em;color:var(--text-muted);">${esc(lastSyncNote)}</div>` : ""}
      </div>

      <div class="category-chips" style="margin-bottom:10px;">
        <button class="cat-chip focusable ${adminSub === "products" ? "is-active" : ""}" data-yt-asub="products" type="button">Товари (${total})</button>
        <button class="cat-chip focusable ${adminSub === "categories" ? "is-active" : ""}" data-yt-asub="categories" type="button">Категорії (${catalog.categories.length})</button>
        <button class="cat-chip focusable ${adminSub === "brands" ? "is-active" : ""}" data-yt-asub="brands" type="button">Бренди (${catalog.brands.length})</button>
      </div>
      <div id="ytAdminSubArea"></div>
    `;

    panel.querySelector("#ytSaveSettingsBtn")?.addEventListener("click", () => {
      saveSettings({
        isEnabled: panel.querySelector("#ytSetEnabled").checked,
        showPrices: panel.querySelector("#ytSetShowPrices").checked,
        draftUntilApproved: panel.querySelector("#ytSetDraftAuto").checked,
        markupPercent: Number(panel.querySelector("#ytSetMarkup").value) || 0,
        orderTelegram: panel.querySelector("#ytSetTg").value,
        orderPhone: panel.querySelector("#ytSetPhone").value,
        orderNote: settings.orderNote
      });
      if (ctx.showToast) ctx.showToast("Налаштування YaTech збережено!");
      renderAdminTab(panel, ctx);
    });
    panel.querySelector("#ytAdminSyncBtn")?.addEventListener("click", () => {
      syncCatalog(true, (_, msg) => {
        if (ctx.showToast) ctx.showToast(msg);
        renderAdminTab(panel, ctx);
      });
    });
    panel.querySelector("#ytApproveAllBtn")?.addEventListener("click", () => {
      catalog.products = catalog.products.map((p) => Object.assign({}, p, { isPublished: true, isLinkApproved: true }));
      persistCatalog();
      if (ctx.showToast) ctx.showToast("Усі товари YaTech схвалено!");
      renderAdminTab(panel, ctx);
    });
    panel.querySelectorAll("[data-yt-asub]").forEach((b) => {
      b.addEventListener("click", () => {
        adminSub = b.dataset.ytAsub;
        renderAdminTab(panel, ctx);
      });
    });

    const sub = panel.querySelector("#ytAdminSubArea");
    if (adminSub === "products") {
      sub.innerHTML = `
        <div class="btn-row" style="flex-wrap:wrap;gap:8px;margin-bottom:10px;align-items:center;">
          <button class="primary-btn focusable" id="ytAddProdBtn" type="button">+ Додати товар</button>
          <input class="form-input" id="ytAdminSearch" value="${esc(adminSearch)}" placeholder="Пошук за назвою, SKU, брендом..." style="flex:1;min-width:180px;" />
        </div>
        <div class="category-chips" style="margin-bottom:10px;">
          <button class="cat-chip focusable ${adminProdFilter === "ALL" ? "is-active" : ""}" data-yt-pf="ALL" type="button">Усі (${total})</button>
          <button class="cat-chip focusable ${adminProdFilter === "REVIEW" ? "is-active" : ""}" data-yt-pf="REVIEW" type="button">🔒 На перевірці (${reviewCount})</button>
          <button class="cat-chip focusable ${adminProdFilter === "IN_STOCK" ? "is-active" : ""}" data-yt-pf="IN_STOCK" type="button">В наявності (${inStockCount})</button>
          <button class="cat-chip focusable ${adminProdFilter === "HIDDEN" ? "is-active" : ""}" data-yt-pf="HIDDEN" type="button">Приховані (${hiddenCount})</button>
        </div>
        <div id="ytAdminList" style="display:flex;flex-direction:column;gap:8px;"></div>
      `;
      sub.querySelector("#ytAddProdBtn")?.addEventListener("click", () => openProductEditor(null, ctx, () => renderAdminTab(panel, ctx)));
      sub.querySelector("#ytAdminSearch")?.addEventListener("input", (e) => {
        adminSearch = e.target.value;
        renderAdminTab(panel, ctx);
        const inp = panel.querySelector("#ytAdminSearch");
        if (inp) { inp.focus(); inp.setSelectionRange(adminSearch.length, adminSearch.length); }
      });
      sub.querySelectorAll("[data-yt-pf]").forEach((b) => {
        b.addEventListener("click", () => { adminProdFilter = b.dataset.ytPf; renderAdminTab(panel, ctx); });
      });

      const listEl = sub.querySelector("#ytAdminList");
      list.forEach((p) => {
        const row = document.createElement("div");
        row.className = "cabinet-card";
        row.style.cssText = "padding:10px 12px;display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;";
        row.innerHTML = `
          <div style="flex:1;min-width:200px;">
            <strong>${esc(p.title)}</strong>
            <div style="font-size:0.8em;color:var(--text-muted);margin-top:2px;">
              ${esc(p.brandName)} • ${esc(formatPrice(p.priceUah))} • ${p.origin === "AUTO" ? "🤖 Авто" : p.origin === "MANUAL" ? "✍️ Ручний" : "⭐ Базовий"}
              • ${p.isPublished ? "🟢 Увімк." : "⚪ Чернетка"}
              • ${p.isLinkApproved ? "✓ Перевірено" : "🔒 На перевірці"}
            </div>
          </div>
          <div class="btn-row" style="flex-wrap:wrap;gap:6px;">
            <button class="secondary-btn focusable" data-yt-act="approve" type="button">${p.isLinkApproved ? "🔒" : "✓ Схвалити"}</button>
            <button class="secondary-btn focusable" data-yt-act="toggle" type="button">${p.isPublished ? "Приховати" : "Показати"}</button>
            <button class="secondary-btn focusable" data-yt-act="edit" type="button">✏️ Ред.</button>
            <button class="secondary-btn focusable" data-yt-act="del" type="button">🗑️</button>
          </div>
        `;
        row.querySelector('[data-yt-act="approve"]').addEventListener("click", () => {
          p.isLinkApproved = !p.isLinkApproved;
          if (p.isLinkApproved) p.isPublished = true;
          persistCatalog();
          renderAdminTab(panel, ctx);
        });
        row.querySelector('[data-yt-act="toggle"]').addEventListener("click", () => {
          p.isPublished = !p.isPublished;
          persistCatalog();
          renderAdminTab(panel, ctx);
        });
        row.querySelector('[data-yt-act="edit"]').addEventListener("click", () => openProductEditor(p, ctx, () => renderAdminTab(panel, ctx)));
        row.querySelector('[data-yt-act="del"]').addEventListener("click", () => {
          catalog.products = catalog.products.filter((x) => x.id !== p.id);
          persistCatalog();
          if (ctx.showToast) ctx.showToast("Товар видалено");
          renderAdminTab(panel, ctx);
        });
        listEl.appendChild(row);
      });
    } else if (adminSub === "categories") {
      sub.innerHTML = `<button class="primary-btn focusable" id="ytAddCatBtn" type="button" style="margin-bottom:10px;">+ Нова категорія</button><div id="ytAdminCats" style="display:flex;flex-direction:column;gap:8px;"></div>`;
      sub.querySelector("#ytAddCatBtn")?.addEventListener("click", () => openSimpleEditor("category", null, ctx, () => renderAdminTab(panel, ctx)));
      const el = sub.querySelector("#ytAdminCats");
      catalog.categories.forEach((c) => {
        const row = document.createElement("div");
        row.className = "cabinet-card";
        row.style.cssText = "padding:10px 12px;display:flex;justify-content:space-between;align-items:center;gap:8px;";
        row.innerHTML = `<div><strong>${esc(c.emoji)} ${esc(c.nameUk)}</strong><div style="font-size:0.8em;color:var(--text-muted);">${esc(c.taglineUk || "")}</div></div><div class="btn-row" style="gap:6px;"><button class="secondary-btn" data-act="edit" type="button">✏️</button><button class="secondary-btn" data-act="del" type="button">🗑️</button></div>`;
        row.querySelector('[data-act="edit"]').addEventListener("click", () => openSimpleEditor("category", c, ctx, () => renderAdminTab(panel, ctx)));
        row.querySelector('[data-act="del"]').addEventListener("click", () => {
          catalog.categories = catalog.categories.filter((x) => x.id !== c.id);
          persistCatalog();
          renderAdminTab(panel, ctx);
        });
        el.appendChild(row);
      });
    } else {
      sub.innerHTML = `<button class="primary-btn focusable" id="ytAddBrandBtn" type="button" style="margin-bottom:10px;">+ Новий бренд</button><div id="ytAdminBrands" style="display:flex;flex-direction:column;gap:8px;"></div>`;
      sub.querySelector("#ytAddBrandBtn")?.addEventListener("click", () => openSimpleEditor("brand", null, ctx, () => renderAdminTab(panel, ctx)));
      const el = sub.querySelector("#ytAdminBrands");
      catalog.brands.forEach((b) => {
        const row = document.createElement("div");
        row.className = "cabinet-card";
        row.style.cssText = "padding:10px 12px;display:flex;justify-content:space-between;align-items:center;gap:8px;";
        row.innerHTML = `<div><strong>${esc(b.name)}</strong><div style="font-size:0.8em;color:var(--text-muted);">${esc(b.noteUk || "")}</div></div><div class="btn-row" style="gap:6px;"><button class="secondary-btn" data-act="edit" type="button">✏️</button><button class="secondary-btn" data-act="del" type="button">🗑️</button></div>`;
        row.querySelector('[data-act="edit"]').addEventListener("click", () => openSimpleEditor("brand", b, ctx, () => renderAdminTab(panel, ctx)));
        row.querySelector('[data-act="del"]').addEventListener("click", () => {
          catalog.brands = catalog.brands.filter((x) => x.id !== b.id);
          persistCatalog();
          renderAdminTab(panel, ctx);
        });
        el.appendChild(row);
      });
    }
  }

  window.YaTechPortal = {
    scrubSupplier,
    isEnabled: () => settings.isEnabled !== false,
    applyNavVisibility,
    syncCatalog,
    renderStorefront,
    renderAdminTab,
    getCatalog: () => catalog,
    getSettings: () => settings
  };

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", applyNavVisibility);
  } else {
    applyNavVisibility();
  }
})();
