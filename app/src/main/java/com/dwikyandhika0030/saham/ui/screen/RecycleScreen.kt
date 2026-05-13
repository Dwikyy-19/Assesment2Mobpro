@file:Suppress("DEPRECATION")

package com.dwikyandhika0030.saham.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dwikyandhika0030.saham.model.Stock
import com.dwikyandhika0030.saham.util.DisplayAlertDialog
import com.dwikyandhika0030.saham.util.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

// Accent colors
private val AccentCyan   = Color(0xFF00E5FF)
private val AccentRed    = Color(0xFFFF1744)
private val AccentOrange = Color(0xFFFF6D00)

// Dark mode colors
private val Dark_BgDeep        = Color(0xFF090D1A)
private val Dark_BgCard        = Color(0xFF111827)
private val Dark_BgCardLight   = Color(0xFF1A2235)
private val Dark_TextPrimary   = Color(0xFFECEFF1)
private val Dark_TextSecondary = Color(0xFF78909C)
private val Dark_TextMuted     = Color(0xFF455A64)

// Light mode colors
private val Light_BgDeep        = Color(0xFFF0F4F8)
private val Light_BgCard        = Color(0xFFFFFFFF)
private val Light_BgCardLight   = Color(0xFFE2EAF4)
private val Light_TextPrimary   = Color(0xFF0D1B2E)
private val Light_TextSecondary = Color(0xFF4A6275)
private val Light_TextMuted     = Color(0xFF90A4AE)

@Composable
fun RecycleScreen(
    navController: NavController,
    factory      : ViewModelFactory,
    themeVm      : ThemeViewModel
) {
    val vm: RecycleViewModel = viewModel(factory = factory)
    val deleted by vm.deletedStocks.collectAsStateWithLifecycle()
    val isDark  by themeVm.isDarkMode.collectAsStateWithLifecycle()

    val bgDeep        = if (isDark) Dark_BgDeep        else Light_BgDeep
    val bgCard        = if (isDark) Dark_BgCard        else Light_BgCard
    val bgCardLight   = if (isDark) Dark_BgCardLight   else Light_BgCardLight
    val textPrimary   = if (isDark) Dark_TextPrimary   else Light_TextPrimary
    val textSecondary = if (isDark) Dark_TextSecondary else Light_TextSecondary
    val textMuted     = if (isDark) Dark_TextMuted     else Light_TextMuted

    val headerGradient = if (isDark)
        Brush.verticalGradient(listOf(Color(0xFF0D1B2E), Dark_BgDeep))
    else
        Brush.verticalGradient(listOf(Color(0xFFDCEAF8), Light_BgDeep))

    var showEmptyConfirm  by remember { mutableStateOf(false) }
    var toDeletePermanent by remember { mutableStateOf<Stock?>(null) }

    if (showEmptyConfirm) {
        DisplayAlertDialog(
            title         = "Kosongkan Recycle Bin",
            message       = "Semua saham yang dihapus akan hilang permanen. Lanjutkan?",
            confirmText   = "Kosongkan",
            onConfirm     = { vm.emptyBin(); showEmptyConfirm = false },
            onDismiss     = { showEmptyConfirm = false },
            isDestructive = true
        )
    }

    toDeletePermanent?.let { s ->
        DisplayAlertDialog(
            title         = "Hapus Permanen",
            message       = "Hapus ${s.ticker} secara permanen? Tidak bisa dikembalikan.",
            confirmText   = "Hapus",
            onConfirm     = { vm.deletePermanent(s); toDeletePermanent = null },
            onDismiss     = { toDeletePermanent = null },
            isDestructive = true
        )
    }

    Box(Modifier.fillMaxSize().background(bgDeep)) {
        LazyColumn {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(headerGradient)
                        .padding(top = 48.dp, bottom = 16.dp)
                        .padding(horizontal = 20.dp)
                ) {
                    Column {
                        Row(
                            Modifier.fillMaxWidth(),
                            Arrangement.SpaceBetween,
                            Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick  = { navController.popBackStack() },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(bgCardLight)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = textPrimary)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        "RECYCLE BIN", color = AccentOrange, fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold, letterSpacing = 3.sp
                                    )
                                    Text(
                                        "Saham Terhapus", color = textPrimary, fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            if (deleted.isNotEmpty()) {
                                IconButton(
                                    onClick  = { showEmptyConfirm = true },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(AccentRed.copy(.1f))
                                        .border(1.dp, AccentRed.copy(.3f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Delete, null, tint = AccentRed)
                                }
                            }
                        }
                    }
                }
            }

            if (deleted.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 80.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🗑️", fontSize = 56.sp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Recycle Bin Kosong", color = textPrimary,
                            fontSize = 20.sp, fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Saham yang dihapus akan muncul di sini",
                            color = textSecondary, fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(deleted, key = { it.id }) { stock ->
                    RecycleCard(
                        stock           = stock,
                        bgCard          = bgCard,
                        bgCardLight     = bgCardLight,
                        textPrimary     = textPrimary,
                        textSecondary   = textSecondary,
                        textMuted       = textMuted,
                        onRestore       = { vm.restore(stock) },
                        onDeleteForever = { toDeletePermanent = stock }
                    )
                }
            }
            item { Spacer(Modifier.height(40.dp)) }
        }
    }
}

@Composable
fun RecycleCard(
    stock          : Stock,
    bgCard         : Color,
    bgCardLight    : Color,
    textPrimary    : Color,
    textSecondary  : Color,
    textMuted      : Color,
    onRestore      : () -> Unit,
    onDeleteForever: () -> Unit
) {
    val dateStr = stock.deletedAt?.let {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(it))
    } ?: "-"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp),
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgCard),
        border = BorderStroke(1.dp, AccentRed.copy(.2f))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgCardLight)
                    .border(1.dp, AccentRed.copy(.3f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stock.ticker.take(3), color = AccentRed,
                    fontSize = 11.sp, fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stock.ticker, color = textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(stock.name, color = textSecondary, fontSize = 12.sp)
                Text("Dihapus: $dateStr", color = textMuted, fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                IconButton(
                    onClick  = onRestore,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AccentCyan.copy(.1f))
                        .border(1.dp, AccentCyan.copy(.4f), CircleShape)
                ) {
                    Icon(Icons.Default.Refresh, null, tint = AccentCyan, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.height(6.dp))
                IconButton(
                    onClick  = onDeleteForever,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AccentRed.copy(.1f))
                        .border(1.dp, AccentRed.copy(.3f), CircleShape)
                ) {
                    Icon(Icons.Default.Delete, null, tint = AccentRed, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}