package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import com.example.R
import com.example.data.model.PortalLanguage
import com.example.data.model.YaTechAvailability
import com.example.data.model.YaTechBrand
import com.example.data.model.YaTechBrandGuard
import com.example.data.model.YaTechCatalogSnapshot
import com.example.data.model.YaTechCategory
import com.example.data.model.YaTechCondition
import com.example.data.model.YaTechProduct
import com.example.data.model.YaTechSettings
import com.example.data.model.matchesCategory
import com.example.ui.PortalText
import com.example.ui.components.YaHalyavaLogoWatermarkStamp
import com.example.ui.localized
import com.example.ui.localizedName
import com.example.ui.localizedNote
import com.example.ui.localizedOrderNote
import com.example.ui.localizedTagline
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

private enum class YaTechViewMode { ALL, CATEGORIES, BRANDS, IN_STOCK }

internal fun yaTechCategoryDrawable(categoryId: String): Int = when (categoryId) {
    "special", "energy", "tools", "home" -> R.drawable.img_yatech_energy
    "alarm", "fire", "equipment" -> R.drawable.img_yatech_alarm
    "access", "audio" -> R.drawable.img_yatech_access
    "network", "mounting", "software" -> R.drawable.img_yatech_network
    else -> R.drawable.img_yatech_video
}

internal fun yaTechCategoryGradient(categoryId: String): Brush = when (categoryId) {
    "special" -> Brush.linearGradient(listOf(Color(0xFF78350F), Color(0xFFF59E0B)))
    "energy" -> Brush.linearGradient(listOf(Color(0xFF064E3B), Color(0xFFD97706)))
    "alarm" -> Brush.linearGradient(listOf(Color(0xFF7F1D1D), Color(0xFFFF5722)))
    "access" -> Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF6366F1)))
    "network" -> Brush.linearGradient(listOf(Color(0xFF134E4A), Color(0xFF14B8A6)))
    "fire" -> Brush.linearGradient(listOf(Color(0xFF7C2D12), Color(0xFFEF4444)))
    "mounting" -> Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF0EA5E9)))
    "tools" -> Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFFF97316)))
    "thermal" -> Brush.linearGradient(listOf(Color(0xFF172554), Color(0xFF06B6D4)))
    "equipment" -> Brush.linearGradient(listOf(Color(0xFF3F3F46), Color(0xFF84CC16)))
    "audio" -> Brush.linearGradient(listOf(Color(0xFF312E81), Color(0xFFEC4899)))
    "software" -> Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF3B82F6)))
    "home" -> Brush.linearGradient(listOf(Color(0xFF065F46), Color(0xFF10B981)))
    else -> Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF0284C7)))
}

internal fun isYaTechStudioPhoto(imageUrl: String): Boolean {
    val raw = imageUrl.trim().lowercase()
    return Regex("""yatech_[0-9a-f]{12}\.""").containsMatchIn(raw) ||
        raw.startsWith("http://") ||
        raw.startsWith("https://") ||
        raw.startsWith("file://")
}

internal fun yaTechAvailabilityColor(availability: YaTechAvailability): Color = when (availability) {
    YaTechAvailability.IN_STOCK -> EmeraldSecondary
    YaTechAvailability.ON_ORDER -> Color(0xFFB45309)
    YaTechAvailability.ASK -> Color(0xFF1D4ED8)
    YaTechAvailability.OUT_OF_STOCK -> Color(0xFF64748B)
}

internal fun yaTechConditionColor(condition: YaTechCondition): Color = when (condition) {
    YaTechCondition.NEW -> EmeraldSecondary
    YaTechCondition.USED -> Color(0xFF4F46E5)
    YaTechCondition.DISCOUNTED -> Color(0xFFD97706)
}

@Composable
internal fun YaTechProductImage(
    imageUrl: String,
    categoryId: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val fallbackRes = yaTechCategoryDrawable(categoryId)
    val model: Any? = remember(imageUrl, categoryId) {
        val raw = imageUrl.trim()
        when {
            raw.startsWith("http://", ignoreCase = true) ||
                raw.startsWith("https://", ignoreCase = true) ||
                raw.startsWith("file://", ignoreCase = true) -> raw
            raw.startsWith("assets/yatech_energy", ignoreCase = true) -> R.drawable.img_yatech_energy
            raw.startsWith("assets/yatech_alarm", ignoreCase = true) -> R.drawable.img_yatech_alarm
            raw.startsWith("assets/yatech_access", ignoreCase = true) -> R.drawable.img_yatech_access
            raw.startsWith("assets/yatech_network", ignoreCase = true) -> R.drawable.img_yatech_network
            raw.startsWith("assets/yatech_video", ignoreCase = true) -> R.drawable.img_yatech_video
            raw.startsWith("assets/", ignoreCase = true) -> "https://yahalyva.pp.ua/$raw"
            else -> null
        }
    }

    if (model == null) {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            placeholder = painterResource(id = fallbackRes),
            error = painterResource(id = fallbackRes),
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YaTechScreen(
    language: PortalLanguage,
    catalog: YaTechCatalogSnapshot,
    settings: YaTechSettings,
    isSyncing: Boolean,
    isAdminAuthenticated: Boolean,
    onBack: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenAdmin: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var viewMode by remember { mutableStateOf(YaTechViewMode.ALL) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var selectedSubCategory by remember { mutableStateOf<String?>(null) }
    var selectedBrandId by remember { mutableStateOf<String?>(null) }
    var selectedCondition by remember { mutableStateOf<YaTechCondition?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var jokeIdx by remember { mutableIntStateOf(0) }
    var visibleLimit by remember { mutableIntStateOf(60) }
    var detailProduct by remember { mutableStateOf<YaTechProduct?>(null) }

    LaunchedEffect(
        viewMode,
        selectedCategoryId,
        selectedSubCategory,
        selectedBrandId,
        selectedCondition,
        searchQuery
    ) {
        visibleLimit = 60
    }

    val visibleCategories = remember(catalog.categories) {
        catalog.categories.filter { it.visible }
    }
    val visibleBrands = remember(catalog.brands) {
        catalog.brands.filter { it.visible }
    }
    val publicProducts = remember(catalog.products) {
        catalog.products.filter { it.isPublished }
    }
    val categoryById = remember(catalog.categories) {
        catalog.categories.associateBy { it.id }
    }
    val brandById = remember(catalog.brands) {
        catalog.brands.associateBy { it.id }
    }
    val specialPublicCount = remember(publicProducts) {
        publicProducts.count { it.matchesCategory("special") }
    }
    val newPublicCount = remember(publicProducts) {
        publicProducts.count { it.condition == YaTechCondition.NEW }
    }
    val usedPublicCount = remember(publicProducts) {
        publicProducts.count { it.condition == YaTechCondition.USED }
    }
    val discountedPublicCount = remember(publicProducts) {
        publicProducts.count { it.condition == YaTechCondition.DISCOUNTED }
    }
    val subCategoriesForSelected = remember(publicProducts, selectedCategoryId) {
        val cid = selectedCategoryId ?: return@remember emptyList()
        publicProducts.filter { it.matchesCategory(cid) && it.subCategory.isNotBlank() }
            .map { it.subCategory }
            .distinct()
    }

    val filteredProducts = remember(
        publicProducts,
        viewMode,
        selectedCategoryId,
        selectedSubCategory,
        selectedBrandId,
        selectedCondition,
        searchQuery
    ) {
        val q = searchQuery.trim().lowercase()
        publicProducts.filter { p ->
            if (viewMode == YaTechViewMode.IN_STOCK && p.availability != YaTechAvailability.IN_STOCK) return@filter false
            if (selectedCondition != null && p.condition != selectedCondition) return@filter false
            if (selectedCategoryId != null && !p.matchesCategory(selectedCategoryId)) return@filter false
            if (selectedSubCategory != null && p.subCategory != selectedSubCategory) return@filter false
            if (selectedBrandId != null && p.brandId != selectedBrandId) return@filter false
            if (q.isEmpty()) return@filter true
            val catObj = categoryById[p.categoryId]
            val catName = catObj?.localizedName(language).orEmpty()
            val locProd = p.localized(language)
            "${p.title} ${locProd.title} ${p.sku} ${p.brandName} ${p.subCategory} ${p.summary} ${locProd.summary} ${p.description} ${locProd.description} $catName ${catObj?.nameUk.orEmpty()}"
                .lowercase()
                .contains(q)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.yatech_logo),
                        contentDescription = "YaTech",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(38.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "YaTech",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("yatech_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = PortalText.tr(language, "Назад", "Zurück", "Back", "חזרה", "Retour", "Назад")
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = onSyncNow,
                    enabled = !isSyncing,
                    modifier = Modifier.testTag("yatech_sync_button")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = PortalText.tr(language, "Оновити каталог", "Katalog aktualisieren", "Refresh catalog", "רענן קטלוג", "Actualiser le catalogue", "Обновить каталог")
                        )
                    }
                }
                if (isAdminAuthenticated) {
                    IconButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier.testTag("yatech_open_admin_button")
                    ) {
                        Icon(
                            Icons.Rounded.AdminPanelSettings,
                            contentDescription = PortalText.tr(language, "Керувати YaTech", "YaTech verwalten", "Manage YaTech", "ניהול YaTech", "Gérer YaTech", "Управлять YaTech"),
                            tint = CoralPrimary
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "yatech_hero") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = CoralPrimary
                                ) {
                                    Text(
                                        text = PortalText.tr(language, "⚡ ВІТРИНА ТЕХНІКИ", "⚡ TECHNIK-SHOP", "⚡ TECH STORE", "⚡ חנות טכנולוגיה", "⚡ BOUTIQUE TECH", "⚡ ВИТРИНА ТЕХНИКИ"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "${publicProducts.size} товарів • ${visibleBrands.size} брендів",
                                        de = "${publicProducts.size} Produkte • ${visibleBrands.size} Marken",
                                        en = "${publicProducts.size} items • ${visibleBrands.size} brands",
                                        he = "${publicProducts.size} מוצרים • ${visibleBrands.size} מותגים",
                                        fr = "${publicProducts.size} produits • ${visibleBrands.size} marques",
                                        ru = "${publicProducts.size} товаров • ${visibleBrands.size} брендов"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.yatech_logo),
                                    contentDescription = "YaTech",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(76.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    val jokes = YaTechBrandGuard.techJokes(language)
                                    Text(
                                        text = PortalText.tr(language, "YaTech — каталог і бренди", "YaTech — Katalog & Marken", "YaTech — catalog & brands", "YaTech — קטלוג ומותגים", "YaTech — catalogue & marques", "YaTech — каталог и бренды"),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = jokes[jokeIdx % jokes.size],
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val jokesCount = YaTechBrandGuard.techJokes(language).size
                                OutlinedButton(
                                    onClick = { jokeIdx = (jokeIdx + 1) % jokesCount },
                                    modifier = Modifier.testTag("yatech_next_joke_button")
                                ) {
                                    Text(PortalText.tr(language, "😄 Ще жарт", "😄 Noch ein Witz", "😄 Next joke", "😄 עוד בדיחה", "😄 Autre blague", "😄 Ещё шутка"))
                                }
                                OutlinedButton(
                                    onClick = onSyncNow,
                                    enabled = !isSyncing,
                                    modifier = Modifier.testTag("yatech_hero_sync_button")
                                ) {
                                    Text(
                                        if (isSyncing) {
                                            PortalText.tr(language, "Оновлення...", "Aktualisiere...", "Updating...", "מעדכן...", "Mise à jour...", "Обновление...")
                                        } else {
                                            PortalText.tr(language, "🔄 Оновити", "🔄 Aktualisieren", "🔄 Refresh", "🔄 רענן", "🔄 Actualiser", "🔄 Обновить")
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "yatech_search") {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("yatech_search_input"),
                        placeholder = {
                            Text(
                                PortalText.tr(
                                    language,
                                    uk = "Пошук техніки, моделі, SKU або бренду...",
                                    de = "Suche nach Gerät, Modell, SKU oder Marke...",
                                    en = "Search device, model, SKU or brand...",
                                    he = "חיפוש מוצר, דגם, SKU או מותג...",
                                    fr = "Rechercher appareil, modèle, SKU ou marque...",
                                    ru = "Поиск техники, модели, SKU или бренда..."
                                )
                            )
                        },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = PortalText.tr(language, "Очистити", "Löschen", "Clear", "נקה", "Effacer", "Очистить")
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                item(key = "yatech_modes") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = viewMode == YaTechViewMode.ALL && selectedCategoryId == null && selectedBrandId == null && selectedCondition == null,
                            onClick = {
                                viewMode = YaTechViewMode.ALL
                                selectedCategoryId = null
                                selectedSubCategory = null
                                selectedBrandId = null
                                selectedCondition = null
                            },
                            label = { Text(PortalText.tr(language, "Усі (${publicProducts.size})", "Alle (${publicProducts.size})", "All (${publicProducts.size})", "הכל (${publicProducts.size})", "Tous (${publicProducts.size})", "Все (${publicProducts.size})")) },
                            modifier = Modifier.testTag("yatech_chip_all")
                        )
                        FilterChip(
                            selected = selectedCategoryId == "special" && viewMode == YaTechViewMode.ALL,
                            onClick = {
                                if (selectedCategoryId == "special") {
                                    selectedCategoryId = null
                                } else {
                                    selectedCategoryId = "special"
                                    selectedSubCategory = null
                                    selectedBrandId = null
                                    selectedCondition = null
                                }
                                viewMode = YaTechViewMode.ALL
                            },
                            label = { Text(PortalText.tr(language, "🎁 Спецпропозиції ($specialPublicCount)", "🎁 Sonderangebote ($specialPublicCount)", "🎁 Specials ($specialPublicCount)", "🎁 מבצעים ($specialPublicCount)", "🎁 Promos ($specialPublicCount)", "🎁 Спецпредложения ($specialPublicCount)")) },
                            modifier = Modifier.testTag("yatech_chip_special")
                        )
                        FilterChip(
                            selected = viewMode == YaTechViewMode.CATEGORIES,
                            onClick = {
                                viewMode = YaTechViewMode.CATEGORIES
                                selectedCategoryId = null
                                selectedSubCategory = null
                                selectedBrandId = null
                            },
                            label = { Text(PortalText.tr(language, "Категорії (${visibleCategories.size})", "Kategorien (${visibleCategories.size})", "Categories (${visibleCategories.size})", "קטגוריות (${visibleCategories.size})", "Catégories (${visibleCategories.size})", "Категории (${visibleCategories.size})")) },
                            modifier = Modifier.testTag("yatech_chip_categories")
                        )
                        FilterChip(
                            selected = viewMode == YaTechViewMode.BRANDS,
                            onClick = {
                                viewMode = YaTechViewMode.BRANDS
                                selectedBrandId = null
                                selectedCategoryId = null
                                selectedSubCategory = null
                            },
                            label = { Text(PortalText.tr(language, "Бренди (${visibleBrands.size})", "Marken (${visibleBrands.size})", "Brands (${visibleBrands.size})", "מותגים (${visibleBrands.size})", "Marques (${visibleBrands.size})", "Бренды (${visibleBrands.size})")) },
                            modifier = Modifier.testTag("yatech_chip_brands")
                        )
                        FilterChip(
                            selected = viewMode == YaTechViewMode.IN_STOCK,
                            onClick = { viewMode = YaTechViewMode.IN_STOCK },
                            label = { Text(PortalText.tr(language, "В наявності", "Auf Lager", "In stock", "במלאי", "En stock", "В наличии")) },
                            modifier = Modifier.testTag("yatech_chip_instock")
                        )
                        FilterChip(
                            selected = selectedCondition == YaTechCondition.NEW,
                            onClick = {
                                selectedCondition = if (selectedCondition == YaTechCondition.NEW) null else YaTechCondition.NEW
                                viewMode = YaTechViewMode.ALL
                            },
                            label = { Text(PortalText.tr(language, "Нові ($newPublicCount)", "Neu ($newPublicCount)", "New ($newPublicCount)", "חדש ($newPublicCount)", "Neuf ($newPublicCount)", "Новые ($newPublicCount)")) },
                            modifier = Modifier.testTag("yatech_chip_new")
                        )
                        if (usedPublicCount > 0) {
                            FilterChip(
                                selected = selectedCondition == YaTechCondition.USED,
                                onClick = {
                                    selectedCondition = if (selectedCondition == YaTechCondition.USED) null else YaTechCondition.USED
                                    viewMode = YaTechViewMode.ALL
                                },
                                label = { Text(PortalText.tr(language, "Б/У ($usedPublicCount)", "Gebraucht ($usedPublicCount)", "Used ($usedPublicCount)", "יד שנייה ($usedPublicCount)", "Occasion ($usedPublicCount)", "Б/У ($usedPublicCount)")) },
                                modifier = Modifier.testTag("yatech_chip_used")
                            )
                        }
                        FilterChip(
                            selected = selectedCondition == YaTechCondition.DISCOUNTED,
                            onClick = {
                                selectedCondition = if (selectedCondition == YaTechCondition.DISCOUNTED) null else YaTechCondition.DISCOUNTED
                                viewMode = YaTechViewMode.ALL
                            },
                            label = { Text(PortalText.tr(language, "Уцінка ($discountedPublicCount)", "Reduziert ($discountedPublicCount)", "Discounted ($discountedPublicCount)", "מוזל ($discountedPublicCount)", "Déstockage ($discountedPublicCount)", "Уценка ($discountedPublicCount)")) },
                            modifier = Modifier.testTag("yatech_chip_discounted")
                        )
                    }
                }

                if (subCategoriesForSelected.size > 1) {
                    item(key = "yatech_subcats") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedSubCategory == null,
                                onClick = { selectedSubCategory = null },
                                label = { Text(PortalText.tr(language, "Усі підрозділи", "Alle Untergruppen", "All subcategories", "כל תתי-הקטגוריות", "Toutes sous-catégories", "Все подразделы")) }
                            )
                            subCategoriesForSelected.forEach { sc ->
                                FilterChip(
                                    selected = selectedSubCategory == sc,
                                    onClick = { selectedSubCategory = sc },
                                    label = { Text(sc) }
                                )
                            }
                        }
                    }
                }

                if (selectedCategoryId != null || selectedSubCategory != null || selectedBrandId != null || selectedCondition != null) {
                    item(key = "yatech_active_filter") {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            selectedCategoryId?.let { cid ->
                                categoryById[cid]?.let { cat ->
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = cat.localizedName(language),
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            selectedSubCategory?.let { sc ->
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = sc,
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            selectedBrandId?.let { bid ->
                                brandById[bid]?.let { br ->
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = br.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            selectedCondition?.let { cond ->
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = yaTechConditionColor(cond).copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = cond.label(language),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = yaTechConditionColor(cond),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    selectedCategoryId = null
                                    selectedSubCategory = null
                                    selectedBrandId = null
                                    selectedCondition = null
                                }
                            ) {
                                Text(PortalText.tr(language, "× Скинути", "× Zurücksetzen", "× Reset", "× איפוס", "× Réinitialiser", "× Сбросить"))
                            }
                        }
                    }
                }

                when {
                    viewMode == YaTechViewMode.CATEGORIES && selectedCategoryId == null -> {
                        items(visibleCategories, key = { "cat_${it.id}" }) { cat ->
                            val count = publicProducts.count { it.matchesCategory(cat.id) }
                            YaTechCategoryCard(
                                category = cat,
                                language = language,
                                count = count,
                                onClick = {
                                    selectedCategoryId = cat.id
                                    selectedSubCategory = null
                                    selectedBrandId = null
                                    viewMode = YaTechViewMode.ALL
                                }
                            )
                        }
                    }

                    viewMode == YaTechViewMode.BRANDS && selectedBrandId == null -> {
                        items(visibleBrands, key = { "brand_${it.id}" }) { br ->
                            val count = publicProducts.count { it.brandId == br.id }
                            YaTechBrandCard(
                                brand = br,
                                language = language,
                                count = count,
                                onClick = {
                                    selectedBrandId = br.id
                                    selectedCategoryId = null
                                    selectedSubCategory = null
                                    viewMode = YaTechViewMode.ALL
                                }
                            )
                        }
                    }

                    filteredProducts.isEmpty() -> {
                        item(key = "yatech_empty") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("🦝", style = MaterialTheme.typography.displaySmall)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = PortalText.tr(language, "Нічого не знайдено", "Nichts gefunden", "Nothing found", "לא נמצא דבר", "Aucun résultat", "Ничего не найдено"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Єнот усе перерив, але за таким фільтром порожньо. Спробуйте скинути фільтри.",
                                            de = "Nichts passendes gefunden. Bitte Filter zurücksetzen.",
                                            en = "No products match your filter. Try resetting filters.",
                                            he = "לא נמצאו מוצרים לפי המסנן. נסו לאפס מסננים.",
                                            fr = "Aucun produit ne correspond au filtre. Essayez de réinitialiser.",
                                            ru = "Енот всё перерыл, но по этому фильтру пусто. Попробуйте сбросить фильтры."
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    OutlinedButton(onClick = {
                                        searchQuery = ""
                                        selectedCategoryId = null
                                        selectedSubCategory = null
                                        selectedBrandId = null
                                        selectedCondition = null
                                        viewMode = YaTechViewMode.ALL
                                    }) {
                                        Text(PortalText.tr(language, "Показати весь каталог", "Gesamten Katalog zeigen", "Show full catalog", "הצג קטלוג מלא", "Voir tout le catalogue", "Показать весь каталог"))
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        val shownProducts = filteredProducts.take(visibleLimit)
                        items(shownProducts, key = { "prod_${it.id}" }) { product ->
                            YaTechProductCard(
                                product = product,
                                category = categoryById[product.categoryId],
                                settings = settings,
                                language = language,
                                onClick = { detailProduct = product }
                            )
                        }
                        if (filteredProducts.size > visibleLimit) {
                            item(key = "yatech_load_more") {
                                OutlinedButton(
                                    onClick = { visibleLimit += 60 },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp, bottom = 8.dp)
                                        .testTag("yatech_load_more_button")
                                ) {
                                    Text(PortalText.tr(
                                        language,
                                        uk = "Показати ще (${filteredProducts.size - visibleLimit})",
                                        de = "Mehr anzeigen (${filteredProducts.size - visibleLimit})",
                                        en = "Show more (${filteredProducts.size - visibleLimit})",
                                        he = "הצג עוד (${filteredProducts.size - visibleLimit})",
                                        fr = "Voir plus (${filteredProducts.size - visibleLimit})",
                                        ru = "Показать ещё (${filteredProducts.size - visibleLimit})"
                                    ))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    detailProduct?.let { prod ->
        YaTechProductDetailDialog(
            product = prod,
            category = categoryById[prod.categoryId],
            settings = settings,
            language = language,
            isAdmin = isAdminAuthenticated,
            onDismiss = { detailProduct = null },
            onOpenAdmin = {
                detailProduct = null
                onOpenAdmin()
            },
            onShowMessage = onShowMessage
        )
    }
}

@Composable
private fun YaTechCategoryCard(
    category: YaTechCategory,
    language: PortalLanguage,
    count: Int,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val catName = category.localizedName(language)
            val catTagline = category.localizedTagline(language)
            YaTechProductImage(
                imageUrl = "",
                categoryId = category.id,
                contentDescription = catName,
                modifier = Modifier
                    .size(width = 76.dp, height = 58.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = catName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (catTagline.isNotBlank()) {
                    Text(
                        text = catTagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun YaTechBrandCard(
    brand: YaTechBrand,
    language: PortalLanguage,
    count: Int,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = brand.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                val brNote = brand.localizedNote(language)
                if (brNote.isNotBlank()) {
                    Text(
                        text = brNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = PortalText.tr(language, "$count поз.", "$count Art.", "$count items", "$count פריטים", "$count réf.", "$count поз."),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun YaTechProductCard(
    product: YaTechProduct,
    category: YaTechCategory?,
    settings: YaTechSettings,
    language: PortalLanguage,
    onClick: () -> Unit
) {
    val locProduct = remember(product, language) { product.localized(language) }
    val availColor = yaTechAvailabilityColor(product.availability)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("yatech_product_card_${product.id}")
    ) {
        Column {
            val studioFit = isYaTechStudioPhoto(product.imageUrl)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .background(if (studioFit) Color.White else Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                if (!studioFit) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(yaTechCategoryGradient(product.categoryId))
                    )
                }
                YaTechProductImage(
                    imageUrl = product.imageUrl,
                    categoryId = product.categoryId,
                    contentDescription = locProduct.title,
                    contentScale = if (studioFit) ContentScale.Fit else ContentScale.Crop,
                    modifier = if (studioFit) {
                        Modifier.fillMaxSize().padding(8.dp)
                    } else {
                        Modifier.fillMaxSize()
                    }
                )
                YaHalyavaLogoWatermarkStamp(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp),
                    size = 48.dp,
                    alpha = 0.96f,
                    logoResId = R.drawable.yatech_logo
                )
                val isSpecialItem = product.isSpecial || product.categoryId == "special"
                if (product.condition != YaTechCondition.NEW || isSpecialItem || product.isFeatured) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (product.condition == YaTechCondition.DISCOUNTED || product.condition == YaTechCondition.USED) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = if (product.condition == YaTechCondition.DISCOUNTED) Color(0xFFF59E0B) else Color(0xFF4F46E5)
                            ) {
                                Text(
                                    text = product.condition.label(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (isSpecialItem) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color(0xFF1FB3CD)
                            ) {
                                Text(
                                    text = PortalText.tr(language, "Спецціна", "Sonderpreis", "Special", "מבצע", "Promo", "Спеццена"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (product.isFeatured) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = AmberGold
                            ) {
                                Text(
                                    text = PortalText.tr(language, "ТОП", "TOP", "TOP", "מומלץ", "TOP", "ТОП"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF1F1600),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
                if (product.videoUrl.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Color(0xCC0F172A),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = PortalText.tr(language, "Відео", "Video", "Video", "וידאו", "Vidéo", "Видео"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = availColor,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = product.availability.label(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "${product.brandName} • ${product.subCategory.ifBlank { category?.localizedName(language) ?: "YaTech" }}" +
                        if (product.sku.isNotBlank()) " • ${product.sku}" else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = availColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = locProduct.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (locProduct.summary.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = locProduct.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = settings.formatPrice(product.priceUah, language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = CoralPrimary
                    )
                    Text(
                        text = if (product.specs.isNotEmpty()) {
                            PortalText.tr(
                                language,
                                uk = "Хар-ки (${product.specs.size}) →",
                                de = "Daten (${product.specs.size}) →",
                                en = "Specs (${product.specs.size}) →",
                                he = "מפרט (${product.specs.size}) ←",
                                fr = "Fiche (${product.specs.size}) →",
                                ru = "Хар-ки (${product.specs.size}) →"
                            )
                        } else {
                            PortalText.tr(language, "Детальніше →", "Details →", "Details →", "פרטים ←", "Détails →", "Подробнее →")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldSecondary
                    )
                }
            }
        }
    }
}

@Composable
internal fun YaTechProductDetailDialog(
    product: YaTechProduct,
    category: YaTechCategory?,
    settings: YaTechSettings,
    language: PortalLanguage,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onOpenAdmin: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val locProduct = remember(product, language) { product.localized(language) }
    val priceText = settings.formatPrice(product.priceUah, language)
    val availColor = yaTechAvailabilityColor(product.availability)
    var playVideo by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyColumn(modifier = Modifier.padding(16.dp)) {
                item {
                    val detailStudioFit = isYaTechStudioPhoto(product.imageUrl)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (detailStudioFit) Color.White else Color(0xFF0F172A)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (playVideo && product.videoUrl.isNotBlank()) {
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        val controller = MediaController(ctx)
                                        controller.setAnchorView(this)
                                        setMediaController(controller)
                                        setVideoURI(Uri.parse(product.videoUrl))
                                        setOnPreparedListener { mp ->
                                            mp.isLooping = false
                                            start()
                                        }
                                        setOnErrorListener { _, _, _ ->
                                            onShowMessage(PortalText.tr(language, "Не вдалося відтворити відео", "Video konnte nicht abgespielt werden", "Could not play video", "לא ניתן להפעיל וידאו", "Impossible de lire la vidéo", "Не удалось воспроизвести видео"))
                                            true
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            YaTechProductImage(
                                imageUrl = product.imageUrl,
                                categoryId = product.categoryId,
                                contentDescription = locProduct.title,
                                contentScale = if (detailStudioFit) ContentScale.Fit else ContentScale.Crop,
                                modifier = if (detailStudioFit) {
                                    Modifier.fillMaxSize().padding(10.dp)
                                } else {
                                    Modifier.fillMaxSize()
                                }
                            )
                            YaHalyavaLogoWatermarkStamp(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp),
                                size = 64.dp,
                                alpha = 0.97f,
                                logoResId = R.drawable.yatech_logo
                            )
                            if (product.videoUrl.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = CoralPrimary.copy(alpha = 0.92f),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(99.dp))
                                        .clickable { playVideo = true }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            PortalText.tr(language, "Дивитися відео", "Video ansehen", "Watch video", "צפה בוידאו", "Voir la vidéo", "Смотреть видео"),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color.Black.copy(alpha = 0.55f)
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = PortalText.tr(language, "Закрити", "Schließen", "Close", "סגור", "Fermer", "Закрыть"),
                                    tint = Color.White,
                                    modifier = Modifier.padding(6.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${product.brandName} • ${category?.localizedName(language) ?: "YaTech"}" +
                                if (product.subCategory.isNotBlank()) " • ${product.subCategory}" else "",
                            style = MaterialTheme.typography.labelLarge,
                            color = CoralPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (!product.isPublished) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = Color(0x2664748B)
                                ) {
                                    Text(
                                        text = PortalText.tr(language, "Приховано", "Ausgeblendet", "Hidden", "מוסתר", "Masqué", "Скрыто"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF475569),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (product.isSpecial || product.categoryId == "special") {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = Color(0xFF1FB3CD)
                                ) {
                                    Text(
                                        text = PortalText.tr(language, "Спецціна", "Sonderpreis", "Special", "מבצע", "Promo", "Спеццена"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            val condColor = yaTechConditionColor(product.condition)
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = condColor.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = product.condition.label(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = condColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = availColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = product.availability.label(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = availColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = locProduct.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = priceText,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = CoralPrimary
                    )
                    Text(
                        text = product.availability.funText(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (locProduct.description.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = locProduct.description,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (product.specs.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = PortalText.tr(language, "Характеристики", "Technische Daten", "Specifications", "מפרט טכני", "Caractéristiques", "Характеристики"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                product.specs.forEach { spec ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = spec.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(0.45f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = spec.value,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.weight(0.55f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldSecondary.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = settings.localizedOrderNote(language),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val tg = settings.orderTelegram.trim().trimStart('@').ifBlank { "yahalyavaua" }
                            val skuPart = if (product.sku.isNotBlank()) " (SKU: ${product.sku})" else ""
                            val msg = PortalText.tr(
                                language,
                                uk = "Вітаю! Цікавить товар у вітрині YaTech:\n${locProduct.title}$skuPart\nБренд: ${product.brandName}\nЦіна: $priceText",
                                de = "Hallo! Ich interessiere mich für einen YaTech-Artikel:\n${locProduct.title}$skuPart\nMarke: ${product.brandName}\nPreis: $priceText",
                                en = "Hello! I'm interested in a YaTech item:\n${locProduct.title}$skuPart\nBrand: ${product.brandName}\nPrice: $priceText",
                                he = "שלום! אני מתעניין במוצר ב-YaTech:\n${locProduct.title}$skuPart\nמותג: ${product.brandName}\nמחיר: $priceText",
                                fr = "Bonjour ! Je suis intéressé par un article YaTech :\n${locProduct.title}$skuPart\nMarque : ${product.brandName}\nPrix : $priceText",
                                ru = "Здравствуйте! Интересует товар в витрине YaTech:\n${locProduct.title}$skuPart\nБренд: ${product.brandName}\nЦена: $priceText"
                            )
                            val finalMsg = com.example.firebase.GrowthAffiliateRepository.appendRefToTelegramMessage(context, msg)
                            val url = "https://t.me/${Uri.encode(tg)}?text=${Uri.encode(finalMsg)}"
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }.onFailure {
                                onShowMessage(PortalText.tr(language, "Не вдалося відкрити Telegram", "Telegram konnte nicht geöffnet werden", "Could not open Telegram", "לא ניתן לפתוח טלגרם", "Impossible d'ouvrir Telegram", "Не удалось открыть Telegram"))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("yatech_order_telegram_button")
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(PortalText.tr(language, "Замовити / Запитати в Telegram", "In Telegram anfragen / bestellen", "Order / Ask on Telegram", "הזמן / שאל בטלגרם", "Commander / Demander sur Telegram", "Заказать / Спросить в Telegram"))
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (product.sku.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(product.sku))
                                    onShowMessage(PortalText.tr(language, "Артикул скопійовано: ${product.sku}", "Artikelnummer kopiert: ${product.sku}", "SKU copied: ${product.sku}", "מק\"ט הועתק: ${product.sku}", "Référence copiée : ${product.sku}", "Артикул скопирован: ${product.sku}"))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(product.sku, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (settings.orderPhone.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:${settings.orderPhone}"))
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(PortalText.tr(language, "Дзвінок", "Anrufen", "Call", "חיוג", "Appeler", "Звонок"))
                            }
                        }
                        if (isAdmin) {
                            OutlinedButton(onClick = onOpenAdmin) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(PortalText.tr(language, "Адмін", "Admin", "Admin", "מנהל", "Admin", "Админ"))
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    val refScope = androidx.compose.runtime.rememberCoroutineScope()
                    var showRefWallet by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                    OutlinedButton(
                        onClick = {
                            refScope.launch {
                                val res = com.example.firebase.GrowthAffiliateRepository.loadOrEnrollPartner(context)
                                res.onSuccess { p ->
                                    val link = com.example.firebase.GrowthAffiliateRepository.buildPartnerLink(
                                        "YATECH_PRODUCT",
                                        product.id.toString(),
                                        p.refCode
                                    )
                                    clipboard.setText(AnnotatedString(link))
                                    onShowMessage("Реф-посилання скопійовано (${p.refCode})")
                                }.onFailure {
                                    showRefWallet = true
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("yatech_product_ref_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(PortalText.tr(language, "Реф-посилання % (заробити з продажу)", "Ref-Link %", "Ref link % (earn)", "קישור הפניה %", "Lien ref %", "Реф-ссылка % (заработать с продажи)"))
                    }
                    if (showRefWallet) {
                        com.example.ui.components.PartnerWalletDialog(
                            onDismiss = { showRefWallet = false },
                            onShowMessage = onShowMessage
                        )
                    }
                    if (!product.isLinkApproved) {
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Зовнішнє посилання заблоковано до перевірки адміном.",
                                    de = "Externer Link bis zur Prüfung durch den Admin gesperrt.",
                                    en = "External link is locked until admin review.",
                                    he = "קישור חיצוני חסום עד אישור המנהל.",
                                    fr = "Lien externe bloqué jusqu'à validation par l'administrateur.",
                                    ru = "Внешняя ссылка заблокирована до проверки админом."
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
