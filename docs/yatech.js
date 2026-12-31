(() => {
  "use strict";

  const CATALOG_KEY = "yahalyava_yatech_catalog_v1";
  const ADMIN_OVERRIDES_KEY = "yahalyava_yatech_overrides_v1";
  const SETTINGS_KEY = "yahalyava_yatech_settings_v1";
  const PAGE_STEP = 48;
  const FEED_URL = "yatech-catalog.json";
  const MEDIA_DB_NAME = "yatech_media_db";
  const MEDIA_STORE = "media";
  const MAX_VIDEO_BYTES = 25 * 1024 * 1024;

  const CATEGORY_IMAGES = {
    special: "assets/yatech_energy.jpg",
    video: "assets/yatech_video.jpg",
    energy: "assets/yatech_energy.jpg",
    alarm: "assets/yatech_alarm.jpg",
    access: "assets/yatech_access.jpg",
    network: "assets/yatech_network.jpg",
    fire: "assets/yatech_alarm.jpg",
    mounting: "assets/yatech_network.jpg",
    tools: "assets/yatech_energy.jpg",
    thermal: "assets/yatech_video.jpg",
    equipment: "assets/yatech_alarm.jpg",
    audio: "assets/yatech_access.jpg",
    software: "assets/yatech_network.jpg",
    home: "assets/yatech_energy.jpg"
  };

  function getLang(ctx) {
    const raw = (ctx && ctx.state && ctx.state.lang) || document.documentElement.lang || localStorage.getItem("yahalyava_lang") || "uk";
    const l = String(raw).toLowerCase();
    if (l.startsWith("de")) return "de";
    if (l.startsWith("en")) return "en";
    if (l.startsWith("ru")) return "ru";
    return "uk";
  }

  function tr(lang, uk, de, en, ru) {
    if (lang === "de") return de || en || uk;
    if (lang === "en") return en || uk;
    if (lang === "ru") return ru || uk;
    return uk;
  }

  const TECH_JOKES_I18N = {
    uk: [
      "Камера все бачить, інвертор не спить, а єнот шукає найкращу ціну!",
      "Коли у сусідів темрява — у власника EcoFlow чайник, світло і мемчики.",
      "Хороший Wi-Fi пробиває три бетонні стіни. Поганий — здається перед фікусом.",
      "Датчик руху чесно скаже: це злодій чи кіт знову перевіряє холодильник.",
      "Резервне живлення — це коли ти спокійніший за графік відключень.",
      "Найкращий пароль від роутера — не «12345678», а той, що знає лише єнот."
    ],
    de: [
      "Die Kamera sieht alles, der Wechselrichter schläft nie und der Waschbär sucht den Bestpreis!",
      "Wenn beim Nachbarn der Strom ausfällt, läuft bei dir noch der Wasserkocher und das WLAN.",
      "Gutes WLAN durchdringt drei Betonwände. Schlechtes gibt schon beim Ficus auf.",
      "Der Bewegungsmelder verrät ehrlich: Einbrecher oder wieder die Katze am Kühlschrank."
    ],
    en: [
      "The camera sees all, the inverter never sleeps, and our raccoon hunts the best price!",
      "When the neighborhood goes dark, backup power keeps the kettle, lights, and memes alive.",
      "Good Wi-Fi punches through three concrete walls. Bad Wi-Fi surrenders to a houseplant.",
      "Motion sensors always answer the real question: burglar, or just the cat checking the fridge?"
    ],
    ru: [
      "Камера всё видит, инвертор не спит, а енот ищет лучшую цену!",
      "Когда у соседей темно — у владельца станции чайник, свет и мемчики.",
      "Хороший Wi-Fi пробивает три бетонные стены. Плохой — сдаётся перед фикусом.",
      "Датчик движения честно скажет: это вор или кот снова проверяет холодильник."
    ]
  };
  const TECH_JOKES = TECH_JOKES_I18N.uk;

  const AVAIL_META = {
    IN_STOCK: { label: "В наявності", fun: "Є на складі — хоч зараз у коробку", color: "#00897B", i18n: { de: ["Auf Lager", "Versandbereit ab Lager"], en: ["In stock", "Ready to ship from warehouse"], ru: ["В наличии", "Есть на складе — можно отправлять"] } },
    ON_ORDER: { label: "Під замовлення", fun: "Привеземо швидше, ніж кава охолоне", color: "#B45309", i18n: { de: ["Auf Bestellung", "Schneller da als kalter Kaffee"], en: ["On order", "Arrives faster than coffee cools"], ru: ["Под заказ", "Привезём быстрее, чем остынет кофе"] } },
    ASK: { label: "Уточнюйте", fun: "Наявність і ціна — у чаті за хвилину", color: "#1D4ED8", i18n: { de: ["Auf Anfrage", "Preis & Bestand im Chat klären"], en: ["Ask", "Check stock & price in chat"], ru: ["Уточняйте", "Наличие и цена — в чате за минуту"] } },
    OUT_OF_STOCK: { label: "Немає в наявності", fun: "Розібрали, як павербанки взимку", color: "#64748B", i18n: { de: ["Ausverkauft", "Schnell vergriffen wie Powerbanks im Winter"], en: ["Out of stock", "Gone as fast as power banks in winter"], ru: ["Нет в наличии", "Разобрали, как повербанки зимой"] } }
  };

  const CONDITION_META = {
    NEW: { label: "Новий", color: "#00897B", bg: "#00897B1F", i18n: { de: "Neu", en: "New", ru: "Новый" } },
    USED: { label: "Б/У", color: "#4F46E5", bg: "#6366F124", i18n: { de: "Gebraucht", en: "Used", ru: "Б/У" } },
    DISCOUNTED: { label: "Уцінка", color: "#B45309", bg: "#F59E0B2E", solid: "#F59E0B", i18n: { de: "Reduziert", en: "Discounted", ru: "Уценка" } }
  };

  const CAT_NAME_DE_I18N = {
    video: "Videoüberwachung",
    energy: "Energie & Notstrom",
    alarm: "Alarmsysteme",
    access: "Türsprechanlagen & Zutritt",
    network: "Netzwerktechnik",
    fire: "Brandschutz"
  };

  const CAT_TAGLINE_I18N = {
    video: {
      de: "Damit selbst Nachbars Katze nicht unbemerkt vorbeischleicht",
      en: "So not even the neighbor's cat sneaks past unnoticed",
      ru: "Чтобы даже соседский кот не проскользнул незамеченным"
    },
    energy: {
      de: "Wechselrichter, Akkus & Solar — Stromausfälle haben Pause",
      en: "Inverters, batteries & solar — blackouts can take a break",
      ru: "Инверторы, аккумуляторы и солнце — блэкауты отдыхают"
    },
    alarm: {
      de: "Smarter Schutz, der wachsamer schläft als ein Wachhund",
      en: "Smart protection that sleeps lighter than a watchdog",
      ru: "Умная защита, которая спит чутче сторожа"
    },
    access: {
      de: "Wissen, wer klingelt, schon bevor du an der Tür bist",
      en: "Know who is ringing before you even reach the door",
      ru: "Знайте, кто звонит, ещё до того как подойдёте к двери"
    },
    network: {
      de: "WLAN & PoE, das selbst dicken Beton mühelos durchdringt",
      en: "Wi-Fi & PoE strong enough to cut right through thick concrete",
      ru: "Wi-Fi и PoE, пробивающие даже бетонные стены"
    },
    fire: {
      de: "Empfindlicher als der Küchentoaster am Montagmorgen",
      en: "More attentive than a kitchen toaster on Monday morning",
      ru: "Чувствительнее кухонного тостера в понедельник утром"
    }
  };

  const BRAND_NOTE_I18N = {
    hikvision: { de: "Weltmarktführer für IP-Kameras & Rekorder", en: "Global leader in IP cameras & recorders", ru: "Мировой лидер IP-камер и регистраторов" },
    dahua: { de: "Kameras, NVR & Türsprechanlagen mit KI-Analyse", en: "Cameras, NVRs & intercoms with smart analytics", ru: "Камеры, NVR и домофония с умной аналитикой" },
    ajax: { de: "Ukrainische Legende smarter Sicherheitstechnik", en: "Ukrainian icon of smart security systems", ru: "Украинская легенда умной охраны" },
    "u-prox": { de: "Drahtlose Alarmsysteme & Zutrittskontrolle aus der Ukraine", en: "Ukrainian wireless alarm & access systems", ru: "Украинские беспроводные системы охраны и СКУД" },
    ezviz: { de: "Stylische Kameras für Haus, Wohnung & Hof", en: "Stylish cameras for home, apartment & yard", ru: "Стильные камеры для дома, квартиры и двора" },
    imou: { de: "Heimüberwachung ganz ohne komplizierte Einrichtung", en: "Simple home video monitoring without hassle", ru: "Домашнее видеонаблюдение без сложностей" },
    "bas-ip": { de: "Premium-IP-Türsprechanlagen & Klingelpaneele", en: "Premium IP intercoms & outdoor call panels", ru: "Премиум IP-домофоны и вызывные панели" },
    arny: { de: "Preiswerte Video-Türsprechanlagen & E-Schlösser", en: "Affordable video intercoms & electric locks", ru: "Доступные видеодомофоны и электрозамки" },
    atis: { de: "Praktische Türsprechanlagen & Zutrittszubehör", en: "Practical intercoms & access control accessories", ru: "Практичная домофония и аксессуары СКУД" },
    commax: { de: "Bewährter Klassiker unter den Türsprechanlagen", en: "Time-tested classic intercom systems", ru: "Классика проверенной временем домофонии" },
    tiso: { de: "Drehkreuze & Lösungen für Zutrittskontrolle", en: "Turnstiles & access control solutions", ru: "Турникеты и решения контроля доступа" },
    "seven-systems": { de: "Netzteile, Controller & Schlösser", en: "Power supplies, controllers & locks", ru: "Блоки питания, контроллеры и замки" },
    dsc: { de: "Zuverlässige drahtgebundene & hybride Alarmsysteme", en: "Reliable wired & hybrid alarm systems", ru: "Надёжная проводная и гибридная сигнализация" },
    jablotron: { de: "Europäische Sicherheitstechnik für Haus & Büro", en: "European security systems for home & office", ru: "Европейская система безопасности для дома и офиса" },
    deye: { de: "Hybrid-Wechselrichter für Notstromversorgung", en: "Hybrid inverters for backup power", ru: "Гибридные инверторы для резервного питания" },
    dyness: { de: "LiFePO4-Akkus für Zuhause & Gewerbe", en: "LiFePO4 batteries for home & business", ru: "LiFePO4 аккумуляторы для дома и бизнеса" },
    ecoflow: { de: "Tragbare Powerstations & Solar-Sets", en: "Portable power stations & solar kits", ru: "Портативные зарядные станции и солнечные комплекты" },
    victron: { de: "Profi-Energietechnik für autarke Objekte", en: "Professional energy gear for off-grid setups", ru: "Профессиональная энергетика для автономных объектов" },
    pylontech: { de: "Referenz-Lithiummodule zur Energiespeicherung", en: "Benchmark lithium energy storage modules", ru: "Эталонные литиевые модули накопления энергии" },
    "aiko-solar": { de: "Hocheffiziente Solarmodule der neuen Generation", en: "Next-gen high-efficiency solar panels", ru: "Высокоэффективные солнечные панели нового поколения" },
    "jinko-solar": { de: "Bewährte PV-Module für private & gewerbliche Anlagen", en: "Proven PV modules for home & commercial solar", ru: "Проверенные PV-модули для частных и коммерческих СЭС" },
    risen: { de: "Solarmodule mit starker Winterleistung", en: "Solar panels with strong winter output", ru: "Солнечные панели с отличной генерацией зимой" },
    logicpower: { de: "USV, Spannungsregler & Akkus für jeden Tag", en: "UPS, stabilizers & everyday batteries", ru: "ИБП, стабилизаторы и батареи на каждый день" },
    altek: { de: "Solarsysteme & Wechselrichter-Komplettsets", en: "Solar systems & inverter kits", ru: "Солнечные системы и инверторные комплекты" },
    mikrotik: { de: "Router & WLAN für alle, die volle Kontrolle lieben", en: "Routers & Wi-Fi for those who love full control", ru: "Маршрутизаторы и Wi-Fi для тех, кто любит контроль" },
    ruijie: { de: "Business-Switches & Cloud-Access-Points", en: "Enterprise switches & cloud access points", ru: "Корпоративные коммутаторы и облачные точки доступа" },
    reyee: { de: "Schnelles Mesh-WLAN & PoE-Switches mit App", en: "Fast Mesh Wi-Fi & PoE switches with app control", ru: "Быстрые Mesh Wi-Fi и PoE-свичи с приложением" },
    utepo: { de: "Spezialisierte PoE-Switches für Kamerasysteme", en: "Dedicated PoE switches for camera systems", ru: "Специализированные PoE-коммутаторы для камер" },
    "tp-link": { de: "Zuverlässige Router, Adapter & Switches fürs Zuhause", en: "Reliable routers, adapters & switches for home", ru: "Надёжные роутеры, адаптеры и свичи для дома" }
  };

  const PRODUCT_I18N = {
    yt_ajax_hub2: {
      de: { title: "Ajax Hub 2 Plus Alarmzentrale", summary: "Steuert deine Sicherheit per Ethernet, WLAN und Dual-SIM LTE.", description: "Das Flaggschiff-Gehirn von Ajax: unterstützt bis zu 200 Geräte, Fotoverifizierung in 9 Sekunden und bis zu 15 Stunden Akkubetrieb ohne Strom." },
      en: { title: "Ajax Hub 2 Plus Security Control Panel", summary: "Controls security via Ethernet, Wi-Fi, and dual LTE SIM cards.", description: "The flagship brain of Ajax: supports up to 200 devices, 9-second photo alarm verification, and up to 15 hours of backup power." },
      ru: { title: "Централь охраны Ajax Hub 2 Plus", summary: "Управляет безопасностью через Ethernet, Wi-Fi и две SIM-карты LTE.", description: "Флагманский мозг системы Ajax: поддерживает до 200 устройств, фотоподтверждение тревог за 9 секунд и работает без света до 15 часов." }
    },
    yt_ajax_motioncam: {
      de: { title: "Ajax MotionCam Outdoor Bewegungsmelder", summary: "Macht Alarmfotos und ignoriert Nachbars Katze.", description: "Doppeloptik, smarter LISA-Filter und Fotoverifizierung bei Tag und Nacht — erkennt zuverlässig Menschen statt Haustiere." },
      en: { title: "Ajax MotionCam Outdoor Motion Sensor", summary: "Snaps alarm photos while ignoring the neighbor's cat.", description: "Dual optics, smart LISA filtering, and day/night photo verification so you know whether it's an intruder or just a raccoon." },
      ru: { title: "Уличный датчик движения Ajax MotionCam Outdoor", summary: "Делает фото тревоги и не реагирует на соседского кота.", description: "Двойная оптика, интеллектуальный фильтр LISA и фотоверификация днём и ночью. Датчик честно скажет: это вор или просто енот." }
    },
    yt_hik_ip4mp: {
      de: { title: "Hikvision 4 MP AcuSense IP-Kamera (PoE)", summary: "Erkennt Personen & Fahrzeuge, Nachtsicht bis 40 m.", description: "Wetterfeste IP67-Bullet-Kamera mit Mikrofon und AcuSense-Erkennung. Schluss mit Fehlalarmen durch Regen, Schatten oder Äste." },
      en: { title: "Hikvision 4 MP AcuSense IP Camera (PoE)", summary: "Detects people & vehicles, 40 m night vision.", description: "Weatherproof IP67 bullet camera with built-in mic and smart AcuSense detection. Say goodbye to false alerts from rain and shadows." },
      ru: { title: "IP-камера Hikvision 4 МП AcuSense (PoE)", summary: "Распознаёт людей и авто, ночная подсветка до 40 м.", description: "Всепогодная цилиндрическая камера IP67 с микрофоном и умным детектором AcuSense. Никаких лишних тревог из-за дождя и теней." }
    },
    yt_dahua_nvr8: {
      de: { title: "Dahua 8-Kanal Netzwerk-Videorekorder (NVR)", summary: "Unterstützt Kameras bis 8 MP, Smart H.265+, HDMI/VGA.", description: "Leiser, ausdauernder Rekorder für Haus, Shop oder Büro. Speichert zuverlässig das Videoarchiv rund um die Uhr." },
      en: { title: "Dahua 8-Channel Network Video Recorder (NVR)", summary: "Supports cameras up to 8 MP, Smart H.265+, HDMI/VGA.", description: "Quiet and durable recorder for home, shop, or office. Keeps your archive organized while you enjoy your coffee." },
      ru: { title: "Сетевой видеорегистратор Dahua 8-канальный", summary: "Поддержка камер до 8 МП, Smart H.265+, HDMI/VGA.", description: "Тихий и выносливый регистратор для дома, магазина или офиса. Внимательно пишет архив и ничего не путает." }
    },
    yt_ezviz_h8c: {
      de: { title: "Ezviz H8c Schwenkbare WLAN-Kamera (2K)", summary: "360°-Rundumsicht, Auto-Tracking & Farb-Nachtsicht.", description: "Beobachtet den Hof gestochen scharf in 2K und sendet Alarme direkt aufs Smartphone. Einrichtung in 5 Minuten." },
      en: { title: "Ezviz H8c Pan/Tilt Wi-Fi Camera (2K)", summary: "360° coverage, auto-tracking & color night vision.", description: "Covers your yard in crisp 2K and sends instant alerts straight to your phone. Ready in 5 minutes." },
      ru: { title: "Поворотная Wi-Fi камера Ezviz H8c (2K)", summary: "Обзор 360°, автослежение и цветное ночное видение.", description: "Показывает двор в 2K и сама присылает уведомления прямо в смартфон. Простое подключение за 5 минут." }
    },
    yt_imou_ranger2: {
      de: { title: "IMOU Ranger 2 Indoor-WLAN-Kamera (4 MP)", summary: "Zwei-Wege-Audio, Privatsphäre-Modus & Sirene.", description: "Ideal für Wohnung, Kinderzimmer oder Haustier-Check. Sprich sogar von unterwegs mit deinem Hund!" },
      en: { title: "IMOU Ranger 2 Indoor Wi-Fi Camera (4 MP)", summary: "Two-way audio, privacy mode & built-in siren.", description: "Ideal for apartments, nurseries, or checking on pets. Tell your dog to leave the slippers alone from across town!" },
      ru: { title: "Комнатная Wi-Fi камера IMOU Ranger 2 (4 МП)", summary: "Двусторонний звук, режим приватности, сирена.", description: "Идеальна для квартиры, детской или присмотра за питомцем. Можно сказать собаке «Фу!» даже из другого конца города." }
    },
    yt_deye_6kw: {
      de: { title: "Deye 6 kW Hybrid-Wechselrichter (48V)", summary: "2 MPPT-Tracker, LiFePO4-Support & WLAN-Monitoring.", description: "Versorgt Heizung, Kühlschrank, Licht & Kaffeemaschine. Umschaltung auf Notstrom in Millisekunden — nicht einmal der Router blinkt." },
      en: { title: "Deye 6 kW Hybrid Inverter (48V)", summary: "2 MPPT trackers, LiFePO4 ready & Wi-Fi monitoring.", description: "Powers your boiler, fridge, lights, and coffee machine. Switches to backup in milliseconds so your router won't even blink." },
      ru: { title: "Гибридный инвертор Deye 6 кВт (48V)", summary: "2 MPPT-трекера, работа с LiFePO4, Wi-Fi мониторинг.", description: "Тянет котёл, холодильник, свет и кофемашину. Переключение на резерв за миллисекунды — даже роутер не моргнёт." }
    },
    yt_dyness_b4850: {
      de: { title: "Dyness 2,4 kWh LiFePO4-Akku (48V)", summary: "Über 6.000 Zyklen, integriertes BMS & modular erweiterbar.", description: "Langlebiger Lithium-Speicher mit intelligentem Schutz und einfacher Rack-Erweiterung für ruhigen Schlaf bei jedem Stromplan." },
      en: { title: "Dyness 2.4 kWh LiFePO4 Battery (48V)", summary: "Over 6,000 cycles, built-in BMS & modular scaling.", description: "Long-life lithium storage with smart protection and easy rack expansion for peace of mind during outages." },
      ru: { title: "Аккумулятор LiFePO4 Dyness 2.4 кВт·ч (48V)", summary: "Более 6000 циклов, встроенная BMS, модульность.", description: "Долговечная литиевая батарея с умной защитой и возможностью наращивать ёмкость в стойку." }
    },
    yt_ecoflow_d2: {
      de: { title: "EcoFlow DELTA 2 Powerstation (1024 Wh)", summary: "1800 W, LiFePO4, 0–80 % Ladung in 50 Minuten.", description: "Blitzschnelle Aufladung an der Steckdose, Solar-Eingang und App-Steuerung — wenn es rundherum dunkel ist, läuft bei dir der Wasserkocher." },
      en: { title: "EcoFlow DELTA 2 Power Station (1024 Wh)", summary: "1800 W output, LiFePO4, 0–80% charge in 50 minutes.", description: "Rapid wall charging, solar support, and app control. Keeps your kettle and Wi-Fi alive when the block goes dark." },
      ru: { title: "Зарядная станция EcoFlow DELTA 2 (1024 Вт·ч)", summary: "1800 Вт, LiFePO4, зарядка 0–80% за 50 минут.", description: "Быстрая зарядка от розетки, поддержка солнечных панелей и управление из приложения. Когда у соседей темно — у вас чайник и свет." }
    },
    yt_victron_mppt: {
      de: { title: "Victron SmartSolar 100/30 Laderegler", summary: "Hochpräzises MPPT, Bluetooth & EU-Qualität.", description: "Holt auch bei bewölktem Himmel das Maximum aus deinen Solarmodulen. Niederländische Ingenieurskunst für viele Jahre." },
      en: { title: "Victron SmartSolar 100/30 Charge Controller", summary: "Ultra-fast MPPT, Bluetooth & European build quality.", description: "Squeezes maximum solar power even on cloudy days. Dutch engineering built to last for years." },
      ru: { title: "Контроллер заряда Victron SmartSolar 100/30", summary: "Сверхточный MPPT, Bluetooth, европейское качество.", description: "Выжимает максимум солнца даже в пасмурный день. Нидерландская инженерия, служащая годами." }
    },
    yt_aiko_455: {
      de: { title: "Aiko Solar 455 W Solarmodul (N-Type)", summary: "Über 22 % Wirkungsgrad, ABC-Technologie & hohe Zuverlässigkeit.", description: "Elegantes schwarzes Modul für mehr Kilowatt pro Quadratmeter Dachfläche — die Sonne arbeitet gratis für dich." },
      en: { title: "Aiko Solar 455 W Solar Panel (N-Type)", summary: "Over 22% efficiency, ABC cell tech & high reliability.", description: "Sleek all-black panel producing more kilowatts per square meter of roof — free energy straight from the sun." },
      ru: { title: "Солнечная панель Aiko Solar 455 Вт (N-Type)", summary: "КПД выше 22%, технология ABC, высокая надёжность.", description: "Элегантная чёрная панель, дающая больше киловатт с каждого метра крыши." }
    },
    yt_basip_at07: {
      de: { title: "BAS-IP AT-07L IP-Video-Türsprechanlage (7\")", summary: "IPS-Display, Android-Menü & Rufweiterleitung aufs Handy.", description: "Stylisches Terminal für den Flur: öffnet die Tür, zeigt Hofkameras und lässt dich dem Kurier auch von unterwegs antworten." },
      en: { title: "BAS-IP AT-07L IP Video Intercom (7\")", summary: "IPS display, Android UI & call forwarding to smartphone.", description: "Sleek indoor monitor: unlocks doors, shows yard cameras, and lets you answer couriers even when away." },
      ru: { title: "IP-видеодомофон BAS-IP AT-07L (7\")", summary: "IPS-дисплей, Android-меню, переадресация на смартфон.", description: "Стильный экран в прихожую: открывает дверь, показывает камеры двора и позволяет ответить курьеру, даже если вы в пути." }
    },
    yt_arny_kit: {
      de: { title: "ARNY AVD-740 Türsprechanlagen-Set + Außenstation", summary: "7-Zoll-Display, Foto/Video-Aufnahme & Metallpanel.", description: "Komplettset zum Auspacken und Loslegen. Hält Regen und ungebetenen Gästen zuverlässig stand." },
      en: { title: "ARNY AVD-740 Intercom Kit + Outdoor Panel", summary: "7-inch screen, photo/video capture & metal call panel.", description: "Ready-to-install kit straight out of the box. Built to handle rain and uninvited guests." },
      ru: { title: "Комплект домофона ARNY AVD-740 + панель", summary: "7-дюймовый экран, запись фото/видео, металлическая панель.", description: "Готовое решение «достал из коробки — поставил — спокойно живёшь». Не боится дождя и незваных гостей." }
    },
    yt_mikrotik_hapax2: {
      de: { title: "MikroTik hAP ax² Router (Wi-Fi 6)", summary: "Wi-Fi 6, 5× Gigabit LAN, PoE In/Out, RouterOS v7.", description: "Kompaktes Kraftpaket für VPN, getrennte Netze und Gigabit-Speed ohne Überhitzung oder ständige Neustarts." },
      en: { title: "MikroTik hAP ax² Router (Wi-Fi 6)", summary: "Wi-Fi 6, 5× Gigabit LAN, PoE In/Out, RouterOS v7.", description: "Compact powerhouse built for VPNs, VLANs, and rock-solid gigabit speeds without random reboots." },
      ru: { title: "Роутер MikroTik hAP ax² (Wi-Fi 6)", summary: "Wi-Fi 6, 5×Gigabit LAN, PoE In/Out, RouterOS v7.", description: "Маленький зверь с серьёзным характером: тянет VPN, раздельные сети и гигабит без перегрева и перезагрузок." }
    },
    yt_reyee_poe8: {
      de: { title: "Ruijie Reyee 8-Port PoE-Switch + Uplink", summary: "120 W PoE-Budget, Cloud-Verwaltung & Kamera-Auto-Reboot.", description: "Versorgt Kameras über ein einziges Kabel mit Strom und Daten — hängt eine Kamera fest, startet der Switch sie automatisch neu." },
      en: { title: "Ruijie Reyee 8-Port PoE Switch + Uplink", summary: "120 W PoE budget, cloud management & auto camera reboot.", description: "Delivers power and data to cameras over a single cable, and automatically restarts any unresponsive camera." },
      ru: { title: "PoE-коммутатор Ruijie Reyee 8 портов + Uplink", summary: "Бюджет PoE 120 Вт, облачное управление, автоперезапуск камер.", description: "Даёт камерам и питание, и интернет по одному кабелю. Если камера зависнет — сам её аккуратно перезагрузит." }
    },
    yt_tplink_ax53: {
      de: { title: "TP-Link Archer AX53 Dual-Band Wi-Fi 6 Router", summary: "AX3000, Gigabit-Ports, OneMesh & HomeShield-Schutz.", description: "Stabiles Signal für 4K-Streaming, Gaming und Video-Calls, selbst wenn alle gleichzeitig online sind." },
      en: { title: "TP-Link Archer AX53 Dual-Band Wi-Fi 6 Router", summary: "AX3000, Gigabit ports, OneMesh & HomeShield security.", description: "Stable signal for 4K movies, gaming, and video calls even when everyone at home is online at once." },
      ru: { title: "Двухдиапазонный Wi-Fi 6 роутер TP-Link Archer AX53", summary: "AX3000, гигабитные порты, OneMesh, защита HomeShield.", description: "Стабильный сигнал для фильмов в 4K, игр и Zoom-звонков, когда все дома одновременно онлайн." }
    },
    yt_ajax_fireprotect: {
      de: { title: "Ajax FireProtect 2 RB Rauch- & Hitzemelder", summary: "Geschützte Rauchkammer, 85-dB-Sirene & bis zu 7 Jahre Batterie.", description: "Erkennt echten Rauch und schnelle Temperaturanstiege — ohne bei Kochdampf sofort Alarm zu schlagen." },
      en: { title: "Ajax FireProtect 2 RB Smoke & Heat Detector", summary: "Sealed smoke chamber, 85 dB siren & up to 7-year battery.", description: "Detects real smoke and rapid temperature spikes without triggering false alarms from kitchen steam." },
      ru: { title: "Датчик дыма и тепла Ajax FireProtect 2 RB", summary: "Защищённая камера дыма, сирена 85 дБ, батарея до 7 лет.", description: "Ловит реальный дым и резкий скачок температуры, не реагируя на пар от борща. Быстрое крепление за пару минут." }
    },
    yt_uprox_mp: {
      de: { title: "U-Prox MP Wi-Fi Alarmzentrale", summary: "Ukrainische Entwicklung, WLAN + GSM & App-Steuerung.", description: "Zuverlässige Zentrale für Haus, Wochenendhaus oder kleinen Shop mit flexiblen Szenarien und schneller Einrichtung." },
      en: { title: "U-Prox MP Wi-Fi Security Hub", summary: "Ukrainian-engineered Wi-Fi + GSM hub with app control.", description: "Reliable security hub for homes, cabins, or small shops with flexible scenarios and quick setup." },
      ru: { title: "Охранный центр U-Prox MP Wi-Fi", summary: "Украинская разработка, Wi-Fi + GSM, управление в приложении.", description: "Удобный и надёжный центр охраны для дома, дачи или небольшого магазина." }
    }
  };

  function getAvailLabel(av, lang) {
    if (lang !== "uk" && av && av.i18n && av.i18n[lang]) return av.i18n[lang][0];
    return av ? av.label : "";
  }
  function getAvailFun(av, lang) {
    if (lang !== "uk" && av && av.i18n && av.i18n[lang]) return av.i18n[lang][1];
    return av ? av.fun : "";
  }
  function getCondLabel(meta, lang) {
    if (lang !== "uk" && meta && meta.i18n && meta.i18n[lang]) return meta.i18n[lang];
    return meta ? meta.label : "";
  }
  function getCatDisplayName(cat, lang) {
    if (!cat) return "YaTech";
    if (lang === "de" && CAT_NAME_DE_I18N[cat.id]) return CAT_NAME_DE_I18N[cat.id];
    if (lang === "ru" && cat.nameRu) return cat.nameRu;
    if ((lang === "en" || lang === "de") && cat.nameEn) return cat.nameEn;
    return cat.nameUk || cat.id;
  }
  function getCatTagline(cat, lang) {
    if (!cat) return "";
    if (lang !== "uk" && CAT_TAGLINE_I18N[cat.id] && CAT_TAGLINE_I18N[cat.id][lang]) {
      return CAT_TAGLINE_I18N[cat.id][lang];
    }
    return cat.taglineUk || "";
  }
  function getBrandNote(brand, lang) {
    if (!brand) return "";
    if (lang !== "uk" && BRAND_NOTE_I18N[brand.id] && BRAND_NOTE_I18N[brand.id][lang]) {
      return BRAND_NOTE_I18N[brand.id][lang];
    }
    return brand.noteUk || tr(lang, "Партнерський бренд YaTech", "YaTech-Partnermarke", "YaTech partner brand", "Партнёрский бренд YaTech");
  }
  function getProductLocalized(product, lang) {
    if (!product) return { title: "", summary: "", description: "" };
    const pack = lang !== "uk" && PRODUCT_I18N[product.id] && PRODUCT_I18N[product.id][lang];
    if (pack) {
      return {
        title: pack.title || product.title,
        summary: pack.summary || product.summary,
        description: pack.description || product.description
      };
    }
    return {
      title: product.title || "",
      summary: product.summary || "",
      description: product.description || ""
    };
  }
  function getOrderNoteLocalized(rawNote, lang) {
    const clean = String(rawNote || "").trim();
    const isDefault = !clean || clean.includes("Офіційний партнерський підбір YaTech");
    if (!isDefault) return clean;
    return tr(lang,
      "Офіційний партнерський підбір YaTech • гарантія та консультація",
      "Offizielle YaTech-Partnerauswahl • Garantie & Beratung",
      "Official YaTech partner selection • warranty & consultation",
      "Официальный партнёрский подбор YaTech • гарантия и консультация"
    );
  }

  function normalizeCondition(raw) {
    const k = String(raw || "").trim().toUpperCase();
    return CONDITION_META[k] ? k : "NEW";
  }

  function matchesCategory(product, catId) {
    if (!catId) return true;
    if (catId === "special") return product.condition === "DISCOUNTED" || product.categoryId === "special" || Boolean(product.isSpecial);
    return product.categoryId === catId;
  }

  const CAT_GRADIENTS = {
    special: "linear-gradient(135deg, #78350F 0%, #F59E0B 100%)",
    video: "linear-gradient(135deg, #0F172A 0%, #0284C7 100%)",
    energy: "linear-gradient(135deg, #064E3B 0%, #F59E0B 100%)",
    alarm: "linear-gradient(135deg, #7F1D1D 0%, #FF5722 100%)",
    access: "linear-gradient(135deg, #1E3A8A 0%, #6366F1 100%)",
    network: "linear-gradient(135deg, #134E4A 0%, #14B8A6 100%)",
    fire: "linear-gradient(135deg, #7C2D12 0%, #EF4444 100%)",
    mounting: "linear-gradient(135deg, #1E293B 0%, #0EA5E9 100%)",
    tools: "linear-gradient(135deg, #334155 0%, #F97316 100%)",
    thermal: "linear-gradient(135deg, #172554 0%, #06B6D4 100%)",
    equipment: "linear-gradient(135deg, #3F3F46 0%, #84CC16 100%)",
    audio: "linear-gradient(135deg, #312E81 0%, #EC4899 100%)",
    software: "linear-gradient(135deg, #0F172A 0%, #3B82F6 100%)",
    home: "linear-gradient(135deg, #065F46 0%, #10B981 100%)"
  };

  function isProductStudioPhoto(url) {
    const s = String(url || "");
    return /yatech_[0-9a-f]{12}\./i.test(s) || s.startsWith("data:image/") || (/^https?:\/\//i.test(s) && !/viatec/i.test(s));
  }

  function sanitizeSpecs(raw) {
    if (!Array.isArray(raw)) return [];
    const out = [];
    raw.forEach((s) => {
      if (!s || typeof s !== "object") return;
      const label = scrubSupplier(s.label || "").slice(0, 64);
      const value = scrubSupplier(s.value || "").slice(0, 140);
      if (label && value && out.length < 18) out.push({ label, value });
    });
    return out;
  }

  function parseSpecsTextarea(text) {
    const out = [];
    String(text || "").split(/\r?\n/).forEach((line) => {
      const idx = line.indexOf(":");
      if (idx <= 0) return;
      const label = scrubSupplier(line.slice(0, idx)).slice(0, 64);
      const value = scrubSupplier(line.slice(idx + 1)).slice(0, 140);
      if (label && value && out.length < 18) out.push({ label, value });
    });
    return out;
  }

  function specsToTextarea(specs) {
    return sanitizeSpecs(specs).map((s) => `${s.label}: ${s.value}`).join("\n");
  }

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

  function resolveCategoryImage(catId) {
    return CATEGORY_IMAGES[catId] || CATEGORY_IMAGES.video;
  }

  function resolveProductImage(product) {
    const raw = String((product && product.imageUrl) || "").trim();
    if (raw && !/viatec/i.test(raw)) {
      if (raw.startsWith("data:image/") || raw.startsWith("assets/") || /^https?:\/\//i.test(raw)) {
        return raw;
      }
    }
    return resolveCategoryImage(product && product.categoryId);
  }

  function slugifyBrandId(name) {
    const base = String(name || "")
      .toLowerCase()
      .replace(/[^a-z0-9а-яіїєґ]+/gi, "-")
      .replace(/^-+|-+$/g, "")
      .slice(0, 28);
    return base || ("br-" + Date.now());
  }

  /* IndexedDB helper for persistent local videos uploaded from PC/smartphone */
  function openMediaDb() {
    return new Promise((resolve, reject) => {
      if (!window.indexedDB) {
        reject(new Error("IndexedDB unavailable"));
        return;
      }
      const req = indexedDB.open(MEDIA_DB_NAME, 1);
      req.onupgradeneeded = () => {
        const db = req.result;
        if (!db.objectStoreNames.contains(MEDIA_STORE)) {
          db.createObjectStore(MEDIA_STORE);
        }
      };
      req.onsuccess = () => resolve(req.result);
      req.onerror = () => reject(req.error || new Error("IndexedDB error"));
    });
  }

  async function saveVideoBlob(key, blob) {
    const db = await openMediaDb();
    return new Promise((resolve, reject) => {
      const tx = db.transaction(MEDIA_STORE, "readwrite");
      tx.objectStore(MEDIA_STORE).put(blob, key);
      tx.oncomplete = () => resolve(true);
      tx.onerror = () => reject(tx.error || new Error("Save video failed"));
    });
  }

  async function loadVideoBlobUrl(key) {
    try {
      const db = await openMediaDb();
      const blob = await new Promise((resolve, reject) => {
        const tx = db.transaction(MEDIA_STORE, "readonly");
        const req = tx.objectStore(MEDIA_STORE).get(key);
        req.onsuccess = () => resolve(req.result || null);
        req.onerror = () => reject(req.error);
      });
      return blob ? URL.createObjectURL(blob) : "";
    } catch (_) {
      return "";
    }
  }

  async function deleteVideoBlob(key) {
    try {
      const db = await openMediaDb();
      const tx = db.transaction(MEDIA_STORE, "readwrite");
      tx.objectStore(MEDIA_STORE).delete(key);
    } catch (_) {}
  }

  /* Compress uploaded image safely for persistent localStorage storage */
  function compressImageFile(file) {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onerror = () => reject(new Error("Помилка читання файлу"));
      reader.onload = () => {
        const img = new Image();
        img.onerror = () => reject(new Error("Непідтримуваний формат фото"));
        img.onload = () => {
          const maxDim = 820;
          let w = img.width || 1;
          let h = img.height || 1;
          if (w > maxDim || h > maxDim) {
            if (w >= h) { h = Math.round((h * maxDim) / w); w = maxDim; }
            else { w = Math.round((w * maxDim) / h); h = maxDim; }
          }
          const canvas = document.createElement("canvas");
          canvas.width = w;
          canvas.height = h;
          const ctx = canvas.getContext("2d");
          ctx.fillStyle = "#FFFFFF";
          ctx.fillRect(0, 0, w, h);
          ctx.drawImage(img, 0, 0, w, h);
          resolve(canvas.toDataURL("image/jpeg", 0.8));
        };
        img.src = reader.result;
      };
      reader.readAsDataURL(file);
    });
  }

  function defaultSettings() {
    return {
      isEnabled: true,
      showPrices: true,
      markupPercent: 0,
      orderTelegram: "yahalyavaua",
      orderPhone: "",
      orderNote: "Офіційний партнерський підбір YaTech • гарантія та консультація",
      draftUntilApproved: false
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

  function loadAdminOverrides() {
    try {
      const raw = JSON.parse(localStorage.getItem(ADMIN_OVERRIDES_KEY) || "null");
      if (raw && typeof raw === "object") return raw;
    } catch (_) {}
    return null;
  }

  function saveAdminOverrides() {
    try {
      const editedProducts = (catalog.products || []).filter((p) => p && (p.isEditedByAdmin || p.origin === "MANUAL"));
      const catOverrides = (catalog.categories || []).map((c) => ({
        id: c.id,
        nameUk: c.nameUk,
        taglineUk: c.taglineUk,
        visible: c.visible !== false,
        sortOrder: c.sortOrder
      }));
      const brandOverrides = (catalog.brands || []).map((b) => ({
        id: b.id,
        name: b.name,
        noteUk: b.noteUk,
        categories: Array.isArray(b.categories) ? b.categories : [],
        visible: b.visible !== false
      }));
      const payload = {
        savedAt: new Date().toISOString(),
        products: editedProducts,
        categories: catOverrides,
        brands: brandOverrides
      };
      try {
        localStorage.setItem(ADMIN_OVERRIDES_KEY, JSON.stringify(payload));
      } catch (_) {
        // Fallback: drop oversized inline data-URI images so text edits still survive quota limits
        payload.products = editedProducts.map((p) => {
          const url = String(p.imageUrl || "");
          return url.startsWith("data:image/") && url.length > 60000
            ? Object.assign({}, p, { imageUrl: resolveCategoryImage(p.categoryId) })
            : p;
        });
        localStorage.setItem(ADMIN_OVERRIDES_KEY, JSON.stringify(payload));
      }
    } catch (_) {}
  }

  function loadLocalCatalog() {
    try {
      const raw = JSON.parse(localStorage.getItem(CATALOG_KEY) || "null");
      if (raw && Array.isArray(raw.products) && Array.isArray(raw.categories) && Array.isArray(raw.brands)) {
        // Backfill missing studio images on older cached catalogs
        raw.products = raw.products.map((p) => Object.assign({}, p, {
          condition: normalizeCondition(p.condition),
          imageUrl: resolveProductImage(p),
          videoUrl: String(p.videoUrl || "").trim(),
          hasLocalVideo: Boolean(p.hasLocalVideo)
        }));
        return raw;
      }
    } catch (_) {}
    const overrides = loadAdminOverrides();
    return {
      schemaVersion: 2,
      storeName: "YaTech",
      sellerLabel: "YaTech • Партнер YaHalyava",
      updatedAt: "",
      syncMode: "LOCAL_EMPTY",
      categories: (overrides && Array.isArray(overrides.categories)) ? overrides.categories : [],
      brands: (overrides && Array.isArray(overrides.brands)) ? overrides.brands : [],
      products: (overrides && Array.isArray(overrides.products))
        ? overrides.products.map((p) => Object.assign({}, p, {
            condition: normalizeCondition(p.condition),
            imageUrl: resolveProductImage(p),
            videoUrl: String(p.videoUrl || "").trim(),
            hasLocalVideo: Boolean(p.hasLocalVideo)
          }))
        : []
    };
  }

  function persistCatalog(fromSync) {
    let fullSaved = false;
    try {
      localStorage.setItem(CATALOG_KEY, JSON.stringify(catalog));
      fullSaved = true;
    } catch (_) {
      // Remove stale oversized cache when catalog exceeds browser ~5MB localStorage limit
      try { localStorage.removeItem(CATALOG_KEY); } catch (__) {}
    }
    if (!fromSync || !fullSaved) {
      saveAdminOverrides();
    }
  }

  let settings = loadSettings();
  let catalog = loadLocalCatalog();
  let syncInFlight = false;
  let lastSyncNote = "";
  let jokeIdx = Math.floor(Math.random() * TECH_JOKES.length);
  let viewMode = "all"; // all | categories | brands | instock
  let selectedCatId = "";
  let selectedSubCat = "";
  let selectedBrandId = "";
  let conditionFilter = "ALL"; // ALL | NEW | USED | DISCOUNTED
  let searchQuery = "";
  let visibleLimit = PAGE_STEP;
  let adminSub = "products"; // products | categories | brands
  let adminProdFilter = "ALL"; // ALL | REVIEW | IN_STOCK | NEW | USED | DISCOUNTED | AUTO | MANUAL | EDITED | HIDDEN
  let adminCatFilter = "";
  let adminSearch = "";
  let adminVisibleLimit = 40;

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

  function formatPrice(basePrice, lang) {
    const l = lang || getLang();
    const ask = tr(l, "Ціна за запитом", "Preis auf Anfrage", "Price on request", "Цена по запросу");
    if (!settings.showPrices) return ask;
    const finalPrice = computeDisplayPrice(basePrice);
    if (!finalPrice) return ask;
    const unit = (l === "en" || l === "de") ? " UAH" : " грн";
    return finalPrice.toString().replace(/\B(?=(\d{3})+(?!\d))/g, " ") + unit;
  }

  function getCategory(id) {
    return (catalog.categories || []).find((c) => c.id === id) || null;
  }

  function getBrand(id) {
    return (catalog.brands || []).find((b) => b.id === id) || null;
  }

  function ensureBrand(name, catId) {
    const clean = scrubSupplier(name);
    if (!clean) return null;
    const existing = (catalog.brands || []).find((b) => b.name.toLowerCase() === clean.toLowerCase());
    if (existing) return existing;
    const newBrand = {
      id: slugifyBrandId(clean),
      name: clean,
      categories: catId ? [catId] : [],
      noteUk: "Додано адміністратором YaTech",
      visible: true
    };
    catalog.brands.push(newBrand);
    return newBrand;
  }

  function mergeRemoteCatalog(remote) {
    if (!remote || typeof remote !== "object") return 0;
    const prevCats = Array.isArray(catalog.categories) ? catalog.categories : [];
    const prevBrands = Array.isArray(catalog.brands) ? catalog.brands : [];
    const prevProds = Array.isArray(catalog.products) ? catalog.products : [];

    const catMap = new Map();
    prevCats.forEach((c) => catMap.set(c.id, c));
    (remote.categories || []).forEach((c) => {
      if (!catMap.has(c.id)) {
        catMap.set(c.id, Object.assign({}, c, {
          nameUk: scrubSupplier(c.nameUk || c.nameRu || c.id),
          taglineUk: scrubSupplier(c.taglineUk || ""),
          visible: c.visible !== false
        }));
      } else if (typeof c.sortOrder === "number") {
        const curCat = catMap.get(c.id);
        curCat.sortOrder = c.sortOrder;
      }
    });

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

    const prodMap = new Map();
    prevProds.forEach((p) => {
      prodMap.set(p.id, Object.assign({}, p, {
        subCategory: scrubSupplier(p.subCategory || ""),
        condition: normalizeCondition(p.condition),
        specs: sanitizeSpecs(p.specs),
        isEditedByAdmin: Boolean(p.isEditedByAdmin),
        imageUrl: resolveProductImage(p)
      }));
    });
    let added = 0;
    let updated = 0;
    (remote.products || []).forEach((rp) => {
      if (!rp || !rp.title) return;
      const id = String(rp.id || ("yt_" + rp.title.toLowerCase().slice(0, 16)));
      const remoteImg = typeof rp.imageUrl === "string" && !/viatec/i.test(rp.imageUrl) ? rp.imageUrl : "";
      const remoteSpecs = sanitizeSpecs(rp.specs);
      const remoteCond = normalizeCondition(rp.condition);
      if (prodMap.has(id)) {
        const cur = prodMap.get(id);
        if (cur.isEditedByAdmin) {
          if (!cur.imageUrl && remoteImg) cur.imageUrl = remoteImg;
          return;
        }
        // Auto-refresh price, availability, condition, specs, photo & description for unedited AUTO items
        if (rp.origin === "AUTO" || cur.origin === "AUTO") {
          const nextPrice = typeof rp.priceUah === "number" && rp.priceUah > 0 ? Math.round(rp.priceUah) : cur.priceUah;
          const nextAvail = AVAIL_META[rp.availability] ? rp.availability : cur.availability;
          const nextImg = isProductStudioPhoto(remoteImg) ? remoteImg : (cur.imageUrl || remoteImg || resolveCategoryImage(rp.categoryId || cur.categoryId));
          const nextSpecial = Boolean(rp.isSpecial) || rp.categoryId === "special";
          const changed = cur.priceUah !== nextPrice || cur.availability !== nextAvail || cur.condition !== remoteCond || Boolean(cur.isSpecial) !== nextSpecial || cur.imageUrl !== nextImg || (remoteSpecs.length > 0 && (!cur.specs || cur.specs.length === 0));
          cur.sku = scrubSupplier(rp.sku || cur.sku || "");
          cur.categoryId = rp.categoryId || cur.categoryId;
          cur.subCategory = scrubSupplier(rp.subCategory || cur.subCategory || "");
          cur.brandId = rp.brandId || cur.brandId;
          cur.brandName = scrubSupplier(rp.brandName || cur.brandName || "YaTech") || "YaTech";
          cur.priceUah = nextPrice;
          cur.availability = nextAvail;
          cur.condition = remoteCond;
          cur.isSpecial = nextSpecial;
          cur.imageUrl = nextImg;
          if (remoteSpecs.length > 0) cur.specs = remoteSpecs;
          if (rp.summary && rp.summary.length > (cur.summary || "").length) cur.summary = scrubSupplier(rp.summary);
          if (rp.description && rp.description.length > (cur.description || "").length) cur.description = scrubSupplier(rp.description);
          if (changed) updated += 1;
        } else if (!cur.imageUrl && remoteImg) {
          cur.imageUrl = remoteImg;
        }
        return;
      }
      added += 1;
      prodMap.set(id, {
        id,
        sku: scrubSupplier(rp.sku || ""),
        title: scrubSupplier(rp.title),
        categoryId: rp.categoryId || "video",
        subCategory: scrubSupplier(rp.subCategory || ""),
        brandId: rp.brandId || "partner",
        brandName: scrubSupplier(rp.brandName || "YaTech") || "YaTech",
        priceUah: typeof rp.priceUah === "number" && rp.priceUah > 0 ? Math.round(rp.priceUah) : null,
        currency: "UAH",
        availability: AVAIL_META[rp.availability] ? rp.availability : "ASK",
        condition: remoteCond,
        summary: scrubSupplier(rp.summary || ""),
        description: scrubSupplier(rp.description || ""),
        specs: remoteSpecs,
        imageUrl: remoteImg || resolveCategoryImage(rp.categoryId || "video"),
        videoUrl: "",
        hasLocalVideo: false,
        origin: rp.origin === "AUTO" ? "AUTO" : (rp.origin === "MANUAL" ? "MANUAL" : "CURATED"),
        isEditedByAdmin: false,
        isPublished: rp.origin === "AUTO" ? (!settings.draftUntilApproved && rp.isPublished !== false) : Boolean(rp.isPublished),
        isLinkApproved: Boolean(rp.isLinkApproved),
        isFeatured: Boolean(rp.isFeatured),
        isSpecial: Boolean(rp.isSpecial) || rp.categoryId === "special"
      });
    });

    catalog = {
      schemaVersion: 2,
      storeName: "YaTech",
      sellerLabel: "YaTech • Партнер YaHalyava",
      updatedAt: remote.updatedAt || new Date().toISOString(),
      syncMode: remote.syncMode || "SYNCED",
      autoCollectedCount: Number(remote.autoCollectedCount) || 0,
      categories: Array.from(catMap.values()).sort((a, b) => (a.sortOrder || 99) - (b.sortOrder || 99)),
      brands: Array.from(brandMap.values()),
      products: Array.from(prodMap.values())
    };
    persistCatalog(true);
    return { added, updated };
  }

  async function syncCatalog(manual, onDone, langRaw) {
    if (syncInFlight) return;
    const lang = getLang(langRaw ? { state: { lang: langRaw } } : null);
    syncInFlight = true;
    if (manual) lastSyncNote = tr(lang, "Оновлюємо каталог YaTech...", "Aktualisiere YaTech-Katalog...", "Refreshing YaTech catalog...", "Обновляем каталог YaTech...");
    try {
      const res = await fetch(`${FEED_URL}?t=${Date.now()}`, { cache: "no-store" });
      if (!res.ok) throw new Error("HTTP " + res.status);
      const data = await res.json();
      const diff = mergeRemoteCatalog(data);
      const added = diff && typeof diff === "object" ? diff.added : Number(diff || 0);
      const updated = diff && typeof diff === "object" ? diff.updated : 0;
      lastSyncNote = (added > 0 || updated > 0)
        ? tr(lang,
            `Оновлено: +${added} нових, ${updated} актуалізовано (всього ${catalog.products.length})`,
            `Aktualisiert: +${added} neu, ${updated} aktualisiert (${catalog.products.length} gesamt)`,
            `Updated: +${added} new, ${updated} refreshed (${catalog.products.length} total)`,
            `Обновлено: +${added} новых, ${updated} актуализировано (всего ${catalog.products.length})`
          )
        : tr(lang,
            `Каталог актуальний (${catalog.products.length} товарів, ${catalog.brands.length} брендів)`,
            `Katalog aktuell (${catalog.products.length} Artikel, ${catalog.brands.length} Marken)`,
            `Catalog is up to date (${catalog.products.length} items, ${catalog.brands.length} brands)`,
            `Каталог актуален (${catalog.products.length} товаров, ${catalog.brands.length} брендов)`
          );
      if (typeof onDone === "function") onDone(true, lastSyncNote);
    } catch (_) {
      lastSyncNote = catalog.products.length > 0
        ? tr(lang, "Мережа недоступна — показано збережений каталог.", "Offline — gespeicherter Katalog wird angezeigt.", "Offline — showing cached catalog.", "Сеть недоступна — показан сохранённый каталог.")
        : tr(lang, "Не вдалося завантажити каталог. Спробуйте пізніше.", "Katalog konnte nicht geladen werden.", "Could not load catalog. Try again later.", "Не удалось загрузить каталог. Попробуйте позже.");
      if (typeof onDone === "function") onDone(false, lastSyncNote);
    } finally {
      syncInFlight = false;
    }
  }

  function buildOrderUrl(product, lang) {
    const loc = lang || "uk";
    const locProd = getProductLocalized(product, loc);
    const tg = String(settings.orderTelegram || "yahalyavaua").replace(/^@+/, "").trim() || "yahalyavaua";
    const priceText = formatPrice(product.priceUah, loc);
    const skuText = product.sku ? ` (SKU: ${product.sku})` : "";
    const msg = tr(loc,
      `Вітаю! Цікавить товар у вітрині YaTech:\n${locProd.title}${skuText}\nБренд: ${product.brandName}\nЦіна: ${priceText}`,
      `Hallo! Ich interessiere mich für einen YaTech-Artikel:\n${locProd.title}${skuText}\nMarke: ${product.brandName}\nPreis: ${priceText}`,
      `Hello! I'm interested in a YaTech item:\n${locProd.title}${skuText}\nBrand: ${product.brandName}\nPrice: ${priceText}`,
      `Здравствуйте! Интересует товар в витрине YaTech:\n${locProd.title}${skuText}\nБренд: ${product.brandName}\nЦена: ${priceText}`
    );
    const finalMsg = (window.YaHalyavaGrowth && typeof window.YaHalyavaGrowth.appendRefToTelegramMessage === "function")
      ? window.YaHalyavaGrowth.appendRefToTelegramMessage(msg)
      : msg;
    return `https://t.me/${encodeURIComponent(tg)}?text=${encodeURIComponent(finalMsg)}`;
  }

  function openModal(title, bodyHtml, extraClass) {
    const modal = document.getElementById("adminModal");
    const t = document.getElementById("adminModalTitle");
    const b = document.getElementById("adminModalBody");
    if (!modal || !t || !b) return;
    modal.classList.remove("yt-wide-modal", "yt-expanded-modal");
    if (extraClass) {
      String(extraClass).split(/\s+/).filter(Boolean).forEach((cls) => modal.classList.add(cls));
    }
    t.textContent = title;
    b.innerHTML = bodyHtml;
    modal.hidden = false;
    const closeBtn = document.getElementById("adminModalCloseBtn");
    if (closeBtn && !closeBtn.dataset.ytBound) {
      closeBtn.dataset.ytBound = "1";
      closeBtn.addEventListener("click", () => {
        modal.classList.remove("yt-wide-modal", "yt-expanded-modal");
      });
    }
  }

  function closeModal() {
    const modal = document.getElementById("adminModal");
    if (modal) {
      modal.classList.remove("yt-wide-modal", "yt-expanded-modal");
      modal.hidden = true;
    }
  }

  function openProductModal(product, ctx) {
    const lang = getLang(ctx);
    const locProd = getProductLocalized(product, lang);
    const cat = getCategory(product.categoryId);
    const av = AVAIL_META[product.availability] || AVAIL_META.ASK;
    const imgUrl = resolveProductImage(product);
    const studioFit = isProductStudioPhoto(imgUrl);
    const hasVideo = Boolean(product.hasLocalVideo || product.videoUrl);
    const specsList = sanitizeSpecs(product.specs);
    const mediaHtml = `
      <div id="ytDetailMediaBox" style="position:relative;width:100%;border-radius:14px;overflow:hidden;background:${studioFit ? "#FFFFFF" : "#111827"};border:${studioFit ? "1px solid rgba(15,23,42,0.08)" : "none"};">
        <img id="ytDetailPoster" src="${esc(imgUrl)}" alt="${esc(locProd.title)}" style="width:100%;height:240px;object-fit:${studioFit ? "contain" : "cover"};padding:${studioFit ? "10px" : "0"};box-sizing:border-box;display:block;background:${studioFit ? "#FFFFFF" : "#f3f4f6"};" onerror="this.onerror=null;this.style.objectFit='cover';this.style.padding='0';this.src='${esc(resolveCategoryImage(product.categoryId))}';" />
        <img class="yh-logo-wm-stamp" src="assets/yatech-logo.png?v=sharp1" alt="" aria-hidden="true" style="position:absolute;left:10px;bottom:10px;width:68px;height:68px;object-fit:contain;opacity:0.97;pointer-events:none;image-rendering:-webkit-optimize-contrast;filter:drop-shadow(0 2px 6px rgba(15,23,42,0.45));" />
        ${hasVideo ? `<div id="ytVideoHolder" style="display:none;background:#000;"><video id="ytDetailVideo" controls playsinline preload="metadata" style="width:100%;max-height:300px;display:block;"></video></div>` : ""}
      </div>
    `;
    const priceLabel = formatPrice(product.priceUah, lang);
    const orderUrl = buildOrderUrl(product, lang);
    const phoneHtml = settings.orderPhone
      ? `<a class="secondary-btn focusable" href="tel:${esc(settings.orderPhone.replace(/[^\d+]/g, ""))}" style="text-decoration:none;">${tr(lang, "Дзвінок", "Anruf", "Call", "Звонок")}: ${esc(settings.orderPhone)}</a>`
      : "";
    const skuBtn = product.sku
      ? `<button class="secondary-btn focusable" id="ytCopySkuBtn" type="button">SKU: ${esc(product.sku)}</button>`
      : "";
    const isAdmin = Boolean(ctx && ctx.state && ctx.state.isAdminUnlocked);
    const adminEditBtn = isAdmin
      ? `<button class="secondary-btn focusable" id="ytModalAdminEditBtn" type="button">${tr(lang, "Редагувати", "Bearbeiten", "Edit", "Редактировать")}</button>`
      : "";
    const statusBadge = !product.isPublished
      ? `<span style="font-size:0.78em;font-weight:700;padding:3px 9px;border-radius:99px;background:#64748B26;color:#475569;">${tr(lang, "Приховано / Чернетка", "Ausgeblendet / Entwurf", "Hidden / Draft", "Скрыто / Черновик")}</span>`
      : "";
    const specsHtml = specsList.length > 0
      ? `
        <div style="margin:10px 0 12px;border:1px solid var(--outline,rgba(15,23,42,0.12));border-radius:12px;overflow:hidden;">
          <div style="padding:8px 12px;font-weight:800;font-size:0.9em;background:rgba(15,23,42,0.04);">${tr(lang, "Характеристики", "Spezifikationen", "Specifications", "Характеристики")}</div>
          <div style="padding:4px 12px 8px;">
            ${specsList.map((s) => `
              <div style="display:flex;justify-content:space-between;gap:12px;padding:6px 0;border-bottom:1px dashed rgba(100,116,139,0.3);font-size:0.86em;">
                <span style="color:var(--text-muted);flex:0 0 44%;">${esc(s.label)}</span>
                <span style="font-weight:600;text-align:right;flex:1;">${esc(s.value)}</span>
              </div>
            `).join("")}
          </div>
        </div>
      `
      : "";

    const condKey = normalizeCondition(product.condition);
    const condMeta = CONDITION_META[condKey];
    const condBadge = `<span style="font-size:0.8em;font-weight:800;padding:4px 10px;border-radius:99px;background:${condMeta.bg};color:${condMeta.color};">${esc(getCondLabel(condMeta, lang))}</span>`;
    const isSpecialProd = Boolean(product.isSpecial || product.categoryId === "special");
    const specialBadge = isSpecialProd
      ? `<span style="font-size:0.8em;font-weight:800;padding:4px 10px;border-radius:99px;background:#1FB3CD;color:#fff;">${tr(lang, "Спецціна", "Sonderpreis", "Special", "Спеццена")}</span>`
      : "";
    const bodyHtml = `
      ${mediaHtml}
      <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;margin-top:12px;">
        <span style="font-size:0.86em;font-weight:700;color:var(--primary,#FF5722);">${esc(product.brandName)} • ${esc(getCatDisplayName(cat, lang))}${product.subCategory ? ` • ${esc(product.subCategory)}` : ""}</span>
        <div style="display:flex;gap:6px;flex-wrap:wrap;">
          ${statusBadge}
          ${specialBadge}
          ${condBadge}
          <span style="font-size:0.8em;font-weight:700;padding:4px 10px;border-radius:99px;background:${av.color}1F;color:${av.color};">${esc(getAvailLabel(av, lang))}</span>
        </div>
      </div>
      <h2 style="margin:8px 0 6px;font-size:1.25em;">${esc(locProd.title)}</h2>
      <div style="font-size:1.35em;font-weight:800;margin-bottom:4px;">${esc(priceLabel)}</div>
      <div style="font-size:0.84em;color:var(--text-muted);margin-bottom:10px;">${esc(getAvailFun(av, lang))}</div>
      ${locProd.summary ? `<p style="margin:0 0 8px;font-weight:600;white-space:pre-line;">${esc(locProd.summary)}</p>` : ""}
      ${locProd.description ? `<p style="margin:0 0 10px;color:var(--text-muted);line-height:1.45;white-space:pre-line;">${esc(locProd.description)}</p>` : ""}
      ${specsHtml}
      <div style="font-size:0.82em;padding:8px 10px;border-radius:10px;background:rgba(0,137,123,0.09);margin-bottom:12px;">
        ${esc(getOrderNoteLocalized(settings.orderNote, lang))}
      </div>
      <div class="btn-row" style="flex-wrap:wrap;gap:8px;">
        <a class="primary-btn focusable" href="${esc(orderUrl)}" target="_blank" rel="noopener noreferrer" style="text-decoration:none;">${tr(lang, "Замовити / Запитати в Telegram ↗", "In Telegram anfragen ↗", "Order / Ask on Telegram ↗", "Заказать / Спросить в Telegram ↗")}</a>
        <button class="secondary-btn focusable" id="ytCopyRefBtn" type="button">${tr(lang, "Реф-посилання %", "Ref-Link %", "Ref link %", "Реф-ссылка %")}</button>
        ${phoneHtml}
        ${skuBtn}
        ${adminEditBtn}
      </div>
      ${!product.isLinkApproved ? `<p style="margin:8px 0 0;font-size:0.8em;color:var(--text-muted);">${tr(lang, "Пряме зовнішнє посилання заблоковано до перевірки адміністратором. Заявка йде напряму в YaTech.", "Externer Link bis zur Admin-Prüfung gesperrt.", "External link locked until admin approval.", "Прямая внешняя ссылка заблокирована до проверки администратором.")}</p>` : ""}
    `;
    openModal("YaTech • " + product.brandName, bodyHtml);

    if (hasVideo) {
      const holder = document.getElementById("ytVideoHolder");
      const videoEl = document.getElementById("ytDetailVideo");
      const posterEl = document.getElementById("ytDetailPoster");
      const attach = (src) => {
        if (!src || !videoEl || !holder) return;
        videoEl.src = src;
        holder.style.display = "block";
        if (posterEl) posterEl.style.display = "none";
      };
      if (product.hasLocalVideo) {
        loadVideoBlobUrl("vid_" + product.id).then((blobUrl) => {
          if (blobUrl) attach(blobUrl);
          else if (product.videoUrl) attach(product.videoUrl);
        });
      } else if (product.videoUrl) {
        attach(product.videoUrl);
      }
    }

    document.getElementById("ytCopySkuBtn")?.addEventListener("click", () => {
      try { navigator.clipboard.writeText(product.sku); } catch (_) {}
      if (ctx && ctx.showToast) ctx.showToast(tr(lang, `Артикул скопійовано: ${product.sku}`, `Artikelnummer kopiert: ${product.sku}`, `SKU copied: ${product.sku}`, `Артикул скопирован: ${product.sku}`));
    });
    document.getElementById("ytCopyRefBtn")?.addEventListener("click", async () => {
      const gh = window.YaHalyavaGrowth;
      if (!gh) return;
      const partner = await gh.loadOrEnrollPartner();
      if (!partner || !partner.refCode) {
        if (typeof gh.openPartnerWalletModal === "function") gh.openPartnerWalletModal();
        return;
      }
      const refUrl = gh.buildPartnerLink("YATECH_PRODUCT", product.id, partner.refCode);
      try { navigator.clipboard.writeText(refUrl); } catch (_) {}
      if (ctx && ctx.showToast) ctx.showToast(tr(lang, `Реф-посилання скопійовано (${partner.refCode})`, `Ref-Link kopiert (${partner.refCode})`, `Ref link copied (${partner.refCode})`, `Реф-ссылка скопирована (${partner.refCode})`));
    });
    document.getElementById("ytModalAdminEditBtn")?.addEventListener("click", () => {
      closeModal();
      openProductEditor(product, ctx, () => {
        if (ctx && typeof ctx.rerender === "function") ctx.rerender();
      });
    });
  }

  function createProductCard(product, ctx) {
    const lang = getLang(ctx);
    const locProd = getProductLocalized(product, lang);
    const cat = getCategory(product.categoryId);
    const av = AVAIL_META[product.availability] || AVAIL_META.ASK;
    const grad = CAT_GRADIENTS[product.categoryId] || CAT_GRADIENTS.video;
    const imgUrl = resolveProductImage(product);
    const studioFit = isProductStudioPhoto(imgUrl);
    const hasVideo = Boolean(product.hasLocalVideo || product.videoUrl);
    const specsCount = sanitizeSpecs(product.specs).length;
    const card = document.createElement("article");
    card.className = "deal-card focusable";
    card.tabIndex = 0;
    card.style.cursor = "pointer";
    const condKey = normalizeCondition(product.condition);
    const condPill = condKey === "DISCOUNTED"
      ? `<span style="background:#F59E0B;color:#fff;font-size:0.7em;font-weight:800;padding:3px 8px;border-radius:99px;">${esc(getCondLabel(CONDITION_META.DISCOUNTED, lang))}</span>`
      : condKey === "USED"
        ? `<span style="background:#4F46E5;color:#fff;font-size:0.7em;font-weight:800;padding:3px 8px;border-radius:99px;">${esc(getCondLabel(CONDITION_META.USED, lang))}</span>`
        : "";
    const isSpecialCard = Boolean(product.isSpecial || product.categoryId === "special");
    const specialPill = isSpecialCard
      ? `<span style="background:#1FB3CD;color:#fff;font-size:0.7em;font-weight:800;padding:3px 8px;border-radius:99px;">${tr(lang, "Спецціна", "Sonderpreis", "Special", "Спеццена")}</span>`
      : "";
    const topLeftBadges = (condPill || specialPill || product.isFeatured)
      ? `<div style="position:absolute;top:8px;left:8px;display:flex;gap:5px;flex-wrap:wrap;">${condPill}${specialPill}${product.isFeatured ? `<span style="background:#FFB300;color:#1F1600;font-size:0.72em;font-weight:800;padding:3px 8px;border-radius:99px;">TOP</span>` : ""}</div>`
      : "";
    card.innerHTML = `
      <div class="deal-visual" style="background:${studioFit ? "#FFFFFF" : grad};position:relative;height:164px;overflow:hidden;border-bottom:1px solid rgba(15,23,42,0.06);">
        <img src="${esc(imgUrl)}" alt="${esc(locProd.title)}" loading="lazy" style="width:100%;height:164px;object-fit:${studioFit ? "contain" : "cover"};padding:${studioFit ? "8px" : "0"};box-sizing:border-box;display:block;background:${studioFit ? "#FFFFFF" : "#f3f4f6"};" onerror="this.onerror=null;this.style.objectFit='cover';this.style.padding='0';this.src='${esc(resolveCategoryImage(product.categoryId))}';" />
        <img class="yh-logo-wm-stamp" src="assets/yatech-logo.png?v=sharp1" alt="" aria-hidden="true" style="position:absolute;left:7px;bottom:7px;width:48px;height:48px;object-fit:contain;opacity:0.96;pointer-events:none;image-rendering:-webkit-optimize-contrast;filter:drop-shadow(0 2px 5px rgba(15,23,42,0.42));" />
        ${topLeftBadges}
        ${hasVideo ? `<span style="position:absolute;bottom:8px;right:8px;background:rgba(15,23,42,0.82);color:#fff;font-size:0.7em;font-weight:700;padding:3px 8px;border-radius:99px;">▶ ${tr(lang, "Відео", "Video", "Video", "Видео")}</span>` : ""}
        <span style="position:absolute;top:8px;right:8px;background:${av.color};color:#fff;font-size:0.7em;font-weight:700;padding:3px 8px;border-radius:99px;">${esc(getAvailLabel(av, lang))}</span>
      </div>
      <div class="deal-body">
        <div class="deal-brand-row" style="display:flex;justify-content:space-between;align-items:center;gap:6px;font-size:0.78em;color:var(--text-muted);">
          <span><strong>${esc(product.brandName)}</strong> • ${esc(product.subCategory || getCatDisplayName(cat, lang))}</span>
          ${product.sku ? `<span style="opacity:0.75;">${esc(product.sku)}</span>` : ""}
        </div>
        <h3 class="deal-title" style="margin:6px 0 4px;">${esc(locProd.title)}</h3>
        <p class="deal-summary" style="margin:0 0 8px;">${esc(locProd.summary || getAvailFun(av, lang))}</p>
        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-top:auto;padding-top:6px;flex-wrap:wrap;">
          <strong style="font-size:1.06em;line-height:1.2;color:var(--primary,#FF5722);white-space:nowrap;">${esc(formatPrice(product.priceUah, lang))}</strong>
          <span style="font-size:0.8em;font-weight:700;color:#00897B;white-space:nowrap;">${specsCount > 0 ? tr(lang, `Хар-ки (${specsCount}) →`, `Specs (${specsCount}) →`, `Specs (${specsCount}) →`, `Хар-ки (${specsCount}) →`) : tr(lang, "Детальніше →", "Details →", "Details →", "Подробнее →")}</span>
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

    const subCatsForActive = selectedCatId
      ? Array.from(new Set(publicProds.filter((p) => matchesCategory(p, selectedCatId) && p.subCategory).map((p) => p.subCategory)))
      : [];

    const specialPublicCount = publicProds.filter((p) => matchesCategory(p, "special")).length;
    const discountedPublicCount = publicProds.filter((p) => p.condition === "DISCOUNTED").length;
    const usedPublicCount = publicProds.filter((p) => p.condition === "USED").length;
    const newPublicCount = publicProds.filter((p) => normalizeCondition(p.condition) === "NEW").length;

    const filtered = publicProds.filter((p) => {
      if (viewMode === "instock" && p.availability !== "IN_STOCK") return false;
      if (conditionFilter !== "ALL" && normalizeCondition(p.condition) !== conditionFilter) return false;
      if (selectedCatId && !matchesCategory(p, selectedCatId)) return false;
      if (selectedSubCat && p.subCategory !== selectedSubCat) return false;
      if (selectedBrandId && p.brandId !== selectedBrandId) return false;
      if (!q) return true;
      const catObj = getCategory(p.categoryId);
      const lp = getProductLocalized(p, getLang(ctx));
      const hay = `${p.title} ${lp.title} ${p.sku} ${p.brandName} ${p.subCategory || ""} ${p.summary} ${lp.summary} ${p.description} ${lp.description} ${catObj?.nameUk || ""} ${catObj?.nameRu || ""} ${catObj?.nameEn || ""} ${getCatDisplayName(catObj, getLang(ctx))}`.toLowerCase();
      return hay.includes(q);
    });

    const activeCat = selectedCatId ? getCategory(selectedCatId) : null;
    const activeBrand = selectedBrandId ? getBrand(selectedBrandId) : null;
    const isAdmin = Boolean(ctx && ctx.state && ctx.state.isAdminUnlocked);
    const lang = getLang(ctx);
    const jokes = TECH_JOKES_I18N[lang] || TECH_JOKES_I18N.uk;
    const updatedShort = catalog.updatedAt ? new Date(catalog.updatedAt).toLocaleString(lang === "en" ? "en-US" : (lang === "de" ? "de-DE" : (lang === "ru" ? "ru-RU" : "uk-UA")), { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" }) : "";

    container.innerHTML = `
      <div class="cabinet-card" style="margin-bottom:14px;background:linear-gradient(135deg, rgba(255,87,34,0.12) 0%, rgba(0,137,123,0.12) 100%);border-color:rgba(255,87,34,0.35);">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;">
          <div style="display:flex;align-items:center;gap:14px;flex:1;min-width:220px;">
            <img src="assets/yatech-logo.png?v=sharp1" alt="YaTech" style="width:84px;height:84px;object-fit:contain;flex-shrink:0;image-rendering:-webkit-optimize-contrast;filter:drop-shadow(0 2px 6px rgba(15,23,42,0.28));" />
            <div>
              <div style="display:inline-flex;align-items:center;gap:6px;background:#FF5722;color:#fff;font-size:0.75em;font-weight:800;padding:3px 10px;border-radius:99px;margin-bottom:6px;">${tr(lang, "YaTech • КАТАЛОГ ТЕХНІКИ", "YaTech • TECHNIK-KATALOG", "YaTech • TECH CATALOG", "YaTech • КАТАЛОГ ТЕХНИКИ")}</div>
              <h2 style="margin:0 0 4px;">${tr(lang, "YaTech — каталог і бренди", "YaTech — Katalog & Marken", "YaTech — Catalog & Brands", "YaTech — каталог и бренды")}</h2>
              <p style="margin:0;color:var(--text-muted);font-size:0.93em;">${esc(jokes[jokeIdx % jokes.length])}</p>
            </div>
          </div>
          <span class="deal-count-pill">${publicProds.length} ${tr(lang, "товарів", "Artikel", "items", "товаров")} • ${visibleCats.length} ${tr(lang, "категорій", "Kategorien", "categories", "категорий")} • ${visibleBrands.length} ${tr(lang, "брендів", "Marken", "brands", "брендов")}</span>
        </div>
        <div class="btn-row" style="flex-wrap:wrap;gap:8px;margin-top:12px;">
          <button class="secondary-btn focusable" id="ytNextJokeBtn" type="button">${tr(lang, "Ще жарт", "Nächster Witz", "Next joke", "Ещё шутка")}</button>
          <button class="secondary-btn focusable" id="ytSyncBtn" type="button">${tr(lang, "Оновити", "Aktualisieren", "Refresh", "Обновить")}</button>
          ${isAdmin ? `<button class="primary-btn focusable" id="ytOpenAdminBtn" type="button">${tr(lang, "Керувати YaTech", "YaTech verwalten", "Manage YaTech", "Управлять YaTech")}</button>` : ""}
        </div>
        ${(lastSyncNote || updatedShort) ? `<div style="margin-top:8px;font-size:0.82em;color:var(--text-muted);">${esc(lastSyncNote || (tr(lang, "Автооновлення: ", "Aktualisiert: ", "Updated: ", "Автообновление: ") + updatedShort))}</div>` : ""}
      </div>

      <div class="search-box" style="margin-bottom:10px;">
        <span class="search-icon" aria-hidden="true">
          <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M15.5 14h-.79l-.28-.27A6.471 6.471 0 0016 9.5 6.5 6.5 0 109.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/></svg>
        </span>
        <input type="search" id="ytSearchInput" class="focusable" value="${esc(searchQuery)}" placeholder="${esc(tr(lang, "Пошук техніки, моделі, SKU, підкатегорії або бренду...", "Suche nach Modell, SKU oder Marke...", "Search gear, model, SKU, or brand...", "Поиск техники, модели, SKU или бренда..."))}" autocomplete="off" />
        ${searchQuery ? `<button class="clear-search-btn focusable" id="ytClearSearchBtn" type="button" aria-label="${esc(tr(lang, "Очистити", "Leeren", "Clear", "Очистить"))}">×</button>` : ""}
      </div>

      <div class="category-chips" style="margin-bottom:10px;">
        <button class="cat-chip focusable ${viewMode === "all" && !selectedCatId && !selectedBrandId && conditionFilter === "ALL" ? "is-active" : ""}" data-yt-mode="all" type="button">${tr(lang, "Усі", "Alle", "All", "Все")} (${publicProds.length})</button>
        <button class="cat-chip focusable ${selectedCatId === "special" && viewMode === "all" ? "is-active" : ""}" data-yt-special="1" type="button" style="${selectedCatId === "special" ? "background:#1FB3CD;color:#fff;border-color:#1FB3CD;" : "border-color:#1FB3CD66;"}">🎁 ${tr(lang, "Спецпропозиції", "Sonderangebote", "Special Offers", "Спецпредложения")} (${specialPublicCount})</button>
        <button class="cat-chip focusable ${viewMode === "categories" ? "is-active" : ""}" data-yt-mode="categories" type="button">${tr(lang, "Категорії", "Kategorien", "Categories", "Категории")} (${visibleCats.length})</button>
        <button class="cat-chip focusable ${viewMode === "brands" ? "is-active" : ""}" data-yt-mode="brands" type="button">${tr(lang, "Бренди", "Marken", "Brands", "Бренды")} (${visibleBrands.length})</button>
        <button class="cat-chip focusable ${viewMode === "instock" ? "is-active" : ""}" data-yt-mode="instock" type="button">${tr(lang, "В наявності", "Auf Lager", "In stock", "В наличии")}</button>
        <button class="cat-chip focusable ${conditionFilter === "NEW" ? "is-active" : ""}" data-yt-cond="NEW" type="button">${tr(lang, "Нові", "Neu", "New", "Новые")} (${newPublicCount})</button>
        ${usedPublicCount > 0 ? `<button class="cat-chip focusable ${conditionFilter === "USED" ? "is-active" : ""}" data-yt-cond="USED" type="button">${tr(lang, "Б/У", "Gebraucht", "Used", "Б/У")} (${usedPublicCount})</button>` : ""}
        <button class="cat-chip focusable ${conditionFilter === "DISCOUNTED" ? "is-active" : ""}" data-yt-cond="DISCOUNTED" type="button">${tr(lang, "Уцінка", "Reduziert", "Discounted", "Уценка")} (${discountedPublicCount})</button>
      </div>

      ${subCatsForActive.length > 1 ? `
        <div class="category-chips" style="margin-bottom:10px;">
          <button class="cat-chip focusable ${!selectedSubCat ? "is-active" : ""}" data-yt-subcat="" type="button">${tr(lang, "Усі підрозділи", "Alle Unterkategorien", "All subcategories", "Все подкатегории")}</button>
          ${subCatsForActive.map((sc) => `<button class="cat-chip focusable ${selectedSubCat === sc ? "is-active" : ""}" data-yt-subcat="${esc(sc)}" type="button">${esc(sc)}</button>`).join("")}
        </div>
      ` : ""}

      ${(activeCat || activeBrand || selectedSubCat || conditionFilter !== "ALL") ? `
        <div class="btn-row" style="flex-wrap:wrap;gap:8px;margin-bottom:12px;align-items:center;">
          ${activeCat ? `<span class="deal-count-pill">${esc(getCatDisplayName(activeCat, lang))}</span>` : ""}
          ${selectedSubCat ? `<span class="deal-count-pill">${esc(selectedSubCat)}</span>` : ""}
          ${activeBrand ? `<span class="deal-count-pill">${esc(activeBrand.name)}</span>` : ""}
          ${activeBrand ? `<button class="secondary-btn focusable" id="ytBrandRefBtn" type="button">${tr(lang, "Реф-посилання на бренд %", "Marken-Ref-Link %", "Brand ref link %", "Реф-ссылка на бренд %")}</button>` : ""}
          ${conditionFilter !== "ALL" ? `<span class="deal-count-pill">${esc(getCondLabel(CONDITION_META[conditionFilter] || CONDITION_META.NEW, lang))}</span>` : ""}
          <button class="secondary-btn focusable" id="ytResetFilterBtn" type="button">× ${tr(lang, "Скинути фільтри", "Filter zurücksetzen", "Reset filters", "Сбросить фильтры")}</button>
        </div>
      ` : ""}

      <div id="ytMainArea"></div>
    `;

    const mainArea = container.querySelector("#ytMainArea");
    if (viewMode === "categories" && !selectedCatId) {
      const grid = document.createElement("div");
      grid.className = "deals-grid";
      visibleCats.forEach((c) => {
        const count = publicProds.filter((p) => matchesCategory(p, c.id)).length;
        const imgUrl = resolveCategoryImage(c.id);
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "cabinet-card focusable";
        btn.style.cssText = "text-align:left;cursor:pointer;padding:0;overflow:hidden;border:1px solid var(--outline,rgba(0,0,0,0.1));";
        btn.innerHTML = `
          <div style="position:relative;height:120px;overflow:hidden;background:#111827;">
            <img src="${esc(imgUrl)}" alt="${esc(getCatDisplayName(c, lang))}" loading="lazy" style="width:100%;height:120px;object-fit:cover;display:block;" />
            <span style="position:absolute;top:8px;right:8px;background:rgba(0,0,0,0.68);color:#fff;padding:3px 9px;border-radius:99px;font-size:0.78em;font-weight:700;">${count} ${tr(lang, "поз.", "Art.", "items", "поз.")}</span>
          </div>
          <div style="padding:12px 14px;">
            <strong style="display:block;font-size:1.03em;margin-bottom:4px;">${esc(getCatDisplayName(c, lang))}</strong>
            <span style="font-size:0.86em;color:var(--text-muted);">${esc(getCatTagline(c, lang))}</span>
          </div>
        `;
        btn.addEventListener("click", () => {
          selectedCatId = c.id;
          selectedSubCat = "";
          selectedBrandId = "";
          visibleLimit = PAGE_STEP;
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
          <div style="font-size:0.83em;color:var(--text-muted);">${esc(getBrandNote(b, lang))}</div>
        `;
        btn.addEventListener("click", () => {
          selectedBrandId = b.id;
          selectedCatId = "";
          selectedSubCat = "";
          visibleLimit = PAGE_STEP;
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
            <p style="margin:0 0 6px;"><strong>${tr(lang, "Нічого не знайдено", "Nichts gefunden", "Nothing found", "Ничего не найдено")}</strong></p>
            <p style="margin:0 0 12px;color:var(--text-muted);font-size:0.9em;">${tr(lang, "Єнот усе перерив, але за таким фільтром порожньо. Спробуйте скинути фільтри або змінити запит.", "Keine Treffer für diesen Filter. Filter zurücksetzen oder Suche ändern.", "No matches for this filter. Try resetting filters or changing your query.", "Енот всё проверил, но по этому фильтру пусто. Попробуйте сбросить фильтры.")}</p>
            <button class="secondary-btn focusable" id="ytEmptyResetBtn" type="button">${tr(lang, "Показати весь каталог", "Ganzen Katalog zeigen", "Show full catalog", "Показать весь каталог")}</button>
          </div>
        `;
        mainArea.querySelector("#ytEmptyResetBtn")?.addEventListener("click", () => {
          searchQuery = "";
          selectedCatId = "";
          selectedSubCat = "";
          selectedBrandId = "";
          conditionFilter = "ALL";
          visibleLimit = PAGE_STEP;
          viewMode = "all";
          renderStorefront(container, ctx);
        });
      } else {
        const grid = document.createElement("div");
        grid.className = "deals-grid";
        filtered.slice(0, visibleLimit).forEach((p) => grid.appendChild(createProductCard(p, ctx)));
        mainArea.appendChild(grid);
        if (filtered.length > visibleLimit) {
          const moreWrap = document.createElement("div");
          moreWrap.style.cssText = "text-align:center;margin-top:14px;";
          moreWrap.innerHTML = `<button class="secondary-btn focusable" id="ytLoadMoreBtn" type="button">${tr(lang, "Показати ще", "Mehr anzeigen", "Show more", "Показать ещё")} (${filtered.length - visibleLimit})</button>`;
          mainArea.appendChild(moreWrap);
          moreWrap.querySelector("#ytLoadMoreBtn")?.addEventListener("click", () => {
            visibleLimit += PAGE_STEP;
            renderStorefront(container, ctx);
          });
        }
      }
    }

    container.querySelector("#ytNextJokeBtn")?.addEventListener("click", () => {
      jokeIdx = (jokeIdx + 1) % jokes.length;
      renderStorefront(container, ctx);
    });
    container.querySelector("#ytSyncBtn")?.addEventListener("click", () => {
      syncCatalog(true, (_, msg) => {
        if (ctx && ctx.showToast) ctx.showToast(msg);
        renderStorefront(container, ctx);
      }, lang);
    });
    container.querySelector("#ytOpenAdminBtn")?.addEventListener("click", () => {
      if (window.YaHalyavaAdmin && typeof window.YaHalyavaAdmin.openTab === "function") {
        ctx.state.nav = "admin";
        window.YaHalyavaAdmin.openTab("yatech");
      }
    });
    container.querySelector("#ytSearchInput")?.addEventListener("input", (e) => {
      searchQuery = e.target.value;
      visibleLimit = PAGE_STEP;
      renderStorefront(container, ctx);
      const inp = container.querySelector("#ytSearchInput");
      if (inp) { inp.focus(); inp.setSelectionRange(searchQuery.length, searchQuery.length); }
    });
    container.querySelector("#ytClearSearchBtn")?.addEventListener("click", () => {
      searchQuery = "";
      visibleLimit = PAGE_STEP;
      renderStorefront(container, ctx);
    });
    container.querySelector("#ytResetFilterBtn")?.addEventListener("click", () => {
      selectedCatId = "";
      selectedSubCat = "";
      selectedBrandId = "";
      conditionFilter = "ALL";
      visibleLimit = PAGE_STEP;
      renderStorefront(container, ctx);
    });
    container.querySelector("#ytBrandRefBtn")?.addEventListener("click", async () => {
      const gh = window.YaHalyavaGrowth;
      if (!gh || !activeBrand) return;
      const partner = await gh.loadOrEnrollPartner();
      if (!partner || !partner.refCode) {
        if (typeof gh.openPartnerWalletModal === "function") gh.openPartnerWalletModal();
        return;
      }
      const refUrl = gh.buildPartnerLink("YATECH_BRAND", activeBrand.id || activeBrand.name, partner.refCode);
      try { navigator.clipboard.writeText(refUrl); } catch (_) {}
      if (ctx && ctx.showToast) ctx.showToast(tr(lang, `Реф-посилання на ${activeBrand.name} скопійовано (${partner.refCode})`, `Ref-Link für ${activeBrand.name} kopiert`, `Ref link for ${activeBrand.name} copied`, `Реф-ссылка на ${activeBrand.name} скопирована`));
    });
    container.querySelectorAll("[data-yt-special]").forEach((btn) => {
      btn.addEventListener("click", () => {
        if (selectedCatId === "special") {
          selectedCatId = "";
        } else {
          selectedCatId = "special";
          selectedSubCat = "";
          selectedBrandId = "";
          conditionFilter = "ALL";
        }
        viewMode = "all";
        visibleLimit = PAGE_STEP;
        renderStorefront(container, ctx);
      });
    });
    container.querySelectorAll("[data-yt-cond]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const nextCond = btn.dataset.ytCond || "ALL";
        conditionFilter = conditionFilter === nextCond ? "ALL" : nextCond;
        viewMode = "all";
        visibleLimit = PAGE_STEP;
        renderStorefront(container, ctx);
      });
    });
    container.querySelectorAll("[data-yt-subcat]").forEach((btn) => {
      btn.addEventListener("click", () => {
        selectedSubCat = btn.dataset.ytSubcat || "";
        visibleLimit = PAGE_STEP;
        renderStorefront(container, ctx);
      });
    });
    container.querySelectorAll("[data-yt-mode]").forEach((btn) => {
      btn.addEventListener("click", () => {
        viewMode = btn.dataset.ytMode;
        visibleLimit = PAGE_STEP;
        if (viewMode === "all") { selectedCatId = ""; selectedSubCat = ""; selectedBrandId = ""; conditionFilter = "ALL"; }
        if (viewMode === "categories") { selectedCatId = ""; selectedSubCat = ""; selectedBrandId = ""; }
        if (viewMode === "brands") { selectedBrandId = ""; selectedCatId = ""; selectedSubCat = ""; }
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
      condition: "NEW",
      summary: "",
      description: "",
      imageUrl: "",
      videoUrl: "",
      hasLocalVideo: false,
      origin: "MANUAL",
      isPublished: true,
      isLinkApproved: true,
      isFeatured: false,
      isSpecial: false
    };

    let pickedImageDataUrl = "";
    let pickedVideoBlob = null;
    let clearLocalVideo = false;
    let previewObjectUrl = "";

    const catOpts = (catalog.categories || []).map((c) =>
      `<option value="${esc(c.id)}" ${p.categoryId === c.id ? "selected" : ""}>${esc(getCatDisplayName(c, getLang(ctx)))}</option>`
    ).join("");
    const brandOpts = (catalog.brands || []).map((b) =>
      `<option value="${esc(b.id)}" ${p.brandId === b.id ? "selected" : ""}>${esc(b.name)}</option>`
    ).join("") + `<option value="__NEW__">+ Інший бренд (вписати нижче)</option>`;

    openModal(isNew ? "Новий товар YaTech" : "Редагувати товар YaTech", `
      <form id="ytProdForm" style="display:flex;flex-direction:column;gap:12px;">
        <div class="yt-editor-toolbar">
          <span class="yt-editor-hint">Поля на всю ширину • Потягніть нижній правий кут опису для збільшення</span>
          <div class="btn-row" style="gap:8px;flex-wrap:wrap;">
            <button class="secondary-btn focusable" id="ytTogglePreviewBtn" type="button">Перевірити вигляд</button>
            <button class="secondary-btn focusable" id="ytToggleExpandBtn" type="button">Розгорнути на весь екран</button>
          </div>
        </div>

        <div id="ytInlinePreviewBox" class="yt-inline-preview" hidden></div>

        <label class="field-lbl">Назва товару *
          <input class="form-input" name="title" id="ytTitleInput" required value="${esc(p.title)}" placeholder="Наприклад: Камера 4 МП IP" />
        </label>

        <div class="yt-form-grid-2">
          <label class="field-lbl">Категорія
            <select class="form-input" name="categoryId" id="ytCatSelect">${catOpts}</select>
          </label>
          <label class="field-lbl">Підкатегорія (необов'язково)
            <input class="form-input" name="subCategory" id="ytSubCatInput" value="${esc(p.subCategory || "")}" placeholder="Наприклад: Камери, Інвертори, Термінали" />
          </label>
        </div>

        <div class="yt-form-grid-2">
          <label class="field-lbl">Бренд зі списку
            <select class="form-input" name="brandId" id="ytBrandSelect">${brandOpts}</select>
          </label>
          <label class="field-lbl">Або впишіть інший бренд (додасться)
            <input class="form-input" name="customBrand" id="ytCustomBrand" placeholder="Наприклад: Anker, Ubiquiti, Bosch..." />
          </label>
        </div>

        <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(140px,1fr));gap:10px;">
          <label class="field-lbl">Базова ціна (грн)
            <input class="form-input" name="priceUah" id="ytPriceInput" type="number" min="0" value="${p.priceUah || ""}" placeholder="По запиту" />
          </label>
          <label class="field-lbl">Артикул (SKU)
            <input class="form-input" name="sku" id="ytSkuInput" value="${esc(p.sku || "")}" placeholder="Наприклад: ECO-DELTA2-1K" />
          </label>
          <label class="field-lbl">Наявність
            <select class="form-input" name="availability" id="ytAvailSelect">
              <option value="IN_STOCK" ${p.availability === "IN_STOCK" ? "selected" : ""}>В наявності</option>
              <option value="ON_ORDER" ${p.availability === "ON_ORDER" ? "selected" : ""}>Під замовлення</option>
              <option value="ASK" ${p.availability === "ASK" ? "selected" : ""}>Уточнюйте</option>
              <option value="OUT_OF_STOCK" ${p.availability === "OUT_OF_STOCK" ? "selected" : ""}>Немає</option>
            </select>
          </label>
          <label class="field-lbl">Стан товару
            <select class="form-input" name="condition" id="ytConditionSelect">
              <option value="NEW" ${normalizeCondition(p.condition) === "NEW" ? "selected" : ""}>Новий</option>
              <option value="USED" ${normalizeCondition(p.condition) === "USED" ? "selected" : ""}>Б/У</option>
              <option value="DISCOUNTED" ${normalizeCondition(p.condition) === "DISCOUNTED" ? "selected" : ""}>Уцінка</option>
            </select>
          </label>
        </div>

        <div class="yt-media-box">
          <div style="font-weight:700;font-size:0.92em;">Фото або відео товару (з ПК / смартфона)</div>
          <div class="yt-media-grid">
            <div>
              <img id="ytImgPreview" src="${esc(resolveProductImage(p))}" alt="Preview" style="width:100%;height:190px;object-fit:contain;border-radius:10px;display:block;background:#FFFFFF;padding:6px;box-sizing:border-box;" onerror="this.style.display='none';" />
              <video id="ytVidPreview" controls playsinline style="width:100%;max-height:200px;border-radius:10px;display:none;background:#000;margin-top:8px;"></video>
            </div>
            <div style="display:flex;flex-direction:column;gap:8px;">
              <div class="btn-row" style="flex-wrap:wrap;gap:8px;">
                <input type="file" id="ytMediaFileInput" accept="image/*,video/*" hidden />
                <button class="secondary-btn focusable" id="ytPickMediaBtn" type="button">Завантажити фото або відео</button>
                <button class="secondary-btn focusable" id="ytClearMediaBtn" type="button">Очистити медіа</button>
              </div>
              <div id="ytMediaStatus" style="font-size:0.82em;color:var(--text-muted);">
                ${p.hasLocalVideo ? "Прикріплено локальне відео (збережено в браузері)." : "Можна вибрати фото (автостиснення) або відео (до 25 МБ)."}
              </div>
              <label class="field-lbl">Посилання на фото (https://... чи assets/...)
                <input class="form-input" name="imageUrl" id="ytImageUrlInput" value="${esc(p.imageUrl && !p.imageUrl.startsWith("data:") ? p.imageUrl : "")}" placeholder="Залиште порожнім для фото категорії" />
              </label>
              <label class="field-lbl">Посилання на відео (mp4/webm https://...)
                <input class="form-input" name="videoUrl" id="ytVideoUrlInput" value="${esc(p.videoUrl || "")}" placeholder="https://.../video.mp4" />
              </label>
            </div>
          </div>
        </div>

        <label class="field-lbl">
          <span class="field-lbl-row"><span>Короткий опис (під заголовком картки)</span><span class="field-char-count" id="ytSummaryCount">${String(p.summary || "").length} симв.</span></span>
          <textarea class="form-input yt-summary-textarea" name="summary" id="ytSummaryInput" rows="2" placeholder="Коротко: головна перевага та характеристики...">${esc(p.summary || "")}</textarea>
        </label>

        <label class="field-lbl">
          <span class="field-lbl-row"><span>Детальний опис</span><span class="field-char-count" id="ytDescCount">${String(p.description || "").length} симв.</span></span>
          <textarea class="form-input yt-desc-textarea" name="description" id="ytDescInput" rows="5" placeholder="Детальний опис товару, комплектація...">${esc(p.description || "")}</textarea>
        </label>

        <label class="field-lbl">
          <span>Характеристики (по одній на рядок у форматі «Назва: Значення»)</span>
          <textarea class="form-input" name="specsText" id="ytSpecsInput" rows="6" placeholder="Клас захисту: IP66&#10;Живлення: 12В DC&#10;Гарантія: 24 міс.">${esc(specsToTextarea(p.specs))}</textarea>
        </label>

        <div class="yt-flags-row">
          <label class="yt-flag-label"><input type="checkbox" name="isPublished" ${p.isPublished ? "checked" : ""} /> Опубліковано</label>
          <label class="yt-flag-label"><input type="checkbox" name="isLinkApproved" ${p.isLinkApproved ? "checked" : ""} /> Схвалено</label>
          <label class="yt-flag-label"><input type="checkbox" name="isSpecial" ${p.isSpecial ? "checked" : ""} /> Спецціна</label>
          <label class="yt-flag-label"><input type="checkbox" name="isFeatured" ${p.isFeatured ? "checked" : ""} /> ТОП</label>
        </div>

        <div class="yt-editor-footer">
          <span style="font-size:0.8em;color:var(--text-muted);">Не забудьте натиснути «Зберегти» після змін</span>
          <div class="btn-row" style="gap:8px;flex-wrap:wrap;">
            <button class="secondary-btn focusable" id="ytProdCancelBtn" type="button">Скасувати</button>
            <button class="primary-btn focusable" type="submit">Зберегти</button>
          </div>
        </div>
      </form>
    `, "yt-wide-modal");

    const modalEl = document.getElementById("adminModal");
    const brandSelect = document.getElementById("ytBrandSelect");
    const customBrandInp = document.getElementById("ytCustomBrand");
    const fileInput = document.getElementById("ytMediaFileInput");
    const statusEl = document.getElementById("ytMediaStatus");
    const imgPrev = document.getElementById("ytImgPreview");
    const vidPrev = document.getElementById("ytVidPreview");
    const summaryInput = document.getElementById("ytSummaryInput");
    const descInput = document.getElementById("ytDescInput");
    const summaryCount = document.getElementById("ytSummaryCount");
    const descCount = document.getElementById("ytDescCount");
    const expandBtn = document.getElementById("ytToggleExpandBtn");
    const previewBtn = document.getElementById("ytTogglePreviewBtn");
    const previewBox = document.getElementById("ytInlinePreviewBox");

    summaryInput?.addEventListener("input", () => {
      if (summaryCount) summaryCount.textContent = summaryInput.value.length + " симв.";
    });
    descInput?.addEventListener("input", () => {
      if (descCount) descCount.textContent = descInput.value.length + " симв.";
    });

    expandBtn?.addEventListener("click", () => {
      if (!modalEl) return;
      const expanded = modalEl.classList.toggle("yt-expanded-modal");
      expandBtn.textContent = expanded ? "Звичайний розмір" : "Розгорнути на весь екран";
    });

    const renderInlinePreview = () => {
      if (!previewBox) return;
      const title = scrubSupplier(document.getElementById("ytTitleInput")?.value || "Без назви");
      const catId = document.getElementById("ytCatSelect")?.value || p.categoryId;
      const catObj = getCategory(catId);
      const customBrand = scrubSupplier(customBrandInp?.value || "");
      const brandSelObj = brandSelect && brandSelect.value !== "__NEW__" ? getBrand(brandSelect.value) : null;
      const brandName = customBrand || (brandSelObj ? brandSelObj.name : p.brandName || "YaTech");
      const priceVal = Number(document.getElementById("ytPriceInput")?.value || 0);
      const skuVal = scrubSupplier(document.getElementById("ytSkuInput")?.value || "");
      const availKey = document.getElementById("ytAvailSelect")?.value || "ASK";
      const av = AVAIL_META[availKey] || AVAIL_META.ASK;
      const condKey = normalizeCondition(document.getElementById("ytConditionSelect")?.value);
      const condMeta = CONDITION_META[condKey];
      const sumVal = scrubSupplier(summaryInput?.value || "");
      const descVal = scrubSupplier(descInput?.value || "");
      const imgInput = String(document.getElementById("ytImageUrlInput")?.value || "").trim();
      const previewImg = pickedImageDataUrl || (imgInput && !/viatec/i.test(imgInput) ? imgInput : resolveProductImage(Object.assign({}, p, { categoryId: catId })));

      previewBox.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
          <strong style="font-size:0.9em;color:var(--coral);">Попередній перегляд (ще не збережено)</strong>
          <button class="secondary-btn focusable" id="ytCloseInlinePreview" type="button" style="padding:4px 10px;font-size:0.82em;">Сховати</button>
        </div>
        <div style="display:flex;gap:14px;flex-wrap:wrap;align-items:flex-start;">
          <img src="${esc(previewImg)}" alt="${esc(title)}" style="width:180px;height:130px;object-fit:cover;border-radius:12px;background:#e5e7eb;" onerror="this.onerror=null;this.src='${esc(resolveCategoryImage(catId))}';" />
          <div style="flex:1 1 240px;min-width:0;">
            <div style="font-size:0.82em;font-weight:700;color:var(--coral);">${esc(brandName)} • ${esc(catObj ? catObj.nameUk : "YaTech")}</div>
            <h3 style="margin:4px 0;">${esc(title)}</h3>
            <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;margin-bottom:6px;">
              <strong style="font-size:1.15em;">${esc(formatPrice(priceVal > 0 ? Math.round(priceVal) : null))}</strong>
              <span style="font-size:0.78em;font-weight:800;padding:2px 8px;border-radius:99px;background:${condMeta.bg};color:${condMeta.color};">${esc(condMeta.label)}</span>
              <span style="font-size:0.78em;font-weight:700;padding:2px 8px;border-radius:99px;background:${av.color}1F;color:${av.color};">${esc(av.label)}</span>
              ${skuVal ? `<span style="font-size:0.78em;color:var(--text-muted);">SKU: ${esc(skuVal)}</span>` : ""}
            </div>
            ${sumVal ? `<p style="margin:0 0 6px;font-weight:600;white-space:pre-line;">${esc(sumVal)}</p>` : ""}
            ${descVal ? `<p style="margin:0;color:var(--text-muted);line-height:1.45;white-space:pre-line;">${esc(descVal)}</p>` : `<p style="margin:0;color:var(--text-muted);font-style:italic;">Детальний опис поки порожній.</p>`}
          </div>
        </div>
      `;
      document.getElementById("ytCloseInlinePreview")?.addEventListener("click", () => {
        previewBox.hidden = true;
        if (previewBtn) previewBtn.textContent = "Перевірити вигляд";
      });
    };

    previewBtn?.addEventListener("click", () => {
      if (!previewBox) return;
      const show = previewBox.hidden;
      if (show) {
        renderInlinePreview();
        previewBox.hidden = false;
        previewBtn.textContent = "Сховати перегляд";
        previewBox.scrollIntoView({ behavior: "smooth", block: "nearest" });
      } else {
        previewBox.hidden = true;
        previewBtn.textContent = "Перевірити вигляд";
      }
    });

    brandSelect?.addEventListener("change", () => {
      if (brandSelect.value === "__NEW__" && customBrandInp) customBrandInp.focus();
    });

    document.getElementById("ytPickMediaBtn")?.addEventListener("click", () => {
      if (fileInput) fileInput.click();
    });

    document.getElementById("ytClearMediaBtn")?.addEventListener("click", () => {
      pickedImageDataUrl = "";
      pickedVideoBlob = null;
      clearLocalVideo = true;
      const imgInp = document.getElementById("ytImageUrlInput");
      const vidInp = document.getElementById("ytVideoUrlInput");
      if (imgInp) imgInp.value = "";
      if (vidInp) vidInp.value = "";
      if (vidPrev) { vidPrev.pause(); vidPrev.src = ""; vidPrev.style.display = "none"; }
      if (imgPrev) { imgPrev.src = resolveCategoryImage(p.categoryId); imgPrev.style.display = "block"; }
      if (statusEl) statusEl.textContent = "Медіа очищено — буде використано стандартне фото категорії.";
    });

    fileInput?.addEventListener("change", async (e) => {
      const file = e.target.files && e.target.files[0];
      if (!file) return;
      if (file.type && file.type.startsWith("image/")) {
        try {
          if (statusEl) statusEl.textContent = "Стискаємо фото для швидкого завантаження...";
          const dataUrl = await compressImageFile(file);
          pickedImageDataUrl = dataUrl;
          if (imgPrev) { imgPrev.src = dataUrl; imgPrev.style.display = "block"; }
          if (statusEl) statusEl.textContent = "Фото готово: " + file.name;
        } catch (err) {
          if (statusEl) statusEl.textContent = "Помилка фото: " + (err.message || "невідомо");
        }
      } else if (file.type && file.type.startsWith("video/")) {
        if (file.size > MAX_VIDEO_BYTES) {
          if (statusEl) statusEl.textContent = "Відео завелике (макс. 25 МБ). Стисніть файл або вкажіть посилання https://...";
          return;
        }
        pickedVideoBlob = file;
        clearLocalVideo = false;
        if (previewObjectUrl) { try { URL.revokeObjectURL(previewObjectUrl); } catch (_) {} }
        previewObjectUrl = URL.createObjectURL(file);
        if (vidPrev) { vidPrev.src = previewObjectUrl; vidPrev.style.display = "block"; }
        if (statusEl) statusEl.textContent = "Відео готово: " + file.name + " (" + Math.round(file.size / 1024 / 1024 * 10) / 10 + " МБ)";
      } else {
        if (statusEl) statusEl.textContent = "Будь ласка, оберіть фото або відео.";
      }
    });

    document.getElementById("ytProdCancelBtn")?.addEventListener("click", closeModal);
    document.getElementById("ytProdForm")?.addEventListener("submit", async (e) => {
      e.preventDefault();
      const fd = new FormData(e.target);
      const title = scrubSupplier(fd.get("title"));
      if (!title) return;
      const catId = String(fd.get("categoryId") || "video");
      const customBrandName = scrubSupplier(fd.get("customBrand") || "");
      let brandId = String(fd.get("brandId") || "partner");
      let brandObj = null;

      if (customBrandName) {
        brandObj = ensureBrand(customBrandName, catId);
        brandId = brandObj ? brandObj.id : brandId;
      } else if (brandId === "__NEW__") {
        brandObj = ensureBrand("YaTech", catId);
        brandId = brandObj ? brandObj.id : "partner";
      } else {
        brandObj = getBrand(brandId);
      }

      const rawPrice = Number(fd.get("priceUah"));
      const rawImgInput = String(fd.get("imageUrl") || "").trim();
      const rawVidInput = String(fd.get("videoUrl") || "").trim();

      let finalImageUrl = p.imageUrl || "";
      if (pickedImageDataUrl) {
        finalImageUrl = pickedImageDataUrl;
      } else if (rawImgInput && !/viatec/i.test(rawImgInput) && (/^https?:\/\//i.test(rawImgInput) || rawImgInput.startsWith("assets/"))) {
        finalImageUrl = rawImgInput;
      } else if (!finalImageUrl || clearLocalVideo) {
        finalImageUrl = resolveCategoryImage(catId);
      }

      let hasLocalVideo = Boolean(p.hasLocalVideo);
      if (pickedVideoBlob) {
        try {
          await saveVideoBlob("vid_" + p.id, pickedVideoBlob);
          hasLocalVideo = true;
        } catch (_) {
          hasLocalVideo = false;
          if (ctx.showToast) ctx.showToast("Не вдалося зберегти відео в пам'ять браузера.");
        }
      } else if (clearLocalVideo) {
        await deleteVideoBlob("vid_" + p.id);
        hasLocalVideo = false;
      }

      const saved = {
        id: p.id,
        sku: scrubSupplier(fd.get("sku")),
        title,
        categoryId: catId,
        subCategory: scrubSupplier(fd.get("subCategory") || ""),
        brandId,
        brandName: brandObj ? brandObj.name : "YaTech",
        priceUah: Number.isFinite(rawPrice) && rawPrice > 0 ? Math.round(rawPrice) : null,
        currency: "UAH",
        availability: String(fd.get("availability") || "ASK"),
        condition: normalizeCondition(fd.get("condition")),
        summary: scrubSupplier(fd.get("summary")),
        description: scrubSupplier(fd.get("description")),
        specs: parseSpecsTextarea(fd.get("specsText") || ""),
        imageUrl: finalImageUrl,
        videoUrl: /^https?:\/\//i.test(rawVidInput) && !/viatec/i.test(rawVidInput) ? rawVidInput : "",
        hasLocalVideo,
        origin: isNew ? "MANUAL" : p.origin,
        isEditedByAdmin: true,
        isPublished: fd.get("isPublished") === "on",
        isLinkApproved: fd.get("isLinkApproved") === "on",
        isSpecial: fd.get("isSpecial") === "on" || catId === "special",
        isFeatured: fd.get("isFeatured") === "on"
      };
      const idx = catalog.products.findIndex((x) => x.id === saved.id);
      if (idx >= 0) catalog.products[idx] = saved;
      else catalog.products.unshift(saved);
      persistCatalog();
      closeModal();
      if (ctx.showToast) ctx.showToast(customBrandName ? `Товар і бренд «${customBrandName}» збережено!` : "Товар YaTech збережено!");
      if (typeof onSaved === "function") onSaved();
    });
  }

  function openSimpleEditor(kind, existing, ctx, onSaved) {
    if (!ctx || !ctx.state || !ctx.state.isAdminUnlocked) return;
    const isCat = kind === "category";
    const isNew = !existing;
    const item = existing || (isCat
      ? { id: "cat_" + Date.now(), nameUk: "", emoji: "", taglineUk: "", sortOrder: catalog.categories.length + 1, visible: true }
      : { id: "br_" + Date.now(), name: "", noteUk: "", categories: [], visible: true });

    openModal(
      isCat ? (isNew ? "Нова категорія YaTech" : "Редагувати категорію") : (isNew ? "Новий бренд YaTech" : "Редагувати бренд"),
      `
      <form id="ytSimpleForm" style="display:flex;flex-direction:column;gap:10px;">
        <label class="field-lbl">${isCat ? "Назва категорії *" : "Назва бренду *"}
          <input class="form-input" name="name" required value="${esc(isCat ? item.nameUk : item.name)}" />
        </label>
        <label class="field-lbl">Короткий опис
          <input class="form-input" name="note" value="${esc(isCat ? (item.taglineUk || "") : (item.noteUk || ""))}" />
        </label>
        <label style="display:inline-flex;align-items:center;gap:6px;"><input type="checkbox" name="visible" ${item.visible !== false ? "checked" : ""} /> Відображати на вітрині</label>
        <div class="btn-row" style="justify-content:flex-end;gap:8px;margin-top:6px;">
          <button class="secondary-btn focusable" id="ytSimpleCancel" type="button">Скасувати</button>
          <button class="primary-btn focusable" type="submit">Зберегти</button>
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
    const newCondCount = catalog.products.filter((p) => normalizeCondition(p.condition) === "NEW").length;
    const usedCondCount = catalog.products.filter((p) => normalizeCondition(p.condition) === "USED").length;
    const discountedCondCount = catalog.products.filter((p) => normalizeCondition(p.condition) === "DISCOUNTED").length;
    const hiddenCount = catalog.products.filter((p) => !p.isPublished).length;
    const autoCount = catalog.products.filter((p) => p.origin === "AUTO").length;
    const manualCount = catalog.products.filter((p) => p.origin === "MANUAL").length;
    const editedCount = catalog.products.filter((p) => Boolean(p.isEditedByAdmin)).length;
    const updatedShort = catalog.updatedAt ? new Date(catalog.updatedAt).toLocaleString("uk-UA", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" }) : "";

    const q = adminSearch.trim().toLowerCase();
    const list = catalog.products.filter((p) => {
      if (adminCatFilter && !matchesCategory(p, adminCatFilter)) return false;
      if (adminProdFilter === "REVIEW" && p.isPublished && p.isLinkApproved) return false;
      if (adminProdFilter === "IN_STOCK" && p.availability !== "IN_STOCK") return false;
      if (adminProdFilter === "NEW" && normalizeCondition(p.condition) !== "NEW") return false;
      if (adminProdFilter === "USED" && normalizeCondition(p.condition) !== "USED") return false;
      if (adminProdFilter === "DISCOUNTED" && normalizeCondition(p.condition) !== "DISCOUNTED") return false;
      if (adminProdFilter === "AUTO" && p.origin !== "AUTO") return false;
      if (adminProdFilter === "MANUAL" && p.origin !== "MANUAL") return false;
      if (adminProdFilter === "EDITED" && !p.isEditedByAdmin) return false;
      if (adminProdFilter === "HIDDEN" && p.isPublished) return false;
      if (!q) return true;
      return `${p.title} ${p.sku} ${p.brandName} ${p.subCategory || ""}`.toLowerCase().includes(q);
    });

    panel.innerHTML = `
      <div class="cabinet-card" style="margin-bottom:12px;">
        <h3 style="margin:0 0 8px;">Керування вітриною YaTech</h3>
        <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(120px,1fr));gap:8px;margin-bottom:12px;">
          <div class="stat-pill"><strong>${total}</strong><small>Товарів</small></div>
          <div class="stat-pill"><strong>${autoCount}</strong><small>Автозбір</small></div>
          <div class="stat-pill"><strong>${catalog.brands.length}</strong><small>Брендів</small></div>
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
            <input type="checkbox" id="ytSetDraftAuto" ${settings.draftUntilApproved === true ? "checked" : ""} /> Автозбір у чернетку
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
          <button class="primary-btn focusable" id="ytSaveSettingsBtn" type="button">Зберегти налаштування</button>
          <button class="secondary-btn focusable" id="ytAdminSyncBtn" type="button">Оновити каталог зараз</button>
          <button class="secondary-btn focusable" id="ytApproveAllBtn" type="button">✓ Схвалити всі товари</button>
        </div>
        ${(lastSyncNote || updatedShort) ? `<div style="margin-top:8px;font-size:0.82em;color:var(--text-muted);">${esc(lastSyncNote || ("Останнє оновлення: " + updatedShort + " • режим: " + (catalog.syncMode || "SYNCED")))}</div>` : ""}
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
      const catFilterOpts = `<option value="">Усі категорії (${catalog.categories.length})</option>` +
        (catalog.categories || []).map((c) => `<option value="${esc(c.id)}" ${adminCatFilter === c.id ? "selected" : ""}>${esc(c.nameUk)}</option>`).join("");
      sub.innerHTML = `
        <div style="display:flex;flex-wrap:wrap;gap:8px;margin-bottom:10px;align-items:center;">
          <button class="primary-btn focusable" id="ytAddProdBtn" type="button">+ Додати товар</button>
          <select class="form-input" id="ytAdminCatFilter" style="flex:0 1 220px;min-width:170px;">${catFilterOpts}</select>
          <input class="form-input" id="ytAdminSearch" value="${esc(adminSearch)}" placeholder="Пошук за назвою, SKU, брендом, підрозділом..." style="flex:1 1 240px;min-width:200px;" />
        </div>
        <div class="category-chips" style="margin-bottom:10px;">
          <button class="cat-chip focusable ${adminProdFilter === "ALL" ? "is-active" : ""}" data-yt-pf="ALL" type="button">Усі (${total})</button>
          <button class="cat-chip focusable ${adminProdFilter === "REVIEW" ? "is-active" : ""}" data-yt-pf="REVIEW" type="button">На перевірці (${reviewCount})</button>
          <button class="cat-chip focusable ${adminProdFilter === "IN_STOCK" ? "is-active" : ""}" data-yt-pf="IN_STOCK" type="button">В наявності (${inStockCount})</button>
          <button class="cat-chip focusable ${adminProdFilter === "NEW" ? "is-active" : ""}" data-yt-pf="NEW" type="button">Нові (${newCondCount})</button>
          <button class="cat-chip focusable ${adminProdFilter === "USED" ? "is-active" : ""}" data-yt-pf="USED" type="button">Б/У (${usedCondCount})</button>
          <button class="cat-chip focusable ${adminProdFilter === "DISCOUNTED" ? "is-active" : ""}" data-yt-pf="DISCOUNTED" type="button">Уцінка (${discountedCondCount})</button>
          <button class="cat-chip focusable ${adminProdFilter === "AUTO" ? "is-active" : ""}" data-yt-pf="AUTO" type="button">Авто (${autoCount})</button>
          <button class="cat-chip focusable ${adminProdFilter === "EDITED" ? "is-active" : ""}" data-yt-pf="EDITED" type="button">Редаговані (${editedCount})</button>
          <button class="cat-chip focusable ${adminProdFilter === "MANUAL" ? "is-active" : ""}" data-yt-pf="MANUAL" type="button">Ручні (${manualCount})</button>
          <button class="cat-chip focusable ${adminProdFilter === "HIDDEN" ? "is-active" : ""}" data-yt-pf="HIDDEN" type="button">Приховані (${hiddenCount})</button>
        </div>
        <div id="ytAdminList" style="display:flex;flex-direction:column;gap:8px;"></div>
      `;
      sub.querySelector("#ytAddProdBtn")?.addEventListener("click", () => openProductEditor(null, ctx, () => renderAdminTab(panel, ctx)));
      sub.querySelector("#ytAdminCatFilter")?.addEventListener("change", (e) => {
        adminCatFilter = e.target.value || "";
        adminVisibleLimit = 40;
        renderAdminTab(panel, ctx);
      });
      sub.querySelector("#ytAdminSearch")?.addEventListener("input", (e) => {
        adminSearch = e.target.value;
        adminVisibleLimit = 40;
        renderAdminTab(panel, ctx);
        const inp = panel.querySelector("#ytAdminSearch");
        if (inp) { inp.focus(); inp.setSelectionRange(adminSearch.length, adminSearch.length); }
      });
      sub.querySelectorAll("[data-yt-pf]").forEach((b) => {
        b.addEventListener("click", () => { adminProdFilter = b.dataset.ytPf; adminVisibleLimit = 40; renderAdminTab(panel, ctx); });
      });

      const listEl = sub.querySelector("#ytAdminList");
      list.slice(0, adminVisibleLimit).forEach((p) => {
        const imgUrl = resolveProductImage(p);
        const studioFit = isProductStudioPhoto(imgUrl);
        const specCount = sanitizeSpecs(p.specs).length;
        const condMeta = CONDITION_META[normalizeCondition(p.condition)];
        const row = document.createElement("div");
        row.className = "cabinet-card";
        row.style.cssText = "padding:10px 12px;display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:10px;";
        row.innerHTML = `
          <div style="display:flex;align-items:center;gap:10px;flex:1 1 260px;min-width:220px;">
            <img src="${esc(imgUrl)}" alt="" style="width:58px;height:48px;object-fit:${studioFit ? "contain" : "cover"};padding:${studioFit ? "3px" : "0"};box-sizing:border-box;border-radius:8px;flex-shrink:0;background:#FFFFFF;border:1px solid rgba(15,23,42,0.08);" onerror="this.onerror=null;this.style.objectFit='cover';this.src='${esc(resolveCategoryImage(p.categoryId))}';" />
            <div style="min-width:0;">
              <div style="font-weight:700;line-height:1.25;">${esc(p.title)}</div>
              <div style="display:flex;flex-wrap:wrap;gap:5px;margin-top:4px;align-items:center;">
                <span style="font-size:0.74em;font-weight:700;padding:2px 7px;border-radius:99px;background:${p.isPublished ? "#00897B1F" : "#64748B22"};color:${p.isPublished ? "#00796B" : "#475569"};">${p.isPublished ? "Увімк." : "Прихов."}</span>
                <span style="font-size:0.74em;font-weight:800;padding:2px 7px;border-radius:99px;background:${condMeta.bg};color:${condMeta.color};">${esc(condMeta.label)}</span>
                <span style="font-size:0.74em;font-weight:700;padding:2px 7px;border-radius:99px;background:${p.isLinkApproved ? "#00897B1F" : "#F59E0B26"};color:${p.isLinkApproved ? "#00796B" : "#B45309"};">${p.isLinkApproved ? "✓ Перевірено" : "На перевірці"}</span>
                ${p.isEditedByAdmin ? `<span style="font-size:0.74em;font-weight:700;padding:2px 7px;border-radius:99px;background:#3B82F61F;color:#1D4ED8;">Змінено адміном</span>` : ""}
                ${specCount > 0 ? `<span style="font-size:0.74em;font-weight:700;padding:2px 7px;border-radius:99px;background:#0F172A12;color:#334155;">${specCount} хар-к</span>` : ""}
                ${(p.hasLocalVideo || p.videoUrl) ? `<span style="font-size:0.74em;font-weight:700;padding:2px 7px;border-radius:99px;background:#0F172A1A;color:#0F172A;">▶ Відео</span>` : ""}
              </div>
              <div style="font-size:0.79em;color:var(--text-muted);margin-top:2px;">
                ${esc(p.brandName)}${p.subCategory ? ` • ${esc(p.subCategory)}` : ""} • ${esc(formatPrice(p.priceUah))} • ${p.origin === "AUTO" ? "Авто" : p.origin === "MANUAL" ? "Ручний" : "Базовий"}
              </div>
            </div>
          </div>
          <div style="display:flex;flex-wrap:wrap;gap:6px;align-items:center;justify-content:flex-end;">
            <button class="secondary-btn focusable" data-yt-act="preview" type="button">Переглянути</button>
            <button class="secondary-btn focusable" data-yt-act="approve" type="button">${p.isLinkApproved ? "Закрити" : "✓ Схвалити"}</button>
            <button class="secondary-btn focusable" data-yt-act="toggle" type="button" style="${p.isPublished ? "background:#D6F5F0;color:#004D40;border-color:#00897B55;" : ""}">${p.isPublished ? "Приховати" : "Показати"}</button>
            ${(p.origin === "AUTO" && p.isEditedByAdmin) ? `<button class="secondary-btn focusable" data-yt-act="reset" type="button" title="Дозволити автооновлення з каталогу">↺ Авто</button>` : ""}
            <button class="secondary-btn focusable" data-yt-act="edit" type="button">Ред.</button>
            <button class="danger-btn focusable" data-yt-act="del" type="button" style="padding:7px 10px;">Вид.</button>
          </div>
        `;
        row.querySelector('[data-yt-act="preview"]').addEventListener("click", () => {
          openProductModal(p, ctx);
        });
        row.querySelector('[data-yt-act="approve"]').addEventListener("click", () => {
          p.isLinkApproved = !p.isLinkApproved;
          if (p.isLinkApproved) p.isPublished = true;
          p.isEditedByAdmin = true;
          persistCatalog();
          renderAdminTab(panel, ctx);
        });
        row.querySelector('[data-yt-act="toggle"]').addEventListener("click", () => {
          p.isPublished = !p.isPublished;
          p.isEditedByAdmin = true;
          persistCatalog();
          renderAdminTab(panel, ctx);
        });
        row.querySelector('[data-yt-act="reset"]')?.addEventListener("click", () => {
          p.isEditedByAdmin = false;
          persistCatalog();
          if (ctx.showToast) ctx.showToast("Автооновлення для цього товару знову увімкнено!");
          renderAdminTab(panel, ctx);
        });
        row.querySelector('[data-yt-act="edit"]').addEventListener("click", () => openProductEditor(p, ctx, () => renderAdminTab(panel, ctx)));
        row.querySelector('[data-yt-act="del"]').addEventListener("click", async () => {
          if (p.hasLocalVideo) await deleteVideoBlob("vid_" + p.id);
          catalog.products = catalog.products.filter((x) => x.id !== p.id);
          persistCatalog();
          if (ctx.showToast) ctx.showToast("Товар видалено");
          renderAdminTab(panel, ctx);
        });
        listEl.appendChild(row);
      });
      if (list.length > adminVisibleLimit) {
        const moreBtn = document.createElement("button");
        moreBtn.type = "button";
        moreBtn.className = "secondary-btn focusable";
        moreBtn.style.cssText = "align-self:center;margin-top:6px;";
        moreBtn.textContent = `Показати ще (${list.length - adminVisibleLimit})`;
        moreBtn.addEventListener("click", () => {
          adminVisibleLimit += 40;
          renderAdminTab(panel, ctx);
        });
        listEl.appendChild(moreBtn);
      }
    } else if (adminSub === "categories") {
      sub.innerHTML = `<button class="primary-btn focusable" id="ytAddCatBtn" type="button" style="margin-bottom:10px;">+ Нова категорія</button><div id="ytAdminCats" style="display:flex;flex-direction:column;gap:8px;"></div>`;
      sub.querySelector("#ytAddCatBtn")?.addEventListener("click", () => openSimpleEditor("category", null, ctx, () => renderAdminTab(panel, ctx)));
      const el = sub.querySelector("#ytAdminCats");
      catalog.categories.forEach((c) => {
        const row = document.createElement("div");
        row.className = "cabinet-card";
        row.style.cssText = "padding:10px 12px;display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;";
        row.innerHTML = `
          <div style="display:flex;align-items:center;gap:10px;">
            <img src="${esc(resolveCategoryImage(c.id))}" alt="" style="width:46px;height:36px;object-fit:cover;border-radius:8px;" />
            <div><strong>${esc(c.nameUk)}</strong><div style="font-size:0.8em;color:var(--text-muted);">${esc(c.taglineUk || "")}</div></div>
          </div>
          <div style="display:flex;gap:6px;">
            <button class="secondary-btn" data-act="edit" type="button">Ред.</button>
            <button class="danger-btn" data-act="del" type="button">Вид.</button>
          </div>`;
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
        row.style.cssText = "padding:10px 12px;display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;";
        row.innerHTML = `
          <div><strong>${esc(b.name)}</strong><div style="font-size:0.8em;color:var(--text-muted);">${esc(b.noteUk || "")}</div></div>
          <div style="display:flex;gap:6px;">
            <button class="secondary-btn" data-act="edit" type="button">Ред.</button>
            <button class="danger-btn" data-act="del" type="button">Вид.</button>
          </div>`;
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
