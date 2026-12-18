package app.veil.core

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.quicksettings.TileService
import android.widget.Toast
import androidx.core.graphics.drawable.toBitmap
import app.veil.widgets.Widgets
import java.io.File
import java.util.concurrent.Executors
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Cerveau de l'app : interrupteur général, profils, fonds d'écran.
 * Principe : avant le premier changement, on mémorise l'état d'origine
 * (fond d'écran, luminosité, veille). "Désactiver" remet tout comme avant.
 */
object VeilEngine {

    private val io = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    // ---------- Interrupteur général ----------

    fun setEnabled(ctx: Context, enabled: Boolean) {
        val app = ctx.applicationContext
        Prefs.setEnabled(app, enabled)
        notifyChanged(app)
        io.execute {
            try {
                if (enabled) reapply(app) else restoreOriginal(app)
            } catch (e: Throwable) {
                toast(app, "Erreur : ${e.message}")
            }
        }
    }

    fun notifyChanged(app: Context) {
        Widgets.refreshAll(app)
        try {
            TileService.requestListeningState(app, ComponentName(app, VeilTileService::class.java))
        } catch (_: Throwable) {
        }
    }

    // ---------- Actions depuis l'UI ----------

    fun applyPreset(ctx: Context, preset: WallpaperPresets.Preset) =
        runIo(ctx, "Fond appliqué") { app ->
            val (w, h) = screenSize(app)
            setWallpaper(app, WallpaperPresets.render(preset, w, h))
        }

    fun applyPhoto(ctx: Context, uri: Uri) =
        runIo(ctx, "Fond appliqué") { app ->
            val (w, h) = screenSize(app)
            val src = ImageDecoder.createSource(app.contentResolver, uri)
            val bmp = ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val sample = max(1, min(info.size.width / w, info.size.height / h))
                decoder.setTargetSampleSize(sample)
            }
            setWallpaper(app, centerCrop(bmp, w, h))
        }

    fun applyProfile(ctx: Context, profile: Profile) =
        runIo(ctx, null) { app ->
            val settingsOk = applySettings(app, profile)
            val (w, h) = screenSize(app)
            setWallpaper(app, WallpaperPresets.render(WallpaperPresets.byId(profile.wallpaperId), w, h))
            Prefs.sp(app).edit().putString("last_profile", profile.id).apply()
            toast(
                app,
                if (settingsOk) "Profil ${profile.name} appliqué"
                else "Fond appliqué. Autorise les réglages pour la luminosité et la veille."
            )
        }

    // ---------- Réglages système ----------

    private fun applySettings(app: Context, p: Profile): Boolean {
        if (!Settings.System.canWrite(app)) return false
        snapshotSettingsIfNeeded(app)
        val r = app.contentResolver
        Settings.System.putInt(
            r, Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        )
        Settings.System.putInt(r, Settings.System.SCREEN_BRIGHTNESS, p.brightness * 255 / 100)
        Settings.System.putInt(r, Settings.System.SCREEN_OFF_TIMEOUT, p.timeoutMs)
        return true
    }

    private fun snapshotSettingsIfNeeded(app: Context) {
        val sp = Prefs.sp(app)
        if (sp.getBoolean("snap", false)) return
        val r = app.contentResolver
        sp.edit()
            .putInt("snap_b", Settings.System.getInt(r, Settings.System.SCREEN_BRIGHTNESS, 128))
            .putInt("snap_bm", Settings.System.getInt(r, Settings.System.SCREEN_BRIGHTNESS_MODE, 1))
            .putInt("snap_t", Settings.System.getInt(r, Settings.System.SCREEN_OFF_TIMEOUT, 60_000))
            .putBoolean("snap", true)
            .apply()
    }

    // ---------- Fond d'écran ----------

    private fun setWallpaper(app: Context, bmp: Bitmap) {
        snapshotWallpaperIfNeeded(app)
        WallpaperManager.getInstance(app).setBitmap(
            bmp, null, true,
            WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
        )
        File(app.filesDir, "current_wallpaper.png").outputStream().use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private fun snapshotWallpaperIfNeeded(app: Context) {
        val sp = Prefs.sp(app)
        if (sp.getBoolean("snap_wp", false)) return
        val f = File(app.filesDir, "original_wallpaper.png")
        f.delete()
        try {
            val d = WallpaperManager.getInstance(app).peekDrawable()
            if (d != null) {
                f.outputStream().use { d.toBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        } catch (_: Throwable) {
            f.delete()
        }
        sp.edit().putBoolean("snap_wp", true).apply()
    }

    // ---------- Restauration / réapplication ----------

    private fun restoreOriginal(app: Context) {
        val sp = Prefs.sp(app)

        if (sp.getBoolean("snap", false) && Settings.System.canWrite(app)) {
            val r = app.contentResolver
            Settings.System.putInt(r, Settings.System.SCREEN_BRIGHTNESS_MODE, sp.getInt("snap_bm", 1))
            Settings.System.putInt(r, Settings.System.SCREEN_BRIGHTNESS, sp.getInt("snap_b", 128))
            Settings.System.putInt(r, Settings.System.SCREEN_OFF_TIMEOUT, sp.getInt("snap_t", 60_000))
            sp.edit().putBoolean("snap", false).apply()
        }

        if (sp.getBoolean("snap_wp", false)) {
            val wm = WallpaperManager.getInstance(app)
            var restored = false
            val f = File(app.filesDir, "original_wallpaper.png")
            if (f.exists()) {
                BitmapFactory.decodeFile(f.path)?.let {
                    wm.setBitmap(it, null, true)
                    restored = true
                }
            }
            if (!restored) {
                // Fond d'origine inaccessible (fond animé, par ex.) : retour au fond par défaut.
                try {
                    wm.clear(WallpaperManager.FLAG_SYSTEM)
                    wm.clear(WallpaperManager.FLAG_LOCK)
                } catch (_: Throwable) {
                }
            }
            sp.edit().putBoolean("snap_wp", false).apply()
        }
    }

    private fun reapply(app: Context) {
        Profiles.byId(Prefs.lastProfile(app))?.let { applySettings(app, it) }
        val f = File(app.filesDir, "current_wallpaper.png")
        if (f.exists()) {
            BitmapFactory.decodeFile(f.path)?.let { setWallpaper(app, it) }
        }
    }

    // ---------- Utilitaires ----------

    private fun runIo(ctx: Context, okMsg: String?, block: (Context) -> Unit) {
        val app = ctx.applicationContext
        io.execute {
            try {
                block(app)
                if (okMsg != null) toast(app, okMsg)
            } catch (e: Throwable) {
                toast(app, "Erreur : ${e.message}")
            }
        }
    }

    private fun toast(app: Context, msg: String) {
        main.post { Toast.makeText(app, msg, Toast.LENGTH_SHORT).show() }
    }

    private fun screenSize(app: Context): Pair<Int, Int> {
        val m = app.resources.displayMetrics
        return min(m.widthPixels, m.heightPixels) to max(m.widthPixels, m.heightPixels)
    }

    private fun centerCrop(src: Bitmap, w: Int, h: Int): Bitmap {
        val scale = max(w.toFloat() / src.width, h.toFloat() / src.height)
        val sw = (src.width * scale).roundToInt().coerceAtLeast(w)
        val sh = (src.height * scale).roundToInt().coerceAtLeast(h)
        val scaled = Bitmap.createScaledBitmap(src, sw, sh, true)
        val x = ((sw - w) / 2).coerceAtLeast(0)
        val y = ((sh - h) / 2).coerceAtLeast(0)
        return Bitmap.createBitmap(scaled, x, y, min(w, sw), min(h, sh))
    }
}
