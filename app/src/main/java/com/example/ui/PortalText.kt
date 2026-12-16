package com.example.ui

import com.example.data.model.PortalLanguage

object PortalText {
    fun tr(
        lang: PortalLanguage,
        uk: String,
        de: String,
        en: String,
        he: String,
        fr: String,
        ru: String
    ): String = when (lang) {
        PortalLanguage.UK -> uk
        PortalLanguage.DE -> de
        PortalLanguage.EN -> en
        PortalLanguage.HE -> he
        PortalLanguage.FR -> fr
        PortalLanguage.RU -> ru
    }

    fun brandWorldTagline(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.UK -> "світ халяви"
        PortalLanguage.DE -> "Gratis-Welt"
        PortalLanguage.EN -> "world of freebies"
        PortalLanguage.HE -> "עולם החינם"
        PortalLanguage.FR -> "monde du gratuit"
        PortalLanguage.RU -> "мир халявы"
    }

    fun brandMotoTagline(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.UK -> "ШАРА • СМІХ • ПРИЗИ 🇺🇦"
        PortalLanguage.DE -> "GRATIS • DEALS • HUMOR"
        PortalLanguage.EN -> "FREEBIES • DEALS • HUMOR"
        PortalLanguage.HE -> "חינם • מבצעים • הומור"
        PortalLanguage.FR -> "GRATUIT • BONS PLANS • RIRE"
        PortalLanguage.RU -> "ХАЛЯВА • ЮМОР • ПРИЗЫ"
    }

    fun adPromoBannerCopy(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.UK ->
            "😂 ТУТ МОГЛА БУТИ ВАША РЕКЛАМА!\nАле ви ще думаєте…\nА конкуренти вже рекламуються! 🤣\nНе гальмуй — замовляй! YaHalyava"
        PortalLanguage.DE ->
            "😂 HIER KÖNNTE IHRE WERBUNG STEHEN!\nWährend Sie noch überlegen…\nwerben Ihre Konkurrenten bereits! 🤣\nNicht zögern — jetzt buchen! YaHalyava"
        PortalLanguage.EN ->
            "😂 YOUR AD COULD BE RIGHT HERE!\nWhile you're still thinking…\nyour competitors are already advertising! 🤣\nDon't wait — order now! YaHalyava"
        PortalLanguage.HE ->
            "😂 כאן יכולה להיות הפרסומת שלכם!\nבזמן שאתם עדיין חושבים…\nהמתחרים כבר מפרסמים! 🤣\nאל תתעכבו — הזמינו עכשיו! YaHalyava"
        PortalLanguage.FR ->
            "😂 VOTRE PUB POURRAIT ÊTRE ICI !\nPendant que vous hésitez encore…\nvos concurrents font déjà leur pub ! 🤣\nNe tardez pas — commandez ! YaHalyava"
        PortalLanguage.RU ->
            "😂 ТУТ МОГЛА БЫТЬ ВАША РЕКЛАМА!\nНо вы всё ещё думаете…\nА конкуренты уже рекламируются! 🤣\nНе тормози — заказывай! YaHalyava"
    }

    fun jokes(lang: PortalLanguage): List<Pair<String, String>> = when (lang) {
        PortalLanguage.UK -> listOf(
            "Мудрість Козака 🇺🇦" to "Безкоштовний сир буває не лише в мишоловці — інколи він з доставкою поштою, промокодом і кешбеком на пампушки!",
            "Порада від Кума 😎" to "Хто вранці промокод знайшов — у того й борщ наваристіший, і кава безкоштовна, і сусід заздрить мовчки!",
            "Філософія Шари ⚡" to "Знижка 100% — це коли гаманець спить спокійно, як кіт на печі, а кур'єр вже біжить під двері.",
            "Секрет Гетьмана 🔥" to "Сусід купив за повну ціну, а ти через YaHalyava взяв за так. Хто тут головний економіст на районі?",
            "Вареничний Дзен 🥟" to "Шара без ліміту, як бабусині вареники зі сметаною: скільки не бери, а ще одна порція завжди знайдеться!",
            "Козацький Лайфхак 💪" to "Справжній козак платить лише за те, що не роздають безкоштовно на YaHalyava — тобто майже ні за що!",
            "Сигнал Тривоги Позитиву 🎺" to "Увага! Зафіксовано гостре падіння цін до нуля! Терміново хапайте промокод, поки конкуренти ще сплять!",
            "Секрет Тещі 😂" to "Навіть теща схвалює, коли приносиш додому подарунковий бокс за 0 грн і ще й зі знижкою на наступний!",
            "Кавовий Батальйон ☕" to "Ранок починається не з будильника, а з безкоштовного еспресо, виловленого в YaHalyava!",
            "Головне Правило 🌻" to "Як казав мудрий дядько Тарас: халява — справа тонка, але з українським гумором вона смачніша вдвічі!"
        )
        PortalLanguage.DE -> listOf(
            "Ukrainischer Humor 🇺🇦" to "Gratis schmeckt besser als ein Doppel-Espresso und frischer Borschtsch am Montagmorgen!",
            "Kums Spar-Weisheit 😎" to "Wer den Gutschein zuerst schnappt, lacht lauter als der Nachbar beim Vollpreis!",
            "Gratis-Philosophie ⚡" to "100 % Rabatt bedeutet: Der Geldbeutel macht Urlaub, während der Paketbote sprintet.",
            "Kozak-Strategie 🔥" to "Warum voll bezahlen, wenn es auf YaHalyava Gratisproben mit echtem Herz gibt?",
            "Varenyky-Zen 🥟" to "Echte Schnäppchen sind wie Omas Teigtaschen: Man kann einfach nie genug davon haben!",
            "Schnäppchen-Alarm 🎺" to "Achtung! Preise auf null gefallen — schnappen Sie zu, bevor die Konkurrenz aufwacht!",
            "Kaffee-Taktik ☕" to "Der beste Morgen beginnt mit einem kostenlosen Kaffee-Testpaket direkt im Briefkasten!",
            "Goldene Regel 🌻" to "Mit einer Prise ukrainischem Humor spart man gleich doppelt so fröhlich!"
        )
        PortalLanguage.EN -> listOf(
            "Ukrainian Humor 🇺🇦" to "Freebies taste even better than grandma's hot borscht with garlic pampushky on a chilly Monday!",
            "Smart Wisdom 😎" to "He who grabs the promo code first laughs loudest while the neighbor still checks full prices.",
            "Zero-Cost Zen ⚡" to "100% off means your wallet naps peacefully like a cat by the stove while the courier sprints!",
            "Kozak Secret 🔥" to "Why pay retail when YaHalyava drops free samples faster than you can brew espresso?",
            "Varenyky Law 🥟" to "Good deals are like homemade dumplings — one plate is never enough!",
            "Promo Alert 🎺" to "Breaking news: Prices have crashed to zero! Grab your code before your competitors wake up!",
            "Coffee Squad ☕" to "Mornings hit different when your coffee box arrived with a 100% freebie code.",
            "Golden Rule 🌻" to "Even the strictest mother-in-law smiles when you score a luxury gift box for $0!"
        )
        PortalLanguage.HE -> listOf(
            "הומור אוקראיני 🇺🇦" to "חינם טעים יותר מקפה כפול ובורשט חם ביום ראשון בבוקר!",
            "חוכמת המבצעים 😎" to "מי שתופס את הקופון ראשון — הארנק שלו נח והחיוך שלו ענק.",
            "פילוסופיית חינם ⚡" to "100% הנחה זה כשהארנק בחופשה והשליח כבר בדלת.",
            "סוד הקוזאקים 🔥" to "למה לשלם מחיר מלא כשאפשר לחטוף מתנות חינם ב-YaHalyava?",
            "חוק הוורניקי 🥟" to "מבצעים טובים הם כמו כיסונים של סבתא — תמיד יש מקום לעוד אחד!",
            "התראת הנחה 🎺" to "שימו לב: המחירים צנחו לאפס! חטפו את ההטבה לפני שהמתחרים יתעוררו!",
            "צוות הקפה ☕" to "הבוקר נראה אחרת כשקופסת הקפה הגיעה בחינם לגמרי.",
            "כלל הזהב 🌻" to "עם הומור אוקראיני חם, כל חיסכון מרגיש כמו ניצחון מתוק!"
        )
        PortalLanguage.FR -> listOf(
            "Humour Ukrainien 🇺🇦" to "Le gratuit a meilleur goût qu'un double espresso et un bon bortsch chaud le lundi matin !",
            "Sagesse du Compère 😎" to "Celui qui attrape le code promo en premier rit plus fort que son voisin.",
            "Zen 100 % Gratuit ⚡" to "Zéro euro dépensé : le portefeuille dort tranquille pendant que le livreur court.",
            "Secret Cosaque 🔥" to "Pourquoi payer plein tarif quand YaHalyava régale avec panache ?",
            "Loi des Varenyky 🥟" to "Les bons plans sont comme les raviolis maison : on en reprend toujours une part !",
            "Alerte Promo 🎺" to "Alerte ! Les prix sont tombés à zéro — foncez avant que vos concurrents ne se réveillent !",
            "Escouade Café ☕" to "La journée démarre mieux avec un coffret café reçu gratuitement.",
            "Règle d'Or 🌻" to "Avec une touche d'humour ukrainien, économiser devient un vrai plaisir !"
        )
        PortalLanguage.RU -> listOf(
            "Мудрость Козака 🇺🇦" to "Бесплатный сыр бывает не только в мышеловке — иногда он приезжает с доставкой, промокодом и кешбэком!",
            "Совет Кума 😎" to "Кто с утра промокод забрал — у того и борщ наваристее, и кофе бесплатный, и сосед завидует!",
            "Философия Халявы ⚡" to "Скидка 100% — это когда кошелёк спит спокойно, как кот на печи, а курьер уже у двери.",
            "Секрет Гетьмана 🔥" to "Сосед купил по полной цене, а ты через YaHalyava взял даром. Кто тут главный стратег?",
            "Вареничный Дзен 🥟" to "Халява, как бабушкины вареники со сметаной: сколько ни возьми — всегда найдётся ещё порция!",
            "Козацкий Лайфхак 💪" to "Настоящий профи платит только за то, что не раздают бесплатно на YaHalyava!",
            "Боевая Тревога Выгоды 🎺" to "Внимание! Зафиксировано резкое падение цен до нуля! Хватай промокод, пока конкуренты спят!",
            "Секрет Тёщи 😂" to "Даже тёща одобряет, когда приносишь домой подарочный бокс за 0 грн и ещё со скидкой!"
        )
    }
}
