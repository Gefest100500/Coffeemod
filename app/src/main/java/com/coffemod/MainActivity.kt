package com.coffemod

import androidx.compose.ui.graphics.Color

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SyncAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coffemod.data.Repository
import com.coffemod.data.UpdateChecker
import com.coffemod.data.UpdatePrefs
import com.coffemod.ui.account.AccountingScreen
import com.coffemod.ui.groups.GroupsScreen
import com.coffemod.ui.reports.ReportsScreen
import com.coffemod.ui.products.ProductEditScreen
import com.coffemod.ui.products.ProductsScreen
import com.coffemod.ui.scanner.ScannerScreen
import com.coffemod.ui.theme.CoffeModTheme
import com.coffemod.ui.theme.GlassBackground
import com.coffemod.ui.theme.GlassCard
import com.coffemod.util.ApkInstall
import com.coffemod.util.UpdateNotify
import java.io.File
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = androidx.activity.SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
        )
        setContent {
            CoffeModTheme {
                GlassBackground {
                    CoffeModApp()
                }
            }
        }
    }
}

private data class Tab(val title: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("Сканер", Icons.Outlined.QrCodeScanner),
    Tab("Товары", Icons.Outlined.Inventory2),
    Tab("Учёт", Icons.Outlined.SyncAlt),
    Tab("Отчёты", Icons.Outlined.Assessment),
    Tab("Ещё", Icons.Outlined.MoreHoriz),
)

@Composable
fun CoffeModApp() {
    val context = LocalContext.current
    val repo = remember { Repository(context) }

    var tab by remember { mutableIntStateOf(0) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var editProductId by remember { mutableStateOf<Long?>(null) }
    var showGroups by remember { mutableStateOf(false) }
    var scannedCode by remember { mutableStateOf<String?>(null) }
    var scannerOpen by remember { mutableStateOf(false) }
    var accountingStart by remember { mutableStateOf<String?>(null) }

    val updatePrefs = remember { UpdatePrefs(context) }
    var autoUpdate by remember { mutableStateOf(updatePrefs.autoCheck) }
    val scope = rememberCoroutineScope()
    var availableUpdate by remember { mutableStateOf<UpdateChecker.Update?>(null) }
    var updateVisible by remember { mutableStateOf(false) }
    var updateBusy by remember { mutableStateOf(false) }
    var updateProgress by remember { mutableFloatStateOf(0f) }
    var updateError by remember { mutableStateOf<String?>(null) }
    var checkRequest by remember { mutableIntStateOf(0) }

    LaunchedEffect(checkRequest) {
        if (checkRequest == 0 && !autoUpdate) return@LaunchedEffect
        requestNotificationPermission(context)
        val found = withContext(Dispatchers.IO) {
            runCatching { UpdateChecker.check() }.getOrNull()
        } ?: return@LaunchedEffect
        availableUpdate = found
        updateVisible = true
        UpdateNotify.show(context, found.version)
    }

    BackHandler(enabled = tab != 0 || scannerOpen) {
        if (scannerOpen) {
            scannerOpen = false
        } else {
            tab = 0
            accountingStart = null
        }
    }

    Scaffold(containerColor = Color.Transparent) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (tab) {
                0 -> if (scannerOpen) {
                    ScannerScreen(
                        onCode = { code ->
                            val existing = repo.productByCode(code)
                            if (existing != null) {
                                editProductId = existing.id
                            } else {
                                scannedCode = code
                                editProductId = 0L
                            }
                            scannerOpen = false
                            tab = 1
                        },
                        onBack = { scannerOpen = false },
                    )
                } else {
                    HomeHub(
                        productCount = remember(refreshKey) { repo.products().size },
                        onOpen = { action ->
                            when (action) {
                                "scan" -> scannerOpen = true
                                "products" -> tab = 1
                                "inventory" -> {
                                    accountingStart = "inventory"
                                    tab = 2
                                }
                                "in" -> {
                                    accountingStart = "in"
                                    tab = 2
                                }
                                "out" -> {
                                    accountingStart = "out"
                                    tab = 2
                                }
                                "settings" -> tab = 4
                            }
                        },
                    )
                }
                1 -> {
                    val editing = editProductId
                    when {
                        editing != null -> ProductEditScreen(
                            repo = repo,
                            productId = editing,
                            initialCode = if (editing == 0L) scannedCode else null,
                            onDone = {
                                editProductId = null
                                scannedCode = null
                                refreshKey++
                            },
                        )
                        showGroups -> GroupsScreen(
                            repo = repo,
                            refreshKey = refreshKey,
                            onBack = { showGroups = false },
                            onChanged = { refreshKey++ },
                        )
                        else -> ProductsScreen(
                            repo = repo,
                            refreshKey = refreshKey,
                            onOpen = { editProductId = it },
                            onAdd = { editProductId = 0L },
                            onGroups = { showGroups = true },
                        )
                    }
                }
                else -> when (tab) {
                    2 -> AccountingScreen(
                        repo = repo,
                        refreshKey = refreshKey,
                        onChanged = { refreshKey++ },
                    )
                    3 -> ReportsScreen(repo = repo, refreshKey = refreshKey, onChanged = { refreshKey++ })
                    else -> MoreScreen(
                        autoUpdate = autoUpdate,
                        onAutoUpdate = {
                            autoUpdate = it
                            updatePrefs.autoCheck = it
                        },
                        onCheck = { checkRequest++ },
                    )
                }
            }
        }
    }

    availableUpdate?.let { update ->
        if (updateVisible) {
            AlertDialog(
                onDismissRequest = { if (!updateBusy) updateVisible = false },
                title = { Text("Доступен CoffeMod ${update.version}") },
                text = {
                    Column {
                        Text("Установлена ${BuildConfig.VERSION_NAME}. Скачать обновление?")
                        if (updateBusy) {
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { updateProgress },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("${(updateProgress * 100).toInt()}%", fontSize = 12.sp)
                        }
                        updateError?.let {
                            Spacer(Modifier.height(8.dp))
                            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !updateBusy,
                        onClick = {
                            updateError = null
                            updateBusy = true
                            updateProgress = 0f
                            scope.launch {
                                val file = File(context.cacheDir, "updates/CoffeMod-${update.version}.apk")
                                val result = runCatching {
                                    withContext(Dispatchers.IO) {
                                        UpdateChecker.download(update.url, file) { value ->
                                            updateProgress = value
                                        }
                                    }
                                    file
                                }
                                updateBusy = false
                                result.onSuccess { apk ->
                                    if (!ApkInstall.install(context, apk)) {
                                        updateError = "Разрешите установку из неизвестных источников и нажмите «Обновить» ещё раз"
                                    }
                                }.onFailure {
                                    updateError = it.message ?: "Не удалось скачать обновление"
                                }
                            }
                        },
                    ) { Text(if (updateBusy) "Скачивание…" else "Обновить") }
                },
                dismissButton = {
                    TextButton(enabled = !updateBusy, onClick = { updateVisible = false }) {
                        Text("Позже")
                    }
                },
            )
        }
    }
}

@Composable
private fun MoreScreen(
    autoUpdate: Boolean,
    onAutoUpdate: (Boolean) -> Unit,
    onCheck: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        Text("Ещё", fontSize = 26.sp, fontWeight = FontWeight.SemiBold)

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Автообновление", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Проверять новую версию на Яндекс.Диске при запуске",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = autoUpdate, onCheckedChange = onAutoUpdate)
            }
        }

        OutlinedButton(onClick = onCheck, modifier = Modifier.fillMaxWidth()) {
            Text("Проверить обновление")
        }

        Text(
            "CoffeMod ${BuildConfig.VERSION_NAME}",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun requestNotificationPermission(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val activity = context as? Activity ?: return
    val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
    ) == PackageManager.PERMISSION_GRANTED
    if (!granted) {
        ActivityCompat.requestPermissions(
            activity,
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            101,
        )
    }
}

@Composable
private fun HomeHub(productCount: Int, onOpen: (String) -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Snowfall(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(40.dp))

            Box {
                Text(
                    "CoffeMod",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                SantaHat(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-10).dp, y = (-46).dp)
                        .size(width = 64.dp, height = 54.dp)
                        .rotate(-8f),
                )
            }
            Text("Инвентаризация кофейни", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(22.dp))

            val cards = listOf(
                HubAction("Склад", "$productCount в базе", Icons.Outlined.Inventory2, "products"),
                HubAction("Инвентаризация", "пересчёт", Icons.Outlined.FactCheck, "inventory"),
                HubAction("Приход", "поставка", Icons.Outlined.AddCircleOutline, "in"),
                HubAction("Расход", "списание", Icons.Outlined.RemoveCircleOutline, "out"),
                HubAction("Сканер", "штрихкод", Icons.Outlined.QrCodeScanner, "scan"),
                HubAction("Настройки", "сервис", Icons.Outlined.Settings, "settings"),
            )

            for (row in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    for (col in 0 until 2) {
                        val item = cards[row * 2 + col]
                        HubSquare(
                            modifier = Modifier.weight(1f),
                            title = item.title,
                            subtitle = item.subtitle,
                            icon = item.icon,
                            onClick = { onOpen(item.action) },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.weight(1f))
            Text(
                "v0.8 · офлайн · без интернета",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SantaHat(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val red = androidx.compose.ui.graphics.Color(0xFFC5322E)
        val darkRed = androidx.compose.ui.graphics.Color(0xFF9E2B27)
        val white = androidx.compose.ui.graphics.Color(0xFFFBF6EE)
        val edge = androidx.compose.ui.graphics.Color(0xFFCDBCA8)

        // Широкий объёмный конус.
        val cone = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.18f, h * 0.78f)
            cubicTo(w * 0.16f, h * 0.52f, w * 0.30f, h * 0.30f, w * 0.58f, h * 0.10f)
            lineTo(w * 0.80f, h * 0.26f)
            cubicTo(w * 0.66f, h * 0.44f, w * 0.56f, h * 0.62f, w * 0.60f, h * 0.80f)
            close()
        }
        drawPath(cone, red)

        // Тень по правой кромке — объём.
        val shade = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.62f, h * 0.22f)
            cubicTo(w * 0.70f, h * 0.40f, w * 0.62f, h * 0.60f, w * 0.60f, h * 0.80f)
            lineTo(w * 0.80f, h * 0.26f)
            close()
        }
        drawPath(shade, darkRed)

        // Опушка — высокая и широкая.
        drawRoundRect(
            color = white,
            topLeft = Offset(w * 0.06f, h * 0.66f),
            size = Size(w * 0.70f, h * 0.26f),
            cornerRadius = CornerRadius(h * 0.13f),
        )
        drawRoundRect(
            color = edge,
            topLeft = Offset(w * 0.06f, h * 0.66f),
            size = Size(w * 0.70f, h * 0.26f),
            cornerRadius = CornerRadius(h * 0.13f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
        )

        // Крупный помпон.
        drawCircle(color = white, radius = h * 0.17f, center = Offset(w * 0.78f, h * 0.16f))
        drawCircle(
            color = edge,
            radius = h * 0.17f,
            center = Offset(w * 0.78f, h * 0.16f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
        )
    }
}
private data class SnowFlake(
    val x: Float,
    val speed: Float,
    val radius: Float,
    val drift: Float,
)
@Composable
private fun Snowfall(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "snow")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "snowTime",
    )
    val flakes = remember {
        List(70) {
            SnowFlake(
                x = Random.nextFloat(),
                speed = 0.5f + Random.nextFloat() * 0.9f,
                radius = 1.2f + Random.nextFloat() * 1.8f,
                drift = Random.nextFloat(),
            )
        }
    }

    Canvas(modifier = modifier) {
        flakes.forEach { flake ->
            val progress = ((time * flake.speed + flake.drift) % 1f + 1f) % 1f
            val y = progress * size.height
            val sway = sin(progress * 2f * PI.toFloat() + flake.drift * 10f) * 10.dp.toPx()
            val x = flake.x * size.width + sway
            drawCircle(
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.80f),
                radius = flake.radius.dp.toPx(),
                center = Offset(x, y),
            )
        }
    }
}
private data class HubAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val action: String,
)

@Composable
private fun HubSquare(
    modifier: Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val haptic = com.coffemod.util.rememberHapticTap()
    val blink by rememberInfiniteTransition(label = "lights").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000),
            repeatMode = RepeatMode.Restart,
        ),
        label = "blink",
    )

    Box(modifier = modifier.aspectRatio(1f)) {
        GlassCard(
            onClick = {
                haptic()
                onClick()
            },
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(14.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start,
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(2.dp))
                    Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .align(Alignment.TopCenter),
                ) {
                    val lights = listOf(
                        androidx.compose.ui.graphics.Color(0xFFC0392B),
                        androidx.compose.ui.graphics.Color(0xFFD4A017),
                        androidx.compose.ui.graphics.Color(0xFF3E7C4A),
                        androidx.compose.ui.graphics.Color(0xFFB87333),
                        androidx.compose.ui.graphics.Color(0xFFC0392B),
                    )
                    lights.forEachIndexed { index, color ->
                        val phase = (blink * 2f * PI.toFloat()) + index * 0.9f
                        val alpha = 0.45f + 0.55f * kotlin.math.abs(sin(phase))
                        drawCircle(
                            color = color.copy(alpha = alpha),
                            radius = 2.8.dp.toPx(),
                            center = Offset(size.width * (0.32f + index * 0.10f), 13.dp.toPx()),
                        )
                    }
                }
            }
        }

        // Снежная шапка на верхней окантовке: мягкий белый валик с комками.
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .offset(y = (-6).dp)
                .align(Alignment.TopCenter),
        ) {
            val inset = 12.dp.toPx()
            val snow = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.97f)
            drawRoundRect(
                color = snow,
                topLeft = Offset(inset, 0f),
                size = Size(size.width - inset * 2, 10.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx()),
            )
            for (index in 0..7) {
                drawCircle(
                    color = snow,
                    radius = (2.2f + (index % 3) * 0.7f).dp.toPx(),
                    center = Offset(
                        inset + (size.width - inset * 2) * (0.06f + index * 0.13f),
                        2.5.dp.toPx(),
                    ),
                )
            }
        }    }
}
@Composable
private fun BigActionCard(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.primary,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(36.dp))
            Spacer(Modifier.size(16.dp))
            Column {
                Text(title, color = MaterialTheme.colorScheme.onPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f), fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun SmallActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val haptic = com.coffemod.util.rememberHapticTap()
    GlassCard(
        onClick = {
            haptic()
            onClick()
        },
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(10.dp))
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("$title — в разработке", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
