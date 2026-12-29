package com.spinelauncher.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.data.PackInstallStatus
import com.spinelauncher.data.PackStore
import com.spinelauncher.data.PackStoreState
import com.spinelauncher.data.StorePackEntry
import com.spinelauncher.ui.theme.LocalSpinePalette
import java.util.Locale

@Composable
fun PackStoreSection(
    storeState: PackStoreState,
    activeIconPackPackage: String?,
    onRefresh: () -> Unit,
    onDownloadPack: (StorePackEntry) -> Unit,
    onApplyPack: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSpinePalette.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Spine Icon Store",
                    color = palette.ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (storeState.usingFallbackCatalog) {
                        "Verified official packs • offline catalog"
                    } else {
                        "Verified official packs • SHA-256 checked"
                    },
                    color = palette.inkMuted,
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(palette.glassCard.copy(alpha = 0.55f))
                    .border(0.75.dp, palette.glassBorder, CircleShape)
                    .clickable(enabled = !storeState.isLoading) { onRefresh() },
                contentAlignment = Alignment.Center
            ) {
                if (storeState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(15.dp),
                        strokeWidth = 2.dp,
                        color = palette.accent
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh icon store",
                        tint = palette.ink,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (!storeState.errorMessage.isNullOrBlank()) {
            Text(
                text = storeState.errorMessage,
                color = Color(0xFFFF8A80),
                fontSize = 11.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFF5252).copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }

        if (storeState.packs.isEmpty() && !storeState.isLoading) {
            Text(
                text = "Tap refresh to check for Spine icon packs.",
                color = palette.inkMuted,
                fontSize = 11.sp
            )
        } else {
            storeState.packs.forEach { pack ->
                val status = PackStore.resolveInstallStatus(
                    pack = pack,
                    installedVersions = storeState.installedVersions,
                    activeIconPackPackage = activeIconPackPackage
                )
                val isDownloading = storeState.downloadingPackId == pack.id
                PackStoreCard(
                    pack = pack,
                    status = status,
                    isDownloading = isDownloading,
                    downloadProgress = if (isDownloading) storeState.downloadProgress else 0,
                    anyDownloading = storeState.downloadingPackId != null,
                    onDownload = { onDownloadPack(pack) },
                    onApply = { onApplyPack(pack.packageName) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PackStoreCard(
    pack: StorePackEntry,
    status: PackInstallStatus,
    isDownloading: Boolean,
    downloadProgress: Int,
    anyDownloading: Boolean,
    onDownload: () -> Unit,
    onApply: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val accent = remember(pack.accentHex) { parsePackAccent(pack.accentHex) }
    var previewBitmap by remember(pack.previewUrl) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(pack.previewUrl) {
        if (pack.previewUrl.isNotBlank()) {
            previewBitmap = PackStore.loadPreviewBitmap(pack.previewUrl)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.glassCard.copy(alpha = 0.42f))
            .border(
                width = if (status == PackInstallStatus.ACTIVE) 1.25.dp else 0.75.dp,
                color = if (status == PackInstallStatus.ACTIVE) accent.copy(alpha = 0.75f) else palette.glassBorder,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        // Preview banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0E1320),
                            accent.copy(alpha = 0.24f),
                            Color(0xFF15192B)
                        )
                    )
                )
        ) {
            val bmp = previewBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "${pack.name} preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = pack.name,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${pack.iconCount} icons • v${pack.versionName}",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Version pill badge in top-right
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.Black.copy(alpha = 0.56f))
                    .border(0.75.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "v${pack.versionName}",
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pack.name,
                        color = palette.ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val meta = buildString {
                        if (pack.iconCount > 0) append("${pack.iconCount} icons")
                        if (pack.sizeBytes > 0L) {
                            if (isNotEmpty()) append(" • ")
                            append(formatMegabytes(pack.sizeBytes))
                        }
                        if (pack.author.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append(pack.author)
                        }
                    }
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta,
                            color = palette.inkMuted,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                PackActionChip(
                    status = status,
                    accent = accent,
                    enabled = !anyDownloading,
                    versionName = pack.versionName,
                    onDownload = onDownload,
                    onApply = onApply
                )
            }

            if (pack.description.isNotBlank()) {
                Text(
                    text = pack.description,
                    color = palette.inkMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (pack.tags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    pack.tags.take(4).forEach { tag ->
                        Text(
                            text = tag,
                            color = palette.inkMuted,
                            fontSize = 10.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(palette.glassCard.copy(alpha = 0.65f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (isDownloading) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { (downloadProgress.coerceIn(0, 100)) / 100f },
                        color = accent,
                        trackColor = palette.glassBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                    Text(
                        text = if (downloadProgress >= 100) "Verifying SHA-256…" else "Downloading $downloadProgress%…",
                        color = palette.inkMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun PackActionChip(
    status: PackInstallStatus,
    accent: Color,
    enabled: Boolean,
    versionName: String,
    onDownload: () -> Unit,
    onApply: () -> Unit
) {
    val palette = LocalSpinePalette.current
    val (label, icon, isPrimary) = when (status) {
        PackInstallStatus.ACTIVE -> Triple("Active", Icons.Outlined.CheckCircle, false)
        PackInstallStatus.INSTALLED -> Triple("Apply", Icons.Outlined.CheckCircle, true)
        PackInstallStatus.UPDATE_AVAILABLE -> Triple("Update v$versionName", Icons.Outlined.SystemUpdate, true)
        PackInstallStatus.NOT_INSTALLED -> Triple("Download", Icons.Outlined.Download, true)
    }

    val bg = when {
        status == PackInstallStatus.ACTIVE -> accent.copy(alpha = 0.22f)
        isPrimary -> accent.copy(alpha = 0.90f)
        else -> palette.glassCard
    }
    val fg = when {
        status == PackInstallStatus.ACTIVE -> accent
        isPrimary -> Color(0xFF0A1018)
        else -> palette.ink
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .clickable(enabled = enabled && status != PackInstallStatus.ACTIVE) {
                when (status) {
                    PackInstallStatus.INSTALLED -> onApply()
                    PackInstallStatus.NOT_INSTALLED, PackInstallStatus.UPDATE_AVAILABLE -> onDownload()
                    PackInstallStatus.ACTIVE -> Unit
                }
            }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun parsePackAccent(hex: String): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(Color(0xFF5EEAD4))
}

private fun formatMegabytes(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}
