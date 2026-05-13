package com.dwikyandhika0030.saham.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dwikyandhika0030.saham.model.Stock
import com.dwikyandhika0030.saham.navigation.Screen
import com.dwikyandhika0030.saham.util.DisplayAlertDialog
import com.dwikyandhika0030.saham.util.ViewModelFactory
import java.text.NumberFormat
import java.util.*

// ── Accent colors ─────────────────────────────────────────────────────────────
private val AccentCyan   = Color(0xFF00E5FF)
private val AccentGreen  = Color(0xFF00E676)
private val AccentRed    = Color(0xFFFF1744)
private val AccentOrange = Color(0xFFFF6D00)
private val AccentAmber  = Color(0xFFFFC400)

// ── Dark mode colors ──────────────────────────────────────────────────────────
private val Dark_BgDeep        = Color(0xFF090D1A)
private val Dark_BgCard        = Color(0xFF111827)
private val Dark_BgCardLight   = Color(0xFF1A2235)
private val Dark_TextPrimary   = Color(0xFFECEFF1)
private val Dark_TextSecondary = Color(0xFF78909C)
private val Dark_TextMuted     = Color(0xFF455A64)

// ── Light mode colors ─────────────────────────────────────────────────────────
private val Light_BgDeep        = Color(0xFFF0F4F8)
private val Light_BgCard        = Color(0xFFFFFFFF)
private val Light_BgCardLight   = Color(0xFFE2EAF4)
private val Light_TextPrimary   = Color(0xFF0D1B2E)
private val Light_TextSecondary = Color(0xFF4A6275)
private val Light_TextMuted     = Color(0xFF90A4AE)

fun formatRupiah(amount: Double): String {
    val fmt = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    fmt.maximumFractionDigits = 0
    return fmt.format(amount)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MainScreen(
    navController: NavController,
    factory      : ViewModelFactory,
    themeVm      : ThemeViewModel
) {
    val vm: MainViewModel = viewModel(factory = factory)
    val stocks  by vm.stocks.collectAsStateWithLifecycle()
    val invest  by vm.totalInvestment.collectAsStateWithLifecycle()
    val curVal  by vm.totalCurrentValue.collectAsStateWithLifecycle()
    val pl      by vm.totalProfitLoss.collectAsStateWithLifecycle()
    val plPct   by vm.totalProfitLossPercent.collectAsStateWithLifecycle()
    val count   by vm.stockCount.collectAsStateWithLifecycle()
    val query   by vm.searchQuery.collectAsStateWithLifecycle()
    val isDark  by themeVm.isDarkMode.collectAsStateWithLifecycle()

    var isGridView by remember { mutableStateOf(false) }
    var toDelete   by remember { mutableStateOf<Stock?>(null) }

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

    val summaryGradient = if (isDark)
        Brush.linearGradient(listOf(Color(0xFF0A2540), Color(0xFF0D1B2E)))
    else
        Brush.linearGradient(listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB)))

    toDelete?.let { s ->
        DisplayAlertDialog(
            title         = "Hapus Saham",
            message       = "Hapus ${s.ticker} dari portofolio?",
            confirmText   = "Hapus",
            onConfirm     = { vm.deleteStock(s); toDelete = null },
            onDismiss     = { toDelete = null },
            isDestructive = true
        )
    }

    Box(Modifier.fillMaxSize().background(bgDeep)) {
        LazyColumn(contentPadding = PaddingValues(bottom = 96.dp)) {

            // ── HEADER ────────────────────────────────────────────────────────
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(headerGradient)
                        .padding(top = 48.dp, bottom = 8.dp)
                        .padding(horizontal = 20.dp)
                ) {
                    Column {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "PORTOFOLIO", color = AccentCyan, fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold, letterSpacing = 3.sp
                                )
                                Text(
                                    "Saham Saya", color = textPrimary, fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                // ── Tombol Dark/Light Mode ────────────────────
                                // Dark = Icons.Default.Star (bulan tidak ada), Light = Icons.Default.Brightness5
                                IconButton(
                                    onClick  = { themeVm.toggleTheme() },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(bgCardLight)
                                        .border(
                                            1.dp,
                                            if (isDark) AccentCyan.copy(.3f) else AccentAmber.copy(.5f),
                                            CircleShape
                                        )
                                ) {
                                    Icon(
                                        imageVector = if (isDark) Icons.Default.Star else Icons.Default.FavoriteBorder,
                                        contentDescription = if (isDark) "Switch ke Light Mode" else "Switch ke Dark Mode",
                                        tint               = if (isDark) AccentCyan else AccentAmber
                                    )
                                }

                                // ── Tombol Ranking ────────────────────────────
                                IconButton(
                                    onClick  = { navController.navigate(Screen.Ranking.route) },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(bgCardLight)
                                        .border(1.dp, AccentCyan.copy(.3f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector        = Icons.AutoMirrored.Filled.List,
                                        contentDescription = "Ranking",
                                        tint               = AccentCyan
                                    )
                                }

                                // ── Tombol Recycle Bin ────────────────────────
                                IconButton(
                                    onClick  = { navController.navigate(Screen.Recycle.route) },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(bgCardLight)
                                        .border(1.dp, AccentOrange.copy(.3f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector        = Icons.Default.Delete,
                                        contentDescription = "Recycle Bin",
                                        tint               = AccentOrange
                                    )
                                }

                                // ── Tombol Grid/List Toggle ───────────────────
                                // Grid = Icons.Default.Apps, List = Icons.Default.Menu
                                IconButton(
                                    onClick  = { isGridView = !isGridView },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isGridView) AccentCyan.copy(.15f) else bgCardLight
                                        )
                                        .border(
                                            width = if (isGridView) 1.5.dp else 1.dp,
                                            color = AccentCyan.copy(if (isGridView) .8f else .3f),
                                            shape = CircleShape
                                        )
                                ) {
                                    Icon(
                                        imageVector = if (isGridView) Icons.Default.Menu else Icons.Default.DateRange,

                                        contentDescription = if (isGridView) "Tampilan List" else "Tampilan Grid",
                                        tint               = AccentCyan
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        // ── Summary card ──────────────────────────────────────
                        val isP     = pl >= 0
                        val plColor = if (isP) AccentGreen else AccentRed

                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(summaryGradient)
                                .border(
                                    1.dp,
                                    Brush.linearGradient(
                                        listOf(AccentCyan.copy(.5f), AccentCyan.copy(.1f))
                                    ),
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(20.dp)
                        ) {
                            Column {
                                Text("Total Nilai Portofolio", color = textSecondary, fontSize = 12.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    formatRupiah(curVal), color = textPrimary,
                                    fontSize = 28.sp, fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "${if (isP) "+" else ""}${formatRupiah(kotlin.math.abs(pl))}",
                                        color = plColor, fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(plColor.copy(.15f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            "${"%.2f".format(kotlin.math.abs(plPct))}%",
                                            color = plColor, fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                                HorizontalDivider(color = textMuted.copy(.2f))
                                Spacer(Modifier.height(12.dp))
                                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                    Column {
                                        Text("Modal", color = textMuted, fontSize = 11.sp)
                                        Text(
                                            formatRupiah(invest), color = textSecondary,
                                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Keuntungan", color = textMuted, fontSize = 11.sp)
                                        Text(
                                            formatRupiah(pl), color = plColor,
                                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        // ── Search ────────────────────────────────────────────
                        OutlinedTextField(
                            value         = query,
                            onValueChange = vm::setSearchQuery,
                            placeholder   = {
                                Text("Cari ticker atau nama...", color = textMuted, fontSize = 14.sp)
                            },
                            leadingIcon  = { Icon(Icons.Default.Search, null, tint = textSecondary) },
                            trailingIcon = {
                                if (query.isNotEmpty())
                                    IconButton(onClick = { vm.setSearchQuery("") }) {
                                        Icon(Icons.Default.Close, null, tint = textSecondary)
                                    }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape    = RoundedCornerShape(14.dp),
                            colors   = OutlinedTextFieldDefaults.colors(
                                focusedTextColor        = textPrimary,
                                unfocusedTextColor      = textPrimary,
                                focusedBorderColor      = AccentCyan,
                                unfocusedBorderColor    = textMuted.copy(.4f),
                                cursorColor             = AccentCyan,
                                focusedContainerColor   = bgCard,
                                unfocusedContainerColor = bgCard
                            ),
                            singleLine = true
                        )

                        Spacer(Modifier.height(16.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Text(
                                "DAFTAR SAHAM", color = textSecondary, fontSize = 11.sp,
                                fontWeight = FontWeight.Bold, letterSpacing = 2.sp
                            )
                            Text(
                                "$count saham  •  ${if (isGridView) "Grid" else "List"}",
                                color = textMuted, fontSize = 11.sp
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }

            // ── EMPTY STATE ───────────────────────────────────────────────────
            if (stocks.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📈", fontSize = 56.sp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Portofolio Kosong", color = textPrimary,
                            fontSize = 20.sp, fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Tambahkan saham pertama Anda\ndengan menekan tombol + di bawah",
                            color = textSecondary, fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

            } else if (isGridView) {
                // ── GRID VIEW ─────────────────────────────────────────────────
                item {
                    LazyVerticalGrid(
                        columns               = GridCells.Fixed(2),
                        modifier              = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 4000.dp)
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement   = Arrangement.spacedBy(10.dp),
                        userScrollEnabled     = false
                    ) {
                        gridItems(stocks, key = { it.id }) { stock ->
                            StockGridCard(
                                stock         = stock,
                                bgCard        = bgCard,
                                bgCardLight   = bgCardLight,
                                textPrimary   = textPrimary,
                                textSecondary = textSecondary,
                                textMuted     = textMuted,
                                onClick       = { navController.navigate(Screen.Detail.createRoute(stock.id)) },
                                onLongClick   = { toDelete = stock }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

            } else {
                // ── LIST VIEW ─────────────────────────────────────────────────
                items(stocks, key = { it.id }) { stock ->
                    StockListCard(
                        stock         = stock,
                        bgCard        = bgCard,
                        bgCardLight   = bgCardLight,
                        textPrimary   = textPrimary,
                        textSecondary = textSecondary,
                        textMuted     = textMuted,
                        onClick       = { navController.navigate(Screen.Detail.createRoute(stock.id)) },
                        onLongClick   = { toDelete = stock }
                    )
                }
            }
        }

        // ── FAB ───────────────────────────────────────────────────────────────
        FloatingActionButton(
            onClick        = { navController.navigate(Screen.Add.route) },
            modifier       = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .shadow(16.dp, CircleShape),
            containerColor = AccentCyan,
            contentColor   = Dark_BgDeep,
            shape          = CircleShape
        ) {
            Icon(Icons.Default.Add, null, Modifier.size(28.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// LIST CARD
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StockListCard(
    stock        : Stock,
    bgCard       : Color,
    bgCardLight  : Color,
    textPrimary  : Color,
    textSecondary: Color,
    textMuted    : Color,
    onClick      : () -> Unit,
    onLongClick  : () -> Unit
) {
    val plC  = if (stock.isProfit) AccentGreen else AccentRed
    val sign = if (stock.isProfit) "+" else ""

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgCard),
        border = BorderStroke(1.dp, bgCardLight)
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
                    .border(1.dp, plC.copy(.4f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stock.ticker.take(3), color = plC,
                    fontSize = 11.sp, fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stock.ticker, color = textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    stock.name, color = textSecondary, fontSize = 12.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${stock.quantity} lot  •  ${formatRupiah(stock.currentPrice)}/lbr",
                    color = textMuted, fontSize = 11.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    formatRupiah(stock.currentValue), color = textPrimary,
                    fontWeight = FontWeight.Bold, fontSize = 14.sp
                )
                Spacer(Modifier.height(2.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(plC.copy(.12f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        "$sign${"%.2f".format(stock.profitLossPercent)}%",
                        color = plC, fontSize = 12.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// GRID CARD
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StockGridCard(
    stock        : Stock,
    bgCard       : Color,
    bgCardLight  : Color,
    textPrimary  : Color,
    textSecondary: Color,
    textMuted    : Color,
    onClick      : () -> Unit,
    onLongClick  : () -> Unit
) {
    val plC  = if (stock.isProfit) AccentGreen else AccentRed
    val sign = if (stock.isProfit) "+" else ""

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgCard),
        border = BorderStroke(1.dp, bgCardLight)
    ) {
        Column(Modifier.padding(14.dp)) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgCardLight)
                    .border(1.dp, plC.copy(.4f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stock.ticker.take(3), color = plC,
                    fontSize = 10.sp, fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(stock.ticker, color = textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                stock.name, color = textSecondary, fontSize = 11.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Text(
                formatRupiah(stock.currentValue), color = textPrimary,
                fontWeight = FontWeight.Bold, fontSize = 13.sp
            )
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(plC.copy(.12f))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    "$sign${"%.2f".format(stock.profitLossPercent)}%",
                    color = plC, fontSize = 11.sp, fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "${stock.quantity} lot  •  ${formatRupiah(stock.currentPrice)}/lbr",
                color = textMuted, fontSize = 10.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
    }
}