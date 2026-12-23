package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.PortalLanguage
import com.example.data.model.YaTechAvailability
import com.example.data.model.YaTechBrand
import com.example.data.model.YaTechCatalogSnapshot
import com.example.data.model.YaTechCategory
import com.example.data.model.YaTechProduct
import com.example.data.model.YaTechSettings
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
internal fun YaTechAdminTab(
    language: PortalLanguage,
    catalog: YaTechCatalogSnapshot,
    settings: YaTechSettings,
    isSyncing: Boolean,
    onSaveSettings: (YaTechSettings) -> Unit,
    onSyncNow: () -> Unit,
    onApproveAll: () -> Unit,
    onSaveProduct: (YaTechProduct) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onSaveCategory: (YaTechCategory) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveBrand: (YaTechBrand) -> Unit,
    onDeleteBrand: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var subTab by remember { mutableStateOf("PRODUCTS") } // PRODUCTS | CATEGORIES | BRANDS
    var filterKey by remember { mutableStateOf("ALL") } // ALL | REVIEW | IN_STOCK | HIDDEN
    var editingProduct by remember { mutableStateOf<YaTechProduct?>(null) }
    var showProductDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<YaTechCategory?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var editingBrand by remember { mutableStateOf<YaTechBrand?>(null) }
    var showBrandDialog by remember { mutableStateOf(false) }

    var markupText by remember(settings.markupPercent) { mutableStateOf(settings.markupPercent.toString()) }
    var tgText by remember(settings.orderTelegram) { mutableStateOf(settings.orderTelegram) }
    var phoneText by remember(settings.orderPhone) { mutableStateOf(settings.orderPhone) }

    val reviewCount = catalog.products.count { !it.isPublished || !it.isLinkApproved }
    val inStockCount = catalog.products.count { it.availability == YaTechAvailability.IN_STOCK }
    val hiddenCount = catalog.products.count { !it.isPublished }

    val filteredProducts = remember(catalog.products, filterKey) {
        catalog.products.filter { p ->
            when (filterKey) {
                "REVIEW" -> !p.isPublished || !p.isLinkApproved
                "IN_STOCK" -> p.availability == YaTechAvailability.IN_STOCK
                "HIDDEN" -> !p.isPublished
                else -> true
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "yt_adm_settings") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "⚡ Керування вітриною YaTech",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Товарів: ${catalog.products.size} • Брендів: ${catalog.brands.size} • Категорій: ${catalog.categories.size} • На перевірці: $reviewCount",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Показувати YaTech у меню", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = settings.isEnabled,
                            onCheckedChange = {
                                onSaveSettings(settings.copy(isEnabled = it))
                                onShowMessage(if (it) "YaTech увімкнено" else "YaTech приховано")
                            },
                            modifier = Modifier.testTag("yatech_admin_enable_switch")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Показувати ціни", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = settings.showPrices,
                            onCheckedChange = { onSaveSettings(settings.copy(showPrices = it)) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Автозбір у чернетку", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = settings.draftUntilApproved,
                            onCheckedChange = { onSaveSettings(settings.copy(draftUntilApproved = it)) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = markupText,
                            onValueChange = { markupText = it.filter { ch -> ch.isDigit() || ch == '-' } },
                            label = { Text("Націнка %") },
                            singleLine = true,
                            modifier = Modifier.weight(0.35f)
                        )
                        OutlinedTextField(
                            value = tgText,
                            onValueChange = { tgText = it },
                            label = { Text("Telegram @") },
                            singleLine = true,
                            modifier = Modifier.weight(0.65f)
                        )
                    }
                    OutlinedTextField(
                        value = phoneText,
                        onValueChange = { phoneText = it },
                        label = { Text("Телефон (необов'язково)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onSaveSettings(
                                    settings.copy(
                                        markupPercent = (markupText.toIntOrNull() ?: 0).coerceIn(-50, 300),
                                        orderTelegram = tgText.trim().trimStart('@'),
                                        orderPhone = phoneText.trim()
                                    )
                                )
                                onShowMessage("Налаштування YaTech збережено!")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                        ) {
                            Text("💾 Зберегти")
                        }
                        OutlinedButton(onClick = onSyncNow, enabled = !isSyncing) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isSyncing) "Оновлення..." else "Оновити")
                        }
                        OutlinedButton(onClick = {
                            onApproveAll()
                            onShowMessage("Усі товари YaTech схвалено!")
                        }) {
                            Text("✓ Схвалити всі")
                        }
                    }
                }
            }
        }

        item(key = "yt_adm_subtabs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = subTab == "PRODUCTS",
                    onClick = { subTab = "PRODUCTS" },
                    label = { Text("Товари (${catalog.products.size})") }
                )
                FilterChip(
                    selected = subTab == "CATEGORIES",
                    onClick = { subTab = "CATEGORIES" },
                    label = { Text("Категорії (${catalog.categories.size})") }
                )
                FilterChip(
                    selected = subTab == "BRANDS",
                    onClick = { subTab = "BRANDS" },
                    label = { Text("Бренди (${catalog.brands.size})") }
                )
            }
        }

        when (subTab) {
            "PRODUCTS" -> {
                item(key = "yt_adm_prod_actions") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                editingProduct = null
                                showProductDialog = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("yatech_admin_add_product_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Додати товар YaTech")
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = filterKey == "ALL",
                                onClick = { filterKey = "ALL" },
                                label = { Text("Усі (${catalog.products.size})") }
                            )
                            FilterChip(
                                selected = filterKey == "REVIEW",
                                onClick = { filterKey = "REVIEW" },
                                label = { Text("🔒 На перевірці ($reviewCount)") }
                            )
                            FilterChip(
                                selected = filterKey == "IN_STOCK",
                                onClick = { filterKey = "IN_STOCK" },
                                label = { Text("В наявності ($inStockCount)") }
                            )
                            FilterChip(
                                selected = filterKey == "HIDDEN",
                                onClick = { filterKey = "HIDDEN" },
                                label = { Text("Приховані ($hiddenCount)") }
                            )
                        }
                    }
                }
                items(filteredProducts, key = { "adm_prod_${it.id}" }) { p ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = p.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${p.brandName} • ${settings.formatPrice(p.priceUah, language)} • " +
                                            (if (p.isLinkApproved) "✓ Перевірено" else "🔒 На перевірці"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (p.isLinkApproved) EmeraldSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = p.isPublished,
                                    onCheckedChange = { onSaveProduct(p.copy(isPublished = it)) }
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val nextApproved = !p.isLinkApproved
                                        onSaveProduct(
                                            p.copy(
                                                isLinkApproved = nextApproved,
                                                isPublished = if (nextApproved) true else p.isPublished
                                            )
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (p.isLinkApproved) Icons.Rounded.Lock else Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (p.isLinkApproved) "Закрити" else "Схвалити")
                                }
                                IconButton(onClick = {
                                    editingProduct = p
                                    showProductDialog = true
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Редагувати")
                                }
                                IconButton(onClick = {
                                    onDeleteProduct(p.id)
                                    onShowMessage("Товар видалено")
                                }) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "Видалити",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            "CATEGORIES" -> {
                item(key = "yt_adm_add_cat") {
                    Button(
                        onClick = {
                            editingCategory = null
                            showCategoryDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Нова категорія")
                    }
                }
                items(catalog.categories, key = { "adm_cat_${it.id}" }) { c ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(c.emoji, style = MaterialTheme.typography.headlineSmall)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.nameUk, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (c.taglineUk.isNotBlank()) {
                                    Text(
                                        c.taglineUk,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(onClick = {
                                editingCategory = c
                                showCategoryDialog = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Редагувати")
                            }
                            IconButton(onClick = { onDeleteCategory(c.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Видалити", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            else -> {
                item(key = "yt_adm_add_brand") {
                    Button(
                        onClick = {
                            editingBrand = null
                            showBrandDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Новий бренд")
                    }
                }
                items(catalog.brands, key = { "adm_brand_${it.id}" }) { b ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(b.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (b.noteUk.isNotBlank()) {
                                    Text(
                                        b.noteUk,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(onClick = {
                                editingBrand = b
                                showBrandDialog = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Редагувати")
                            }
                            IconButton(onClick = { onDeleteBrand(b.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Видалити", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProductDialog) {
        YaTechProductEditorDialog(
            existing = editingProduct,
            categories = catalog.categories,
            brands = catalog.brands,
            onDismiss = { showProductDialog = false },
            onSave = {
                onSaveProduct(it)
                showProductDialog = false
                onShowMessage("Товар YaTech збережено!")
            }
        )
    }

    if (showCategoryDialog) {
        YaTechSimpleEditorDialog(
            title = if (editingCategory == null) "Нова категорія" else "Редагувати категорію",
            initialName = editingCategory?.nameUk.orEmpty(),
            initialEmoji = editingCategory?.emoji ?: "⚡",
            initialNote = editingCategory?.taglineUk.orEmpty(),
            showEmoji = true,
            onDismiss = { showCategoryDialog = false },
            onSave = { name, emoji, note ->
                val base = editingCategory ?: YaTechCategory(
                    id = "cat_${System.currentTimeMillis()}",
                    nameUk = name,
                    sortOrder = catalog.categories.size + 1
                )
                onSaveCategory(base.copy(nameUk = name, emoji = emoji, taglineUk = note))
                showCategoryDialog = false
            }
        )
    }

    if (showBrandDialog) {
        YaTechSimpleEditorDialog(
            title = if (editingBrand == null) "Новий бренд" else "Редагувати бренд",
            initialName = editingBrand?.name.orEmpty(),
            initialEmoji = "",
            initialNote = editingBrand?.noteUk.orEmpty(),
            showEmoji = false,
            onDismiss = { showBrandDialog = false },
            onSave = { name, _, note ->
                val base = editingBrand ?: YaTechBrand(
                    id = "br_${System.currentTimeMillis()}",
                    name = name
                )
                onSaveBrand(base.copy(name = name, noteUk = note))
                showBrandDialog = false
            }
        )
    }
}

@Composable
private fun YaTechProductEditorDialog(
    existing: YaTechProduct?,
    categories: List<YaTechCategory>,
    brands: List<YaTechBrand>,
    onDismiss: () -> Unit,
    onSave: (YaTechProduct) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var sku by remember { mutableStateOf(existing?.sku.orEmpty()) }
    var priceText by remember { mutableStateOf(existing?.priceUah?.toString().orEmpty()) }
    var categoryId by remember { mutableStateOf(existing?.categoryId ?: categories.firstOrNull()?.id ?: "video") }
    var brandId by remember { mutableStateOf(existing?.brandId ?: brands.firstOrNull()?.id ?: "hikvision") }
    var availability by remember { mutableStateOf(existing?.availability ?: YaTechAvailability.IN_STOCK) }
    var summary by remember { mutableStateOf(existing?.summary.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var imageUrl by remember { mutableStateOf(existing?.imageUrl.orEmpty()) }
    var isPublished by remember { mutableStateOf(existing?.isPublished ?: true) }
    var isApproved by remember { mutableStateOf(existing?.isLinkApproved ?: true) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = if (existing == null) "Новий товар YaTech" else "Редагувати товар",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Назва товару *") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it.filter(Char::isDigit) },
                            label = { Text("Базова ціна") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sku,
                            onValueChange = { sku = it },
                            label = { Text("SKU") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { c ->
                            FilterChip(
                                selected = categoryId == c.id,
                                onClick = { categoryId = c.id },
                                label = { Text("${c.emoji} ${c.nameUk}") }
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        brands.forEach { b ->
                            FilterChip(
                                selected = brandId == b.id,
                                onClick = { brandId = b.id },
                                label = { Text(b.name) }
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        YaTechAvailability.entries.forEach { av ->
                            FilterChip(
                                selected = availability == av,
                                onClick = { availability = av },
                                label = { Text(av.labelUk) }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = { Text("Фото URL (https://...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = summary,
                        onValueChange = { summary = it },
                        label = { Text("Короткий опис") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Детальний опис") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Опубліковано")
                        Switch(checked = isPublished, onCheckedChange = { isPublished = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Схвалено")
                        Switch(checked = isApproved, onCheckedChange = { isApproved = it })
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) { Text("Скасувати") }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (title.trim().isEmpty()) return@Button
                                val brandName = brands.firstOrNull { it.id == brandId }?.name ?: "YaTech"
                                onSave(
                                    YaTechProduct(
                                        id = existing?.id ?: "yt_man_${System.currentTimeMillis()}",
                                        sku = sku.trim(),
                                        title = title.trim(),
                                        categoryId = categoryId,
                                        brandId = brandId,
                                        brandName = brandName,
                                        priceUah = priceText.toIntOrNull()?.takeIf { it > 0 },
                                        availability = availability,
                                        summary = summary.trim(),
                                        description = description.trim(),
                                        imageUrl = imageUrl.trim(),
                                        origin = existing?.origin ?: "MANUAL",
                                        isPublished = isPublished,
                                        isLinkApproved = isApproved,
                                        isFeatured = existing?.isFeatured ?: false
                                    )
                                )
                            },
                            enabled = title.trim().isNotEmpty()
                        ) {
                            Text("Зберегти")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YaTechSimpleEditorDialog(
    title: String,
    initialName: String,
    initialEmoji: String,
    initialNote: String,
    showEmoji: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, emoji: String, note: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var emoji by remember { mutableStateOf(initialEmoji) }
    var note by remember { mutableStateOf(initialNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Назва *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (showEmoji) {
                    OutlinedTextField(
                        value = emoji,
                        onValueChange = { emoji = it },
                        label = { Text("Емодзі") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Короткий опис") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.trim().isNotEmpty()) onSave(name.trim(), emoji.trim().ifBlank { "⚡" }, note.trim()) },
                enabled = name.trim().isNotEmpty()
            ) {
                Text("Зберегти")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Скасувати") }
        }
    )
}
