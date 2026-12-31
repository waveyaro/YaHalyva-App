package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.firebase.AccessCheckResult
import com.example.firebase.FullBlockStatus
import com.example.ui.theme.CoralPrimary

@Composable
fun BlockedAccessOverlay(
    status: FullBlockStatus,
    onRecheck: () -> Unit
) {
    val context = LocalContext.current
    val remaining = if (status.untilMillis > 0L) {
        AccessCheckResult(blocked = true, blockedUntilMillis = status.untilMillis).formatRemainingUk()
    } else if (status.kind == "COUNTRY") {
        "Постійне обмеження регіону"
    } else {
        "Назавжди"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF70F172A))
            .safeDrawingPadding()
            .padding(20.dp)
            .testTag("blocked_access_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1E293B),
            border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Block,
                    contentDescription = "Доступ обмежено",
                    tint = CoralPrimary,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "Доступ обмежено",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = status.message.ifBlank {
                        "Доступ до порталу YaHalyava з вашого регіону або IP тимчасово обмежено адміністратором."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xAA0F172A),
                    border = BorderStroke(1.dp, Color(0x3394A3B8)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val countrySuffix = if (status.countryCode.isNotBlank()) {
                            " (${status.countryCode}${if (status.countryName.isNotBlank()) " • ${status.countryName}" else ""})"
                        } else ""
                        Text(
                            text = "Причина: ${status.reason.ifBlank { "Політика безпеки" }}$countrySuffix",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE2E8F0)
                        )
                        Text(
                            text = "Термін: $remaining",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE2E8F0)
                        )
                        if (status.ip.isNotBlank()) {
                            Text(
                                text = "IP: ${status.ip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE2E8F0)
                            )
                        }
                        if (status.incidentId.isNotBlank()) {
                            Text(
                                text = "Код звернення: ${status.incidentId}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRecheck,
                        modifier = Modifier.weight(1f).testTag("blocked_recheck_button"),
                        border = BorderStroke(1.dp, Color(0x5594A3B8))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Оновити", color = Color.White)
                    }
                    Button(
                        onClick = {
                            runCatching {
                                val mail = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:waveyaro@gmail.com?subject=" + Uri.encode("YaHalyava Access Review ${status.incidentId}"))
                                }
                                context.startActivity(mail)
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("blocked_appeal_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Звернутися")
                    }
                }
            }
        }
    }
}
