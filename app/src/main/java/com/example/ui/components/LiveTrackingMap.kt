package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.SecurityGuard
import com.example.data.model.SosAlert
import com.example.data.util.PhotoEncodingUtils
import com.example.data.util.SecurityDateUtils
import com.example.ui.theme.OmzooAmber
import com.example.ui.theme.OmzooChampagneSoft
import com.example.ui.theme.OmzooEmerald
import com.example.ui.theme.OmzooGoldBorder
import com.example.ui.theme.OmzooGoldBorderSubtle
import com.example.ui.theme.OmzooGoldDeep
import com.example.ui.theme.OmzooGoldGradient
import com.example.ui.theme.OmzooGoldPrimary
import com.example.ui.theme.OmzooPureWhite
import com.example.ui.theme.OmzooRose
import com.example.ui.theme.OmzooRoyalGoldButtonGradient
import com.example.ui.theme.OmzooSoftIvory
import com.example.ui.theme.OmzooTextBlack
import com.example.ui.theme.OmzooTextDarkGrey
import java.util.Locale
import kotlin.math.abs

@Composable
fun GoldenGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = if (enabled) OmzooRoyalGoldButtonGradient
                    else Brush.horizontalGradient(listOf(OmzooChampagneSoft, OmzooChampagneSoft)),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 14.dp, vertical = 11.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (icon != null) icon()
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OmzooTextBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CompactGoldenButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = if (enabled) OmzooRoyalGoldButtonGradient
                    else Brush.horizontalGradient(listOf(OmzooChampagneSoft, OmzooChampagneSoft)),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (icon != null) icon()
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = OmzooTextBlack
                )
            }
        }
    }
}

@Composable
fun GuardAvatarImage(
    photoBase64: String,
    name: String,
    size: Dp = 52.dp,
    borderColor: Color = OmzooGoldBorder
) {
    val bitmap = remember(photoBase64) { PhotoEncodingUtils.decodeBase64ToImageBitmap(photoBase64) }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(OmzooGoldGradient)
            .border(1.5.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Photo of $name",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = name.trim().take(1).uppercase().ifEmpty { "G" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OmzooTextBlack
            )
        }
    }
}

@Composable
fun LiveSecurityMapCard(
    title: String,
    guards: List<SecurityGuard>,
    activeSosAlerts: List<SosAlert>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val locatedGuards = remember(guards) { guards.filter { it.hasLocation() } }
    var selectedGuardId by remember(locatedGuards) {
        mutableStateOf(locatedGuards.firstOrNull()?.id)
    }
    val focusedGuard = locatedGuards.firstOrNull { it.id == selectedGuardId } ?: locatedGuards.firstOrNull()
    val sosGuardIds = remember(activeSosAlerts) { activeSosAlerts.map { it.guardId }.toSet() }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = OmzooPureWhite),
        border = BorderStroke(1.3.dp, OmzooGoldBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(OmzooGoldGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = OmzooTextBlack,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack
                        )
                        Text(
                            text = "${locatedGuards.size} guard(s) with GPS signal",
                            style = MaterialTheme.typography.labelSmall,
                            color = OmzooTextDarkGrey
                        )
                    }
                }
                Surface(
                    color = if (locatedGuards.any { it.sharingLocation }) OmzooEmerald.copy(alpha = 0.12f) else OmzooChampagneSoft,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (locatedGuards.any { it.sharingLocation }) OmzooEmerald else OmzooGoldBorderSubtle)
                ) {
                    Text(
                        text = if (locatedGuards.any { it.sharingLocation }) "LIVE" else "STANDBY",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (locatedGuards.any { it.sharingLocation }) OmzooEmerald else OmzooGoldDeep,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (locatedGuards.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(OmzooSoftIvory)
                        .border(1.dp, OmzooGoldBorderSubtle, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = OmzooGoldDeep,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "No live guard GPS coordinates yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack
                        )
                        Text(
                            text = "When a guard taps 'Share My Location' in Guard Portal, their live pin appears here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OmzooTextDarkGrey
                        )
                    }
                }
            } else {
                // Tactical GPS Radar Map
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(OmzooSoftIvory)
                        .border(1.dp, OmzooGoldBorder, RoundedCornerShape(16.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val gridColor = OmzooGoldBorderSubtle.copy(alpha = 0.5f)
                        val cols = 6
                        val rows = 4
                        for (c in 1 until cols) {
                            val x = (size.width / cols) * c
                            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                        }
                        for (r in 1 until rows) {
                            val y = (size.height / rows) * r
                            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                        }
                        val center = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(gridColor, radius = size.minDimension * 0.22f, center = center, style = Stroke(1.dp.toPx()))
                        drawCircle(gridColor, radius = size.minDimension * 0.42f, center = center, style = Stroke(1.dp.toPx()))

                        val minLat = locatedGuards.minOf { it.lastLat }
                        val maxLat = locatedGuards.maxOf { it.lastLat }
                        val minLng = locatedGuards.minOf { it.lastLng }
                        val maxLng = locatedGuards.maxOf { it.lastLng }
                        val latSpan = abs(maxLat - minLat).coerceAtLeast(0.004)
                        val lngSpan = abs(maxLng - minLng).coerceAtLeast(0.004)
                        val pad = 32.dp.toPx()
                        val usableW = (size.width - pad * 2).coerceAtLeast(20f)
                        val usableH = (size.height - pad * 2).coerceAtLeast(20f)

                        locatedGuards.forEach { guard ->
                            val normX = if (locatedGuards.size == 1) 0.5f
                            else ((guard.lastLng - minLng) / lngSpan).toFloat().coerceIn(0f, 1f)
                            val normY = if (locatedGuards.size == 1) 0.5f
                            else (1f - ((guard.lastLat - minLat) / latSpan).toFloat()).coerceIn(0f, 1f)
                            val px = pad + normX * usableW
                            val py = pad + normY * usableH
                            val pinCenter = Offset(px, py)
                            val isSos = guard.id in sosGuardIds
                            val isFocused = focusedGuard?.id == guard.id
                            val pinColor = when {
                                isSos -> OmzooRose
                                guard.sharingLocation -> OmzooEmerald
                                else -> OmzooAmber
                            }

                            if (isSos || isFocused) {
                                drawCircle(
                                    color = pinColor.copy(alpha = 0.24f),
                                    radius = if (isSos) 20.dp.toPx() else 16.dp.toPx(),
                                    center = pinCenter
                                )
                            }
                            drawCircle(color = OmzooPureWhite, radius = 10.dp.toPx(), center = pinCenter)
                            drawCircle(color = pinColor, radius = 7.dp.toPx(), center = pinCenter)
                        }
                    }

                    // Overlay compass label
                    Surface(
                        color = OmzooPureWhite.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, OmzooGoldBorderSubtle),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "N ↑ • Live GPS Grid",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = OmzooTextBlack,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Guard Pin Selector Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    locatedGuards.forEach { g ->
                        val selected = g.id == focusedGuard?.id
                        val isSos = g.id in sosGuardIds
                        Surface(
                            color = if (selected) OmzooChampagneSoft else OmzooPureWhite,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isSos) OmzooRose else if (selected) OmzooGoldBorder else OmzooGoldBorderSubtle),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedGuardId = g.id }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isSos) OmzooRose else if (g.sharingLocation) OmzooEmerald else OmzooAmber)
                                )
                                Text(
                                    text = g.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack
                                )
                            }
                        }
                    }
                }

                // Focused Guard Coordinates + Open External Map
                focusedGuard?.let { g ->
                    Surface(
                        color = OmzooSoftIvory,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, OmzooGoldBorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GuardAvatarImage(photoBase64 = g.photoBase64, name = g.name, size = 42.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${g.name} • ${g.assignedSite}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OmzooTextBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "GPS: %.5f, %.5f • %s",
                                        g.lastLat,
                                        g.lastLng,
                                        SecurityDateUtils.formatDateTime(g.lastLocationEpochMs)
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OmzooTextDarkGrey
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    val geoUri = Uri.parse(
                                        "geo:${g.lastLat},${g.lastLng}?q=${g.lastLat},${g.lastLng}(${Uri.encode(g.name)})"
                                    )
                                    val intent = Intent(Intent.ACTION_VIEW, geoUri)
                                    runCatching { context.startActivity(intent) }
                                },
                                border = BorderStroke(1.dp, OmzooGoldBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.OpenInNew,
                                    contentDescription = "Open in Maps",
                                    tint = OmzooGoldDeep,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Maps", style = MaterialTheme.typography.labelSmall, color = OmzooTextBlack)
                            }
                        }
                    }
                }
            }
        }
    }
}
