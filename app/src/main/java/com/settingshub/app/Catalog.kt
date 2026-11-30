package com.settingshub.app

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

object Catalog {

    private const val GMS = "com.google.android.gms"

    /** אפליקציות Google – מוצגות רק אם הן מותקנות במכשיר */
    val googleApps = listOf(
        "com.google.android.googlequicksearchbox" to "Google",
        "com.google.android.gms" to "Google Play services",
        "com.android.vending" to "חנות Google Play",
        "com.google.android.gm" to "Gmail",
        "com.android.chrome" to "Chrome",
        "com.google.android.apps.maps" to "Google Maps",
        "com.google.android.youtube" to "YouTube",
        "com.google.android.apps.youtube.music" to "YouTube Music",
        "com.google.android.apps.photos" to "Google Photos",
        "com.google.android.apps.docs" to "Google Drive",
        "com.google.android.apps.docs.editors.docs" to "Google Docs",
        "com.google.android.apps.docs.editors.sheets" to "Google Sheets",
        "com.google.android.apps.docs.editors.slides" to "Google Slides",
        "com.google.android.calendar" to "Google Calendar",
        "com.google.android.contacts" to "אנשי קשר",
        "com.google.android.dialer" to "טלפון",
        "com.google.android.apps.messaging" to "Messages",
        "com.google.android.apps.tachyon" to "Google Meet",
        "com.google.android.keep" to "Google Keep",
        "com.google.android.apps.translate" to "Google Translate",
        "com.google.android.apps.nbu.files" to "Files by Google",
        "com.google.android.apps.walletnfcrel" to "Google Wallet",
        "com.google.android.apps.chromecast.app" to "Google Home",
        "com.google.android.apps.authenticator2" to "Google Authenticator",
        "com.google.android.apps.bard" to "Gemini",
        "com.google.android.deskclock" to "שעון",
        "com.google.android.apps.fitness" to "Google Fit"
    )

    private fun act(a: String) = Intent(a)
    private fun web(u: String) = Intent(Intent.ACTION_VIEW, Uri.parse(u))
    private fun comp(pkg: String, cls: String) =
        Intent().setComponent(ComponentName(pkg, cls))

    fun appDetails(pkg: String) =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg"))

    private fun tile(title: String, sub: String, icon: Int, vararg intents: Intent) =
        Entry.Tile(title, sub, icon, intents.toList())

    private fun isInstalled(ctx: Context, pkg: String): Boolean = try {
        ctx.packageManager.getApplicationInfo(pkg, 0)
        true
    } catch (_: Exception) {
        false
    }

    fun build(ctx: Context): List<Entry> {
        val l = mutableListOf<Entry>()

        // ---------------- חשבונות
        l += Entry.Header("חשבונות")
        l += tile(
            "חשבונות וסנכרון", "כל החשבונות במכשיר", R.drawable.ic_sync,
            act(Settings.ACTION_SYNC_SETTINGS), act(Settings.ACTION_SETTINGS)
        )
        l += tile(
            "הוספת חשבון", "כל סוגי החשבונות", R.drawable.ic_person_add,
            act(Settings.ACTION_ADD_ACCOUNT), act(Settings.ACTION_SYNC_SETTINGS)
        )
        l += tile(
            "הוספת חשבון Google", "התחברות לחשבון חדש", R.drawable.ic_person_add,
            act(Settings.ACTION_ADD_ACCOUNT)
                .putExtra(Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google")),
            act(Settings.ACTION_ADD_ACCOUNT)
        )
        l += tile(
            "אבטחה ונעילה", "נעילת מסך והגנה", R.drawable.ic_shield,
            act(Settings.ACTION_SECURITY_SETTINGS), act(Settings.ACTION_SETTINGS)
        )
        l += tile(
            "פרטיות וגיבוי", "גיבוי, איפוס והרשאות", R.drawable.ic_lock,
            act(Settings.ACTION_PRIVACY_SETTINGS), act(Settings.ACTION_SETTINGS)
        )
        l += tile(
            "מילוי אוטומטי", "סיסמאות ומנהל סיסמאות", R.drawable.ic_lock,
            act(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE)
                .setData(Uri.parse("package:$GMS")),
            act(Settings.ACTION_PRIVACY_SETTINGS)
        )

        // ---------------- Google
        l += Entry.Header("Google")
        l += tile(
            "הגדרות Google", "שירותים בחשבון Google", R.drawable.ic_gear,
            comp(GMS, "com.google.android.gms.app.settings.GoogleSettingsActivity"),
            appDetails(GMS)
        )
        l += tile(
            "החשבון שלי ב‑Google", "ניהול החשבון", R.drawable.ic_person,
            Intent("com.google.android.gms.accountsettings.ACCOUNT_PREFERENCES_SETTINGS")
                .setPackage(GMS),
            web("https://myaccount.google.com")
        )
        l += tile(
            "אבטחת חשבון Google", "נפתח בדפדפן", R.drawable.ic_shield,
            web("https://myaccount.google.com/security")
        )
        l += tile(
            "נתונים ופרטיות", "נפתח בדפדפן", R.drawable.ic_lock,
            web("https://myaccount.google.com/data-and-privacy")
        )
        l += tile(
            "אחסון Google", "נפתח בדפדפן", R.drawable.ic_storage,
            web("https://one.google.com/storage")
        )
        l += tile(
            "איתור המכשיר", "נפתח בדפדפן", R.drawable.ic_location,
            web("https://www.google.com/android/find")
        )

        // ---------------- אפליקציות Google
        val installed = googleApps.filter { isInstalled(ctx, it.first) }
        if (installed.isNotEmpty()) {
            l += Entry.Header("אפליקציות Google (${installed.size})")
            installed.forEach { l += Entry.App(it.second, it.first) }
        }

        // ---------------- הגדרות המכשיר
        l += Entry.Header("הגדרות מכשיר מקוריות")
        l += tile("הגדרות המכשיר", "המסך הראשי", R.drawable.ic_gear, act(Settings.ACTION_SETTINGS))
        l += tile("Wi‑Fi", "רשתות אלחוטיות", R.drawable.ic_wifi, act(Settings.ACTION_WIFI_SETTINGS))
        l += tile("Bluetooth", "התקנים מחוברים", R.drawable.ic_bluetooth, act(Settings.ACTION_BLUETOOTH_SETTINGS))
        l += tile("תצוגה", "בהירות וגודל", R.drawable.ic_brightness, act(Settings.ACTION_DISPLAY_SETTINGS))
        l += tile("צלילים", "עוצמה ורינגטון", R.drawable.ic_volume, act(Settings.ACTION_SOUND_SETTINGS))
        l += tile(
            "סוללה", "חיסכון וצריכה", R.drawable.ic_battery,
            act(Settings.ACTION_BATTERY_SAVER_SETTINGS), act("android.intent.action.POWER_USAGE_SUMMARY")
        )
        l += tile(
            "אפליקציות", "כל האפליקציות", R.drawable.ic_apps,
            act(Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS), act(Settings.ACTION_APPLICATION_SETTINGS)
        )
        l += tile(
            "אפליקציות ברירת מחדל", "דפדפן, SMS ועוד", R.drawable.ic_apps,
            act(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS), act(Settings.ACTION_APPLICATION_SETTINGS)
        )
        l += tile("אחסון", "שטח פנוי", R.drawable.ic_storage, act(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
        l += tile("מיקום", "שירותי מיקום", R.drawable.ic_location, act(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
        l += tile("שפה", "שפות המכשיר", R.drawable.ic_language, act(Settings.ACTION_LOCALE_SETTINGS))
        l += tile("תאריך ושעה", "אזור זמן", R.drawable.ic_info, act(Settings.ACTION_DATE_SETTINGS))
        l += tile("מקלדת", "שיטות קלט", R.drawable.ic_language, act(Settings.ACTION_INPUT_METHOD_SETTINGS))
        l += tile("נגישות", "כלי נגישות", R.drawable.ic_person, act(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        l += tile("VPN", "חיבורי VPN", R.drawable.ic_shield, act(Settings.ACTION_VPN_SETTINGS))
        l += tile("מצב טיסה", "רשתות סלולריות", R.drawable.ic_wifi, act(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
        l += tile("אודות הטלפון", "גרסה ופרטי מכשיר", R.drawable.ic_info, act(Settings.ACTION_DEVICE_INFO_SETTINGS))
        return l
    }
}
