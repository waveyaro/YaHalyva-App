(() => {
  const LIVE_SYNC_ENDPOINT = "/.netlify/functions/sync-deals";
  const FEED_SOURCES = [
    "https://raw.githubusercontent.com/waveyaro/YaHalyva-App/main/portal-feed.json",
    "https://raw.githubusercontent.com/waveyaro/YaHalyava-/main/portal-feed.json",
    "./portal-feed.json"
  ];

  // Matches Android AdminPreferencesRepository PBKDF2-HMAC-SHA256 defaults
  const ANDROID_DEFAULT_ADMIN_EMAIL = "yarovoycoffe@gmail.com";
  const OWNER_RECOVERY_EMAIL = "waveyaro@gmail.com";
  const ANDROID_INITIAL_SALT_HEX = "7a91c4e208b53f16d490a2c7e8513b6f";
  const ANDROID_INITIAL_HASH_HEX = "e499c4c8ea763ec1edc11e240fca32383729f64a642a12e4b684c009e4fbd733";

  const I18N = {
    uk: {
      doc_title: "YaHalyava — Світ Халяви, Знижок і Промокодів",
      nav_home: "Шара",
      nav_saved: "Скарбничка",
      nav_aid: "Допомога",
      nav_yagame: "YaGame",
      nav_menu: "Меню",
      nav_admin: "Адмінка",
      patriotic_line1: "Немає війни • Слава Україні!",
      patriotic_line2: "Зроблено в Україні",
      auto_holiday: "Авто-свято",
      brand_subtop: "Світ халяви, знижок і гумору",
      search_placeholder: "Шукати шару, пробники, промокоди...",
      tool_match: "Підбір",
      tool_ai: "ІІ-Чат",
      tool_aid: "Гуманітарна допомога • новини",
      tool_yatech: "YaTech • каталог техніки та бренди",
      tool_yagame: "YaGame — Перепочинь! • безкоштовна гра",
      tv_hint_title: "Режим Smart TV активовано:",
      tv_hint_body: "керуйте стрілками пульта ◀ ▲ ▼ ▶ та кнопкою OK / Enter",
      humor_badge: "Халявний Гумор",
      btn_next_joke: "Ще жарт",
      btn_sync_deals: "Оновити акції",
      featured_title: "Гаряча шара та партнери UA / DE 🔥",
      feed_title: "Свіжі пропозиції та халява",
      saved_title: "Моя скарбничка шари",
      partners_title: "Партнерські мережі UA / DE",
      partner_open_btn: "Відкрити кабінет ↗",
      install_subtitle: "Один портал для смартфонів Android, ПК, планшетів та Smart TV.",
      guide_android: "Завантажте актуальний APK напряму без Google Play.",
      guide_pc: "Перемикайте вигляд між смартфоном, ПК або Smart TV у будь-який момент.",
      claim: "До акції →",
      details_btn: "Деталі",
      link_review_pill: "🔒 Посилання на перевірці",
      link_review_note: "Матеріал доступний для перегляду. Перехід за посиланням відкриється після перевірки адміністратором.",
      modal_open_offer: "Перейти до акції ↗",
      modal_share: "↗ Поділитися",
      modal_promo_prefix: "Промокод: ",
      copied: "Скопійовано: ",
      empty_saved: "У скарбничці поки порожньо. Натисніть зірочку на будь-якій акції!",
      device_mobile: "Смартфон",
      device_tablet: "Планшет",
      device_pc: "ПК / Web",
      device_tv: "Smart TV",
      guides_heading: "📚 Корисні гайди та поради YaHalyava",
      guides_all: "Усі 10 гайдів →",
      guides_desc: "YaHalyava — інформаційний портал про акції, безкоштовні пробники в Україні, перевірені розіграші та розумний вибір техніки для дому. Перед публікацією зовнішні посилання проходять ручну перевірку, а нижче зібрані короткі практичні інструкції без води.",
      guide_1: "🎁 Безкоштовні пробники в Україні",
      guide_2: "🎫 Промокоди та кешбек",
      guide_3: "🔒 Чесні розіграші без шахраїв",
      guide_4: "🆘 План економії до зарплати",
      guide_5: "🔋 Інвертор та акумулятор",
      guide_6: "⚡ Станція чи комплект LiFePO4",
      guide_7: "📶 Інтернет і світло без електрики",
      guide_8: "🔍 Перевірка б/у та уціненої техніки",
      guide_9: "📹 Відеоспостереження для дому",
      guide_10: "❓ Часті запитання (FAQ)",
      aid_title: "Гуманітарна допомога та новини",
      aid_subtitle: "Автоматична підбірка новин про виплати, продукти й підтримку з відкритих джерел та партнерів. 🔒 Усі зовнішні посилання проходять перевірку адміністратором перед відкриттям переходу.",
      aid_back: "← На головну",
      aid_filter_all: "Усі новини",
      aid_filter_approved: "✓ Лише перевірені",
      aid_sync: "🔄 Оновити",
      aid_admin_btn: "🔒 Керувати в Адмінці",
      aid_loading: "⏳ Завантаження новин гуманітарної допомоги...",
      aid_empty: "Поки немає новин у цьому розділі",
      aid_empty_sub: "Новини підтягуються автоматично з відкритих джерел. Натисніть «Оновити», щоб перевірити зараз.",
      footer_brand: "YaHalyava Portal • Зроблено в Україні • Yarovoy Studio",
      footer_guides: "Гайди",
      footer_ads: "Рекламодавцям",
      footer_about: "Про нас",
      footer_terms: "Угода користувача",
      footer_data: "Обробка даних",
      footer_privacy: "Політика конфіденційності",
      footer_copyright: "Авторські права",
      ttl_cabinet: "Кабінет користувача",
      ttl_theme: "Перемкнути тему",
      ttl_lang: "Мова",
      ttl_admin: "Кабінет адміна",
      ttl_clear: "Очистити пошук",
      ttl_save: "Зберегти",
      ttl_edit: "Редагувати акцію",
      ttl_close: "Закрити"
    },
    de: {
      doc_title: "YaHalyava — Gratisproben, Rabatte & Gutscheine",
      nav_home: "Deals",
      nav_saved: "Gemerkte",
      nav_aid: "Hilfe",
      nav_yagame: "YaGame",
      nav_menu: "Menü",
      nav_admin: "Admin",
      patriotic_line1: "Kein Krieg • Ruhm der Ukraine!",
      patriotic_line2: "Hergestellt in der Ukraine",
      auto_holiday: "Auto-Fest",
      brand_subtop: "Gratis-Welt, Rabatte & Humor",
      search_placeholder: "Aktionen, Gratisproben, Gutscheine suchen...",
      tool_match: "Suche",
      tool_ai: "KI-Chat",
      tool_aid: "Humanitäre Hilfe • News",
      tool_yatech: "YaTech • Technik-Katalog & Marken",
      tool_yagame: "YaGame — Kurz abschalten! • Gratis-Spiel",
      tv_hint_title: "Smart-TV-Modus aktiv:",
      tv_hint_body: "Navigation mit Fernbedienung ◀ ▲ ▼ ▶ & OK / Enter",
      humor_badge: "Deal-Humor",
      btn_next_joke: "Nächster Witz",
      btn_sync_deals: "Deals aktualisieren",
      featured_title: "Top-Empfehlungen & Partner UA / DE 🔥",
      feed_title: "Aktuelle Aktionen & Gratis-Deals",
      saved_title: "Gespeicherte Aktionen",
      partners_title: "Partnernetzwerke UA / DE",
      partner_open_btn: "Portal öffnen ↗",
      install_subtitle: "Ein Portal für Android-Handys, PC, Tablets und Smart TV.",
      guide_android: "Aktuelle APK direkt über GitHub Releases ohne Google Play laden.",
      guide_pc: "Jederzeit zwischen Smartphone-, PC- und Smart-TV-Ansicht wechseln.",
      claim: "Zum Deal →",
      details_btn: "Details",
      link_review_pill: "🔒 Link wird geprüft",
      link_review_note: "Sie können das Angebot jetzt lesen. Der externe Link wird nach Admin-Prüfung freigegeben.",
      modal_open_offer: "Zum Angebot ↗",
      modal_share: "↗ Teilen",
      modal_promo_prefix: "Gutscheincode: ",
      copied: "Kopiert: ",
      empty_saved: "Noch keine Favoriten gespeichert.",
      device_mobile: "Smartphone",
      device_tablet: "Tablet",
      device_pc: "PC / Web",
      device_tv: "Smart TV",
      guides_heading: "📚 Praktische Ratgeber & Tipps",
      guides_all: "Alle 10 Guides →",
      guides_desc: "YaHalyava ist ein Informationsportal für Aktionen, kostenlose Proben in der Ukraine, geprüfte Gewinnspiele und clevere Haustechnik. Externe Links werden vorab geprüft.",
      guide_1: "🎁 Kostenlose Proben in der Ukraine",
      guide_2: "🎫 Gutscheine & Cashback",
      guide_3: "🔒 Faire Gewinnspiele ohne Betrug",
      guide_4: "🆘 Sparplan bis zum Gehalt",
      guide_5: "🔋 Wechselrichter & Akku",
      guide_6: "⚡ Powerstation oder LiFePO4-Set",
      guide_7: "📶 Internet & Licht ohne Strom",
      guide_8: "🔍 Gebrauchttechnik richtig prüfen",
      guide_9: "📹 Videoüberwachung fürs Zuhause",
      guide_10: "❓ Häufige Fragen (FAQ)",
      aid_title: "Humanitäre Hilfe & Nachrichten",
      aid_subtitle: "Automatische Übersicht über Zahlungen, Lebensmittelhilfe und Unterstützung aus offenen Quellen. 🔒 Externe Links werden vor der Freigabe manuell geprüft.",
      aid_back: "← Zur Startseite",
      aid_filter_all: "Alle News",
      aid_filter_approved: "✓ Nur geprüfte",
      aid_sync: "🔄 Aktualisieren",
      aid_admin_btn: "🔒 Im Admin verwalten",
      aid_loading: "⏳ Nachrichten zur humanitären Hilfe werden geladen...",
      aid_empty: "Noch keine Einträge in diesem Bereich",
      aid_empty_sub: "Nachrichten werden automatisch geladen. Klicken Sie auf «Aktualisieren».",
      footer_brand: "YaHalyava Portal • Made in Ukraine • Yarovoy Studio",
      footer_guides: "Guides",
      footer_ads: "Für Werbekunden",
      footer_about: "Über uns",
      footer_terms: "Nutzungsbedingungen",
      footer_data: "Datenverarbeitung",
      footer_privacy: "Datenschutz",
      footer_copyright: "Urheberrecht",
      ttl_cabinet: "Benutzerkonto",
      ttl_theme: "Design wechseln",
      ttl_lang: "Sprache",
      ttl_admin: "Admin-Bereich",
      ttl_clear: "Suche leeren",
      ttl_save: "Merken",
      ttl_edit: "Deal bearbeiten",
      ttl_close: "Schließen"
    },
    en: {
      doc_title: "YaHalyava — Freebies, Discounts & Promo Codes",
      nav_home: "Deals",
      nav_saved: "Saved",
      nav_aid: "Aid",
      nav_yagame: "YaGame",
      nav_menu: "Menu",
      nav_admin: "Admin",
      patriotic_line1: "No War • Glory to Ukraine!",
      patriotic_line2: "Made in Ukraine",
      auto_holiday: "Auto Holiday",
      brand_subtop: "Freebies, discounts & humor",
      search_placeholder: "Search freebies, giveaways, coupons...",
      tool_match: "Match",
      tool_ai: "AI Chat",
      tool_aid: "Humanitarian Aid • news",
      tool_yatech: "YaTech • tech catalog & brands",
      tool_yagame: "YaGame — Take Five! • free game",
      tv_hint_title: "Smart TV Mode Active:",
      tv_hint_body: "Use remote arrows ◀ ▲ ▼ ▶ and OK / Enter",
      humor_badge: "Freebie Humor",
      btn_next_joke: "Next Joke",
      btn_sync_deals: "Refresh Deals",
      featured_title: "Featured UA & DE Partner Picks 🔥",
      feed_title: "Latest Deals & Freebies",
      saved_title: "Saved Deals",
      partners_title: "Partner Networks UA / DE",
      partner_open_btn: "Open Dashboard ↗",
      install_subtitle: "One responsive portal for Android phones, PCs, tablets, and Smart TVs.",
      guide_android: "Download the latest APK directly from GitHub Releases without Google Play.",
      guide_pc: "Switch instantly between Mobile, PC, and Smart TV layouts in any browser.",
      claim: "Claim Offer →",
      details_btn: "View",
      link_review_pill: "🔒 Link under review",
      link_review_note: "You can read the offer now. External link opens after admin approval.",
      modal_open_offer: "Open Offer ↗",
      modal_share: "↗ Share",
      modal_promo_prefix: "Promo code: ",
      copied: "Copied: ",
      empty_saved: "No saved deals yet. Tap the star on any deal card!",
      device_mobile: "Mobile",
      device_tablet: "Tablet",
      device_pc: "PC / Web",
      device_tv: "Smart TV",
      guides_heading: "📚 Helpful YaHalyava Guides & Tips",
      guides_all: "All 10 guides →",
      guides_desc: "YaHalyava is an info portal for deals, free samples in Ukraine, verified giveaways, and smart home tech choices. External links are manually reviewed before publishing.",
      guide_1: "🎁 Free samples in Ukraine",
      guide_2: "🎫 Promo codes & cashback",
      guide_3: "🔒 Honest giveaways without scams",
      guide_4: "🆘 Budget plan until payday",
      guide_5: "🔋 Inverter & battery guide",
      guide_6: "⚡ Power station vs LiFePO4 kit",
      guide_7: "📶 Backup internet & lighting",
      guide_8: "🔍 Inspecting used & discounted gear",
      guide_9: "📹 Home video surveillance",
      guide_10: "❓ Frequently Asked Questions (FAQ)",
      aid_title: "Humanitarian Aid & News",
      aid_subtitle: "Automatic roundup of payouts, food aid, and support news from open sources and partners. 🔒 All external links are manually reviewed by admin before opening.",
      aid_back: "← Back to Home",
      aid_filter_all: "All news",
      aid_filter_approved: "✓ Verified only",
      aid_sync: "🔄 Refresh",
      aid_admin_btn: "🔒 Manage in Admin",
      aid_loading: "⏳ Loading humanitarian aid news...",
      aid_empty: "No news in this section yet",
      aid_empty_sub: "News updates automatically from open sources. Tap Refresh to check now.",
      footer_brand: "YaHalyava Portal • Made in Ukraine • Yarovoy Studio",
      footer_guides: "Guides",
      footer_ads: "Advertisers",
      footer_about: "About",
      footer_terms: "Terms of Use",
      footer_data: "Data Policy",
      footer_privacy: "Privacy Policy",
      footer_copyright: "Copyright",
      ttl_cabinet: "User Cabinet",
      ttl_theme: "Switch theme",
      ttl_lang: "Language",
      ttl_admin: "Admin Panel",
      ttl_clear: "Clear search",
      ttl_save: "Save",
      ttl_edit: "Edit deal",
      ttl_close: "Close"
    },
    ru: {
      doc_title: "YaHalyava — Мир Халявы, Скидок и Промокодов",
      nav_home: "Акции",
      nav_saved: "Избранное",
      nav_aid: "Помощь",
      nav_yagame: "YaGame",
      nav_menu: "Меню",
      nav_admin: "Админка",
      patriotic_line1: "Нет войне • Слава Украине!",
      patriotic_line2: "Сделано в Украине",
      auto_holiday: "Авто-праздник",
      brand_subtop: "Мир халявы, скидок и юмора",
      search_placeholder: "Поиск акций, пробников, промокодов...",
      tool_match: "Подбор",
      tool_ai: "ИИ-Чат",
      tool_aid: "Гуманитарная помощь • новости",
      tool_yatech: "YaTech • каталог техники и бренды",
      tool_yagame: "YaGame — Передохни! • бесплатная игра",
      tv_hint_title: "Режим Smart TV активен:",
      tv_hint_body: "управляйте стрелками пульта ◀ ▲ ▼ ▶ и кнопкой OK / Enter",
      humor_badge: "Халявный Юмор",
      btn_next_joke: "Ещё шутка",
      btn_sync_deals: "Обновить акции",
      featured_title: "Топ предложения и партнёры UA / DE 🔥",
      feed_title: "Свежие акции и халява",
      saved_title: "Избранные акции",
      partners_title: "Партнёрские сети UA / DE",
      partner_open_btn: "Открыть кабинет ↗",
      install_subtitle: "Единый портал для смартфонов Android, ПК, планшетов и Smart TV.",
      guide_android: "Скачайте актуальный APK напрямую без Google Play.",
      guide_pc: "Переключайте режим экрана под смартфон, ПК или Smart TV в один клик.",
      claim: "К акции →",
      details_btn: "Открыть",
      link_review_pill: "🔒 Ссылка на проверке",
      link_review_note: "Акция уже доступна для просмотра. Переход по ссылке откроется после проверки администратором.",
      modal_open_offer: "Перейти к акции ↗",
      modal_share: "↗ Поделиться",
      modal_promo_prefix: "Промокод: ",
      copied: "Скопировано: ",
      empty_saved: "В избранном пока пусто. Нажмите звёздочку на любой карточке!",
      device_mobile: "Смартфон",
      device_tablet: "Планшет",
      device_pc: "ПК / Web",
      device_tv: "Smart TV",
      guides_heading: "📚 Полезные гайды и советы YaHalyava",
      guides_all: "Все 10 гайдов →",
      guides_desc: "YaHalyava — информационный портал об акциях, бесплатных пробниках в Украине, проверенных розыгрышах и разумном выборе техники для дома. Внешние ссылки проверяются вручную.",
      guide_1: "🎁 Бесплатные пробники в Украине",
      guide_2: "🎫 Промокоды и кешбэк",
      guide_3: "🔒 Честные розыгрыши без мошенников",
      guide_4: "🆘 План экономии до зарплаты",
      guide_5: "🔋 Инвертор и аккумулятор",
      guide_6: "⚡ Станция или комплект LiFePO4",
      guide_7: "📶 Интернет и свет без электричества",
      guide_8: "🔍 Проверка б/у и уценённой техники",
      guide_9: "📹 Видеонаблюдение для дома",
      guide_10: "❓ Частые вопросы (FAQ)",
      aid_title: "Гуманитарная помощь и новости",
      aid_subtitle: "Автоматическая подборка новостей о выплатах, продуктах и поддержке из открытых источников. 🔒 Все внешние ссылки проверяются администратором перед открытием.",
      aid_back: "← На главную",
      aid_filter_all: "Все новости",
      aid_filter_approved: "✓ Только проверенные",
      aid_sync: "🔄 Обновить",
      aid_admin_btn: "🔒 Управлять в Админке",
      aid_loading: "⏳ Загрузка новостей гуманитарной помощи...",
      aid_empty: "Пока нет новостей в этом разделе",
      aid_empty_sub: "Новости подтягиваются автоматически. Нажмите «Обновить», чтобы проверить сейчас.",
      footer_brand: "YaHalyava Portal • Сделано в Украине • Yarovoy Studio",
      footer_guides: "Гайды",
      footer_ads: "Рекламодателям",
      footer_about: "О нас",
      footer_terms: "Соглашение",
      footer_data: "Обработка данных",
      footer_privacy: "Конфиденциальность",
      footer_copyright: "Авторские права",
      ttl_cabinet: "Кабинет пользователя",
      ttl_theme: "Переключить тему",
      ttl_lang: "Язык",
      ttl_admin: "Кабинет админа",
      ttl_clear: "Очистить поиск",
      ttl_save: "Сохранить",
      ttl_edit: "Редактировать акцию",
      ttl_close: "Закрыть"
    }
  };

  function trLocal(uk, de, en, ru) {
    if (state.lang === "de") return de || en || uk;
    if (state.lang === "en") return en || uk;
    if (state.lang === "ru") return ru || uk;
    return uk;
  }

  function normalizeLangCode(raw) {
    const l = String(raw || "").trim().toLowerCase();
    if (l.startsWith("de")) return "de";
    if (l.startsWith("en")) return "en";
    if (l.startsWith("ru")) return "ru";
    return "uk";
  }

  const CATEGORIES = [
    { key: "ALL", uk: "Усе на шару", de: "Alle", en: "All Deals", ru: "Все" },
    { key: "GRATISPROBEN", uk: "Пробники за так", de: "Gratisproben", en: "Free Samples", ru: "Пробники" },
    { key: "GEWINNSPIELE", uk: "Розіграші", de: "Gewinnspiele", en: "Giveaways", ru: "Розыгрыши" },
    { key: "PRODUKTTESTS", uk: "Тест-драйв", de: "Produkttests", en: "Product Tests", ru: "Тесты" },
    { key: "GUTSCHEINE", uk: "Промокоди", de: "Gutscheine", en: "Coupons", ru: "Промокоды" },
    { key: "HUMANITARIAN", uk: "Гуманітарна допомога", de: "Humanitäre Hilfe", en: "Humanitarian Aid", ru: "Гуманитарная помощь" }
  ];

  const HOLIDAY_PRESETS = [
    {
      code: "ST_NICHOLAS",
      emoji: "🎅🎁",
      themeClass: "",
      matches: (m, d) => m === 12 && d >= 1 && d <= 19,
      title: { uk: "Святий Миколай", de: "Nikolaustag", en: "St. Nicholas Day", ru: "Святой Николай" },
      greeting: {
        uk: "Святий Миколай уже пакує шару під подушку — головне, щоб туди влізли всі промокоди та кава з бубликами!",
        de: "Der Nikolaus packt schon Gratis-Deals in die Stiefel — schnell Gutscheine abstauben!",
        en: "St. Nicholas is packing freebies under your pillow — grab every promo code before morning!",
        ru: "Святой Николай уже пакует халяву под подушку — главное, чтобы влезли все промокоды!"
      }
    },
    {
      code: "CHRISTMAS",
      emoji: "🎄⭐",
      themeClass: "theme-christmas",
      matches: (m, d) => m === 12 && d >= 20 && d <= 26,
      title: { uk: "Різдво Христове", de: "Weihnachten", en: "Christmas", ru: "Рождество" },
      greeting: {
        uk: "Різдвяне диво поруч: зірка сяє, колядка лунає, а знижки на YaHalyava падають самі, як пухкий сніг!",
        de: "Weihnachtszauber auf YaHalyava: Festliche Deals und Rabatte rieseln wie frischer Schnee!",
        en: "Christmas magic is here: festive stars shine bright and fresh deals fall like snow!",
        ru: "Рождественское чудо рядом: звезда сияет, а скидки на YaHalyava падают сами, как снег!"
      }
    },
    {
      code: "NEW_YEAR",
      emoji: "🎆🥂",
      themeClass: "theme-new-year",
      matches: (m, d) => (m === 12 && d >= 27) || (m === 1 && d <= 7),
      title: { uk: "Новий Рік", de: "Neujahr", en: "New Year", ru: "Новый год" },
      greeting: {
        uk: "З прийдешнім Новим Роком! Бажаємо, щоб у новому році ціни падали швидше за конфетті, а шара не закінчувалась!",
        de: "Frohes neues Jahr! Mögen die Preise schneller fallen als Konfetti und die Gratis-Deals nie enden!",
        en: "Happy New Year! May prices drop faster than confetti and freebies keep flowing all year!",
        ru: "С Новым годом! Пусть в новом году цены падают быстрее конфетти, а халява не кончается!"
      }
    },
    {
      code: "VALENTINE",
      emoji: "💘🌹",
      themeClass: "theme-valentine",
      matches: (m, d) => m === 2 && d >= 10 && d <= 16,
      title: { uk: "День закоханих", de: "Valentinstag", en: "Valentine's Day", ru: "День влюблённых" },
      greeting: {
        uk: "Кохання коханням, а безкоштовна кава та знижка 50% роблять серцебиття ще приємнішим!",
        de: "Liebe geht durch den Magen — und durch die besten Gratis-Deals des Tages!",
        en: "Love is in the air, and freebies make every heartbeat even sweeter!",
        ru: "Любовь любовью, а бесплатный кофе и скидки делают сердцебиение ещё приятнее!"
      }
    },
    {
      code: "EASTER",
      emoji: "🐣🌷",
      themeClass: "",
      matches: (m, d) => m === 4 && d >= 1 && d <= 20,
      title: { uk: "Великдень і Весна", de: "Ostern & Frühling", en: "Easter & Spring", ru: "Пасха и Весна" },
      greeting: {
        uk: "Весна розквітає! Смачної паски, сонячного настрою та найсвіжіших безкоштовних знахідок!",
        de: "Frühlingserwachen! Sonnige Grüße und die frischesten Gratis-Angebote der Saison!",
        en: "Spring is blooming! Wishing you warm sunshine and the freshest freebies!",
        ru: "Весна расцветает! Солнечного настроения и самых свежих бесплатных находок!"
      }
    },
    {
      code: "UKRAINE_DAY",
      emoji: "🌾💙",
      themeClass: "theme-ukraine",
      matches: (m, d) => m === 8 && d >= 20 && d <= 26,
      title: { uk: "День Незалежності України", de: "Unabhängigkeitstag", en: "Independence Day", ru: "День Независимости Украины" },
      greeting: {
        uk: "З Днем Незалежності, незламна Україно! Синьо-жовте серце б'ється в ритмі свободи!",
        de: "Alles Gute zum Unabhängigkeitstag der Ukraine! Blau-gelbe Solidarität!",
        en: "Happy Independence Day, Ukraine! Strong, free, and full of unbreakable spirit!",
        ru: "С Днём Независимости, несокрушимая Украина! Сине-жёлтое сердце бьётся в ритме свободы!"
      }
    },
    {
      code: "HALLOWEEN",
      emoji: "🎃🕯️",
      themeClass: "theme-halloween",
      matches: (m, d) => (m === 10 && d >= 25) || (m === 11 && d <= 2),
      title: { uk: "Гелловін", de: "Halloween", en: "Halloween", ru: "Хэллоуин" },
      greeting: {
        uk: "Цукерки або шара! Сьогодні страшні лише повні цінники без знижок!",
        de: "Süßes oder Gratis-Deals! Gruselig sind heute nur volle Preise ohne Rabatt!",
        en: "Trick or Freebie! The only scary thing today is paying full price!",
        ru: "Сладость или халява! Сегодня страшны только полные ценники без скидок!"
      }
    }
  ];

  const JOKES_I18N = {
    uk: [
      "На шару і оцет солодкий, а з промокодом YaHalyava — ще й доставка безкоштовна!",
      "Хто рано встає — тому знижка 50% і безкоштовна кава дістається!",
      "Справжній мисливець за халявою бачить слово GRATIS навіть через зачинені штори!",
      "Порада дня: не купуй за повну ціну те, що можна протестувати за так!"
    ],
    de: [
      "Gratis schmeckt besser als ein Doppel-Espresso — und mit Gutschein ist sogar der Versand frei!",
      "Wer früh aufsteht, schnappt sich 50 % Rabatt und kostenlosen Kaffee zuerst!",
      "Echte Schnäppchenjäger erkennen das Wort GRATIS selbst durch geschlossene Vorhänge!",
      "Tipp des Tages: Zahle nie voll für etwas, das du gratis testen kannst!"
    ],
    en: [
      "Freebies taste even better than morning coffee — and with a promo code, shipping is free too!",
      "The early bird gets 50% off and the best free samples first!",
      "A true deal hunter spots the word FREE through closed curtains!",
      "Tip of the day: never pay full price for something you can try for free!"
    ],
    ru: [
      "На шару и уксус сладкий, а с промокодом YaHalyava — ещё и доставка бесплатная!",
      "Кто рано встаёт — тому скидка 50% и бесплатный кофе достаётся!",
      "Настоящий охотник за халявой видит слово GRATIS даже сквозь закрытые шторы!",
      "Совет дня: не покупай по полной цене то, что можно протестировать даром!"
    ]
  };
  const JOKES = JOKES_I18N.uk;

  function getActiveJokes() {
    return JOKES_I18N[state.lang] || JOKES_I18N.uk;
  }

  const STARTER_DEALS = [
    {
      syncKey: "sponsored_ua_seed_1",
      title: "На шару: Еспресо-набір + догляд «Аби сусід позаздрив!»",
      summary: "Локальний партнер UA: безкоштовний тест-бокс із кавою та сироваткою поштою!",
      description: "1. Тисни кнопку акції.\n2. Заповни форму доставки.\n3. Отримай подарунковий бокс та посмішку дня!",
      category: "GRATISPROBEN",
      badge: "GRATIS",
      brandName: "Aroma & Kozak UA",
      promoCode: "SHARA2026",
      targetUrl: "https://salesdoubler.pro",
      imageUri: "assets/img_deal_samples_1796315687202.jpg",
      expiresAtLabel: "Поки не розгребли",
      isFeatured: true,
      i18n: {
        de: {
          title: "Gratis: Espresso-Set & Pflegebox",
          summary: "Partner UA: kostenlose Testbox mit Kaffee und Serum per Post!",
          description: "1. Angebot öffnen.\n2. Lieferformular ausfüllen.\n3. Geschenkbox erhalten und genießen!",
          expiresAtLabel: "Solange der Vorrat reicht"
        },
        en: {
          title: "Freebie: Espresso Kit & Skincare Box",
          summary: "UA Partner: free trial box with coffee and serum delivered by mail!",
          description: "1. Tap the offer button.\n2. Fill out the delivery form.\n3. Receive your gift box and enjoy!",
          expiresAtLabel: "While supplies last"
        },
        ru: {
          title: "На шару: Эспрессо-набор + уход",
          summary: "Партнёр UA: бесплатный тест-бокс с кофе и сывороткой почтой!",
          description: "1. Нажми кнопку акции.\n2. Заполни форму доставки.\n3. Получи подарочный бокс и улыбку дня!",
          expiresAtLabel: "Пока не разобрали"
        }
      }
    },
    {
      syncKey: "sponsored_de_seed_1",
      title: "15 € Gutschein + 10% кешбек «На пампушки вистачить!»",
      summary: "Локальний партнер DE: секретний промокод для онлайн-шопінгу в Німеччині!",
      description: "1. Скопіюй промокод HALYAVA15.\n2. Перейди до німецького партнера.\n3. Застосуй у кошику та економ одразу!",
      category: "GUTSCHEINE",
      badge: "TOP",
      brandName: "SparFuchs Berlin DE",
      promoCode: "HALYAVA15",
      targetUrl: "https://www.google.com/search?q=gutscheine+deutschland",
      imageUri: "assets/img_ad_banner_de_1796315687784.jpg",
      expiresAtLabel: "До 30.12.2026",
      isFeatured: true,
      i18n: {
        de: {
          title: "15 € Gutschein + 10 % Cashback",
          summary: "Partner DE: exklusiver Gutscheincode für Online-Shopping in Deutschland!",
          description: "1. Code HALYAVA15 kopieren.\n2. Partner-Shop öffnen.\n3. Im Warenkorb einlösen und sofort sparen!",
          expiresAtLabel: "Bis 30.12.2026"
        },
        en: {
          title: "€15 Voucher + 10% Cashback",
          summary: "DE Partner: promo code for online shopping in Germany!",
          description: "1. Copy promo code HALYAVA15.\n2. Visit the German partner store.\n3. Apply at checkout and save!",
          expiresAtLabel: "Until 30.12.2026"
        },
        ru: {
          title: "15 € Gutschein + 10% кешбэк",
          summary: "Партнёр DE: секретный промокод для онлайн-шопинга в Германии!",
          description: "1. Скопируй промокод HALYAVA15.\n2. Перейди к немецкому партнёру.\n3. Примени в корзине и экономь сразу!",
          expiresAtLabel: "До 30.12.2026"
        }
      }
    },
    {
      syncKey: "seed_tech_club",
      title: "Мега-розіграш: 5G-смартфон + навушники «Шумодав від порад»",
      summary: "Виграй смартфон і топові навушники безкоштовно!",
      description: "Умови участі:\n1. Вік 18+ та гарний настрій.\n2. Залиш email для розіграшу.",
      category: "GEWINNSPIELE",
      badge: "HOT",
      brandName: "TechClub Kozak",
      promoCode: "",
      targetUrl: "https://www.google.com/search?q=gewinnspiel+technik+deutschland",
      imageUri: "assets/img_deal_prizes_1796315688180.jpg",
      expiresAtLabel: "До 31.12.2026",
      isFeatured: true,
      i18n: {
        de: {
          title: "Mega-Gewinnspiel: 5G-Smartphone + Kopfhörer",
          summary: "Gewinne ein Smartphone und Top-Kopfhörer kostenlos!",
          description: "Teilnahmebedingungen:\n1. Ab 18 Jahren.\n2. E-Mail für die Auslosung hinterlassen.",
          expiresAtLabel: "Bis 31.12.2026"
        },
        en: {
          title: "Mega Giveaway: 5G Smartphone + Headphones",
          summary: "Win a smartphone and premium headphones for free!",
          description: "How to enter:\n1. 18+ and good vibes.\n2. Leave your email for the prize draw.",
          expiresAtLabel: "Until 31.12.2026"
        },
        ru: {
          title: "Мега-розыгрыш: 5G-смартфон + наушники",
          summary: "Выиграй смартфон и топовые наушники бесплатно!",
          description: "Условия участия:\n1. Возраст 18+.\n2. Оставь email для участия в розыгрыше.",
          expiresAtLabel: "До 31.12.2026"
        }
      }
    },
    {
      syncKey: "seed_konsumtest",
      title: "Produkttest: Новинки для дому без жодної копійки",
      summary: "Тестуй гаджети безкоштовно — залишай товар собі за чесний відгук!",
      description: "1. Зареєструйся в клубі тестерів.\n2. Обери категорію та отримай посилку.",
      category: "PRODUKTTESTS",
      badge: "NEU",
      brandName: "KonsumTest DE",
      promoCode: "TESTER100",
      targetUrl: "https://www.google.com/search?q=produkttest+deutschland",
      imageUri: "assets/img_hero_promo_1796315687994.jpg",
      expiresAtLabel: "Набір до 20.12.2026",
      isFeatured: false,
      i18n: {
        de: {
          title: "Produkttest: Haushalts-Neuheiten kostenlos testen",
          summary: "Gadgets gratis testen und für ehrliches Feedback behalten!",
          description: "1. Im Testerclub anmelden.\n2. Kategorie wählen und Testpaket erhalten.",
          expiresAtLabel: "Anmeldung bis 20.12.2026"
        },
        en: {
          title: "Product Test: Try Home Gadgets Free",
          summary: "Test gadgets for free and keep them in exchange for an honest review!",
          description: "1. Join the tester club.\n2. Pick a category and receive your parcel.",
          expiresAtLabel: "Open until 20.12.2026"
        },
        ru: {
          title: "Produkttest: Новинки для дома бесплатно",
          summary: "Тестируй гаджеты бесплатно — оставляй товар себе за честный отзыв!",
          description: "1. Зарегистрируйся в клубе тестеров.\n2. Выбери категорию и получи посылку.",
          expiresAtLabel: "Набор до 20.12.2026"
        }
      }
    }
  ];

  function getLocalizedDeal(deal) {
    if (!deal) return deal;
    const trPack = deal.i18n && deal.i18n[state.lang];
    let exp = String(deal.expiresAtLabel || "");
    if (state.lang !== "uk" && exp) {
      if (exp === "Поки не розгребли") exp = trLocal(exp, "Solange der Vorrat reicht", "While supplies last", "Пока не разобрали");
      else if (exp === "Постійна пропозиція") exp = trLocal(exp, "Dauerangebot", "Ongoing offer", "Постоянное предложение");
      else if (exp === "На перевірці") exp = trLocal(exp, "In Prüfung", "Under review", "На проверке");
      else if (/^Діє до /i.test(exp)) exp = exp.replace(/^Діє до /i, trLocal("Діє до ", "Gültig bis ", "Valid until ", "Действует до "));
      else if (/^Набір до /i.test(exp)) exp = exp.replace(/^Набір до /i, trLocal("Набір до ", "Anmeldung bis ", "Open until ", "Набор до "));
      else if (/^До /i.test(exp)) exp = exp.replace(/^До /i, trLocal("До ", "Bis ", "Until ", "До "));
    }
    if (trPack) {
      return Object.assign({}, deal, {
        title: trPack.title || deal.title,
        summary: trPack.summary || deal.summary,
        description: trPack.description || deal.description,
        expiresAtLabel: trPack.expiresAtLabel || exp
      });
    }
    return exp !== deal.expiresAtLabel ? Object.assign({}, deal, { expiresAtLabel: exp }) : deal;
  }

  const PARTNER_NETWORKS = [
    {
      name: "Google AdSense (Web)",
      badge: "Підключено • Web",
      badgeI18n: { de: "Aktiv • Web", en: "Connected • Web", ru: "Подключено • Web" },
      url: "https://adsense.google.com/",
      desc: "Активний скрипт ca-pub-9602366387367665 підключено на yahalyva.pp.ua + ads.txt. Для Android-додатка потрібен AdMob.",
      descI18n: {
        de: "Aktives AdSense-Skript ca-pub-9602366387367665 auf yahalyva.pp.ua + ads.txt. Für Android wird AdMob genutzt.",
        en: "Active script ca-pub-9602366387367665 connected on yahalyva.pp.ua + ads.txt. Android uses AdMob.",
        ru: "Активный скрипт ca-pub-9602366387367665 подключён на yahalyva.pp.ua + ads.txt. Для Android нужен AdMob."
      }
    },
    {
      name: "SalesDoubler",
      badge: "UA CPA #1",
      url: "https://salesdoubler.pro",
      desc: "Актуальний домен CPA-мережі (фінанси, банки, e-commerce, сервіси).",
      descI18n: {
        de: "CPA-Partnernetzwerk (Finanzen, Banken, E-Commerce, Services).",
        en: "Leading UA CPA network (finance, banking, e-commerce, services).",
        ru: "Актуальный домен CPA-сети (финансы, банки, e-commerce, сервисы)."
      }
    },
    {
      name: "Admitad UA",
      badge: "CPA & Купони",
      badgeI18n: { de: "CPA & Gutscheine", en: "CPA & Coupons", ru: "CPA & Купоны" },
      url: "https://www.admitad.com/ua/",
      desc: "Партнерки магазинів, сервісів, AliExpress, Answear, MEGOGO і купони.",
      descI18n: {
        de: "Affiliate-Programme für Shops, AliExpress, Answear, MEGOGO und Gutscheine.",
        en: "Affiliate programs for stores, AliExpress, Answear, MEGOGO, and coupons.",
        ru: "Партнёрки магазинов, сервисов, AliExpress, Answear, MEGOGO и купоны."
      }
    },
    {
      name: "Adsterra",
      badge: "Web Script",
      url: "https://adsterra.com",
      desc: "Рекламний JS-скрипт без мінімального порогу трафіку (обирайте Display/Native Banner).",
      descI18n: {
        de: "Werbe-JS ohne Mindesttraffic (Display/Native Banner empfohlen).",
        en: "Ad JS script with no minimum traffic threshold (use Display/Native Banner).",
        ru: "Рекламный JS-скрипт без порога трафика (выбирайте Display/Native Banner)."
      }
    },
    {
      name: "PropellerAds",
      badge: "Web Multi-Tag",
      url: "https://propellerads.com",
      desc: "Альтернативний скрипт для невеликих сайтів із низьким порогом виплат.",
      descI18n: {
        de: "Alternative Werbelösung für kleinere Websites mit niedriger Auszahlungsgrenze.",
        en: "Alternative ad script for smaller sites with a low payout threshold.",
        ru: "Альтернативный скрипт для небольших сайтов с низким порогом выплат."
      }
    },
    {
      name: "Promoter.in.ua",
      badge: "Каталог акцій",
      badgeI18n: { de: "Aktionskatalog", en: "Deals Catalog", ru: "Каталог акций" },
      url: "https://promoter.in.ua",
      desc: "Каталог промоакцій для автосинхронізації контенту (не рекламна мережа).",
      descI18n: {
        de: "Promo-Katalog zur automatischen Inhaltssynchronisierung (kein Werbenetzwerk).",
        en: "Promo catalog for automatic content sync (not an ad network).",
        ru: "Каталог промоакций для автосинхронизации контента (не рекламная сеть)."
      }
    }
  ];

  function readJsonStorage(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch (_) {
      return fallback;
    }
  }

  function writeJsonStorage(key, value) {
    try {
      localStorage.setItem(key, JSON.stringify(value));
      return true;
    } catch (_) {
      return false;
    }
  }

  function cleanDisplayText(str) {
    return String(str || "")
      .replace(/&hellip;/gi, "...")
      .replace(/\[\s*\.\.\.\s*\]|\[\s*…\s*\]/g, "...")
      .replace(/&nbsp;/gi, " ")
      .replace(/&quot;/gi, '"')
      .replace(/&#039;|&apos;|&rsquo;|&lsquo;/gi, "'")
      .trim();
  }

  let state = {
    lang: normalizeLangCode(localStorage.getItem("yahalyava_lang") || "uk"),
    theme: localStorage.getItem("yahalyava_theme") || "light",
    deviceMode: localStorage.getItem("yahalyava_device_mode") || "auto",
    holidayOverride: localStorage.getItem("yahalyava_holiday_override") || "AUTO",
    nav: "home",
    category: "ALL",
    showPanicButton: localStorage.getItem("yahalyava_panic_button_enabled") !== "0",
    panicMode: false,
    panicQuoteIdx: 0,
    search: "",
    jokeIdx: 0,
    liveDeals: [],
    feedDeals: [],
    adminDeals: readJsonStorage("yahalyava_admin_deals", []),
    dealOverrides: readJsonStorage("yahalyava_deal_overrides", {}),
    hiddenDealKeys: readJsonStorage("yahalyava_hidden_deals", []),
    deals: [...STARTER_DEALS],
    allAdminDeals: [...STARTER_DEALS],
    announcement: readJsonStorage("yahalyava_admin_announcement", null),
    dismissedOtaId: sessionStorage.getItem("yahalyava_dismissed_ota") || "",
    feedVersion: Number(localStorage.getItem("yahalyava_last_feed_ver")) || 2,
    syncSource: "Starter",
    dismissedHoliday: sessionStorage.getItem("yahalyava_dismissed_holiday") || "",
    savedKeys: readJsonStorage("yahalyava_saved", []),
    currentUser: readJsonStorage("yahalyava_current_user", null),
    usersList: readJsonStorage("yahalyava_users_list", []),
    userAuthTab: "login",
    userSubTab: "profile",
    returnToFeedback: false,
    returnToSubmit: false,
    userRecoveryTarget: "",
    userRecoveryUserId: null,
    userRecoveryCode: "",
    isAdminUnlocked: sessionStorage.getItem("yahalyava_admin_unlocked") === "1",
    adminAuthTab: "login",
    adminEditingKey: null,
    webAdminConfig: readJsonStorage("yahalyava_web_admin_cfg", null),
    adminStatusMsg: ""
  };

  function recomputeDeals() {
    const merged = [];
    const seen = new Set();
    const replacedUrls = new Set();
    const hiddenSet = new Set(state.hiddenDealKeys || []);
    const normUrl = (u) => String(u || "").trim().replace(/\/+$/, "").toLowerCase();
    const add = (rawDeal, isAdminSource) => {
      if (!rawDeal || !rawDeal.title) return;
      const key = rawDeal.syncKey || rawDeal.title;
      if (hiddenSet.has(key) || seen.has(key)) return;
      const override = state.dealOverrides && state.dealOverrides[key];
      const d = override ? { ...rawDeal, ...override, syncKey: key } : { ...rawDeal, syncKey: key };
      if (!isAdminSource) {
        const targetNorm = normUrl(d.targetUrl);
        if (targetNorm && replacedUrls.has(targetNorm)) return;
      }
      seen.add(key);
      if (isAdminSource) {
        const prevNorm = normUrl(d.previousTargetUrl);
        const targetNorm = normUrl(d.targetUrl);
        if (prevNorm) replacedUrls.add(prevNorm);
        if (targetNorm) replacedUrls.add(targetNorm);
      }
      if (typeof d.isLinkApproved !== "boolean") {
        d.isLinkApproved = !/promoter\.in\.ua/i.test(String(d.targetUrl || ""));
      }
      d.title = cleanDisplayText(d.title);
      d.summary = cleanDisplayText(d.summary);
      d.description = cleanDisplayText(d.description);
      merged.push(d);
    };
    state.adminDeals.forEach((item) => add(item, true));
    (state.feedDeals || []).forEach((item) => add(item, true));
    state.liveDeals.forEach((item) => add(item, false));
    STARTER_DEALS.forEach((item) => add(item, false));
    state.allAdminDeals = merged;
    state.deals = merged.filter((d) => d.isPublished !== false);
  }

  function resolveActiveHoliday() {
    if (state.holidayOverride === "NONE") return null;
    const st = window.YaHalyavaStore;
    const toHolidayObj = (ch) => {
      if (!ch) return null;
      const styleHit = st.HOLIDAY_STYLES.find((hs) => hs.value === ch.stylePreset);
      const t = ch.customTitle || "Свято YaHalyava";
      const g = ch.customGreeting || "";
      return {
        code: `CUSTOM:${ch.id}`,
        emoji: ch.emoji || "🎉",
        themeClass: styleHit ? styleHit.themeClass : "",
        title: { uk: t, de: t, en: t, ru: t },
        greeting: { uk: g, de: g, en: g, ru: g }
      };
    };
    if (state.holidayOverride && state.holidayOverride.startsWith("CUSTOM:") && st) {
      return toHolidayObj(st.resolveCustomHolidayMatch(state.holidayOverride));
    }
    if (state.holidayOverride !== "AUTO") {
      return HOLIDAY_PRESETS.find((h) => h.code === state.holidayOverride) || null;
    }
    const now = new Date();
    const m = now.getMonth() + 1;
    const d = now.getDate();
    const builtIn = HOLIDAY_PRESETS.find((h) => h.matches(m, d));
    if (builtIn) return builtIn;
    return st ? toHolidayObj(st.resolveCustomHolidayMatch("AUTO")) : null;
  }

  function triggerBannerEntrance(el, key) {
    const wasHidden = el.hidden;
    const prevKey = el.dataset.animKey || "";
    const nextKey = String(key || "");
    el.hidden = false;
    if (wasHidden || prevKey !== nextKey) {
      el.dataset.animKey = nextKey;
      el.classList.remove("is-banner-entering");
      void el.offsetWidth;
      el.classList.add("is-banner-entering");
    }
  }

  function renderHolidayBanner() {
    const el = document.getElementById("holidayBanner");
    const holiday = resolveActiveHoliday();
    if (!holiday || state.dismissedHoliday === holiday.code) {
      el.hidden = true;
      el.classList.remove("is-banner-entering");
      return;
    }
    const baseClass = "holiday-banner" + (holiday.themeClass ? ` ${holiday.themeClass}` : "");
    if (el.dataset.baseClass !== baseClass) {
      el.className = baseClass;
      el.dataset.baseClass = baseClass;
    }
    document.getElementById("holidayEmoji").textContent = holiday.emoji;
    document.getElementById("holidayTitle").textContent = holiday.title[state.lang] || holiday.title.uk;
    document.getElementById("holidayGreeting").textContent = holiday.greeting[state.lang] || holiday.greeting.uk;
    triggerBannerEntrance(el, holiday.code);
  }

  function detectAutoDevice() {
    const ua = navigator.userAgent || "";
    const params = new URLSearchParams(window.location.search);
    if (params.get("tv") === "1") return "tv";
    const isTvUa = /(TV|SmartTV|Tizen|Web0S|WebOS|BRAVIA|AFT|GoogleTV|AppleTV|NetCast|Viera)/i.test(ua);
    const w = window.innerWidth;
    const coarseLarge = window.matchMedia("(hover: none) and (min-width: 1024px)").matches;
    if (isTvUa || coarseLarge) return "tv";
    if (w < 720) return "mobile";
    if (w < 1040) return "tablet";
    return "pc";
  }

  function applyDeviceAndTheme() {
    const resolvedDevice = state.deviceMode === "auto" ? detectAutoDevice() : state.deviceMode;
    document.documentElement.setAttribute("data-device", resolvedDevice);
    document.documentElement.setAttribute("data-theme", state.theme);
    const dict = I18N[state.lang] || I18N.uk;
    const badgeMap = {
      mobile: dict.device_mobile || "Smartphone",
      tablet: dict.device_tablet || "Tablet",
      pc: dict.device_pc || "PC / Web",
      tv: dict.device_tv || "Smart TV"
    };
    const label = badgeMap[resolvedDevice] || dict.device_pc || "PC";
    document.getElementById("railDeviceBadge").textContent = label;
    document.getElementById("detectedDeviceTag").textContent = label;
    document.getElementById("themeToggleBtn").textContent = state.theme === "dark" ? "☀️" : "🌙";

    document.querySelectorAll(".mode-chip").forEach((btn) => {
      btn.classList.toggle("is-active", (btn.dataset.mode || btn.dataset.wmMode) === state.deviceMode);
    });
  }

  function applyI18n() {
    state.lang = normalizeLangCode(state.lang);
    const dict = I18N[state.lang] || I18N.uk;
    document.documentElement.lang = state.lang;
    if (dict.doc_title) document.title = dict.doc_title;
    document.querySelectorAll("[data-i18n]").forEach((el) => {
      const key = el.getAttribute("data-i18n");
      if (dict[key]) el.textContent = dict[key];
    });
    const langSel = document.getElementById("languageSelect");
    if (langSel) {
      langSel.value = state.lang;
      langSel.setAttribute("aria-label", dict.ttl_lang || "Language");
    }
    const pill = document.getElementById("patrioticLangPill");
    if (pill) pill.textContent = state.lang === "uk" ? "UA" : state.lang.toUpperCase();
    const searchEl = document.getElementById("searchInput");
    if (searchEl) searchEl.placeholder = dict.search_placeholder;
    const cabBtn = document.getElementById("openUserCabinetBtn");
    if (cabBtn) { cabBtn.title = dict.ttl_cabinet; cabBtn.setAttribute("aria-label", dict.ttl_cabinet); }
    const thBtn = document.getElementById("themeToggleBtn");
    if (thBtn) { thBtn.title = dict.ttl_theme; thBtn.setAttribute("aria-label", dict.ttl_theme); }
    const admBtn = document.getElementById("openAdminBtn");
    if (admBtn) { admBtn.title = dict.ttl_admin; admBtn.setAttribute("aria-label", dict.ttl_admin); }
    const clrBtn = document.getElementById("clearSearchBtn");
    if (clrBtn) clrBtn.setAttribute("aria-label", dict.ttl_clear);
    const hcBtn = document.getElementById("holidayCloseBtn");
    if (hcBtn) hcBtn.setAttribute("aria-label", dict.ttl_close);
    const mcBtn = document.getElementById("modalCloseBtn");
    if (mcBtn) mcBtn.setAttribute("aria-label", dict.ttl_close);
    const tcBtn = document.getElementById("toolModalCloseBtn");
    if (tcBtn) tcBtn.setAttribute("aria-label", dict.ttl_close);
    if (window.YaHalyavaTools && typeof window.YaHalyavaTools.refreshLang === "function") {
      window.YaHalyavaTools.refreshLang();
    }
  }

  function resolveImageUrl(uri) {
    const fb = "assets/img_hero_promo_1796315687994.jpg";
    if (window.YaHalyavaStore) {
      return window.YaHalyavaStore.safeImageUrl(uri, fb);
    }
    return uri || fb;
  }

  function resolveLocalDrawableFallbackUrl(uri) {
    const resolved = resolveImageUrl(uri);
    if (resolved.startsWith("assets/") && !resolved.startsWith("assets/live_")) {
      return `../app/src/main/res/drawable/${resolved.slice("assets/".length)}`;
    }
    return "assets/img_deal_samples_1796315687202.jpg";
  }

  function resolveRawFallbackUrl(uri) {
    const resolved = resolveImageUrl(uri);
    if (resolved.startsWith("assets/") && !resolved.startsWith("assets/live_")) {
      return `https://raw.githubusercontent.com/waveyaro/YaHalyva-App/main/app/src/main/res/drawable/${resolved.slice("assets/".length)}`;
    }
    return "https://raw.githubusercontent.com/waveyaro/YaHalyva-App/main/app/src/main/res/drawable/img_deal_samples_1796315687202.jpg";
  }

  window.handleYaHalyavaImgError = function (img) {
    const step = Number(img.dataset.errStep || "0");
    if (step === 0 && img.dataset.localFallback) {
      img.dataset.errStep = "1";
      img.src = img.dataset.localFallback;
      return;
    }
    if (step <= 1 && img.dataset.rawFallback) {
      img.dataset.errStep = "2";
      img.src = img.dataset.rawFallback;
      return;
    }
    img.style.display = "none";
  };

  function partnerRegionOf(deal) {
    const k = (deal.syncKey || "").toLowerCase();
    if (k.startsWith("sponsored_ua_") || (deal.brandName || "").includes("UA")) return "ua";
    if (k.startsWith("sponsored_de_") || (deal.brandName || "").includes("DE")) return "de";
    return null;
  }

  function showToast(msg) {
    const el = document.getElementById("toastBanner");
    el.textContent = msg;
    clearTimeout(showToast._t);
    clearTimeout(showToast._hideT);
    el.classList.remove("is-entering", "is-leaving");
    el.hidden = false;
    void el.offsetWidth;
    el.classList.add("is-entering");
    showToast._t = setTimeout(() => {
      el.classList.remove("is-entering");
      el.classList.add("is-leaving");
      showToast._hideT = setTimeout(() => {
        el.hidden = true;
        el.classList.remove("is-leaving");
      }, 200);
    }, 2400);
  }

  function toggleBookmark(syncKey) {
    if (state.savedKeys.includes(syncKey)) {
      state.savedKeys = state.savedKeys.filter((k) => k !== syncKey);
    } else {
      state.savedKeys = [...state.savedKeys, syncKey];
    }
    localStorage.setItem("yahalyava_saved", JSON.stringify(state.savedKeys));
    render();
  }

  function escapeHtml(str) {
    if (window.YaHalyavaStore) return window.YaHalyavaStore.escapeHtml(str);
    return String(str || "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function safeUrl(raw) {
    if (window.YaHalyavaStore) return window.YaHalyavaStore.safeUrl(raw);
    const val = String(raw || "").trim();
    return /^https?:\/\//i.test(val) ? val : "";
  }

  function copyPromo(code) {
    if (window.YaHalyavaGuard && window.YaHalyavaGuard.copyPromo) {
      window.YaHalyavaGuard.copyPromo(code);
    } else {
      navigator.clipboard?.writeText(code).catch(() => {});
    }
    const dict = I18N[state.lang] || I18N.uk;
    showToast(`${dict.copied}${code}`);
  }

  function openDealModal(rawDeal) {
    const deal = getLocalizedDeal(rawDeal);
    const dict = I18N[state.lang] || I18N.uk;
    const modal = document.getElementById("dealModal");
    const region = partnerRegionOf(deal);
    const pill = document.getElementById("modalRegionPill");
    if (region === "ua") {
      pill.hidden = false;
      pill.textContent = trLocal("ПАРТНЕР UA • РЕКЛАМА", "UA-PARTNER • ANZEIGE", "UA PARTNER • AD", "ПАРТНЁР UA • РЕКЛАМА");
    } else if (region === "de") {
      pill.hidden = false;
      pill.textContent = trLocal("DE PARTNER • ANZEIGE", "DE PARTNER • ANZEIGE", "DE PARTNER • AD", "DE ПАРТНЁР • РЕКЛАМА");
    } else {
      pill.hidden = true;
    }

    const visual = document.getElementById("modalVisual");
    const modalLocalFallback = resolveLocalDrawableFallbackUrl(deal.imageUri);
    const modalRawFallback = resolveRawFallbackUrl(deal.imageUri);
    const modalIsAid = Boolean(deal && (deal.category === "HUMANITARIAN" || /^(aid_news_|to4ka_aid_)/i.test(String(deal.syncKey || ""))));
    const modalWmSrc = modalIsAid ? "assets/yadopoboga-logo.png?v=sharp1" : "assets/yahalyava-badge-wm.png";
    visual.innerHTML = `<img src="${escapeHtml(resolveImageUrl(deal.imageUri))}" referrerpolicy="no-referrer" data-local-fallback="${escapeHtml(modalLocalFallback)}" data-raw-fallback="${escapeHtml(modalRawFallback)}" alt="${escapeHtml(deal.title)}" onerror="window.handleYaHalyavaImgError(this)" /><img class="yh-logo-wm-stamp is-modal" src="${modalWmSrc}" alt="" aria-hidden="true" />`;

    document.getElementById("modalBrand").textContent = deal.brandName || "YaHalyava";
    document.getElementById("modalExpiry").textContent = deal.expiresAtLabel || "";
    document.getElementById("modalTitle").textContent = cleanDisplayText(deal.title);

    const summaryClean = cleanDisplayText(deal.summary || "");
    const descClean = cleanDisplayText(deal.description || "");
    const normSummary = summaryClean.replace(/\.\.\.$/, "").slice(0, 60).toLowerCase();
    const isDuplicate = normSummary.length >= 20 && descClean.toLowerCase().startsWith(normSummary);
    const summaryEl = document.getElementById("modalSummary");
    summaryEl.textContent = summaryClean;
    summaryEl.hidden = !summaryClean || isDuplicate;
    document.getElementById("modalDescription").textContent = descClean || summaryClean;

    const promoBtn = document.getElementById("modalPromoBtn");
    if (deal.promoCode) {
      promoBtn.hidden = false;
      promoBtn.textContent = `${dict.modal_promo_prefix || "Code: "}${deal.promoCode}`;
      promoBtn.onclick = () => copyPromo(deal.promoCode);
    } else {
      promoBtn.hidden = true;
    }

    const urlBtn = document.getElementById("modalOpenUrlBtn");
    const lockedBtn = document.getElementById("modalLockedUrlBtn");
    const reviewNote = document.getElementById("modalLinkReviewNote");
    const safeTarget = safeUrl(deal.targetUrl);
    const linkApproved = deal.isLinkApproved !== false;
    if (safeTarget && linkApproved) {
      urlBtn.href = safeTarget;
      urlBtn.onclick = null;
      urlBtn.textContent = dict.modal_open_offer || "Open Offer ↗";
      urlBtn.hidden = false;
      if (lockedBtn) lockedBtn.hidden = true;
      if (reviewNote) reviewNote.hidden = true;
    } else if (safeTarget && !linkApproved) {
      urlBtn.removeAttribute("href");
      urlBtn.onclick = (ev) => { ev.preventDefault(); return false; };
      urlBtn.hidden = true;
      if (lockedBtn) {
        lockedBtn.hidden = false;
        lockedBtn.textContent = dict.link_review_pill;
      }
      if (reviewNote) {
        reviewNote.hidden = false;
        reviewNote.textContent = dict.link_review_note;
      }
    } else {
      urlBtn.removeAttribute("href");
      urlBtn.onclick = (ev) => { ev.preventDefault(); return false; };
      urlBtn.hidden = true;
      if (lockedBtn) lockedBtn.hidden = true;
      if (reviewNote) reviewNote.hidden = true;
    }
    const shareBtn = document.getElementById("modalShareBtn");
    if (shareBtn) {
      shareBtn.textContent = dict.modal_share || "↗ Share";
      shareBtn.onclick = () => {
        const shareTitle = cleanDisplayText(deal.title || "YaHalyava");
        const shareText = `${shareTitle}${deal.promoCode ? ` • ${dict.modal_promo_prefix || "Code: "}${deal.promoCode}` : ""}`;
        if (window.YaHalyavaTools && typeof window.YaHalyavaTools.shareItem === "function") {
          window.YaHalyavaTools.shareItem({ title: shareTitle, text: shareText, url: "https://yahalyva.pp.ua/" });
        }
      };
    }
    const voteSlot = document.getElementById("modalVoteSlot");
    if (voteSlot) {
      const gh = window.YaHalyavaGrowth;
      const dKey = deal.syncKey || deal.id || deal.title || "";
      voteSlot.dataset.dealKey = dKey;
      voteSlot.dataset.dealTitle = deal.title || "";
      if (!voteSlot.dataset.ghBound) {
        voteSlot.dataset.ghBound = "1";
        voteSlot.addEventListener("click", async (ev) => {
          const btn = ev.target && ev.target.closest ? ev.target.closest("[data-vote-act]") : null;
          if (!btn || !window.YaHalyavaGrowth) return;
          const k = voteSlot.dataset.dealKey || "";
          const t = voteSlot.dataset.dealTitle || "";
          await window.YaHalyavaGrowth.castDealVote(k, t, btn.dataset.voteAct);
          voteSlot.innerHTML = window.YaHalyavaGrowth.renderVoteBarHtml(k, t);
        });
      }
      if (gh && typeof gh.renderVoteBarHtml === "function" && dKey) {
        voteSlot.innerHTML = gh.renderVoteBarHtml(dKey, deal.title || "");
      } else {
        voteSlot.innerHTML = "";
      }
    }
    renderAdSlot("modalAdSlot", "DETAIL_BOTTOM");
    modal.hidden = false;
    document.getElementById("modalCloseBtn").focus();
  }

  function createDealCardElement(rawDeal) {
    const deal = getLocalizedDeal(rawDeal);
    const region = partnerRegionOf(deal);
    const isSaved = state.savedKeys.includes(deal.syncKey);
    const dict = I18N[state.lang] || I18N.uk;

    const card = document.createElement("article");
    card.className = "deal-card focusable";
    if (region === "ua") card.classList.add("is-sponsored-ua");
    if (region === "de") card.classList.add("is-sponsored-de");
    card.tabIndex = 0;

    const ribbonHtml = region
      ? `<div class="partner-ribbon ${region}">
           <span>✓ ${region === "ua" ? trLocal("ПАРТНЕР UA • РЕКЛАМА", "UA-PARTNER • ANZEIGE", "UA PARTNER • AD", "ПАРТНЁР UA • РЕКЛАМА") : trLocal("DE PARTNER • ANZEIGE", "DE PARTNER • ANZEIGE", "DE PARTNER • AD", "DE ПАРТНЁР • РЕКЛАМА")}</span>
           <span class="ribbon-sub">${region === "ua" ? trLocal("Україна", "Ukraine", "Ukraine", "Украина") : trLocal("Deutschland", "Deutschland", "Germany", "Германия")}</span>
         </div>`
      : "";

    const promoHtml = deal.promoCode
      ? `<button class="promo-copy-btn focusable" type="button">${escapeHtml(deal.promoCode)}</button>`
      : "";

    const cardEditBtnHtml = state.isAdminUnlocked
      ? `<button class="card-edit-btn focusable" type="button" title="${escapeHtml(dict.ttl_edit)}" aria-label="${escapeHtml(dict.ttl_edit)}">✎</button>`
      : "";

    const cardLocalFallback = resolveLocalDrawableFallbackUrl(deal.imageUri);
    const cardRawFallback = resolveRawFallbackUrl(deal.imageUri);
    const cardIsAid = Boolean(deal && (deal.category === "HUMANITARIAN" || /^(aid_news_|to4ka_aid_)/i.test(String(deal.syncKey || ""))));
    const cardWmSrc = cardIsAid ? "assets/yadopoboga-logo.png?v=sharp1" : "assets/yahalyava-badge-wm.png";
    const catLabel = getBuiltInCategoryLabel(deal.category);
    card.innerHTML = `
      ${ribbonHtml}
      <div class="card-visual">
        <img src="${escapeHtml(resolveImageUrl(deal.imageUri))}" referrerpolicy="no-referrer" data-local-fallback="${escapeHtml(cardLocalFallback)}" data-raw-fallback="${escapeHtml(cardRawFallback)}" alt="${escapeHtml(deal.title)}" onerror="window.handleYaHalyavaImgError(this)" />
        <div class="visual-top-row">
          <div class="visual-badges">
            ${deal.badge ? `<span class="badge-pill">${escapeHtml(deal.badge)}</span>` : ""}
            <span class="badge-pill cat">${escapeHtml(catLabel)}</span>
          </div>
          <div style="display:flex;gap:6px;align-items:center;">
            ${cardEditBtnHtml}
            <button class="bookmark-btn focusable ${isSaved ? "is-saved" : ""}" type="button" aria-label="${escapeHtml(dict.ttl_save)}">${isSaved ? "★" : "☆"}</button>
          </div>
        </div>
        <div class="visual-bottom-left">
          <img class="yh-logo-wm-stamp" src="${cardWmSrc}" alt="" aria-hidden="true" />
          <span class="visual-brand-pill">${escapeHtml(deal.brandName || "YaHalyava")}</span>
        </div>
        <span class="watermark-pill">YaHalyava</span>
      </div>
      <div class="card-body">
        <h3 class="card-title">${escapeHtml(deal.title)}</h3>
        <p class="card-summary">${escapeHtml(deal.summary)}</p>
        ${deal.isLinkApproved === false ? `<div style="margin-bottom:8px;"><span class="status-pill st-pending" style="font-size:0.74em;">${escapeHtml(dict.link_review_pill)}</span></div>` : ""}
        <div class="card-footer">
          <span class="expiry-label">${escapeHtml(deal.expiresAtLabel || "")}</span>
          <div style="display:flex;gap:6px;align-items:center;">
            ${promoHtml}
            <button class="claim-btn focusable" type="button">${escapeHtml(deal.isLinkApproved === false ? dict.details_btn : dict.claim)}</button>
          </div>
        </div>
      </div>
    `;

    card.addEventListener("click", (e) => {
      if (e.target.closest(".card-edit-btn")) {
        e.stopPropagation();
        state.adminEditingKey = deal.syncKey;
        state.nav = "admin";
        render({ refreshUser: false, refreshAdmin: true });
        window.scrollTo({ top: 0, behavior: "smooth" });
        return;
      }
      if (e.target.closest(".bookmark-btn")) {
        e.stopPropagation();
        toggleBookmark(deal.syncKey);
        return;
      }
      if (e.target.closest(".promo-copy-btn")) {
        e.stopPropagation();
        copyPromo(deal.promoCode);
        return;
      }
      if (e.target.closest(".claim-btn")) {
        e.stopPropagation();
        if (deal.isLinkApproved !== false) {
          const target = safeUrl(deal.targetUrl);
          if (target) {
            window.open(target, "_blank", "noopener,noreferrer");
            return;
          }
        }
        openDealModal(deal);
        return;
      }
      openDealModal(deal);
    });

    card.addEventListener("keydown", (e) => {
      if (e.key === "Enter" || e.key === " ") {
        if (document.activeElement === card) {
          e.preventDefault();
          openDealModal(deal);
        }
      }
    });

    return card;
  }

  /* =========================================================
     PASSWORD HELPERS (WebCrypto PBKDF2 + fallback)
     ========================================================= */
  function hexToBytes(hex) {
    const out = new Uint8Array(hex.length / 2);
    for (let i = 0; i < hex.length; i += 2) {
      out[i / 2] = parseInt(hex.slice(i, i + 2), 16);
    }
    return out;
  }

  function bytesToHex(buf) {
    return Array.from(new Uint8Array(buf)).map((b) => b.toString(16).padStart(2, "0")).join("");
  }

  function simpleSaltHash(password, saltHex) {
    const str = `${saltHex}:${password}`;
    let h1 = 0x811c9dc5;
    let h2 = 0x9e3779b9;
    for (let i = 0; i < str.length; i++) {
      const c = str.charCodeAt(i);
      h1 = Math.imul(h1 ^ c, 0x01000193) >>> 0;
      h2 = Math.imul(h2 ^ (c + i), 0x85ebca6b) >>> 0;
    }
    return `fb_${h1.toString(16).padStart(8, "0")}${h2.toString(16).padStart(8, "0")}`;
  }

  async function verifyPbkdf2(password, saltHex, expectedHashHex) {
    if (String(expectedHashHex || "").startsWith("fb_")) {
      return simpleSaltHash(password, saltHex) === expectedHashHex;
    }
    if (!window.crypto?.subtle) return false;
    const enc = new TextEncoder().encode(password);
    const keyMaterial = await window.crypto.subtle.importKey("raw", enc, "PBKDF2", false, ["deriveBits"]);
    const bits = await window.crypto.subtle.deriveBits(
      { name: "PBKDF2", salt: hexToBytes(saltHex), iterations: 10000, hash: "SHA-256" },
      keyMaterial,
      256
    );
    return bytesToHex(bits).toLowerCase() === expectedHashHex.toLowerCase();
  }

  async function hashPbkdf2(password) {
    const rand = new Uint8Array(16);
    if (window.crypto?.getRandomValues) {
      window.crypto.getRandomValues(rand);
    } else {
      for (let i = 0; i < 16; i++) rand[i] = Math.floor(Math.random() * 256);
    }
    const saltHex = bytesToHex(rand);
    if (!window.crypto?.subtle) {
      return { saltHex, hashHex: simpleSaltHash(password, saltHex) };
    }
    const enc = new TextEncoder().encode(password);
    const keyMaterial = await window.crypto.subtle.importKey("raw", enc, "PBKDF2", false, ["deriveBits"]);
    const bits = await window.crypto.subtle.deriveBits(
      { name: "PBKDF2", salt: rand, iterations: 10000, hash: "SHA-256" },
      keyMaterial,
      256
    );
    return { saltHex, hashHex: bytesToHex(bits) };
  }

  function wirePasswordToggles(root) {
    root.querySelectorAll("[data-toggle-pass]").forEach((btn) => {
      btn.onclick = () => {
        const input = root.querySelector(`#${btn.dataset.togglePass}`);
        if (!input) return;
        const show = input.type === "password";
        input.type = show ? "text" : "password";
        btn.textContent = show ? "🙈" : "👁️";
      };
    });
  }

  function normalizePhone(raw) {
    const trimmed = String(raw || "").trim();
    if (!trimmed) return "";
    const hasPlus = trimmed.startsWith("+");
    const digits = trimmed.replace(/\D/g, "");
    if (digits.length < 9 || digits.length > 15) return "";
    return hasPlus ? `+${digits}` : digits;
  }

  function phoneDigitsOnly(raw) {
    return String(raw || "").replace(/\D/g, "");
  }

  function isValidEmail(email) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(String(email || "").trim());
  }

  function findUserByContact(contactRaw) {
    const trimmed = String(contactRaw || "").trim();
    if (!trimmed) return null;
    const lower = trimmed.toLowerCase();
    const norm = normalizePhone(trimmed);
    const digits = norm ? phoneDigitsOnly(norm) : "";
    return state.usersList.find((u) => {
      if ((u.email || "").trim().toLowerCase() === lower) return true;
      if (digits) {
        const uDigits = phoneDigitsOnly(u.phone || "");
        if (uDigits && uDigits === digits) return true;
      }
      return false;
    }) || null;
  }

  function secureRandomInt(min, max) {
    const span = max - min + 1;
    if (window.crypto && typeof window.crypto.getRandomValues === "function") {
      const buf = new Uint32Array(1);
      window.crypto.getRandomValues(buf);
      return min + (buf[0] % span);
    }
    return min + Math.floor(Math.random() * span);
  }

  function generateHumanChallenge() {
    const isAdd = secureRandomInt(0, 1) === 1;
    if (isAdd) {
      const left = secureRandomInt(3, 19);
      const right = secureRandomInt(2, 15);
      return { left, right, isAdd: true, prompt: `${left} + ${right} = ?`, answer: left + right };
    }
    const right = secureRandomInt(2, 12);
    const answer = secureRandomInt(2, 15);
    const left = right + answer;
    return { left, right, isAdd: false, prompt: `${left} − ${right} = ?`, answer };
  }

  function updateHomeFeedbackCta() {
    const t = document.getElementById("homeFeedbackTitle");
    const s = document.getElementById("homeFeedbackSub");
    const b = document.getElementById("homeFeedbackBtn");
    if (!t || !s || !b) return;
    const copy = {
      uk: ["💬 Знайшли помилку чи маєте ідею?", "Напишіть нам — доступно після реєстрації за Email або телефоном", "Написати"],
      ru: ["💬 Нашли ошибку или есть идея?", "Напишите нам — доступно после регистрации по Email или телефону", "Написать"],
      en: ["💬 Found a bug or have an idea?", "Write to us — available after registering with Email or phone", "Write"],
      de: ["💬 Fehler gefunden oder eine Idee?", "Schreiben Sie uns — nach Registrierung per E-Mail oder Telefon", "Schreiben"]
    };
    const [title, sub, btn] = copy[state.lang] || copy.uk;
    t.textContent = title;
    s.textContent = sub;
    b.textContent = btn;
  }

  function renderHomeAdPromoBanner() {
    const copyEl = document.getElementById("homeAdPromoCopy");
    const priceBtn = document.getElementById("homeAdPromoPricingBtn");
    const cabBtn = document.getElementById("homeAdPromoCabinetBtn");
    if (!copyEl || !priceBtn || !cabBtn) return;
    const copy = {
      uk: [
        "😂 ТУТ МОГЛА БУТИ ВАША РЕКЛАМА!\nАле ви ще думаєте…\nА конкуренти вже рекламуються! 😂\nНе гальмуй — замовляй! YaHalyava",
        "Прайс і замовлення (₴/€/$/₿) →",
        "Кабінет"
      ],
      ru: [
        "😂 ТУТ МОГЛА БЫТЬ ВАША РЕКЛАМА!\nНо вы всё ещё думаете…\nА конкуренты уже рекламируются! 😂\nНе тормози — заказывай! YaHalyava",
        "Расценки и заказ (₴/€/$/₿) →",
        "Кабинет"
      ],
      en: [
        "😂 YOUR AD COULD BE RIGHT HERE!\nWhile you're still thinking…\nyour competitors are already advertising! 😂\nDon't wait — order now! YaHalyava",
        "Ad Rates & Order ($/€/₿/₴) →",
        "Cabinet"
      ],
      de: [
        "😂 HIER KÖNNTE IHRE WERBUNG STEHEN!\nWährend Sie noch überlegen…\nwerben Ihre Konkurrenten bereits! 😂\nNicht zögern — jetzt buchen! YaHalyava",
        "Preise & Buchen (€/$/₿/₴) →",
        "Konto"
      ]
    };
    const [text, pricingLbl, cabLbl] = copy[state.lang] || copy.uk;
    copyEl.textContent = text;
    priceBtn.textContent = pricingLbl;
    const adv = (window.YaHalyavaMenu && typeof window.YaHalyavaMenu.getCurrentAdvertiser === "function")
      ? window.YaHalyavaMenu.getCurrentAdvertiser()
      : null;
    cabBtn.textContent = adv ? `🏢 ${adv.companyName}` : cabLbl;
  }

  function resumeFeedbackIfPending() {
    if (state.returnToSubmit) {
      state.returnToSubmit = false;
      state.userSubTab = "submit";
      state.nav = "user";
      renderUserCabinet();
      return;
    }
    if (!state.returnToFeedback) return;
    state.returnToFeedback = false;
    setTimeout(() => {
      if (window.YaHalyavaMenu && typeof window.YaHalyavaMenu.openFeedbackModal === "function") {
        window.YaHalyavaMenu.openFeedbackModal(buildMenuCtx());
      }
    }, 0);
  }

  function computeWeeklyHunter() {
    const subs = window.YaHalyavaStore && window.YaHalyavaStore.local && Array.isArray(window.YaHalyavaStore.local.submissions)
      ? window.YaHalyavaStore.local.submissions
      : [];
    const approved = subs.filter((s) => s && s.status === "APPROVED" && String(s.authorName || "").trim());
    if (approved.length === 0) return null;
    const weekAgo = Date.now() - 7 * 24 * 60 * 60 * 1000;
    const recent = approved.filter((s) => Number(s.approvedAt || s.createdAt || 0) >= weekAgo);
    const pool = recent.length > 0 ? recent : approved;
    const counts = new Map();
    pool.forEach((s) => {
      const name = String(s.authorName || "").trim();
      counts.set(name, (counts.get(name) || 0) + 1);
    });
    let bestName = "";
    let bestCount = 0;
    counts.forEach((cnt, name) => {
      if (cnt > bestCount) { bestCount = cnt; bestName = name; }
    });
    return bestName ? { name: bestName, count: bestCount, isWeekly: recent.length > 0 } : null;
  }

  function renderShareFindCard() {
    const card = document.getElementById("homeShareFindCard");
    if (!card) return;
    const titleEl = document.getElementById("homeShareFindTitle");
    const subEl = document.getElementById("homeShareFindSub");
    const btnEl = document.getElementById("homeShareFindBtn");
    const pillEl = document.getElementById("weeklyHunterPill");
    const i18n = {
      uk: {
        title: "🎁 Поділися знахідкою!",
        sub: "Знайшли халяву, пробник чи промокод? Після перевірки адміном отримаєте +15 балів і шанс стати «Мисливцем тижня»!",
        btn: "Поділитися →",
        beFirst: "Стань першим мисливцем тижня!"
      },
      de: {
        title: "🎁 Teile deinen Deal-Fund!",
        sub: "Gratisprobe oder Gutschein entdeckt? Nach Prüfung gibt es +15 Punkte und das „Jäger der Woche“-Badge!",
        btn: "Teilen →",
        beFirst: "Werde erster Jäger der Woche!"
      },
      en: {
        title: "🎁 Share Your Find!",
        sub: "Spotted a freebie or promo code? After admin review you earn +15 coins and a shot at Hunter of the Week!",
        btn: "Share →",
        beFirst: "Be the first Hunter of the Week!"
      },
      ru: {
        title: "🎁 Поделись находкой!",
        sub: "Нашли халяву, пробник или промокод? После проверки админом получите +15 баллов и значок «Охотник недели»!",
        btn: "Поделиться →",
        beFirst: "Стань первым охотником недели!"
      }
    }[state.lang] || {
      title: "🎁 Поділися знахідкою!",
      sub: "Знайшли халяву, пробник чи промокод? Після перевірки адміном отримаєте +15 балів і шанс стати «Мисливцем тижня»!",
      btn: "Поділитися →",
      beFirst: "Стань першим мисливцем тижня!"
    };
    if (titleEl) titleEl.textContent = i18n.title;
    if (subEl) subEl.textContent = i18n.sub;
    if (btnEl) btnEl.textContent = i18n.btn;
    if (pillEl) {
      const hunter = computeWeeklyHunter();
      pillEl.hidden = false;
      pillEl.textContent = hunter
        ? `🏆 ${hunter.name} (${hunter.count})`
        : `✨ ${i18n.beFirst}`;
    }
  }

  /* =========================================================
     USER CABINET (ВХІД / РЕЄСТРАЦІЯ / ВІДНОВЛЕННЯ / ПРОФІЛЬ)
     ========================================================= */
  function updateMenuUserSummary() {
    const userBtn = document.getElementById("openUserCabinetBtn");
    if (userBtn) userBtn.classList.toggle("is-active-user", Boolean(state.currentUser));
    const menuSummary = document.getElementById("menuUserSummary");
    if (menuSummary) {
      menuSummary.textContent = state.currentUser
        ? `${state.currentUser.fullName} • ${state.currentUser.bonusPoints || 0} бонусних балів`
        : "Реєструйтесь, збирайте бонусні бали та проходьте квіз мисливця за знижками.";
    }
  }

  const WEB_GOOGLE_CLIENT_ID = "677619470802-7161fqdr7d7s58shblqiilck8p1ctg3e.apps.googleusercontent.com";

  function decodeGoogleJwtPayload(token) {
    try {
      const part = String(token || "").split(".")[1];
      if (!part) return null;
      const b64 = part.replace(/-/g, "+").replace(/_/g, "/");
      const pad = b64.length % 4 ? "=".repeat(4 - (b64.length % 4)) : "";
      const bin = atob(b64 + pad);
      const bytes = new Uint8Array(bin.length);
      for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
      const jsonStr = typeof TextDecoder === "function"
        ? new TextDecoder("utf-8").decode(bytes)
        : decodeURIComponent(escape(bin));
      return JSON.parse(jsonStr);
    } catch (_) {
      return null;
    }
  }

  async function handleWebGoogleCredential(response) {
    const payload = decodeGoogleJwtPayload(response && response.credential);
    if (!payload || !payload.email) {
      showToast("Не вдалося прочитати профіль Google.");
      return;
    }
    const CU = window.YaHalyavaCloudUsers;
    const email = String(payload.email).trim().toLowerCase();
    const displayName = String(payload.name || email.split("@")[0] || "Користувач").trim();

    let fbSession = null;
    if (CU && response && response.credential) {
      try {
        fbSession = await CU.signInWithGoogleIdToken(response.credential);
      } catch (_) {}
    }
    const isAdminEmail = fbSession && fbSession.email === (CU ? CU.ADMIN_EMAIL : "waveyaro@gmail.com");
    if (CU && !isAdminEmail) {
      const check = await CU.checkAccessBlocked({ email, uid: fbSession ? fbSession.uid : "" }).catch(() => ({ blocked: false }));
      if (check && check.blocked) {
        showToast(CU.buildBlockMessage("Вхід заблоковано адміністратором"));
        return;
      }
    }

    const existing = findUserByContact(email);
    let activeUser = null;
    if (existing) {
      if (existing.isActive === false && !isAdminEmail) {
        showToast("Акаунт тимчасово заблоковано адміністратором");
        return;
      }
      activeUser = Object.assign({}, existing, {
        firebaseUid: (fbSession && fbSession.uid) || existing.firebaseUid || "",
        lastLoginMethod: "GOOGLE",
        lastLoginAt: Date.now()
      });
      state.usersList = (state.usersList || []).map((u) => (String(u.id) === String(existing.id) ? activeUser : u));
      writeJsonStorage("yahalyava_users_list", state.usersList);
      state.currentUser = activeUser;
      state.userSubTab = "profile";
      writeJsonStorage("yahalyava_current_user", state.currentUser);
      showToast(`Вітаємо через Google, ${existing.fullName}!`);
    } else {
      activeUser = {
        id: "u_g_" + Date.now(),
        firebaseUid: (fbSession && fbSession.uid) || "",
        fullName: displayName,
        email,
        phone: "",
        region: state.region === "ALL" ? "UA" : (state.region || "UA"),
        isActive: true,
        bonusPoints: 50,
        authProvider: "GOOGLE",
        lastLoginMethod: "GOOGLE",
        googleSub: String(payload.sub || ""),
        createdAt: Date.now(),
        lastLoginAt: Date.now()
      };
      state.usersList = [activeUser].concat(state.usersList || []);
      writeJsonStorage("yahalyava_users_list", state.usersList);
      state.currentUser = activeUser;
      state.userSubTab = "profile";
      writeJsonStorage("yahalyava_current_user", state.currentUser);
      showToast(`Вітаємо через Google, ${activeUser.fullName}! +50 балів`);
    }

    if (CU && activeUser) {
      CU.syncUserToCloud(activeUser, "GOOGLE", !existing).then((meta) => {
        if (!meta) return;
        const enriched = Object.assign({}, activeUser, {
          docId: meta.docId || activeUser.docId,
          firebaseUid: meta.firebaseUid || activeUser.firebaseUid,
          registrationIp: activeUser.registrationIp || meta.ip || "",
          lastIp: meta.ip || activeUser.lastIp || "",
          deviceId: meta.deviceId || "",
          deviceLabel: meta.deviceLabel || "",
          platform: "WEB"
        });
        state.usersList = (state.usersList || []).map((u) => (String(u.id) === String(activeUser.id) ? enriched : u));
        writeJsonStorage("yahalyava_users_list", state.usersList);
        if (state.currentUser && String(state.currentUser.id) === String(activeUser.id)) {
          state.currentUser = enriched;
          writeJsonStorage("yahalyava_current_user", enriched);
        }
        if (window.YaHalyavaAdminCommunity && typeof window.YaHalyavaAdminCommunity.markCloudUsersStale === "function") {
          window.YaHalyavaAdminCommunity.markCloudUsersStale(Boolean(CU.isAdminSignedIn()));
        }
      }).catch(() => {});
    }

    render({ refreshUser: true, refreshAdmin: isAdminEmail });
    resumeFeedbackIfPending();
  }

  function initWebGoogleSignIn(slotEl, attempt) {
    if (!slotEl) return;
    const n = Number(attempt) || 0;
    if (!window.google || !window.google.accounts || !window.google.accounts.id) {
      if (n < 12) {
        setTimeout(() => initWebGoogleSignIn(slotEl, n + 1), 350);
      } else {
        slotEl.innerHTML = `<span style="font-size:0.82em;color:var(--text-muted);">Google-вхід тимчасово недоступний у цьому браузері — скористайтеся Email/телефоном нижче.</span>`;
      }
      return;
    }
    try {
      slotEl.innerHTML = "";
      window.google.accounts.id.initialize({
        client_id: WEB_GOOGLE_CLIENT_ID,
        callback: handleWebGoogleCredential,
        auto_select: false
      });
      window.google.accounts.id.renderButton(slotEl, {
        theme: "outline",
        size: "large",
        shape: "pill",
        text: "continue_with",
        locale: state.lang === "ru" ? "ru" : "uk"
      });
    } catch (_) {
      slotEl.innerHTML = `<span style="font-size:0.82em;color:var(--text-muted);">Помилка ініціалізації Google-входу — увійдіть через Email/телефон нижче.</span>`;
    }
  }

  function renderUserCabinet() {
    updateMenuUserSummary();
    if (state.nav !== "user") return;
    const box = document.getElementById("userCabinetContainer");

    if (!state.currentUser) {
      const tab = state.userAuthTab || "login";
      let regChallenge = tab === "register" ? generateHumanChallenge() : null;
      box.innerHTML = `
        <div class="section-heading-row">
          <h2>Кабінет мисливця за шарою</h2>
          <button class="secondary-btn" id="userBackBtn" type="button">← Назад</button>
        </div>

        ${state.returnToFeedback ? `
          <div class="feedback-auth-gate is-hint">
            <p>💬 <strong>Щоб надіслати відгук:</strong> увійдіть або зареєструйтеся за Email чи номером телефону — після цього форма відгуку відкриється автоматично.</p>
          </div>
        ` : ""}
        ${state.returnToSubmit ? `
          <div class="feedback-auth-gate is-hint">
            <p>🎁 <strong>Щоб поділитися знахідкою:</strong> увійдіть або зареєструйтеся — і одразу відкриється форма додавання акції.</p>
          </div>
        ` : ""}

        <div class="social-auth-card" style="padding:12px 14px;border:1px solid var(--outline);border-radius:14px;background:var(--surface-alt);display:flex;flex-direction:column;gap:8px;margin-bottom:12px;">
          <strong style="font-size:0.9em;">Швидкий вхід / реєстрація через Google</strong>
          <div id="webGoogleSignInBtn" style="min-height:42px;display:flex;align-items:center;flex-wrap:wrap;gap:8px;">
            <span style="font-size:0.84em;color:var(--text-muted);">Завантаження кнопки Google...</span>
          </div>
          <span style="font-size:0.78em;color:var(--text-muted);">Або увійдіть / зареєструйтеся за Email чи телефоном нижче.</span>
        </div>

        <div class="cabinet-tabs" role="tablist">
          <button class="cabinet-tab ${tab === "login" ? "is-active" : ""}" data-utab="login" type="button">Вхід</button>
          <button class="cabinet-tab ${tab === "register" ? "is-active" : ""}" data-utab="register" type="button">Реєстрація</button>
          <button class="cabinet-tab ${tab === "recover" ? "is-active" : ""}" data-utab="recover" type="button">Відновлення</button>
        </div>

        ${tab === "login" ? `
          <p style="margin:0;color:var(--text-muted);font-size:0.9em;">Увійдіть за вашим Email або телефоном та паролем:</p>
          <div class="form-grid">
            <div class="form-field">
              <label for="userLoginContact">Email або номер телефону</label>
              <input id="userLoginContact" type="text" autocomplete="username" placeholder="example@gmail.com або +380..." />
            </div>
            <div class="form-field">
              <label for="userLoginPassword">Пароль</label>
              <div class="password-wrap">
                <input id="userLoginPassword" type="password" autocomplete="current-password" placeholder="Введіть пароль..." />
                <button class="password-toggle-btn" type="button" data-toggle-pass="userLoginPassword" aria-label="Показати пароль">👁️</button>
              </div>
            </div>
          </div>
          <div style="display:flex;gap:10px;flex-wrap:wrap;align-items:center;">
            <button class="primary-btn" id="userLoginSubmitBtn" type="button">Увійти в кабінет</button>
            <button class="secondary-btn" id="goRegisterHintBtn" type="button">Немає акаунту? Реєстрація (+50 балів)</button>
          </div>
        ` : ""}

        ${tab === "register" ? `
          <p style="margin:0;color:var(--text-muted);font-size:0.9em;">Створіть акаунт і отримайте <strong>+50 бонусних балів</strong> на старті. Вкажіть <strong>Email або номер телефону</strong> (можна обидва):</p>
          <div class="form-grid">
            <div class="form-field">
              <label for="regNameInput">Ім'я або нікнейм *</label>
              <input id="regNameInput" type="text" placeholder="Наприклад: Ярослав" />
            </div>
            <div class="form-field">
              <label for="regEmailInput">Email (або телефон нижче)</label>
              <input id="regEmailInput" type="email" autocomplete="email" placeholder="example@gmail.com" />
            </div>
            <div class="form-field">
              <label for="regPhoneInput">Телефон (+380...)</label>
              <input id="regPhoneInput" type="tel" autocomplete="tel" placeholder="+380..." />
            </div>
            <div class="form-field">
              <label for="regRegionSelect">Регіон акцій</label>
              <select id="regRegionSelect">
                <option value="UA">Україна (UA)</option>
                <option value="DE">Німеччина (DE)</option>
                <option value="ALL">Україна + Німеччина</option>
              </select>
            </div>
            <div class="form-field">
              <label for="regPassInput">Пароль (мін. 6 символів) *</label>
              <div class="password-wrap">
                <input id="regPassInput" type="password" autocomplete="new-password" placeholder="Придумайте пароль" />
                <button class="password-toggle-btn" type="button" data-toggle-pass="regPassInput" aria-label="Показати пароль">👁️</button>
              </div>
            </div>
            <div class="form-field">
              <label for="regPassConfirmInput">Повторіть пароль *</label>
              <div class="password-wrap">
                <input id="regPassConfirmInput" type="password" autocomplete="new-password" placeholder="Повторіть пароль" />
                <button class="password-toggle-btn" type="button" data-toggle-pass="regPassConfirmInput" aria-label="Показати пароль">👁️</button>
              </div>
            </div>
          </div>
          <div class="hp-trap" aria-hidden="true">
            <label for="regWebsiteHp">Website</label>
            <input id="regWebsiteHp" type="text" tabindex="-1" autocomplete="off" />
          </div>
          <div class="human-check-box">
            <div class="human-check-head">
              <strong>🛡️ Перевірка: ви людина?</strong>
            </div>
            <p class="human-check-hint">Розв'яжіть простий приклад для захисту від автоматичних реєстрацій:</p>
            <div class="human-check-row">
              <span class="human-check-q" id="regCaptchaQ">${escapeHtml(regChallenge.prompt)}</span>
              <input class="human-check-input" id="regCaptchaInput" type="text" inputmode="numeric" autocomplete="off" placeholder="Відповідь" />
              <button class="human-check-refresh focusable" id="regCaptchaRefresh" type="button" aria-label="Оновити приклад">↻</button>
            </div>
          </div>
          <div>
            <button class="primary-btn" id="userRegisterSubmitBtn" type="button">Зареєструватися (+50 балів)</button>
          </div>
          <p class="auth-storage-note">ℹ️ Веб-акаунти за Email/телефоном та їхні відгуки зберігаються локально в цьому браузері.</p>
        ` : ""}

        ${tab === "recover" ? `
          <p style="margin:0;color:var(--text-muted);font-size:0.9em;">Введіть ваш Email або телефон для отримання коду відновлення:</p>
          <div class="form-grid">
            <div class="form-field">
              <label for="recContactInput">Email або телефон</label>
              <input id="recContactInput" type="text" value="${escapeHtml(state.userRecoveryTarget || "")}" placeholder="example@gmail.com" />
            </div>
          </div>
          <div>
            <button class="secondary-btn" id="recRequestCodeBtn" type="button">Згенерувати код відновлення</button>
          </div>
          ${state.userRecoveryCode ? `
            <div class="tool-result-item">
              <strong>Код відновлення: ${escapeHtml(state.userRecoveryCode)}</strong>
              <span>Введіть цей код та новий пароль нижче:</span>
            </div>
            <div class="form-grid">
              <div class="form-field">
                <label for="recCodeInput">Код (6 цифр)</label>
                <input id="recCodeInput" type="text" placeholder="123456" />
              </div>
              <div class="form-field">
                <label for="recNewPassInput">Новий пароль (мін. 6 символів)</label>
                <div class="password-wrap">
                  <input id="recNewPassInput" type="password" placeholder="Новий пароль" />
                  <button class="password-toggle-btn" type="button" data-toggle-pass="recNewPassInput" aria-label="Показати пароль">👁️</button>
                </div>
              </div>
            </div>
            <div>
              <button class="primary-btn" id="recConfirmBtn" type="button">Змінити пароль і увійти</button>
            </div>
          ` : ""}
        ` : ""}
      `;

      wirePasswordToggles(box);
      initWebGoogleSignIn(box.querySelector("#webGoogleSignInBtn"));
      box.querySelector("#userBackBtn").onclick = () => {
        state.returnToFeedback = false;
        state.nav = "home";
        render({ refreshUser: false, refreshAdmin: false });
      };
      box.querySelectorAll("[data-utab]").forEach((b) => {
        b.onclick = () => {
          state.userAuthTab = b.dataset.utab;
          renderUserCabinet();
        };
      });

      if (tab === "login") {
        box.querySelector("#goRegisterHintBtn").onclick = () => {
          state.userAuthTab = "register";
          renderUserCabinet();
        };
        const doUserLogin = async () => {
          const contact = box.querySelector("#userLoginContact").value.trim();
          const pass = box.querySelector("#userLoginPassword").value;
          if (!contact || !pass) {
            showToast("Введіть Email/телефон та пароль");
            return;
          }
          const CU = window.YaHalyavaCloudUsers;
          if (CU) {
            const isEmail = contact.includes("@");
            const check = await CU.checkAccessBlocked({
              email: isEmail ? contact.toLowerCase() : "",
              phone: !isEmail ? contact : ""
            }).catch(() => ({ blocked: false }));
            if (check && check.blocked) {
              showToast(CU.buildBlockMessage("Вхід заблоковано адміністратором"));
              return;
            }
          }
          const matched = findUserByContact(contact);
          if (!matched) {
            showToast("Користувача не знайдено — перейдіть у «Реєстрація»");
            return;
          }
          if (matched.isActive === false) {
            showToast("Акаунт тимчасово заблоковано адміністратором");
            return;
          }
          const ok = matched.saltHex && matched.hashHex
            ? await verifyPbkdf2(pass, matched.saltHex, matched.hashHex)
            : false;
          if (!ok) {
            showToast("Невірний пароль");
            return;
          }
          const updatedLogin = Object.assign({}, matched, { lastLoginMethod: "EMAIL_PHONE", lastLoginAt: Date.now(), platform: "WEB" });
          state.usersList = (state.usersList || []).map((u) => (String(u.id) === String(matched.id) ? updatedLogin : u));
          state.currentUser = updatedLogin;
          state.userSubTab = "profile";
          writeJsonStorage("yahalyava_users_list", state.usersList);
          writeJsonStorage("yahalyava_current_user", state.currentUser);
          if (CU) {
            CU.syncUserToCloud(updatedLogin, "EMAIL_PHONE", false).then((meta) => {
              if (!meta) return;
              const enriched = Object.assign({}, updatedLogin, {
                docId: meta.docId || updatedLogin.docId,
                registrationIp: updatedLogin.registrationIp || meta.ip || "",
                lastIp: meta.ip || updatedLogin.lastIp || "",
                deviceId: meta.deviceId || "",
                deviceLabel: meta.deviceLabel || ""
              });
              state.usersList = (state.usersList || []).map((u) => (String(u.id) === String(updatedLogin.id) ? enriched : u));
              writeJsonStorage("yahalyava_users_list", state.usersList);
              if (window.YaHalyavaAdminCommunity && typeof window.YaHalyavaAdminCommunity.markCloudUsersStale === "function") {
                window.YaHalyavaAdminCommunity.markCloudUsersStale(Boolean(CU.isAdminSignedIn()));
              }
            }).catch(() => {});
          }
          showToast(`Вітаємо, ${matched.fullName}!`);
          render({ refreshUser: true, refreshAdmin: false });
          resumeFeedbackIfPending();
        };
        box.querySelector("#userLoginSubmitBtn").onclick = doUserLogin;
        box.querySelector("#userLoginPassword").onkeydown = (e) => { if (e.key === "Enter") doUserLogin(); };
      }

      if (tab === "register") {
        const refreshRegChallenge = () => {
          regChallenge = generateHumanChallenge();
          const qEl = box.querySelector("#regCaptchaQ");
          const inEl = box.querySelector("#regCaptchaInput");
          if (qEl) qEl.textContent = regChallenge.prompt;
          if (inEl) inEl.value = "";
        };
        box.querySelector("#regCaptchaRefresh").onclick = refreshRegChallenge;

        const doUserRegister = async () => {
          const hpVal = box.querySelector("#regWebsiteHp").value.trim();
          if (hpVal) return;
          const fullName = box.querySelector("#regNameInput").value.trim();
          const email = box.querySelector("#regEmailInput").value.trim().toLowerCase();
          const phoneRaw = box.querySelector("#regPhoneInput").value.trim();
          const normalizedPhone = phoneRaw ? normalizePhone(phoneRaw) : "";
          const region = box.querySelector("#regRegionSelect").value;
          const pass = box.querySelector("#regPassInput").value;
          const confirm = box.querySelector("#regPassConfirmInput").value;
          if (!fullName) { showToast("Вкажіть ваше ім'я або нікнейм"); return; }
          if (!email && !phoneRaw) { showToast("Вкажіть Email або номер телефону"); return; }
          if (email && !isValidEmail(email)) { showToast("Введіть коректний Email"); return; }
          if (phoneRaw && !normalizedPhone) { showToast("Введіть коректний номер телефону (від 9 цифр)"); return; }
          if (pass.length < 6) { showToast("Пароль має містити мінімум 6 символів"); return; }
          if (pass !== confirm) { showToast("Паролі не співпадають"); return; }
          const rawAns = box.querySelector("#regCaptchaInput").value.trim();
          if (!/^-?\d+$/.test(rawAns) || Number(rawAns) !== regChallenge.answer) {
            refreshRegChallenge();
            box.querySelector("#regCaptchaInput").focus();
            showToast("Невірна відповідь перевірки — спробуйте ще раз");
            return;
          }
          if (email && state.usersList.some((u) => (u.email || "").trim().toLowerCase() === email)) {
            showToast("Цей Email вже зареєстровано — увійдіть у вкладці «Вхід»");
            return;
          }
          if (normalizedPhone) {
            const targetDigits = phoneDigitsOnly(normalizedPhone);
            if (state.usersList.some((u) => phoneDigitsOnly(u.phone || "") === targetDigits)) {
              showToast("Цей номер телефону вже зареєстровано — увійдіть у вкладці «Вхід»");
              return;
            }
          }
          const CU = window.YaHalyavaCloudUsers;
          if (CU) {
            const check = await CU.checkAccessBlocked({ email, phone: normalizedPhone }).catch(() => ({ blocked: false }));
            if (check && check.blocked) {
              showToast(CU.buildBlockMessage("Реєстрацію заблоковано адміністратором"));
              return;
            }
          }
          const hashed = await hashPbkdf2(pass);
          const nowTs = Date.now();
          const created = {
            id: nowTs,
            fullName,
            email,
            phone: normalizedPhone,
            region,
            isActive: true,
            bonusPoints: 50,
            lastCheckInDate: "",
            hunterBadge: "Новачок шари",
            authProvider: "EMAIL_PHONE",
            lastLoginMethod: "EMAIL_PHONE",
            platform: "WEB",
            createdAt: nowTs,
            lastLoginAt: nowTs,
            ...hashed
          };
          state.usersList = [created, ...state.usersList];
          state.currentUser = created;
          state.userSubTab = "profile";
          writeJsonStorage("yahalyava_users_list", state.usersList);
          writeJsonStorage("yahalyava_current_user", created);
          if (CU) {
            CU.syncUserToCloud(created, "EMAIL_PHONE", true).then((meta) => {
              if (!meta) return;
              const enriched = Object.assign({}, created, {
                docId: meta.docId || created.docId,
                registrationIp: meta.ip || "",
                lastIp: meta.ip || "",
                deviceId: meta.deviceId || "",
                deviceLabel: meta.deviceLabel || ""
              });
              state.usersList = (state.usersList || []).map((u) => (String(u.id) === String(created.id) ? enriched : u));
              writeJsonStorage("yahalyava_users_list", state.usersList);
              if (state.currentUser && String(state.currentUser.id) === String(created.id)) {
                state.currentUser = enriched;
                writeJsonStorage("yahalyava_current_user", enriched);
              }
              if (window.YaHalyavaAdminCommunity && typeof window.YaHalyavaAdminCommunity.markCloudUsersStale === "function") {
                window.YaHalyavaAdminCommunity.markCloudUsersStale(Boolean(CU.isAdminSignedIn()));
              }
            }).catch(() => {});
          }
          showToast("Акаунт створено! +50 балів нараховано!");
          render({ refreshUser: true, refreshAdmin: false });
          resumeFeedbackIfPending();
        };
        box.querySelector("#userRegisterSubmitBtn").onclick = doUserRegister;
        box.querySelector("#regCaptchaInput").onkeydown = (e) => { if (e.key === "Enter") doUserRegister(); };
      }

      if (tab === "recover") {
        box.querySelector("#recRequestCodeBtn").onclick = () => {
          const contact = box.querySelector("#recContactInput").value.trim();
          const found = findUserByContact(contact);
          if (!found) { showToast("Акаунт з таким Email/телефоном не знайдено"); return; }
          if (found.isActive === false) { showToast("Акаунт тимчасово заблоковано адміністратором"); return; }
          state.userRecoveryTarget = contact;
          state.userRecoveryUserId = found.id;
          state.userRecoveryCode = String(secureRandomInt(100000, 999999));
          renderUserCabinet();
        };
        const confirmBtn = box.querySelector("#recConfirmBtn");
        if (confirmBtn) {
          confirmBtn.onclick = async () => {
            const code = box.querySelector("#recCodeInput").value.trim();
            const newPass = box.querySelector("#recNewPassInput").value;
            if (!state.userRecoveryCode || code !== state.userRecoveryCode) { showToast("Невірний код"); return; }
            if (newPass.length < 6) { showToast("Пароль має бути від 6 символів"); return; }
            const targetId = state.userRecoveryUserId;
            if (targetId == null) { showToast("Спочатку запросіть код відновлення"); return; }
            const existing = state.usersList.find((u) => String(u.id) === String(targetId));
            if (!existing || existing.isActive === false) { showToast("Відновлення недоступне для цього акаунту"); return; }
            const hashed = await hashPbkdf2(newPass);
            state.usersList = state.usersList.map((u) => (String(u.id) === String(targetId) ? { ...u, ...hashed } : u));
            const updatedUser = state.usersList.find((u) => String(u.id) === String(targetId)) || null;
            state.currentUser = updatedUser;
            state.userRecoveryCode = "";
            state.userRecoveryTarget = "";
            state.userRecoveryUserId = null;
            writeJsonStorage("yahalyava_users_list", state.usersList);
            writeJsonStorage("yahalyava_current_user", state.currentUser);
            showToast("Пароль змінено, вхід виконано!");
            render({ refreshUser: true, refreshAdmin: false });
            resumeFeedbackIfPending();
          };
        }
      }
      return;
    }

    // Logged-in User Cabinet
    const u = state.currentUser;
    const todayStr = new Date().toISOString().slice(0, 10);
    const checkedInToday = u.lastCheckInDate === todayStr;
    const subTab = state.userSubTab || "profile";

    box.innerHTML = `
      <div class="section-heading-row">
        <h2>Кабінет користувача</h2>
        <button class="secondary-btn" id="userHomeBackBtn" type="button">← На головну</button>
      </div>

      <div class="user-hero-card">
        <div>
          <div style="font-size:0.8em;opacity:0.9;">Статус: ${escapeHtml(u.hunterBadge || "Мисливець за шарою")}</div>
          <h2 style="margin:4px 0 0;">${escapeHtml(u.fullName)}</h2>
          <div style="font-size:0.85em;opacity:0.92;">${escapeHtml([u.email, u.phone, u.region || "UA"].filter(Boolean).join(" • "))}</div>
        </div>
        <div style="text-align:right;">
          <div style="font-size:1.8em;font-weight:900;">${u.bonusPoints || 0}</div>
          <div style="font-size:0.78em;">бонусних балів</div>
        </div>
      </div>

      <div class="cabinet-tabs">
        <button class="cabinet-tab ${subTab === "profile" ? "is-active" : ""}" data-usub="profile" type="button">Бонуси та статус</button>
        <button class="cabinet-tab ${subTab === "edit" ? "is-active" : ""}" data-usub="edit" type="button">Редагувати профіль</button>
        <button class="cabinet-tab ${subTab === "submit" ? "is-active" : ""}" data-usub="submit" type="button">Запропонувати акцію</button>
      </div>

      ${subTab === "profile" ? `
        <div class="admin-stat-row">
          <div class="stat-box"><strong>${state.savedKeys.length}</strong><span>У скарбничці</span></div>
          <div class="stat-box"><strong>${state.deals.length}</strong><span>Доступно акцій</span></div>
        </div>
        <div style="display:flex;gap:10px;flex-wrap:wrap;">
          <button class="primary-btn" id="userCheckInBtn" type="button" ${checkedInToday ? "disabled" : ""}>
            ${checkedInToday ? "Бонус на сьогодні вже забрано ✓" : "Забрати щоденний бонус (+25 балів)"}
          </button>
          <button class="secondary-btn" id="userQuizBtn" type="button">Міні-тест: який ти мисливець?</button>
          <button class="secondary-btn" id="userOpenSavedBtn" type="button">Моя скарбничка</button>
          <button class="danger-btn" id="userLogoutBtn" type="button">Вийти</button>
        </div>
      ` : ""}

      ${subTab === "edit" ? `
        <div class="form-grid">
          <div class="form-field">
            <label for="editProfName">Ім'я</label>
            <input id="editProfName" type="text" value="${escapeHtml(u.fullName)}" />
          </div>
          <div class="form-field">
            <label for="editProfEmail">Email</label>
            <input id="editProfEmail" type="email" value="${escapeHtml(u.email || "")}" placeholder="example@gmail.com" />
          </div>
          <div class="form-field">
            <label for="editProfPhone">Телефон</label>
            <input id="editProfPhone" type="tel" value="${escapeHtml(u.phone || "")}" placeholder="+380..." />
          </div>
          <div class="form-field">
            <label for="editProfRegion">Регіон</label>
            <select id="editProfRegion">
              <option value="UA" ${u.region === "UA" ? "selected" : ""}>Україна (UA)</option>
              <option value="DE" ${u.region === "DE" ? "selected" : ""}>Німеччина (DE)</option>
              <option value="ALL" ${u.region === "ALL" ? "selected" : ""}>Україна + Німеччина</option>
            </select>
          </div>
        </div>
        <div><button class="primary-btn" id="saveUserProfileBtn" type="button">Зберегти профіль</button></div>
      ` : ""}

      ${subTab === "submit" ? `
        <p style="margin:0;color:var(--text-muted);font-size:0.88em;">Знайшли вигідну акцію чи промокод? Додайте в стрічку та отримайте <strong>+15 балів</strong>!</p>
        <div class="form-grid">
          <div class="form-field">
            <label for="subDealTitle">Назва акції *</label>
            <input id="subDealTitle" type="text" placeholder="Наприклад: Безкоштовний пробник або знижка -30%" />
          </div>
          <div class="form-field">
            <label for="subDealCategory">Категорія</label>
            <select id="subDealCategory">
              <option value="GRATISPROBEN">Пробники за так</option>
              <option value="GEWINNSPIELE">Розіграші призів</option>
              <option value="PRODUKTTESTS">Тест-драйв</option>
              <option value="GUTSCHEINE" selected>Промокоди</option>
            </select>
          </div>
          <div class="form-field">
            <label for="subDealPromo">Промокод (якщо є)</label>
            <input id="subDealPromo" type="text" placeholder="COFFEE30" />
          </div>
          <div class="form-field">
            <label for="subDealUrl">Посилання</label>
            <input id="subDealUrl" type="url" placeholder="https://..." />
          </div>
        </div>
        <div class="form-field">
          <label for="subDealDesc">Опис акції</label>
          <textarea id="subDealDesc" rows="2" placeholder="Як отримати знижку або подарунок..."></textarea>
        </div>
        <div><button class="primary-btn" id="submitUserDealBtn" type="button">Надіслати знахідку (+15 балів)</button></div>
      ` : ""}
    `;

    box.querySelector("#userHomeBackBtn").onclick = () => { state.nav = "home"; render({ refreshUser: false, refreshAdmin: false }); };
    box.querySelectorAll("[data-usub]").forEach((b) => {
      b.onclick = () => { state.userSubTab = b.dataset.usub; renderUserCabinet(); };
    });

    const syncUserToList = () => {
      state.usersList = state.usersList.map((item) => item.id === state.currentUser.id ? state.currentUser : item);
      writeJsonStorage("yahalyava_users_list", state.usersList);
      writeJsonStorage("yahalyava_current_user", state.currentUser);
    };

    if (subTab === "profile") {
      box.querySelector("#userCheckInBtn").onclick = () => {
        if (checkedInToday) return;
        state.currentUser.bonusPoints = (state.currentUser.bonusPoints || 0) + 25;
        state.currentUser.lastCheckInDate = todayStr;
        syncUserToList();
        showToast("+25 бонусних балів нараховано!");
        renderUserCabinet();
      };
      box.querySelector("#userQuizBtn").onclick = () => {
        if (window.YaHalyavaMenu) {
          window.YaHalyavaMenu.openHunterQuizModal(buildMenuCtx());
          return;
        }
        const badges = ["Козацький Снайпер Промокодів", "Агент Безкоштовної Кави", "Король Тест-Драйвів DE/UA", "Магістр Розпродажів"];
        const picked = badges[Math.floor(Math.random() * badges.length)];
        state.currentUser.hunterBadge = picked;
        state.currentUser.bonusPoints = (state.currentUser.bonusPoints || 0) + 15;
        syncUserToList();
        showToast(`Твій титул: ${picked} (+15 балів)!`);
        renderUserCabinet();
      };
      box.querySelector("#userOpenSavedBtn").onclick = () => { state.nav = "saved"; render({ refreshUser: false, refreshAdmin: false }); };
      box.querySelector("#userLogoutBtn").onclick = () => {
        state.currentUser = null;
        localStorage.removeItem("yahalyava_current_user");
        showToast("Ви вийшли з кабінету");
        renderUserCabinet();
      };
    }

    if (subTab === "edit") {
      box.querySelector("#saveUserProfileBtn").onclick = () => {
        const name = box.querySelector("#editProfName").value.trim();
        const email = box.querySelector("#editProfEmail").value.trim().toLowerCase();
        const phoneRaw = box.querySelector("#editProfPhone").value.trim();
        const normalizedPhone = phoneRaw ? normalizePhone(phoneRaw) : "";
        if (!name) { showToast("Вкажіть ім'я"); return; }
        if (!email && !phoneRaw) { showToast("Залиште принаймні Email або телефон"); return; }
        if (email && !isValidEmail(email)) { showToast("Введіть коректний Email"); return; }
        if (phoneRaw && !normalizedPhone) { showToast("Введіть коректний номер телефону (від 9 цифр)"); return; }
        if (email && state.usersList.some((item) => String(item.id) !== String(u.id) && (item.email || "").trim().toLowerCase() === email)) {
          showToast("Цей Email вже використовується іншим акаунтом");
          return;
        }
        if (normalizedPhone) {
          const digits = phoneDigitsOnly(normalizedPhone);
          if (state.usersList.some((item) => String(item.id) !== String(u.id) && phoneDigitsOnly(item.phone || "") === digits)) {
            showToast("Цей телефон вже використовується іншим акаунтом");
            return;
          }
        }
        state.currentUser.fullName = name;
        state.currentUser.email = email;
        state.currentUser.phone = normalizedPhone;
        state.currentUser.region = box.querySelector("#editProfRegion").value;
        syncUserToList();
        showToast("Профіль збережено!");
        state.userSubTab = "profile";
        renderUserCabinet();
      };
    }

    if (subTab === "submit") {
      box.querySelector("#submitUserDealBtn").onclick = () => {
        const title = box.querySelector("#subDealTitle").value.trim();
        if (!title) { showToast("Вкажіть назву акції"); return; }
        const cat = (box.querySelector("#subDealCategory")?.value || "GUTSCHEINE").trim();
        const desc = box.querySelector("#subDealDesc").value.trim();
        const promo = box.querySelector("#subDealPromo").value.trim().toUpperCase();
        const url = safeUrl(box.querySelector("#subDealUrl").value);
        if (window.YaHalyavaStore) {
          window.YaHalyavaStore.upsertInLocal("submissions", "id", {
            id: window.YaHalyavaStore.makeId("sub"),
            title,
            summary: desc || `Пропозиція від ${u.fullName}`,
            description: desc || title,
            category: cat,
            promoCode: promo,
            targetUrl: url,
            authorName: u.fullName || u.email || u.phone || "Користувач",
            status: "PENDING",
            createdAt: Date.now()
          });
        }
        state.currentUser.bonusPoints = (state.currentUser.bonusPoints || 0) + 15;
        syncUserToList();
        showToast("Заявку надіслано на перевірку адміну! +15 балів!");
        state.userSubTab = "profile";
        render({ refreshUser: true, refreshAdmin: true });
      };
    }
  }

  /* =========================================================
     ADMIN CABINET & SHARED CONTEXT BUILDERS
     ========================================================= */
  function getBuiltInCategoryLabel(key) {
    const hit = CATEGORIES.find((c) => c.key === key);
    return hit ? (hit[state.lang] || hit.uk) : key;
  }

  function renderAdSlot(containerId, slotName) {
    const el = document.getElementById(containerId);
    if (!el || !window.YaHalyavaStore || !window.YaHalyavaMenu) return;
    el.innerHTML = "";
    const live = window.YaHalyavaStore.getAds().filter((a) => a.slot === slotName && window.YaHalyavaStore.isAdLive(a));
    live.forEach((ad) => el.appendChild(window.YaHalyavaMenu.renderAdBannerElement(ad)));
    if (slotName === "DETAIL_BOTTOM" && window.YaHalyavaMenu.renderGoogleAdElement) {
      const gAd = window.YaHalyavaMenu.renderGoogleAdElement("banner", state.lang, null, "detail");
      if (gAd) el.appendChild(gAd);
    }
  }

  function buildMenuCtx() {
    return {
      lang: state.lang,
      state,
      showToast,
      render,
      getBuiltInCategoryLabel,
      generateHumanChallenge,
      openUserAuthForFeedback: (tab) => {
        state.userAuthTab = tab === "register" ? "register" : "login";
        state.returnToFeedback = true;
        state.nav = "user";
        render({ refreshUser: true, refreshAdmin: false });
        window.scrollTo({ top: 0, behavior: "smooth" });
      },
      selectCategory: (key) => {
        state.category = key || "ALL";
        state.nav = "home";
        render();
        window.scrollTo({ top: 0, behavior: "smooth" });
      },
      applySearch: (q) => {
        state.search = String(q || "");
        const inp = document.getElementById("searchInput");
        if (inp) inp.value = state.search;
        const clr = document.getElementById("clearSearchBtn");
        if (clr) clr.hidden = !state.search;
        state.nav = "home";
        render();
        window.scrollTo({ top: 0, behavior: "smooth" });
      },
      openAdvisor: openAdvisorModal,
      syncNow: () => syncDealsFromAllSources(true),
      copySiteLink: () => {
        navigator.clipboard?.writeText(window.location.href).catch(() => {});
        showToast("Посилання yahalyva.pp.ua скопійовано!");
      },
      setDeviceMode: (mode) => {
        state.deviceMode = mode || "auto";
        localStorage.setItem("yahalyava_device_mode", state.deviceMode);
        applyDeviceAndTheme();
        showToast(`Режим екрана: ${mode}`);
        if (state.nav === "menu" && window.YaHalyavaMenu) {
          window.YaHalyavaMenu.renderMenu(buildMenuCtx());
        }
      },
      awardQuizBadge: (badge) => {
        if (!state.currentUser) return;
        state.currentUser.hunterBadge = badge;
        state.currentUser.bonusPoints = (state.currentUser.bonusPoints || 0) + 15;
        state.usersList = state.usersList.map((item) => item.id === state.currentUser.id ? state.currentUser : item);
        writeJsonStorage("yahalyava_users_list", state.usersList);
        writeJsonStorage("yahalyava_current_user", state.currentUser);
        showToast(`Твій титул: ${badge} (+15 балів)!`);
        render({ refreshUser: true, refreshAdmin: false });
      }
    };
  }

  function lockAdmin() {
    state.isAdminUnlocked = false;
    state.adminEditingKey = null;
    sessionStorage.removeItem("yahalyava_admin_unlocked");
    window.YaHalyavaGuard?.refresh();
    window.YaHalyavaAdmin?.onLock();
    showToast("Адмінку заблоковано");
    render({ refreshUser: false, refreshAdmin: true });
  }

  window.YaHalyavaPortalDeals = function () {
    return Array.isArray(state.deals) ? state.deals : [];
  };

  function buildAdminCtx() {
    return {
      lang: state.lang,
      state,
      HOLIDAY_PRESETS,
      showToast,
      render,
      recomputeDeals,
      renderHolidayBanner,
      renderOtaBanner,
      openDealModal,
      syncNow: () => syncDealsFromAllSources(true),
      writeJsonStorage,
      hashPbkdf2,
      lockAdmin,
      initWebGoogleSignIn,
      saveUsersList: () => writeJsonStorage("yahalyava_users_list", state.usersList),
      publishDealFromSubmission: (dealObj) => {
        state.adminDeals = [dealObj].concat(state.adminDeals || []);
        writeJsonStorage("yahalyava_admin_deals", state.adminDeals);
        recomputeDeals();
      },
      importCoreFeedDeals: (parsed) => {
        if (!parsed || typeof parsed !== "object") return;
        if (Array.isArray(parsed.deals)) {
          state.adminDeals = parsed.deals.filter((d) => d && d.title).map((d) => Object.assign({}, d, {
            syncKey: String(d.syncKey || `imp_deal_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`),
            targetUrl: safeUrl(d.targetUrl) || "",
            imageUri: resolveImageUrl(d.imageUri)
          }));
          state.hiddenDealKeys = [];
          writeJsonStorage("yahalyava_admin_deals", state.adminDeals);
          writeJsonStorage("yahalyava_hidden_deals", []);
        }
        if (parsed.announcement && typeof parsed.announcement === "object") {
          state.announcement = {
            id: String(parsed.announcement.id || `ota_${Date.now()}`),
            title: String(parsed.announcement.title || "").trim(),
            message: String(parsed.announcement.message || "").trim(),
            targetUrl: safeUrl(parsed.announcement.targetUrl) || "",
            isActive: Boolean(parsed.announcement.isActive)
          };
          state.dismissedOtaId = "";
          writeJsonStorage("yahalyava_admin_announcement", state.announcement);
        }
        if (Number(parsed.feedVersion) > 0) state.feedVersion = Number(parsed.feedVersion);
        recomputeDeals();
      },
      getBuiltInCategoryLabel
    };
  }

  function buildPortalFeedPayload() {
    if (window.YaHalyavaStore) {
      return window.YaHalyavaStore.buildFullFeedPayload({
        allDealsForExport: state.allAdminDeals || state.deals,
        deals: state.deals,
        feedVersion: state.feedVersion,
        announcement: state.announcement
      });
    }
    return { feedVersion: (state.feedVersion || 2) + 1, updatedAt: new Date().toISOString(), deals: state.deals.slice(0, 24) };
  }

  function renderAdminCabinet() {
    if (state.nav !== "admin") return;
    const box = document.getElementById("adminCabinetContainer");

    if (!state.isAdminUnlocked) {
      const cfg = state.webAdminConfig;
      const registeredEmail = (cfg && cfg.email) ? cfg.email : ANDROID_DEFAULT_ADMIN_EMAIL;
      const authTab = state.adminAuthTab || "login";

      box.innerHTML = `
        <div class="section-heading-row">
          <h2>Вхід у Кабінет Адміна</h2>
          <button class="secondary-btn" id="adminBackBtn" type="button">← Назад</button>
        </div>

        <div class="cabinet-tabs">
          <button class="cabinet-tab ${authTab === "login" ? "is-active" : ""}" data-atab="login" type="button">Вхід адміна</button>
          <button class="cabinet-tab ${authTab === "setup" ? "is-active" : ""}" data-atab="setup" type="button">Встановити / Змінити пароль</button>
        </div>

        ${authTab === "login" ? `
          <p style="margin:0;color:var(--text-muted);font-size:0.9em;">
            Увійдіть з вашим адмін-email (<strong>${escapeHtml(registeredEmail)}</strong>) і паролем. Якщо міняли пароль на смартфоні — встановіть веб-пароль у сусідній вкладці.
          </p>
          <div class="form-grid">
            <div class="form-field">
              <label for="adminLoginEmail">Email адміністратора</label>
              <input id="adminLoginEmail" type="email" autocomplete="username" value="${escapeHtml(registeredEmail)}" />
            </div>
            <div class="form-field">
              <label for="adminLoginPass">Пароль</label>
              <div class="password-wrap">
                <input id="adminLoginPass" type="password" autocomplete="current-password" placeholder="Введіть пароль..." />
                <button class="password-toggle-btn" type="button" data-toggle-pass="adminLoginPass" aria-label="Показати пароль">👁️</button>
              </div>
            </div>
          </div>
          <div style="display:flex;gap:10px;flex-wrap:wrap;">
            <button class="primary-btn" id="adminSignInBtn" type="button">Увійти в адмінку</button>
            <button class="secondary-btn" id="adminGoSetupBtn" type="button">Забули / Встановити веб-пароль</button>
          </div>
        ` : `
          <p style="margin:0;font-size:0.88em;color:var(--text-muted);">
            Для безпеки підтвердіть ваш email власника (<strong>${escapeHtml(ANDROID_DEFAULT_ADMIN_EMAIL)}</strong> або <strong>${escapeHtml(OWNER_RECOVERY_EMAIL)}</strong>) та задайте новий пароль для веб-адмінки (мін. 6 символів):
          </p>
          <div class="form-grid">
            <div class="form-field">
              <label for="resetEmailInput">Email власника</label>
              <input id="resetEmailInput" type="email" value="${escapeHtml(OWNER_RECOVERY_EMAIL)}" placeholder="${escapeHtml(OWNER_RECOVERY_EMAIL)}" />
            </div>
            <div class="form-field">
              <label for="resetPassInput">Новий пароль веб-адмінки</label>
              <div class="password-wrap">
                <input id="resetPassInput" type="password" autocomplete="new-password" placeholder="Мінімум 6 символів" />
                <button class="password-toggle-btn" type="button" data-toggle-pass="resetPassInput" aria-label="Показати пароль">👁️</button>
              </div>
            </div>
          </div>
          <div><button class="primary-btn" id="saveNewAdminPassBtn" type="button">Зберегти пароль і увійти</button></div>
        `}
      `;

      wirePasswordToggles(box);
      box.querySelector("#adminBackBtn").onclick = () => { state.nav = "home"; render({ refreshUser: false, refreshAdmin: false }); };
      box.querySelectorAll("[data-atab]").forEach((b) => {
        b.onclick = () => { state.adminAuthTab = b.dataset.atab; renderAdminCabinet(); };
      });

      if (authTab === "login") {
        box.querySelector("#adminGoSetupBtn").onclick = () => {
          state.adminAuthTab = "setup";
          renderAdminCabinet();
        };
        const doAdminLogin = async () => {
          const email = box.querySelector("#adminLoginEmail").value.trim().toLowerCase();
          const pass = box.querySelector("#adminLoginPass").value;
          if (!pass) { showToast("Введіть пароль"); return; }

          let ok = false;
          if (cfg && cfg.saltHex && cfg.hashHex && (email === (cfg.email || "").toLowerCase() || email === ANDROID_DEFAULT_ADMIN_EMAIL.toLowerCase() || email === OWNER_RECOVERY_EMAIL.toLowerCase())) {
            ok = await verifyPbkdf2(pass, cfg.saltHex, cfg.hashHex);
          }
          if (!ok && (email === ANDROID_DEFAULT_ADMIN_EMAIL.toLowerCase() || email === OWNER_RECOVERY_EMAIL.toLowerCase())) {
            ok = await verifyPbkdf2(pass, ANDROID_INITIAL_SALT_HEX, ANDROID_INITIAL_HASH_HEX);
          }
          if (ok) {
            state.isAdminUnlocked = true;
            sessionStorage.setItem("yahalyava_admin_unlocked", "1");
            window.YaHalyavaGuard?.refresh();
            window.YaHalyavaAdmin?.onUnlock(buildAdminCtx());
            showToast("Вітаємо в Адмін-панелі!");
            render({ refreshUser: false, refreshAdmin: true });
          } else if (!window.crypto?.subtle && !(cfg && String(cfg.hashHex || "").startsWith("fb_"))) {
            showToast("Браузер блокує перевірку на http:// — відкрийте https://yahalyva.pp.ua або вкладку «Встановити пароль»");
          } else {
            showToast("Невірний пароль — спробуйте вкладку «Встановити пароль»");
          }
        };
        box.querySelector("#adminSignInBtn").onclick = doAdminLogin;
        box.querySelector("#adminLoginPass").onkeydown = (e) => { if (e.key === "Enter") doAdminLogin(); };
      } else {
        const doSaveAdminPass = async () => {
          const email = box.querySelector("#resetEmailInput").value.trim().toLowerCase();
          const newPass = box.querySelector("#resetPassInput").value;
          if (email !== ANDROID_DEFAULT_ADMIN_EMAIL.toLowerCase() && email !== OWNER_RECOVERY_EMAIL.toLowerCase()) {
            showToast("Email не співпадає з власником порталу");
            return;
          }
          if (newPass.length < 6) {
            showToast("Пароль має бути від 6 символів");
            return;
          }
          const hashed = await hashPbkdf2(newPass);
          state.webAdminConfig = { email, ...hashed };
          writeJsonStorage("yahalyava_web_admin_cfg", state.webAdminConfig);
          state.isAdminUnlocked = true;
          sessionStorage.setItem("yahalyava_admin_unlocked", "1");
          window.YaHalyavaGuard?.refresh();
          window.YaHalyavaAdmin?.onUnlock(buildAdminCtx());
          showToast("Пароль збережено, вхід виконано!");
          render({ refreshUser: false, refreshAdmin: true });
        };
        box.querySelector("#saveNewAdminPassBtn").onclick = doSaveAdminPass;
        box.querySelector("#resetPassInput").onkeydown = (e) => { if (e.key === "Enter") doSaveAdminPass(); };
      }
      return;
    }

    // Unlocked 7-Tab Admin Dashboard
    if (window.YaHalyavaAdmin) {
      window.YaHalyavaAdmin.renderDashboard(box, buildAdminCtx());
    }
  }

  /* =========================================================
     SMART TOOLS MODALS (Підбір / ІІ-Чат / FCM)
     ========================================================= */
  function openSmartMatchModal() {
    const modal = document.getElementById("toolModal");
    document.getElementById("toolModalTitle").textContent = trLocal("Розумний підбір халяви", "Smarte Deal-Suche", "Smart Deal Match", "Умный подбор халявы");
    const body = document.getElementById("toolModalBody");
    let filterCountry = "ALL";
    let onlyPromo = false;

    function draw() {
      const items = state.deals.filter((d) => {
        const reg = partnerRegionOf(d);
        const okCountry = filterCountry === "ALL" || (filterCountry === "UA" && reg === "ua") || (filterCountry === "DE" && reg === "de");
        const okPromo = !onlyPromo || Boolean(d.promoCode);
        return okCountry && okPromo;
      }).map(getLocalizedDeal);
      body.innerHTML = `
        <div class="tool-chip-row">
          <button class="cat-chip ${filterCountry === "ALL" ? "is-active" : ""}" data-mc="ALL">${trLocal("Усі країни", "Alle Länder", "All countries", "Все страны")}</button>
          <button class="cat-chip ${filterCountry === "UA" ? "is-active" : ""}" data-mc="UA">${trLocal("Україна (UA)", "Ukraine (UA)", "Ukraine (UA)", "Украина (UA)")}</button>
          <button class="cat-chip ${filterCountry === "DE" ? "is-active" : ""}" data-mc="DE">${trLocal("Німеччина (DE)", "Deutschland (DE)", "Germany (DE)", "Германия (DE)")}</button>
          <button class="cat-chip ${onlyPromo ? "is-active" : ""}" id="togglePromoMatch">${trLocal("Тільки з промокодом", "Nur mit Code", "Promo code only", "Только с промокодом")}</button>
        </div>
        <div style="display:flex;flex-direction:column;gap:8px;">
          ${items.map((d, i) => `
            <div class="tool-result-item">
              <div class="tool-result-top">
                <strong>${escapeHtml(d.title)}</strong>
                ${d.promoCode ? `<button class="promo-copy-btn" data-copy="${escapeHtml(d.promoCode)}">${escapeHtml(d.promoCode)}</button>` : ""}
              </div>
              <span style="font-size:0.84em;color:var(--text-muted);">${escapeHtml(d.summary)}</span>
              <div><button class="claim-btn" data-open-deal="${i}">${trLocal("Відкрити →", "Öffnen →", "Open →", "Открыть →")}</button></div>
            </div>
          `).join("") || `<p>${trLocal("Нічого не знайдено за цим фільтром.", "Keine Treffer für diesen Filter.", "No matches for this filter.", "Ничего не найдено по этому фильтру.")}</p>`}
        </div>
      `;
      body.querySelectorAll("[data-mc]").forEach((b) => { b.onclick = () => { filterCountry = b.dataset.mc; draw(); }; });
      body.querySelector("#togglePromoMatch").onclick = () => { onlyPromo = !onlyPromo; draw(); };
      body.querySelectorAll("[data-copy]").forEach((b) => { b.onclick = () => copyPromo(b.dataset.copy); });
      body.querySelectorAll("[data-open-deal]").forEach((b) => {
        b.onclick = () => { modal.hidden = true; openDealModal(items[Number(b.dataset.openDeal)]); };
      });
    }
    draw();
    modal.hidden = false;
  }

  function openAdvisorModal() {
    const modal = document.getElementById("toolModal");
    document.getElementById("toolModalTitle").textContent = trLocal("Помічник YaHalyava (ІІ-Чат)", "YaHalyava Assistent (KI-Chat)", "YaHalyava Assistant (AI Chat)", "Помощник YaHalyava (ИИ-Чат)");
    const body = document.getElementById("toolModalBody");

    function renderChat(queryText) {
      const q = (queryText || "").trim().toLowerCase();
      const locDeals = state.deals.map(getLocalizedDeal);
      const matched = !q
        ? locDeals.slice(0, 3)
        : locDeals.filter((d) =>
            `${d.title} ${d.summary} ${d.brandName} ${d.promoCode} ${d.category}`.toLowerCase().includes(q)
          );
      const list = matched.length ? matched : locDeals.slice(0, 2);

      body.innerHTML = `
        <p style="margin:0;color:var(--text-muted);font-size:0.9em;">${trLocal("Оберіть тему або напишіть, що шукаєте (кава, промокод, смартфон, Німеччина):", "Thema wählen oder Suchbegriff eingeben (Kaffee, Gutschein, Smartphone, DE):", "Pick a topic or type what you need (coffee, promo, phone, Germany):", "Выберите тему или напишите, что ищете (кофе, промокод, смартфон, Германия):")}</p>
        <div class="tool-chip-row">
          <button class="cat-chip" data-q="${trLocal("промокод", "gutschein", "promo", "промокод")}">${trLocal("Промокоди на знижку", "Rabattcodes", "Promo codes", "Промокоды на скидку")}</button>
          <button class="cat-chip" data-q="${trLocal("кава", "kaffee", "coffee", "кофе")}">${trLocal("Пробники та кава", "Proben & Kaffee", "Samples & coffee", "Пробники и кофе")}</button>
          <button class="cat-chip" data-q="${trLocal("смартфон", "smartphone", "smartphone", "смартфон")}">${trLocal("Розіграші техніки", "Technik-Gewinnspiele", "Tech giveaways", "Розыгрыши техники")}</button>
          <button class="cat-chip" data-q="de">${trLocal("Акції Німеччини", "Deals Deutschland", "Germany deals", "Акции Германии")}</button>
        </div>
        <div class="chat-input-row">
          <input type="text" id="advisorInput" placeholder="${escapeHtml(trLocal("Наприклад: промокод або тест-бокс...", "z. B. Gutschein oder Testbox...", "e.g. promo code or free sample...", "Например: промокод или тест-бокс..."))}" value="${escapeHtml(queryText || "")}" />
          <button class="primary-btn" id="advisorAskBtn" type="button">${trLocal("Знайти", "Suchen", "Find", "Найти")}</button>
        </div>
        <div style="display:flex;flex-direction:column;gap:8px;">
          ${list.map((d, i) => `
            <div class="tool-result-item">
              <div class="tool-result-top">
                <strong>${escapeHtml(d.title)}</strong>
                ${d.promoCode ? `<button class="promo-copy-btn" data-copy="${escapeHtml(d.promoCode)}">${escapeHtml(d.promoCode)}</button>` : ""}
              </div>
              <span style="font-size:0.84em;color:var(--text-muted);">${escapeHtml(d.summary)}</span>
              <div><button class="claim-btn" data-open-idx="${i}">${trLocal("Детальніше →", "Details →", "Details →", "Подробнее →")}</button></div>
            </div>
          `).join("")}
        </div>
      `;
      body.querySelectorAll("[data-q]").forEach((b) => { b.onclick = () => renderChat(b.dataset.q); });
      body.querySelector("#advisorAskBtn").onclick = () => renderChat(body.querySelector("#advisorInput").value);
      body.querySelector("#advisorInput").onkeydown = (e) => { if (e.key === "Enter") renderChat(e.target.value); };
      body.querySelectorAll("[data-copy]").forEach((b) => { b.onclick = () => copyPromo(b.dataset.copy); });
      body.querySelectorAll("[data-open-idx]").forEach((b) => {
        b.onclick = () => { modal.hidden = true; openDealModal(list[Number(b.dataset.openIdx)]); };
      });
    }
    renderChat("");
    modal.hidden = false;
  }

  function openAlertsModal() {
    const modal = document.getElementById("toolModal");
    document.getElementById("toolModalTitle").textContent = trLocal("FCM Сповіщення та Оновлення", "FCM-Hinweise & Updates", "FCM Alerts & Updates", "FCM Уведомления и Обновления");
    const body = document.getElementById("toolModalBody");
    const ann = state.announcement;
    const holiday = resolveActiveHoliday();
    body.innerHTML = `
      ${ann ? `
        <div class="tool-result-item">
          <strong>${escapeHtml(ann.title || trLocal("Оновлення YaHalyava", "YaHalyava-Update", "YaHalyava Update", "Обновление YaHalyava"))}</strong>
          <span style="font-size:0.86em;color:var(--text-muted);">${escapeHtml(ann.message || "")}</span>
          ${safeUrl(ann.targetUrl) ? `<div><a class="claim-btn" href="${escapeHtml(safeUrl(ann.targetUrl))}" target="_blank" rel="noopener noreferrer">${trLocal("Відкрити →", "Öffnen →", "Open →", "Открыть →")}</a></div>` : ""}
        </div>
      ` : ""}
      ${holiday ? `
        <div class="tool-result-item">
          <strong>${escapeHtml(holiday.emoji)} ${escapeHtml(holiday.title[state.lang] || holiday.title.uk)}</strong>
          <span style="font-size:0.86em;color:var(--text-muted);">${escapeHtml(holiday.greeting[state.lang] || holiday.greeting.uk)}</span>
        </div>
      ` : ""}
      <div class="tool-result-item">
        <strong>${trLocal("Синхронізація акцій:", "Deal-Sync:", "Deal Sync:", "Синхронизация акций:")} ${escapeHtml(state.syncSource)} (${trLocal("всього", "gesamt", "total", "всего")} ${state.deals.length})</strong>
        <span style="font-size:0.86em;color:var(--text-muted);">${trLocal("Акції підтягуються автоматично з відкритих джерел та GitHub.", "Deals werden automatisch aus offenen Quellen und GitHub aktualisiert.", "Deals sync automatically from open sources and GitHub.", "Акции подтягиваются автоматически из открытых источников и GitHub.")}</span>
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          <button class="secondary-btn" id="modalSyncRefreshBtn" type="button">${trLocal("Оновити акції зараз", "Jetzt aktualisieren", "Refresh deals now", "Обновить акции сейчас")}</button>
          <a class="primary-btn" href="https://github.com/waveyaro/YaHalyva-App/releases/latest/download/YaHalyava.apk" target="_blank" rel="noopener noreferrer">${trLocal("Скачати APK", "APK laden", "Download APK", "Скачать APK")}</a>
        </div>
      </div>
      <div class="tool-result-item">
        <strong>${trLocal("Повернення та нагадування (без реєстрацій)", "Erinnerungen & RSS (ohne Anmeldung)", "Alerts & Reminders (no sign-up)", "Возврат и напоминания (без регистрации)")}</strong>
        <span style="font-size:0.86em;color:var(--text-muted);">${trLocal("Отримуйте нагадування браузера, читайте RSS або додайте сайт на екран телефону.", "Browser-Hinweise aktivieren, RSS lesen oder Website auf dem Startbildschirm speichern.", "Enable browser alerts, subscribe via RSS, or add the site to your home screen.", "Получайте напоминания браузера, читайте RSS или добавьте сайт на экран телефона.")}</span>
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          <button class="secondary-btn" id="modalNotifPermBtn" type="button">⚡ ${trLocal("Сповіщення браузера", "Browser-Hinweise", "Browser alerts", "Уведомления браузера")}</button>
          <a class="secondary-btn" style="text-decoration:none;" href="rss.xml" target="_blank" rel="noopener noreferrer">${trLocal("RSS-стрічка", "RSS-Feed", "RSS Feed", "RSS-лента")}</a>
          ${window.YaHalyavaPWA && window.YaHalyavaPWA.canInstall() ? `<button class="primary-btn" id="modalPwaInstallBtn" type="button">📲 ${trLocal("На екран", "Installieren", "Install", "На экран")}</button>` : ""}
        </div>
      </div>
    `;
    body.querySelector("#modalSyncRefreshBtn").onclick = async () => {
      await syncDealsFromAllSources(true);
      modal.hidden = true;
    };
    const notifBtn = body.querySelector("#modalNotifPermBtn");
    if (notifBtn) {
      notifBtn.onclick = () => {
        if (window.YaHalyavaTools && typeof window.YaHalyavaTools.requestReminderPermission === "function") {
          window.YaHalyavaTools.requestReminderPermission();
        }
      };
    }
    const pwaBtn = body.querySelector("#modalPwaInstallBtn");
    if (pwaBtn) {
      pwaBtn.onclick = () => {
        modal.hidden = true;
        if (window.YaHalyavaPWA) window.YaHalyavaPWA.promptInstall();
      };
    }
    document.getElementById("alertsBadge").hidden = true;
    modal.hidden = false;
  }

  const PANIC_UI = {
    uk: {
      chip: "🆘 До зарплати 3 дні",
      badge: "🦝 Режим 0 грн • Паніка вимкнена",
      sub: "Показано лише безкоштовні пробники, акції «НА ШАРУ» та розіграші.",
      next: "Ще підтримку",
      off: "Вимкнути",
      heading: "🆘 До зарплати 3 дні — лише за 0 грн",
      emptyTitle: "Ого! Навіть безкоштовне вже розібрали або пошук занадто строгий",
      emptySub: "Скиньте пошук або поверніться до всієї стрічки.",
      reset: "Показати всі акції",
      quotes: [
        "Тримайся, друже, макарони вже варяться!",
        "Єнот увімкнув режим 0 грн: картка в безпеці.",
        "Ще трохи — і знову буде шик на касі!",
        "Головне — не заходити в магазини голодним.",
        "Безкоштовний сир не шукаємо, лише чесні пробники та розіграші!"
      ]
    },
    de: {
      chip: "🆘 3 Tage bis Gehalt",
      badge: "🦝 0-€-Modus • Kein Stress",
      sub: "Nur Gratisproben, kostenlose Deals und Gewinnspiele.",
      next: "Mehr Trost",
      off: "Beenden",
      heading: "🆘 3 Tage bis Gehalt — nur 0 €",
      emptyTitle: "Keine kostenlosen Treffer für diese Suche",
      emptySub: "Suche zurücksetzen oder alle Deals anzeigen.",
      reset: "Alle Deals zeigen",
      quotes: [
        "Durchhalten, Freund — die Nudeln kochen schon!",
        "Der Waschbär schützt deine Karte: heute nur 0 €.",
        "Bald gibt es wieder Gehalt, heute gibt es Gratisproben!",
        "Regel Nr. 1: Nie hungrig einkaufen gehen."
      ]
    },
    en: {
      chip: "🆘 3 days to payday",
      badge: "🦝 $0 Mode • Calm Down",
      sub: "Showing only free samples, freebies, and giveaways.",
      next: "More support",
      off: "Turn off",
      heading: "🆘 3 days to payday — $0 only",
      emptyTitle: "No freebies match this search right now",
      emptySub: "Clear search or switch back to all deals.",
      reset: "Show all deals",
      quotes: [
        "Hang in there, friend — the pasta is already boiling!",
        "Raccoon activated $0 mode: your card is safe today.",
        "Almost payday — enjoy freebies and giveaways in the meantime!",
        "Pro tip: never enter a grocery store hungry."
      ]
    },
    ru: {
      chip: "🆘 До зарплати 3 дні",
      badge: "🦝 Режим 0 грн • Спокойствие",
      sub: "Показаны только бесплатные пробники, акции «НА ШАРУ» и розыгрыши.",
      next: "Ещё поддержку",
      off: "Выключить",
      heading: "🆘 До зарплати 3 дні — только 0 грн",
      emptyTitle: "По этому запросу бесплатных акций не нашлось",
      emptySub: "Сбросьте поиск или вернитесь ко всей ленте.",
      reset: "Показать все акции",
      quotes: [
        "Держись, друг, макароны уже варятся!",
        "Енот включил режим 0 грн: карта в безопасности.",
        "Ещё немного — и снова будет шик на кассе!",
        "Главное — не заходить в магазины голодным."
      ]
    }
  };

  function getPanicText() {
    return PANIC_UI[state.lang] || PANIC_UI.uk;
  }

  function isPanicEligibleDeal(deal) {
    if (!deal) return false;
    const sk = String(deal.syncKey || "");
    if (deal.category === "HUMANITARIAN" || sk.indexOf("aid_news_") === 0 || sk.indexOf("to4ka_aid_") === 0) {
      return false;
    }
    return deal.category === "GRATISPROBEN" || deal.category === "GEWINNSPIELE" || deal.badge === "GRATIS";
  }

  function renderPanicBanner() {
    const el = document.getElementById("panicBanner");
    if (!el) return;
    if (!state.showPanicButton || !state.panicMode || state.nav !== "home") {
      el.hidden = true;
      return;
    }
    const pText = getPanicText();
    const quote = pText.quotes[state.panicQuoteIdx % pText.quotes.length];
    el.hidden = false;
    el.innerHTML = `
      <div class="panic-banner-top">
        <span class="panic-banner-badge">${escapeHtml(pText.badge)}</span>
        <div class="panic-banner-actions">
          <button class="secondary-btn focusable" id="panicNextQuoteBtn" type="button">${escapeHtml(pText.next)}</button>
          <button class="secondary-btn focusable" id="panicTurnOffBtn" type="button">${escapeHtml(pText.off)}</button>
        </div>
      </div>
      <p class="panic-banner-quote">${escapeHtml(quote)}</p>
      <p class="panic-banner-sub">${escapeHtml(pText.sub)}</p>
    `;
    el.querySelector("#panicNextQuoteBtn")?.addEventListener("click", () => {
      state.panicQuoteIdx = (state.panicQuoteIdx + 1) % pText.quotes.length;
      renderPanicBanner();
    });
    el.querySelector("#panicTurnOffBtn")?.addEventListener("click", () => {
      state.panicMode = false;
      render({ refreshUser: false, refreshAdmin: false });
    });
  }

  function renderCategories() {
    const container = document.getElementById("categoryChips");
    container.innerHTML = "";
    const buttons = window.YaHalyavaStore
      ? window.YaHalyavaStore.getCategoryButtons().filter((c) => c.isVisible !== false)
      : CATEGORIES.map((c) => ({ categoryKey: c.key, customLabel: "", emoji: "" }));

    const appendPanicChip = () => {
      if (!state.showPanicButton) return;
      const pText = getPanicText();
      const panicBtn = document.createElement("button");
      panicBtn.type = "button";
      panicBtn.id = "panicModeChip";
      panicBtn.className = "cat-chip panic-chip focusable" + (state.panicMode ? " is-active" : "");
      panicBtn.setAttribute("aria-pressed", state.panicMode ? "true" : "false");
      panicBtn.textContent = pText.chip;
      panicBtn.onclick = () => {
        state.panicMode = !state.panicMode;
        if (state.panicMode) {
          state.category = "ALL";
          state.panicQuoteIdx = (state.panicQuoteIdx + 1) % pText.quotes.length;
        }
        render({ refreshUser: false, refreshAdmin: false });
      };
      container.appendChild(panicBtn);
    };

    let panicInserted = false;
    buttons.forEach((cb) => {
      const btn = document.createElement("button");
      btn.className = "cat-chip focusable" + (!state.panicMode && state.category === cb.categoryKey ? " is-active" : "");
      const base = (cb.customLabel || "").trim() || getBuiltInCategoryLabel(cb.categoryKey) || cb.categoryKey;
      btn.textContent = cb.emoji ? `${cb.emoji} ${base}` : base;
      btn.onclick = () => {
        if (cb.categoryKey === "HUMANITARIAN") {
          state.panicMode = false;
          state.nav = "aid";
          state.category = "ALL";
        } else {
          state.panicMode = false;
          state.category = cb.categoryKey;
        }
        render();
      };
      container.appendChild(btn);
      if (!panicInserted && cb.categoryKey === "ALL") {
        appendPanicChip();
        panicInserted = true;
      }
    });
    if (!panicInserted) appendPanicChip();
  }

  function renderPartners() {
    const dict = I18N[state.lang] || I18N.uk;
    const grid = document.getElementById("partnersGrid");
    grid.innerHTML = "";
    PARTNER_NETWORKS.forEach((p) => {
      const badge = (state.lang !== "uk" && p.badgeI18n && p.badgeI18n[state.lang]) || p.badge;
      const desc = (state.lang !== "uk" && p.descI18n && p.descI18n[state.lang]) || p.desc;
      const box = document.createElement("div");
      box.className = "partner-card";
      box.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;">
          <strong>${escapeHtml(p.name)}</strong>
          <span class="device-pill">${escapeHtml(badge)}</span>
        </div>
        <p style="margin:0 0 12px;color:var(--text-muted);font-size:0.88em;">${escapeHtml(desc)}</p>
        <a class="primary-btn focusable" href="${escapeHtml(p.url)}" target="_blank" rel="noopener noreferrer">${escapeHtml(dict.partner_open_btn || "Open ↗")}</a>
      `;
      grid.appendChild(box);
    });
  }

  function renderOtaBanner() {
    const el = document.getElementById("otaBanner");
    if (!el) return;
    const ann = state.announcement;
    if (!ann || !ann.isActive || state.dismissedOtaId === ann.id) {
      el.hidden = true;
      el.classList.remove("is-banner-entering");
      return;
    }
    el.innerHTML = `
      <div style="min-width:0;flex:1;">
        <strong>${escapeHtml(ann.title || trLocal("Оголошення YaHalyava", "YaHalyava-Hinweis", "YaHalyava Announcement", "Объявление YaHalyava"))}</strong>
        ${ann.message ? `<div style="font-size:0.86em;color:var(--text-muted);margin-top:2px;">${escapeHtml(ann.message)}</div>` : ""}
      </div>
      <div style="display:flex;gap:8px;align-items:center;">
        ${safeUrl(ann.targetUrl) ? `<a class="claim-btn" href="${escapeHtml(safeUrl(ann.targetUrl))}" target="_blank" rel="noopener noreferrer">${trLocal("Відкрити →", "Öffnen →", "Open →", "Открыть →")}</a>` : ""}
        <button class="secondary-btn" id="closeOtaBannerBtn" type="button" aria-label="${escapeHtml((I18N[state.lang] || I18N.uk).ttl_close)}">✕</button>
      </div>
    `;
    triggerBannerEntrance(el, ann.id || `${ann.title}|${ann.message}`);
    el.querySelector("#closeOtaBannerBtn").onclick = () => {
      state.dismissedOtaId = ann.id || "1";
      sessionStorage.setItem("yahalyava_dismissed_ota", state.dismissedOtaId);
      el.hidden = true;
      el.classList.remove("is-banner-entering");
    };
  }

  const seenDealKeys = new Set();
  let lastFeedSig = "";

  function render(opts = {}) {
    const refreshUser = opts.refreshUser !== false;
    const refreshAdmin = opts.refreshAdmin !== false;

    applyDeviceAndTheme();
    applyI18n();
    renderHolidayBanner();
    renderOtaBanner();
    renderAdSlot("headerAdSlot", "HEADER_BANNER");
    renderCategories();
    renderPanicBanner();
    renderShareFindCard();
    renderHomeAdPromoBanner();

    const activeJokes = getActiveJokes();
    document.getElementById("humorQuoteText").textContent = activeJokes[state.jokeIdx % activeJokes.length];

    const savedCountEl = document.getElementById("railSavedCount");
    savedCountEl.textContent = String(state.savedKeys.length);
    savedCountEl.hidden = state.savedKeys.length === 0;

    // Navigation visibility
    document.querySelectorAll("[data-nav]").forEach((btn) => {
      btn.classList.toggle("is-active", btn.dataset.nav === state.nav);
    });
    document.getElementById("viewHome").hidden = state.nav !== "home";
    document.getElementById("viewSaved").hidden = state.nav !== "saved";
    const viewAidEl = document.getElementById("viewAid");
    if (viewAidEl) viewAidEl.hidden = state.nav !== "aid";
    const viewYaTechEl = document.getElementById("viewYaTech");
    if (viewYaTechEl) viewYaTechEl.hidden = state.nav !== "yatech";
    if (window.YaTechPortal && typeof window.YaTechPortal.applyNavVisibility === "function") {
      window.YaTechPortal.applyNavVisibility();
    }
    if (state.nav === "yatech" && window.YaTechPortal && typeof window.YaTechPortal.renderStorefront === "function") {
      const ytBox = document.getElementById("yatechContainer");
      if (ytBox) {
        window.YaTechPortal.renderStorefront(ytBox, {
          state,
          showToast,
          rerender: () => render()
        });
      }
    }
    const viewYaGameEl = document.getElementById("viewYaGame");
    if (viewYaGameEl) viewYaGameEl.hidden = state.nav !== "yagame";
    if (state.nav !== "yagame" && window.YaGamePortal && typeof window.YaGamePortal.leaveView === "function") {
      window.YaGamePortal.leaveView();
    }
    if (state.nav === "yagame" && window.YaGamePortal && typeof window.YaGamePortal.render === "function") {
      const ygBox = document.getElementById("yagameContainer");
      if (ygBox) {
        window.YaGamePortal.render(ygBox, {
          state,
          showToast,
          goHome: () => {
            state.nav = "home";
            render();
            window.scrollTo({ top: 0, behavior: "smooth" });
          },
          rerender: () => render()
        });
      }
    }
    document.getElementById("viewMenu").hidden = state.nav !== "menu";
    document.getElementById("viewUser").hidden = state.nav !== "user";
    document.getElementById("viewAdmin").hidden = state.nav !== "admin";

    if (state.nav === "aid") {
      const aidGrid = document.getElementById("aidGrid");
      const aidCountPill = document.getElementById("aidCountPill");
      const aidFilter = state.aidFilter || "all";
      const allBtn = document.getElementById("aidFilterAllBtn");
      const appBtn = document.getElementById("aidFilterApprovedBtn");
      const admBtn = document.getElementById("aidAdminManageBtn");
      if (allBtn) allBtn.classList.toggle("is-active", aidFilter === "all");
      if (appBtn) appBtn.classList.toggle("is-active", aidFilter === "approved");
      if (admBtn) admBtn.hidden = !state.isAdminUnlocked;
      const scrubAid = (val) => String(val || "")
        .replace(/https?:\/\/(?:www\.)?to4ka\.fun[^\s]*/gi, "")
        .replace(/\bto4ka\.fun\b|\bto4ka\b/gi, "")
        .replace(/\s{2,}/g, " ")
        .trim();
      if (aidGrid) {
        const aidItems = state.deals.filter((d) => {
          const sk = String((d && d.syncKey) || "");
          const isAid = d && (d.category === "HUMANITARIAN" || sk.indexOf("aid_news_") === 0 || sk.indexOf("to4ka_aid_") === 0);
          if (!isAid) return false;
          if (aidFilter === "approved" && d.isLinkApproved !== true) return false;
          return true;
        }).map((d) => Object.assign({}, d, {
          title: scrubAid(d.title) || d.title,
          summary: scrubAid(d.summary) || d.summary,
          description: scrubAid(d.description) || d.description,
          brandName: /to4ka/i.test(String(d.brandName || "")) || !d.brandName
            ? trLocal("YaHalyava • Допомога", "YaHalyava • Hilfe", "YaHalyava • Aid", "YaHalyava • Помощь")
            : d.brandName
        }));
        if (aidCountPill) aidCountPill.textContent = String(aidItems.length);
        aidGrid.innerHTML = "";
        if (aidItems.length === 0) {
          if (!aidLiveFetchStarted) {
            fetchLiveHumanitarianFromBrowser(false);
          }
          const dict = I18N[state.lang] || I18N.uk;
          aidGrid.innerHTML = `<div class="cabinet-card" style="grid-column:1/-1;text-align:center;">
            <p style="margin:0 0 8px;"><strong>${escapeHtml(aidLiveLoading ? dict.aid_loading : dict.aid_empty)}</strong></p>
            <p style="margin:0;color:var(--text-muted);font-size:0.9em;">${escapeHtml(dict.aid_empty_sub)}</p>
          </div>`;
        } else {
          aidItems.forEach((d) => aidGrid.appendChild(createDealCardElement(d)));
        }
      }
    }

    const q = state.search.trim().toLowerCase();
    const activeCatBtn = window.YaHalyavaStore
      ? window.YaHalyavaStore.getCategoryButtons().find((c) => c.categoryKey === state.category)
      : null;
    const catKw = activeCatBtn && activeCatBtn.filterKeyword ? activeCatBtn.filterKeyword.trim().toLowerCase() : "";
    const isPanicActive = Boolean(state.showPanicButton && state.panicMode);
    const filtered = state.deals.filter((d) => {
      const hay = `${d.title || ""} ${d.summary || ""} ${d.description || ""} ${d.brandName || ""} ${d.promoCode || ""} ${d.category || ""}`.toLowerCase();
      const matchesCat = isPanicActive
        ? isPanicEligibleDeal(d)
        : (state.category === "ALL" || d.category === state.category || (catKw && hay.includes(catKw)));
      const matchesSearch = !q || hay.includes(q);
      return matchesCat && matchesSearch;
    });

    const feedSig = `${state.nav}|${state.category}|${isPanicActive ? 1 : 0}|${q}`;
    const isViewChange = feedSig !== lastFeedSig;
    const isHomeVisible = state.nav === "home";
    const isInitialHome = seenDealKeys.size === 0;
    const newlySeenThisFrame = [];
    const decorateDealCard = (deal, idx) => {
      const card = createDealCardElement(deal);
      const isFresh = isHomeVisible && !isInitialHome && deal.syncKey && !seenDealKeys.has(deal.syncKey);
      if (isFresh) {
        card.classList.add("is-new-deal");
        card.style.setProperty("--stagger", `${Math.min(idx, 8) * 40}ms`);
      } else if (isViewChange && (isHomeVisible || state.nav === "saved")) {
        card.classList.add("is-entering");
        card.style.setProperty("--stagger", `${Math.min(idx, 8) * (q ? 15 : 35)}ms`);
      }
      if (isHomeVisible && deal.syncKey) newlySeenThisFrame.push(deal.syncKey);
      return card;
    };

    const feedHeadingEl = document.getElementById("feedHeading");
    if (feedHeadingEl) {
      feedHeadingEl.textContent = isPanicActive
        ? getPanicText().heading
        : ((I18N[state.lang] || I18N.uk).feed_title);
    }

    const featured = state.deals.filter((d) => d.isFeatured);
    const featuredGrid = document.getElementById("featuredGrid");
    featuredGrid.innerHTML = "";
    const showFeatured = !isPanicActive && state.category === "ALL" && !q && featured.length > 0;
    document.getElementById("featuredSectionHeader").hidden = !showFeatured;
    featuredGrid.hidden = !showFeatured;
    if (showFeatured) {
      featured.forEach((d, idx) => featuredGrid.appendChild(decorateDealCard(d, idx)));
    }

    const dealsGrid = document.getElementById("dealsGrid");
    dealsGrid.innerHTML = "";
    document.getElementById("dealCountPill").textContent = String(filtered.length);
    if (filtered.length === 0 && isPanicActive) {
      const pText = getPanicText();
      dealsGrid.innerHTML = `<div class="cabinet-card" style="grid-column:1/-1;text-align:center;">
        <p style="margin:0 0 6px;"><strong>${escapeHtml(pText.emptyTitle)}</strong></p>
        <p style="margin:0 0 12px;color:var(--text-muted);font-size:0.9em;">${escapeHtml(pText.emptySub)}</p>
        <button class="secondary-btn focusable" id="panicEmptyResetBtn" type="button">${escapeHtml(pText.reset)}</button>
      </div>`;
      dealsGrid.querySelector("#panicEmptyResetBtn")?.addEventListener("click", () => {
        state.panicMode = false;
        state.search = "";
        const inp = document.getElementById("searchInput");
        if (inp) inp.value = "";
        const clr = document.getElementById("clearSearchBtn");
        if (clr) clr.hidden = true;
        render({ refreshUser: false, refreshAdmin: false });
      });
    }
    const inlineAds = window.YaHalyavaStore
      ? window.YaHalyavaStore.getAds().filter((a) => a.slot === "FEED_INLINE" && window.YaHalyavaStore.isAdLive(a))
      : [];
    const adCfg = window.YaHalyavaStore && window.YaHalyavaStore.getAdConfig
      ? window.YaHalyavaStore.getAdConfig()
      : { googleAdsEnabled: true, feedInterval: 3, mixMode: "ALTERNATE", maxGoogleInFeed: 4, webInFeedSlotId: "" };
    const adInterval = Math.max(2, Math.min(6, Number(adCfg.feedInterval) || 3));
    let adBreakIndex = 0;

    filtered.forEach((d, idx) => {
      dealsGrid.appendChild(decorateDealCard(d, idx));
      if ((idx + 1) % adInterval === 0) {
        const slot = window.YaHalyavaStore && window.YaHalyavaStore.computeFeedAdSlot
          ? window.YaHalyavaStore.computeFeedAdSlot(adBreakIndex, inlineAds.length, adCfg)
          : null;
        adBreakIndex += 1;
        if (slot && slot.type === "OWN_AD" && inlineAds.length && window.YaHalyavaMenu) {
          dealsGrid.appendChild(window.YaHalyavaMenu.renderAdBannerElement(inlineAds[slot.adIndex % inlineAds.length]));
        } else if (slot && (slot.type === "GOOGLE_BANNER" || slot.type === "GOOGLE_NATIVE") && window.YaHalyavaMenu && window.YaHalyavaMenu.renderGoogleAdElement) {
          const styleKind = slot.type === "GOOGLE_NATIVE" ? "native" : "banner";
          const gEl = window.YaHalyavaMenu.renderGoogleAdElement(styleKind, state.lang, adCfg, "infeed");
          if (gEl) {
            dealsGrid.appendChild(gEl);
          } else if (inlineAds.length) {
            dealsGrid.appendChild(window.YaHalyavaMenu.renderAdBannerElement(inlineAds[slot.googleIndex % inlineAds.length]));
          } else if (slot.googleIndex === 0) {
            const ad = document.createElement("div");
            ad.className = "ad-banner-card";
            ad.innerHTML = `
              <div>
                <div style="font-size:0.75em;font-weight:800;color:var(--ua-gold);">РЕКЛАМА • УКРАЇНА</div>
                <strong style="font-size:1.05em;">Підключайте SalesDoubler / Admitad UA або замовляйте банер у YaHalyava</strong>
              </div>
              <a class="claim-btn focusable" href="https://salesdoubler.pro" target="_blank" rel="noopener noreferrer">Детальніше →</a>
            `;
            dealsGrid.appendChild(ad);
          }
        }
      }
    });

    if (window.YaHalyavaBannerCarousel && window.YaHalyavaBannerCarousel.mountFeedCarousel) {
      window.YaHalyavaBannerCarousel.mountFeedCarousel(dealsGrid, adInterval, filtered.length);
    }

    // Saved grid
    const savedDeals = state.deals.filter((d) => state.savedKeys.includes(d.syncKey));
    const savedGrid = document.getElementById("savedGrid");
    savedGrid.innerHTML = "";
    document.getElementById("savedCountPill").textContent = String(savedDeals.length);
    if (savedDeals.length === 0) {
      const dict = I18N[state.lang] || I18N.uk;
      savedGrid.innerHTML = `<div class="partner-card" style="grid-column:1/-1;text-align:center;">${escapeHtml(dict.empty_saved)}</div>`;
    } else {
      savedDeals.forEach((d, idx) => savedGrid.appendChild(decorateDealCard(d, idx)));
    }
    newlySeenThisFrame.forEach((k) => seenDealKeys.add(k));
    lastFeedSig = feedSig;

    if (state.nav === "menu" && window.YaHalyavaMenu) {
      window.YaHalyavaMenu.renderMenu(buildMenuCtx());
    }
    renderPartners();
    updateMenuUserSummary();
    if (refreshUser) renderUserCabinet();
    if (refreshAdmin) renderAdminCabinet();
  }

  let lastAutoSyncAt = 0;

  async function syncDealsFromAllSources(manual = false) {
    const badge = document.getElementById("syncStatusBadge");
    if (badge) badge.textContent = "● Sync...";
    lastAutoSyncAt = Date.now();

    let gotFeed = false;
    let gotLive = false;
    let liveSourceLabel = "";

    // 1. Fetch GitHub portal-feed.json (shared admin edits from Web & Android)
    for (const baseUrl of FEED_SOURCES) {
      try {
        const resp = await fetch(`${baseUrl}?t=${Date.now()}`, { cache: "no-store" });
        if (!resp.ok) continue;
        const data = await resp.json();
        if (!data || typeof data !== "object") continue;
        gotFeed = true;
        window.YaHalyavaStore?.applyRemoteFeed(data);
        const remoteVer = Number(data.feedVersion) || 0;
        const lastSeenVer = Number(localStorage.getItem("yahalyava_last_feed_ver")) || 0;
        if (Array.isArray(data.deals) && data.deals.length > 0) {
          state.feedDeals = data.deals;
          if (remoteVer > lastSeenVer) {
            const remoteKeys = new Set(data.deals.map((d) => d && d.syncKey).filter(Boolean));
            const nextLocalAdmin = (state.adminDeals || []).filter((d) => d && !remoteKeys.has(d.syncKey));
            if (nextLocalAdmin.length !== (state.adminDeals || []).length) {
              state.adminDeals = nextLocalAdmin;
              writeJsonStorage("yahalyava_admin_deals", state.adminDeals);
            }
          }
        }
        if (remoteVer > 0) {
          state.feedVersion = Math.max(remoteVer, lastSeenVer);
          if (remoteVer > lastSeenVer) {
            try { localStorage.setItem("yahalyava_last_feed_ver", String(remoteVer)); } catch (_) {}
          }
        }
        if (data.announcement && (remoteVer > lastSeenVer || !state.announcement?.isActive)) {
          state.announcement = data.announcement;
          writeJsonStorage("yahalyava_admin_announcement", state.announcement);
        }
        break;
      } catch (_) {}
    }

    // 2. Also fetch auto-synced live-deals.json (fresh promoter.in.ua items) and merge underneath portal-feed.json
    const liveEndpoints = [
      `./live-deals.json?t=${Date.now()}`,
      `${LIVE_SYNC_ENDPOINT}?t=${Date.now()}`
    ];
    for (const ep of liveEndpoints) {
      try {
        const res = await fetch(ep, { cache: "no-store" });
        if (!res.ok) continue;
        const data = await res.json();
        if (Array.isArray(data.deals) && data.deals.length > 0) {
          gotLive = true;
          state.liveDeals = data.deals;
          if (!gotFeed) {
            window.YaHalyavaStore?.applyRemoteFeed(data);
            if (!state.announcement?.isActive && data.announcement) {
              state.announcement = data.announcement;
            }
            if (Number(data.feedVersion) > 0) state.feedVersion = Number(data.feedVersion);
          }
          liveSourceLabel = data.sourceUsed && data.sourceUsed !== "NONE" ? `Live ${data.sourceUsed}` : "Live Cloud";
          break;
        }
      } catch (_) {}
    }

    recomputeDeals();
    const hasAidNow = (state.deals || []).some((d) => d && (d.category === "HUMANITARIAN" || String(d.syncKey || "").indexOf("aid_news_") === 0));
    if (!hasAidNow) {
      fetchLiveHumanitarianFromBrowser(manual);
    }
    if (gotFeed && gotLive) {
      state.syncSource = `GitHub v${state.feedVersion} + ${liveSourceLabel}`;
      if (badge) badge.textContent = `● ${state.deals.length} акцій`;
      state.adminStatusMsg = `Оновлено! Акцій: ${state.deals.length} (${state.syncSource}).`;
      if (manual) showToast(`Оновлено ${state.deals.length} акцій!`);
    } else if (gotLive) {
      state.syncSource = liveSourceLabel;
      if (badge) badge.textContent = `● ${state.deals.length} акцій`;
      state.adminStatusMsg = `Оновлено! Завантажено ${state.deals.length} актуальних акцій (${state.syncSource}).`;
      if (manual) showToast(`Оновлено ${state.deals.length} акцій!`);
    } else if (gotFeed) {
      state.syncSource = `GitHub Feed v${state.feedVersion}`;
      if (badge) badge.textContent = `● Sync v${state.feedVersion}`;
      if (manual) showToast(`Оновлено ${state.deals.length} акцій!`);
    } else {
      if (badge) badge.textContent = "● Offline";
      if (manual) showToast("Використано локальний кеш акцій");
    }
    const modalOpen = !document.getElementById("adminModal")?.hidden;
    render({
      refreshUser: false,
      refreshAdmin: manual || (gotFeed && state.nav === "admin" && !modalOpen)
    });
  }

  let aidLiveFetchStarted = false;
  let aidLiveLoading = false;
  const AID_CACHE_KEY = "yahalyava_aid_live_cache";

  function stripHtmlAid(html) {
    return String(html || "")
      .replace(/<[^>]+>/g, " ")
      .replace(/&nbsp;/gi, " ")
      .replace(/&amp;/gi, "&")
      .replace(/&quot;/gi, '"')
      .replace(/&#039;|&apos;|&rsquo;|&lsquo;/gi, "'")
      .replace(/&laquo;/gi, "«")
      .replace(/&raquo;/gi, "»")
      .replace(/&mdash;/gi, "—")
      .replace(/&ndash;/gi, "–")
      .replace(/&hellip;/gi, "...")
      .replace(/&#(\d+);/g, (_, n) => { try { return String.fromCodePoint(Number(n)); } catch (_) { return ""; } })
      .replace(/https?:\/\/(?:www\.)?to4ka\.fun[^\s]*/gi, "")
      .replace(/\bto4ka\.fun\b|\bto4ka\b/gi, "")
      .replace(/Читати далі\s*»?/gi, "")
      .replace(/\s+/g, " ")
      .trim();
  }

  function applyCachedAidDeals() {
    try {
      const cached = JSON.parse(localStorage.getItem(AID_CACHE_KEY) || "[]");
      if (!Array.isArray(cached) || cached.length === 0) return false;
      const existingKeys = new Set((state.liveDeals || []).map((d) => d && d.syncKey));
      const extras = cached.filter((d) => d && d.syncKey && !existingKeys.has(d.syncKey));
      if (extras.length > 0) {
        state.liveDeals = (state.liveDeals || []).concat(extras);
        recomputeDeals();
        return true;
      }
    } catch (_) {}
    return false;
  }

  async function fetchLiveHumanitarianFromBrowser(force) {
    if (aidLiveLoading) return;
    if (!force && aidLiveFetchStarted) return;
    aidLiveFetchStarted = true;
    if (!force && applyCachedAidDeals()) {
      if (state.nav === "aid") render({ refreshUser: false, refreshAdmin: false });
    }
    aidLiveLoading = true;
    try {
      const urls = [
        "https://to4ka.fun/wp-json/wp/v2/posts?categories=449&per_page=14&_embed",
        "https://to4ka.fun/wp-json/wp/v2/posts?categories=449&per_page=14"
      ];
      let arr = null;
      for (const u of urls) {
        try {
          const ctrl = typeof AbortController === "function" ? new AbortController() : null;
          const timer = ctrl ? setTimeout(() => ctrl.abort(), 9000) : null;
          const res = await fetch(u, { signal: ctrl ? ctrl.signal : undefined, cache: "no-store" });
          if (timer) clearTimeout(timer);
          if (!res.ok) continue;
          const data = await res.json();
          if (Array.isArray(data) && data.length > 0) {
            arr = data;
            break;
          }
        } catch (_) {}
      }
      if (!arr || arr.length === 0) {
        if (force) showToast("Не вдалося оновити новини допомоги — спробуйте пізніше");
        return;
      }
      const mapped = arr.map((item, idx) => {
        const title = stripHtmlAid(item && item.title && item.title.rendered);
        if (!title) return null;
        const summary = stripHtmlAid(item && item.excerpt && item.excerpt.rendered);
        const description = stripHtmlAid(item && item.content && item.content.rendered);
        let img = "";
        try {
          const fm = item && item._embedded && item._embedded["wp:featuredmedia"];
          if (Array.isArray(fm) && fm[0] && fm[0].source_url) img = fm[0].source_url;
        } catch (_) {}
        if (!img && item && item.yoast_head_json && Array.isArray(item.yoast_head_json.og_image) && item.yoast_head_json.og_image[0]) {
          img = item.yoast_head_json.og_image[0].url || "";
        }
        if (!img) {
          const m = String((item && item.content && item.content.rendered) || "").match(/<img[^>]+src=["']([^"']+)["']/i);
          if (m && m[1]) img = m[1];
        }
        const link = String((item && item.link) || "https://yahalyva.pp.ua/").trim();
        const createdAt = Date.parse(item && item.date_gmt ? `${item.date_gmt}Z` : (item && item.date ? item.date : "")) || (Date.now() - idx * 1000);
        return {
          syncKey: "aid_news_" + String(item.id || idx),
          title,
          summary: summary || description.slice(0, 180) || trLocal("Новина про гуманітарну допомогу — очікує перевірки адміном.", "Hilfe-Nachricht — wartet auf Prüfung.", "Humanitarian aid news — awaiting admin review.", "Новость о гуманитарной помощи — ожидает проверки."),
          description: description || summary || title,
          category: "HUMANITARIAN",
          badge: idx < 2 ? "NEU" : "TOP",
          brandName: trLocal("YaHalyava • Допомога", "YaHalyava • Hilfe", "YaHalyava • Aid", "YaHalyava • Помощь"),
          promoCode: "",
          targetUrl: /^https?:\/\//i.test(link) ? link : "",
          previousTargetUrl: "",
          isLinkApproved: false,
          imageUri: img || "assets/img_deal_samples_1796315687202.jpg",
          expiresAtLabel: "На перевірці",
          isFeatured: false,
          isPublished: true,
          createdAt
        };
      }).filter(Boolean);

      if (mapped.length > 0) {
        try { localStorage.setItem(AID_CACHE_KEY, JSON.stringify(mapped)); } catch (_) {}
        const existingKeys = new Set(mapped.map((d) => d.syncKey));
        const keptLive = (state.liveDeals || []).filter((d) => d && !existingKeys.has(d.syncKey) && d.category !== "HUMANITARIAN" && String(d.syncKey || "").indexOf("aid_news_") !== 0);
        state.liveDeals = keptLive.concat(mapped);
        recomputeDeals();
        if (force) showToast(trLocal(`Оновлено ${mapped.length} новин гуманітарної допомоги!`, `${mapped.length} Hilfe-News aktualisiert!`, `Updated ${mapped.length} humanitarian aid items!`, `Обновлено ${mapped.length} новостей гуманитарной помощи!`));
        render({ refreshUser: false, refreshAdmin: false });
      }
    } catch (_) {
      if (force) showToast(trLocal("Не вдалося оновити новини допомоги", "Hilfe-News konnten nicht aktualisiert werden", "Could not refresh aid news", "Не удалось обновить новости помощи"));
    } finally {
      aidLiveLoading = false;
    }
  }

  document.addEventListener("visibilitychange", () => {
    if (document.visibilityState === "visible" && Date.now() - lastAutoSyncAt > 60000) {
      syncDealsFromAllSources(false);
    }
  });

  // Smart TV & Keyboard Navigation
  document.addEventListener("keydown", (e) => {
    const dealModal = document.getElementById("dealModal");
    const toolModal = document.getElementById("toolModal");
    const adminModal = document.getElementById("adminModal");
    const activeTag = document.activeElement?.tagName;
    const isTyping = activeTag === "INPUT" || activeTag === "TEXTAREA" || activeTag === "SELECT";
    if (e.key === "Escape" || (e.key === "Backspace" && !isTyping)) {
      if (!dealModal.hidden) {
        e.preventDefault();
        dealModal.hidden = true;
        return;
      }
      if (adminModal && !adminModal.hidden) {
        e.preventDefault();
        adminModal.hidden = true;
        return;
      }
      if (!toolModal.hidden) {
        e.preventDefault();
        toolModal.hidden = true;
        return;
      }
    }
    if (e.key === "/" && activeTag !== "INPUT" && activeTag !== "TEXTAREA") {
      e.preventDefault();
      state.nav = "home";
      render();
      document.getElementById("searchInput").focus();
      return;
    }

    const activeMode = state.deviceMode === "auto" ? detectAutoDevice() : state.deviceMode;
    if (activeMode !== "tv" && !["ArrowDown", "ArrowUp"].includes(e.key)) return;
    if (activeTag === "INPUT" || activeTag === "SELECT" || activeTag === "TEXTAREA") return;

    const focusables = Array.from(document.querySelectorAll(".focusable")).filter(
      (el) => el.offsetParent !== null && !el.closest("[hidden]")
    );
    const idx = focusables.indexOf(document.activeElement);
    if (e.key === "ArrowRight" || e.key === "ArrowDown") {
      e.preventDefault();
      const next = focusables[(idx + 1) % focusables.length];
      next?.focus();
    } else if (e.key === "ArrowLeft" || e.key === "ArrowUp") {
      e.preventDefault();
      const prev = focusables[(idx - 1 + focusables.length) % focusables.length];
      prev?.focus();
    }
  });

  // Wire Event Listeners
  document.querySelectorAll("[data-nav]").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.returnToFeedback = false;
      state.returnToSubmit = false;
      state.nav = btn.dataset.nav;
      render();
      window.scrollTo({ top: 0, behavior: "smooth" });
    });
  });

  document.querySelector("[data-nav-trigger='home']")?.addEventListener("click", () => {
    state.returnToFeedback = false;
    state.returnToSubmit = false;
    state.nav = "home";
    render();
  });

  document.getElementById("openUserCabinetBtn").addEventListener("click", () => {
    state.returnToFeedback = false;
    state.returnToSubmit = false;
    state.nav = "user";
    render();
    window.scrollTo({ top: 0, behavior: "smooth" });
  });

  document.getElementById("menuOpenUserBtn")?.addEventListener("click", () => {
    state.returnToFeedback = false;
    state.returnToSubmit = false;
    state.nav = "user";
    render();
    window.scrollTo({ top: 0, behavior: "smooth" });
  });

  document.getElementById("homeShareFindBtn")?.addEventListener("click", () => {
    state.returnToFeedback = false;
    if (state.currentUser) {
      state.returnToSubmit = false;
      state.userSubTab = "submit";
    } else {
      state.returnToSubmit = true;
      state.userAuthTab = "login";
    }
    state.nav = "user";
    render({ refreshUser: true, refreshAdmin: false });
    window.scrollTo({ top: 0, behavior: "smooth" });
  });

  document.getElementById("homeFeedbackBtn")?.addEventListener("click", () => {
    if (window.YaHalyavaMenu && typeof window.YaHalyavaMenu.openFeedbackModal === "function") {
      window.YaHalyavaMenu.openFeedbackModal(buildMenuCtx());
    }
  });

  function openAdPricingFromHome() {
    if (window.YaHalyavaMenu && typeof window.YaHalyavaMenu.openAdPricingModal === "function") {
      window.YaHalyavaMenu.openAdPricingModal(buildMenuCtx());
    }
  }

  function openAdvertiserCabinetFromHome() {
    if (window.YaHalyavaMenu && typeof window.YaHalyavaMenu.openAdvertiserCabinetModal === "function") {
      window.YaHalyavaMenu.openAdvertiserCabinetModal(buildMenuCtx());
    }
  }

  document.getElementById("homeAdPromoPricingBtn")?.addEventListener("click", (e) => {
    e.stopPropagation();
    openAdPricingFromHome();
  });

  document.getElementById("homeAdPromoCabinetBtn")?.addEventListener("click", (e) => {
    e.stopPropagation();
    openAdvertiserCabinetFromHome();
  });

  document.getElementById("homeAdPromoBanner")?.addEventListener("click", () => {
    openAdPricingFromHome();
  });

  document.getElementById("footerAdOrderLink")?.addEventListener("click", (e) => {
    e.preventDefault();
    openAdPricingFromHome();
  });

  document.getElementById("openAdminBtn").addEventListener("click", () => {
    state.returnToFeedback = false;
    state.returnToSubmit = false;
    state.nav = "admin";
    render();
    window.scrollTo({ top: 0, behavior: "smooth" });
  });

  document.getElementById("holidayCloseBtn").addEventListener("click", () => {
    const holiday = resolveActiveHoliday();
    if (holiday) {
      state.dismissedHoliday = holiday.code;
      sessionStorage.setItem("yahalyava_dismissed_holiday", holiday.code);
    }
    document.getElementById("holidayBanner").hidden = true;
  });

  document.getElementById("openSmartMatchBtn").addEventListener("click", openSmartMatchModal);
  document.getElementById("openAdvisorBtn").addEventListener("click", openAdvisorModal);
  document.getElementById("openAlertsBtn").addEventListener("click", openAlertsModal);
  document.getElementById("openAidBtn")?.addEventListener("click", () => {
    state.nav = "aid";
    render();
    window.scrollTo({ top: 0, behavior: "smooth" });
  });
  document.getElementById("openYaTechHomeBtn")?.addEventListener("click", () => {
    state.nav = "yatech";
    render();
    window.scrollTo({ top: 0, behavior: "smooth" });
  });
  document.getElementById("openYaGameHomeBtn")?.addEventListener("click", () => {
    state.nav = "yagame";
    render();
    window.scrollTo({ top: 0, behavior: "smooth" });
  });
  document.getElementById("aidBackHomeBtn")?.addEventListener("click", () => {
    state.nav = "home";
    render();
    window.scrollTo({ top: 0, behavior: "smooth" });
  });
  document.getElementById("aidFilterAllBtn")?.addEventListener("click", () => {
    state.aidFilter = "all";
    render();
  });
  document.getElementById("aidFilterApprovedBtn")?.addEventListener("click", () => {
    state.aidFilter = "approved";
    render();
  });
  document.getElementById("aidSyncNowBtn")?.addEventListener("click", () => {
    fetchLiveHumanitarianFromBrowser(true);
    syncDealsFromAllSources(false);
  });
  document.getElementById("aidAdminManageBtn")?.addEventListener("click", () => {
    state.nav = "admin";
    if (window.YaHalyavaAdmin && typeof window.YaHalyavaAdmin.openDealsFilter === "function") {
      window.YaHalyavaAdmin.openDealsFilter("HUMANITARIAN");
    } else {
      render();
    }
    window.scrollTo({ top: 0, behavior: "smooth" });
  });

  document.getElementById("themeToggleBtn").addEventListener("click", () => {
    state.theme = state.theme === "dark" ? "light" : "dark";
    localStorage.setItem("yahalyava_theme", state.theme);
    applyDeviceAndTheme();
  });

  document.getElementById("languageSelect").addEventListener("change", (e) => {
    state.lang = normalizeLangCode(e.target.value);
    localStorage.setItem("yahalyava_lang", state.lang);
    updateHomeFeedbackCta();
    render();
  });

  document.getElementById("searchInput").addEventListener("input", (e) => {
    state.search = e.target.value;
    document.getElementById("clearSearchBtn").hidden = !state.search;
    render();
  });

  document.getElementById("clearSearchBtn").addEventListener("click", () => {
    state.search = "";
    document.getElementById("searchInput").value = "";
    document.getElementById("clearSearchBtn").hidden = true;
    render();
  });

  document.getElementById("nextJokeBtn").addEventListener("click", () => {
    const activeJokes = getActiveJokes();
    state.jokeIdx = (state.jokeIdx + 1) % activeJokes.length;
    render();
  });

  document.getElementById("syncRefreshBtn").addEventListener("click", () => {
    syncDealsFromAllSources(true);
  });

  document.getElementById("menuSyncNowBtn")?.addEventListener("click", () => {
    syncDealsFromAllSources(true);
  });

  document.getElementById("modalCloseBtn").addEventListener("click", () => {
    document.getElementById("dealModal").hidden = true;
  });

  document.getElementById("dealModal").addEventListener("click", (e) => {
    if (e.target.id === "dealModal") e.target.hidden = true;
  });

  document.getElementById("toolModalCloseBtn").addEventListener("click", () => {
    document.getElementById("toolModal").hidden = true;
  });

  document.getElementById("toolModal").addEventListener("click", (e) => {
    if (e.target.id === "toolModal") e.target.hidden = true;
  });

  document.getElementById("adminModalCloseBtn")?.addEventListener("click", () => {
    document.getElementById("adminModal").hidden = true;
  });

  document.getElementById("adminModal")?.addEventListener("click", (e) => {
    if (e.target.id === "adminModal") e.target.hidden = true;
  });

  document.getElementById("copySiteLinkBtn")?.addEventListener("click", () => {
    navigator.clipboard?.writeText(window.location.href).catch(() => {});
    showToast("Посилання yahalyva.pp.ua скопійовано!");
  });

  window.addEventListener("resize", applyDeviceAndTheme);

  recomputeDeals();
  if (state.isAdminUnlocked) {
    window.YaHalyavaAdmin?.onUnlock(buildAdminCtx());
  }
  updateHomeFeedbackCta();
  render();
  syncDealsFromAllSources(false);
})();
