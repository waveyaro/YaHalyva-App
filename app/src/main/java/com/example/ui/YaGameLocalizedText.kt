package com.example.ui

import com.example.data.model.PortalLanguage

object YaGameLocalizedText {
    fun navLabel(lang: PortalLanguage): String = "YaGame"

    fun badge(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "ІГРОВА ПАУЗА",
        de = "SPIELPAUSE",
        en = "GAME BREAK",
        he = "הפסקת משחק",
        fr = "PAUSE JEU",
        ru = "ИГРОВАЯ ПАУЗА"
    )

    fun title(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "YaGame — Перепочинь!",
        de = "YaGame — Kurz abschalten!",
        en = "YaGame — Take Five!",
        he = "YaGame — הפסקה קצרה!",
        fr = "YaGame — Petite pause!",
        ru = "YaGame — Передохни!"
    )

    fun homeButtonLabel(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "YaGame — Перепочинь! • безкоштовна гра",
        de = "YaGame — Kurz abschalten! • Gratis-Spiel",
        en = "YaGame — Take Five! • free game",
        he = "YaGame — הפסקה קצרה! • משחק חינם",
        fr = "YaGame — Petite pause! • jeu gratuit",
        ru = "YaGame — Передохни! • бесплатная игра"
    )

    fun menuSubtitle(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Безкоштовна гра офлайн — пригоди на дорогах Києва",
        de = "Gratis Offline-Spiel — Abenteuer in Kiew",
        en = "Free offline game — Kyiv Road Adventures",
        he = "משחק חינם אופליין — הרפתקאות בקייב",
        fr = "Jeu gratuit hors ligne — Aventures à Kyiv",
        ru = "Бесплатная игра офлайн — приключения в Киеве"
    )

    fun subtitle(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Знижки нікуди не втечуть. Зроби ковток кави та переключись на пару хвилин!",
        de = "Die Deals laufen nicht weg. Gönn dir eine kurze Pause!",
        en = "Deals aren't going anywhere. Grab a coffee and unwind for a few minutes!",
        he = "המבצעים לא בורחים לשום מקום. קחו הפסקה קצרה!",
        fr = "Les promos attendent. Faites une petite pause café!",
        ru = "Скидки никуда не убегут. Сделай глоток кофе и отвлекись на пару минут!"
    )

    fun offlinePill(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Офлайн",
        de = "Offline",
        en = "Offline",
        he = "אופליין",
        fr = "Hors ligne",
        ru = "Офлайн"
    )

    fun freePill(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Безкоштовно",
        de = "Gratis",
        en = "Free",
        he = "חינם",
        fr = "Gratuit",
        ru = "Бесплатно"
    )

    fun partnerPill(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Каталог партнерів",
        de = "Partner-Katalog",
        en = "Partner Catalog",
        he = "קטלוג שותפים",
        fr = "Catalogue partenaire",
        ru = "Каталог партнёров"
    )

    fun kyivTag(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Власна гра • Pixar Adventure — Yarovoy Game Studio",
        de = "Eigenes Spiel • Pixar Adventure — Yarovoy Game Studio",
        en = "Original Game • Pixar Adventure — Yarovoy Game Studio",
        he = "משחק מקורי • Pixar Adventure — Yarovoy Game Studio",
        fr = "Jeu original • Pixar Adventure — Yarovoy Game Studio",
        ru = "Наша игра • Pixar Adventure — Yarovoy Game Studio"
    )

    fun kyivTitle(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Пригоди на дорогах Києва",
        de = "Abenteuer auf Kiews Straßen",
        en = "Kyiv Road Adventures",
        he = "הרפתקאות בכבישי קייב",
        fr = "Aventures sur les routes de Kyiv",
        ru = "Пригоди на дорогах Києва"
    )

    fun kyivDesc(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Весела бродилка Києвом: обходь ями, лови каву та трамваї! 8 мов, 3 етапи, працює без інтернету.",
        de = "Witziges Abenteuer durch Kiew mit Kaffee, Straßenbahnen & 8 Sprachen. Läuft offline!",
        en = "A fun Kyiv runner dodging potholes, catching coffee & trams! 8 languages, 3 stages, works offline.",
        he = "משחק קליל בקייב עם קפה, חשמליות ו-8 שפות. עובד ללא אינטרנט!",
        fr = "Un jeu amusant à Kyiv avec café, tramways et 8 langues. Marche hors ligne !",
        ru = "Весёлая бродилка по Киеву: обходи ямы, лови кофе и трамваи! 8 языков, 3 этапа, работает без интернета."
    )

    fun kyivControls(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Керування: зручні екранні кнопки прямо у грі.",
        de = "Steuerung: praktische Touch-Tasten direkt im Spiel.",
        en = "Controls: easy on-screen touch buttons right inside the game.",
        he = "שליטה: כפתורי מגע נוחים בתוך המשחק.",
        fr = "Contrôles : boutons tactiles pratiques directement dans le jeu.",
        ru = "Управление: удобные экранные кнопки прямо в игре."
    )

    fun playNow(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Грати зараз",
        de = "Jetzt spielen",
        en = "Play Now",
        he = "שחקו עכשיו",
        fr = "Jouer",
        ru = "Играть сейчас"
    )

    fun gzDefaultTitle(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Ще 250+ безкоштовних ігор (Gamezop)",
        de = "Noch 250+ kostenlose Spiele (Gamezop)",
        en = "250+ More Free Games (Gamezop)",
        he = "עוד 250+ משחקים בחינם (Gamezop)",
        fr = "250+ autres jeux gratuits (Gamezop)",
        ru = "Ещё 250+ бесплатных игр (Gamezop)"
    )

    fun gzDesc(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Миттєві HTML5-ігри без встановлення прямо в YaHalyava. Потрібен інтернет.",
        de = "Sofortige HTML5-Spiele ohne Installation direkt in YaHalyava. Internet erforderlich.",
        en = "Instant HTML5 games with no downloads inside YaHalyava. Internet required.",
        he = "משחקי HTML5 מיידיים ללא התקנה בתוך YaHalyava. נדרש חיבור לאינטרנט.",
        fr = "Jeux HTML5 instantanés sans téléchargement dans YaHalyava. Internet requis.",
        ru = "Мгновенные HTML5-игры без установки прямо в YaHalyava. Нужен интернет."
    )

    fun openCatalog(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Відкрити каталог",
        de = "Katalog öffnen",
        en = "Open Catalog",
        he = "פתח קטלוג",
        fr = "Ouvrir le catalogue",
        ru = "Открыть каталог"
    )

    fun backToHub(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "До ігор",
        de = "Zur Auswahl",
        en = "All Games",
        he = "למשחקים",
        fr = "Tous les jeux",
        ru = "К играм"
    )

    fun restart(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Спочатку",
        de = "Neu",
        en = "Restart",
        he = "התחל מחדש",
        fr = "Rejouer",
        ru = "Заново"
    )

    fun openExternal(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "У браузері",
        de = "Im Browser",
        en = "Browser",
        he = "בדפדפן",
        fr = "Navigateur",
        ru = "В браузере"
    )

    fun externalLinkError(lang: PortalLanguage): String = PortalText.tr(
        lang,
        uk = "Не вдалося відкрити зовнішнє посилання",
        de = "Externer Link konnte nicht geöffnet werden",
        en = "Could not open external link",
        he = "לא ניתן לפתוח את הקישור החיצוני",
        fr = "Impossible d'ouvrir le lien externe",
        ru = "Не удалось открыть внешнюю ссылку"
    )
}
