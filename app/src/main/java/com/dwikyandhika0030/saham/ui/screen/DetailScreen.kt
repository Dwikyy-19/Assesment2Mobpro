@file:Suppress("DEPRECATION")

package com.dwikyandhika0030.saham.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dwikyandhika0030.saham.util.DisplayAlertDialog
import com.dwikyandhika0030.saham.util.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.*


private val AccentCyan  = Color(0xFF00E5FF)
private val AccentGreen = Color(0xFF00E676)
private val AccentRed   = Color(0xFFFF1744)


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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    stockId      : Int,
    navController: NavController,
    factory      : ViewModelFactory,
    themeVm      : ThemeViewModel
) {
    val vm: DetailViewModel = viewModel(factory = factory)
    val stock   by vm.stock.collectAsStateWithLifecycle()
    val loading by vm.isLoading.collectAsStateWithLifecycle()
    val success by vm.updateSuccess.collectAsStateWithLifecycle()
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

    LaunchedEffect(stockId) { vm.loadStock(stockId) }
    LaunchedEffect(success) { if (success) vm.resetUpdateSuccess() }

    var isEditing  by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var editPrice  by remember { mutableStateOf("") }
    var editQty    by remember { mutableStateOf("") }
    var editNotes  by remember { mutableStateOf("") }

    LaunchedEffect(stock, isEditing) {
        if (!isEditing) stock?.let {
            editPrice = it.currentPrice.toString()
            editQty   = it.quantity.toString()
            editNotes = it.notes
        }
    }

    if (showDelete) stock?.let { s ->
        DisplayAlertDialog(
            title         = "Hapus ${s.ticker}",
            message       = "Hapus saham ini dari portofolio? Aksi tidak dapat dibatalkan.",
            confirmText   = "Hapus",
            onConfirm     = { vm.deleteStock(s) { navController.popBackStack() }; showDelete = false },
            onDismiss     = { showDelete = false },
            isDestructive = true
        )
    }

    val tfColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor        = textPrimary,
        unfocusedTextColor      = textPrimary,
        focusedBorderColor      = AccentCyan,
        unfocusedBorderColor    = textMuted.copy(.4f),
        cursorColor             = AccentCyan,
        focusedContainerColor   = bgCard,
        unfocusedContainerColor = bgCard,
        focusedLabelColor       = AccentCyan
    )

    Box(Modifier.fillMaxSize().background(bgDeep)) {
        if (loading) {
            CircularProgressIndicator(Modifier.align(Alignment.Center), color = AccentCyan)
            return@Box
        }

        stock?.let { s ->
            val isP     = s.isProfit
            val plColor = if (isP) AccentGreen else AccentRed
            val dateStr = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
                .format(Date(s.buyDate))

            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {


                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(headerGradient)
                        .padding(top = 48.dp, bottom = 24.dp)
                        .padding(horizontal = 20.dp)
                ) {
                    Column {
                        Row(
                            Modifier.fillMaxWidth(),
                            Arrangement.SpaceBetween,
                            Alignment.CenterVertically
                        ) {
                            IconButton(
                                { navController.popBackStack() },
                                Modifier.size(40.dp).clip(CircleShape).background(bgCardLight)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = textPrimary)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = {
                                        if (isEditing) vm.updateStock(
                                            s.copy(
                                                currentPrice = editPrice.toDoubleOrNull() ?: s.currentPrice,
                                                quantity     = editQty.toIntOrNull()     ?: s.quantity,
                                                notes        = editNotes
                                            )
                                        )
                                        isEditing = !isEditing
                                    },
                                    modifier = Modifier
                                        .size(40.dp).clip(CircleShape)
                                        .background(if (isEditing) AccentCyan.copy(.2f) else bgCardLight)
                                        .border(
                                            1.dp,
                                            if (isEditing) AccentCyan else Color.Transparent,
                                            CircleShape
                                        )
                                ) {
                                    Icon(
                                        if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                                        null,
                                        tint = if (isEditing) AccentCyan else textPrimary
                                    )
                                }
                                IconButton(
                                    { showDelete = true },
                                    Modifier
                                        .size(40.dp).clip(CircleShape)
                                        .background(AccentRed.copy(.1f))
                                        .border(1.dp, AccentRed.copy(.3f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Delete, null, tint = AccentRed)
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(60.dp).clip(RoundedCornerShape(16.dp))
                                    .background(bgCardLight)
                                    .border(1.5.dp, plColor.copy(.5f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    s.ticker.take(3), color = plColor,
                                    fontSize = 14.sp, fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(s.ticker, color = textPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                                Text(s.name, color = textSecondary, fontSize = 14.sp)
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(AccentCyan.copy(.1f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(s.sector, color = AccentCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))


                        Card(
                            Modifier.fillMaxWidth(), RoundedCornerShape(20.dp),
                            CardDefaults.cardColors(containerColor = bgCard),
                            border = BorderStroke(1.dp, plColor.copy(.3f))
                        ) {
                            Column(Modifier.padding(20.dp)) {
                                Text("Nilai Saat Ini", color = textSecondary, fontSize = 12.sp)
                                Text(
                                    formatRupiah(s.currentValue), color = textPrimary,
                                    fontSize = 28.sp, fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "${if (isP) "+" else ""}${formatRupiah(s.profitLoss)}",
                                        color = plColor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Box(
                                        Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(plColor.copy(.15f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            "${if (isP) "+" else ""}${"%.2f".format(s.profitLossPercent)}%",
                                            color = plColor, fontWeight = FontWeight.Bold, fontSize = 14.sp
                                        )
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                                HorizontalDivider(color = textMuted.copy(.2f))
                                Spacer(Modifier.height(12.dp))
                                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Harga Beli", color = textMuted, fontSize = 10.sp)
                                        Text(
                                            formatRupiah(s.buyPrice), color = textPrimary,
                                            fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Modal Total", color = textMuted, fontSize = 10.sp)
                                        Text(
                                            formatRupiah(s.totalInvestment), color = textPrimary,
                                            fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Lot", color = textMuted, fontSize = 10.sp)
                                        Text(
                                            "${s.quantity}", color = textPrimary,
                                            fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }


                Column(Modifier.padding(horizontal = 20.dp)) {
                    if (isEditing) {
                        Text(
                            "EDIT DATA", color = AccentCyan, fontSize = 11.sp,
                            fontWeight = FontWeight.Bold, letterSpacing = 2.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            editPrice, { editPrice = it }, Modifier.fillMaxWidth(),
                            label           = { Text("Harga Saat Ini (Rp/lembar)", color = textMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape           = RoundedCornerShape(12.dp), colors = tfColors, singleLine = true
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            editQty, { editQty = it }, Modifier.fillMaxWidth(),
                            label           = { Text("Jumlah Lot", color = textMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape           = RoundedCornerShape(12.dp), colors = tfColors, singleLine = true
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            editNotes, { editNotes = it }, Modifier.fillMaxWidth(),
                            label    = { Text("Catatan", color = textMuted) },
                            shape    = RoundedCornerShape(12.dp), colors = tfColors, minLines = 3
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                vm.updateStock(
                                    s.copy(
                                        currentPrice = editPrice.toDoubleOrNull() ?: s.currentPrice,
                                        quantity     = editQty.toIntOrNull()     ?: s.quantity,
                                        notes        = editNotes
                                    )
                                )
                                isEditing = false
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape    = RoundedCornerShape(12.dp),
                            colors   = ButtonDefaults.buttonColors(containerColor = AccentCyan)
                        ) {
                            Text(
                                "Simpan Perubahan", color = Dark_BgDeep,
                                fontWeight = FontWeight.ExtraBold, fontSize = 15.sp
                            )
                        }
                    } else {
                        Text(
                            "INFORMASI", color = textSecondary, fontSize = 11.sp,
                            fontWeight = FontWeight.Bold, letterSpacing = 2.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        listOf(
                            "Tanggal Beli"   to dateStr,
                            "Sektor"         to s.sector,
                            "Harga Beli"     to formatRupiah(s.buyPrice),
                            "Harga Sekarang" to formatRupiah(s.currentPrice),
                            "Jumlah Lot"     to "${s.quantity} lot",
                            "Total Lembar"   to "${s.quantity * 100} lembar",
                            "Modal"          to formatRupiah(s.totalInvestment),
                            "Nilai Sekarang" to formatRupiah(s.currentValue)
                        ).forEach { (label, value) ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                Arrangement.SpaceBetween
                            ) {
                                Text(label, color = textSecondary, fontSize = 14.sp)
                                Text(value, color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                            HorizontalDivider(color = textMuted.copy(.1f))
                        }
                        if (s.notes.isNotBlank()) {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "CATATAN", color = textSecondary, fontSize = 11.sp,
                                fontWeight = FontWeight.Bold, letterSpacing = 2.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bgCard)
                                    .border(1.dp, bgCardLight, RoundedCornerShape(12.dp))
                                    .padding(16.dp)
                            ) {
                                Text(s.notes, color = textPrimary, fontSize = 14.sp, lineHeight = 22.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(40.dp))
                }
            }
        } ?: Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Saham tidak ditemukan", color = textSecondary, fontSize = 16.sp)
        }
    }
}