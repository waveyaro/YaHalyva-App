package com.example.ui

import com.example.data.model.AdPricingPlanEntity
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage

data class LocalizedDealFields(
    val title: String,
    val summary: String,
    val description: String,
    val expiresAtLabel: String
)

fun localizeExpiryLabel(raw: String, lang: PortalLanguage): String {
    val clean = raw.trim()
    if (clean.isEmpty() || lang == PortalLanguage.UK) return clean
    return when {
        clean.equals("Поки не розгребли", ignoreCase = true) -> PortalText.tr(
            lang,
            uk = "Поки не розгребли",
            de = "Solange der Vorrat reicht",
            en = "While supplies last",
            he = "עד גמר המלאי",
            fr = "Dans la limite des stocks",
            ru = "Пока не разобрали"
        )
        clean.equals("Постійна пропозиція", ignoreCase = true) -> PortalText.tr(
            lang,
            uk = "Постійна пропозиція",
            de = "Dauerangebot",
            en = "Ongoing offer",
            he = "הטבה קבועה",
            fr = "Offre permanente",
            ru = "Постоянное предложение"
        )
        clean.equals("На перевірці", ignoreCase = true) -> PortalText.tr(
            lang,
            uk = "На перевірці",
            de = "In Prüfung",
            en = "Under review",
            he = "בבדיקה",
            fr = "En vérification",
            ru = "На проверке"
        )
        clean.startsWith("Діє до ", ignoreCase = true) -> {
            val rest = clean.removePrefix("Діє до ").trim()
            PortalText.tr(
                lang,
                uk = "Діє до $rest",
                de = "Gültig bis $rest",
                en = "Valid until $rest",
                he = "בתוקף עד $rest",
                fr = "Valable jusqu'au $rest",
                ru = "Действует до $rest"
            )
        }
        clean.startsWith("Набір до ", ignoreCase = true) -> {
            val rest = clean.removePrefix("Набір до ").trim()
            PortalText.tr(
                lang,
                uk = "Набір до $rest",
                de = "Anmeldung bis $rest",
                en = "Sign-up until $rest",
                he = "הרשמה עד $rest",
                fr = "Inscriptions jusqu'au $rest",
                ru = "Набор до $rest"
            )
        }
        clean.startsWith("До ", ignoreCase = true) -> {
            val rest = clean.removePrefix("До ").trim()
            PortalText.tr(
                lang,
                uk = "До $rest",
                de = "Bis $rest",
                en = "Until $rest",
                he = "עד $rest",
                fr = "Jusqu'au $rest",
                ru = "До $rest"
            )
        }
        else -> clean
    }
}

fun DealEntity.localized(language: PortalLanguage): LocalizedDealFields {
    if (language == PortalLanguage.UK) {
        return LocalizedDealFields(
            title = title,
            summary = summary,
            description = description,
            expiresAtLabel = expiresAtLabel
        )
    }

    val exp = localizeExpiryLabel(expiresAtLabel, language)

    return when {
        syncKey == "sponsored_ua_seed_1" -> LocalizedDealFields(
            title = PortalText.tr(
                language,
                uk = title,
                de = "Gratis: Espresso-Set + Pflegebox «Zum Neid der Nachbarn!»",
                en = "Freebie: Espresso set + skincare box \"Envy of the neighborhood!\"",
                he = "חינם: ערכת אספרסו + מארז טיפוח",
                fr = "Gratuit : coffret espresso + soins",
                ru = "На шару: Эспрессо-набор + уход «Чтобы сосед позавидовал!»"
            ),
            summary = PortalText.tr(
                language,
                uk = summary,
                de = "Kostenlose Testbox mit Kaffee und Serum per Post — besser als ein Montagmorgen-Wecker!",
                en = "Free coffee & serum sample box by mail — better than any Monday alarm clock!",
                he = "קופסת התנסות חינמית עם קפה וסרום בדואר — יותר טוב משעון מעורר ביום ראשון!",
                fr = "Coffret test gratuit avec café et sérum par courrier — mieux qu'un réveil le lundi !",
                ru = "Бесплатный тест-бокс с кофе и сывороткой по почте — лучше будильника в понедельник!"
            ),
            description = PortalText.tr(
                language,
                uk = description,
                de = "So sicherst du dir die Gratis-Box:\n1. Tippe unten auf den Aktions-Button.\n2. Fülle das Lieferformular aus (europaweit & Ukraine bei gültiger Adresse).\n3. Bestätige deine E-Mail — und freue dich auf das Paket.\n4. Tipp: Genieße deinen Kaffee mit einem Siegerlächeln!",
                en = "How to claim it for free:\n1. Tap the offer button below.\n2. Fill in the shipping form (Europe & Ukraine where available).\n3. Confirm your email and watch for the parcel.\n4. Pro tip: sip that free espresso like a champion!",
                he = "איך מקבלים בחינם:\n1. לחצו על כפתור המבצע למטה.\n2. מלאו את טופס המשלוח.\n3. אשרו את המייל והמתינו לחבילה.",
                fr = "Comment l'obtenir gratuitement :\n1. Appuyez sur le bouton ci-dessous.\n2. Remplissez le formulaire de livraison.\n3. Confirmez votre e-mail et attendez votre colis.",
                ru = "Как забрать бесплатно:\n1. Нажми кнопку акции ниже.\n2. Заполни форму доставки (работает по Европе и Украине при наличии адреса).\n3. Подтверди email — и жди посылку.\n4. Лайфхак: заваривай кофе с улыбкой победителя!"
            ),
            expiresAtLabel = exp
        )

        syncKey == "sponsored_de_seed_1" -> LocalizedDealFields(
            title = PortalText.tr(
                language,
                uk = title,
                de = "15 € Gutschein + 10 % Cashback — «Für süßes Extra reicht's!»",
                en = "15 EUR voucher + 10% cashback — plenty left for treats!",
                he = "שובר 15 € + 10% קאשבק",
                fr = "Bon de 15 € + 10 % de cashback",
                ru = "15 € Gutschein + 10 % кешбэк «На пампушки хватит!»"
            ),
            summary = PortalText.tr(
                language,
                uk = summary,
                de = "Exklusiver Gutscheincode für Online-Shopping in Deutschland: so jubelt der Geldbeutel!",
                en = "Promo code for online shopping in Germany — save big and keep your wallet happy!",
                he = "קוד קופון לקניות אונליין בגרמניה — חוסכים בגדול!",
                fr = "Code promo exclusif pour le shopping en ligne en Allemagne.",
                ru = "Секретный промокод для онлайн-шопинга в Германии: экономь на корзине легко!"
            ),
            description = PortalText.tr(
                language,
                uk = description,
                de = "So aktivierst du den Rabatt:\n1. Kopiere den Gutscheincode.\n2. Öffne den Partnershop in Deutschland.\n3. Füge den Code im Warenkorb ein — der Preis fällt sofort.",
                en = "How to activate the discount:\n1. Copy the promo code.\n2. Visit the partner store in Germany.\n3. Paste the code at checkout and watch the total drop immediately.",
                he = "איך מפעילים את ההנחה:\n1. מעתיקים את הקוד.\n2. נכנסים לחנות השותפה בגרמניה.\n3. מדביקים את הקוד בקופה.",
                fr = "Comment activer la réduction :\n1. Copiez le code promo.\n2. Rendez-vous chez la boutique partenaire en Allemagne.\n3. Collez le code dans le panier.",
                ru = "Как активировать скидку:\n1. Скопируй промокод.\n2. Перейди в магазин-партнёр в Германии.\n3. Вставь код в корзине — цена упадёт мгновенно."
            ),
            expiresAtLabel = exp
        )

        title.startsWith("Мега-розіграш: 5G-смартфон", ignoreCase = true) -> LocalizedDealFields(
            title = PortalText.tr(
                language,
                uk = title,
                de = "Mega-Gewinnspiel: 5G-Smartphone + Kopfhörer «Ruhe vor Ratschlägen»",
                en = "Mega giveaway: 5G smartphone + noise-canceling headphones",
                he = "הגרלת ענק: סמארטפון 5G + אוזניות",
                fr = "Méga concours : smartphone 5G + casque audio",
                ru = "Мега-розыгрыш: 5G-смартфон + наушники «Шумодав от советов»"
            ),
            summary = PortalText.tr(
                language,
                uk = summary,
                de = "Gewinne ein Smartphone und Top-Kopfhörer für deinen Lieblingsbeat!",
                en = "Win a 5G phone and flagship headphones to enjoy pure beats, not unsolicited advice!",
                he = "זכו בסמארטפון ובאוזניות מעולות!",
                fr = "Gagnez un smartphone 5G et un casque haut de gamme !",
                ru = "Выиграй смартфон и топовые наушники, чтобы слушать только любимый бит!"
            ),
            description = PortalText.tr(
                language,
                uk = description,
                de = "Teilnahmebedingungen:\n1. Ab 18 Jahren und mit guter Laune.\n2. Beantworte die kurze Frage auf der Aktionsseite.\n3. Hinterlasse deine E-Mail für die Gewinnbenachrichtigung.\n4. Auslosung am Monatsende per Zufallsprinzip!",
                en = "How to enter:\n1. Age 18+ and good vibes.\n2. Answer the fun question on the promo page.\n3. Leave your email for prize notification.\n4. Random winner draw at month's end!",
                he = "תנאי השתתפות:\n1. גיל 18+ ומצב רוח טוב.\n2. ענו על השאלה הקצרה.\n3. השאירו מייל להודעה על הזכייה.",
                fr = "Conditions de participation :\n1. 18+ ans et bonne humeur.\n2. Répondez à la question amusante.\n3. Laissez votre e-mail pour le tirage au sort.",
                ru = "Условия участия:\n1. Возраст 18+ и хорошее настроение.\n2. Ответь на шуточный вопрос на странице акции.\n3. Оставь email для уведомления о победе.\n4. Победителя определят рандомом в конце месяца!"
            ),
            expiresAtLabel = exp
        )

        title.startsWith("Produkttest: Новинки для дому", ignoreCase = true) -> LocalizedDealFields(
            title = PortalText.tr(
                language,
                uk = title,
                de = "Produkttest: Haushalts-Neuheiten komplett kostenlos",
                en = "Product test: home gadgets delivered completely free",
                he = "בדיקת מוצרים: חידושים לבית בחינם",
                fr = "Test produit : nouveautés maison gratuites",
                ru = "Produkttest: Новинки для дома без единой копейки"
            ),
            summary = PortalText.tr(
                language,
                uk = summary,
                de = "Teste neue Gadgets kostenlos — schreib ein ehrliches Feedback und behalte das Produkt!",
                en = "Test home gadgets for free — post an honest review and keep the item!",
                he = "נסו גאדג'טים לבית בחינם — כתבו ביקורת כנה והשאירו את המוצר!",
                fr = "Testez des gadgets maison gratuitement — donnez votre avis et gardez-les !",
                ru = "Тестируй гаджеты для дома бесплатно — пиши честный отзыв и оставляй товар себе!"
            ),
            description = PortalText.tr(
                language,
                uk = description,
                de = "So wirst du Produkttester:\n1. Registriere dich im Tester-Club.\n2. Wähle deine Lieblingskategorien.\n3. Erhalte dein Testpaket kostenlos per Post.\n4. Schreibe innerhalb von 14 Tagen ein ehrliches Feedback.",
                en = "Steps to join:\n1. Sign up for the tester club.\n2. Pick categories you like.\n3. Receive your parcel for free.\n4. Write an honest review within 14 days.",
                he = "איך מצטרפים:\n1. נרשמים למועדון הבודקים.\n2. בוחרים קטגוריות.\n3. מקבלים חבילה חינם.\n4. כותבים ביקורת כנה תוך 14 יום.",
                fr = "Comment devenir testeur :\n1. Inscrivez-vous au club.\n2. Choisissez vos catégories.\n3. Recevez votre colis gratuitement.\n4. Donnez votre avis honnête sous 14 jours.",
                ru = "Алгоритм для тестировщика:\n1. Зарегистрируйся в клубе тестеров.\n2. Выбери интересующие категории.\n3. Получи посылку на почту бесплатно.\n4. Напиши честный отзыв за 14 дней."
            ),
            expiresAtLabel = exp
        )

        title.startsWith("YarPrint Style:", ignoreCase = true) -> LocalizedDealFields(
            title = PortalText.tr(
                language,
                uk = title,
                de = "YarPrint Style: Individuelle Hoodies, Shirts & Tassen mit Rabatt",
                en = "YarPrint Style: Custom hoodies, tees & mugs on sale",
                he = "YarPrint Style: קפוצ'ונים, חולצות וספלים בהנחה",
                fr = "YarPrint Style : sweats, t-shirts & mugs personnalisés",
                ru = "YarPrint Style: Кастомные худи, футболки и чашки со скидкой"
            ),
            summary = PortalText.tr(
                language,
                uk = summary,
                de = "Dein Stil: exklusive Prints, patriotische Motive & individueller Druck.",
                en = "Your style here: exclusive prints, custom designs & patriotic collections.",
                he = "הסגנון שלכם: הדפסים בלעדיים ועיצוב אישי.",
                fr = "Votre style ici : imprimés exclusifs et créations sur mesure.",
                ru = "Ваш стиль тут: эксклюзивные принты, патриотические мотивы и индивидуальная печать."
            ),
            description = PortalText.tr(
                language,
                uk = description,
                de = "Verfügbare Artikel:\n• T-Shirts, Hoodies, Sweatshirts & Polos\n• Tassen, Caps, Tote-Bags & Schürzen\n• Individuelle Prints auf Wunsch\n• Website öffnet direkt in deiner gewählten Sprache.",
                en = "Available items:\n• T-shirts, hoodies, sweatshirts & polos\n• Mugs, caps, eco tote bags & aprons\n• Custom prints on request\n• Opens the site directly in your selected language.",
                he = "מה זמין:\n• חולצות, קפוצ'ונים וסווטשירטים\n• ספלים, כובעים ותיקי בד\n• הדפסה בהתאמה אישית",
                fr = "Articles disponibles :\n• T-shirts, hoodies, sweats & polos\n• Mugs, casquettes, tote bags & tabliers\n• Impressions personnalisées",
                ru = "Что доступно:\n• Футболки, худи, свитшоты и поло\n• Чашки, кепки, шопперы и фартуки\n• Индивидуальные принты на заказ\n• Переход на сайт сразу на выбранном языке приложения."
            ),
            expiresAtLabel = exp
        )

        else -> LocalizedDealFields(
            title = title,
            summary = summary,
            description = description,
            expiresAtLabel = exp
        )
    }
}

fun localizeAidBrandName(language: PortalLanguage): String = PortalText.tr(
    language,
    uk = "YaHalyava • Допомога",
    de = "YaHalyava • Hilfe",
    en = "YaHalyava • Aid",
    he = "YaHalyava • סיוע",
    fr = "YaHalyava • Aide",
    ru = "YaHalyava • Помощь"
)

data class LocalizedAdPricingPlan(
    val title: String,
    val description: String
)

fun AdPricingPlanEntity.localized(language: PortalLanguage): LocalizedAdPricingPlan {
    if (language == PortalLanguage.UK) return LocalizedAdPricingPlan(title, description)
    val t = title.lowercase()
    return when {
        t.contains("блискавк") || t.contains("60 хвилин") -> LocalizedAdPricingPlan(
            title = PortalText.tr(
                language,
                uk = title,
                de = "Blitz • 60 Minuten",
                en = "Flash • 60 minutes",
                he = "הבזק • 60 דקות",
                fr = "Flash • 60 minutes",
                ru = "Молния • 60 минут"
            ),
            description = PortalText.tr(
                language,
                uk = description,
                de = "Sofortige Aufmerksamkeit im Top-Banner! Während die Konkurrenz Kaffee trinkt, kennt Sie schon jeder.",
                en = "Instant spotlight in the top portal banner! While competitors sip coffee, everyone already sees you.",
                he = "חשיפה מיידית בבאנר העליון! בזמן שהמתחרים שותים קפה — כולם כבר מכירים אתכם.",
                fr = "Visibilité immédiate dans la bannière haute ! Pendant que la concurrence boit son café, tout le monde vous voit.",
                ru = "Мгновенный всплеск внимания в верхнем баннере! Пока конкуренты пьют кофе — о вас уже знают все."
            )
        )
        t.contains("козацький") || t.contains("24 годин") -> LocalizedAdPricingPlan(
            title = PortalText.tr(
                language,
                uk = title,
                de = "Starter-Boost • 24 Stunden",
                en = "Starter Boost • 24 hours",
                he = "זינוק פתיחה • 24 שעות",
                fr = "Boost Départ • 24 heures",
                ru = "Козацкий старт • 24 часа"
            ),
            description = PortalText.tr(
                language,
                uk = description,
                de = "Native Anzeige direkt im Deal-Feed — Leser klicken schneller als heiße Semmeln weggehen!",
                en = "Native ad right inside the deal feed — readers tap faster than hot giveaways disappear!",
                he = "פרסום טבעי בתוך פיד המבצעים — קליקים מהירים וחשיפה גבוהה!",
                fr = "Publicité native directement dans le fil des bons plans — des clics rapides et naturels !",
                ru = "Нативная реклама прямо в ленте акций — читатели кликают быстрее, чем разбирают горячие пирожки!"
            )
        )
        t.contains("турбо") || t.contains("1 місяць") -> LocalizedAdPricingPlan(
            title = PortalText.tr(
                language,
                uk = title,
                de = "Turbo-Monat • 1 Monat",
                en = "Turbo Month • 1 month",
                he = "חודש טורבו • חודש אחד",
                fr = "Mois Turbo • 1 mois",
                ru = "Турбо-месяц • 1 месяц"
            ),
            description = PortalText.tr(
                language,
                uk = description,
                de = "Ein voller Monat im Portal-Header mit YaHalyava-Branding, Website-Link und Klickstatistik.",
                en = "A full month in the top banner with YaHalyava visibility, website link, and click tracking.",
                he = "חודש מלא בבאנר הראשי עם קישור לאתר וסטטיסטיקת קליקים.",
                fr = "Un mois complet en bannière principale avec lien vers votre site et statistiques de clics.",
                ru = "Полный месяц в шапке портала с логотипом YaHalyava, ссылкой на ваш сайт и статистикой кликов."
            )
        )
        t.contains("гетьман") || t.contains("vip") || t.contains("1 рік") -> LocalizedAdPricingPlan(
            title = PortalText.tr(
                language,
                uk = title,
                de = "VIP-Jahr • 1 Jahr",
                en = "VIP Annual • 1 year",
                he = "VIP שנתי • שנה אחת",
                fr = "VIP Annuel • 1 an",
                ru = "Гетьманский VIP • 1 год"
            ),
            description = PortalText.tr(
                language,
                uk = description,
                de = "Ein Jahr Premium-Platzierung auf allen Deal-Seiten plus Prioritäts-Support von Yarovoy Studio.",
                en = "A full year of premium placement on all deal pages plus priority support from Yarovoy Studio.",
                he = "שנה שלמה של פרסום פרימיום בכל עמודי המבצעים ותמיכה מועדפת מ-Yarovoy Studio.",
                fr = "Une année complète en placement premium sur toutes les pages avec support prioritaire Yarovoy Studio.",
                ru = "Год премиального размещения на всех страницах акций + приоритетная поддержка от Yarovoy Studio."
            )
        )
        else -> LocalizedAdPricingPlan(title, description)
    }
}
