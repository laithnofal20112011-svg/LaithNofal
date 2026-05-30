package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.CartItem
import com.example.ui.PosViewModel
import com.example.utils.Locales
import com.example.utils.PdfInvoiceGenerator
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosDashboard(viewModel: PosViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val lang by viewModel.language.collectAsStateWithLifecycle()

    if (currentUser == null) {
        LockScreen(viewModel)
    } else {
        MainDashboardShell(viewModel)
    }
}

// --- Keypad Login Screen with Theme matching Clean Minimalism ---
@Composable
fun LockScreen(viewModel: PosViewModel) {
    val typingPin by viewModel.typingPin.collectAsStateWithLifecycle()
    val loginError by viewModel.loginError.collectAsStateWithLifecycle()
    val lang by viewModel.language.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FF))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 420.dp)
        ) {
            // Stylized Lock Header
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF005AC1)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = if (lang == "ar") "نظام نقاط البيع البرمجي" else "POS Pro Terminal",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1C1E)
            )
            Text(
                text = if (lang == "ar") "أدخل رمز الدخول PIN للأمان" else "Enter security PIN code to unlock",
                fontSize = 13.sp,
                color = Color(0xFF44474E),
                modifier = Modifier.padding(top = 4.dp)
            )

            // Developer Quick access accounts panel
            Spacer(modifier = Modifier.height(20.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD7E3FF).copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (lang == "ar") "الدخول التجريبي لسهولة المراجعة:" else "Developer Quick Handshake Login:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF001B3E)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { viewModel.typingPin.value = "1111"; viewModel.submitPinCode() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEADDFF)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(38.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Admin (1111)", fontSize = 9.sp, color = Color(0xFF21005D), fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { viewModel.typingPin.value = "2222"; viewModel.submitPinCode() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD7E3FF)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(38.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Account (2222)", fontSize = 9.sp, color = Color(0xFF001B3E), fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { viewModel.typingPin.value = "3333"; viewModel.submitPinCode() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFDE0DB)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(38.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Sales (3333)", fontSize = 9.sp, color = Color(0xFF410002), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // PIN Bullet dots preview Indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(4) { index ->
                    val active = index < typingPin.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (active) Color(0xFF005AC1) else Color(0xFFC4C6D0))
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Unified Keypad Layout
            val numericKeys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("C", "0", "⌫")
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                for (row in numericKeys) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (key in row) {
                            Button(
                                onClick = {
                                    when (key) {
                                        "C" -> viewModel.typingPin.value = ""
                                        "⌫" -> {
                                            if (typingPin.isNotEmpty()) {
                                                viewModel.typingPin.value = typingPin.dropLast(1)
                                            }
                                        }
                                        else -> {
                                            if (typingPin.length < 4) {
                                                viewModel.typingPin.value = typingPin + key
                                                if (viewModel.typingPin.value.length == 4) {
                                                    viewModel.submitPinCode()
                                                }
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .size(64.dp)
                                    .testTag("pin_key_$key"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (key == "C" || key == "⌫") Color(0xFFF3F4F9) else Color.White
                                ),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, Color(0xFFC4C6D0)),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = key,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (key == "C") Color.Red else if (key == "⌫") Color(0xFF44474E) else Color(0xFF1A1C1E)
                                )
                            }
                        }
                    }
                }
            }

            if (loginError != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = loginError ?: "",
                    color = Color.Red,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// --- Main Logged Active Viewport with top-app-bars and navigation ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboardShell(viewModel: PosViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedTab by remember { mutableStateOf(0) } // 0: POS, 1: CRM, 2: Inventory, 3: Reports, 4: Configure

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF005AC1)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Store, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text("POS Pro", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
                            Text(
                                text = "Bilingual / ثنائي اللغة • ${currentUser?.username ?: ""} (${currentUser?.role ?: ""})",
                                fontSize = 10.sp,
                                color = Color(0xFF44474E)
                            )
                        }
                    }
                },
                actions = {
                    // Language Toggle
                    Button(
                        onClick = { viewModel.setLanguage(if (lang == "ar") "en" else "ar") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFF74777F)),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.padding(end = 8.dp).height(32.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(Icons.Default.Language, null, tint = Color(0xFF44474E), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("AR/EN", fontSize = 10.sp, color = Color(0xFF44474E), fontWeight = FontWeight.Bold)
                    }
                    // Logout
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(Icons.Default.ExitToApp, "Logout", tint = Color.Red)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF8F9FF))
            )
        },
        bottomBar = {
            // Material 3 Custom Navigation Bar representing the "Clean Minimalism" specifications
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 4.dp,
                color = Color(0xFFF3F4F9),
                border = BorderStroke(0.5.dp, Color(0xFFC4C6D0).copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabsInfo = listOf(
                        Triple(Icons.Default.ShoppingCart, if (lang == "ar") "المكتب" else "Home", 0),
                        Triple(Icons.Default.People, if (lang == "ar") "العملاء" else "CRM", 1),
                        Triple(Icons.Default.Inbox, if (lang == "ar") "المخزون" else "Stock", 2),
                        Triple(Icons.Default.Assessment, if (lang == "ar") "التقارير" else "Reports", 3),
                        Triple(Icons.Default.Settings, if (lang == "ar") "الخيار" else "Config", 4)
                    )

                    for (tab in tabsInfo) {
                        val active = selectedTab == tab.third
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { selectedTab = tab.third }
                                .padding(horizontal = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(64.dp)
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (active) Color(0xFFD7E3FF) else Color.Transparent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tab.first,
                                    contentDescription = tab.second,
                                    tint = if (active) Color(0xFF001B3E) else Color(0xFF44474E).copy(alpha = 0.8f)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tab.second,
                                fontSize = 10.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                color = if (active) Color(0xFF001B3E) else Color(0xFF44474E)
                            )
                        }
                    }
                }
            }
        },
        containerColor = Color(0xFFF8F9FF)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> PosDeskTab(viewModel)
                1 -> CrmTab(viewModel)
                2 -> InventoryTab(viewModel)
                3 -> ReportsTab(viewModel)
                4 -> SettingsTab(viewModel)
            }
        }
    }
}

// ==========================================
// 1. --- POS DESK TAB (SELL SCREEN) ---
// ==========================================
@Composable
fun PosDeskTab(viewModel: PosViewModel) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategoryEn.collectAsStateWithLifecycle()
    val cartItems = viewModel.cartItems

    Row(modifier = Modifier.fillMaxSize()) {
        // Left Column: Catalog Items
        Column(
            modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            // Search Input Block
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchQuery.value = it },
                placeholder = { Text(Locales.get("search_product", lang), fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF005AC1),
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Category selector
            val categories = listOf("All", "Coffee & Drinks", "Bakery & Desserts", "Snacks & Groceries")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    val capStr = if (lang == "ar") {
                        when (cat) {
                            "All" -> "كل الفئات"
                            "Coffee & Drinks" -> "مشروبات"
                            "Bakery & Desserts" -> "مخبوزات"
                            "Snacks & Groceries" -> "غذائيات"
                            else -> cat
                        }
                    } else cat

                    Surface(
                        modifier = Modifier
                            .clickable { viewModel.selectedCategoryEn.value = cat }
                            .height(32.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) Color(0xFFD7E3FF) else Color.White,
                        border = BorderStroke(1.dp, if (isSelected) Color(0xFF005AC1) else Color(0xFFC4C6D0))
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(capStr, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color(0xFF001B3E) else Color(0xFF44474E))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Products Grid
            val filteredProducts = allProducts.filter { prod ->
                val matchSearch = prod.nameEn.contains(searchQuery, ignoreCase = true) ||
                        prod.nameAr.contains(searchQuery) ||
                        (prod.barcode?.contains(searchQuery) ?: false)
                val matchCategory = selectedCategory == "All" || prod.categoryEn == selectedCategory
                matchSearch && matchCategory
            }

            if (filteredProducts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (lang == "ar") "لا يوجد نتائج مطابقة" else "Catalog item not found", color = Color.Gray, fontSize = 13.sp)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 130.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredProducts) { item ->
                        val inStock = item.stock > 0
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.addToCart(item) },
                            color = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFC4C6D0).copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (lang == "ar") item.nameAr else item.nameEn,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("${item.price} ${Locales.get("currency", lang)}", fontSize = 12.sp, color = Color(0xFF001B3E), fontWeight = FontWeight.Bold)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (inStock) Color(0xFFD7E3FF) else Color(0xFFFDE0DB))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (inStock) "x${item.stock}" else "Out",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (inStock) Color(0xFF001B3E) else Color(0xFF410002)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Right Column: Shopping Cart, Customer Linking & Payment selection
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFC4C6D0).copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Cart Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF3F4F9))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(Locales.get("cart_title", lang), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    IconButton(onClick = { viewModel.clearCart() }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.DeleteSweep, "Clear Cart", tint = Color.Red, modifier = Modifier.size(18.dp))
                    }
                }

                // Customer Link bar / CRM panel
                val selectedCustomer by viewModel.selectedCustomer.collectAsStateWithLifecycle()
                val allCustomers by viewModel.allCustomers.collectAsStateWithLifecycle()
                var showCrmAttachModal by remember { mutableStateOf(false) }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCrmAttachModal = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .background(Color(0xFFF8F9FF), shape = RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.CardGiftcard, null, tint = Color(0xFF005AC1), modifier = Modifier.size(16.dp))
                        if (selectedCustomer != null) {
                            Column {
                                Text(selectedCustomer!!.name, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Loyalty Tier: ${viewModel.getAppliedDiscountPercentage()}% OFF", fontSize = 9.sp, color = Color(0xFF005AC1))
                            }
                        } else {
                            Text(if (lang == "ar") "ربط عميل CRM للخصم" else "Attach CRM Customer (Loyalty)", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                    Icon(Icons.Default.ArrowDropDown, null, tint = Color.Gray)
                }

                if (showCrmAttachModal) {
                    Dialog(onDismissRequest = { showCrmAttachModal = false }) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Attach CRM Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(12.dp))
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.heightIn(max = 250.dp)
                                ) {
                                    item {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.selectDiscountCustomer(null)
                                                    showCrmAttachModal = false
                                                }
                                                .border(1.dp, Color(0xFFC4C6D0), RoundedCornerShape(8.dp))
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text("None / Clear Customer Link", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    items(allCustomers) { customer ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.selectDiscountCustomer(customer)
                                                    showCrmAttachModal = false
                                                }
                                                .background(Color(0xFFF8F9FF), RoundedCornerShape(12.dp))
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                Text(customer.phone, fontSize = 10.sp, color = Color.Gray)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFD7E3FF))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("${customer.points} PTS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF001B3E))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Cart LazyItems list
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    if (cartItems.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(Locales.get("empty_cart", lang), color = Color.LightGray, fontSize = 12.sp)
                            }
                        }
                    } else {
                        items(cartItems) { item ->
                            val pName = if (lang == "ar") item.product.nameAr else item.product.nameEn
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pName, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("${item.product.price} x ${item.quantity}", fontSize = 10.sp, color = Color.Gray)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = { viewModel.decreaseQuantity(item.product) },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(Icons.Default.RemoveCircleOutline, null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                                    }
                                    Text("${item.quantity}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    IconButton(
                                        onClick = { viewModel.addToCart(item.product) },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(Icons.Default.AddCircleOutline, null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Billing calculations Card matching Clean Minimalism Layout
                var showCheckoutDrawer by remember { mutableStateOf(false) }

                Surface(
                    color = Color(0xFFD7E3FF),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val originalTotal = cartItems.sumOf { it.product.price * it.quantity }
                        val discount = viewModel.getDiscountAmount()
                        val grandTotal = viewModel.getCartTotal()

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(Locales.get("subtotal", lang), fontSize = 12.sp, color = Color(0xFF001B3E))
                            Text("${String.format(Locale.US, "%.2f", originalTotal)} ${Locales.get("currency", lang)}", fontSize = 12.sp, color = Color(0xFF001B3E))
                        }
                        if (discount > 0) {
                            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${Locales.get("discount", lang)} (VIP)", fontSize = 12.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                                Text("-${String.format(Locale.US, "%.2f", discount)} ${Locales.get("currency", lang)}", fontSize = 12.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(Locales.get("tax", lang), fontSize = 10.sp, color = Color(0xFF001B3E).copy(alpha = 0.7f))
                            val vat = grandTotal - (grandTotal / 1.15)
                            Text("${String.format(Locale.US, "%.2f", vat)} ${Locales.get("currency", lang)}", fontSize = 10.sp, color = Color(0xFF001B3E).copy(alpha = 0.7f))
                        }

                        Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFF001B3E).copy(alpha = 0.2f))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (lang == "ar") "المبلغ المستحق:" else "Grand Total:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF001B3E))
                            Text("${String.format(Locale.US, "%.2f", grandTotal)} ${Locales.get("currency", lang)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF001B3E))
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { if (cartItems.isNotEmpty()) showCheckoutDrawer = true },
                            modifier = Modifier.fillMaxWidth().height(44.dp).testTag("checkout_trigger_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005AC1)),
                            shape = RoundedCornerShape(22.dp),
                            enabled = cartItems.isNotEmpty()
                        ) {
                            Icon(Icons.Default.CreditCard, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (lang == "ar") "دفع الفاتورة والإنهاء" else "Pay & Complete", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Billing Payment Checkout Dialog
                if (showCheckoutDrawer) {
                    CheckoutModal(
                        viewModel = viewModel,
                        onDismiss = { showCheckoutDrawer = false }
                    )
                }
            }
        }
    }
}

// --- CHECKOUT MODAL IMPLEMENTING REAL MOCK ONLINE GATEWAYS ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutModal(viewModel: PosViewModel, onDismiss: () -> Unit) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val grandTotal = viewModel.getCartTotal()
    val selectedMethod by viewModel.paymentMethod.collectAsStateWithLifecycle()
    val isProcessing by viewModel.isGatewayProcessing.collectAsStateWithLifecycle()

    // Stripe Visa state variables
    val cardNo by viewModel.cardNo.collectAsStateWithLifecycle()
    val cardExpiry by viewModel.cardExpiry.collectAsStateWithLifecycle()
    val cardCvc by viewModel.cardCvc.collectAsStateWithLifecycle()

    // PayPal state variables
    val payPalEmail by viewModel.payPalEmail.collectAsStateWithLifecycle()

    // Fawry states
    val fawryRefNo by viewModel.fawryReferenceNumber.collectAsStateWithLifecycle()

    // Cash properties
    val cashPaidAmount by viewModel.cashPaidAmount.collectAsStateWithLifecycle()

    Dialog(onDismissRequest = { if (!isProcessing) onDismiss() }) {
        Surface(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (lang == "ar") "بوابة الدفع الإلكترونية" else "Online Gateway Processing",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1C1E)
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${if (lang == "ar") "المبلغ المستحق للتسجيل:" else "Payable Amount:"} $grandTotal ${Locales.get("currency", lang)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF005AC1)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Selector for Payment Methods
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val listMethods = listOf("Cash", "Stripe", "PayPal", "Fawry")
                    for (method in listMethods) {
                        val cardActive = selectedMethod == method
                        Button(
                            onClick = { viewModel.paymentMethod.value = method },
                            modifier = Modifier.weight(1f).height(36.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (cardActive) Color(0xFFD7E3FF) else Color(0xFFF3F4F9)
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                method,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (cardActive) Color(0xFF001B3E) else Color(0xFF44474E)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (isProcessing) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        CircularProgressIndicator(color = Color(0xFF005AC1))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            if (lang == "ar") "جاري تأمين الإتصال بالبوابة المالية..." else "Securing financial authorization...",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    // Body depending on selected payment gateway
                    when (selectedMethod) {
                        "Cash" -> {
                            OutlinedTextField(
                                value = cashPaidAmount,
                                onValueChange = { viewModel.cashPaidAmount.value = it },
                                label = { Text(Locales.get("paid_amount", lang)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                            val fChange = ((cashPaidAmount.toDoubleOrNull() ?: grandTotal) - grandTotal).coerceAtLeast(0.0)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(Locales.get("change_amount", lang), fontSize = 12.sp)
                                Text("$fChange ${Locales.get("currency", lang)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        "Stripe" -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("💳 Stripe Credit Gateway", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
                                OutlinedTextField(
                                    value = cardNo,
                                    onValueChange = { if (it.length <= 16) viewModel.cardNo.value = it },
                                    placeholder = { Text("4242 4242 4242 4242") },
                                    label = { Text("Card Number / رقم البطاقة") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = cardExpiry,
                                        onValueChange = { viewModel.cardExpiry.value = it },
                                        placeholder = { Text("MM/YY") },
                                        label = { Text("Expiry") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = cardCvc,
                                        onValueChange = { if (it.length <= 3) viewModel.cardCvc.value = it },
                                        placeholder = { Text("CVV") },
                                        label = { Text("CVC") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                        "PayPal" -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("📱 PayPal Express Wallet API", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
                                OutlinedTextField(
                                    value = payPalEmail,
                                    onValueChange = { viewModel.payPalEmail.value = it },
                                    label = { Text("PayPal Account Email / البريد الإلكتروني") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        "Fawry" -> {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("📍 Fawry Cash bill aggregator", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
                                Text(
                                    text = if (lang == "ar") "سينشأ رمز دفع فوري آمن ومطابق للمواصفات." else "Choosing this generates a 12-digit payment slip reference to settle at any Fawry retail spot.",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { onDismiss() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3F4F9)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(Locales.get("cancel", lang), color = Color.Gray)
                        }

                        Button(
                            onClick = {
                                if (selectedMethod != "Cash") {
                                    // Simulated online gateway validation
                                    if (selectedMethod == "Stripe" && cardNo.length < 16) {
                                        Toast.makeText(viewModel.getApplication(), "Invalid Visa details", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    if (selectedMethod == "PayPal" && !payPalEmail.contains("@")) {
                                        Toast.makeText(viewModel.getApplication(), "Invalid PayPal login", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    
                                    viewModel.triggerOnlineGatewayTransaction {
                                        viewModel.completeCheckout()
                                        onDismiss()
                                        Toast.makeText(viewModel.getApplication(), "Gateway Charge Authorized and Invoice Created", Toast.LENGTH_LONG).show()
                                    }
                                } else {
                                    viewModel.completeCheckout()
                                    onDismiss()
                                    Toast.makeText(viewModel.getApplication(), Locales.get("checkout_success", lang), Toast.LENGTH_LONG).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005AC1)),
                            modifier = Modifier.weight(1.5f).testTag("confirm_and_print_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(Locales.get("confirm_payment", lang), color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. --- CRM TAB (CUSTOMER RELATIONSHIPS) ---
// ==========================================
@Composable
fun CrmTab(viewModel: PosViewModel) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val allCustomers by viewModel.allCustomers.collectAsStateWithLifecycle()

    var showAddCustomerForm by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (lang == "ar") "دليل إدارة العملاء (CRM)" else "Customer Relationship Management",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1C1E)
                )
                Text(
                    text = if (lang == "ar") "تتبع النقاط والمبيعات والخصومات المخصصة" else "Loyalties, metric rewards & premium discounts tracker",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
            Button(
                onClick = { showAddCustomerForm = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005AC1)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (lang == "ar") "إضافة عميل" else "Add Lead", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (allCustomers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (lang == "ar") "لا يوجد عملاء مسجلين" else "No CRM customers loaded. Tap 'Add Lead' to seed database.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(allCustomers) { customer ->
                    crmItemRow(customer = customer, viewModel = viewModel, lang = lang)
                }
            }
        }
    }

    if (showAddCustomerForm) {
        AddCustomerModal(viewModel = viewModel, onDismiss = { showAddCustomerForm = false })
    }
}

@Composable
fun crmItemRow(customer: Customer, viewModel: PosViewModel, lang: String) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFC4C6D0).copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Phone, null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                    Text(customer.phone, fontSize = 11.sp, color = Color.Gray)
                }
                Text("Mail: ${customer.email} • Note: ${customer.notes}", fontSize = 10.sp, color = Color.Gray)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFD7E3FF))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("${customer.points} Points", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF001B3E))
                    }
                    Text("Spent: ${customer.totalSpent} ${Locales.get("currency", lang)}", fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                    Text("Purchases: ${customer.purchaseCount}", fontSize = 9.sp, color = Color.Gray)
                }

                IconButton(onClick = { viewModel.deleteCustomer(customer) }) {
                    Icon(Icons.Default.Delete, null, tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun AddCustomerModal(viewModel: PosViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Add Customer Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (Dislikes/Likes)") }, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray), modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (name.isNotEmpty() && phone.isNotEmpty()) {
                                viewModel.saveNewCustomer(Customer(name = name, phone = phone, email = email, notes = notes))
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005AC1)),
                        modifier = Modifier.weight(1.5f)
                    ) {
                        Text("Add to CRM")
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. --- INVENTORY TAB (STOCK SCREEN) ---
// ==========================================
@Composable
fun InventoryTab(viewModel: PosViewModel) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var showProductForm by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(Locales.get("product_list", lang), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
                Text(
                    text = if (lang == "ar") "تحقق من الكتالوج ومستويات المخزون الحالي" else "Inspect your items catalog, prices & stock configurations",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            // Restrict modifying catalog to ADMIN role only
            Button(
                onClick = {
                    if (currentUser?.role != "Admin") {
                        Toast.makeText(viewModel.getApplication(), "Access Denied: Admin clearance needed to alter stock", Toast.LENGTH_SHORT).show()
                    } else {
                        editingProduct = null
                        showProductForm = true
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentUser?.role == "Admin") Color(0xFF005AC1) else Color.Gray
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Default.AddBox, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(Locales.get("add_product", lang), fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Warning alerts list
        val lowStockProducts = allProducts.filter { it.stock <= 15 }
        if (lowStockProducts.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDE0DB)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, null, tint = Color(0xFF410002), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${Locales.get("low_stock_warnings", lang)}: ${lowStockProducts.size} ${if (lang == "ar") "مواد توشك على النفاد!" else "items are critically low in stock!"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF410002)
                    )
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
            items(allProducts) { product ->
                val limitStock = product.stock <= 15
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFC4C6D0).copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(if (lang == "ar") product.nameAr else product.nameEn, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Category: ${if (lang == "ar") product.categoryAr else product.categoryEn} • Barcode: ${product.barcode ?: "None"}", fontSize = 10.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFFF3F4F9)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                    Text("Cost: ${product.cost} ${Locales.get("currency", lang)}", fontSize = 10.sp)
                                }
                                Box(modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFFD7E3FF)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                    Text("Price: ${product.price} ${Locales.get("currency", lang)}", fontSize = 10.sp, color = Color(0xFF001B3E), fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (limitStock) Color(0xFFFDE0DB) else Color(0xFFEADDFF))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${product.stock} Units",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (limitStock) Color(0xFF410002) else Color(0xFF21005D)
                                )
                            }

                            // Edit Action
                            IconButton(
                                onClick = {
                                    if (currentUser?.role != "Admin") {
                                        Toast.makeText(viewModel.getApplication(), "Access Denied: Only Admin can modify products", Toast.LENGTH_SHORT).show()
                                    } else {
                                        editingProduct = product
                                        showProductForm = true
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Edit, "Edit", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProductForm) {
        ProductFormModal(viewModel = viewModel, product = editingProduct, onDismiss = { showProductForm = false })
    }
}

@Composable
fun ProductFormModal(viewModel: PosViewModel, product: Product?, onDismiss: () -> Unit) {
    var nameAr by remember { mutableStateOf(product?.nameAr ?: "") }
    var nameEn by remember { mutableStateOf(product?.nameEn ?: "") }
    var price by remember { mutableStateOf(product?.price?.toString() ?: "") }
    var cost by remember { mutableStateOf(product?.cost?.toString() ?: "") }
    var stock by remember { mutableStateOf(product?.stock?.toString() ?: "") }
    var barcode by remember { mutableStateOf(product?.barcode ?: "") }
    var categoryAr by remember { mutableStateOf(product?.categoryAr ?: "القهوة والمشروبات") }
    var categoryEn by remember { mutableStateOf(product?.categoryEn ?: "Coffee & Drinks") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().wrapContentHeight()
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(if (product == null) "Add New Product" else "Edit Product", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(value = nameAr, onValueChange = { nameAr = it }, label = { Text("Arabic Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("English Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price (SAR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cost, onValueChange = { cost = it }, label = { Text("Cost (SAR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock Qty") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = barcode, onValueChange = { barcode = it }, label = { Text("Barcode (Optional)") }, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    if (product != null) {
                        Button(
                            onClick = {
                                viewModel.deleteProduct(product)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Delete")
                        }
                    }

                    Button(
                        onClick = {
                            val prVal = price.toDoubleOrNull() ?: 0.0
                            val coVal = cost.toDoubleOrNull() ?: 0.0
                            val stVal = stock.toIntOrNull() ?: 0
                            if (nameAr.isNotEmpty() && nameEn.isNotEmpty() && prVal > 0) {
                                viewModel.saveProduct(
                                    id = product?.id ?: 0,
                                    nameAr = nameAr,
                                    nameEn = nameEn,
                                    price = prVal,
                                    cost = coVal,
                                    stock = stVal,
                                    categoryAr = categoryAr,
                                    categoryEn = categoryEn,
                                    barcode = barcode
                                )
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005AC1)),
                        modifier = Modifier.weight(1.5f)
                    ) {
                        Text("Save Catalog")
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. --- REPORTS TAB (SALES ANALYTICS) ---
// ==========================================
@Composable
fun ReportsTab(viewModel: PosViewModel) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val allInvoices by viewModel.allInvoices.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    // Access control: Salesperson is restricted from reading internal accounting metrics
    if (currentUser?.role == "Salesperson") {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Default.Security, null, tint = Color.Red, modifier = Modifier.size(54.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (lang == "ar") "غير مصرح: تطلب صلاحية مراجعة الحسابات" else "Unauthorized View: Administrator or Accountant Clearance Required",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1C1E),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (lang == "ar") "الرجاء تسجيل الدخول بحساب محاسب لرؤية التقارير" else "Please request login promotion to inspect financial indicators.",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        return
    }

    // Calculating Metrics
    val totalRevenue = allInvoices.sumOf { it.totalAmount }
    val totalCost = allInvoices.sumOf { inv ->
        inv.items.sumOf { it.cost * it.quantity }
    }
    val totalProfit = totalRevenue - totalCost
    val totalQuantity = allInvoices.sumOf { inv -> inv.items.sumOf { it.quantity } }
    val inventoryValVal = allProducts.sumOf { it.cost * it.stock }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(if (lang == "ar") "محاسبة ونقاط الإحصائيات" else "Financial Reports & Auditing", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
        Spacer(modifier = Modifier.height(16.dp))

        // Grid metrics card matching Clean Minimalism (Today's performance stats block look the same)
        Surface(
            color = Color(0xFFD7E3FF),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(Locales.get("reports_sales", lang), fontSize = 12.sp, color = Color(0xFF001B3E))
                Text("${String.format(Locale.US, "%.2f", totalRevenue)} ${Locales.get("currency", lang)}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF001B3E))

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = Color.White.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).padding(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(Locales.get("reports_profit", lang), fontSize = 10.sp, color = Color(0xFF001B3E).copy(alpha = 0.8f))
                            Text("${String.format(Locale.US, "%.2f", totalProfit)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF001B3E))
                        }
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).padding(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(Locales.get("reports_items_sold", lang), fontSize = 10.sp, color = Color(0xFF001B3E).copy(alpha = 0.8f))
                            Text("$totalQuantity pcs", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF001B3E))
                        }
                    }
                }
            }
        }

        // Sub card: Assets valuation
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFC4C6D0).copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(Locales.get("reports_inventory_val", lang), fontSize = 11.sp, color = Color.Gray)
                    Text("${String.format(Locale.US, "%.2f", inventoryValVal)} ${Locales.get("currency", lang)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
                }
                Icon(Icons.Default.Inventory2, null, tint = Color(0xFF005AC1).copy(alpha = 0.8f))
            }
        }

        // Invoices and order items history logs directory
        Text(if (lang == "ar") "سجل ومسار التدقيق المالي" else "Historic Ticket Audit Trail", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
        Spacer(modifier = Modifier.height(10.dp))

        if (allInvoices.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(Locales.get("no_invoices", lang), color = Color.Gray)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (invoice in allInvoices) {
                    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
                    val formattedDate = sdf.format(Date(invoice.timestamp))
                    
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFC4C6D0).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().clickable {
                            // Quick file share
                            val file = com.example.utils.PdfInvoiceGenerator.generateReceiptPdf(context, invoice, lang)
                            if (file != null) {
                                shareFile(context, file)
                            }
                        }
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(invoice.invoiceNumber, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Date: $formattedDate • Payment: ${invoice.paymentMethod}", fontSize = 10.sp, color = Color.Gray)
                                Text("Customer: ${invoice.customerName ?: (if (lang == "ar") "غير مسجل" else "Guest")}", fontSize = 10.sp, color = Color.Gray)
                            }
                            Text("${invoice.totalAmount} ${Locales.get("currency", lang)}", fontSize = 13.sp, color = Color(0xFF005AC1), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. --- SETTINGS & BLUETOOTH PRINTER TAB ---
// ==========================================
@Composable
fun SettingsTab(viewModel: PosViewModel) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val printerStatus by viewModel.printerStatus.collectAsStateWithLifecycle()
    val connectedPrinterName by viewModel.connectedPrinterName.collectAsStateWithLifecycle()
    val logs by viewModel.printerLogs.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(Locales.get("printer_connection", lang), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
        Spacer(modifier = Modifier.height(12.dp))

        // Thermal Setup Section
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFC4C6D0).copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (lang == "ar") "رابط البلوتوث الذكي" else "Bluetooth Local Search", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (printerStatus == "Connected") Color(0xFFD7E3FF) else Color(0xFFFDE0DB))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = printerStatus,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (printerStatus == "Connected") Color(0xFF001B3E) else Color(0xFF410002)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                if (connectedPrinterName != null) {
                    Text("Connected Hardware: $connectedPrinterName", fontSize = 11.sp, color = Color.Gray)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.fakeScanAndConnectThermalPrinter("MobiPrint ESC/POS 80mm") },
                        modifier = Modifier.height(38.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005AC1)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (lang == "ar") "بحث وتوصيل" else "Scan & Connect", fontSize = 11.sp)
                    }

                    Button(
                        onClick = { viewModel.testPrintSamplePage() },
                        enabled = printerStatus == "Connected",
                        modifier = Modifier.height(38.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3F4F9)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (lang == "ar") "طباعة تجريبية" else "Test Paper Feed", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
        }

        // Live spool console output stream
        Text(if (lang == "ar") "مدونة اتصال المخرجات ESC/POS" else "Thermal Hardware Out Spool Console", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
                .padding(10.dp)
        ) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                if (logs.isEmpty()) {
                    item {
                        Text("[Spool Idle] Waiting for print outputs...", color = Color.Green, fontSize = 11.sp)
                    }
                } else {
                    items(logs) { log ->
                        Text(log, color = Color.Green, fontSize = 11.sp)
                    }
                }
            }
        }

        // Wipe Database Button
        Spacer(modifier = Modifier.height(24.dp))
        Divider(color = Color(0xFFC4C6D0).copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(12.dp))

        // Access control: block Accountant / Salesperson from resetting entire SQL DB content
        Button(
            onClick = {
                if (currentUser?.role != "Admin") {
                    Toast.makeText(viewModel.getApplication(), "Access Denied: Reset needs top administrative access", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.clearDatabaseData()
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (currentUser?.role == "Admin") Color.Red.copy(alpha = 0.8f) else Color.Gray
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.DeleteForever, null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(Locales.get("clear_data", lang), fontWeight = FontWeight.Bold)
        }
    }
}

// --- Native OS Level PDF Sharing Intent Handler ---
private fun shareFile(context: android.content.Context, file: java.io.File) {
    try {
        val authority = "${context.packageName}.fileprovider"
        val fileUri: Uri = FileProvider.getUriForFile(context, authority, file)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share POS Receipt PDF"))
    } catch (e: Exception) {
        Toast.makeText(context, "Failed to share PDF: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
