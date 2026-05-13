package com.dwikyandhika0030.saham.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dwikyandhika0030.saham.model.Stock
import com.dwikyandhika0030.saham.util.ViewModelFactory

// Accent colors
private val AccentCyan  = Color(0xFF00E5FF)
private val AccentGreen = Color(0xFF00E676)
private val AccentRed   = Color(0xFFFF1744)

// Dark mode colors
private val Dark_BgDeep      = Color(0xFF090D1A)
private val Dark_BgCard      = Color(0xFF111827)
private val Dark_BgCardLight = Color(0xFF1A2235)
private val Dark_TextPrimary = Color(0xFFECEFF1)
private val Dark_TextMuted   = Color(0xFF455A64)

// Light mode colors
private val Light_BgDeep      = Color(0xFFF0F4F8)
private val Light_BgCard      = Color(0xFFFFFFFF)
private val Light_BgCardLight = Color(0xFFE2EAF4)
private val Light_TextPrimary = Color(0xFF0D1B2E)
private val Light_TextMuted   = Color(0xFF90A4AE)

val SectorList = listOf(
    "Keuangan", "Teknologi", "Energi", "Kesehatan",
    "Infrastruktur", "Properti", "Konsumer", "Industri", "Tambang", "Lainnya"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScreen(
    navController: NavController,
    factory      : ViewModelFactory,
    themeVm      : ThemeViewModel
) {
    val vm: MainViewModel = viewModel(factory = factory)
    val isDark by themeVm.isDarkMode.collectAsStateWithLifecycle()

    // Pilih warna berdasarkan tema
    val bgDeep      = if (isDark) Dark_BgDeep      else Light_BgDeep
    val bgCard      = if (isDark) Dark_BgCard      else Light_BgCard
    val bgCardLight = if (isDark) Dark_BgCardLight else Light_BgCardLight
    val textPrimary = if (isDark) Dark_TextPrimary else Light_TextPrimary
    val textMuted   = if (isDark) Dark_TextMuted   else Light_TextMuted

    val headerGradient = if (isDark)
        Brush.verticalGradient(listOf(Color(0xFF0D1B2E), Dark_BgDeep))
    else
        Brush.verticalGradient(listOf(Color(0xFFDCEAF8), Light_BgDeep))

    var ticker   by remember { mutableStateOf("") }
    var name     by remember { mutableStateOf("") }
    var buyPrice by remember { mutableStateOf("") }
    var curPrice by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var sector   by remember { mutableStateOf("Lainnya") }
    var notes    by remember { mutableStateOf("") }
    var showDrop by remember { mutableStateOf(false) }
    var errMsg   by remember { mutableStateOf("") }

    val preview = remember(buyPrice, curPrice, quantity) {
        val bp  = buyPrice.toDoubleOrNull() ?: return@remember null
        val cp  = curPrice.toDoubleOrNull()  ?: return@remember null
        val qty = quantity.toIntOrNull()      ?: return@remember null
        if (qty <= 0) return@remember null
        val pl  = (cp - bp) * qty * 100.0
        val pct = if (bp != 0.0) ((cp - bp) / bp) * 100 else 0.0
        Triple(pl, pct, pl >= 0)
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
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {


            Box(
                Modifier
                    .fillMaxWidth()
                    .background(headerGradient)
                    .padding(top = 48.dp, bottom = 20.dp)
                    .padding(horizontal = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick  = { navController.popBackStack() },
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(bgCardLight)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = textPrimary)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "TAMBAH SAHAM", color = AccentCyan, fontSize = 11.sp,
                            fontWeight = FontWeight.Bold, letterSpacing = 3.sp
                        )
                        Text(
                            "Data Investasi Baru", color = textPrimary, fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }


            Column(Modifier.padding(horizontal = 20.dp)) {

                // Preview P/L
                preview?.let { (pl, pct, isP) ->
                    val plC = if (isP) AccentGreen else AccentRed
                    Card(
                        Modifier.fillMaxWidth(), RoundedCornerShape(16.dp),
                        CardDefaults.cardColors(containerColor = bgCard),
                        border = BorderStroke(1.dp, plC.copy(.4f))
                    ) {
                        Row(
                            Modifier.padding(16.dp).fillMaxWidth(),
                            Arrangement.SpaceBetween, Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Preview P/L", color = textMuted, fontSize = 11.sp,
                                    letterSpacing = 1.sp, fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${if (isP) "+" else ""}${formatRupiah(pl)}",
                                    color = plC, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(plC.copy(.15f))
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    "${if (isP) "+" else ""}${"%.2f".format(pct)}%",
                                    color = plC, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }


                Text(
                    "INFORMASI SAHAM", color = AccentCyan, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 2.sp
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    ticker, { ticker = it.uppercase() }, Modifier.fillMaxWidth(),
                    label  = { Text("Ticker (contoh: BBCA)", color = textMuted) },
                    shape  = RoundedCornerShape(12.dp), colors = tfColors, singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    name, { name = it }, Modifier.fillMaxWidth(),
                    label  = { Text("Nama Perusahaan", color = textMuted) },
                    shape  = RoundedCornerShape(12.dp), colors = tfColors, singleLine = true
                )


                Spacer(Modifier.height(20.dp))
                Text(
                    "DATA TRANSAKSI", color = AccentCyan, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 2.sp
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    buyPrice, { buyPrice = it }, Modifier.fillMaxWidth(),
                    label           = { Text("Harga Beli (Rp/lembar)", color = textMuted) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape           = RoundedCornerShape(12.dp), colors = tfColors, singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    curPrice, { curPrice = it }, Modifier.fillMaxWidth(),
                    label           = { Text("Harga Saat Ini (Rp/lembar)", color = textMuted) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape           = RoundedCornerShape(12.dp), colors = tfColors, singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    quantity, { quantity = it }, Modifier.fillMaxWidth(),
                    label           = { Text("Jumlah Lot (1 lot = 100 lembar)", color = textMuted) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape           = RoundedCornerShape(12.dp), colors = tfColors, singleLine = true
                )


                Spacer(Modifier.height(20.dp))
                Text(
                    "DETAIL TAMBAHAN", color = AccentCyan, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 2.sp
                )
                Spacer(Modifier.height(8.dp))
                ExposedDropdownMenuBox(showDrop, { showDrop = it }) {
                    OutlinedTextField(
                        sector, {}, readOnly = true,
                        label        = { Text("Sektor", color = textMuted) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(showDrop) },
                        modifier     = Modifier.fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        shape        = RoundedCornerShape(12.dp), colors = tfColors
                    )
                    ExposedDropdownMenu(
                        showDrop, { showDrop = false },
                        modifier = Modifier.background(bgCard)
                    ) {
                        SectorList.forEach { s ->
                            DropdownMenuItem(
                                { Text(s, color = textPrimary) },
                                onClick = { sector = s; showDrop = false }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    notes, { notes = it }, Modifier.fillMaxWidth(),
                    label    = { Text("Catatan (opsional)", color = textMuted) },
                    shape    = RoundedCornerShape(12.dp), colors = tfColors,
                    minLines = 3, maxLines = 5
                )


                if (errMsg.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AccentRed.copy(.1f))
                            .border(1.dp, AccentRed.copy(.3f), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text(errMsg, color = AccentRed, fontSize = 13.sp)
                    }
                }


                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        errMsg = ""
                        when {
                            ticker.isBlank()                     -> errMsg = "Ticker tidak boleh kosong"
                            name.isBlank()                       -> errMsg = "Nama perusahaan tidak boleh kosong"
                            buyPrice.toDoubleOrNull() == null    -> errMsg = "Harga beli tidak valid"
                            curPrice.toDoubleOrNull() == null    -> errMsg = "Harga saat ini tidak valid"
                            (quantity.toIntOrNull() ?: 0) <= 0  -> errMsg = "Jumlah lot tidak valid"
                            else -> {
                                vm.insertStock(
                                    Stock(
                                        ticker       = ticker.trim(),
                                        name         = name.trim(),
                                        buyPrice     = buyPrice.toDouble(),
                                        currentPrice = curPrice.toDouble(),
                                        quantity     = quantity.toInt(),
                                        sector       = sector,
                                        notes        = notes.trim()
                                    )
                                )
                                navController.popBackStack()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape    = RoundedCornerShape(14.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = AccentCyan)
                ) {
                    Text(
                        "Simpan Saham", color = Dark_BgDeep, fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp, letterSpacing = 0.5.sp
                    )
                }
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}