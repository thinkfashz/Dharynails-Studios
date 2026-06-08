package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.*

// Helper function to format prices to Chilean Peso (. as thousands separator)
fun formatCLP(amount: Double): String {
    return "$" + String.format(Locale.GERMANY, "%,.0f", amount)
}

// Global intent loader
fun openUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (e: Exception) {
        // Fallback
    }
}

// Formats reservation WA message
fun generateWhatsAppBookingLink(number: String, service: String, date: String, time: String, name: String, phone: String, comment: String): String {
    val cleanNumber = number.replace("+", "").replace(" ", "")
    val text = """
        Hola Dharynails, quiero reservar:
        Servicio: $service
        Fecha: $date
        Hora: $time
        Nombre: $name
        Teléfono: $phone
        Comentario: $comment
        Vengo desde la web.
    """.trimIndent()
    val encoded = URLEncoder.encode(text, "UTF-8")
    return "https://wa.me/$cleanNumber?text=$encoded"
}

// Formats shopping cart query WA message
fun generateWhatsAppCartLink(number: String, cartSummary: String, total: Double, name: String, pickupOpt: String): String {
    val cleanNumber = number.replace("+", "").replace(" ", "")
    val text = """
        Hola Dharynails, quiero consultar por estos productos:
        $cartSummary
        Total estimado: ${formatCLP(total)}
        Nombre: $name
        Retiro/consulta: $pickupOpt
    """.trimIndent()
    val encoded = URLEncoder.encode(text, "UTF-8")
    return "https://wa.me/$cleanNumber?text=$encoded"
}

// Formats course query WA message
fun generateWhatsAppCourseLink(number: String, courseName: String): String {
    val cleanNumber = number.replace("+", "").replace(" ", "")
    val text = "Hola Dharynails, quiero información sobre los cursos disponibles, especialmente el $courseName."
    val encoded = URLEncoder.encode(text, "UTF-8")
    return "https://wa.me/$cleanNumber?text=$encoded"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DharynailsApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val businessConfig by viewModel.businessConfig.collectAsStateWithLifecycle()
    val config = businessConfig ?: BusinessConfig()

    val services by viewModel.services.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val reservations by viewModel.reservations.collectAsStateWithLifecycle()
    val clients by viewModel.clients.collectAsStateWithLifecycle()

    var showAdminAuthDialog by remember { mutableStateOf(false) }
    var showCartDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(
                            text = config.address.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Dharynails ",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Light,
                                    fontStyle = FontStyle.Italic,
                                    fontFamily = FontFamily.Serif,
                                    color = NegroContraste
                                )
                            )
                            Text(
                                text = "Studios",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    color = FucsiaElegante
                                )
                            )
                        }
                    }
                },
                actions = {
                    // Admin login shortcut
                    IconButton(
                        onClick = {
                            if (viewModel.isAdminAuthenticated) {
                                viewModel.switchTab(AppTab.ADMIN)
                            } else {
                                showAdminAuthDialog = true
                            }
                        },
                        modifier = Modifier.testTag("admin_shortcut_button")
                    ) {
                        Icon(
                            imageVector = if (viewModel.isAdminAuthenticated) Icons.Default.CheckCircle else Icons.Default.Lock,
                            contentDescription = "Admin Area",
                            tint = if (viewModel.isAdminAuthenticated) FucsiaElegante else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.drawBehind {
                    drawLine(
                        color = NudeElegant.copy(alpha = 0.3f),
                        start = androidx.compose.ui.geometry.Offset(0f, size.height),
                        end = androidx.compose.ui.geometry.Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            )
        },
        bottomBar = {
            // Mobile navigation bar at bottom
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                val items = listOf(
                    AppTab.INICIO to Triple(Icons.Default.Home, "Inicio", "nav_btn_inicio"),
                    AppTab.SERVICIOS to Triple(Icons.Default.List, "Servicios", "nav_btn_servicios"),
                    AppTab.AGENDA to Triple(Icons.Default.DateRange, "Agenda", "nav_btn_agenda"),
                    AppTab.PRODUCTOS to Triple(Icons.Default.ShoppingCart, "Productos", "nav_btn_productos"),
                    AppTab.CONTACTO to Triple(Icons.Default.Phone, "Contacto", "nav_btn_contacto")
                )

                items.forEach { (tab, details) ->
                    val (icon, title, testTag) = details
                    val isSelected = viewModel.activeTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.switchTab(tab) },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = title
                            )
                        },
                        label = { Text(title, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = FucsiaElegante,
                            indicatorColor = FucsiaElegante,
                            unselectedIconColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag(testTag)
                    )
                }
            }
        },
        floatingActionButton = {
            // Cart floating overlay
            if (viewModel.activeTab == AppTab.PRODUCTOS && viewModel.cart.isNotEmpty()) {
                val totalQty = viewModel.cart.values.sum()
                val totalCost = viewModel.cart.entries.sumOf { (id, qty) ->
                    val product = products.find { it.id == id }
                    (product?.price ?: 0.0) * qty
                }
                FloatingActionButton(
                    onClick = { showCartDialog = true },
                    containerColor = FucsiaElegante,
                    contentColor = Color.White,
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .testTag("floating_cart_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = totalQty.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = FucsiaElegante,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Mi Pedido (${formatCLP(totalCost)})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
                        )
                    )
                )
        ) {
            // Render view dynamically based on state
            AnimatedContent(
                targetState = viewModel.activeTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "TabSwitcher"
            ) { targetTab ->
                when (targetTab) {
                    AppTab.INICIO -> HomeScreen(viewModel, config, services)
                    AppTab.SERVICIOS -> ServicesScreen(viewModel, services, config)
                    AppTab.AGENDA -> AgendaScreen(viewModel, services, config)
                    AppTab.PRODUCTOS -> ProductsScreen(viewModel, products)
                    AppTab.CONTACTO -> ContactScreen(viewModel, config)
                    AppTab.ADMIN -> AdminScreen(viewModel, config, services, products, reservations, clients)
                }
            }
        }
    }

    // Passcode dialog for admin login
    if (showAdminAuthDialog) {
        var passwordInput by remember { mutableStateOf("") }
        var isError by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showAdminAuthDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(1.dp, NudeElegant.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                elevation = CardDefaults.cardElevation(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(RoseSuave),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Admin lock",
                            tint = FucsiaElegante,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = "Acceso Administrativo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Ingresa la contraseña de Dharynails Studios para administrar servicios, reservas y cartera de clientas.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            isError = false
                        },
                        label = { Text("Contraseña") },
                        isError = isError,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FucsiaElegante,
                            focusedLabelColor = FucsiaElegante
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input")
                    )

                    if (isError) {
                        Text(
                            text = "Contraseña inválida. Intenta con 'dhary123' o 'admin'",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAdminAuthDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancelar")
                        }
                        Button(
                            onClick = {
                                if (viewModel.loginAdmin(passwordInput)) {
                                    showAdminAuthDialog = false
                                    viewModel.switchTab(AppTab.ADMIN)
                                } else {
                                    isError = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FucsiaElegante),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("admin_login_submit")
                        ) {
                            Text("Ingresar")
                        }
                    }
                }
            }
        }
    }

    // Shopping Cart full overlay sheets
    if (showCartDialog) {
        var orderName by remember { mutableStateOf("") }
        var pickupMethod by remember { mutableStateOf("Retiro en Local") }
        val cartItems = products.filter { viewModel.cart.containsKey(it.id) }
        val totalCost = cartItems.sumOf { it.price * (viewModel.cart[it.id] ?: 0) }

        Dialog(onDismissRequest = { showCartDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 24.dp, horizontal = 16.dp)
                    .border(1.dp, NudeElegant.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                elevation = CardDefaults.cardElevation(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mi Carrito",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = FucsiaElegante
                        )
                        IconButton(onClick = { showCartDialog = false }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Close", tint = MaterialTheme.colorScheme.error)
                        }
                    }

                    Divider(color = NudeElegant.copy(alpha = 0.3f))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (cartItems.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Tu carrito está vacío", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        } else {
                            items(cartItems) { prod ->
                                val qty = viewModel.cart[prod.id] ?: 0
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(prod.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(formatCLP(prod.price), color = FucsiaElegante, style = MaterialTheme.typography.bodySmall)
                                            Text("Suma: ${formatCLP(prod.price * qty)}", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), style = MaterialTheme.typography.labelSmall)
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            IconButton(
                                                onClick = { viewModel.removeOneFromCart(prod) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Substract", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                            }
                                            Text(qty.toString(), fontWeight = FontWeight.Bold)
                                            IconButton(
                                                onClick = { viewModel.addToCart(prod) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = FucsiaElegante, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (cartItems.isNotEmpty()) {
                        Divider(color = NudeElegant.copy(alpha = 0.3f))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Opciones del Pedido",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedTextField(
                                value = orderName,
                                onValueChange = { orderName = it },
                                label = { Text("Tu Nombre completo") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = pickupMethod == "Retiro en Local",
                                        onClick = { pickupMethod = "Retiro en Local" }
                                    )
                                    Text("Retiro", style = MaterialTheme.typography.bodySmall)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = pickupMethod == "Despacho a coordinar",
                                        onClick = { pickupMethod = "Despacho a coordinar" }
                                    )
                                    Text("Despacho", style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Total:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                                Text(formatCLP(totalCost), fontWeight = FontWeight.Bold, color = FucsiaElegante, style = MaterialTheme.typography.titleLarge)
                            }

                            Button(
                                onClick = {
                                    val summaryBuilder = StringBuilder()
                                    cartItems.forEach {
                                        val q = viewModel.cart[it.id] ?: 0
                                        summaryBuilder.append("- ").append(it.name).append(" x").append(q).append(" (").append(formatCLP(it.price * q)).append(")\n")
                                    }
                                    val waUrl = generateWhatsAppCartLink(
                                        number = config.whatsappNumber,
                                        cartSummary = summaryBuilder.toString(),
                                        total = totalCost,
                                        name = orderName.ifBlank { "Clienta Satisfecha" },
                                        pickupOpt = pickupMethod
                                    )
                                    openUrl(context, waUrl)
                                    viewModel.clearCart()
                                    showCartDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = FucsiaElegante),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("submit_cart_whatsapp")
                            ) {
                                Icon(imageVector = Icons.Default.Phone, contentDescription = "WhatsApp", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Consultar Pedido por WhatsApp", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 1. HOME SCREEN / INICIO WITH CONFIDENCE CARDS & INTEGRATED NAIL INTERACTIVE DESIGNER
@Composable
fun HomeScreen(viewModel: MainViewModel, config: BusinessConfig, services: List<ServiceEntity>) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Hero Card Header with soft brand styling
        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = BlancoPerla),
            border = BorderStroke(1.dp, NudeElegant),
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(RoseSuave, BlancoPerla)
                        )
                    )
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Confidence header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Overlapping preview avatars
                    Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                        listOf(
                            Color(0xFFFFB7C5),
                            Color(0xFFE5C1B4),
                            Color(0xFFD4AF37)
                        ).forEach { avatarColor ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(avatarColor)
                                    .border(2.dp, Color.White, CircleShape)
                            )
                        }
                    }

                    // Rating details on the right
                    Column(horizontalAlignment = Alignment.End) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "4.9",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = NegroContraste,
                                fontFamily = FontFamily.Serif
                            )
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Star",
                                tint = DoradoSuave,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "★ Google (29)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "+17.4K SEGUIDORES",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                color = FucsiaElegante,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                }

                // Title
                Text(
                    text = buildAnnotatedString {
                        append("Eleva tu estilo con ")
                        withStyle(style = SpanStyle(
                            color = FucsiaElegante,
                            fontStyle = FontStyle.Italic,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )) {
                            append("uñas premium")
                        }
                    },
                    style = MaterialTheme.typography.headlineMedium.copy(
                        lineHeight = 32.sp
                    ),
                    color = NegroContraste
                )

                // Subtitle / Description text
                Text(
                    text = "Especialistas en Manicure Rusa, Polygel y Cursos Certificados en el corazón de Talca.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                )

                // Quick action CTAs
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Button(
                        onClick = { viewModel.switchTab(AppTab.AGENDA) },
                        colors = ButtonDefaults.buttonColors(containerColor = FucsiaElegante),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("hero_agenda_now")
                    ) {
                        Text("Agendar cita ahora", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.switchTab(AppTab.SERVICIOS) },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, NudeElegant),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = FucsiaElegante),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("hero_to_services")
                        ) {
                            Text("Ver Precios", fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = {
                                val url = "https://wa.me/${config.whatsappNumber.replace("+", "").replace(" ", "")}"
                                openUrl(context, url)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("hero_chat_whatsapp")
                        ) {
                            Icon(imageVector = Icons.Default.Phone, contentDescription = "WA", modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Chatear", fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }
                }
            }
        }

        // Trust Social Badges Carousel
        Text(
            text = "Estudio Profesional Garantizado",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Bold,
                color = NegroContraste
            )
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val stats = listOf(
                Pair("+17.4k Seguidores", "En Instagram con diseños espectaculares"),
                Pair("4.9 ★ Google", "Garantía de calidad en Talca"),
                Pair("Lunes a Sábado", "Horario corrido 10:00–19:00"),
                Pair("Cursos oficiales", "Capacitaciones profesionales con diploma")
            )
            items(stats) { item ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, NudeElegant.copy(alpha = 0.4f)),
                    modifier = Modifier.width(220.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.first,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = FucsiaElegante
                        )
                        Text(
                            text = item.second,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Social Button Direct CTA Click to IG
        Button(
            onClick = { openUrl(context, "https://www.instagram.com/${config.instagram}/") },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE1306C)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("instagram_badge_lnk")
        ) {
            Icon(imageVector = Icons.Default.Person, contentDescription = "Instagram", modifier = Modifier.size(16.dp), tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ver Instagram (${config.instagramFollowers} seguidores)", fontWeight = FontWeight.SemiBold)
        }

        // 5. EMBEDDED INTERACTIVE NAILS DESIGNER (PAINT ANIMATION)
        Text(
            text = "¡Prueba tu Esmaltado en Vivo! ✨",
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Bold,
                color = NegroContraste
            )
        )

        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = BlancoPerla),
            border = BorderStroke(1.dp, NudeElegant),
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Toca un color para probarlo de forma interactiva en las uñas, y agenda al instante tu diseño favorito.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = NegroContraste.copy(alpha = 0.7f)
                )

                // The Hand Fingernails representation widget
                val activeDesignColor by animateColorAsState(
                    targetValue = viewModel.selectedNailColor.color,
                    animationSpec = tween(350),
                    label = "NailPaintEffect"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFF0F2)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    // Draw Hand with fingernails row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp, start = 20.dp, end = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Draw 5 nails
                        for (i in 1..5) {
                            val nailHeight = when(i) {
                                1 -> 68.dp // Pulgar (different alignment scale helper)
                                2 -> 76.dp // Índice
                                3 -> 82.dp // Medio
                                4 -> 78.dp // Anular
                                else -> 64.dp // Meñique
                            }
                            val nailWidth = if (i == 1) 22.dp else 16.dp

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .width(nailWidth)
                                        .height(nailHeight)
                                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                        .background(activeDesignColor)
                                        .border(0.5.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                ) {
                                    // Custom french tip overlay
                                    if (viewModel.selectedNailColor.isFrench) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .background(Color.White)
                                                .align(Alignment.TopCenter)
                                        )
                                    }
                                    // Custom Glitter Overlay
                                    if (viewModel.selectedNailColor.isGlitter) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val rStableObj = java.util.Random(i.toLong() * 100)
                                            for (k in 0 until 8) {
                                                val xPos = rStableObj.nextFloat() * size.width
                                                val yPos = rStableObj.nextFloat() * size.height * 0.7f
                                                drawCircle(
                                                    color = Color(0xFFFFD700).copy(alpha = 0.9f),
                                                    radius = 2f + rStableObj.nextFloat() * 2f,
                                                    center = androidx.compose.ui.geometry.Offset(xPos, yPos)
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(14.dp)
                                        .height(18.dp)
                                        .background(Color(0xFFF1D8CF), RoundedCornerShape(2.dp))
                                )
                            }
                        }
                    }
                }

                // Selected Color Description
                Text(
                    text = "Elegiste: ${viewModel.selectedNailColor.name}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = FucsiaElegante
                )

                Text(
                    text = viewModel.selectedNailColor.description,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = NegroContraste.copy(alpha = 0.8f),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                // Selectable Bottles Row
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    viewModel.nailColorOptions.forEach { opt ->
                        val isPicked = viewModel.selectedNailColor.id == opt.id
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(opt.color)
                                .border(
                                    width = if (isPicked) 3.dp else 1.dp,
                                    color = if (isPicked) FucsiaElegante else Color.LightGray,
                                    shape = CircleShape
                                )
                                .clickable { viewModel.selectNailColor(opt) }
                                .testTag("polish_color_${opt.id}")
                        ) {
                            if (opt.isFrench) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .background(Color.White)
                                        .align(Alignment.TopCenter)
                                )
                            }
                            if (opt.isGlitter) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "glit",
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(16.dp).align(Alignment.Center)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = { viewModel.applyDesignToBooking() },
                    colors = ButtonDefaults.buttonColors(containerColor = FucsiaElegante),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apply_nail_design_btn")
                ) {
                    Text("Agendar este diseño", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// 2. SERVICES & LISTING SCREEN
@Composable
fun ServicesScreen(viewModel: MainViewModel, services: List<ServiceEntity>, config: BusinessConfig) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Servicios y Precios",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium,
                    color = NegroContraste
                )
            )
            Text(
                text = "Toca cualquier servicio para reservar por calendario o consultar por WhatsApp.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(services) { service ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = service.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = "Duración",
                                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${service.durationMinutes} min estimados",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                    )
                                }
                            }
                            Text(
                                text = "Desde ${formatCLP(service.price)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = FucsiaElegante
                            )
                        }

                        Text(
                            text = service.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            lineHeight = 18.sp
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.selectedServiceForBooking = service
                                    viewModel.switchTab(AppTab.AGENDA)
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, FucsiaElegante),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reserve_serv_${service.id}")
                            ) {
                                Text("Reservar Hoy", color = FucsiaElegante, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    val queryText = "Hola Dharynails, quiero consultar por el servicio ${service.name} (desde ${formatCLP(service.price)})."
                                    val url = "https://wa.me/${config.whatsappNumber.replace("+", "").replace(" ", "")}?text=${URLEncoder.encode(queryText, "UTF-8")}"
                                    openUrl(context, url)
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wa_serv_${service.id}")
                            ) {
                                Icon(imageVector = Icons.Default.Phone, contentDescription = "WA", modifier = Modifier.size(14.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Preguntar", fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. BOOKING / CUSTOM CALENDAR ROW & SLOTS IN CLIENT FORM CONTAINER
@Composable
fun AgendaScreen(viewModel: MainViewModel, services: List<ServiceEntity>, config: BusinessConfig) {
    val context = LocalContext.current
    var isSubmitting by remember { mutableStateOf(false) }

    // Logic to select next 14 scrollable days from today (June 8, 2026 as benchmark)
    val dateList = remember {
        val list = mutableListOf<Pair<String, String>>()
        val sdfLabel = SimpleDateFormat("EEE\ndd", Locale("es", "CL"))
        val sdfValue = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        cal.set(2026, Calendar.JUNE, 8) // align benchmark offset context nicely

        for (i in 0 until 14) {
            list.add(Pair(sdfLabel.format(cal.time).replace(".", "").uppercase(), sdfValue.format(cal.time)))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }

    // Slots array config
    val morningSlots = listOf("10:00", "11:00", "12:00")
    val afternoonSlots = listOf("14:00", "15:00", "16:00", "17:00", "18:00")

    var isDropdownExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Agendar Servicio",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium,
                    color = NegroContraste
                )
            )
            Text(
                text = "Completa tu cita y te enviaremos directo a coordinar por WhatsApp.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        // Selection 1: Service Selection
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. Selecciona el Servicio", fontWeight = FontWeight.Bold)

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { isDropdownExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("service_dropdown_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = viewModel.selectedServiceForBooking?.name ?: "Elegir Servicio...",
                                color = if (viewModel.selectedServiceForBooking != null) FucsiaElegante else Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(imageVector = Icons.Default.List, contentDescription = "Svc")
                        }
                    }

                    DropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        services.forEach { s ->
                            DropdownMenuItem(
                                text = { Text("${s.name} - ${formatCLP(s.price)}") },
                                onClick = {
                                    viewModel.selectedServiceForBooking = s
                                    isDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Selection 2: Calendar 14 days slot row
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("2. Selecciona la Fecha", fontWeight = FontWeight.Bold)

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(dateList) { (label, value) ->
                        val isSelected = viewModel.selectedDateForBooking == value
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) FucsiaElegante else RoseSuave.copy(alpha = 0.4f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .width(64.dp)
                                .clickable { viewModel.selectedDateForBooking = value }
                                .testTag("date_chip_$value")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else FucsiaElegante,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // Selection 3: Hour Slots Chips
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("3. Elige la Hora", fontWeight = FontWeight.Bold)

                // Morning header
                Text("Mañana", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                ) {
                    morningSlots.forEach { slot ->
                        val isPicked = viewModel.selectedTimeForBooking == slot
                        FilterChip(
                            selected = isPicked,
                            onClick = { viewModel.selectedTimeForBooking = slot },
                            label = { Text(slot) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FucsiaElegante,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("time_chip_$slot")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Afternoon header
                Text("Tarde", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                ) {
                    afternoonSlots.forEach { slot ->
                        val isPicked = viewModel.selectedTimeForBooking == slot
                        FilterChip(
                            selected = isPicked,
                            onClick = { viewModel.selectedTimeForBooking = slot },
                            label = { Text(slot) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FucsiaElegante,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("time_chip_$slot")
                        )
                    }
                }
            }
        }

        // Selection 4: Booking Client Form details
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("4. Datos Personales", fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = viewModel.bookingName,
                    onValueChange = { viewModel.bookingName = it },
                    label = { Text("Nombre Completo") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_name_input")
                )

                OutlinedTextField(
                    value = viewModel.bookingPhone,
                    onValueChange = { viewModel.bookingPhone = it },
                    label = { Text("Teléfono de Contacto") },
                    placeholder = { Text("569XXXXXXXX") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_phone_input")
                )

                OutlinedTextField(
                    value = viewModel.bookingComment,
                    onValueChange = { viewModel.bookingComment = it },
                    label = { Text("Nota o Comentario (Opcional)") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_comment_input")
                )

                // Error validation states
                val isFormValid = viewModel.selectedServiceForBooking != null &&
                        viewModel.selectedDateForBooking.isNotBlank() &&
                        viewModel.selectedTimeForBooking.isNotBlank() &&
                        viewModel.bookingName.isNotBlank() &&
                        viewModel.bookingPhone.isNotBlank()

                Button(
                    enabled = isFormValid,
                    onClick = {
                        val service = viewModel.selectedServiceForBooking!!
                        val date = viewModel.selectedDateForBooking
                        val time = viewModel.selectedTimeForBooking
                        val name = viewModel.bookingName
                        val phone = viewModel.bookingPhone
                        val comment = viewModel.bookingComment

                        // Save Locally
                        viewModel.submitBooking(service, date, time, name, phone, comment)

                        // Launch WA Interface intent
                        val waLink = generateWhatsAppBookingLink(
                            number = config.whatsappNumber,
                            service = service.name,
                            date = date,
                            time = time,
                            name = name,
                            phone = phone,
                            comment = comment.ifBlank { "Sin comentario" }
                        )
                        openUrl(context, waLink)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FucsiaElegante,
                        disabledContainerColor = Color.LightGray
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_booking_whatsapp")
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Confirm", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enviar Reserva por WhatsApp", fontWeight = FontWeight.Bold)
                }

                if (!isFormValid) {
                    Text(
                        text = "Por favor selecciona un servicio, fecha, bloque horario y completa tu nombre y contacto para habilitar la reserva.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

// 4. PRODUCTS & SHOPPING CART VIEW
@Composable
fun ProductsScreen(viewModel: MainViewModel, products: List<ProductEntity>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Productos de Cuidado",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium,
                    color = NegroContraste
                )
            )
            Text(
                text = "Añade articulos a tu carrito para enviarlos por WhatsApp sin compromisos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(products) { prod ->
                val qtyInCart = viewModel.cart[prod.id] ?: 0

                Card(
                    modifier = Modifier.fillMaxWidth().testTag("product_card_${prod.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, NudeElegant.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Stock Indicator Tag
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RoseSuave)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("Stock: ${prod.stock}", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = FucsiaElegante)
                            }

                            if (qtyInCart > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(FucsiaElegante),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(qtyInCart.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Text(
                            text = prod.name,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleSmall
                        )

                        Text(
                            text = prod.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.height(32.dp)
                        )

                        Text(
                            text = formatCLP(prod.price),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = FucsiaElegante
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (qtyInCart > 0) {
                                OutlinedButton(
                                    onClick = { viewModel.removeOneFromCart(prod) },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, Color.LightGray),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.weight(1f).height(36.dp)
                                ) {
                                    Text("-", fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = { viewModel.addToCart(prod) },
                                colors = ButtonDefaults.buttonColors(containerColor = FucsiaElegante),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.weight(1.5f).height(36.dp).testTag("add_product_${prod.id}")
                            ) {
                                Text(if (qtyInCart > 0) "+ Añadir" else "Comprar", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 5. CONTACT, MAPS AND COURSES SECTION
@Composable
fun ContactScreen(viewModel: MainViewModel, config: BusinessConfig) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Cursos & Talleres",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium,
                    color = NegroContraste
                )
            )
            Text(
                text = "Certifícate y aprende técnicas hermosas en nuestro estudio.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        // Cursos Cards list
        val courses = listOf(
            Triple("Curso Manicure Permanente", "Domina la técnica estrella de esmaltado, preparación química y mantenimiento.", "https://wa.me/"),
            Triple("Curso Polygel Avanzado", "Aprende esculpido elegante de uñas Polygel con tips o moldes clásicos.", "https://wa.me/"),
            Triple("Curso Técnica Híbrida", "Logra un balance perfecto reuniendo kapping gel, nail art y torno ruso.", "https://wa.me/")
        )

        courses.forEach { (name, txt, _) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = FucsiaElegante)
                    Text(txt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                    Button(
                        onClick = {
                            val url = generateWhatsAppCourseLink(config.whatsappNumber, name)
                            openUrl(context, url)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Phone, contentDescription = "WA", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Consultar por WhatsApp", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Ubicación & Contacto",
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium,
                color = NegroContraste
            )
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BlancoPerla),
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(imageVector = Icons.Default.Place, contentDescription = "Address", tint = FucsiaElegante)
                    Column {
                        Text("Ubicación", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text(config.address, style = MaterialTheme.typography.bodySmall)
                        Text(config.location, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(imageVector = Icons.Default.DateRange, contentDescription = "Hrs", tint = FucsiaElegante)
                    Column {
                        Text("Horarios", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text(config.workingHours, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Maps deep link (Talca, 16 nte 3813 coordinates)
                Button(
                    onClick = {
                        val geoUrl = "geo:0,0?q=16+Nte.+3813,+Talca,+Maule"
                        openUrl(context, geoUrl)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FucsiaElegante),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("how_to_get_btn")
                ) {
                    Icon(imageVector = Icons.Default.Place, contentDescription = "Maps")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cómo Llegar (Google Maps)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 6. ADMIN SCREEN & FULL CRUD WORKFLOWS
@Composable
fun AdminScreen(
    viewModel: MainViewModel,
    config: BusinessConfig,
    services: List<ServiceEntity>,
    products: List<ProductEntity>,
    reservations: List<ReservationEntity>,
    clients: List<ClientEntity>
) {
    val context = LocalContext.current
    var adminActiveTab by remember { mutableStateOf(0) } // 0: Config, 1: Servicios, 2: Productos, 3: Reservas, 4: Clientas

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Admin header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Panel de Control",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium,
                        color = NegroContraste
                    )
                )
                Text(
                    text = "Acceso seguro Dharynails Studios",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            IconButton(onClick = { viewModel.logoutAdmin(); viewModel.switchTab(AppTab.INICIO) }) {
                Icon(imageVector = Icons.Default.Info, contentDescription = "Log out", tint = Color.Gray)
            }
        }

        // Subtabs for Admin
        ScrollableTabRow(
            selectedTabIndex = adminActiveTab,
            containerColor = Color.Transparent,
            edgePadding = 0.dp
        ) {
            val tabsLabel = listOf("Config", "Servicios", "Productos", "Reservas", "Clientas")
            tabsLabel.forEachIndexed { i, label ->
                Tab(
                    selected = adminActiveTab == i,
                    onClick = { adminActiveTab = i },
                    text = { Text(label, fontWeight = FontWeight.SemiBold, fontSize = 12.sp) },
                    selectedContentColor = FucsiaElegante,
                    unselectedContentColor = Color.Gray
                )
            }
        }

        Row {
            Box(modifier = Modifier.fillMaxSize()) {
                when (adminActiveTab) {
                    0 -> AdminConfigView(viewModel, config)
                    1 -> AdminServicesView(viewModel, services)
                    2 -> AdminProductsView(viewModel, products)
                    3 -> AdminReservationsView(viewModel, reservations)
                    4 -> AdminClientsView(viewModel, clients)
                }
            }
        }
    }
}

@Composable
fun AdminConfigView(viewModel: MainViewModel, config: BusinessConfig) {
    var name by remember { mutableStateOf(config.name) }
    var ig by remember { mutableStateOf(config.instagram) }
    var igFollowers by remember { mutableStateOf(config.instagramFollowers) }
    var waNumber by remember { mutableStateOf(config.whatsappNumber) }
    var addr by remember { mutableStateOf(config.address) }
    var loc by remember { mutableStateOf(config.location) }
    var hours by remember { mutableStateOf(config.workingHours) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre Negocio") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = ig, onValueChange = { ig = it }, label = { Text("Instagram handle") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = igFollowers, onValueChange = { igFollowers = it }, label = { Text("Seguidores Instagram") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = waNumber, onValueChange = { waNumber = it }, label = { Text("WhatsApp (Contacto)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = addr, onValueChange = { addr = it }, label = { Text("Dirección Física") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = loc, onValueChange = { loc = it }, label = { Text("Ubicación Reducida") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Horarios Laborales") }, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                viewModel.saveConfig(
                    BusinessConfig(
                        id = 1,
                        name = name,
                        instagram = ig,
                        instagramFollowers = igFollowers,
                        whatsappNumber = waNumber,
                        address = addr,
                        location = loc,
                        workingHours = hours
                    )
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = FucsiaElegante),
            modifier = Modifier.fillMaxWidth().testTag("save_admin_config")
        ) {
            Text("Guardar Cambios", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AdminServicesView(viewModel: MainViewModel, services: List<ServiceEntity>) {
    var nameInput by remember { mutableStateOf("") }
    var priceInput by remember { mutableStateOf("") }
    var durationInput by remember { mutableStateOf("") }
    var descInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Fast Insert Service Card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Nuevo Servicio", fontWeight = FontWeight.Bold, color = FucsiaElegante)
                OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("Nombre Servicio") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = priceInput, onValueChange = { priceInput = it }, label = { Text("Precio (CLP)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = durationInput, onValueChange = { durationInput = it }, label = { Text("Duración (min)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = descInput, onValueChange = { descInput = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())

                Button(
                    onClick = {
                        val pr = priceInput.toDoubleOrNull() ?: 0.0
                        val dur = durationInput.toIntOrNull() ?: 60
                        if (nameInput.isNotBlank()) {
                            viewModel.createService(nameInput, pr, dur, descInput)
                            nameInput = ""
                            priceInput = ""
                            durationInput = ""
                            descInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FucsiaElegante),
                    modifier = Modifier.align(Alignment.End).testTag("save_new_service_btn")
                ) {
                    Text("Añadir")
                }
            }
        }

        // Services Listing with Delete option
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(services) { svc ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(svc.name, fontWeight = FontWeight.Bold)
                            Text("${formatCLP(svc.price)} · ${svc.durationMinutes} min", color = FucsiaElegante)
                        }
                        IconButton(onClick = { viewModel.deleteService(svc.id) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Del", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminProductsView(viewModel: MainViewModel, products: List<ProductEntity>) {
    var nameInput by remember { mutableStateOf("") }
    var priceInput by remember { mutableStateOf("") }
    var stockInput by remember { mutableStateOf("") }
    var descInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Nuevo Producto", fontWeight = FontWeight.Bold, color = FucsiaElegante)
                OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("Nombre Producto") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = priceInput, onValueChange = { priceInput = it }, label = { Text("Precio (CLP)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = stockInput, onValueChange = { stockInput = it }, label = { Text("Stock inicial") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = descInput, onValueChange = { descInput = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())

                Button(
                    onClick = {
                        val pr = priceInput.toDoubleOrNull() ?: 0.0
                        val stk = stockInput.toIntOrNull() ?: 10
                        if (nameInput.isNotBlank()) {
                            viewModel.createProduct(nameInput, pr, descInput, stk)
                            nameInput = ""
                            priceInput = ""
                            stockInput = ""
                            descInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FucsiaElegante),
                    modifier = Modifier.align(Alignment.End).testTag("save_new_product_btn")
                ) {
                    Text("Añadir")
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(products) { prod ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(prod.name, fontWeight = FontWeight.Bold)
                            Text("${formatCLP(prod.price)} · Stock: ${prod.stock}", color = FucsiaElegante)
                        }
                        IconButton(onClick = { viewModel.deleteProduct(prod.id) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Del", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminReservationsView(viewModel: MainViewModel, reservations: List<ReservationEntity>) {
    val context = LocalContext.current
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (reservations.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("No hay reservas ingresadas", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            items(reservations) { res ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(res.clientName, fontWeight = FontWeight.Bold)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when(res.status) {
                                            "confirmada" -> Color(0xFFE8F5E9)
                                            "atendida" -> Color(0xFFE3F2FD)
                                            "cancelada" -> Color(0xFFFFEBEE)
                                            else -> RoseSuave
                                        }
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .clickable {
                                        // Cycle statuses easily
                                        val nextStatus = when(res.status) {
                                            "nueva" -> "confirmada"
                                            "confirmada" -> "atendida"
                                            "atendida" -> "cancelada"
                                            else -> "nueva"
                                        }
                                        viewModel.updateReservationStatus(res.id, nextStatus)
                                    }
                            ) {
                                Text(
                                    text = res.status.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when(res.status) {
                                        "confirmada" -> Color(0xFF2E7D32)
                                        "atendida" -> Color(0xFF1565C0)
                                        "cancelada" -> Color(0xFFC62828)
                                        else -> FucsiaElegante
                                    }
                                )
                            }
                        }

                        Text("Servicio: ${res.serviceName}", fontWeight = FontWeight.SemiBold, color = FucsiaElegante)
                        Text("Fecha: ${res.date}  |  Hora: ${res.time}")
                        Text("Contácto: ${res.clientPhone}")
                        if (res.comment.isNotBlank()) {
                            Text("Nota: '${res.comment}'", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                        }

                        Divider(color = Color.LightGray.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(
                                onClick = {
                                    // WhatsApp direct contact
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${res.clientPhone.replace("+", "").replace(" ", "")}"))
                                    context.startActivity(intent)
                                }
                            ) {
                                Text("Chatear clienta")
                            }
                            IconButton(onClick = { viewModel.deleteReservation(res.id) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Del", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminClientsView(viewModel: MainViewModel, clients: List<ClientEntity>) {
    val context = LocalContext.current

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (clients.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("No hay clientes en la cartera aún", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            items(clients) { client ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(client.name, fontWeight = FontWeight.Bold)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RoseSuave)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(client.status.uppercase(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = FucsiaElegante)
                            }
                        }

                        Text("Teléfono: ${client.phone}")
                        Text("Último servicio: ${client.lastService} (${client.lastDate})")
                        Text("Mantenimiento Sugerido: ${client.nextSuggestedDate}", color = FucsiaElegante, fontWeight = FontWeight.SemiBold)

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                // WhatsApp follow-up campaign
                                val followMsg = "Hola ${client.name}, ya puedes agendar tu próximo mantenimiento para tus hermosas uñas. Tenemos cupos esta semana en Dharynails Studios."
                                val cleanPh = client.phone.replace("+", "").replace(" ", "")
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$cleanPh?text=${URLEncoder.encode(followMsg, "UTF-8")}"))
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("send_follow_up_wa_${client.phone}")
                        ) {
                            Icon(imageVector = Icons.Default.Phone, contentDescription = "WA", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Enviar recordatorio WhatsApp", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
