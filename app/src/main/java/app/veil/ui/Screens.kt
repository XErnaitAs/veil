package app.veil.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import app.veil.core.Prefs
import app.veil.core.Profile
import app.veil.core.Profiles
import app.veil.core.VeilEngine
import app.veil.core.WallpaperPresets
import app.veil.widgets.BatteryWidget
import app.veil.widgets.ClockWidget
import app.veil.widgets.ShortcutsWidget

@Composable
fun VeilApp() {
    val ctx = LocalContext.current
    var enabled by remember { mutableStateOf(Prefs.isEnabled(ctx)) }
    var profile by remember { mutableStateOf(Prefs.lastProfile(ctx)) }
    var canWrite by remember { mutableStateOf(Settings.System.canWrite(ctx)) }
    var tab by remember { mutableIntStateOf(0) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        enabled = Prefs.isEnabled(ctx)
        profile = Prefs.lastProfile(ctx)
        canWrite = Settings.System.canWrite(ctx)
    }

    fun guard(block: () -> Unit) {
        if (enabled) block()
        else Toast.makeText(ctx, "Veil est en pause : réactive-le d'abord", Toast.LENGTH_SHORT).show()
    }

    VeilBackground {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Text(
                "Veil",
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 4.sp,
            )
            Box(Modifier.weight(1f)) {
                when (tab) {
                    0 -> HomeScreen(
                        enabled = enabled,
                        onToggle = { v ->
                            enabled = v
                            VeilEngine.setEnabled(ctx, v)
                        },
                        profile = profile,
                        canWrite = canWrite,
                        onProfile = { p ->
                            guard {
                                profile = p.id
                                VeilEngine.applyProfile(ctx, p)
                            }
                        },
                        onGrant = {
                            ctx.startActivity(
                                Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${ctx.packageName}"))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        },
                    )

                    1 -> WidgetsScreen(ctx)

                    else -> WallpapersScreen(
                        onPreset = { p -> guard { VeilEngine.applyPreset(ctx, p) } },
                        onPhoto = { uri -> guard { VeilEngine.applyPhoto(ctx, uri) } },
                    )
                }
            }
            BottomBar(tab) { tab = it }
        }
    }
}

// ---------------------------------------------------------------- Accueil

@Composable
private fun HomeScreen(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    profile: String?,
    canWrite: Boolean,
    onProfile: (Profile) -> Unit,
    onGrant: () -> Unit,
) {
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Glass(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (enabled) "Actif" else "En pause",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Light,
                    )
                    Text(
                        if (enabled) "Tes personnalisations sont appliquées."
                        else "Tout est revenu à l'état d'origine.",
                        color = TextDim,
                        fontSize = 14.sp,
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Accent,
                        uncheckedThumbColor = Color(0xFF9AA3B2),
                        uncheckedTrackColor = Color(0x22FFFFFF),
                        uncheckedBorderColor = Color(0x33FFFFFF),
                    ),
                )
            }
        }

        if (!canWrite) {
            Glass(Modifier.fillMaxWidth()) {
                Text("Autorisation requise", color = Color.White, fontSize = 17.sp)
                Text(
                    "Pour régler la luminosité et la mise en veille, Android demande une autorisation spéciale.",
                    color = TextDim,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                )
                GlassButton("Autoriser", onGrant, accent = true)
            }
        }

        SectionLabel("PROFILS")
        Profiles.all.forEach { p ->
            Glass(Modifier.fillMaxWidth(), onClick = { onProfile(p) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(p.name, color = Color.White, fontSize = 18.sp)
                        Text(p.summary(), color = TextDim, fontSize = 13.sp)
                    }
                    if (enabled && profile == p.id) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(Accent))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        color = TextDim,
        fontSize = 12.sp,
        letterSpacing = 2.sp,
        modifier = Modifier.padding(start = 6.dp, top = 6.dp),
    )
}

// ---------------------------------------------------------------- Widgets

private data class WidgetInfo(val name: String, val desc: String, val cls: Class<*>)

@Composable
private fun WidgetsScreen(ctx: Context) {
    val items = listOf(
        WidgetInfo("Batterie", "Niveau, état de charge et température.", BatteryWidget::class.java),
        WidgetInfo("Horloge", "Heure et date épurées, sans aucune consommation.", ClockWidget::class.java),
        WidgetInfo("Raccourcis", "Wi-Fi, son, écran et Bluetooth en un tap.", ShortcutsWidget::class.java),
    )
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionLabel("WIDGETS DISPONIBLES")
        items.forEach { w ->
            Glass(Modifier.fillMaxWidth()) {
                Text(w.name, color = Color.White, fontSize = 18.sp)
                Text(
                    w.desc,
                    color = TextDim,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp),
                )
                GlassButton("Ajouter à l'écran d'accueil", onClick = {
                    val mgr = AppWidgetManager.getInstance(ctx)
                    if (mgr.isRequestPinAppWidgetSupported) {
                        mgr.requestPinAppWidget(ComponentName(ctx, w.cls), null, null)
                    } else {
                        Toast.makeText(
                            ctx,
                            "Appui long sur l'écran d'accueil → Widgets → Veil",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

// ---------------------------------------------------------------- Fonds d'écran

@Composable
private fun WallpapersScreen(
    onPreset: (WallpaperPresets.Preset) -> Unit,
    onPhoto: (Uri) -> Unit,
) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPhoto(uri)
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(WallpaperPresets.all) { p ->
            val img = remember(p.id) { WallpaperPresets.render(p, 240, 520).asImageBitmap() }
            Glass(Modifier.fillMaxWidth(), corner = 24.dp, padding = 8.dp, onClick = { onPreset(p) }) {
                Image(
                    bitmap = img,
                    contentDescription = p.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.5f)
                        .clip(RoundedCornerShape(18.dp)),
                )
                Text(
                    p.name,
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 6.dp, top = 8.dp, bottom = 2.dp),
                )
            }
        }
        item {
            Glass(
                Modifier.fillMaxWidth().aspectRatio(0.5f),
                corner = 24.dp,
                onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            ) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("+  Ma photo", color = Color.White, fontSize = 15.sp)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Barre du bas

@Composable
private fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    Glass(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 10.dp),
        corner = 30.dp,
        padding = 6.dp,
    ) {
        Row {
            TabItem("Accueil", selected == 0) { onSelect(0) }
            TabItem("Widgets", selected == 1) { onSelect(1) }
            TabItem("Fonds", selected == 2) { onSelect(2) }
        }
    }
}

@Composable
private fun RowScope.TabItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(24.dp))
            .background(if (selected) Color(0x26FFFFFF) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (selected) Color.White else TextDim, fontSize = 14.sp)
    }
}
