package com.example.ui

import com.example.data.model.PortalLanguage
import com.example.data.model.YaTechBrand
import com.example.data.model.YaTechCategory
import com.example.data.model.YaTechProduct
import com.example.data.model.YaTechSettings

data class LocalizedYaTechProduct(
    val title: String,
    val summary: String,
    val description: String
)

fun YaTechCategory.localizedName(language: PortalLanguage): String = when (id) {
    "video" -> PortalText.tr(language, nameUk, "Videoüberwachung", "Video Surveillance", "מצלמות אבטחה", "Vidéosurveillance", nameRu.ifBlank { "Видеонаблюдение" })
    "energy" -> PortalText.tr(language, nameUk, "Energie & Notstrom", "Energy & Backup", "אנרגיה וגיבוי", "Énergie & Secours", nameRu.ifBlank { "Энергетика и питание" })
    "alarm" -> PortalText.tr(language, nameUk, "Alarmsysteme", "Alarm Systems", "מערכות אזעקה", "Systèmes d'alarme", nameRu.ifBlank { "Охранная сигнализация" })
    "access" -> PortalText.tr(language, nameUk, "Türsprechanlagen & Zutritt", "Intercoms & Access", "אינטרקום ובקרת כניסה", "Interphones & Accès", nameRu.ifBlank { "Домофония и СКУД" })
    "network" -> PortalText.tr(language, nameUk, "Netzwerktechnik", "Networking", "ציוד רשת", "Réseaux", nameRu.ifBlank { "Сетевое оборудование" })
    "fire" -> PortalText.tr(language, nameUk, "Brandschutz", "Fire Safety", "גילוי אש", "Sécurité incendie", nameRu.ifBlank { "Пожарная безопасность" })
    else -> displayName(language)
}

fun YaTechCategory.localizedTagline(language: PortalLanguage): String {
    if (language == PortalLanguage.UK) return taglineUk
    return when (id) {
        "video" -> PortalText.tr(
            language, taglineUk,
            "Damit selbst Nachbars Katze nicht unbemerkt vorbeischleicht",
            "So not even the neighbor's cat sneaks past unnoticed",
            "כך שאפילו החתול של השכן לא יעבור בלי שנראה",
            "Pour que même le chat du voisin ne passe pas inaperçu",
            "Чтобы даже соседский кот не проскользнул незамеченным"
        )
        "energy" -> PortalText.tr(
            language, taglineUk,
            "Wechselrichter, Akkus & Solar — Stromausfälle haben Pause",
            "Inverters, batteries & solar — blackouts can take a break",
            "ממירים, סוללות וסולארי — הפסקות חשמל בחופשה",
            "Onduleurs, batteries et solaire — adieu les coupures",
            "Инверторы, аккумуляторы и солнце — блэкауты отдыхают"
        )
        "alarm" -> PortalText.tr(
            language, taglineUk,
            "Smarter Schutz, der wachsamer schläft als ein Wachhund",
            "Smart protection that sleeps lighter than a watchdog",
            "הגנה חכמה ששומרת ערה יותר מכלב שמירה",
            "Protection intelligente toujours en éveil",
            "Умная защита, которая спит чутче сторожа"
        )
        "access" -> PortalText.tr(
            language, taglineUk,
            "Wissen, wer klingelt, schon bevor du an der Tür bist",
            "Know who is ringing before you even reach the door",
            "דעו מי מצלצל עוד לפני שהגעתם לדלת",
            "Sachez qui sonne avant même d'arriver à la porte",
            "Знайте, кто звонит, ещё до того как подойдёте к двери"
        )
        "network" -> PortalText.tr(
            language, taglineUk,
            "WLAN & PoE, das selbst dicken Beton mühelos durchdringt",
            "Wi-Fi & PoE strong enough to cut right through thick concrete",
            "Wi-Fi ו-PoE שחודרים גם קירות בטון",
            "Wi-Fi et PoE capables de traverser le béton",
            "Wi-Fi и PoE, пробивающие даже бетонные стены"
        )
        "fire" -> PortalText.tr(
            language, taglineUk,
            "Empfindlicher als der Küchentoaster am Montagmorgen",
            "More attentive than a kitchen toaster on Monday morning",
            "רגיש יותר מהטוסטר במטבח ביום ראשון בבוקר",
            "Plus réactif que le grille-pain du lundi matin",
            "Чувствительнее кухонного тостера в понедельник утром"
        )
        else -> taglineUk
    }
}

fun YaTechBrand.localizedNote(language: PortalLanguage): String {
    if (language == PortalLanguage.UK) return noteUk
    return when (id) {
        "hikvision" -> PortalText.tr(language, noteUk, "Weltmarktführer für IP-Kameras & Rekorder", "Global leader in IP cameras & recorders", "מובילה עולמית במצלמות IP ומקליטים", "Leader mondial des caméras IP et enregistreurs", "Мировой лидер IP-камер и регистраторов")
        "dahua" -> PortalText.tr(language, noteUk, "Kameras, NVR & Türsprechanlagen mit KI-Analyse", "Cameras, NVRs & intercoms with smart analytics", "מצלמות, NVR ואינטרקום חכם", "Caméras, NVR et interphones intelligents", "Камеры, NVR и домофония с умной аналитикой")
        "ajax" -> PortalText.tr(language, noteUk, "Ukrainische Legende smarter Sicherheitstechnik", "Ukrainian icon of smart security systems", "מערכות אבטחה חכמות מאוקראינה", "Icône ukrainienne de la sécurité connectée", "Украинская легенда умной охраны")
        "u-prox" -> PortalText.tr(language, noteUk, "Drahtlose Alarmsysteme & Zutrittskontrolle", "Ukrainian wireless alarm & access systems", "מערכות אזעקה אלחוטיות ובקרת כניסה", "Alarmes sans fil et contrôle d'accès", "Украинские беспроводные системы охраны и СКУД")
        "ezviz" -> PortalText.tr(language, noteUk, "Stylische Kameras für Haus, Wohnung & Hof", "Stylish cameras for home, apartment & yard", "מצלמות מעוצבות לבית ולחצר", "Caméras design pour maison et jardin", "Стильные камеры для дома, квартиры и двора")
        "imou" -> PortalText.tr(language, noteUk, "Heimüberwachung ganz ohne komplizierte Einrichtung", "Simple home video monitoring without hassle", "אבטחת בית פשוטה ללא סיבוכים", "Vidéosurveillance domestique simple", "Домашнее видеонаблюдение без сложностей")
        "bas-ip" -> PortalText.tr(language, noteUk, "Premium-IP-Türsprechanlagen & Klingelpaneele", "Premium IP intercoms & outdoor call panels", "אינטרקום IP פרימיום ופאנלים", "Interphones IP premium et platines de rue", "Премиум IP-домофоны и вызывные панели")
        "arny" -> PortalText.tr(language, noteUk, "Preiswerte Video-Türsprechanlagen & E-Schlösser", "Affordable video intercoms & electric locks", "אינטרקום וידאו ומנעולים נגישים", "Visiophones accessibles et serrures électriques", "Доступные видеодомофоны и электрозамки")
        "atis" -> PortalText.tr(language, noteUk, "Praktische Türsprechanlagen & Zutrittszubehör", "Practical intercoms & access control accessories", "אינטרקום פרקטי ואביזרי כניסה", "Interphonie pratique et accessoires d'accès", "Практичная домофония и аксессуары СКУД")
        "commax" -> PortalText.tr(language, noteUk, "Bewährter Klassiker unter den Türsprechanlagen", "Time-tested classic intercom systems", "אינטרקום קלאסי ומוכח", "Classique éprouvé de l'interphonie", "Классика проверенной временем домофонии")
        "tiso" -> PortalText.tr(language, noteUk, "Drehkreuze & Lösungen für Zutrittskontrolle", "Turnstiles & access control solutions", "קרוסלות ופתרונות בקרת כניסה", "Tourniquets et contrôle d'accès", "Турникеты и решения контроля доступа")
        "seven-systems" -> PortalText.tr(language, noteUk, "Netzteile, Controller & Schlösser", "Power supplies, controllers & locks", "ספקי כוח, בקרים ומנעולים", "Alimentations, contrôleurs et serrures", "Блоки питания, контроллеры и замки")
        "dsc" -> PortalText.tr(language, noteUk, "Zuverlässige drahtgebundene & hybride Alarmsysteme", "Reliable wired & hybrid alarm systems", "מערכות אזעקה קוויות והיברידיות", "Alarmes filaires et hybrides fiables", "Надёжная проводная и гибридная сигнализация")
        "jablotron" -> PortalText.tr(language, noteUk, "Europäische Sicherheitstechnik für Haus & Büro", "European security systems for home & office", "אבטחה אירופאית לבית ולמשרד", "Sécurité européenne pour maison et bureau", "Европейская система безопасности для дома и офиса")
        "deye" -> PortalText.tr(language, noteUk, "Hybrid-Wechselrichter für Notstromversorgung", "Hybrid inverters for backup power", "ממירים היברידיים לגיבוי חשמל", "Onduleurs hybrides de secours", "Гибридные инверторы для резервного питания")
        "dyness" -> PortalText.tr(language, noteUk, "LiFePO4-Akkus für Zuhause & Gewerbe", "LiFePO4 batteries for home & business", "סוללות LiFePO4 לבית ולעסק", "Batteries LiFePO4 maison et pro", "LiFePO4 аккумуляторы для дома и бизнеса")
        "ecoflow" -> PortalText.tr(language, noteUk, "Tragbare Powerstations & Solar-Sets", "Portable power stations & solar kits", "תחנות כוח ניידות וערכות סולאריות", "Stations portables et kits solaires", "Портативные зарядные станции и солнечные комплекты")
        "victron" -> PortalText.tr(language, noteUk, "Profi-Energietechnik für autarke Objekte", "Professional energy gear for off-grid setups", "פתרונות אנרגיה מקצועיים", "Énergie pro pour sites autonomes", "Профессиональная энергетика для автономных объектов")
        "pylontech" -> PortalText.tr(language, noteUk, "Referenz-Lithiummodule zur Energiespeicherung", "Benchmark lithium energy storage modules", "מודולי אגירת ליתיום מובילים", "Modules lithium de stockage de référence", "Эталонные литиевые модули накопления энергии")
        "aiko-solar" -> PortalText.tr(language, noteUk, "Hocheffiziente Solarmodule der neuen Generation", "Next-gen high-efficiency solar panels", "פאנלים סולאריים ביעילות גבוהה", "Panneaux solaires haute efficacité", "Высокоэффективные солнечные панели нового поколения")
        "jinko-solar" -> PortalText.tr(language, noteUk, "Bewährte PV-Module für private & gewerbliche Anlagen", "Proven PV modules for home & commercial solar", "פאנלים סולאריים אמינים לבית ולעסק", "Modules PV éprouvés pour solaire", "Проверенные PV-модули для частных и коммерческих СЭС")
        "risen" -> PortalText.tr(language, noteUk, "Solarmodule mit starker Winterleistung", "Solar panels with strong winter output", "פאנלים סולאריים חזקים גם בחורף", "Panneaux performants même en hiver", "Солнечные панели с отличной генерацией зимой")
        "logicpower" -> PortalText.tr(language, noteUk, "USV, Spannungsregler & Akkus für jeden Tag", "UPS, stabilizers & everyday batteries", "אל-פסק, מייצבים וסוללות", "Onduleurs UPS, stabilisateurs et batteries", "ИБП, стабилизаторы и батареи на каждый день")
        "altek" -> PortalText.tr(language, noteUk, "Solarsysteme & Wechselrichter-Komplettsets", "Solar systems & inverter kits", "מערכות סולאריות וממירים", "Systèmes solaires et kits onduleurs", "Солнечные системы и инверторные комплекты")
        "mikrotik" -> PortalText.tr(language, noteUk, "Router & WLAN für alle, die volle Kontrolle lieben", "Routers & Wi-Fi for those who love full control", "נתבים ו-Wi-Fi לשליטה מלאה", "Routeurs et Wi-Fi pour contrôle total", "Маршрутизаторы и Wi-Fi для тех, кто любит контроль")
        "ruijie" -> PortalText.tr(language, noteUk, "Business-Switches & Cloud-Access-Points", "Enterprise switches & cloud access points", "מתגים ארגוניים ונקודות גישה", "Switches pros et bornes cloud", "Корпоративные коммутаторы и облачные точки доступа")
        "reyee" -> PortalText.tr(language, noteUk, "Schnelles Mesh-WLAN & PoE-Switches mit App", "Fast Mesh Wi-Fi & PoE switches with app control", "רשת Mesh מהירה ומתגי PoE", "Wi-Fi Mesh rapide et switches PoE", "Быстрые Mesh Wi-Fi и PoE-свичи с приложением")
        "utepo" -> PortalText.tr(language, noteUk, "Spezialisierte PoE-Switches für Kamerasysteme", "Dedicated PoE switches for camera systems", "מתגי PoE ייעודיים למצלמות", "Switches PoE dédiés aux caméras", "Специализированные PoE-коммутаторы для камер")
        "tp-link" -> PortalText.tr(language, noteUk, "Zuverlässige Router, Adapter & Switches fürs Zuhause", "Reliable routers, adapters & switches for home", "נתבים ומתגים אמינים לבית", "Routeurs et switches fiables pour la maison", "Надёжные роутеры, адаптеры и свичи для дома")
        else -> noteUk.ifBlank {
            PortalText.tr(language, "Партнерський бренд YaTech", "YaTech-Partnermarke", "YaTech partner brand", "מותג שותף YaTech", "Marque partenaire YaTech", "Партнёрский бренд YaTech")
        }
    }
}

fun YaTechProduct.localized(language: PortalLanguage): LocalizedYaTechProduct {
    if (language == PortalLanguage.UK) return LocalizedYaTechProduct(title, summary, description)
    return when (id) {
        "yt_ajax_hub2" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "Ajax Hub 2 Plus Alarmzentrale", "Ajax Hub 2 Plus Security Control Panel", "רכזת אבטחה Ajax Hub 2 Plus", "Centrale Ajax Hub 2 Plus", "Централь охраны Ajax Hub 2 Plus"),
            summary = PortalText.tr(language, summary, "Steuert deine Sicherheit per Ethernet, WLAN und Dual-SIM LTE.", "Controls security via Ethernet, Wi-Fi, and dual LTE SIM cards.", "שליטה דרך Ethernet, Wi-Fi ושני כרטיסי LTE.", "Pilote votre sécurité via Ethernet, Wi-Fi et double SIM LTE.", "Управляет безопасностью через Ethernet, Wi-Fi и две SIM-карты LTE."),
            description = PortalText.tr(language, description, "Unterstützt bis zu 200 Geräte, Fotoverifizierung in 9 Sekunden und bis zu 15 Stunden Akkubetrieb.", "Supports up to 200 devices, 9-second photo alarm verification, and up to 15 hours of backup power.", "תומכת בעד 200 התקנים, אימות תמונה ב-9 שניות וגיבוי עד 15 שעות.", "Prend en charge jusqu'à 200 appareils, vérification photo en 9 s et 15 h d'autonomie.", "Флагманский мозг системы Ajax: до 200 устройств, фотоподтверждение за 9 секунд и до 15 часов работы без света.")
        )
        "yt_ajax_motioncam" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "Ajax MotionCam Outdoor Bewegungsmelder", "Ajax MotionCam Outdoor Motion Sensor", "חיישן תנועה חיצוני Ajax MotionCam Outdoor", "Détecteur extérieur Ajax MotionCam", "Уличный датчик движения Ajax MotionCam Outdoor"),
            summary = PortalText.tr(language, summary, "Macht Alarmfotos und ignoriert Nachbars Katze.", "Snaps alarm photos while ignoring the neighbor's cat.", "מצלם תמונות אזעקה ומתעלם מחתולים.", "Prend des photos d'alarme en ignorant les animaux.", "Делает фото тревоги и не реагирует на соседского кота."),
            description = PortalText.tr(language, description, "Doppeloptik, smarter LISA-Filter und Fotoverifizierung bei Tag und Nacht.", "Dual optics, smart LISA filtering, and day/night photo verification.", "אופטיקה כפולה ואימות תמונה ביום ובלילה.", "Double optique, filtre intelligent LISA et vérification photo jour/nuit.", "Двойная оптика, фильтр LISA и фотоверификация днём и ночью.")
        )
        "yt_hik_ip4mp" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "Hikvision 4 MP AcuSense IP-Kamera (PoE)", "Hikvision 4 MP AcuSense IP Camera (PoE)", "מצלמת IP Hikvision 4MP AcuSense", "Caméra IP Hikvision 4 MP AcuSense (PoE)", "IP-камера Hikvision 4 МП AcuSense (PoE)"),
            summary = PortalText.tr(language, summary, "Erkennt Personen & Fahrzeuge, Nachtsicht bis 40 m.", "Detects people & vehicles, 40 m night vision.", "זיהוי אנשים ורכבים, ראיית לילה עד 40 מ'.", "Détecte personnes et véhicules, vision nocturne 40 m.", "Распознаёт людей и авто, ночная подсветка до 40 м."),
            description = PortalText.tr(language, description, "Wetterfeste IP67-Kamera mit Mikrofon und AcuSense-Erkennung ohne Fehlalarme.", "Weatherproof IP67 bullet camera with built-in mic and smart AcuSense detection.", "מצלמת IP67 עמידה למים עם מיקרופון וזיהוי חכם.", "Caméra IP67 étanche avec micro et détection intelligente AcuSense.", "Всепогодная цилиндрическая камера IP67 с микрофоном и умным детектором AcuSense.")
        )
        "yt_dahua_nvr8" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "Dahua 8-Kanal NVR Videorekorder", "Dahua 8-Channel Network Video Recorder (NVR)", "מקליט NVR Dahua 8 ערוצים", "Enregistreur NVR Dahua 8 canaux", "Сетевой видеорегистратор Dahua 8-канальный"),
            summary = PortalText.tr(language, summary, "Unterstützt Kameras bis 8 MP, Smart H.265+, HDMI/VGA.", "Supports cameras up to 8 MP, Smart H.265+, HDMI/VGA.", "תמיכה במצלמות עד 8MP, Smart H.265+.", "Compatible caméras 8 MP, Smart H.265+, HDMI/VGA.", "Поддержка камер до 8 МП, Smart H.265+, HDMI/VGA."),
            description = PortalText.tr(language, description, "Leiser, ausdauernder Rekorder für Haus, Shop oder Büro.", "Quiet and durable recorder for home, shop, or office.", "מקליט שקט ואמין לבית, חנות או משרד.", "Enregistreur silencieux et fiable pour maison ou boutique.", "Тихий и выносливый регистратор для дома, магазина или офиса.")
        )
        "yt_ezviz_h8c" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "Ezviz H8c Schwenkbare WLAN-Kamera (2K)", "Ezviz H8c Pan/Tilt Wi-Fi Camera (2K)", "מצלמת Wi-Fi מסתובבת Ezviz H8c 2K", "Caméra Wi-Fi motorisée Ezviz H8c (2K)", "Поворотная Wi-Fi камера Ezviz H8c (2K)"),
            summary = PortalText.tr(language, summary, "360°-Rundumsicht, Auto-Tracking & Farb-Nachtsicht.", "360° coverage, auto-tracking & color night vision.", "כיסוי 360°, מעקב אוטומטי וראיית לילה צבעונית.", "Vue 360°, suivi auto et vision nocturne couleur.", "Обзор 360°, автослежение и цветное ночное видение."),
            description = PortalText.tr(language, description, "Beobachtet den Hof in 2K und sendet Alarme direkt aufs Smartphone.", "Covers your yard in crisp 2K and sends instant alerts straight to your phone.", "צפייה בחצר ב-2K והתראות ישירות לנייד.", "Surveille la cour en 2K avec alertes directes sur mobile.", "Показывает двор в 2K и присылает уведомления прямо в смартфон.")
        )
        "yt_imou_ranger2" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "IMOU Ranger 2 Indoor-WLAN-Kamera (4 MP)", "IMOU Ranger 2 Indoor Wi-Fi Camera (4 MP)", "מצלמת פנים IMOU Ranger 2 4MP", "Caméra intérieure Wi-Fi IMOU Ranger 2 (4 MP)", "Комнатная Wi-Fi камера IMOU Ranger 2 (4 МП)"),
            summary = PortalText.tr(language, summary, "Zwei-Wege-Audio, Privatsphäre-Modus & Sirene.", "Two-way audio, privacy mode & built-in siren.", "שמע דו-כיווני, מצב פרטיות וסירנה.", "Audio bidirectionnel, mode confidentialité et sirène.", "Двусторонний звук, режим приватности, сирена."),
            description = PortalText.tr(language, description, "Ideal für Wohnung, Kinderzimmer oder Haustier-Check.", "Ideal for apartments, nurseries, or checking on pets.", "מושלמת לדירה, חדר ילדים או השגחה על חיות מחמד.", "Idéale pour appartement, chambre d'enfant ou animaux.", "Идеальна для квартиры, детской или присмотра за питомцем.")
        )
        "yt_deye_6kw" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "Deye 6 kW Hybrid-Wechselrichter (48V)", "Deye 6 kW Hybrid Inverter (48V)", "ממיר היברידי Deye 6kW (48V)", "Onduleur hybride Deye 6 kW (48V)", "Гибридный инвертор Deye 6 кВт (48V)"),
            summary = PortalText.tr(language, summary, "2 MPPT-Tracker, LiFePO4-Support & WLAN-Monitoring.", "2 MPPT trackers, LiFePO4 ready & Wi-Fi monitoring.", "2 MPPT, תמיכה ב-LiFePO4 וניטור Wi-Fi.", "2 MPPT, compatible LiFePO4 et suivi Wi-Fi.", "2 MPPT-трекера, работа с LiFePO4, Wi-Fi мониторинг."),
            description = PortalText.tr(language, description, "Versorgt Heizung, Kühlschrank, Licht & Router — Umschaltung in Millisekunden.", "Powers boiler, fridge, lights, and router with millisecond backup switchover.", "מפעיל מקרר, תאורה ונתב עם מעבר מיידי לגיבוי.", "Alimente chauffage, frigo et routeur avec bascule instantanée.", "Тянет котёл, холодильник, свет и роутер. Переключение на резерв за миллисекунды.")
        )
        "yt_dyness_b4850" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "Dyness 2,4 kWh LiFePO4-Akku (48V)", "Dyness 2.4 kWh LiFePO4 Battery (48V)", "סוללת LiFePO4 Dyness 2.4kWh (48V)", "Batterie LiFePO4 Dyness 2,4 kWh (48V)", "Аккумулятор LiFePO4 Dyness 2.4 кВт·ч (48V)"),
            summary = PortalText.tr(language, summary, "Über 6.000 Zyklen, integriertes BMS & modular erweiterbar.", "Over 6,000 cycles, built-in BMS & modular scaling.", "מעל 6000 מחזורים, BMS מובנה ומודולרי.", "Plus de 6 000 cycles, BMS intégré et modulaire.", "Более 6000 циклов, встроенная BMS, модульность."),
            description = PortalText.tr(language, description, "Langlebiger Lithium-Speicher mit intelligentem Schutz und Rack-Erweiterung.", "Long-life lithium storage with smart protection and rack expansion.", "סוללת ליתיום אמינה להרחבה בארון תקשורת.", "Stockage lithium durable extensible en rack.", "Долговечная литиевая батарея с умной защитой и расширением в стойку.")
        )
        "yt_ecoflow_d2" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "EcoFlow DELTA 2 Powerstation (1024 Wh)", "EcoFlow DELTA 2 Power Station (1024 Wh)", "תחנת כוח EcoFlow DELTA 2 (1024Wh)", "Station EcoFlow DELTA 2 (1024 Wh)", "Зарядная станция EcoFlow DELTA 2 (1024 Вт·ч)"),
            summary = PortalText.tr(language, summary, "1800 W, LiFePO4, 0–80 % Ladung in 50 Minuten.", "1800 W output, LiFePO4, 0–80% charge in 50 minutes.", "1800W, LiFePO4, טעינה ל-80% ב-50 דקות.", "1800 W, LiFePO4, charge 0–80 % en 50 min.", "1800 Вт, LiFePO4, зарядка 0–80% за 50 минут."),
            description = PortalText.tr(language, description, "Blitzschnelle Aufladung, Solar-Eingang und App-Steuerung.", "Rapid wall charging, solar support, and app control.", "טעינה מהירה מהקיר, תמיכה בסולארי ושליטה באפליקציה.", "Charge ultra-rapide, entrée solaire et appli mobile.", "Быстрая зарядка от розетки, поддержка солнечных панелей и управление в приложении.")
        )
        "yt_victron_mppt" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "Victron SmartSolar 100/30 Laderegler", "Victron SmartSolar 100/30 Charge Controller", "בקר טעינה Victron SmartSolar 100/30", "Régulateur Victron SmartSolar 100/30", "Контроллер заряда Victron SmartSolar 100/30"),
            summary = PortalText.tr(language, summary, "Hochpräzises MPPT, Bluetooth & EU-Qualität.", "Ultra-fast MPPT, Bluetooth & European build quality.", "MPPT מדויק במיוחד, Bluetooth ואיכות אירופאית.", "MPPT ultra-précis, Bluetooth et qualité européenne.", "Сверхточный MPPT, Bluetooth, европейское качество."),
            description = PortalText.tr(language, description, "Holt auch bei bewölktem Himmel das Maximum aus deinen Solarmodulen.", "Squeezes maximum solar power even on cloudy days.", "מפיק מקסימום אנרגיה גם ביום מעונן.", "Tire le maximum de vos panneaux même par temps nuageux.", "Выжимает максимум солнца даже в пасмурный день.")
        )
        "yt_aiko_455" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "Aiko Solar 455 W Solarmodul (N-Type)", "Aiko Solar 455 W Solar Panel (N-Type)", "פאנל סולארי Aiko Solar 455W (N-Type)", "Panneau solaire Aiko Solar 455 W (N-Type)", "Солнечная панель Aiko Solar 455 Вт (N-Type)"),
            summary = PortalText.tr(language, summary, "Über 22 % Wirkungsgrad, ABC-Technologie & hohe Zuverlässigkeit.", "Over 22% efficiency, ABC cell tech & high reliability.", "נצילות מעל 22%, טכנולוגיית ABC.", "Rendement > 22 %, technologie ABC fiable.", "КПД выше 22%, технология ABC, высокая надёжность."),
            description = PortalText.tr(language, description, "Elegantes schwarzes Modul für mehr Kilowatt pro Quadratmeter Dachfläche.", "Sleek all-black panel producing more kilowatts per square meter.", "פאנל שחור אלגנטי עם תפוקה גבוהה לכל מ\"ר.", "Panneau noir élégant offrant plus de kW par m².", "Элегантная чёрная панель для большей выработки с каждого метра крыши.")
        )
        "yt_basip_at07" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "BAS-IP AT-07L IP-Video-Türsprechanlage (7\")", "BAS-IP AT-07L IP Video Intercom (7\")", "אינטרקום IP BAS-IP AT-07L (7\")", "Interphone vidéo IP BAS-IP AT-07L (7\")", "IP-видеодомофон BAS-IP AT-07L (7\")"),
            summary = PortalText.tr(language, summary, "IPS-Display, Android-Menü & Rufweiterleitung aufs Handy.", "IPS display, Android UI & call forwarding to smartphone.", "מסך IPS, ממשק Android והפניית שיחות לנייד.", "Écran IPS, Android et renvoi d'appel mobile.", "IPS-дисплей, Android-меню, переадресация на смартфон."),
            description = PortalText.tr(language, description, "Öffnet die Tür, zeigt Hofkameras und leitet Anrufe ans Smartphone weiter.", "Unlocks doors, shows yard cameras, and forwards calls to your phone.", "פותח דלתות, מציג מצלמות ומעביר שיחות לנייד.", "Ouvre la porte, affiche les caméras et répond depuis votre mobile.", "Открывает дверь, показывает камеры двора и отвечает курьеру со смартфона.")
        )
        "yt_arny_kit" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "ARNY AVD-740 Türsprechanlagen-Set + Panel", "ARNY AVD-740 Intercom Kit + Outdoor Panel", "ערכת אינטרקום ARNY AVD-740 + פאנל", "Kit visiophone ARNY AVD-740 + platine", "Комплект домофона ARNY AVD-740 + панель"),
            summary = PortalText.tr(language, summary, "7-Zoll-Display, Foto/Video-Aufnahme & Metallpanel.", "7-inch screen, photo/video capture & metal call panel.", "מסך 7 אינץ', הקלטת תמונה/וידאו ופאנל מתכת.", "Écran 7\", enregistrement photo/vidéo et platine métal.", "7-дюймовый экран, запись фото/видео, металлическая панель."),
            description = PortalText.tr(language, description, "Komplettset zum Auspacken und Loslegen, wetterfest gebaut.", "Ready-to-install weather-resistant kit straight out of the box.", "פתרון מוכן להתקנה מהקופסה ועמיד בגשם.", "Kit prêt à installer et résistant aux intempéries.", "Готовое решение из коробки, не боится дождя.")
        )
        "yt_mikrotik_hapax2" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "MikroTik hAP ax² Router (Wi-Fi 6)", "MikroTik hAP ax² Router (Wi-Fi 6)", "נתב MikroTik hAP ax² (Wi-Fi 6)", "Routeur MikroTik hAP ax² (Wi-Fi 6)", "Роутер MikroTik hAP ax² (Wi-Fi 6)"),
            summary = PortalText.tr(language, summary, "Wi-Fi 6, 5× Gigabit LAN, PoE In/Out, RouterOS v7.", "Wi-Fi 6, 5× Gigabit LAN, PoE In/Out, RouterOS v7.", "Wi-Fi 6, 5×Gigabit LAN, PoE In/Out, RouterOS v7.", "Wi-Fi 6, 5× Gigabit LAN, PoE In/Out, RouterOS v7.", "Wi-Fi 6, 5×Gigabit LAN, PoE In/Out, RouterOS v7."),
            description = PortalText.tr(language, description, "Kompaktes Kraftpaket für VPN, VLANs und stabile Gigabit-Geschwindigkeit.", "Compact powerhouse for VPNs, VLANs, and rock-solid gigabit speeds.", "עוצמה קומפקטית ל-VPN ומהירות גיגה-ביט.", "Compact et puissant pour VPN, VLAN et débits gigabit.", "Компактный зверь для VPN, раздельных сетей и стабильного гигабита.")
        )
        "yt_reyee_poe8" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "Ruijie Reyee 8-Port PoE-Switch + Uplink", "Ruijie Reyee 8-Port PoE Switch + Uplink", "מתג PoE Ruijie Reyee 8 פורטים + Uplink", "Switch PoE Ruijie Reyee 8 ports + Uplink", "PoE-коммутатор Ruijie Reyee 8 портов + Uplink"),
            summary = PortalText.tr(language, summary, "120 W PoE-Budget, Cloud-Verwaltung & Auto-Reboot.", "120 W PoE budget, cloud management & auto camera reboot.", "תקציב PoE 120W, ניהול ענן ואתחול אוטומטי.", "Budget PoE 120 W, cloud et redémarrage auto des caméras.", "Бюджет PoE 120 Вт, облачное управление, автоперезапуск камер."),
            description = PortalText.tr(language, description, "Versorgt Kameras über ein einziges Kabel und startet hängende Geräte neu.", "Delivers power and data over one cable and reboots unresponsive cameras.", "מספק חשמל ורשת בכבל אחד למצלמות.", "Alimentation et données par un seul câble pour vos caméras.", "Даёт камерам питание и интернет по одному кабелю и сам их перезапускает.")
        )
        "yt_tplink_ax53" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "TP-Link Archer AX53 Wi-Fi 6 Router", "TP-Link Archer AX53 Dual-Band Wi-Fi 6 Router", "נתב TP-Link Archer AX53 Wi-Fi 6", "Routeur Wi-Fi 6 TP-Link Archer AX53", "Двухдиапазонный Wi-Fi 6 роутер TP-Link Archer AX53"),
            summary = PortalText.tr(language, summary, "AX3000, Gigabit-Ports, OneMesh & HomeShield.", "AX3000, Gigabit ports, OneMesh & HomeShield security.", "AX3000, חיבורי גיגה-ביט ו-OneMesh.", "AX3000, ports Gigabit, OneMesh et HomeShield.", "AX3000, гигабитные порты, OneMesh, защита HomeShield."),
            description = PortalText.tr(language, description, "Stabiles Signal für 4K-Streaming, Gaming und Video-Calls.", "Stable signal for 4K movies, gaming, and video calls.", "אות יציב ל-4K, משחקים ושיחות וידאו.", "Signal stable pour 4K, jeu et appels vidéo.", "Стабильный сигнал для фильмов в 4K, игр и Zoom-звонков.")
        )
        "yt_ajax_fireprotect" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "Ajax FireProtect 2 RB Rauch- & Hitzemelder", "Ajax FireProtect 2 RB Smoke & Heat Detector", "גלאי עשן וחום Ajax FireProtect 2 RB", "Détecteur fumée & chaleur Ajax FireProtect 2 RB", "Датчик дыма и тепла Ajax FireProtect 2 RB"),
            summary = PortalText.tr(language, summary, "Geschützte Rauchkammer, 85-dB-Sirene & bis zu 7 Jahre Batterie.", "Sealed smoke chamber, 85 dB siren & up to 7-year battery.", "סירנה 85dB וסוללה עד 7 שנים.", "Chambre protégée, sirène 85 dB et autonomie 7 ans.", "Защищённая камера дыма, сирена 85 дБ, батарея до 7 лет."),
            description = PortalText.tr(language, description, "Erkennt echten Rauch und schnelle Hitzeanstiege ohne Fehlalarme durch Kochdampf.", "Detects real smoke and rapid heat spikes without steam false alarms.", "מזהה עשן וחום אמיתי ללא התראות שווא מאדים.", "Détecte vraie fumée et chaleur sans fausses alertes.", "Ловит реальный дым и резкий скачок температуры без реакции на пар.")
        )
        "yt_uprox_mp" -> LocalizedYaTechProduct(
            title = PortalText.tr(language, title, "U-Prox MP Wi-Fi Alarmzentrale", "U-Prox MP Wi-Fi Security Hub", "רכזת אבטחה U-Prox MP Wi-Fi", "Centrale U-Prox MP Wi-Fi", "Охранный центр U-Prox MP Wi-Fi"),
            summary = PortalText.tr(language, summary, "Ukrainische Entwicklung, WLAN + GSM & App-Steuerung.", "Ukrainian-engineered Wi-Fi + GSM hub with app control.", "פיתוח אוקראיני, Wi-Fi + GSM ואפליקציה.", "Conception ukrainienne, Wi-Fi + GSM et application.", "Украинская разработка, Wi-Fi + GSM, управление в приложении."),
            description = PortalText.tr(language, description, "Zuverlässige Zentrale für Haus, Wochenendhaus oder kleinen Shop.", "Reliable security hub for homes, cabins, or small shops.", "מרכז אבטחה אמין לבית או לחנות קטנה.", "Centrale fiable pour maison, chalet ou petit commerce.", "Удобный и надёжный центр охраны для дома, дачи или магазина.")
        )
        else -> LocalizedYaTechProduct(title, summary, description)
    }
}

fun YaTechSettings.localizedOrderNote(language: PortalLanguage): String {
    val clean = orderNote.trim()
    val isDefault = clean.isEmpty() || clean.contains("Офіційний партнерський підбір YaTech")
    if (!isDefault) return clean
    return PortalText.tr(
        language,
        uk = "Офіційний партнерський підбір YaTech • гарантія та консультація",
        de = "Offizielle YaTech-Partnerauswahl • Garantie & Beratung",
        en = "Official YaTech partner selection • warranty & consultation",
        he = "בחירת שותף רשמית של YaTech • אחריות וייעוץ",
        fr = "Sélection officielle partenaire YaTech • garantie & conseil",
        ru = "Официальный партнёрский подбор YaTech • гарантия и консультация"
    )
}
