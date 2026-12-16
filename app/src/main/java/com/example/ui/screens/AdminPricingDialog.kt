package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.AdDurationUnit
import com.example.data.model.AdPlacementSlot
import com.example.data.model.AdPricingPlanEntity
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdminPricingPlanEditorDialog(
    initialPlan: AdPricingPlanEntity?,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onSave: (AdPricingPlanEntity) -> Unit
) {
    var title by remember { mutableStateOf(initialPlan?.title.orEmpty()) }
    var description by remember { mutableStateOf(initialPlan?.description.orEmpty()) }
    var slot by remember { mutableStateOf(AdPlacementSlot.fromName(initialPlan?.slot ?: AdPlacementSlot.HEADER_BANNER.name)) }
    var durationUnit by remember { mutableStateOf(AdDurationUnit.fromName(initialPlan?.durationUnit ?: AdDurationUnit.HOURS.name)) }
    var durationValueText by remember { mutableStateOf((initialPlan?.durationValue ?: 24).toString()) }
    var priceUah by remember { mutableStateOf(initialPlan?.priceUah ?: "490") }
    var priceEur by remember { mutableStateOf(initialPlan?.priceEur ?: "11.00") }
    var priceUsd by remember { mutableStateOf(initialPlan?.priceUsd ?: "12.00") }
    var priceBtc by remember { mutableStateOf(initialPlan?.priceBtc ?: "0.00013") }
    var sortOrderText by remember { mutableStateOf((initialPlan?.sortOrder ?: 0).toString()) }
    var isActive by remember { mutableStateOf(initialPlan?.isActive ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialPlan == null) {
                            PortalText.tr(language, "Новий тариф реклами", "Neuer Tarif", "New Ad Pricing Plan", "תוכנית תמחור חדשה", "Nouveau tarif", "Новый тариф рекламы")
                        } else {
                            PortalText.tr(language, "Редагувати тариф і ціни", "Tarif & Preise bearbeiten", "Edit Ad Plan & Prices", "ערוך מחירים", "Modifier tarif", "Редактировать расценки")
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMsg = null
                    },
                    label = { Text(PortalText.tr(language, "Назва тарифу *", "Tarifname *", "Plan Name *", "שם תוכנית *", "Nom du tarif *", "Название тарифа *")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pricing_plan_title_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(PortalText.tr(language, "Опис тарифу", "Beschreibung", "Description", "תיאור", "Description", "Описание тарифа")) },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = PortalText.tr(language, "Слот розміщення", "Platzierung", "Placement Slot", "מיקום", "Emplacement", "Слот размещения"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdPlacementSlot.entries.forEach { s ->
                        FilterChip(
                            selected = slot == s,
                            onClick = { slot = s },
                            label = { Text(s.label(language)) }
                        )
                    }
                }

                Text(
                    text = PortalText.tr(language, "Тривалість показу", "Laufzeit", "Duration", "משך זמן", "Durée", "Длительность показа"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdDurationUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = durationUnit == unit,
                            onClick = { durationUnit = unit },
                            label = { Text(unit.label(language)) }
                        )
                    }
                }

                if (durationUnit != AdDurationUnit.UNLIMITED) {
                    OutlinedTextField(
                        value = durationValueText,
                        onValueChange = { durationValueText = it.filter { ch -> ch.isDigit() }.take(5) },
                        label = { Text(PortalText.tr(language, "Тривалість (число)", "Dauer (Wert)", "Duration Value", "כמות", "Durée", "Длительность (число)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Ціни в 4 валютах (₴ / € / $ / ₿)",
                        de = "Preise in 4 Währungen (₴ / € / $ / ₿)",
                        en = "Prices in 4 Currencies (₴ / € / $ / ₿)",
                        he = "מחירים ב-4 מטבעות (₴ / € / $ / ₿)",
                        fr = "Prix en 4 devises (₴ / € / $ / ₿)",
                        ru = "Цены в 4 валютах (₴ / € / $ / ₿)"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldSecondary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceUah,
                        onValueChange = { priceUah = it },
                        label = { Text("UAH (₴)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("plan_price_uah")
                    )
                    OutlinedTextField(
                        value = priceEur,
                        onValueChange = { priceEur = it },
                        label = { Text("EUR (€)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("plan_price_eur")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceUsd,
                        onValueChange = { priceUsd = it },
                        label = { Text("USD ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("plan_price_usd")
                    )
                    OutlinedTextField(
                        value = priceBtc,
                        onValueChange = { priceBtc = it },
                        label = { Text("Bitcoin (₿)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("plan_price_btc")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = sortOrderText,
                        onValueChange = { sortOrderText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(PortalText.tr(language, "Порядок", "Sortierung", "Order", "סדר", "Ordre", "Порядок")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(PortalText.tr(language, "Активний", "Aktiv", "Active", "פעיל", "Actif", "Активен"))
                        Switch(checked = isActive, onCheckedChange = { isActive = it })
                    }
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = {
                        if (title.trim().isEmpty()) {
                            errorMsg = PortalText.tr(language, "Введіть назву тарифу.", "Tarifname fehlt.", "Enter plan title.", "הזן שם.", "Nom requis.", "Введите название тарифа.")
                            return@Button
                        }
                        onSave(
                            AdPricingPlanEntity(
                                id = initialPlan?.id ?: 0L,
                                title = title.trim(),
                                description = description.trim(),
                                slot = slot.name,
                                durationValue = if (durationUnit == AdDurationUnit.UNLIMITED) 0 else (durationValueText.toIntOrNull() ?: 1).coerceAtLeast(1),
                                durationUnit = durationUnit.name,
                                priceUah = priceUah.trim().ifBlank { "0" },
                                priceEur = priceEur.trim().ifBlank { "0" },
                                priceUsd = priceUsd.trim().ifBlank { "0" },
                                priceBtc = priceBtc.trim().ifBlank { "0" },
                                isActive = isActive,
                                sortOrder = sortOrderText.toIntOrNull() ?: 0
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_pricing_plan_button")
                ) {
                    Text(
                        PortalText.tr(language, "Зберегти тариф", "Tarif speichern", "Save Plan", "שמור תוכנית", "Enregistrer", "Сохранить тариф"),
                        color = Color.White
                    )
                }
            }
        }
    }
}
