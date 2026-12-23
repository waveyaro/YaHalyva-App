package com.example.data.local

import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.AdType
import com.example.data.model.CategoryButtonEntity
import com.example.data.model.DealBadge
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.MenuActionType
import com.example.data.model.MenuIconKey
import com.example.data.model.MenuItemEntity

object SeedDataProvider {
    fun initialDeals(now: Long = System.currentTimeMillis()): List<DealEntity> = listOf(
        DealEntity(
            title = "На шару: Еспресо-набір + догляд «Аби сусід позаздрив!»",
            summary = "Безкоштовний тест-бокс із кавою та сироваткою поштою — бо шара краща за будильник у понеділок!",
            description = "Як забрати безкоштовно (і не спалитись на митниці):\n1. Тисни кнопку акції нижче.\n2. Заповни форму доставки (працює по всій Європі та Україні за наявності адреси).\n3. Підтвердь email — і чекай посилку швидше, ніж теща приїде на вихідні.\n4. Лайфхак: заварюй каву з посмішкою переможця!",
            category = DealCategory.GRATISPROBEN.name,
            badge = DealBadge.GRATIS.name,
            brandName = "Aroma & Kozak DE/UA",
            promoCode = "SHARA2026",
            targetUrl = "https://www.google.com/search?q=gratisproben+deutschland",
            imageUri = "drawable:img_deal_samples",
            expiresAtLabel = "Поки не розгребли",
            isFeatured = true,
            isPublished = true,
            viewsCount = 742,
            createdAt = now - 1800_000L,
            syncKey = "sponsored_ua_seed_1"
        ),
        DealEntity(
            title = "Мега-розіграш: 5G-смартфон + навушники «Шумодав від порад»",
            summary = "Виграй смартфон і топові навушники, щоб слухати лише улюблений біт, а не чужі поради!",
            description = "Умови участі (простіші, ніж зварити вареники):\n1. Вік 18+ та гарний настрій обов'язкові.\n2. Дай відповідь на жартівливе запитання на сторінці акції.\n3. Залиш email для сповіщення про джекпот.\n4. Переможця визначать рандомом наприкінці місяця!",
            category = DealCategory.GEWINNSPIELE.name,
            badge = DealBadge.HOT.name,
            brandName = "TechClub Kozak",
            promoCode = "",
            targetUrl = "https://www.google.com/search?q=gewinnspiel+technik+deutschland",
            imageUri = "drawable:img_deal_prizes",
            expiresAtLabel = "До 31.12.2026",
            isFeatured = true,
            isPublished = true,
            viewsCount = 985,
            createdAt = now - 5400_000L
        ),
        DealEntity(
            title = "Produkttest: Новинки для дому без жодної копійки",
            summary = "Тестуй гаджети та побутові штуки безкоштовно — чесно пиши відгук і залишай товар собі!",
            description = "Алгоритм для справжнього тестувальника:\n1. Зареєструйся в клубі тестерів.\n2. Обери категорії, що тебе цікавлять.\n3. Отримай посилку на пошту безкоштовно.\n4. Напиши чесний фідбек (можна з козацьким гумором) за 14 днів.",
            category = DealCategory.PRODUKTTESTS.name,
            badge = DealBadge.NEU.name,
            brandName = "KonsumTest DE",
            promoCode = "TESTER100",
            targetUrl = "https://www.google.com/search?q=produkttest+deutschland",
            imageUri = "drawable:img_hero_promo",
            expiresAtLabel = "Набір до 20.12.2026",
            isFeatured = false,
            isPublished = true,
            viewsCount = 319,
            createdAt = now - 14_400_000L
        ),
        DealEntity(
            title = "15 € Gutschein + 10 % кешбек «На пампушки вистачить!»",
            summary = "Секретний промокод для онлайн-шопінгу в Німеччині: економ на кошику так, щоб гаманець аж заспівав!",
            description = "Як активувати знижку:\n1. Натисни на промокод і скопіюй його.\n2. Перейди до магазину-партнера в Німеччині.\n3. Встав код у кошику — ціна впаде миттєво, як сніг у квітні.",
            category = DealCategory.GUTSCHEINE.name,
            badge = DealBadge.TOP.name,
            brandName = "SparFuchs Berlin DE",
            promoCode = "HALYAVA15",
            targetUrl = "https://www.google.com/search?q=gutscheine+cashback+deutschland",
            imageUri = "drawable:img_ad_banner_de",
            expiresAtLabel = "Діє до 30.12.2026",
            isFeatured = true,
            isPublished = true,
            viewsCount = 612,
            createdAt = now - 28_800_000L,
            syncKey = "sponsored_de_seed_1"
        )
    )

    fun initialAds(now: Long = System.currentTimeMillis()): List<AdPlacementEntity> = listOf(
        AdPlacementEntity(
            title = "DE Top-Sparangebot Banner (Bild)",
            adType = AdType.IMAGE_BANNER.name,
            slot = AdPlacementSlot.HEADER_BANNER.name,
            imageUri = "drawable:img_ad_banner_de",
            targetUrl = "https://www.google.com/search?q=spar+deals+deutschland",
            htmlCode = "",
            heightDp = 116,
            isActive = true,
            clicksCount = 47,
            createdAt = now - 1000L
        ),
        AdPlacementEntity(
            title = "Текстова реклама: Шалені знижки для своїх",
            adType = AdType.TEXT_AD.name,
            slot = AdPlacementSlot.FEED_INLINE.name,
            targetUrl = "https://www.google.com/search?q=cashback+deals",
            textHeadline = "Реклама з перцем: -30 % на каву та смаколики!",
            textBody = "Купуй розумно, економ весело — партнерський бонус для читачів YaHalyava.",
            textCtaLabel = "Забрати знижку →",
            textAccentColor = "UKRAINE",
            heightDp = 120,
            isActive = true,
            clicksCount = 29,
            createdAt = now - 1500L
        ),
        AdPlacementEntity(
            title = "Deutscher Partner HTML-Banner (Awin/AdSense Demo)",
            adType = AdType.HTML_CODE.name,
            slot = AdPlacementSlot.DETAIL_BOTTOM.name,
            imageUri = "",
            targetUrl = "",
            htmlCode = """
                <!DOCTYPE html>
                <html lang="de">
                <head>
                  <meta charset="utf-8" />
                  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                  <style>
                    * { box-sizing: border-box; margin: 0; padding: 0; font-family: sans-serif; }
                    body { background: transparent; padding: 2px; }
                    .ad-box {
                      display: flex; align-items: center; justify-content: space-between;
                      background: linear-gradient(135deg, #0F766E 0%, #0D9488 55%, #14B8A6 100%);
                      color: #FFFFFF; border-radius: 14px; padding: 14px 16px;
                      text-decoration: none; box-shadow: 0 4px 14px rgba(15, 118, 110, 0.22);
                    }
                    .tag {
                      display: inline-block; font-size: 10px; font-weight: 700;
                      background: rgba(255,255,255,0.22); padding: 2px 7px;
                      border-radius: 99px; letter-spacing: 0.6px; margin-bottom: 5px;
                    }
                    .title { font-size: 15px; font-weight: 800; line-height: 1.25; }
                    .sub { font-size: 12px; opacity: 0.92; margin-top: 3px; }
                    .cta {
                      background: #FFB300; color: #1A1C1E; font-weight: 800;
                      font-size: 12px; padding: 9px 13px; border-radius: 10px;
                      white-space: nowrap; margin-left: 12px;
                    }
                  </style>
                </head>
                <body>
                  <a class="ad-box" href="https://www.google.com/search?q=cashback+deutschland" target="_blank">
                    <div>
                      <span class="tag">ANZEIGE • DEUTSCHLAND</span>
                      <div class="title">Bis zu 20 % Cashback sichern!</div>
                      <div class="sub">Exklusive Partner-Deals bei YaHalyava</div>
                    </div>
                    <div class="cta">Jetzt sparen →</div>
                  </a>
                </body>
                </html>
            """.trimIndent(),
            heightDp = 112,
            isActive = true,
            clicksCount = 32,
            createdAt = now - 2000L
        )
    )

    fun initialCategoryButtons(): List<CategoryButtonEntity> = listOf(
        CategoryButtonEntity(
            categoryKey = DealCategory.ALL.name,
            customLabel = "",
            emoji = "✨",
            filterKeyword = "",
            sortOrder = 0,
            isVisible = true,
            isBuiltIn = true
        ),
        CategoryButtonEntity(
            categoryKey = DealCategory.GRATISPROBEN.name,
            customLabel = "",
            emoji = "🎁",
            filterKeyword = "",
            sortOrder = 1,
            isVisible = true,
            isBuiltIn = true
        ),
        CategoryButtonEntity(
            categoryKey = DealCategory.GEWINNSPIELE.name,
            customLabel = "",
            emoji = "🏆",
            filterKeyword = "",
            sortOrder = 2,
            isVisible = true,
            isBuiltIn = true
        ),
        CategoryButtonEntity(
            categoryKey = DealCategory.PRODUKTTESTS.name,
            customLabel = "",
            emoji = "🧪",
            filterKeyword = "",
            sortOrder = 3,
            isVisible = true,
            isBuiltIn = true
        ),
        CategoryButtonEntity(
            categoryKey = DealCategory.GUTSCHEINE.name,
            customLabel = "",
            emoji = "🎟️",
            filterKeyword = "",
            sortOrder = 4,
            isVisible = true,
            isBuiltIn = true
        ),
        CategoryButtonEntity(
            categoryKey = DealCategory.HUMANITARIAN.name,
            customLabel = "",
            emoji = "🤝",
            filterKeyword = "",
            sortOrder = 5,
            isVisible = true,
            isBuiltIn = true
        )
    )

    fun initialMenusWithSubmenus(): List<Pair<MenuItemEntity, List<MenuItemEntity>>> = listOf(
        MenuItemEntity(
            title = "Шара та Категорії",
            subtitle = "Усі розділи подарунків і тестів",
            iconKey = MenuIconKey.LOCAL_OFFER.name,
            actionType = MenuActionType.SUBMENU_GROUP.name,
            sortOrder = 0,
            isVisible = true
        ) to listOf(
            MenuItemEntity(
                title = "Пробники на дурняк",
                subtitle = "Безкоштовні бокси та зразки",
                iconKey = MenuIconKey.CARD_GIFT.name,
                actionType = MenuActionType.CATEGORY_FILTER.name,
                actionValue = DealCategory.GRATISPROBEN.name,
                sortOrder = 0,
                isVisible = true
            ),
            MenuItemEntity(
                title = "Розіграші призів",
                subtitle = "Смартфони, гаджети, джекпоти",
                iconKey = MenuIconKey.AUTO_AWESOME.name,
                actionType = MenuActionType.CATEGORY_FILTER.name,
                actionValue = DealCategory.GEWINNSPIELE.name,
                sortOrder = 1,
                isVisible = true
            ),
            MenuItemEntity(
                title = "Тест-драйв товарів",
                subtitle = "Тестуй новинки безкоштовно",
                iconKey = MenuIconKey.CATEGORY.name,
                actionType = MenuActionType.CATEGORY_FILTER.name,
                actionValue = DealCategory.PRODUKTTESTS.name,
                sortOrder = 2,
                isVisible = true
            ),
            MenuItemEntity(
                title = "Секретні промокоди",
                subtitle = "Знижки та кешбек",
                iconKey = MenuIconKey.STAR.name,
                actionType = MenuActionType.CATEGORY_FILTER.name,
                actionValue = DealCategory.GUTSCHEINE.name,
                sortOrder = 3,
                isVisible = true
            )
        ),
        MenuItemEntity(
            title = "Партнерські фішки",
            subtitle = "Стильний принт і добірки",
            iconKey = MenuIconKey.STOREFRONT.name,
            actionType = MenuActionType.SUBMENU_GROUP.name,
            sortOrder = 1,
            isVisible = true
        ) to listOf(
            MenuItemEntity(
                title = "YarPrint — твій стиль",
                subtitle = "Футболки, худі та чашки з принтом",
                iconKey = MenuIconKey.LINK.name,
                actionType = MenuActionType.INFO_PAGE.name,
                actionValue = "https://yarprint.pp.ua",
                imageUri = "drawable:img_hero_promo",
                bodyText = "YarPrint your style, here with us!\n\nЗамовляй унікальний друк на футболках, худі, світшотах, чашках, кепках і шоперах.\n• Власні принти або патріотичні колекції\n• Якісні матеріали та швидка доставка\n• Натисни кнопку нижче, щоб перейти на сайт обраною мовою!",
                ctaLabel = "Перейти на yarprint.pp.ua →",
                sortOrder = 0,
                isVisible = true,
                isPublished = true
            ),
            MenuItemEntity(
                title = "Промокоди HALYAVA",
                subtitle = "Швидкий пошук по кодах",
                iconKey = MenuIconKey.SEARCH.name,
                actionType = MenuActionType.SEARCH_QUERY.name,
                actionValue = "HALYAVA",
                sortOrder = 1,
                isVisible = true
            )
        ),
        MenuItemEntity(
            title = "Популярні пошуки",
            subtitle = "Швидкий перехід по тегах",
            iconKey = MenuIconKey.SEARCH.name,
            actionType = MenuActionType.SUBMENU_GROUP.name,
            sortOrder = 2,
            isVisible = true
        ) to listOf(
            MenuItemEntity(
                title = "Кава та бокси",
                subtitle = "Знайти кавову шару",
                iconKey = MenuIconKey.LOCAL_OFFER.name,
                actionType = MenuActionType.SEARCH_QUERY.name,
                actionValue = "кав",
                sortOrder = 0,
                isVisible = true
            ),
            MenuItemEntity(
                title = "Техніка та 5G",
                subtitle = "Смартфони та навушники",
                iconKey = MenuIconKey.AUTO_AWESOME.name,
                actionType = MenuActionType.SEARCH_QUERY.name,
                actionValue = "смартфон",
                sortOrder = 1,
                isVisible = true
            )
        )
    )

    fun initialAdPricingPlans(): List<com.example.data.model.AdPricingPlanEntity> = listOf(
        com.example.data.model.AdPricingPlanEntity(
            title = "Блискавка • 60 хвилин",
            description = "Миттєвий вибух уваги у верхньому банері порталу! Поки конкуренти п'ють каву — про вас уже знають усі.",
            slot = AdPlacementSlot.HEADER_BANNER.name,
            durationValue = 60,
            durationUnit = com.example.data.model.AdDurationUnit.MINUTES.name,
            priceUah = "199",
            priceEur = "4.50",
            priceUsd = "4.90",
            priceBtc = "0.000055",
            isActive = true,
            sortOrder = 0
        ),
        com.example.data.model.AdPricingPlanEntity(
            title = "Козацький старт • 24 години",
            description = "Нативна реклама прямо у стрічці акцій — читачі клікають швидше, ніж розбирають гарячі пиріжки!",
            slot = AdPlacementSlot.FEED_INLINE.name,
            durationValue = 24,
            durationUnit = com.example.data.model.AdDurationUnit.HOURS.name,
            priceUah = "490",
            priceEur = "11.00",
            priceUsd = "12.00",
            priceBtc = "0.00013",
            isActive = true,
            sortOrder = 1
        ),
        com.example.data.model.AdPricingPlanEntity(
            title = "Турбо-місяць • 1 місяць",
            description = "Повний місяць у шапці порталу з логотипом YaHalyava, посиланням на ваш сайт та статистикою кліків.",
            slot = AdPlacementSlot.HEADER_BANNER.name,
            durationValue = 1,
            durationUnit = com.example.data.model.AdDurationUnit.MONTHS.name,
            priceUah = "3900",
            priceEur = "89.00",
            priceUsd = "95.00",
            priceBtc = "0.00105",
            isActive = true,
            sortOrder = 2
        ),
        com.example.data.model.AdPricingPlanEntity(
            title = "Гетьманський VIP • 1 рік",
            description = "Рік преміального розміщення на всіх сторінках акцій + пріоритетна підтримка від Yarovoy Studio.",
            slot = AdPlacementSlot.DETAIL_BOTTOM.name,
            durationValue = 1,
            durationUnit = com.example.data.model.AdDurationUnit.YEARS.name,
            priceUah = "29900",
            priceEur = "680.00",
            priceUsd = "730.00",
            priceBtc = "0.0080",
            isActive = true,
            sortOrder = 3
        )
    )

    fun initialSocialChannels(): List<com.example.data.model.SocialChannelEntity> = listOf(
        com.example.data.model.SocialChannelEntity(
            title = "Telegram",
            subtitle = "Швидкий репост новин та шари у чати",
            channelType = com.example.data.model.SocialChannelType.SHARE_SOCIAL.name,
            platformKey = com.example.data.model.SocialPlatformKey.TELEGRAM.name,
            url = "https://t.me/share/url",
            callsOnly = false,
            sortOrder = 0,
            isVisible = true
        ),
        com.example.data.model.SocialChannelEntity(
            title = "WhatsApp",
            subtitle = "Поділитися акцією з друзями",
            channelType = com.example.data.model.SocialChannelType.SHARE_SOCIAL.name,
            platformKey = com.example.data.model.SocialPlatformKey.WHATSAPP.name,
            url = "https://api.whatsapp.com/send",
            callsOnly = false,
            sortOrder = 1,
            isVisible = true
        ),
        com.example.data.model.SocialChannelEntity(
            title = "Viber",
            subtitle = "Надіслати знайомим в один клік",
            channelType = com.example.data.model.SocialChannelType.SHARE_SOCIAL.name,
            platformKey = com.example.data.model.SocialPlatformKey.VIBER.name,
            url = "viber://forward",
            callsOnly = false,
            sortOrder = 2,
            isVisible = true
        ),
        com.example.data.model.SocialChannelEntity(
            title = "Facebook",
            subtitle = "Поширити у стрічці для охоплення",
            channelType = com.example.data.model.SocialChannelType.SHARE_SOCIAL.name,
            platformKey = com.example.data.model.SocialPlatformKey.FACEBOOK.name,
            url = "https://www.facebook.com/sharer/sharer.php",
            callsOnly = false,
            sortOrder = 3,
            isVisible = true
        ),
        com.example.data.model.SocialChannelEntity(
            title = "D-Hive • Тільки дзвінки 📞",
            subtitle = "Месенджер для зв'язку — тільки голосові/відео дзвінки",
            channelType = com.example.data.model.SocialChannelType.CALL_ONLY_MESSENGER.name,
            platformKey = com.example.data.model.SocialPlatformKey.DHIVE_CALL.name,
            url = "https://dhive.app/j/CK4D-Z4P",
            callsOnly = true,
            sortOrder = 4,
            isVisible = true
        ),
        com.example.data.model.SocialChannelEntity(
            title = "mFamily-Radio Месенджер 💬",
            subtitle = "Месенджер зв'язку та спільноти",
            channelType = com.example.data.model.SocialChannelType.CHAT_MESSENGER.name,
            platformKey = com.example.data.model.SocialPlatformKey.FAMILY_RADIO.name,
            url = "https://cutt.ly/mFamily-Radio",
            callsOnly = false,
            sortOrder = 5,
            isVisible = true
        )
    )

    fun initialGiveaways(): List<com.example.data.model.GiveawayEntity> = listOf(
        com.example.data.model.GiveawayEntity(
            title = "Святковий Подарунковий Бокс (Доставка поштою 📮)",
            prizeDescription = "Фірмове худі або футболка YarPrint + ароматна кава + патріотичний стікерпак! Надсилаємо Новою Поштою або Укрпоштою — вкажіть адресу в профілі.",
            emoji = "🎅🎁",
            drawDateLabel = "До Святого Миколая та Нового Року",
            minPointsRequired = 0,
            isActive = true
        ),
        com.example.data.model.GiveawayEntity(
            title = "VIP-Розіграш для активних мисливців за шарою 🏆",
            prizeDescription = "Чашка YaHalyava з гумором + таємний сюрприз-сертифікат! Заходьте щодня, збирайте бонусні монети та беріть участь.",
            emoji = "🎉☕",
            drawDateLabel = "Щомісячний розіграш серед підписників",
            minPointsRequired = 25,
            isActive = true
        )
    )

    fun initialHolidays(): List<com.example.data.model.HolidayEntity> = listOf(
        com.example.data.model.HolidayEntity(
            code = com.example.data.model.HolidayTheme.ST_NICHOLAS.code,
            badgeEmoji = com.example.data.model.HolidayTheme.ST_NICHOLAS.badgeEmoji,
            stylePreset = com.example.data.model.HolidayTheme.ST_NICHOLAS.code,
            startMonth = 12,
            startDay = 1,
            endMonth = 12,
            endDay = 19,
            isEnabled = true,
            isBuiltIn = true,
            sortOrder = 0
        ),
        com.example.data.model.HolidayEntity(
            code = com.example.data.model.HolidayTheme.CHRISTMAS.code,
            badgeEmoji = com.example.data.model.HolidayTheme.CHRISTMAS.badgeEmoji,
            stylePreset = com.example.data.model.HolidayTheme.CHRISTMAS.code,
            startMonth = 12,
            startDay = 20,
            endMonth = 12,
            endDay = 26,
            isEnabled = true,
            isBuiltIn = true,
            sortOrder = 1
        ),
        com.example.data.model.HolidayEntity(
            code = com.example.data.model.HolidayTheme.NEW_YEAR.code,
            badgeEmoji = com.example.data.model.HolidayTheme.NEW_YEAR.badgeEmoji,
            stylePreset = com.example.data.model.HolidayTheme.NEW_YEAR.code,
            startMonth = 12,
            startDay = 27,
            endMonth = 1,
            endDay = 14,
            isEnabled = true,
            isBuiltIn = true,
            sortOrder = 2
        ),
        com.example.data.model.HolidayEntity(
            code = com.example.data.model.HolidayTheme.VALENTINE.code,
            badgeEmoji = com.example.data.model.HolidayTheme.VALENTINE.badgeEmoji,
            stylePreset = com.example.data.model.HolidayTheme.VALENTINE.code,
            startMonth = 2,
            startDay = 12,
            endMonth = 2,
            endDay = 15,
            isEnabled = true,
            isBuiltIn = true,
            sortOrder = 3
        ),
        com.example.data.model.HolidayEntity(
            code = com.example.data.model.HolidayTheme.EASTER.code,
            badgeEmoji = com.example.data.model.HolidayTheme.EASTER.badgeEmoji,
            stylePreset = com.example.data.model.HolidayTheme.EASTER.code,
            startMonth = 4,
            startDay = 1,
            endMonth = 5,
            endDay = 5,
            isEnabled = true,
            isBuiltIn = true,
            sortOrder = 4
        ),
        com.example.data.model.HolidayEntity(
            code = com.example.data.model.HolidayTheme.UKRAINE_DAY.code,
            badgeEmoji = com.example.data.model.HolidayTheme.UKRAINE_DAY.badgeEmoji,
            stylePreset = com.example.data.model.HolidayTheme.UKRAINE_DAY.code,
            startMonth = 8,
            startDay = 20,
            endMonth = 8,
            endDay = 26,
            isEnabled = true,
            isBuiltIn = true,
            sortOrder = 5
        ),
        com.example.data.model.HolidayEntity(
            code = com.example.data.model.HolidayTheme.HALLOWEEN.code,
            badgeEmoji = com.example.data.model.HolidayTheme.HALLOWEEN.badgeEmoji,
            stylePreset = com.example.data.model.HolidayTheme.HALLOWEEN.code,
            startMonth = 10,
            startDay = 25,
            endMonth = 11,
            endDay = 2,
            isEnabled = true,
            isBuiltIn = true,
            sortOrder = 6
        )
    )
}
