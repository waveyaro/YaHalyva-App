package com.example.ui.screens

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText

enum class LegalDocType(val routeKey: String, val webUrl: String, val emoji: String) {
    ABOUT("about", "https://yahalyva.pp.ua/about.html", "\uD83C\uDF81"),
    TERMS("terms", "https://yahalyva.pp.ua/terms.html", "\uD83D\uDCDC"),
    DATA_POLICY("data_policy", "https://yahalyva.pp.ua/data-policy.html", "\uD83D\uDEE1\uFE0F"),
    PRIVACY("privacy", "https://yahalyva.pp.ua/privacy.html", "\uD83D\uDD12"),
    COPYRIGHT("copyright", "https://yahalyva.pp.ua/copyright.html", "\u00A9\uFE0F");

    companion object {
        fun fromKey(key: String?): LegalDocType =
            entries.firstOrNull { it.routeKey == key } ?: ABOUT
    }
}

val LocalOpenLegalDoc = staticCompositionLocalOf<((LegalDocType) -> Unit)?> { null }

data class LegalCardData(
    val emoji: String,
    val title: String,
    val body: String,
    val quip: String? = null
)

data class LegalPageContent(
    val badge: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val tldrTitle: String,
    val tldrBody: String,
    val cards: List<LegalCardData>
)

private fun t(
    lang: PortalLanguage,
    uk: String,
    ru: String,
    en: String,
    de: String
): String = PortalText.tr(lang, uk = uk, de = de, en = en, he = en, fr = en, ru = ru)

fun LegalDocType.shortTabLabel(lang: PortalLanguage): String = when (this) {
    LegalDocType.ABOUT -> t(lang, "Про нас", "О нас", "About", "Über uns")
    LegalDocType.TERMS -> t(lang, "Угода", "Соглашение", "Terms", "AGB")
    LegalDocType.DATA_POLICY -> t(lang, "Обробка даних", "Данные", "Data Policy", "Daten")
    LegalDocType.PRIVACY -> t(lang, "Конфіденційність", "Приватность", "Privacy", "Datenschutz")
    LegalDocType.COPYRIGHT -> t(lang, "Авторські права", "Авторские права", "Copyright", "Urheberrecht")
}

fun buildLegalPageContent(type: LegalDocType, lang: PortalLanguage): LegalPageContent = when (type) {
    LegalDocType.ABOUT -> LegalPageContent(
        badge = t(
            lang,
            "Про нас • без нудних презентацій",
            "О нас • без скучных презентаций",
            "About us • zero boring slides",
            "Über uns • ohne langweilige Folien"
        ),
        heroTitle = t(
            lang,
            "Хто ми і чому полюємо на халяву замість вас",
            "Кто мы и почему охотимся на халяву вместо вас",
            "Who we are and why we hunt deals for you",
            "Wer wir sind und warum wir Deals für dich jagen"
        ),
        heroSubtitle = t(
            lang,
            "Команда YaHalyava (Yarovoy Studio). Збираємо акції, промокоди й пробники UA та DE, щоб ваш гаманець усміхався.",
            "Команда YaHalyava (Yarovoy Studio). Собираем акции, промокоды и пробники UA и DE, чтобы ваш кошелёк улыбался.",
            "YaHalyava (Yarovoy Studio). We gather promos, giveaways and samples across UA & DE so your wallet can smile.",
            "YaHalyava (Yarovoy Studio). Wir sammeln Aktionen, Gutscheine und Gratisproben in UA & DE für dein Portemonnaie."
        ),
        tldrTitle = t(
            lang,
            "Коротко (ніхто не любить довгі тексти)",
            "Коротко (никто не любит длинные тексты)",
            "TL;DR (nobody reads long walls of text)",
            "Kurz gesagt (niemand liest Textwände)"
        ),
        tldrBody = t(
            lang,
            "YaHalyava — це радар вигідних знахідок, а не магазин і не «кнопка грошей». Ми шукаємо акції, перевіряємо посилання та жартуємо в шапці безкоштовно.",
            "YaHalyava — это радар выгодных находок, а не магазин и не «кнопка денег». Мы ищем акции, проверяем ссылки и шутим в шапке бесплатно.",
            "YaHalyava is a deal radar, not a store or magic money button. We find promos, check links and drop jokes for free.",
            "YaHalyava ist ein Deal-Radar, kein Shop. Wir finden Aktionen, prüfen Links und streuen gratis Humor ein."
        ),
        cards = listOf(
            LegalCardData(
                emoji = "\uD83D\uDD75\uFE0F",
                title = t(lang, "Як усе почалося", "Как всё началось", "How it started", "Wie alles begann"),
                body = t(
                    lang,
                    "Набридло відкривати 47 вкладок заради одного живого промокоду без «підпишись на 18 бабусь у Telegram». Тож ми зібрали все притомне в одній стрічці.",
                    "Надоело открывать 47 вкладок ради одного живого промокода без «подпишись на 18 бабушек в Telegram». Так появилась эта лента.",
                    "We got tired of opening 47 tabs just for one working promo code. So we put the good stuff in one calm feed.",
                    "Wir hatten genug von 47 Tabs für einen einzigen funktionierenden Gutschein. Jetzt gibt es alles an einem Ort."
                ),
                quip = t(
                    lang,
                    "Спойлер: тепер вкладок ще 47, але відкриваємо їх ми.",
                    "Спойлер: вкладок всё ещё 47, но открываем их мы.",
                    "Spoiler: there are still 47 tabs, we just open them for you.",
                    "Spoiler: Es sind noch 47 Tabs — aber wir öffnen sie für dich."
                )
            ),
            LegalCardData(
                emoji = "\uD83E\uDDEA",
                title = t(lang, "«Посилання на перевірці»", "«Ссылка на проверке»", "\"Link under review\"", "„Link wird geprüft“"),
                body = t(
                    lang,
                    "Жовтий замочок — це турбота, а не поломка. Ми перевіряємо посилання вручну, щоб не вести людей на сумнівні сайти.",
                    "Жёлтый замочек — это забота, а не баг. Мы проверяем ссылки вручную, чтобы не вести людей на сомнительные сайты.",
                    "That yellow lock means care, not a bug. Admins check links before sending anyone outside.",
                    "Das gelbe Schloss bedeutet Sicherheit, kein Fehler. Wir prüfen Links vor der Freigabe."
                ),
                quip = t(
                    lang,
                    "Краще зачекати 5 хвилин, ніж пояснювати антивірусу, що ви хотіли плед.",
                    "Лучше подождать 5 минут, чем объяснять антивирусу, что вы хотели плед.",
                    "Better wait 5 minutes than explain to antivirus why you wanted a free blanket.",
                    "Lieber 5 Minuten warten als dem Antivirus den Gratis-Becher zu erklären."
                )
            ),
            LegalCardData(
                emoji = "\u2615",
                title = t(lang, "На чому ми тримаємося", "На чём мы держимся", "What keeps the lights on", "Was das Projekt trägt"),
                body = t(
                    lang,
                    "Сервер, домен і кава не падають з неба. Тому між картками іноді є акуратна реклама Google та партнерів — без банерів на весь екран.",
                    "Сервер, домен и кофе не падают с неба. Поэтому между карточками бывает аккуратная реклама Google и партнёров — без баннеров на весь экран.",
                    "Servers, domains and coffee aren't free. That's why gentle Google and partner ads appear between deals — never crazy popups.",
                    "Server und Kaffee kosten Geld. Darum gibt es dezente Google- und Partnerwerbung ohne nervige Vollbild-Popups."
                )
            ),
            LegalCardData(
                emoji = "\uD83E\uDD1D",
                title = t(lang, "Чесне партнерство", "Честное партнёрство", "Honest disclaimer", "Ehrlicher Hinweis"),
                body = t(
                    lang,
                    "YaHalyava створений у Yarovoy Studio. Ми показуємо шлях до акції, але товари та умови завжди належать самим брендам.",
                    "YaHalyava создан в Yarovoy Studio. Мы показываем путь к акции, но товары и условия всегда принадлежат самим брендам.",
                    "Built by Yarovoy Studio. We point to deals, while prizes and rules always belong to the brands running them.",
                    "Entwickelt von Yarovoy Studio. Wir zeigen Deals — Bedingungen und Preise gehören den jeweiligen Anbietern."
                )
            )
        )
    )

    LegalDocType.TERMS -> LegalPageContent(
        badge = t(
            lang,
            "Угода • людською мовою",
            "Соглашение • человеческим языком",
            "Terms • written for humans",
            "AGB • verständlich statt trocken"
        ),
        heroTitle = t(
            lang,
            "Правила клубу мисливців за знижками",
            "Правила клуба охотников за скидками",
            "Rules of the deal-hunters club",
            "Regeln unseres Deal-Clubs"
        ),
        heroSubtitle = t(
            lang,
            "Жодних 14 сторінок дрібним шрифтом і пункту про передачу кота в лізинг. Лише чесні та зрозумілі правила.",
            "Никаких 14 страниц мелким шрифтом и пункта про передачу кота в лизинг. Только честные и понятные правила.",
            "No 14 pages of 6px legalese and no clause taking your cat. Just honest, simple ground rules.",
            "Keine 14 Seiten Kleingedrucktes. Nur ehrliche, einfache Regeln."
        ),
        tldrTitle = t(
            lang,
            "Версія на 10 секунд",
            "Версия на 10 секунд",
            "10-second summary",
            "10-Sekunden-Überblick"
        ),
        tldrBody = t(
            lang,
            "Користуючись YaHalyava, ви погоджуєтесь поводитися без ботів і спаму, пам’ятати, що акції проводять зовнішні сайти, та не лякатися акуратної реклами.",
            "Пользуясь YaHalyava, вы соглашаетесь быть без ботов и спама, помнить, что акции проводят внешние сайты, и принимать аккуратную рекламу.",
            "By using YaHalyava you agree to skip bots and spam, remember third-party brands own their promos, and accept light ads that keep us free.",
            "Mit der Nutzung akzeptierst du: kein Spam/Bots, Anbieter tragen Verantwortung für ihre Aktionen, dezente Werbung hält uns gratis."
        ),
        cards = listOf(
            LegalCardData(
                emoji = "\uD83C\uDFAA",
                title = t(lang, "1. Сервіс «як є»", "1. Сервис «как есть»", "1. Service \"as is\"", "1. Dienst „wie besehen“"),
                body = t(
                    lang,
                    "Ми стараємося тримати стрічку свіжою, але не можемо зупинити магазин, якщо він закриє промокод о 23:59, бо «подарунки скінчилися».",
                    "Мы стараемся держать ленту свежей, но не можем остановить магазин, если он закроет промокод в 23:59.",
                    "We keep the feed fresh, though we can't stop a store from ending a promo at midnight when stock runs out.",
                    "Wir halten den Feed aktuell, können aber nicht verhindern, wenn ein Shop eine Aktion vorzeitig beendet."
                ),
                quip = t(
                    lang,
                    "Телепатія з маркетологами брендів ще в бета-тесті.",
                    "Телепатия с маркетологами ещё в бета-тесте.",
                    "Mind-reading brand marketers is still in beta.",
                    "Gedankenlesen bei Marketing-Teams ist noch in der Beta."
                )
            ),
            LegalCardData(
                emoji = "\uD83D\uDEAA",
                title = t(lang, "2. Чужі сайти — чужі правила", "2. Чужие сайты — чужие правила", "2. External sites", "2. Externe Websites"),
                body = t(
                    lang,
                    "Кнопка переходу веде на сайт організатора чи партнерську мережу. Перед участю перевірте їхні умови доставки, віку й розіграшу.",
                    "Кнопка перехода ведёт на сайт организатора или партнёрскую сеть. Перед участием проверьте их условия доставки и розыгрыша.",
                    "Deal links open external organizers or partner networks. Always check their delivery, age and giveaway rules.",
                    "Links führen zu externen Anbietern. Bitte prüfe dort die Teilnahmebedingungen."
                )
            ),
            LegalCardData(
                emoji = "\uD83E\uDD16",
                title = t(lang, "3. Без ботів і спаму", "3. Без ботов и спама", "3. No bots or abuse", "3. Keine Bots oder Spam"),
                body = t(
                    lang,
                    "Заборонено атакувати сервіс, спамити у форму відгуків або видавати себе за адмінів YaHalyava і просити гроші чи паролі.",
                    "Запрещено атаковать сервис, спамить в форму отзывов или выдавать себя за админов YaHalyava.",
                    "No attacks, feedback spam, phishing or pretending to be YaHalyava admins.",
                    "Keine Angriffe, kein Spam, kein Phishing und keine falschen Admin-Profile."
                ),
                quip = t(
                    lang,
                    "Ботів відправляємо в бан без квітів.",
                    "Ботов отправляем в бан без цветов.",
                    "Bots get banned without flowers.",
                    "Bots werden kommentarlos aussortiert."
                )
            ),
            LegalCardData(
                emoji = "\uD83D\uDCE3",
                title = t(lang, "4. Реклама та оновлення", "4. Реклама и обновления", "4. Ads & updates", "4. Werbung & Updates"),
                body = t(
                    lang,
                    "У додатку й на сайті працює реклама Google (AdMob / AdSense) та партнерів. Ми можемо оновлювати правила без будильника о 3-й ночі — нова дата завжди вгорі.",
                    "В приложении и на сайте работает реклама Google (AdMob / AdSense) и партнёров. Правила обновляются спокойно — дата всегда сверху.",
                    "We show Google (AdMob / AdSense) and partner ads. We may update these terms as the app grows — without waking you at 3 AM.",
                    "Google (AdMob / AdSense) und Partnerwerbung finanzieren die App. Änderungen stehen immer mit aktuellem Datum hier."
                )
            )
        )
    )

    LegalDocType.DATA_POLICY -> LegalPageContent(
        badge = t(
            lang,
            "Персональні дані • без шпигунства",
            "Персональные данные • без шпионажа",
            "Personal data • zero spying",
            "Personenbezogene Daten • transparent"
        ),
        heroTitle = t(
            lang,
            "Положення про обробку персональних даних",
            "Положение об обработке персональных данных",
            "Personal Data Processing Policy",
            "Richtlinie zur Datenverarbeitung"
        ),
        heroSubtitle = t(
            lang,
            "Ми не збираємо родовід вашого хом’яка й не продаємо контакти. Ось усе, що реально зберігається — і як це стерти.",
            "Мы не собираем родословную вашего хомяка и не продаём контакты. Вот всё, что реально хранится — и как это стереть.",
            "We don't collect your hamster's family tree or sell contacts. Here's what's stored and how to wipe it.",
            "Wir verkaufen keine Kontakte. Hier steht klar, was gespeichert wird und wie du es löschst."
        ),
        tldrTitle = t(
            lang,
            "Головне правило YaHalyava",
            "Главное правило YaHalyava",
            "Our golden rule",
            "Unsere goldene Regel"
        ),
        tldrBody = t(
            lang,
            "Скарбничка, тема та мова живуть прямо на вашому пристрої. Email або профіль Google з’являються лише тоді, коли ви самі нам пишете або входите в акаунт.",
            "Копилка, тема и язык живут прямо на вашем устройстве. Email или профиль Google появляются только когда вы сами пишете нам или входите в аккаунт.",
            "Bookmarks, theme and language stay on your device. Email or Google profile only appear if you contact us or sign in.",
            "Merkliste, Design und Sprache bleiben lokal auf deinem Gerät. E-Mail oder Google-Profil nur bei Kontakt oder Login."
        ),
        cards = listOf(
            LegalCardData(
                emoji = "\uD83D\uDCE6",
                title = t(lang, "1. Локально у вас", "1. Локально у вас", "1. Stored on device", "1. Lokal gespeichert"),
                body = t(
                    lang,
                    "Обрані акції («Скарбничка»), тема, мова й налаштування зберігаються в Room / DataStore на Android або localStorage на сайті.",
                    "Избранные акции («Копилка»), тема, язык и настройки хранятся в Room / DataStore на Android или localStorage на сайте.",
                    "Saved deals, theme, language and preferences live in Android Room / DataStore or browser localStorage.",
                    "Gespeicherte Deals, Design und Sprache liegen in Room / DataStore oder localStorage."
                ),
                quip = t(
                    lang,
                    "Очистили дані додатка — і чисто, як після весняного прибирання.",
                    "Очистили данные приложения — и чисто, как после уборки.",
                    "Clear app data and it's sparkling clean.",
                    "App-Daten löschen — und alles ist blitzsauber."
                )
            ),
            LegalCardData(
                emoji = "\uD83D\uDC8C",
                title = t(lang, "2. Добровільні контакти", "2. Добровольные контакты", "2. Voluntary info", "2. Freiwillige Angaben"),
                body = t(
                    lang,
                    "Коли ви самі надсилаєте відгук чи входите через Google, дані використовуються тільки для відповіді, хмарних сповіщень та захисту від спаму.",
                    "Когда вы сами отправляете отзыв или входите через Google, данные используются только для ответа, уведомлений и защиты от спама.",
                    "Feedback contacts or Google Sign-In are used strictly to reply, send opted-in alerts and block spam.",
                    "Feedback-Kontakte oder Google-Login nutzen wir nur für Antworten, Benachrichtigungen und Spamschutz."
                )
            ),
            LegalCardData(
                emoji = "\uD83C\uDF6A",
                title = t(lang, "3. Google AdMob та AdSense", "3. Google AdMob и AdSense", "3. Google AdMob & AdSense", "3. Google AdMob & AdSense"),
                body = t(
                    lang,
                    "Використовуються для показу акуратної реклами (ідентифікатор видавця: ca-pub-9602366387367665). Персоналізовану рекламу можна вимкнути в налаштуваннях Google.",
                    "Используются для показа аккуратной рекламы (ID издателя: ca-pub-9602366387367665). Персонализацию можно отключить в настройках Google.",
                    "Used for gentle ads (Publisher ID: ca-pub-9602366387367665). You can disable personalized ads in Google settings.",
                    "Für dezente Werbung (Publisher-ID: ca-pub-9602366387367665). Personalisierung lässt sich bei Google deaktivieren."
                )
            ),
            LegalCardData(
                emoji = "\uD83E\uDDF9",
                title = t(lang, "4. Ваше право «бути забутим»", "4. Ваше право «быть забытым»", "4. Delete anytime", "4. Recht auf Löschung"),
                body = t(
                    lang,
                    "Напишіть на waveyaro@gmail.com з темою «Мої дані» — ми відповімо особисто й видалимо ваше звернення або дані за законом України та принципами GDPR.",
                    "Напишите на waveyaro@gmail.com с темой «Мои данные» — мы ответим лично и удалим обращение или данные по закону и принципам GDPR.",
                    "Email waveyaro@gmail.com with subject \"My data\" and we'll promptly show or delete your records under applicable privacy laws.",
                    "Schreib an waveyaro@gmail.com mit „Meine Daten“ — wir geben Auskunft oder löschen deine Angaben."
                ),
                quip = t(
                    lang,
                    "Жодних квестів у 12 етапів: один короткий лист і готово.",
                    "Никаких квестов в 12 этапов: одно короткое письмо и готово.",
                    "One short email, zero bureaucratic side-quests.",
                    "Eine kurze E-Mail, kein Papierkrieg."
                )
            )
        )
    )

    LegalDocType.PRIVACY -> LegalPageContent(
        badge = t(
            lang,
            "Privacy Policy • коротко й прозоро",
            "Privacy Policy • кратко и прозрачно",
            "Privacy Policy • clear & honest",
            "Datenschutz • klar & transparent"
        ),
        heroTitle = t(
            lang,
            "Політика конфіденційності",
            "Политика конфиденциальности",
            "Privacy Policy",
            "Datenschutzerklärung"
        ),
        heroSubtitle = t(
            lang,
            "Публічний опис роботи з cookie, рекламою Google і партнерськими посиланнями для yahalyva.pp.ua та додатка.",
            "Публичное описание работы с cookie, рекламой Google и партнёрскими ссылками для yahalyva.pp.ua и приложения.",
            "Public summary of cookies, Google ads and affiliate links for yahalyva.pp.ua and the Android app.",
            "Öffentliche Infos zu Cookies, Google-Werbung und Partnerlinks für yahalyva.pp.ua und die App."
        ),
        tldrTitle = t(
            lang,
            "Публічний ID видавця — не секрет",
            "Публичный ID издателя — не секрет",
            "Publisher ID is public by design",
            "Publisher-ID ist öffentlich"
        ),
        tldrBody = t(
            lang,
            "Ідентифікатор ca-pub-9602366387367665 відкрито публікується в ads.txt та політиці сайту — так Google підтверджує, що реклама належить саме нам.",
            "Идентификатор ca-pub-9602366387367665 открыто публикуется в ads.txt и политике сайта — так Google подтверждает, что реклама принадлежит именно нам.",
            "ca-pub-9602366387367665 is intentionally public in ads.txt and here so Google can verify our publisher ownership.",
            "ca-pub-9602366387367665 ist bewusst öffentlich in ads.txt und hier sichtbar, damit Google die Eigentümerschaft prüft."
        ),
        cards = listOf(
            LegalCardData(
                emoji = "\uD83D\uDD10",
                title = t(lang, "1. Які дані ми обробляємо", "1. Какие данные обрабатываются", "1. Data we handle", "1. Verarbeitete Daten"),
                body = t(
                    lang,
                    "Скарбничка, тема та мова зберігаються на вашому пристрої. Дані форми зворотного зв’язку використовуються лише для відповіді та захисту від спаму.",
                    "Копилка, тема и язык хранятся на вашем устройстве. Данные формы обратной связи используются только для ответа и защиты от спама.",
                    "Bookmarks, theme and language stay local. Feedback form info is only used to respond and prevent spam.",
                    "Merkliste, Design und Sprache bleiben lokal. Feedback-Angaben dienen nur zur Antwort und gegen Spam."
                )
            ),
            LegalCardData(
                emoji = "\uD83C\uDF10",
                title = t(lang, "2. Google AdSense & cookie", "2. Google AdSense и cookie", "2. Google AdSense & cookies", "2. Google AdSense & Cookies"),
                body = t(
                    lang,
                    "Google використовує рекламні cookie та ідентифікатори для показу оголошень. Персоналізацію завжди можна вимкнути на adssettings.google.com.",
                    "Google использует рекламные cookie и идентификаторы для показа объявлений. Персонализацию можно выключить на adssettings.google.com.",
                    "Google uses ad cookies and identifiers to serve ads. Manage personalization anytime at adssettings.google.com.",
                    "Google nutzt Werbe-Cookies. Personalisierung kannst du jederzeit unter adssettings.google.com abschalten."
                )
            ),
            // Microsoft Clarity disclosure (rollback 13-52)
            LegalCardData(
                emoji = "\uD83D\uDCCA",
                title = t(lang, "3. Аналітика зручності (Microsoft Clarity)", "3. Аналитика удобства (Microsoft Clarity)", "3. UX Analytics (Microsoft Clarity)", "3. Nutzungsanalyse (Microsoft Clarity)"),
                body = t(
                    lang,
                    "На сайті та в додатку використовується Microsoft Clarity для теплових карт і знеособленої аналітики взаємодій. Поля введення та конфіденційні дані автоматично маскуються.",
                    "На сайте и в приложении используется Microsoft Clarity для тепловых карт и обезличенной аналитики взаимодействий. Поля ввода и личные данные автоматически маскируются.",
                    "Both the website and app use Microsoft Clarity for heatmaps and anonymized interaction analytics. Input fields and sensitive content are masked automatically.",
                    "Website und App nutzen Microsoft Clarity für Heatmaps und anonymisierte Interaktionsanalysen. Eingabefelder und sensible Inhalte werden automatisch maskiert."
                )
            ),
            LegalCardData(
                emoji = "\uD83D\uDD17",
                title = t(lang, "4. Партнерські переходи", "4. Партнёрские переходы", "4. Affiliate links", "4. Partnerlinks"),
                body = t(
                    lang,
                    "Деякі посилання ведуть на магазини та CPA-мережі. На їхніх сторінках діють власні політики конфіденційності.",
                    "Некоторые ссылки ведут на магазины и CPA-сети. На их страницах действуют собственные политики конфиденциальности.",
                    "Some links lead to partner shops and CPA networks governed by their own privacy policies.",
                    "Manche Links führen zu Partnershops mit eigenen Datenschutzrichtlinien."
                )
            ),
            LegalCardData(
                emoji = "\uD83D\uDCE7",
                title = t(lang, "5. Контакт і видалення", "5. Контакт и удаление", "5. Contact & deletion", "5. Kontakt & Löschung"),
                body = t(
                    lang,
                    "З усіх питань приватності пишіть на waveyaro@gmail.com — відповідаємо без роботів.",
                    "По всем вопросам приватности пишите на waveyaro@gmail.com — отвечаем без роботов.",
                    "For any privacy request, email waveyaro@gmail.com — real humans reply.",
                    "Bei Datenschutzfragen schreib an waveyaro@gmail.com — echte Menschen antworten."
                )
            )
        )
    )

    LegalDocType.COPYRIGHT -> LegalPageContent(
        badge = t(
            lang,
            "Авторські права • без засинання",
            "Авторские права • без засыпания",
            "Copyright • zero boredom",
            "Urheberrecht • ohne Gähnen"
        ),
        heroTitle = t(
            lang,
            "Хто тут автор і чому Ctrl+C у відпустці ⚡",
            "Кто тут автор и почему Ctrl+C в отпуске ⚡",
            "Who owns what (and why Ctrl+C is on vacation) ⚡",
            "Wem gehört was (und warum Copy-Paste Pause hat) ⚡"
        ),
        heroSubtitle = t(
            lang,
            "Скріншоти й ручне копіювання закриті для гостей (в адмінці — все відкрито). А якщо сфотографувати чи показати ШІ — водяний знак yahalyva.pp.ua усе одно в кадрі.",
            "Скриншоты и ручное копирование закрыты для гостей (в админке — всё открыто). А если сфоткать или показать ИИ — водяной знак yahalyva.pp.ua всё равно в кадре.",
            "Screenshots and manual copy are locked for guests (unlocked for Admin). Even a camera photo or AI scan keeps our yahalyva.pp.ua watermark.",
            "Screenshots und manuelles Kopieren sind für Gäste gesperrt (im Admin offen). Selbst Fotos behalten das yahalyva.pp.ua-Wasserzeichen."
        ),
        tldrTitle = t(
            lang,
            "Коротко для тих, у кого палець уже на Ctrl+C",
            "Коротко для тех, кто уже тянется к Ctrl+C",
            "TL;DR before you hit Ctrl+C",
            "Kurz gesagt vor dem Kopieren"
        ),
        tldrBody = t(
            lang,
            "Промокод береться через кнопку (це відкрито всім і чисто!). Поділитися з другом — хоч двічі! А репост на сайтах — лише з активним посиланням https://yahalyva.pp.ua/.",
            "Промокод берётся кнопкой (открыто всем и чисто!). Скинуть другу — хоть дважды! А репост на сайтах — только с активной ссылкой https://yahalyva.pp.ua/.",
            "Promo-code buttons work cleanly for everyone. Share with friends anytime! Reposting on sites requires an active link to https://yahalyva.pp.ua/.",
            "Gutscheincode-Buttons funktionieren für alle. Auf Websites nur mit aktivem Link zu https://yahalyva.pp.ua/."
        ),
        cards = listOf(
            LegalCardData(
                emoji = "\uD83D\uDC51",
                title = t(lang, "1. Що належить саме нам", "1. Что принадлежит именно нам", "1. What belongs to us", "1. Was uns gehört"),
                body = t(
                    lang,
                    "Дизайн, логотип YaHalyava, жарти в шапці, тексти, добірки та код сайту й додатка належать Yarovoy Studio. Зроблено руками, кавою і легким недосипом.",
                    "Дизайн, логотип YaHalyava, шутки в шапке, тексты, подборки и код сайта и приложения принадлежат Yarovoy Studio.",
                    "Design, YaHalyava logo, jokes, copy, collections and code belong to Yarovoy Studio — brewed with coffee and care.",
                    "Design, Logo, Witze, Texte, Sammlungen und Code gehören Yarovoy Studio."
                ),
                quip = t(
                    lang,
                    "Надихатися — ок, винести диван разом із наклейкою — не ок.",
                    "Вдохновляться — ок, вынести диван вместе с наклейкой — не ок.",
                    "Borrow inspiration — yes. Walk out with the couch — no.",
                    "Inspiration holen — ja. Das Sofa mitnehmen — nein."
                )
            ),
            LegalCardData(
                emoji = "\u2702\uFE0F",
                title = t(lang, "2. Репости по-людськи", "2. Репосты по-человечески", "2. Fair reposting", "2. Faires Teilen"),
                body = t(
                    lang,
                    "При публікації на інших ресурсах зберігайте первинний сенс, згадку YaHalyava та ставте пряме активне посилання на https://yahalyva.pp.ua.",
                    "При публикации на других ресурсах сохраняйте смысл, упоминание YaHalyava и ставьте прямую активную ссылку на https://yahalyva.pp.ua.",
                    "When reposting elsewhere, keep the meaning intact, credit YaHalyava and add an active link to https://yahalyva.pp.ua.",
                    "Beim Teilen auf anderen Seiten bitte unverändert lassen, YaHalyava nennen und aktiv auf https://yahalyva.pp.ua verlinken."
                )
            ),
            LegalCardData(
                emoji = "\uD83E\uDD16",
                title = t(lang, "3. Парсерам і клонам", "3. Парсерам и клонам", "3. No scraping bots", "3. Keine Scraping-Bots"),
                body = t(
                    lang,
                    "Автоматичний збір карток, банерів і посилань або створення сайтів-близнюків без письмового дозволу заборонені.",
                    "Автоматический сбор карточек, баннеров и ссылок или создание клонов без письменного разрешения запрещены.",
                    "Automated scraping of deals, banners or links and clone apps/sites without written permission are prohibited.",
                    "Automatisiertes Auslesen von Deals/Bildern und Klon-Seiten sind ohne schriftliche Erlaubnis verboten."
                ),
                quip = t(
                    lang,
                    "Бот, що стукає швидше за касира на Чорну п’ятницю, йде в бан сам.",
                    "Бот, который стучится быстрее кассира в Чёрную пятницу, уходит в бан сам.",
                    "Bots knocking faster than Black Friday shoppers ban themselves.",
                    "Bots auf Black-Friday-Tempo fliegen automatisch raus."
                )
            ),
            LegalCardData(
                emoji = "\uD83C\uDFF7\uFE0F",
                title = t(lang, "4. Чужі бренди та «Ой, це моє!»", "4. Чужие бренды и «Ой, это моё!»", "4. Trademarks & takedowns", "4. Marken & Hinweise"),
                body = t(
                    lang,
                    "Назви брендів і промо-картинки належать їхнім власникам — ми згадуємо їх лише для інформування про акцію. Правовласникам достатньо написати на waveyaro@gmail.com: усе виправимо або приберемо без судів і драм.",
                    "Названия брендов и промо-картинки принадлежат их владельцам. Правообладателям достаточно написать на waveyaro@gmail.com — оперативно поправим или уберём без драм.",
                    "Brand names and promo visuals belong to their owners. Rightsholders can email waveyaro@gmail.com for quick updates or removal.",
                    "Markennamen und Aktionsbilder gehören den jeweiligen Inhabern. Rechteinhaber erreichen uns unter waveyaro@gmail.com."
                )
            )
        )
    )
}
