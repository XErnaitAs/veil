package app.veil.core

data class Profile(
    val id: String,
    val name: String,
    val brightness: Int,   // en %
    val timeoutMs: Int,    // délai de mise en veille
    val wallpaperId: String,
) {
    fun summary(): String {
        val timeout = if (timeoutMs >= 60_000) "${timeoutMs / 60_000} min" else "${timeoutMs / 1000} s"
        val wp = WallpaperPresets.byId(wallpaperId).name
        return "Luminosité $brightness % · Veille $timeout · Fond $wp"
    }
}

object Profiles {
    val all = listOf(
        Profile("work", "Travail", 60, 120_000, "obsidian"),
        Profile("night", "Nuit", 15, 30_000, "abyss"),
        Profile("saver", "Économie", 30, 15_000, "oled"),
    )

    fun byId(id: String?): Profile? = all.firstOrNull { it.id == id }
}
