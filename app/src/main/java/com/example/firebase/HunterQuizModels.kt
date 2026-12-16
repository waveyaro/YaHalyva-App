package com.example.firebase

import androidx.annotation.Keep
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class HunterArchetype(
    val key: String,
    val emoji: String,
    val germanTitle: String,
    val badgeLabel: String,
    val germanMotto: String
) {
    SPARFUCHS(
        key = "sparfuchs",
        emoji = "🦊",
        germanTitle = "Der Turbo-Sparfuchs",
        badgeLabel = "Schnäppchen-Fuchs",
        germanMotto = "Kein Cent wird verschenkt — bei 2% Rabatt sprinte ich los!"
    ),
    RABATT_RITTER(
        key = "rabatt_ritter",
        emoji = "🛡️",
        germanTitle = "Ritter vom Rabatt-Orden",
        badgeLabel = "Rabatt-Ritter",
        germanMotto = "Mit Schwert und Kassenbon gegen den gnadenlosen Vollpreis!"
    ),
    GRATIS_GURU(
        key = "gratis_guru",
        emoji = "🧘",
        germanTitle = "Großmeister der Gratis-Proben",
        badgeLabel = "Gratis-Guru",
        germanMotto = "Wer 0,00 € zahlt, erreicht wahre innere Erleuchtung."
    ),
    SCHNAEPPCHEN_NINJA(
        key = "schnaeppchen_ninja",
        emoji = "🥷",
        germanTitle = "Mitternachts-Schnäppchen-Ninja",
        badgeLabel = "Deal-Ninja",
        germanMotto = "Um 03:14 Uhr leise zugeschlagen, bevor der Warenkorb abkühlt."
    ),
    GUTSCHEIN_GRAF(
        key = "gutschein_graf",
        emoji = "🎩",
        germanTitle = "Graf von Gutschein & Kaffeebon",
        badgeLabel = "Gutschein-Graf",
        germanMotto = "Ohne Coupon-Code und Treuepunkte verlasse ich das Haus nie."
    );

    fun localizedSubtitle(language: PortalLanguage): String = when (this) {
        SPARFUCHS -> PortalText.tr(
            language,
            uk = "Турбо-Лис Економії — чує знижку за три квартали!",
            de = "Wittert jeden Prozentpunkt schon aus drei Kilometern Entfernung!",
            en = "Turbo Savings Fox — sniffs out a 2% markdown from three blocks away!",
            he = "שועל החיסכון — מריח הנחה של 2% ממרחק של שלושה רחובות!",
            fr = "Renard Turbo des Promos — repère la moindre réduction à l'odeur !",
            ru = "Турбо-Лис Экономии — чует скидку за три квартала!"
        )
        RABATT_RITTER -> PortalText.tr(
            language,
            uk = "Лицар Ордену Знижок — сміливо стоїть у черзі за кешбеком!",
            de = "Kämpft tapfer gegen überteuerte UVPs und verteidigt das Haushaltsbudget!",
            en = "Knight of the Discount Order — bravely duels full retail prices!",
            he = "אביר מסדר ההנחות — נלחם באומץ במחיר המלא!",
            fr = "Chevalier de l'Ordre du Rabais — pourfendeur des prix pleins !",
            ru = "Рыцарь Ордена Скидок — отважно сражается с полной ценой!"
        )
        GRATIS_GURU -> PortalText.tr(
            language,
            uk = "Гросмейстер Безкоштовних Пробників — майстер дзен-шари!",
            de = "Meditiert über 0,00-€-Deals und sammelt Gratisproben wie Kunstwerke.",
            en = "Grandmaster of Free Samples — achieves inner peace at €0.00!",
            he = "מאסטר הדוגמיות החינמיות — מוצא שלווה פנימית ב-0.00 €!",
            fr = "Grand Maître des Échantillons — atteint le nirvana à 0,00 € !",
            ru = "Гроссмейстер Бесплатных Пробников — постиг дзен цены 0,00 €!"
        )
        SCHNAEPPCHEN_NINJA -> PortalText.tr(
            language,
            uk = "Опівнічний Ніндзя Розпродажів — ловить флеш-акції за 0.4 сек!",
            de = "Schlägt blitzschnell bei Flash-Sales zu, wenn alle anderen schon schlafen.",
            en = "Midnight Bargain Ninja — snags flash deals in 0.4 seconds flat!",
            he = "נינג'ת המבצעים של חצות — תופס דילים מהירים ב-0.4 שניות!",
            fr = "Ninja des Ventes Flash — frappe à minuit avant la rupture de stock !",
            ru = "Полуночный Ниндзя Скидок — выхватывает флеш-акции за 0.4 секунды!"
        )
        GUTSCHEIN_GRAF -> PortalText.tr(
            language,
            uk = "Граф Купонів і Кавових Бонусів — аристократ промокодів!",
            de = "Kommt niemals ohne drei gestapelte Gutscheine und Gratis-Kaffee an die Kasse.",
            en = "Count of Coupons & Coffee Vouchers — true aristocracy of promo codes!",
            he = "רוזן הקופונים וכרטיסיות הקפה — האצולה של קודי ההנחה!",
            fr = "Comte des Bons d'Achat — l'aristocratie du code promo et du café offert !",
            ru = "Граф Купонов и Кофейных Бонов — аристократ промокодов!"
        )
    }

    fun localizedPlayfulAnalysis(language: PortalLanguage): String = when (this) {
        SPARFUCHS -> PortalText.tr(
            language,
            uk = "Ти не просто купуєш — ти проводиш спецоперацію з порівнянням цін у 4 вкладках і додатковим кешбеком. Продавці пошепки кличуть тебе 'der Sparfuchs'!",
            de = "Du vergleichst vier Tabs gleichzeitig, kombinierst Cashback und lächelst stolz über gesparte 1,49 €. Ein echter deutscher Turbo-Sparfuchs!",
            en = "You compare prices across 4 tabs, stack cashback on top, and celebrate saving €1.49 like winning the lottery. Pure Sparfuchs energy!",
            he = "אתה משווה מחירים ב-4 כרטיסיות במקביל, מוסיף קאשבק וחוגג חיסכון של 1.49 € כאילו זכית בלוטו!",
            fr = "Tu compares 4 onglets en même temps, ajoutes du cashback et célèbres 1,49 € d'économie comme un jackpot !",
            ru = "Ты сравниваешь цены в 4 вкладках, добавляешь кэшбэк и радуешься сэкономленным 1,49 € как джекпоту!"
        )
        RABATT_RITTER -> PortalText.tr(
            language,
            uk = "Жодна «звичайна ціна» не пройде повз твій щит! У твоєму гаманці порядок, у голові — календар розпродажів, а в серці — честь мисливця за шарою.",
            de = "Kein überteuertes Preisschild überlebt deinen prüfenden Blick! Mit Kassenbon-Schild und Preiswecker verteidigst du jede Münze.",
            en = "No inflated price tag survives your inspection! Armed with your receipt shield and price tracker, you defend every coin with honor.",
            he = "אף תג מחיר מנופח לא שורד את הבדיקה שלך! חמוש בקבלות ובהתראות מחיר, אתה מגן על כל מטבע!",
            fr = "Aucun prix gonflé ne survit à ton inspection ! Armé de ton bouclier de tickets de caisse, tu défends chaque centime.",
            ru = "Ни один завышенный ценник не пройдёт мимо твоего щита! Вооружившись чеком и трекером цен, ты защищаешь каждую монету."
        )
        GRATIS_GURU -> PortalText.tr(
            language,
            uk = "Навіщо платити, якщо існує слово «Gratis»? Твоя поштова скринька регулярно отримує пробники парфумів, кави та стікери абсолютно безкоштовно.",
            de = "Warum bezahlen, wenn irgendwo 'Gratis testen' steht? Dein Briefkasten kennt jede kostenlose Probe zwischen Hamburg, Wien und Kiew.",
            en = "Why pay when 'Gratis testen' exists? Your mailbox is a VIP lounge for free coffee samples, stickers, and surprise parcels.",
            he = "למה לשלם כשאפשר לקבל 'Gratis'? תיבת הדואר שלך היא טרקלין VIP לדוגמיות קפה, מדבקות ומתנות חינם!",
            fr = "Pourquoi payer quand il existe des offres 100% gratuites ? Ta boîte aux lettres adore les échantillons et cadeaux !",
            ru = "Зачем платить, если где-то написано «Gratis»? Твой почтовый ящик регулярно получает бесплатные пробники и сюрпризы!"
        )
        SCHNAEPPCHEN_NINJA -> PortalText.tr(
            language,
            uk = "Поки всі сплять, ти безшумно забираєш останній товар зі знижкою -85% і зникаєш у темряві з підтвердженням замовлення.",
            de = "Während alle schlafen, schnappst du dir lautlos das letzte Blitzangebot mit -85% und verschwindest samt Bestellbestätigung in der Nacht.",
            en = "While everyone else sleeps, you silently claim the final -85% lightning deal and vanish into the night with the confirmation screen.",
            he = "בזמן שכולם ישנים, אתה תופס בשקט את המוצר האחרון ב-85% הנחה ונעלם אל תוך הלילה עם אישור ההזמנה.",
            fr = "Pendant que tout le monde dort, tu attrapes silencieusement la dernière vente flash à -85% et disparais dans la nuit.",
            ru = "Пока все спят, ты бесшумно забираешь последний лот со скидкой -85% и растворяешься в ночи с подтверждением заказа."
        )
        GUTSCHEIN_GRAF -> PortalText.tr(
            language,
            uk = "Твоя суперсила — знайти секретний промокод навіть там, де немає поля для промокоду, та перетворити безкоштовну каву на королівський ритуал.",
            de = "Deine Superkraft: Einen Gutscheincode finden, selbst wenn kein Eingabefeld sichtbar ist, und den Gratis-Kaffee wie ein Adeliger genießen.",
            en = "Your superpower: uncovering a secret promo code where none seemed to exist, and sipping free loyalty coffee like royalty.",
            he = "כוח העל שלך: למצוא קוד קופון סודי גם איפה שאין שדה קופון, וללגום קפה חינם כמו אצולה.",
            fr = "Ton super-pouvoir : dénicher un code promo secret là où personne n'en voyait et savourer ton café offert comme un roi.",
            ru = "Твоя суперсила: найти секретный промокод даже там, где нет поля ввода, и наслаждаться бесплатным кофе по-королевски."
        )
    }

    companion object {
        fun fromKey(key: String?): HunterArchetype? =
            entries.firstOrNull { it.key == key }
    }
}

@Keep
@IgnoreExtraProperties
data class HunterBadgeProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val archetypeKey: String = "",
    val germanTitle: String = "",
    val badgeLabel: String = "",
    val badgeEmoji: String = "",
    val germanMotto: String = "",
    val timesEarned: Long = 1L,
    val equipped: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class HunterQuizOption(
    val id: String,
    val emoji: String,
    val label: (PortalLanguage) -> String,
    val weights: Map<HunterArchetype, Int>
)

data class HunterQuizQuestion(
    val id: Int,
    val prompt: (PortalLanguage) -> String,
    val options: List<HunterQuizOption>
)

object HunterQuizCatalog {
    val questions: List<HunterQuizQuestion> = listOf(
        HunterQuizQuestion(
            id = 1,
            prompt = { lang ->
                PortalText.tr(
                    lang,
                    uk = "Бачиш наліпку «GRATIS / -70%» у вітрині. Твоя перша дія?",
                    de = "Du siehst ein riesiges „GRATIS / -70%“-Schild im Schaufenster. Erste Reaktion?",
                    en = "You spot a giant \"GRATIS / -70%\" sign in the window. First instinct?",
                    he = "ראית שלט ענק \"GRATIS / -70%\" בחלון הראווה. מה התגובה הראשונה שלך?",
                    fr = "Tu vois une affiche géante « GRATIS / -70% » en vitrine. Premier réflexe ?",
                    ru = "Видишь наклейку «GRATIS / -70%» на витрине. Твоё первое действие?"
                )
            },
            options = listOf(
                HunterQuizOption(
                    id = "q1_a",
                    emoji = "🦊",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Миттєво рахую ціну за грам і перевіряю в трьох додатках",
                            de = "Sofort Grundpreis pro 100g ausrechnen und 3 Apps checken",
                            en = "Instantly calculate price-per-gram and check 3 comparison apps",
                            he = "מחשב מיד מחיר ל-100 גרם ובודק ב-3 אפליקציות השוואה",
                            fr = "Calculer le prix au kilo et vérifier dans 3 applis de comparaison",
                            ru = "Мгновенно считаю цену за 100г и сверяю в 3 приложениях"
                        )
                    },
                    weights = mapOf(HunterArchetype.SPARFUCHS to 3, HunterArchetype.RABATT_RITTER to 1)
                ),
                HunterQuizOption(
                    id = "q1_b",
                    emoji = "🧘",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Спочатку беру все, де ціна рівно 0.00 €, а далі подивлюсь",
                            de = "Erstmal alles einsammeln, was exakt 0,00 € kostet",
                            en = "Calmly grab everything marked exactly €0.00 first",
                            he = "אוסף ברוגע כל מה שמסומן ב-0.00 € ורק אז חושב",
                            fr = "Prendre d'abord tout ce qui coûte exactement 0,00 €",
                            ru = "Сначала спокойно забираю всё, где цена ровно 0,00 €"
                        )
                    },
                    weights = mapOf(HunterArchetype.GRATIS_GURU to 3, HunterArchetype.GUTSCHEIN_GRAF to 1)
                ),
                HunterQuizOption(
                    id = "q1_c",
                    emoji = "🥷",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Хапаю за 0.3 секунди, поки інші читають дрібний шрифт",
                            de = "In 0,3 Sekunden zugreifen, bevor andere das Kleingedruckte lesen",
                            en = "Snatch it in 0.3s before anyone finishes reading the fine print",
                            he = "חוטף תוך 0.3 שניות לפני שמישהו מסיים לקרוא את האותיות הקטנות",
                            fr = "Attraper l'offre en 0,3 s avant que quiconque lise les petites lignes",
                            ru = "Хватаю за 0.3 секунды, пока остальные читают мелкий шрифт"
                        )
                    },
                    weights = mapOf(HunterArchetype.SCHNAEPPCHEN_NINJA to 3, HunterArchetype.SPARFUCHS to 1)
                ),
                HunterQuizOption(
                    id = "q1_d",
                    emoji = "🎩",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Дістаю ще й купон на -15%, щоб на касі стало смішно дешево",
                            de = "Noch schnell einen -15%-Gutschein drüberstapeln",
                            en = "Pull out a bonus -15% voucher to stack on top at checkout",
                            he = "שולף עוד קופון של -15% כדי לשלב בקופה",
                            fr = "Sortir un code -15% en plus pour cumuler les remises en caisse",
                            ru = "Достаю сверху ещё и купон -15%, чтобы на кассе стало совсем смешно"
                        )
                    },
                    weights = mapOf(HunterArchetype.GUTSCHEIN_GRAF to 3, HunterArchetype.RABATT_RITTER to 1)
                )
            )
        ),
        HunterQuizQuestion(
            id = 2,
            prompt = { lang ->
                PortalText.tr(
                    lang,
                    uk = "Котра година ідеальна для полювання на найжирнішу шару?",
                    de = "Wann ist deine Lieblingszeit für die legendäre Schnäppchen-Jagd?",
                    en = "When is your prime hunting hour for legendary freebies?",
                    he = "מתי השעה המושלמת שלך לציד המבצעים הגדול?",
                    fr = "Quelle est ton heure préférée pour chasser les meilleurs bons plans ?",
                    ru = "Какое время суток идеально для охоты за самой жирной халявой?"
                )
            },
            options = listOf(
                HunterQuizOption(
                    id = "q2_a",
                    emoji = "🌙",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "О 02:47 ночі, коли оновлюються нічні розпродажі",
                            de = "02:47 Uhr nachts, wenn geheime Blitzdeals live gehen",
                            en = "02:47 AM when midnight flash drops silently go live",
                            he = "ב-02:47 בלילה כשהמבצעים הסודיים עולים לאוויר",
                            fr = "À 02h47 du matin quand les ventes flash tombent en silence",
                            ru = "В 02:47 ночи, когда тихо выкатывают ночные флеш-скидки"
                        )
                    },
                    weights = mapOf(HunterArchetype.SCHNAEPPCHEN_NINJA to 3, HunterArchetype.SPARFUCHS to 1)
                ),
                HunterQuizOption(
                    id = "q2_b",
                    emoji = "☕",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Зранку з кавою, отриманою за накопичені бонуси",
                            de = "Morgens mit einem per Treuebon eingelösten Gratis-Kaffee",
                            en = "Morning coffee ritual paid entirely with loyalty stamps",
                            he = "בבוקר עם קפה חינם מכרטיסיית הנקודות",
                            fr = "Le matin avec un café offert grâce aux points de fidélité",
                            ru = "Утром с кофе, который полностью оплачен бонусами"
                        )
                    },
                    weights = mapOf(HunterArchetype.GUTSCHEIN_GRAF to 3, HunterArchetype.GRATIS_GURU to 1)
                ),
                HunterQuizOption(
                    id = "q2_c",
                    emoji = "📬",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Коли листоноша приносить чергову коробку пробників",
                            de = "Immer dann, wenn der Postbote Gratisproben vorbeibringt",
                            en = "Whenever the mail carrier drops off another box of free samples",
                            he = "כל פעם שהדוור מביא עוד חבילת דוגמיות חינם",
                            fr = "Dès que le facteur dépose un nouveau colis d'échantillons gratuits",
                            ru = "Когда почтальон приносит очередную посылку с пробниками"
                        )
                    },
                    weights = mapOf(HunterArchetype.GRATIS_GURU to 3)
                ),
                HunterQuizOption(
                    id = "q2_d",
                    emoji = "⚔️",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Суботній ранок — виходжу на рейд із чітким списком акцій",
                            de = "Samstagfrüh — strategischer Prospekt-Feldzug mit Plan",
                            en = "Saturday morning — marching out with a tactical deal checklist",
                            he = "שבת בבוקר — יוצא למסע קניות עם רשימת מבצעים טקטית",
                            fr = "Samedi matin — expédition tactique avec ma liste de promos",
                            ru = "Субботнее утро — выхожу в рейд с чётким списком акций"
                        )
                    },
                    weights = mapOf(HunterArchetype.RABATT_RITTER to 3)
                )
            )
        ),
        HunterQuizQuestion(
            id = 3,
            prompt = { lang ->
                PortalText.tr(
                    lang,
                    uk = "У додатку доставки не вистачає 0,50 € до безкоштовної доставки...",
                    de = "Im Warenkorb fehlen genau 0,50 € bis zum kostenlosen Versand...",
                    en = "Your cart is €0.50 short of free shipping...",
                    he = "חסרים לך בדיוק 0.50 € למשלוח חינם...",
                    fr = "Il manque 0,50 € dans ton panier pour la livraison gratuite...",
                    ru = "В корзине не хватает ровно 0,50 € до бесплатной доставки..."
                )
            },
            options = listOf(
                HunterQuizOption(
                    id = "q3_a",
                    emoji = "🛡️",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Я краще куплю шкарпетку за 0,60 €, але за доставку не дам ні цента!",
                            de = "Lieber eine Socke für 0,60 € dazulegen als 4,99 € Porto zahlen!",
                            en = "I'll add a €0.60 mystery sock before I ever pay €4.99 shipping!",
                            he = "אעדיף להוסיף גרב ב-0.60 € לפני שאשלם שקל על משלוח!",
                            fr = "J'ajoute une chaussette à 0,60 € plutôt que payer 4,99 € de port !",
                            ru = "Лучше докину носок за 0,60 €, но за доставку не отдам ни цента!"
                        )
                    },
                    weights = mapOf(HunterArchetype.RABATT_RITTER to 3, HunterArchetype.SPARFUCHS to 1)
                ),
                HunterQuizOption(
                    id = "q3_b",
                    emoji = "🦊",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Сортую каталог «від найдешевшого» і знаходжу скрепку за 0,51 €",
                            de = "Nach „Preis aufsteigend“ sortieren und den 0,51-€-Artikel finden",
                            en = "Sort by \"Price: Low to High\" and snipe the €0.51 paperclip",
                            he = "ממיין \"מחיר מהנמוך לגבוה\" וצד אטב נייר ב-0.51 €",
                            fr = "Trier par prix croissant et dénicher le trombone à 0,51 €",
                            ru = "Сортирую «по возрастанию цены» и нахожу скрепку за 0,51 €"
                        )
                    },
                    weights = mapOf(HunterArchetype.SPARFUCHS to 3, HunterArchetype.SCHNAEPPCHEN_NINJA to 1)
                ),
                HunterQuizOption(
                    id = "q3_c",
                    emoji = "🎩",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Вводжу секретний код «VERSANDFREI», знайдений у коментарях",
                            de = "Geheimcode „VERSANDFREI“ aus den Kommentaren auspacken",
                            en = "Drop a secret \"FREESHIP\" code I saved from the comments",
                            he = "מזין קוד משלוח חינם סודי ששמרתי מהתגובות",
                            fr = "Sortir un code « LIVRAISON » trouvé au fond des commentaires",
                            ru = "Ввожу секретный промокод на доставку, сохранённый про запас"
                        )
                    },
                    weights = mapOf(HunterArchetype.GUTSCHEIN_GRAF to 3)
                ),
                HunterQuizOption(
                    id = "q3_d",
                    emoji = "🧘",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Оформлюю самовивіз і забираю ще й безкоштовний стікер на точці",
                            de = "Selbstabholung wählen und vor Ort gleich noch Gratis-Sticker mitnehmen",
                            en = "Switch to free pickup and grab a complimentary sticker at the counter",
                            he = "בוחר איסוף עצמי בחינם ולוקח על הדרך מדבקה חינמית בדלפק",
                            fr = "Passer en retrait gratuit et prendre le sticker offert au comptoir",
                            ru = "Выбираю бесплатный самовывоз и ещё беру бесплатный стикер на стойке"
                        )
                    },
                    weights = mapOf(HunterArchetype.GRATIS_GURU to 3)
                )
            )
        ),
        HunterQuizQuestion(
            id = 4,
            prompt = { lang ->
                PortalText.tr(
                    lang,
                    uk = "Як виглядає твоя домашня поличка з трофеями YaHalyava?",
                    de = "Was liegt bei dir als stolzeste YaHalyava-Trophäe im Regal?",
                    en = "What's your proudest YaHalyava trophy on the shelf?",
                    he = "מה הגביע הכי מפואר שלך על המדף מ-YaHalyava?",
                    fr = "Quel est ton plus beau trophée YaHalyava sur l'étagère ?",
                    ru = "Какой твой самый гордый трофей YaHalyava дома на полке?"
                )
            },
            options = listOf(
                HunterQuizOption(
                    id = "q4_a",
                    emoji = "🎁",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Колекція виграних пробників, чашок і листівок з розіграшів",
                            de = "Eine ganze Vitrine voller Gratisproben & Post-Gewinne",
                            en = "A whole museum of free samples, mugs, and giveaway parcels",
                            he = "אוסף שלם של דוגמיות, ספלים וחבילות מהגרלות",
                            fr = "Une vitrine entière d'échantillons gratuits et de cadeaux postaux",
                            ru = "Целая витрина бесплатных пробников, кружек и посылок из розыгрышей"
                        )
                    },
                    weights = mapOf(HunterArchetype.GRATIS_GURU to 3, HunterArchetype.RABATT_RITTER to 1)
                ),
                HunterQuizOption(
                    id = "q4_b",
                    emoji = "🧾",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Папка чеків, де в рядку «Знижка» більше, ніж у рядку «До сплати»",
                            de = "Kassenbons, auf denen der Rabatt höher ist als der Endpreis",
                            en = "Receipts where \"Total Saved\" is bigger than \"Amount Paid\"",
                            he = "קבלות שבהן סכום החיסכון גדול מהסכום ששולם",
                            fr = "Des tickets où la remise dépasse le montant payé",
                            ru = "Чеки, где сумма скидки больше итоговой суммы к оплате"
                        )
                    },
                    weights = mapOf(HunterArchetype.RABATT_RITTER to 3, HunterArchetype.GUTSCHEIN_GRAF to 1)
                ),
                HunterQuizOption(
                    id = "q4_c",
                    emoji = "⚡",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Рідкісний гаджет, взятий зі знижкою -90% за 12 секунд до кінця",
                            de = "Ein Technik-Schnäppchen für -90%, erbeutet 12 Sek. vor Ausverkauf",
                            en = "A -90% gadget sniped 12 seconds before stock hit zero",
                            he = "גאדג'ט ב-90% הנחה שנתפס 12 שניות לפני שאזל המלאי",
                            fr = "Un gadget à -90% raflé 12 secondes avant la rupture de stock",
                            ru = "Редкий гаджет со скидкой -90%, пойманный за 12 секунд до солдаута"
                        )
                    },
                    weights = mapOf(HunterArchetype.SCHNAEPPCHEN_NINJA to 3)
                ),
                HunterQuizOption(
                    id = "q4_d",
                    emoji = "📊",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Таблиця Excel «Скільки я зекономив за рік і купив за це каву»",
                            de = "Eine Excel-Tabelle meiner Jahres-Ersparnis inkl. Grafik",
                            en = "A color-coded spreadsheet tracking every euro saved this year",
                            he = "טבלת אקסל צבעונית שעוקבת אחרי כל יורו שחסכתי השנה",
                            fr = "Un tableur Excel coloré qui suit chaque euro économisé cette année",
                            ru = "Таблица с графиком «Сколько евро я сэкономил за этот год»"
                        )
                    },
                    weights = mapOf(HunterArchetype.SPARFUCHS to 3, HunterArchetype.GUTSCHEIN_GRAF to 1)
                )
            )
        ),
        HunterQuizQuestion(
            id = 5,
            prompt = { lang ->
                PortalText.tr(
                    lang,
                    uk = "Друг каже: «Та я взяв без промокоду, там лише 5 євро різниці...»",
                    de = "Dein Freund sagt: „Ach, hab ohne Gutscheincode bestellt, waren nur 5 €...“",
                    en = "A friend says: \"I skipped the promo code, it was only €5 difference...\"",
                    he = "חבר אומר: \"הזמנתי בלי קוד קופון, זה היה הפרש של רק 5 €...\"",
                    fr = "Un ami dit : « J'ai commandé sans code promo, c'était juste 5 €... »",
                    ru = "Друг говорит: «Да я без промокода заказал, там всего 5 евро разницы...»"
                )
            },
            options = listOf(
                HunterQuizOption(
                    id = "q5_a",
                    emoji = "😱",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "«5 євро?! Та це два еспресо і підписка на місяць!» — читаю лекцію",
                            de = "„5 EURO?!“ — Halte sofort eine leidenschaftliche Spar-Predigt",
                            en = "\"€5?! That's two espressos!\" — deliver a passionate savings lecture",
                            he = "\"5 יורו?! זה שני אספרסו!\" — נושא הרצאה נלהבת על חיסכון",
                            fr = "« 5 EUROS ?! C'est deux cafés ! » — je lui fais un cours magistral",
                            ru = "«5 ЕВРО?! Это же два эспрессо!» — читаю страстную лекцию"
                        )
                    },
                    weights = mapOf(HunterArchetype.SPARFUCHS to 3, HunterArchetype.RABATT_RITTER to 1)
                ),
                HunterQuizOption(
                    id = "q5_b",
                    emoji = "🎩",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Швидко ділюся своїм фірмовим кодом, щоб він скасував і перезамовив",
                            de = "Sofort meinen Geheimcode schicken: „Stornieren & neu bestellen!“",
                            en = "Hand him my secret promo card: \"Cancel and reorder right now\"",
                            he = "מעביר לו מיד את הקוד הסודי שלי: \"בטל והזמן מחדש עכשיו!\"",
                            fr = "Lui donner mon code secret : « Annule et recommande tout de suite ! »",
                            ru = "Сразу кидаю ему промокод: «Отменяй и перезаказывай прямо сейчас!»"
                        )
                    },
                    weights = mapOf(HunterArchetype.GUTSCHEIN_GRAF to 3, HunterArchetype.SCHNAEPPCHEN_NINJA to 1)
                ),
                HunterQuizOption(
                    id = "q5_c",
                    emoji = "🧘",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Усміхаюся і дарую йому зайвий подарунок зі своєї скарбнички",
                            de = "Lächle weise und schenke ihm eine meiner Gratisproben zum Trost",
                            en = "Smile serenely and gift him one of my spare freebie samples",
                            he = "מחייך בשלווה ונותן לו אחת מהדוגמיות החינמיות שלי",
                            fr = "Sourire avec sagesse et lui offrir un de mes échantillons gratuits",
                            ru = "Мудро улыбаюсь и дарю ему один из своих бесплатных пробников"
                        )
                    },
                    weights = mapOf(HunterArchetype.GRATIS_GURU to 3)
                ),
                HunterQuizOption(
                    id = "q5_d",
                    emoji = "🛡️",
                    label = { lang ->
                        PortalText.tr(
                            lang,
                            uk = "Одразу встановлюю йому YaHalyava і вмикаю FCM-сповіщення!",
                            de = "Installiere ihm sofort YaHalyava & aktiviere die Deal-Alerts!",
                            en = "Install YaHalyava on his phone immediately & enable deal alerts!",
                            he = "מתקין לו מיד YaHalyava ומפעיל לו התראות מבצעים!",
                            fr = "Installer YaHalyava sur son téléphone et activer les alertes !",
                            ru = "Немедленно ставлю ему YaHalyava и включаю уведомления о скидках!"
                        )
                    },
                    weights = mapOf(HunterArchetype.RABATT_RITTER to 2, HunterArchetype.SCHNAEPPCHEN_NINJA to 2)
                )
            )
        )
    )

    fun computeResult(selectedOptionIndexByQuestionId: Map<Int, Int>): HunterArchetype {
        val scores = mutableMapOf<HunterArchetype, Int>()
        HunterArchetype.entries.forEach { scores[it] = 0 }

        questions.forEach { question ->
            val selectedIndex = selectedOptionIndexByQuestionId[question.id] ?: return@forEach
            val option = question.options.getOrNull(selectedIndex) ?: return@forEach
            option.weights.forEach { (archetype, points) ->
                scores[archetype] = (scores[archetype] ?: 0) + points
            }
        }

        // Deterministic tie-breaker using last answer hash if tied
        val maxScore = scores.values.maxOrNull() ?: 0
        val tied = HunterArchetype.entries.filter { (scores[it] ?: 0) == maxScore }
        if (tied.size == 1) return tied.first()
        val seed = selectedOptionIndexByQuestionId.entries
            .sortedBy { it.key }
            .fold(0) { acc, entry -> acc * 31 + entry.value + 1 }
        return tied[kotlin.math.abs(seed) % tied.size]
    }
}
