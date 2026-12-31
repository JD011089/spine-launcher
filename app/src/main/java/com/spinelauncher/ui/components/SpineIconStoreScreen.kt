package com.spinelauncher.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.VerifiedUser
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
import com.spinelauncher.data.IconPackInfo
import com.spinelauncher.data.PackInstallStatus
import com.spinelauncher.data.PackStore
import com.spinelauncher.data.PackStoreState
import com.spinelauncher.data.StorePackEntry
import com.spinelauncher.data.StudioWallpaper
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.SpineArchitecturalBackdrop
import java.util.Locale

private enum class StoreFilterTab(val label: String) {
    ALL("All Packs"),
    INSTALLED("Installed"),
    OFFICIAL("Official")
}

@Composable
fun SpineIconStoreScreen(
    storeState: PackStoreState,
    installedIconPacks: List<IconPackInfo>,
    activeIconPackPackage: String?,
    matchBundleCenterpiece: Boolean,
    onSetMatchBundleCenterpiece: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onDownloadPack: (StorePackEntry) -> Unit,
    onApplyPack: (String?) -> Unit,
    onApplyBundle: (StorePackEntry) -> Unit,
    onApplyWallpaperOnly: (StudioWallpaper) -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalSpinePalette.current
    var activeFilter by remember { mutableStateOf(StoreFilterTab.ALL) }

    BackHandler(onBack = onClose)

    val filteredPacks = remember(storeState.packs, storeState.installedVersions, activeFilter) {
        when (activeFilter) {
            StoreFilterTab.ALL -> storeState.packs
            StoreFilterTab.INSTALLED -> storeState.packs.filter {
                storeState.installedVersions.containsKey(it.packageName)
            }
            StoreFilterTab.OFFICIAL -> storeState.packs.filter {
                it.tags.any { tag -> tag.equals("Official", ignoreCase = true) }
            }
        }
    }

    val backdrop = if (palette.isLight) {
        Brush.verticalGradient(listOf(Color(0xFFF3F6FB), Color(0xFFE9EEF7)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF0A0D16), Color(0xFF101524), Color(0xFF090C14)))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backdrop)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Store Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(palette.glassCard)
                    .border(0.75.dp, palette.glassBorder, CircleShape)
                    .clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = palette.ink,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Storefront,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (com.spinelauncher.BuildConfig.IS_PLAY_BUILD) "Studio Theme Bundles" else "Spine Icon Store",
                        color = palette.ink,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = if (com.spinelauncher.BuildConfig.IS_PLAY_BUILD) {
                        "${storeState.packs.size} built-in Day/Night worlds • Clocks & T9 themes"
                    } else {
                        "${storeState.packs.size} curated packs • verified before install"
                    },
                    color = palette.inkMuted,
                    fontSize = 11.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(palette.glassCard)
                    .border(0.75.dp, palette.glassBorder, CircleShape)
                    .clickable(enabled = !storeState.isLoading) { onRefresh() },
                contentAlignment = Alignment.Center
            ) {
                if (storeState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = palette.accent
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh store",
                        tint = palette.ink,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        // Filter Chips + Installed Quick Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StoreFilterTab.entries.forEach { tab ->
                val selected = activeFilter == tab
                val countSuffix = when (tab) {
                    StoreFilterTab.ALL -> " (${storeState.packs.size})"
                    StoreFilterTab.INSTALLED -> " (${storeState.installedVersions.size})"
                    StoreFilterTab.OFFICIAL -> ""
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (selected) palette.accent else palette.glassCard
                        )
                        .border(
                            width = 0.75.dp,
                            color = if (selected) palette.accent else palette.glassBorder,
                            shape = RoundedCornerShape(999.dp)
                        )
                        .clickable { activeFilter = tab }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "${tab.label}$countSuffix",
                        color = if (selected) Color(0xFF0A1018) else palette.ink,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Active Pack Quick Strip
            item {
                ActivePackQuickBar(
                    installedIconPacks = installedIconPacks,
                    activeIconPackPackage = activeIconPackPackage,
                    onApplyPack = onApplyPack
                )
            }

            // Centerpiece & Bottom Dock Bundle Style Toggle (Regular vs Bundle-Matched)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.glassCard.copy(alpha = 0.65f))
                        .border(0.75.dp, palette.glassBorder, RoundedCornerShape(18.dp))
                        .clickable { onSetMatchBundleCenterpiece(!matchBundleCenterpiece) }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Match centerpiece & dock to bundle",
                            color = palette.ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (matchBundleCenterpiece) {
                                "Bottom dial & crescent dock match Kintsugi Gold or Glass Prism"
                            } else {
                                "Using regular Spine glass for the bottom dial & dock"
                            },
                            color = palette.inkMuted,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    androidx.compose.material3.Switch(
                        checked = matchBundleCenterpiece,
                        onCheckedChange = onSetMatchBundleCenterpiece
                    )
                }
            }

            if (!storeState.errorMessage.isNullOrBlank()) {
                item {
                    Text(
                        text = storeState.errorMessage,
                        color = Color(0xFFFF8A80),
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFFF5252).copy(alpha = 0.14f))
                            .border(0.75.dp, Color(0xFFFF5252).copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            if (filteredPacks.isEmpty() && !storeState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(palette.glassCard)
                            .border(0.75.dp, palette.glassBorder, RoundedCornerShape(22.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (activeFilter == StoreFilterTab.INSTALLED) {
                                "No Spine store packs installed yet. Switch to All Packs to browse."
                            } else {
                                "No icon packs found. Tap refresh to check for new releases."
                            },
                            color = palette.inkMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(filteredPacks, key = { it.id }) { pack ->
                    val isFeatured = activeFilter == StoreFilterTab.ALL && filteredPacks.firstOrNull()?.id == pack.id
                    val status = PackStore.resolveInstallStatus(
                        pack = pack,
                        installedVersions = storeState.installedVersions,
                        activeIconPackPackage = activeIconPackPackage
                    )
                    val isDownloading = storeState.downloadingPackId == pack.id
                    FullStorePackCard(
                        pack = pack,
                        isFeatured = isFeatured,
                        status = status,
                        isDownloading = isDownloading,
                        downloadProgress = if (isDownloading) storeState.downloadProgress else 0,
                        anyDownloading = storeState.downloadingPackId != null,
                        onDownload = { onDownloadPack(pack) },
                        onApply = { onApplyPack(pack.packageName) },
                        onApplyBundle = { onApplyBundle(pack) },
                        onApplyWallpaperOnly = onApplyWallpaperOnly
                    )
                }
            }

            // Verification Footer
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.glassCard.copy(alpha = 0.5f))
                        .border(0.75.dp, palette.glassBorder, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Every pack is SHA-256 checksum & package-identity verified before Android installs it. New packs appear here automatically.",
                        color = palette.inkMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ActivePackQuickBar(
    installedIconPacks: List<IconPackInfo>,
    activeIconPackPackage: String?,
    onApplyPack: (String?) -> Unit
) {
    val palette = LocalSpinePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.glassCard.copy(alpha = 0.65f))
            .border(0.75.dp, palette.glassBorder, RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Installed on this device",
            color = palette.inkMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickSwitchChip(
                label = "Built-In",
                selected = activeIconPackPackage == null,
                onClick = { onApplyPack(null) }
            )
            installedIconPacks.forEach { pack ->
                QuickSwitchChip(
                    label = pack.label,
                    selected = activeIconPackPackage == pack.packageName,
                    onClick = { onApplyPack(pack.packageName) }
                )
            }
        }
    }
}

@Composable
private fun QuickSwitchChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalSpinePalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) palette.accent.copy(alpha = 0.22f) else palette.glassSurface)
            .border(
                width = if (selected) 1.dp else 0.75.dp,
                color = if (selected) palette.accent else palette.glassBorder,
                shape = RoundedCornerShape(999.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = label,
            color = if (selected) palette.accent else palette.ink,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FullStorePackCard(
    pack: StorePackEntry,
    isFeatured: Boolean,
    status: PackInstallStatus,
    isDownloading: Boolean,
    downloadProgress: Int,
    anyDownloading: Boolean,
    onDownload: () -> Unit,
    onApply: () -> Unit,
    onApplyBundle: () -> Unit,
    onApplyWallpaperOnly: (StudioWallpaper) -> Unit
) {
    val palette = LocalSpinePalette.current
    val accent = remember(pack.accentHex) { parseStoreAccent(pack.accentHex) }
    var previewBitmap by remember(pack.previewUrl) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(pack.previewUrl) {
        if (pack.previewUrl.isNotBlank()) {
            previewBitmap = PackStore.loadPreviewBitmap(pack.previewUrl)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.glassCard.copy(alpha = 0.80f))
            .border(
                width = if (status == PackInstallStatus.ACTIVE || isFeatured) 1.25.dp else 0.75.dp,
                color = if (status == PackInstallStatus.ACTIVE) accent.copy(alpha = 0.85f)
                else if (isFeatured) accent.copy(alpha = 0.45f)
                else palette.glassBorder,
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        // Large Hero Preview Artwork
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isFeatured) 172.dp else 148.dp)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0E1320),
                            accent.copy(alpha = 0.28f),
                            Color(0xFF141829)
                        )
                    )
                )
        ) {
            val bmp = previewBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "${pack.name} showcase",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = pack.name,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${pack.iconCount} handcrafted icons",
                        color = Color.White.copy(alpha = 0.76f),
                        fontSize = 12.sp
                    )
                }
            }

            // Top badges row
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isFeatured) {
                    Text(
                        text = "FEATURED",
                        color = Color(0xFF0A1018),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(accent)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Text(
                    text = "v${pack.versionName}",
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.62f))
                        .border(0.75.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${pack.iconCount} icons • ${formatPackSize(pack.sizeBytes)} • ${pack.author}",
                        color = palette.inkMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                StoreCtaButton(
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
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }

            if (pack.tags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pack.tags.forEach { tag ->
                        Text(
                            text = tag,
                            color = palette.inkMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(palette.glassSurface)
                                .border(0.5.dp, palette.glassBorder, RoundedCornerShape(999.dp))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Matching Day & Night Wallpaper Bundle Strip
            val bundleWallpaper = remember(pack.bundledWallpaper) { pack.resolveBundledWallpaper() }
            if (bundleWallpaper != null) {
                val isPackInstalled = status == PackInstallStatus.INSTALLED ||
                    status == PackInstallStatus.ACTIVE ||
                    status == PackInstallStatus.UPDATE_AVAILABLE
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.glassSurface.copy(alpha = 0.72f))
                        .border(0.75.dp, accent.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Mini Day + Night wallpaper pair preview
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(width = 28.dp, height = 46.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(0.75.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                        ) {
                            SpineArchitecturalBackdrop(
                                isLight = true,
                                wallpaper = bundleWallpaper,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(width = 28.dp, height = 46.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(0.75.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                        ) {
                            SpineArchitecturalBackdrop(
                                isLight = false,
                                wallpaper = bundleWallpaper,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${bundleWallpaper.title} Bundle",
                            color = palette.ink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Auto Day & Night matching wallpaper",
                            color = palette.inkMuted,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(accent.copy(alpha = 0.22f))
                            .border(0.75.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                            .clickable(enabled = !anyDownloading) {
                                if (isPackInstalled) {
                                    onApplyBundle()
                                } else {
                                    onApplyWallpaperOnly(bundleWallpaper)
                                }
                            }
                            .padding(horizontal = 11.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = if (isPackInstalled) "Apply Bundle" else "Try Wallpaper",
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (isDownloading) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    LinearProgressIndicator(
                        progress = { downloadProgress.coerceIn(0, 100) / 100f },
                        color = accent,
                        trackColor = palette.glassBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                    Text(
                        text = if (downloadProgress >= 100) {
                            "Verifying SHA-256 checksum & package…"
                        } else {
                            "Downloading $downloadProgress%…"
                        },
                        color = palette.inkMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreCtaButton(
    status: PackInstallStatus,
    accent: Color,
    enabled: Boolean,
    versionName: String,
    onDownload: () -> Unit,
    onApply: () -> Unit
) {
    val isPlay = com.spinelauncher.BuildConfig.IS_PLAY_BUILD
    val (label, icon, isFilled) = if (isPlay) {
        when (status) {
            PackInstallStatus.ACTIVE -> Triple("Active", Icons.Outlined.CheckCircle, false)
            else -> Triple("Apply Bundle", Icons.Outlined.CheckCircle, true)
        }
    } else {
        when (status) {
            PackInstallStatus.ACTIVE -> Triple("Active", Icons.Outlined.CheckCircle, false)
            PackInstallStatus.INSTALLED -> Triple("Apply", Icons.Outlined.CheckCircle, true)
            PackInstallStatus.UPDATE_AVAILABLE -> Triple("Update v$versionName", Icons.Outlined.SystemUpdate, true)
            PackInstallStatus.NOT_INSTALLED -> Triple("Get Pack", Icons.Outlined.Download, true)
        }
    }

    val bg = if (isFilled) accent else accent.copy(alpha = 0.20f)
    val fg = if (isFilled) Color(0xFF0A1018) else accent

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .clickable(enabled = enabled && status != PackInstallStatus.ACTIVE) {
                if (isPlay) {
                    onApply()
                } else {
                    when (status) {
                        PackInstallStatus.INSTALLED -> onApply()
                        PackInstallStatus.NOT_INSTALLED, PackInstallStatus.UPDATE_AVAILABLE -> onDownload()
                        PackInstallStatus.ACTIVE -> Unit
                    }
                }
            }
            .padding(horizontal = 15.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            color = fg,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun parseStoreAccent(hex: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Color(0xFF5EEAD4))

private fun formatPackSize(bytes: Long): String {
    if (bytes < 1024L * 1024L) {
        return "${(bytes / 1024L).coerceAtLeast(1L)} KB"
    }
    return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
}
