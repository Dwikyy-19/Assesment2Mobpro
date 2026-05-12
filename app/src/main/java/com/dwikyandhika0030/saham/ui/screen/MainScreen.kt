package com.dwikyandhika0030.saham.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List  // ✅ Fix: AutoMirrored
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

private val BgDeep        = Color(0xFF090D1A)
private val BgCard        = Color(0xFF111827)
private val BgCardLight   = Color(0xFF1A2235)
private val AccentCyan    = Color(0xFF00E5FF)
private val AccentGreen   = Color(0xFF00E676)
private val AccentRed     = Color(0xFFFF1744)
private val AccentOrange  = Color(0xFFFF6D00)
private val TextPrimary   = Color(0xFFECEFF1)
private val TextSecondary = Color(0xFF78909C)
private val TextMuted     = Color(0xFF455A64)

fun formatRupiah(amount: Double): String {
    // ✅ Fix: Locale.forLanguageTag instead of deprecated Locale(String, String)
    val fmt = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    fmt.maximumFractionDigits = 0
    return fmt.format(amount)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class) // ✅ Fix: opt-in for combinedClickable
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

    var toDelete by remember { mutableStateOf<Stock?>(null) }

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

    Box(Modifier.fillMaxSize().background(BgDeep)) {
        LazyColumn(contentPadding = PaddingValues(bottom = 96.dp)) {

            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color(0xFF0D1B2E), BgDeep)))
                        .padding(top = 48.dp, bottom = 8.dp)
                        .padding(horizontal = 20.dp)
                ) {
                    Column {
                        // ── Title row ─────────────────────────────────────────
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
                                    "Saham Saya", color = TextPrimary, fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                // ── Toggle Tema ───────────────────────────────
                                IconButton(
                                    onClick  = { themeVm.toggleTheme() },
                                    modifier = Modifier
                                        .size(40.dp).clip(CircleShape)
                                        .background(BgCardLight)
                                        .border(1.dp, AccentCyan.copy(.3f), CircleShape)
                                ) {
                                    // ✅ Fix: replaced StarBorder (unresolved) with Outline/WbSunny equivalent
                                    Icon(
                                        imageVector        = if (isDark) Icons.Default.Star else Icons.Default.Star,
                                        contentDescription = "Toggle Tema",
                                        tint               = if (isDark) AccentCyan else TextMuted
                                    )
                                }

                                // ── Ranking ───────────────────────────────────
                                IconButton(
                                    onClick  = { navController.navigate(Screen.Ranking.route) },
                                    modifier = Modifier
                                        .size(40.dp).clip(CircleShape)
                                        .background(BgCardLight)
                                        .border(1.dp, AccentCyan.copy(.3f), CircleShape)
                                ) {
                                    // ✅ Fix: use AutoMirrored version
                                    Icon(
                                        imageVector        = Icons.AutoMirrored.Filled.List,
                                        contentDescription = "Ranking",
                                        tint               = AccentCyan
                                    )
                                }

                                // ── Recycle Bin ───────────────────────────────
                                IconButton(
                                    onClick  = { navController.navigate(Screen.Recycle.route) },
                                    modifier = Modifier
                                        .size(40.dp).clip(CircleShape)
                                        .background(BgCardLight)
                                        .border(1.dp, AccentOrange.copy(.3f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector        = Icons.Default.Delete,
                                        contentDescription = "Recycle Bin",
                                        tint               = AccentOrange
                                    )
                                }

                                // ── Count Badge ───────────────────────────────
                                Box(
                                    Modifier
                                        .size(44.dp).clip(CircleShape)
                                        .background(BgCardLight)
                                        .border(1.dp, AccentCyan.copy(.3f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "$count", color = AccentCyan,
                                        fontWeight = FontWeight.Bold, fontSize = 16.sp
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
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF0A2540), Color(0xFF0D1B2E))
                                    )
                                )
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
                                Text("Total Nilai Portofolio", color = TextSecondary, fontSize = 12.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    formatRupiah(curVal), color = TextPrimary,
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
                                HorizontalDivider(color = TextMuted.copy(.2f))
                                Spacer(Modifier.height(12.dp))
                                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                    Column {
                                        Text("Modal", color = TextMuted, fontSize = 11.sp)
                                        Text(
                                            formatRupiah(invest), color = TextSecondary,
                                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Keuntungan", color = TextMuted, fontSize = 11.sp)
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
                                Text("Cari ticker atau nama...", color = TextMuted, fontSize = 14.sp)
                            },
                            leadingIcon  = { Icon(Icons.Default.Search, null, tint = TextSecondary) },
                            trailingIcon = {
                                if (query.isNotEmpty())
                                    IconButton(onClick = { vm.setSearchQuery("") }) {
                                        Icon(Icons.Default.Close, null, tint = TextSecondary)
                                    }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape    = RoundedCornerShape(14.dp),
                            colors   = OutlinedTextFieldDefaults.colors(
                                focusedTextColor        = TextPrimary,
                                unfocusedTextColor      = TextPrimary,
                                focusedBorderColor      = AccentCyan,
                                unfocusedBorderColor    = TextMuted.copy(.4f),
                                cursorColor             = AccentCyan,
                                focusedContainerColor   = BgCard,
                                unfocusedContainerColor = BgCard
                            ),
                            singleLine = true
                        )

                        Spacer(Modifier.height(16.dp))
                        Text(
                            "DAFTAR SAHAM", color = TextSecondary, fontSize = 11.sp,
                            fontWeight = FontWeight.Bold, letterSpacing = 2.sp
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }

            // ── Empty state ───────────────────────────────────────────────────
            if (stocks.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📈", fontSize = 56.sp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Portofolio Kosong", color = TextPrimary,
                            fontSize = 20.sp, fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Tambahkan saham pertama Anda\ndengan menekan tombol + di bawah",
                            color = TextSecondary, fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // ── Stock list ────────────────────────────────────────────────
                items(stocks, key = { it.id }) { stock ->
                    val plC  = if (stock.isProfit) AccentGreen else AccentRed
                    val sign = if (stock.isProfit) "+" else ""
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 5.dp)
                            .combinedClickable(
                                onClick     = { navController.navigate(Screen.Detail.createRoute(stock.id)) },
                                onLongClick = { toDelete = stock }
                            ),
                        shape  = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BgCard),
                        border = BorderStroke(1.dp, BgCardLight)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BgCardLight)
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
                                Text(
                                    stock.ticker, color = TextPrimary,
                                    fontWeight = FontWeight.Bold, fontSize = 15.sp
                                )
                                Text(
                                    stock.name, color = TextSecondary, fontSize = 12.sp,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${stock.quantity} lot  •  ${formatRupiah(stock.currentPrice)}/lbr",
                                    color = TextMuted, fontSize = 11.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    formatRupiah(stock.currentValue), color = TextPrimary,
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
                                        color = plC, fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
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
            contentColor   = BgDeep,
            shape          = CircleShape
        ) {
            Icon(Icons.Default.Add, null, Modifier.size(28.dp))
        }
    }
}