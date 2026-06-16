package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import com.example.ui.theme.*

// ----------------------------------------------------
// DATA MODELS
// ----------------------------------------------------

data class ServiceItem(
    val title: String,
    val category: String,
    val description: String,
    val icon: ImageVector,
    val bulletPoints: List<String>
)

data class WhyChooseUsItem(
    val title: String,
    val description: String,
    val icon: ImageVector
)

data class ProcessStep(
    val index: String,
    val title: String,
    val explanation: String,
    val icon: ImageVector
)

data class PortfolioProj(
    val title: String,
    val category: String, // "Web", "Branding", "Social", "Video"
    val client: String,
    val description: String,
    val tags: List<String>,
    val metrics: String
)

data class TestimonialItem(
    val name: String,
    val company: String,
    val review: String,
    val rating: Int,
    val initials: String,
    val avatarColor: Color
)

// ----------------------------------------------------
// DASHBOARD COMPOSABLE
// ----------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EleviqDashboard() {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    // Dialog state for Get Started / Consultation Form
    var showConsultationDialog by remember { mutableStateOf(false) }
    var selectedConsultationService by remember { mutableStateOf("General Inquiry") }
    
    // Dialog state for Service Details Popup
    var activeDetailedService by remember { mutableStateOf<ServiceItem?>(null) }
    
    // Portfolio tab selector
    var activePortfolioTab by remember { mutableStateOf("All") }

    // Bottom navigation tab selection state matching Immersive UI
    var activeNavTab by remember { mutableStateOf("Home") }

    // Toast/Snackbar alerts triggered locally
    var toastMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(3500)
            toastMessage = null
        }
    }

    // Interactive UI elements & Animations
    val particleAnimState = rememberInfiniteTransition(label = "particles")
    val particleOffset by particleAnimState.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particlesOffset"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = EleviqDarkBg,
        topBar = {
            // High-fidelity Floating Header with Immersive UI styling and interactive glass elements
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                EleviqDarkBg.copy(alpha = 0.95f),
                                EleviqDarkBg.copy(alpha = 0.40f),
                                Color.Transparent
                            )
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Logo Section with Gradient
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(EleviqVibrantPurple, EleviqGold)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "E",
                                color = EleviqDeepPurple,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                        }
                        Text(
                            text = "ELEVIQ DIGITAL",
                            style = TextStyle(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                letterSpacing = (-0.5).sp,
                                shadow = Shadow(color = EleviqGold.copy(alpha = 0.5f), blurRadius = 8f)
                            )
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Contact CTA on header
                        Button(
                            onClick = {
                                selectedConsultationService = "Header Fast Track"
                                showConsultationDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EleviqGold,
                                contentColor = EleviqDeepPurple
                            ),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("header_consultation_button")
                        ) {
                            Text(
                                "Consult Free",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Immersive UI glass circular burger icon button
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.05f))
                                .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape)
                                .clickable {
                                    toastMessage = "Eleviq Premium Menu option selection activated!"
                                    selectedConsultationService = "Menu Selection"
                                    showConsultationDialog = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = EleviqDeepPurple,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val navItems = listOf(
                        Triple("Home", Icons.Default.Home, 0),
                        Triple("Services", Icons.Default.Settings, 1400),
                        Triple("Work", Icons.Default.PhotoLibrary, 3300),
                        Triple("Connect", Icons.Default.Email, 10000) // This will scroll to end
                    )
                    navItems.forEach { (name, icon, scrollPos) ->
                        val isActive = activeNavTab == name
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    activeNavTab = name
                                    scope.launch {
                                        val targetPos = if (name == "Connect") scrollState.maxValue else scrollPos
                                        scrollState.animateScrollTo(targetPos)
                                    }
                                    toastMessage = "Navigated to $name"
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isActive) EleviqVibrantPurple.copy(alpha = 0.2f) else Color.Transparent)
                                    .padding(vertical = 4.dp, horizontal = 18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = name,
                                    tint = if (isActive) EleviqVibrantPurple else Color.White.copy(alpha = 0.5f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = name,
                                style = TextStyle(
                                    color = if (isActive) EleviqVibrantPurple else Color.White.copy(alpha = 0.5f),
                                    fontSize = 10.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val url = "https://wa.me/918590348905?text=Hello%20Eleviq%20Digital,%20I'd%20like%20to%20book%20a%20consultation"
                    uriHandler.openUri(url)
                },
                containerColor = Color(0xFF25D366),
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 12.dp, end = 8.dp)
                    .testTag("whatsapp_fab")
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_whatsapp),
                    contentDescription = "WhatsApp Chat",
                    modifier = Modifier.size(28.dp),
                    tint = Color.White
                )
            }
        }
    ) { innerPadding ->

        // Dynamic Glowing Backdrop particles
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    // Futuristic glowing vector ellipses
                    val brush1 = Brush.radialGradient(
                        colors = listOf(EleviqVibrantPurple.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(size.width * 0.2f, size.height * 0.15f),
                        radius = size.width * 0.7f
                    )
                    val brush2 = Brush.radialGradient(
                        colors = listOf(EleviqGold.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.8f, size.height * 0.7f),
                        radius = size.width * 0.6f
                    )
                    drawRect(brush1)
                    drawRect(brush2)

                    // Draw abstract cyber mesh particles dynamically
                    val particleCount = 12
                    for (i in 0 until particleCount) {
                        val angle = (particleOffset + i * (360f / particleCount)) * (Math.PI / 180).toFloat()
                        val radiusFactor = 0.25f + 0.15f * sin(angle)
                        val x = size.width / 2 + size.width * radiusFactor * cos(angle)
                        val y = size.height / 3 + size.width * radiusFactor * sin(angle * 1.5f)
                        drawCircle(
                            color = if (i % 2 == 0) EleviqVibrantPurple.copy(alpha = 0.25f) else EleviqGold.copy(alpha = 0.2f),
                            radius = 6f + 3f * sin(angle * 2.5f),
                            center = Offset(x, y)
                        )
                        // Connecting node matrix grids
                        if (i > 0) {
                            val prevAngle = (particleOffset + (i - 1) * (360f / particleCount)) * (Math.PI / 180).toFloat()
                            val prevRadiusFactor = 0.25f + 0.15f * sin(prevAngle)
                            val prevX = size.width / 2 + size.width * prevRadiusFactor * cos(prevAngle)
                            val prevY = size.height / 3 + size.width * prevRadiusFactor * sin(prevAngle * 1.5f)
                            drawLine(
                                color = EleviqVibrantPurple.copy(alpha = 0.06f),
                                start = Offset(x, y),
                                end = Offset(prevX, prevY),
                                strokeWidth = 1.5f
                            )
                        }
                    }
                }
        )

        // Main Feed
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = innerPadding.calculateTopPadding(), bottom = innerPadding.calculateBottomPadding())
        ) {
            // ----------------------------------------------------
            // HERO SECTION
            // ----------------------------------------------------
            HeroSection(
                onGetStarted = {
                    scope.launch {
                        scrollState.animateScrollTo(scrollState.maxValue) // Animates down to contact form page
                    }
                    toastMessage = "Navigated to booking form!"
                },
                onBookConsultation = {
                    selectedConsultationService = "Free Discovery Consultation"
                    showConsultationDialog = true
                }
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Quick Jumper Section Anchors Ribbon
            AnchorJumperRibbon(
                onAboutJump = { scope.launch { scrollState.animateScrollTo(750) } },
                onServicesJump = { scope.launch { scrollState.animateScrollTo(1400) } },
                onPortfolioJump = { scope.launch { scrollState.animateScrollTo(3300) } },
                onFaqJump = { scope.launch { scrollState.animateScrollTo(4600) } },
                onContactJump = { scope.launch { scrollState.animateScrollTo(scrollState.maxValue) } }
            )

            Spacer(modifier = Modifier.height(48.dp))

            // ----------------------------------------------------
            // ABOUT US SECTION
            // ----------------------------------------------------
            AboutSection()

            Spacer(modifier = Modifier.height(56.dp))

            // ----------------------------------------------------
            // OUR SERVICES SECTION
            // ----------------------------------------------------
            ServicesSection(
                onServiceClick = { service ->
                    activeDetailedService = service
                }
            )

            Spacer(modifier = Modifier.height(56.dp))

            // ----------------------------------------------------
            // WHY CHOOSE US
            // ----------------------------------------------------
            WhyChooseUsSection()

            Spacer(modifier = Modifier.height(56.dp))

            // ----------------------------------------------------
            // PROCESS SECTION (TIMELINE)
            // ----------------------------------------------------
            ProcessSection()

            Spacer(modifier = Modifier.height(56.dp))

            // ----------------------------------------------------
            // PORTFOLIO SECTION
            // ----------------------------------------------------
            PortfolioSection(
                activeTab = activePortfolioTab,
                onTabSelect = { activePortfolioTab = it },
                onProjClick = { projName ->
                    toastMessage = "Project details requested: $projName"
                }
            )

            Spacer(modifier = Modifier.height(56.dp))

            // ----------------------------------------------------
            // TESTIMONIALS SECTION
            // ----------------------------------------------------
            TestimonialsSection()

            Spacer(modifier = Modifier.height(56.dp))

            // ----------------------------------------------------
            // FAQ SECTION
            // ----------------------------------------------------
            FAQSection()

            Spacer(modifier = Modifier.height(56.dp))

            // ----------------------------------------------------
            // CONTACT US SECTION
            // ----------------------------------------------------
            ContactSection(
                onFormSubmitted = { name, email, query ->
                    toastMessage = "Thank you, $name! Our digital strategist will reach you at $email."
                },
                onWhatsAppClick = {
                    val url = "https://wa.me/918590348905?text=Hello%20Eleviq%20Digital,%20I'd%20like%20to%20book%20a%20consultation"
                    uriHandler.openUri(url)
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ----------------------------------------------------
            // FOOTER SCREEN
            // ----------------------------------------------------
            FooterSection(
                onSocialClick = { platform ->
                    toastMessage = "Connecting with Eleviq $platform channel..."
                }
            )
        }
    }

    // Floating Interactive Toast / Action Alert overlays
    toastMessage?.let { msg ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(bottom = 70.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = EleviqVibrantPurple,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = EleviqGold
                    )
                    Text(text = msg, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    // Modal Sheet / Dialog for free consultation
    if (showConsultationDialog) {
        AlertDialog(
            onDismissRequest = { showConsultationDialog = false },
            containerColor = EleviqSurface,
            title = {
                Text(
                    "Accelerate Brand Growth",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            },
            text = {
                EleviqConsultationForm(
                    initialService = selectedConsultationService,
                    onSuccess = { name, type ->
                        showConsultationDialog = false
                        toastMessage = "Consultation successfully booked for $name ($type)!"
                    },
                    onCancel = { showConsultationDialog = false }
                )
            },
            confirmButton = {},
            dismissButton = {}
        )
    }

    // Detailed service cards popup info drawer
    activeDetailedService?.let { service ->
        AlertDialog(
            onDismissRequest = { activeDetailedService = null },
            containerColor = EleviqSurface,
            icon = {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(EleviqVibrantPurple.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = service.icon,
                        contentDescription = null,
                        tint = EleviqGold,
                        modifier = Modifier.size(32.dp)
                    )
                }
            },
            title = {
                Text(
                    text = service.title,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Category: ${service.category}",
                        color = EleviqGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = service.description,
                        color = EleviqTextSecondary,
                        fontSize = 14.sp
                    )
                    Divider(color = Color.White.copy(alpha = 0.1f))
                    Text(
                        text = "CORE CAPABILITIES:",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    service.bulletPoints.forEach { pt ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(EleviqGold)
                            )
                            Text(text = pt, color = Color.White, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        activeDetailedService = null
                        selectedConsultationService = service.title
                        showConsultationDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EleviqVibrantPurple)
                ) {
                    Text("Book Consultation for this Service")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeDetailedService = null }) {
                    Text("Close", color = EleviqGold)
                }
            }
        )
    }
}

// ----------------------------------------------------
// HERO SECTION COMPOSABLE
// ----------------------------------------------------

@Composable
fun HeroSection(
    onGetStarted: () -> Unit,
    onBookConsultation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(top = 100.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Tagline chip from "Immersive UI" Theme
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(30.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(EleviqGold)
            )
            Text(
                "INNOVATION IN MOTION",
                style = TextStyle(
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Large Headline with custom gradients
        Text(
            text = "Elevate Your",
            style = TextStyle(
                color = Color.White,
                fontSize = 46.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-2).sp,
                textAlign = TextAlign.Center,
                lineHeight = 50.sp
            )
        )
        Text(
            text = "Digital Brand",
            style = TextStyle(
                brush = Brush.linearGradient(
                    colors = listOf(EleviqVibrantPurple, EleviqGold, Color.White)
                ),
                fontSize = 46.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-2).sp,
                textAlign = TextAlign.Center,
                lineHeight = 50.sp
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Description text matching Immersive UI theme copy
        Text(
            text = "Transforming visions into high-impact digital experiences through creative excellence and strategic growth.",
            style = TextStyle(
                color = EleviqTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            ),
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(30.dp))

        // Floating Glass Card (Stats) from "Immersive UI" Theme
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                .padding(vertical = 16.dp, horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "100+",
                    style = TextStyle(
                        color = EleviqGold,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "PROJECTS",
                    style = TextStyle(
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(30.dp)
                    .background(Color.White.copy(alpha = 0.1f))
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "50+",
                    style = TextStyle(
                        color = EleviqVibrantPurple,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "CLIENTS",
                    style = TextStyle(
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(30.dp)
                    .background(Color.White.copy(alpha = 0.1f))
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "24/7",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "SUPPORT",
                    style = TextStyle(
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Hero CTA Buttons matching Immersive UI design theme
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onGetStarted,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EleviqVibrantPurple,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("get_started_btn"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Get Started Now",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }

            Button(
                onClick = onBookConsultation,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.05f),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("book_consultation_btn")
            ) {
                Text(
                    "Book Consultation",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Abstract visual drawing
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.radialGradient(listOf(EleviqVibrantPurple.copy(alpha = 0.24f), Color.Transparent)))
                .border(0.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path()
                path.moveTo(0f, size.height * 0.7f)
                path.cubicTo(
                    size.width * 0.25f, size.height * 0.2f,
                    size.width * 0.5f, size.height * 0.9f,
                    size.width * 0.75f, size.height * 0.4f
                )
                path.lineTo(size.width, size.height * 0.6f)
                
                // Draw tech grid waves
                drawPath(
                    path = path,
                    color = EleviqVibrantPurple,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                
                val path2 = Path()
                path2.moveTo(0f, size.height * 0.8f)
                path2.quadraticTo(
                    size.width * 0.4f, size.height * 0.1f,
                    size.width, size.height * 0.3f
                )
                drawPath(
                    path = path2,
                    color = EleviqGold,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )

                // Abstract glowing hardware nodes
                drawCircle(color = EleviqGold, radius = 8f, center = Offset(size.width * 0.4f, size.height * 0.45f))
                drawCircle(color = EleviqVibrantPurple, radius = 10f, center = Offset(size.width * 0.75f, size.height * 0.4f))
            }
            Text(
                "⚡ ELEVIQ SYSTEM ARCHITECTURE V.2.6",
                color = EleviqTextSecondary.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ----------------------------------------------------
// ANCHOR LINK JUMPER RIBBON
// ----------------------------------------------------

@Composable
fun AnchorJumperRibbon(
    onAboutJump: () -> Unit,
    onServicesJump: () -> Unit,
    onPortfolioJump: () -> Unit,
    onFaqJump: () -> Unit,
    onContactJump: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = EleviqSurface.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .border(0.5.dp, EleviqVibrantPurple.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "EXPLORE SECTIONS",
                color = EleviqGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AssistChip(
                    onClick = onAboutJump,
                    label = { Text("About", color = Color.White) },
                    leadingIcon = { Icon(Icons.Default.Info, null, modifier = Modifier.size(14.dp), tint = EleviqGold) }
                )
                AssistChip(
                    onClick = onServicesJump,
                    label = { Text("Services", color = Color.White) },
                    leadingIcon = { Icon(Icons.Default.Settings, null, modifier = Modifier.size(14.dp), tint = EleviqGold) }
                )
                AssistChip(
                    onClick = onPortfolioJump,
                    label = { Text("Portfolio", color = Color.White) },
                    leadingIcon = { Icon(Icons.Default.PhotoLibrary, null, modifier = Modifier.size(14.dp), tint = EleviqGold) }
                )
                AssistChip(
                    onClick = onFaqJump,
                    label = { Text("FAQ", color = Color.White) },
                    leadingIcon = { Icon(Icons.Default.QuestionAnswer, null, modifier = Modifier.size(14.dp), tint = EleviqGold) }
                )
                AssistChip(
                    onClick = onContactJump,
                    label = { Text("Book Audit", color = Color.White) },
                    leadingIcon = { Icon(Icons.Default.Email, null, modifier = Modifier.size(14.dp), tint = EleviqGold) }
                )
            }
        }
    }
}

// ----------------------------------------------------
// ABOUT SECTION COMPOSABLE
// ----------------------------------------------------

@Composable
fun AboutSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        // Section Header
        Text(
            text = "Who We Are",
            style = TextStyle(
                color = EleviqGold,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Divider(color = EleviqVibrantPurple, thickness = 2.dp, modifier = Modifier.width(60.dp))
        Spacer(modifier = Modifier.height(18.dp))

        // Main Description
        Text(
            text = "Eleviq Digital is a full-service digital agency helping businesses, startups, educational institutions, and entrepreneurs grow through innovative marketing strategies, creative branding, website development, content creation, and digital transformation solutions. Our mission is to turn ideas into impactful digital experiences that generate real business growth.",
            color = EleviqTextSecondary,
            fontSize = 14.sp,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Statistics Cards layout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatsCard(metric = "100+", label = "Projects Completed", modifier = Modifier.weight(1f))
            StatsCard(metric = "50+", label = "Happy Clients", modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatsCard(metric = "5+ Yrs", label = "Experience", modifier = Modifier.weight(1f))
            StatsCard(metric = "24/7", label = "Technical Support", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Professional team custom canvas decoration illustration
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(EleviqSurface)
                .border(1.dp, EleviqGold.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Background vector patterns
                drawCircle(
                    color = EleviqVibrantPurple.copy(alpha = 0.2f),
                    radius = 90f,
                    center = Offset(size.width * 0.15f, size.height * 0.5f)
                )
                drawCircle(
                    color = EleviqGold.copy(alpha = 0.08f),
                    radius = 120f,
                    center = Offset(size.width * 0.85f, size.height * 0.4f)
                )

                // Team members coordinates as graphic assets
                val heads = listOf(
                    Offset(size.width * 0.35f, size.height * 0.5f),
                    Offset(size.width * 0.5f, size.height * 0.4f),
                    Offset(size.width * 0.65f, size.height * 0.55f)
                )
                
                heads.forEachIndexed { i, offset ->
                    drawCircle(
                        color = if (i == 1) EleviqGold else EleviqVibrantPurpleName,
                        radius = 22f,
                        center = offset
                    )
                    // Draw shoulders
                    val shoulders = Path()
                    shoulders.moveTo(offset.x - 35f, offset.y + 70f)
                    shoulders.lineTo(offset.x + 35f, offset.y + 70f)
                    shoulders.lineTo(offset.x + 20f, offset.y + 25f)
                    shoulders.lineTo(offset.x - 20f, offset.y + 25f)
                    shoulders.close()
                    drawPath(
                        path = shoulders,
                        color = (if (i == 1) EleviqGold else EleviqVibrantPurple).copy(alpha = 0.7f)
                    )
                }

                // Strategy connections overlay
                drawLine(
                    color = EleviqGold.copy(alpha = 0.5f),
                    start = heads[0],
                    end = heads[1],
                    strokeWidth = 3f
                )
                drawLine(
                    color = EleviqGold.copy(alpha = 0.5f),
                    start = heads[1],
                    end = heads[2],
                    strokeWidth = 3f
                )
            }
            Text(
                "Collaborative Innovation & Synergy Matrix",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            )
        }
    }
}

val EleviqVibrantPurpleName = Color(0xFFFF334B)

@Composable
fun StatsCard(metric: String, label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x24FFFFFF)) // Translucent glassmorphism base
            .border(0.5.dp, Color(0x3BFFFFFF), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = metric,
                color = EleviqGold,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ----------------------------------------------------
// SERVICES SECTION COMPOSABLE
// ----------------------------------------------------

@Composable
fun ServicesSection(
    onServiceClick: (ServiceItem) -> Unit
) {
    val services = listOf(
        ServiceItem(
            title = "Digital Marketing",
            category = "Growth",
            description = "Harness performance marketing, high conversion campaign ads and precise lead targeting to rocket charge customer acquisition.",
            icon = Icons.Default.TrendingUp,
            bulletPoints = listOf("Social Media Marketing", "Google Ads Engine", "FB & Instagram Retargeting", "Lead Generation pipelines", "Performance Audits")
        ),
        ServiceItem(
            title = "Website Development",
            category = "Tech stack",
            description = "Futuristic, interactive, fast business portals and enterprise-ready, fully animated apps designed to convert visits to revenue.",
            icon = Icons.Default.Code,
            bulletPoints = listOf("Corporate Portals", "E-commerce Architectures", "High-conversion Landing Pages", "Native Jetpack Web Apps")
        ),
        ServiceItem(
            title = "Branding & Design",
            category = "Aesthetic",
            description = "Immerse customers in unified corporate identity, premium logos, design language, custom brand kits, and corporate styling packages.",
            icon = Icons.Default.Palette,
            bulletPoints = listOf("Logo & Icon Design", "Unified Brand Kits", "Corporate Pitch Decks", "Corporate Identity Design")
        ),
        ServiceItem(
            title = "Social Media Management",
            category = "Digital Presence",
            description = "Full strategic planning, dynamic reels creation, engaging content templates and proactive community management.",
            icon = Icons.Default.Campaign,
            bulletPoints = listOf("Dynamic Reels Planning", "Layout Calendars", "Post Graphics Design", "Active Community Scaling")
        ),
        ServiceItem(
            title = "Video Production",
            category = "Content",
            description = "Cinematic promo-videos, highly viral reels editing, premium motion graphics, and professional branding soundscape integrations.",
            icon = Icons.Default.Videocam,
            bulletPoints = listOf("Promotional Ads Production", "Short-Form Reels Syncing", "High-End Motion Graphics", "YouTube Channel Curation")
        ),
        ServiceItem(
            title = "SEO Optimization",
            category = "Visibility",
            description = "Advance to top ranks on organic Google Search results using fully loaded on-page, local Map integrations and technical performance SEO.",
            icon = Icons.Default.Search,
            bulletPoints = listOf("On-Page Index Optimization", "Technical Speed Tuning", "Local Search Map Conquest", "Strategic Copy Optimization")
        ),
        ServiceItem(
            title = "Content Creation",
            category = "Copywriting",
            description = "Convincing web copy, high-ranking SEO articles, blog generation and sales scripts designed for emotional capture.",
            icon = Icons.Default.Create,
            bulletPoints = listOf("Sales Copywriting", "Keyword SEO Articles", "Product Newsletters", "Strategic Blog Management")
        ),
        ServiceItem(
            title = "Educational Solutions",
            category = "E-Learning",
            description = "Tailored e-learning modules, LMS setups, modern course organization and innovative student acquisition models.",
            icon = Icons.Default.School,
            bulletPoints = listOf("Systematic LMS Integrations", "Interactive Course Architectures", "Educational Marketing Strategies", "Student Coordination Panels")
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "Our Services",
            style = TextStyle(
                color = EleviqGold,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Divider(color = EleviqVibrantPurple, thickness = 2.dp, modifier = Modifier.width(60.dp))
        Spacer(modifier = Modifier.height(20.dp))

        // Grid-like layout for Services on Mobile Feed
        services.forEach { service ->
            ServiceRowCard(service = service, onClick = { onServiceClick(service) })
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
fun ServiceRowCard(service: ServiceItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(1.dp, EleviqVibrantPurple.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .testTag("service_card_${service.title.replace(" ", "_")}"),
        colors = CardDefaults.cardColors(containerColor = EleviqSurface.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(EleviqVibrantPurple.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = service.icon,
                    contentDescription = service.title,
                    tint = EleviqGold,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = service.title,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF2E195E))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(service.category, color = EleviqGold, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = service.description,
                    color = EleviqTextSecondary,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Expand details",
                tint = EleviqGold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

// ----------------------------------------------------
// WHY CHOOSE US COMPOSABLE
// ----------------------------------------------------

@Composable
fun WhyChooseUsSection() {
    val features = listOf(
        "Result-Oriented Strategies",
        "Creative & Experienced Team",
        "Affordable Pricing Structure",
        "Fast & High Quality Delivery",
        "Transparent Realtime Communication",
        "Data-Driven Growth Plans",
        "Dedicated Multi-Level Support",
        "Highly Custom Tech Solutions"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "Why Businesses Choose Us",
            style = TextStyle(
                color = EleviqGold,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Divider(color = EleviqVibrantPurple, thickness = 2.dp, modifier = Modifier.width(60.dp))
        Spacer(modifier = Modifier.height(18.dp))

        // Styled Adaptive grid using flowing dual Columns
        for (i in features.indices step 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureTile(title = features[i], modifier = Modifier.weight(1f))
                if (i + 1 < features.size) {
                    FeatureTile(title = features[i + 1], modifier = Modifier.weight(1f))
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun FeatureTile(title: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(EleviqCardGlass)
            .border(0.5.dp, EleviqGold.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = EleviqGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ----------------------------------------------------
// PROCESS TIMELINE SECTION
// ----------------------------------------------------

@Composable
fun ProcessSection() {
    val steps = listOf(
        ProcessStep("1", "Discover", "Comprehensive business intelligence audit, target user interviews & market positioning analysis to craft detailed digital assets map.", Icons.Default.Lightbulb),
        ProcessStep("2", "Strategy", "Creating tactical roadmaps with detailed timeline metrics, conversion targets, budgets and precise media mix alignments.", Icons.Default.Map),
        ProcessStep("3", "Execute", "Developing fast, responsive digital assets, launching optimized ads & scaling campaign architectures.", Icons.Default.Build),
        ProcessStep("4", "Optimize", "Realtime analytics data feed analysis, keyword bids calibration & A/B conversion tests adjustments.", Icons.Default.Speed),
        ProcessStep("5", "Scale", "Expanding high performance channels, adding dynamic products, increasing market dominance and compounding brand traffic.", Icons.Default.RocketLaunch)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "Our Process",
            style = TextStyle(
                color = EleviqGold,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Divider(color = EleviqVibrantPurple, thickness = 2.dp, modifier = Modifier.width(60.dp))
        Spacer(modifier = Modifier.height(24.dp))

        // Vertical continuous Node Timeline
        steps.forEachIndexed { idx, step ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Dot and Line Column
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(42.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(EleviqVibrantPurple, EleviqGold)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = step.index,
                            color = EleviqDeepPurple,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                    if (idx < steps.size - 1) {
                        // Connecting timeline vertical ribbon
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(95.dp)
                                .background(EleviqVibrantPurple.copy(alpha = 0.5f))
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Detail Content Column
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = step.icon,
                            contentDescription = step.title,
                            tint = EleviqGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = step.title,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = step.explanation,
                        color = EleviqTextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// PORTFOLIO SECTION COMPOSABLE
// ----------------------------------------------------

@Composable
fun PortfolioSection(
    activeTab: String,
    onTabSelect: (String) -> Unit,
    onProjClick: (String) -> Unit
) {
    val projects = listOf(
        PortfolioProj("Zeta Crypt Fin Portal", "Web", "Zeta Global Inc.", "Cutting-edge Web Interface running high efficiency database modules.", listOf("Kotlin", "Jetpack Compose", "Tailwind", "REST API"), "🚀 +300% Site traffic growth"),
        PortfolioProj("Cosmic Wellness Kits", "Branding", "Cosmic Care", "Luxury package styling, customized logos sets, and complete vector visual assets.", listOf("Brand Identity", "Figma Design", "Procreate Style"), "💎 +120% Sales conversions"),
        PortfolioProj("Adrenaline Campaign AD", "Social", "FitPower Apparel", "Dynamic reels planning, active posts, campaign scaling tactics.", listOf("Ads Manager", "Facebook Pixel", "Social Media"), "🔥 5.2x ROI Performance"),
        PortfolioProj("Vertex Launch Promo", "Video", "Vertex Space Inc.", "Cinematic trailer featuring professional soundscapes and high-end motion graphics.", listOf("Motion Design", "Premiere", "Soundscape Design"), "👀 1.2M Organic views"),
        PortfolioProj("Apex Global Portal", "Web", "Apex Ltd.", "Modern e-commerce landing pages, technical performance optimization.", listOf("LMS Platforms", "Node.js", "MySQL Portal"), "📊 98 Google Speed Scale"),
        PortfolioProj("Vesper Rebrand Suite", "Branding", "Vesper Co.", "Corporate Pitch decks, styling frameworks, complete identity updates.", listOf("Vectors", "Illustrations", "Style Guide"), "📈 5.4M Brand Interactions")
    )

    val tabs = listOf("All", "Web", "Branding", "Social", "Video")
    val filteredProjects = if (activeTab == "All") projects else projects.filter { it.category == activeTab }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "Our Recent Projects",
            style = TextStyle(
                color = EleviqGold,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Divider(color = EleviqVibrantPurple, thickness = 2.dp, modifier = Modifier.width(60.dp))
        Spacer(modifier = Modifier.height(18.dp))

        // Horizontal Category Tab Bar Selector
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { tab ->
                val isSelected = tab == activeTab
                FilterChip(
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = if (isSelected) EleviqVibrantPurple else EleviqSurface.copy(alpha = 0.5f),
                        labelColor = if (isSelected) Color.White else EleviqTextSecondary,
                        selectedContainerColor = EleviqVibrantPurple,
                        selectedLabelColor = Color.White
                    ),
                    selected = isSelected,
                    onClick = { onTabSelect(tab) },
                    label = { Text(tab) },
                    modifier = Modifier.testTag("portfolio_tab_${tab.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Filtered projects cards feed
        filteredProjects.forEach { proj ->
            PortfolioCard(proj = proj, onClick = { onProjClick(proj.title) })
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PortfolioCard(proj: PortfolioProj, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(0.5.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            .testTag("portfolio_card_${proj.title.replace(" ", "_")}"),
        colors = CardDefaults.cardColors(containerColor = EleviqSurface.copy(alpha = 0.70f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Client and Category tag line
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Client: ${proj.client}",
                    color = EleviqGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(EleviqVibrantPurple.copy(alpha = 0.35f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = proj.category,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main Project Title
            Text(
                text = proj.title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Short Description
            Text(
                text = proj.description,
                color = EleviqTextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Flowing Tech Pills
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                proj.tags.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFFD700).copy(alpha = 0.08f))
                            .border(0.5.dp, Color(0xFFFFD700).copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(text = tag, color = EleviqGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Divider(color = Color.White.copy(alpha = 0.08f))

            Spacer(modifier = Modifier.height(8.dp))

            // Real ROI results
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = Color.Green,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = proj.metrics,
                    color = Color.Green,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

// ----------------------------------------------------
// TESTIMONIALS SLIDER SECTION COMPOSABLE
// ----------------------------------------------------

@Composable
fun TestimonialsSection() {
    val reviews = listOf(
        TestimonialItem("Marcus V.", "CEO, Zeta Global", "Eleviq transformed our SaaS. Sites speeds skyrocketed to 98 Google mobile score & our active demo signups increased by 400% inside 90 days. Absolute masters!", 5, "MV", Color(46, 25, 94)),
        TestimonialItem("Dr. Sophia R.", "Director, EduSphere", "Their course LMS structure is incredible. We managed 1200 student enrollments seamlessly, boosting digital branding and marketing by 180%! Strongly recommended.", 5, "SR", Color(123, 47, 247)),
        TestimonialItem("Arthur G.", "Growth Lead, FitPower", "FB campaigns produced ROI of 5.2x! Their design of interactive reels, sound and copy strategy captured lead targets flawlessly.", 5, "AG", Color(25, 68, 142)),
        TestimonialItem("Elena K.", "Founder, Cosmic Care", "We needed premium rebranding identity and luxurious packaging vector assets. Eleviq turned concepts into beautiful glass layouts. Highly skilled!", 5, "EK", Color(142, 25, 113)),
        TestimonialItem("Kevin D.", "CTO, Apex Logistics", "Excellent code standards, transparent roadmap communications and lightning fast execution deliverables. Absolute best agency around.", 5, "KD", Color(113, 142, 25)),
        TestimonialItem("Selena B.", "VP, Vesper Co.", "The video animation trailer they compiled gathered 1.2M impressions inside 2 weeks. Their motion graphics and story outline was completely futuristic.", 5, "SB", Color(25, 142, 110))
    )

    var currentSliderIndex by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "What Our Clients Say",
            style = TextStyle(
                color = EleviqGold,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Divider(color = EleviqVibrantPurple, thickness = 2.dp, modifier = Modifier.width(60.dp))
        Spacer(modifier = Modifier.height(20.dp))

        // Professional Testimonial Slider card
        val currentReview = reviews[currentSliderIndex]

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, EleviqGold.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                .testTag("testimonial_card"),
            colors = CardDefaults.cardColors(containerColor = EleviqSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Client Identity Meta
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(currentReview.avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentReview.initials,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                    }

                    Column {
                        Text(
                            text = currentReview.name,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = currentReview.company,
                            color = EleviqGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Trust Stars Row
                Row {
                    repeat(currentReview.rating) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star",
                            tint = EleviqGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Review content quotation marks style
                Text(
                    text = "\"${currentReview.review}\"",
                    style = TextStyle(
                        color = EleviqTextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 20.sp
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Slider Controls Page/Toggle Dots indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        reviews.forEachIndexed { index, _ ->
                            val active = index == currentSliderIndex
                            Box(
                                modifier = Modifier
                                    .size(if (active) 12.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(if (active) EleviqGold else Color.White.copy(alpha = 0.25f))
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconButton(
                            onClick = {
                                if (currentSliderIndex > 0) currentSliderIndex-- else currentSliderIndex = reviews.size - 1
                            },
                            modifier = Modifier.size(36.dp).testTag("testimonial_prev")
                        ) {
                            Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Prev", tint = Color.White)
                        }
                        IconButton(
                            onClick = {
                                if (currentSliderIndex < reviews.size - 1) currentSliderIndex++ else currentSliderIndex = 0
                            },
                            modifier = Modifier.size(36.dp).testTag("testimonial_next")
                        ) {
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// FAQ ACCORDION SECTION COMPOSABLE
// ----------------------------------------------------

@Composable
fun FAQSection() {
    val faqs = listOf(
        Pair("What services do you provide?", "We offer full-service agency packages covering digital marketing (performance/ads), website development (portals/e-comm), branding design, video synthesis/motion graphics, advanced local SEO, and comprehensive educational Course Platforms coordination."),
        Pair("How long does a project take?", "Depending on size: High fidelity landing pages and corporate styling kits take 1-2 weeks. Sophisticated database models and complete custom e-commerce applications typically run 4-6 weeks with weekly milestones deliverables."),
        Pair("Do you offer website maintenance?", "Yes, absolutely. We provide active cloud maintenance, periodic database backups, technical version updates, performance diagnostics audits, and unlimited priority structural content updates packages."),
        Pair("Can you manage social media accounts?", "Yes, indeed. We deploy dedicated content managers who outline monthly strategy calendars, design reels layouts, optimize hashtags keyword matrix, and respond actively to community growth."),
        Pair("Do you provide SEO services?", "Absolutely. Every site we ship goes through rigorous SEO speed tests and technical index configurations. We also launch local business map optimizations to guarantee peak visibility on organic Google search lists.")
    )

    var expandedStates = remember { mutableStateMapOf<Int, Boolean>() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "FAQ",
            style = TextStyle(
                color = EleviqGold,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Divider(color = EleviqVibrantPurple, thickness = 2.dp, modifier = Modifier.width(60.dp))
        Spacer(modifier = Modifier.height(18.dp))

        faqs.forEachIndexed { i, faq ->
            val expanded = expandedStates[i] ?: false
            Card(
                colors = CardDefaults.cardColors(containerColor = EleviqSurface.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .clickable { expandedStates[i] = !expanded }
                    .testTag("faq_accordion_$i")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = faq.first,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            tint = EleviqGold,
                            contentDescription = if (expanded) "Collapse" else "Expand"
                        )
                    }

                    AnimatedVisibility(
                        visible = expanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            Divider(color = Color.White.copy(alpha = 0.08f))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = faq.second,
                                color = EleviqTextSecondary,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

// ----------------------------------------------------
// CONTACT SECTION COMPOSABLE
// ----------------------------------------------------

@Composable
fun ContactSection(
    onFormSubmitted: (String, String, String) -> Unit,
    onWhatsAppClick: () -> Unit
) {
    // Lead input local states
    var clientName by remember { mutableStateOf("") }
    var clientEmail by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var clientQuery by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .testTag("contact_section")
    ) {
        Text(
            text = "Let's Build Something Extraordinary Together",
            style = TextStyle(
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 30.sp,
                shadow = Shadow(color = EleviqVibrantPurple, blurRadius = 8f)
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Ready to elevate your brand? Contact Eleviq Digital today and discover how our digital solutions can accelerate your business growth.",
            color = EleviqTextSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Glassmorphic Contact Lead Form Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, EleviqGold.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .testTag("contact_lead_form_card"),
            colors = CardDefaults.cardColors(containerColor = EleviqSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                if (isSubmitted) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color.Green,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                "LEAD SECURED SUCCESSFUL!",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Our corporate strategist is reviewing your roadmap request. Check your inbox ($clientEmail) for diagnostic audits brief.",
                                color = EleviqTextSecondary,
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    clientName = ""
                                    clientEmail = ""
                                    clientPhone = ""
                                    clientQuery = ""
                                    isSubmitted = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EleviqVibrantPurple)
                            ) {
                                Text("Submit New Request")
                            }
                        }
                    }
                } else {
                    Text(
                        "SUBMIT ROADMAP REQUEST",
                        color = EleviqGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = clientName,
                        onValueChange = { clientName = it },
                        label = { Text("Your Name *") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = EleviqGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedLabelColor = EleviqGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lead_name_field"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = clientEmail,
                        onValueChange = { clientEmail = it },
                        label = { Text("Email Address *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = EleviqGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedLabelColor = EleviqGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lead_email_field"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = clientPhone,
                        onValueChange = { clientPhone = it },
                        label = { Text("WhatsApp / Phone Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = EleviqGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedLabelColor = EleviqGold
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = clientQuery,
                        onValueChange = { clientQuery = it },
                        label = { Text("Brief Project details *") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = EleviqGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedLabelColor = EleviqGold
                        ),
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lead_message_field")
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            if (clientName.isNotBlank() && clientEmail.contains("@") && clientQuery.isNotBlank()) {
                                onFormSubmitted(clientName, clientEmail, clientQuery)
                                isSubmitted = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EleviqVibrantPurple,
                            disabledContainerColor = Color.White.copy(alpha = 0.08f)
                        ),
                        enabled = clientName.isNotBlank() && clientEmail.isNotBlank() && clientQuery.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("lead_submit_button")
                    ) {
                        Text("Secure Free Consultation", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Map Mockup & Contact Info Info Box
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.2f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = EleviqGold, modifier = Modifier.size(16.dp))
                    Text(text = "+91 85903 48905", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = EleviqGold, modifier = Modifier.size(16.dp))
                    Text(text = "grow@eleviqdigital.com", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Beautiful WhatsApp Active CTA Launcher
            Button(
                onClick = onWhatsAppClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366), contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("whatsapp_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(painter = painterResource(id = R.drawable.ic_whatsapp), contentDescription = "WhatsApp", modifier = Modifier.size(18.dp))
                    Text("WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Premium Google Maps stylized vector drawing representation
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(EleviqSurface)
                .border(0.5.dp, EleviqGold.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridStroke = Stroke(width = 1f)
                val spacing = 35f
                
                // Draw theme grid maps lines
                for (x in 0..(size.width / spacing).toInt()) {
                    drawLine(color = EleviqVibrantPurple.copy(alpha = 0.12f), start = Offset(x * spacing, 0f), end = Offset(x * spacing, size.height), strokeWidth = 1f)
                }
                for (y in 0..(size.height / spacing).toInt()) {
                    drawLine(color = EleviqVibrantPurple.copy(alpha = 0.12f), start = Offset(0f, y * spacing), end = Offset(size.width, y * spacing), strokeWidth = 1f)
                }

                // Draw Golden Map Route path
                val route = Path()
                route.moveTo(size.width * 0.1f, size.height * 0.8f)
                route.quadraticTo(size.width * 0.4f, size.height * 0.9f, size.width * 0.5f, size.height * 0.5f)
                route.cubicTo(size.width * 0.6f, size.height * 0.2f, size.width * 0.7f, size.height * 0.3f, size.width * 0.85f, size.height * 0.25f)
                drawPath(path = route, color = EleviqGold.copy(alpha = 0.4f), style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))

                // Golden Headquarters Glowing Pin Node
                drawCircle(color = EleviqGold, radius = 10f, center = Offset(size.width * 0.85f, size.height * 0.25f))
                drawCircle(color = EleviqVibrantPurple, radius = 5f, center = Offset(size.width * 0.85f, size.height * 0.25f))
                
                // Expanding map radar ripple circles
                drawCircle(color = EleviqGold.copy(alpha = 0.15f), radius = 35f, center = Offset(size.width * 0.85f, size.height * 0.25f), style = Stroke(width = 1.5.dp.toPx()))
            }
            Text(
                "🗺️ ELEVIQ GLOBAL headquarters | San Francisco Tech Bay CA",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(EleviqDeepPurple.copy(alpha = 0.8f))
                    .padding(vertical = 4.dp, horizontal = 12.dp)
                    .fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

// ----------------------------------------------------
// ELEVIQ CONSULTATION DIALOG FORM COMPOSABLE
// ----------------------------------------------------

@Composable
fun EleviqConsultationForm(
    initialService: String,
    onSuccess: (String, String) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var selectedService by remember { mutableStateOf(initialService) }
    val servicesList = listOf("General Inquiry", "Digital Marketing", "Website Development", "Branding & Design", "Social Media Management", "Video Production", "SEO Optimization", "Content Creation", "Educational Solutions")
    
    var showDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Our strategist will prepare a customized audit outline for your business.", color = EleviqTextSecondary, fontSize = 12.sp)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name *") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = EleviqGold,
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                focusedLabelColor = EleviqGold
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Business Email *") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = EleviqGold,
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                focusedLabelColor = EleviqGold
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Dropdown Sector for services Selection
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { showDropdown = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Focus: $selectedService", color = Color.White, fontSize = 13.sp)
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = EleviqGold)
                }
            }
            
            DropdownMenu(
                expanded = showDropdown,
                onDismissRequest = { showDropdown = false },
                modifier = Modifier.background(EleviqSurface)
            ) {
                servicesList.forEach { srv ->
                    DropdownMenuItem(
                        text = { Text(srv, color = Color.White) },
                        onClick = {
                            selectedService = srv
                            showDropdown = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TextButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel", color = EleviqGold)
            }

            Button(
                onClick = {
                    if (name.isNotBlank() && email.contains("@")) {
                        onSuccess(name, selectedService)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EleviqVibrantPurple),
                enabled = name.isNotBlank() && email.isNotBlank(),
                modifier = Modifier.weight(1.5f)
            ) {
                Text("Secure Audit")
            }
        }
    }
}

// ----------------------------------------------------
// FOOTER COMPOSABLE
// ----------------------------------------------------

@Composable
fun FooterSection(
    onSocialClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(EleviqDeepPurple)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(EleviqGold)
            )
            Text(
                "ELEVIQ DIGITAL",
                style = TextStyle(
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    letterSpacing = 1.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "© 2026 ELEVIQ DIGITAL. All Rights Reserved.",
            color = EleviqTextSecondary.copy(alpha = 0.5f),
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Social Media Link Buttons row
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onSocialClick("Facebook") }, modifier = Modifier.size(28.dp)) {
                Icon(imageVector = Icons.Default.Language, contentDescription = "Facebook", tint = EleviqGold)
            }
            IconButton(onClick = { onSocialClick("Instagram") }, modifier = Modifier.size(28.dp)) {
                Icon(imageVector = Icons.Default.Share, contentDescription = "Instagram", tint = EleviqGold)
            }
            IconButton(onClick = { onSocialClick("Twitter") }, modifier = Modifier.size(28.dp)) {
                Icon(imageVector = Icons.Default.Campaign, contentDescription = "Twitter", tint = EleviqGold)
            }
        }
    }
}
