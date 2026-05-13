package com.dwikyandhika0030.saham.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dwikyandhika0030.saham.model.Stock
import com.dwikyandhika0030.saham.util.ViewModelFactory


private val AccentCyan   = Color(0xFF00E5FF)
private val AccentGreen  = Color(0xFF00E676)
private val AccentRed    = Color(0xFFFF1744)
private val AccentGold   = Color(0xFFFFD700)
private val AccentSilver = Color(0xFFC0C0C0)
private val AccentBronze = Color(0xFFCD7F32)


private val Dark_BgDeep        = Color(0xFF090D1A)
private val Dark_BgCard        = Color(0xFF111827)
private val Dark_BgCardLight   = Color(0xFF1A2235)
private val Dark_TextPrimary   = Color(0xFFECEFF1)
private val Dark_TextSecondary = Color(0xFF78909C)
private val Dark_TextMuted     = Color(0xFF455A64)


private val Light_BgDeep        = Color(0xFFF0F4F8)
private val Light_BgCard        = Color(0xFFFFFFFF)
private val Light_BgCardLight   = Color(0xFFE2EAF4)
private val Light_TextPrimary   = Color(0xFF0D1B2E)
private val Light_TextSecondary = Color(0xFF4A6275)
private val Light_TextMuted     = Color(0xFF90A4AE)

@Composable
fun RankingScreen(
    navController: NavController,
    factory      : ViewModelFactory,
    themeVm      : ThemeViewModel
) {
    val vm: RankingViewModel = viewModel(factory = factory)
    val gainers by vm.topGainers.collectAsStateWithLifecycle()
    val losers  by vm.topLosers.collectAsStateWithLifecycle()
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

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("🚀 Top Gainer", "📉 Top Loser")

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
                                    "RANKING", color = AccentCyan, fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold, letterSpacing = 3.sp
                                )
                                Text(
                                    "Top Gainer & Loser", color = textPrimary, fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor   = bgCard,
                            contentColor     = AccentCyan,
                            indicator        = { tabPositions ->
                                TabRowDefaults.SecondaryIndicator(
                                    Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                    color = AccentCyan
                                )
                            }
                        ) {
                            tabs.forEachIndexed { i, title ->
                                Tab(
                                    selected = selectedTab == i,
                                    onClick  = { selectedTab = i },
                                    text = {
                                        Text(
                                            title,
                                            color      = if (selectedTab == i) AccentCyan else textSecondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            val list = if (selectedTab == 0) gainers else losers
            if (list.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📊", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("Belum ada data saham", color = textSecondary, fontSize = 16.sp)
                    }
                }
            } else {
                itemsIndexed(list) { index, stock ->
                    RankingCard(
                        rank          = index + 1,
                        stock         = stock,
                        isGain        = selectedTab == 0,
                        bgCard        = bgCard,
                        bgCardLight   = bgCardLight,
                        textPrimary   = textPrimary,
                        textSecondary = textSecondary,
                        textMuted     = textMuted
                    )
                }
            }
            item { Spacer(Modifier.height(40.dp)) }
        }
    }
}

@Composable
fun RankingCard(
    rank         : Int,
    stock        : Stock,
    isGain       : Boolean,
    bgCard       : Color,
    bgCardLight  : Color,
    textPrimary  : Color,
    textSecondary: Color,
    textMuted    : Color
) {
    val plColor   = if (stock.isProfit) AccentGreen else AccentRed
    val rankColor = when (rank) {
        1    -> AccentGold
        2    -> AccentSilver
        3    -> AccentBronze
        else -> textMuted
    }
    val rankEmoji = when (rank) {
        1 -> "🥇"; 2 -> "🥈"; 3 -> "🥉"; else -> "#$rank"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp),
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgCard),
        border = BorderStroke(1.dp, rankColor.copy(.3f))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(rankColor.copy(.15f))
                    .border(1.dp, rankColor.copy(.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    rankEmoji,
                    fontSize   = if (rank <= 3) 18.sp else 12.sp,
                    color      = rankColor,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.width(12.dp))


            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgCardLight)
                    .border(1.dp, plColor.copy(.4f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stock.ticker.take(3), color = plColor,
                    fontSize = 10.sp, fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(stock.ticker, color = textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(stock.name, color = textSecondary, fontSize = 12.sp)
            }

            Column(horizontalAlignment = Alignment.End) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(plColor.copy(.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${if (stock.isProfit) "+" else ""}${"%.2f".format(stock.profitLossPercent)}%",
                        color = plColor, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(formatRupiah(stock.currentPrice), color = textSecondary, fontSize = 11.sp)
            }
        }
    }
}