/*
 * AppCHECK — Privacy-Score für Android
 * Copyright © 2026 Digital.Gemeinsam.Gestalten. e.V.
 * Alle Rechte vorbehalten. Keine Vervielfältigung ohne Genehmigung.
 * https://checkmeinhandy.de
 */

package de.checkmeinhandy.handycheck

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.PathParser

private const val C_DARK   = "#343333"
private const val C_CHIP   = "#454444"
private const val C_ORANGE = "#f59d24"
private const val C_BG     = "#f8f8f8"
private const val C_WHITE  = "#ffffff"
private const val C_RED    = "#d94f4f"
private const val C_GREEN  = "#3aaa5c"
private const val C_TXTLT  = "#6b6b6b"
private const val C_BORDER = "#e9e9e9"

private val ICON_CHECK = "M4 12C4 7.58172 7.58172 4 12 4C16.4183 4 20 7.58172 20 12C20 16.4183 16.4183 20 12 20C7.58172 20 4 16.4183 4 12ZM12 2C6.47715 2 2 6.47715 2 12C2 17.5228 6.47715 22 12 22C17.5228 22 22 17.5228 22 12C22 6.47715 17.5228 2 12 2ZM17.4571 9.45711L16.0429 8.04289L11 13.0858L8.20711 10.2929L6.79289 11.7071L11 15.9142L17.4571 9.45711Z"
private val ICON_ACCESS = "M10 11V8L15 12L10 16V13H1V11H10ZM2.4578 15H4.58152C5.76829 17.9318 8.64262 20 12 20C16.4183 20 20 16.4183 20 12C20 7.58172 16.4183 4 12 4C8.64262 4 5.76829 6.06817 4.58152 9H2.4578C3.73207 4.94289 7.52236 2 12 2C17.5228 2 22 6.47715 22 12C22 17.5228 17.5228 22 12 22C7.52236 22 3.73207 19.0571 2.4578 15Z"
private val ICON_DISCUSS = "M14 22.5L11.2 19H6C5.44772 19 5 18.5523 5 18V7.10256C5 6.55028 5.44772 6.10256 6 6.10256H22C22.5523 6.10256 23 6.55028 23 7.10256V18C23 18.5523 22.5523 19 22 19H16.8L14 22.5ZM15.8387 17H21V8.10256H7V17H11.2H12.1613L14 19.2984L15.8387 17ZM2 2H19V4H3V15H1V3C1 2.44772 1.44772 2 2 2Z"
private val ICON_QUESTION = "M12 22C6.47715 22 2 17.5228 2 12C2 6.47715 6.47715 2 12 2C17.5228 2 22 6.47715 22 12C22 17.5228 17.5228 22 12 22ZM12 20C16.4183 20 20 16.4183 20 12C20 7.58172 16.4183 4 12 4C7.58172 4 4 7.58172 4 12C4 16.4183 7.58172 20 12 20ZM11 15H13V17H11V15ZM13 13.3551V14H11V12.5C11 11.9477 11.4477 11.5 12 11.5C12.8284 11.5 13.5 10.8284 13.5 10C13.5 9.17157 12.8284 8.5 12 8.5C11.2723 8.5 10.6656 9.01823 10.5288 9.70577L8.56731 9.31346C8.88637 7.70919 10.302 6.5 12 6.5C13.933 6.5 15.5 8.067 15.5 10C15.5 11.5855 14.4457 12.9248 13 13.3551Z"
private val TAB_ICONS = listOf(ICON_CHECK, ICON_ACCESS, ICON_DISCUSS, ICON_QUESTION)

val PERM_MAP = mapOf(
    "android.permission.ACCESS_FINE_LOCATION"    to Triple("Hoch","H","Genauer Standort"),
    "android.permission.READ_CONTACTS"           to Triple("Hoch","H","Kontakte lesen"),
    "android.permission.READ_CALL_LOG"           to Triple("Hoch","H","Anrufliste"),
    "android.permission.RECORD_AUDIO"            to Triple("Hoch","H","Mikrofon"),
    "android.permission.CAMERA"                  to Triple("Hoch","H","Kamera"),
    "android.permission.READ_SMS"                to Triple("Hoch","H","SMS lesen"),
    "android.permission.PROCESS_OUTGOING_CALLS"  to Triple("Hoch","H","Anrufe \u00fcberwachen"),
    "android.permission.GET_ACCOUNTS"            to Triple("Hoch","H","Konten auf dem Ger\u00e4t"),
    "android.permission.WRITE_CONTACTS"          to Triple("Hoch","H","Kontakte schreiben"),
    "android.permission.SEND_SMS"                to Triple("Hoch","H","SMS senden"),
    "android.permission.CALL_PHONE"              to Triple("Hoch","H","Anrufe t\u00e4tigen"),
    "android.permission.READ_PHONE_NUMBERS"      to Triple("Hoch","H","Telefonnummer lesen"),
    "android.permission.BODY_SENSORS"            to Triple("Hoch","H","K\u00f6rpersensoren"),
    "android.permission.ACCESS_COARSE_LOCATION"  to Triple("Mittel","M","Ungef\u00e4hrer Standort"),
    "android.permission.READ_PHONE_STATE"        to Triple("Mittel","M","Telefonstatus"),
    "android.permission.ACCESS_WIFI_STATE"       to Triple("Mittel","M","WLAN-Status"),
    // android.permission.BLUETOOTH removed - auto-granted on pre-Android-12, causes false positives
    "android.permission.BLUETOOTH_CONNECT"       to Triple("Mittel","M","Bluetooth-Verbindung"),
    "android.permission.BLUETOOTH_SCAN"          to Triple("Mittel","M","Bluetooth-Suche"),
    "android.permission.READ_EXTERNAL_STORAGE"   to Triple("Mittel","M","Dateien & Fotos lesen"),
    "android.permission.WRITE_EXTERNAL_STORAGE"  to Triple("Mittel","M","Dateien schreiben"),
    "android.permission.READ_MEDIA_IMAGES"       to Triple("Mittel","M","Fotos lesen"),
    "android.permission.READ_MEDIA_VIDEO"        to Triple("Mittel","M","Videos lesen"),
    "android.permission.READ_MEDIA_AUDIO"        to Triple("Mittel","M","Audio-Dateien lesen"),
    "android.permission.NFC"                     to Triple("Mittel","M","NFC"),
    "android.permission.READ_CALENDAR"             to Triple("Mittel","M","Kalender lesen"),
    "android.permission.WRITE_CALENDAR"            to Triple("Mittel","M","Kalender schreiben"),
    "android.permission.ACTIVITY_RECOGNITION"    to Triple("Mittel","M","Bewegungserkennung"),
    "android.permission.INTERNET"                to Triple("Niedrig","L","Internetzugang"),
    "android.permission.VIBRATE"                 to Triple("Niedrig","L","Vibration"),
    "android.permission.RECEIVE_BOOT_COMPLETED"  to Triple("Niedrig","L","Autostart"),
    "android.permission.WAKE_LOCK"               to Triple("Niedrig","L","Ger\u00e4t aktiv halten"),
    "android.permission.ACCESS_NETWORK_STATE"    to Triple("Niedrig","L","Netzwerk-Status"),
    "android.permission.FOREGROUND_SERVICE"      to Triple("Niedrig","L","Hintergrunddienst"),
    "android.permission.POST_NOTIFICATIONS"      to Triple("Niedrig","L","Benachrichtigungen"),
    "android.permission.REQUEST_INSTALL_PACKAGES" to Triple("Niedrig","L","Apps installieren"),
    "android.permission.CHANGE_WIFI_STATE"       to Triple("Niedrig","L","WLAN \u00e4ndern"),
)

val PERM_EXPLAIN = mapOf(
    "android.permission.ACCESS_FINE_LOCATION"   to "Kann deinen genauen GPS-Standort verfolgen \u2014 auch im Hintergrund. Erm\u00f6glicht pr\u00e4zises Bewegungsprofiling.",
    "android.permission.RECORD_AUDIO"           to "Kann dein Mikrofon jederzeit aktivieren und Gespr\u00e4che oder Umgebungsger\u00e4usche aufzeichnen.",
    "android.permission.CAMERA"                 to "Kann deine Kamera einschalten und Fotos oder Videos aufnehmen \u2014 auch ohne sichtbares Feedback.",
    "android.permission.READ_CONTACTS"          to "Hat Zugriff auf alle deine Kontakte: Namen, Telefonnummern, E-Mail-Adressen.",
    "android.permission.READ_CALL_LOG"          to "Kann deine gesamte Anrufliste lesen \u2014 wer dich wann angerufen hat und wie lange.",
    "android.permission.GET_ACCOUNTS"           to "Sieht alle auf dem Ger\u00e4t angemeldeten Konten: Google, E-Mail, Social Media.",
    "android.permission.READ_SMS"               to "Kann alle deine SMS lesen \u2014 auch TAN-Codes f\u00fcr Online-Banking.",
    "android.permission.SEND_SMS"               to "Kann in deinem Namen SMS verschicken \u2014 auch kostenpflichtige Premium-SMS.",
    "android.permission.PROCESS_OUTGOING_CALLS" to "Kann jeden Anruf den du t\u00e4tigst abfangen, weiterleiten oder aufzeichnen.",
    "android.permission.WRITE_CONTACTS"         to "Kann deine Kontakte ver\u00e4ndern, l\u00f6schen oder neue hinzuf\u00fcgen.",
    "android.permission.CALL_PHONE"             to "Kann ohne deine Best\u00e4tigung Anrufe in deinem Namen t\u00e4tigen.",
    "android.permission.READ_PHONE_NUMBERS"     to "Kennt deine Telefonnummer und alle SIM-Karten im Ger\u00e4t.",
    "android.permission.BODY_SENSORS"           to "Liest K\u00f6rpersensoren: Herzfrequenz, Schritte, Schlafmuster.",
    "android.permission.ACCESS_COARSE_LOCATION" to "Kann deinen ungef\u00e4hren Standort \u00fcber WLAN und Mobilfunkmasten bestimmen.",
    "android.permission.READ_PHONE_STATE"       to "Sieht Telefonstatus: laufende Anrufe, Netzwerkinfos, IMEI-Nummer.",
    "android.permission.ACCESS_WIFI_STATE"      to "Sieht alle WLAN-Netzwerke in der N\u00e4he \u2014 kann f\u00fcr Standortbestimmung ohne GPS verwendet werden.",
    "android.permission.BLUETOOTH_SCAN"         to "Sucht nach Bluetooth-Ger\u00e4ten \u2014 erm\u00f6glicht Standortbestimmung ohne GPS.",
    "android.permission.BLUETOOTH_CONNECT"      to "Kann sich mit Bluetooth-Ger\u00e4ten verbinden und Daten austauschen.",
    "android.permission.READ_MEDIA_IMAGES"      to "Hat Zugriff auf alle deine Fotos und Bilder auf dem Ger\u00e4t.",
    "android.permission.READ_EXTERNAL_STORAGE"  to "Kann alle Dateien auf deinem Ger\u00e4t lesen \u2014 Fotos, Dokumente, Downloads.",
    "android.permission.READ_CALENDAR"            to "Kann alle Termine, Orte und Teilnehmer aus deinem Kalender lesen.",
    "android.permission.WRITE_CALENDAR"           to "Kann Termine in deinem Kalender erstellen, \u00e4ndern oder l\u00f6schen.",
    "android.permission.ACTIVITY_RECOGNITION"   to "Erkennt ob du gehst, l\u00e4ufst, Fahrrad f\u00e4hrst oder im Auto sitzt.",
    "android.permission.RECEIVE_BOOT_COMPLETED" to "Startet automatisch sobald das Ger\u00e4t eingeschaltet wird.",
    "android.permission.FOREGROUND_SERVICE"     to "L\u00e4uft dauerhaft im Hintergrund, auch wenn du die App nicht aktiv nutzt.",
    "android.permission.POST_NOTIFICATIONS"     to "Kann Benachrichtigungen anzeigen und dich jederzeit unterbrechen.",
    "android.permission.INTERNET"               to "Kann Daten ans Internet senden und empfangen.",
)

val TRUSTED = mapOf(
    "org.schabi.newpipe"           to "YouTube-Alternative ohne Tracking",
    "org.telegram.messenger"       to "Ende-zu-Ende-verschl\u00fcsselt",
    "im.molly.app"                 to "Sicherheitsorientierter Signal-Fork",
    "org.thoughtcrime.securesms"       to "Ende-zu-Ende-verschl00fcsselt",
    "de.spiritcroc.riotx"   to "Ende-zu-Ende-verschl\u00fcsselt",
    "net.osmand"                   to "Offline-Karten ohne Google",
    "net.osmand.plus"              to "Offline-Karten ohne Google",
    "com.brave.browser"            to "Blockiert Tracker automatisch",
    "org.mozilla.fennec_fdroid"    to "Firefox ohne Tracking",
    "com.github.cromite.cromite"   to "Datenschutzfreundlicher Browser",
    "com.nextcloud.client"         to "Selbst gehostete Cloud",
    "eu.faircode.email"            to "Datenschutzfreundlicher E-Mail-Client",
    "com.fsck.k9"                  to "Open-Source E-Mail-Client",
    "net.thunderbird.android"      to "Open-Source E-Mail-Client",
    "org.fdroid.fdroid"            to "Open-Source App Store",
    "de.danoeh.antennapod"         to "Open-Source Podcast-Player",
)

val BAD = mapOf(
    "com.android.chrome"           to Pair("Brave Browser", "Blockiert Tracker und Werbung automatisch"),
    "com.google.android.gm"        to Pair("Thunderbird", "Open-Source E-Mail, kein Tracking"),
    "com.facebook.katana"          to Pair("Signal", "Ende-zu-Ende-verschl\u00fcsselt, kein Tracking"),
    "com.facebook.orca"            to Pair("Signal", "Ende-zu-Ende-verschl\u00fcsselt, kein Tracking"),
    "com.whatsapp"                 to Pair("Signal", "Open-Source, Ende-zu-Ende-verschl\u00fcsselt, kein Meta"),
    "com.zhiliaoapp.musically"     to Pair("NewPipe", "Videos ohne Datensammlung, kein Google-Account"),
    "com.google.android.apps.maps" to Pair("OsmAnd oder Organic Maps", "Offline-Karten ohne Google-Tracking"),
    "com.google.android.youtube"   to Pair("NewPipe", "YouTube ohne Werbung und ohne Tracking"),
    "com.instagram.android"        to Pair("Brave Browser", "Instagram im Browser nutzen \u2014 weniger Tracking als die App"),
    "com.snapchat.android"         to Pair("Signal", "Nachrichten bleiben wirklich privat"),
    "com.twitter.android"          to Pair("Brave Browser", "Soziale Netzwerke anonym im Browser nutzen"),
    "com.tiktok.android"           to Pair("NewPipe", "Videos ohne Tracking und ohne TikTok-Algorithmus"),
    "com.amazon.mShop.android.shopping" to Pair("Brave Browser", "Amazon im Browser ohne App-Tracking"),
)

val PORT9_WIKI = mapOf(
    "com.whatsapp" to "https://port9.info/wiki/messenger?utm_source=appcheck",
    "com.facebook.katana" to "https://port9.info/wiki/messenger?utm_source=appcheck",
    "com.facebook.orca" to "https://port9.info/wiki/messenger?utm_source=appcheck",
    "com.android.chrome" to "https://port9.info/wiki/browser?utm_source=appcheck",
    "com.google.android.youtube" to "https://port9.info/wiki/apps-alternativen?utm_source=appcheck",
    "com.google.android.apps.maps" to "https://port9.info/wiki/apps-alternativen?utm_source=appcheck",
    "com.google.android.gm" to "https://port9.info/wiki/kommunikation?utm_source=appcheck",
    "com.instagram.android" to "https://port9.info/wiki/soziale-netzwerke?utm_source=appcheck",
    "com.twitter.android" to "https://port9.info/wiki/soziale-netzwerke?utm_source=appcheck",
)

data class AppInfo(val pkg: String, val name: String, val risk: String, val perms: List<String>, val trusted: Boolean, val badActor: Boolean, val foregroundOnly: List<String> = emptyList(), val requestedPerms: List<String> = emptyList(), val isSystemApp: Boolean = false)
data class AppPenalty(val pkg: String, val name: String, val points: Int, val reason: String)
data class ScoringResult(val score: Int, val penalties: List<AppPenalty>, val bonuses: List<AppPenalty>)
data class ImmediateAction(val priority: Int, val icon: String, val title: String, val description: String, val howTo: String, val pkgs: List<String> = emptyList())

val PKG_PENALTIES: Map<String, Pair<Int, String>> = mapOf(
    // Stufe A (-8): Massenüberwachung, Höchststrafen, staatliche Zugriffe
    "com.zhiliaoapp.musically"                to Pair(-8, "Datensammler"),
    "com.tiktok.android"                      to Pair(-8, "Datensammler"),
    // Stufe B (-6): DSGVO-Rekordstrafen, dokumentierte Datenweitergabe
    "com.einnovation.temu"                    to Pair(-6, "Datensammler"),
    "com.zzkko"                               to Pair(-6, "Datensammler"),          // Shein
    "com.facebook.katana"                     to Pair(-6, "Datensammler"),
    "com.facebook.orca"                       to Pair(-6, "Datensammler"),
    "com.instagram.android"                   to Pair(-6, "Datensammler"),
    "com.instagram.barcelona"                 to Pair(-6, "Datensammler"),          // Threads
    // Stufe C (-4): belegte Datenpraktiken, DPA-Verfahren
    "com.google.android.youtube"              to Pair(-4, "Tracking"),
    "com.snapchat.android"                    to Pair(-4, "Datensammler"),
    "com.google.android.gms"                  to Pair(-4, "Google Mobile Services"),
    "com.linkedin.android"                    to Pair(-4, "Datenprofiling"),
    // Stufe D (-2): dokumentierte Datenweitergabe, Werbeprofile
    "com.whatsapp"                            to Pair(-2, "Datenschutzbedenken"),
    "com.twitter.android"                     to Pair(-2, "Datenschutzbedenken"),
    "com.android.chrome"                      to Pair(-2, "Tracking"),
    "com.google.android.gm"                   to Pair(-2, "Google-Dienste"),
    "com.google.android.apps.maps"            to Pair(-2, "Standort-Tracking"),
    "com.google.android.googlequicksearchbox" to Pair(-2, "Tracking"),
    "com.spotify.music"                       to Pair(-2, "Datenprofiling"),
    "com.amazon.mShop.android.shopping"       to Pair(-2, "Datenprofiling"),
    "com.reddit.frontpage"                    to Pair(-2, "Datenprofiling"),
    "com.ubercab"                             to Pair(-2, "Standort-Tracking"),
    "com.pinterest"                           to Pair(-2, "Datenprofiling"),
)

val PKG_BONUSES: Map<String, Pair<Int, String>> = mapOf(
    "org.thoughtcrime.securesms" to Pair(10, "Ende-zu-Ende-verschlüsselt"),
    "im.molly.app"               to Pair(10, "Ende-zu-Ende-verschlüsselt"),
    "org.telegram.messenger"     to Pair(5, "Verschlüsselt"),
    "com.brave.browser"          to Pair(5, "Tracker-Blocker"),
    "org.schabi.newpipe"         to Pair(5, "Privacy-App"),
    "net.osmand"                 to Pair(5, "Privacy-Karten"),
    "net.osmand.plus"            to Pair(5, "Privacy-Karten"),
    "org.fdroid.fdroid"          to Pair(5, "Open-Source Store"),
)

class MainActivity : AppCompatActivity() {
    private lateinit var root: FrameLayout
    private lateinit var s1: LinearLayout
    private lateinit var s2: LinearLayout
    private lateinit var s3: FrameLayout
    private val handler = Handler(Looper.getMainLooper())
    private var apps: List<AppInfo> = emptyList()
    private var score = 0
    private var scoringResult: ScoringResult? = null
    private var deviceScore = 0
    private var deviceName = ""
    private var deviceDetail = ""
    private var switchToAccess: (() -> Unit)? = null
    private var switchToSurvey: (() -> Unit)? = null
    private var switchToLimits: (() -> Unit)? = null
    private var switchToCheck: (() -> Unit)? = null
    private lateinit var prefs: SharedPreferences
    private var deviceUuid = ""
    private var surveyOverlay: View? = null
    private var initialTab = 0
    private var currentVisibleTab = 0
    private var returnedFromSettings = false
    private var fontScale = 1.0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("appcheck_prefs", Context.MODE_PRIVATE)
        fontScale = prefs.getFloat("font_scale", 1.0f)
        deviceUuid = prefs.getString("device_uuid", null) ?: java.util.UUID.randomUUID().toString().also { prefs.edit().putString("device_uuid", it).apply() }
        val dev = detectDevice(); deviceScore = dev.first; deviceName = dev.second
        deviceDetail = dev.third
        root = FrameLayout(this).apply { setBackgroundColor(col(C_DARK)); layoutParams = ViewGroup.LayoutParams(-1,-1) }
        s1 = buildScreen1(); s2 = buildScreen2(); s3 = buildPlaceholder()
        root.addView(s1); root.addView(s2.also { it.visibility = View.GONE }); root.addView(s3.also { it.visibility = View.GONE })
        setContentView(root)
    }

    override fun onDestroy() { super.onDestroy(); handler.removeCallbacksAndMessages(null) }

    override fun onResume() {
        super.onResume()
        if (returnedFromSettings && s3.visibility == View.VISIBLE) {
            returnedFromSettings = false
            // Delay gives Android time to propagate permission changes (fixes Kindle + some OEMs)
            // Only recalculate score data — do NOT rebuild s3 or switch tabs
            handler.postDelayed({
                Thread {
                    val result = try { analyzeApps() } catch (e: Exception) { emptyList() }
                    handler.post {
                        apps = result; val sr = calcScoreDetailed(); scoringResult = sr; score = sr.score
                    }
                }.start()
            }, 600)
        }
        returnedFromSettings = false
    }

    private fun detectDevice(): Triple<Int, String, String> {
        val fp = Build.FINGERPRINT.lowercase()
        val disp = Build.DISPLAY.lowercase()
        val mfr = Build.MANUFACTURER.lowercase()
        val model = Build.MODEL
        val brand = Build.BRAND.lowercase()
        val tags = Build.TAGS.lowercase()
        val androidVer = "Android ${Build.VERSION.RELEASE}"
        val patch = try {
            val sp = Build.VERSION.SECURITY_PATCH
            if (sp.isNotEmpty()) " · Patch: $sp" else ""
        } catch (e: Exception) { "" }
        // Prüfe GrapheneOS via installierte Pakete (zuverlässiger als Build-Felder)
        val isGrapheneOS = try {
            val pm = packageManager
            try { pm.getPackageInfo("app.grapheneos.apps", 0); true }
            catch (e: Exception) {
                try { pm.getPackageInfo("app.grapheneos.gmscompat", 0); true }
                catch (e2: Exception) {
                    fp.contains("grapheneos") || disp.contains("grapheneos") || brand.contains("grapheneos") || tags.contains("grapheneos")
                }
            }
        } catch (e: Exception) { false }
        return when {
            isGrapheneOS ->
                Triple(90, "GrapheneOS", "GrapheneOS · $androidVer$patch")
            disp.contains("calyxos") || fp.contains("calyxos") || brand.contains("calyxos") ->
                Triple(75, "CalyxOS", "CalyxOS · $androidVer$patch")
            disp.contains("lineage") || fp.contains("lineage") ->
                Triple(70, "LineageOS", "LineageOS · $androidVer$patch")
            fp.contains("/e/os") || disp.contains("/e/os") || brand.contains("e foundation") ->
                Triple(68, "/e/OS", "/e/OS · $androidVer$patch")
            disp.contains("divestos") || fp.contains("divestos") ->
                Triple(72, "DivestOS", "DivestOS · $androidVer$patch")
            mfr == "fairphone" ->
                Triple(65, "Fairphone", "Fairphone · $androidVer$patch")
            mfr == "google" ->
                Triple(45, "Android (Google Pixel)", "$model · $androidVer$patch")
            mfr == "samsung" ->
                Triple(28, "Android (Samsung)", "$model · $androidVer$patch")
            mfr in listOf("xiaomi","redmi","poco") ->
                Triple(25, "Android (Xiaomi)", "$model · $androidVer$patch")
            mfr == "huawei" ->
                Triple(22, "Android (Huawei)", "$model · $androidVer$patch")
            mfr == "oneplus" ->
                Triple(30, "Android (OnePlus)", "$model · $androidVer$patch")
            else -> Triple(35, "Android", "$model · $androidVer$patch")
        }
    }

    
    private fun startCheck() {
        handler.removeCallbacksAndMessages(null)
        s1.visibility = View.GONE; s2.visibility = View.VISIBLE; startProgressAnim()
        Thread {
            val result = try { analyzeApps() } catch (e: Exception) { emptyList() }
            handler.postDelayed({
                try {
                    apps = result; val sr = calcScoreDetailed(); scoringResult = sr; score = sr.score
                    updateScoreHistory(score)
                    prefs.edit().putBoolean("step1_done", true).apply()
                    s2.visibility = View.GONE
                    root.removeView(s3); s3 = buildScreen3(); root.addView(s3); s3.visibility = View.VISIBLE
                } catch (t: Throwable) { s2.visibility = View.GONE; s1.visibility = View.VISIBLE }
            }, 2600)
        }.start()
    }

    private fun restart() {
        s3.visibility = View.GONE; root.removeView(s1); s1 = buildScreen1(); root.addView(s1); s1.visibility = View.VISIBLE
    }

    private fun analyzeApps(): List<AppInfo> {
        val pm = packageManager; val flags = PackageManager.GET_PERMISSIONS
        val pkgs = try {
            if (Build.VERSION.SDK_INT >= 33) pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(flags.toLong()))
            else @Suppress("DEPRECATION") pm.getInstalledPackages(flags)
        } catch (e: Exception) { emptyList() }
        // Relevante System-Apps die trotz FLAG_SYSTEM gescannt werden sollen
        val SYSTEM_RELEVANT = setOf(
            "com.google.android.youtube",
            "com.android.chrome",
            "com.google.android.gm",
            "com.google.android.apps.maps",
            "com.google.android.apps.photos",
            "com.google.android.gms",
            "com.google.android.googlequicksearchbox",
            "com.google.android.apps.meetings",
            "com.google.android.apps.docs",
            "com.google.android.apps.tachyon",
            "com.google.android.music",
            "com.google.android.apps.youtube.music",
            "com.google.android.videos",
            "com.android.vending",
            "com.google.android.calendar",
            "com.google.android.contacts",
            "com.google.android.dialer",
            "com.google.android.apps.messaging",
            "com.google.android.keep",
            "com.google.android.apps.nbu.files",
            "com.sec.android.app.sbrowser",
            "com.samsung.android.email.provider",
            "com.samsung.android.calendar",
            "com.microsoft.emmx",
            "com.microsoft.office.outlook",
            "com.huawei.browser",
            "com.coloros.browser",
        )
        return pkgs.filter { it.applicationInfo != null && it.packageName != packageName && ((it.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0 || it.packageName in SYSTEM_RELEVANT) }
            .mapNotNull { pi -> try {
                val rp = (pi.requestedPermissions ?: emptyArray()).filter { perm ->
                    PERM_MAP.containsKey(perm) && pm.checkPermission(perm, pi.packageName) == PackageManager.PERMISSION_GRANTED
                }
                val isTrusted = TRUSTED.containsKey(pi.packageName)
                val isBad = BAD.containsKey(pi.packageName)
                if (rp.isEmpty() && !isTrusted && !isBad) return@mapNotNull null
                val risk = when { rp.any { PERM_MAP[it]?.first=="Hoch" } -> "Hoch"; rp.any { PERM_MAP[it]?.first=="Mittel" } -> "Mittel"; else -> "Niedrig" }
                // Hybrid: AppOpsManager (versuchen) + Fallback-Heuristik für Standort
                val fgOnly = buildList {
                    // 1. Standort: sicher erkennbar via Background-Permission
                    val hasFineLocation = "android.permission.ACCESS_FINE_LOCATION" in rp ||
                                          "android.permission.ACCESS_COARSE_LOCATION" in rp
                    val hasBackgroundLocation = if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
                        hasFineLocation // Android < 10: granted location = full access
                    } else {
                        pm.checkPermission(
                            "android.permission.ACCESS_BACKGROUND_LOCATION", pi.packageName
                        ) == PackageManager.PERMISSION_GRANTED
                    }
                    if (hasFineLocation && !hasBackgroundLocation) {
                        if ("android.permission.ACCESS_FINE_LOCATION" in rp) add("android.permission.ACCESS_FINE_LOCATION")
                        if ("android.permission.ACCESS_COARSE_LOCATION" in rp) add("android.permission.ACCESS_COARSE_LOCATION")
                    }

                    // 2. Kamera & Mikrofon: Android 10+ verhindert Hintergrundnutzung systemseitig
                    // Apps können Kamera/Mikrofon nur im Vordergrund oder mit Foreground Service nutzen.
                    // Daher IMMER als foreground-only einstufen — kein AppOps-Check nötig.
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        if ("android.permission.CAMERA" in rp) add("android.permission.CAMERA")
                        if ("android.permission.RECORD_AUDIO" in rp) add("android.permission.RECORD_AUDIO")
                    }
                }
                AppInfo(pi.packageName, try { pi.applicationInfo.loadLabel(pm).toString() } catch (e:Exception){pi.packageName}, risk, rp, isTrusted, isBad, foregroundOnly = fgOnly, requestedPerms = (pi.requestedPermissions ?: emptyArray()).filter { PERM_MAP.containsKey(it) }.toList(), isSystemApp = (pi.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0)
            } catch (e:Exception){null} }
            .sortedWith(compareBy { when(it.risk){"Hoch"->0;"Mittel"->1;else->2} })
    }

    // Berechtigungen die IMMER foreground-only sind (Android 10+ erzwingt das systemseitig)
    private val ALWAYS_FOREGROUND = setOf(
        "android.permission.CAMERA", "android.permission.RECORD_AUDIO",
        "android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION",
        "android.permission.ACCESS_BACKGROUND_LOCATION"
    )

    private fun calcScore(): Int {
        var score = 100
        for (app in apps) {
            var appPenalty = 0
            // Stufe 1: Hintergrund-Standort = -6 pro App
            val hasLocGranted = listOf("android.permission.ACCESS_FINE_LOCATION","android.permission.ACCESS_COARSE_LOCATION").any { app.perms.contains(it) }
            val hasBgLocation = if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
                hasLocGranted
            } else {
                packageManager.checkPermission(
                    "android.permission.ACCESS_BACKGROUND_LOCATION", app.pkg
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            }
            if (hasBgLocation) appPenalty += 6

            // Stufe 2: Sensible Datenzugriffe = -3 pro Berechtigung, Cap -9 pro App
            val sensitivePerms = app.perms.filter { PERM_MAP[it]?.first == "Hoch" && it !in ALWAYS_FOREGROUND && !app.foregroundOnly.contains(it) }
            appPenalty += (sensitivePerms.size * 3).coerceAtMost(9)

            // PKG_PENALTIES (dokumentierte Datensammler)
            PKG_PENALTIES[app.pkg]?.let { (pts, _) -> appPenalty -= pts }

            // System-Apps bekommen nur 40% der Penalties
            val effectivePenalty = if (app.isSystemApp) (appPenalty * 0.4).toInt() else appPenalty

            // Gesamt-Cap: max. -15 pro App
            score -= effectivePenalty.coerceAtMost(15)
        }
        return score.coerceIn(0, 100)
    }

    private fun calcScoreDetailed(): ScoringResult {
        var score = 100.0
        val penalties = mutableListOf<AppPenalty>()
        val bonuses = mutableListOf<AppPenalty>()

        for (app in apps) {
            // Stufe 1: Hintergrund-Standort = -6 pro App
            val hasLocGranted = listOf("android.permission.ACCESS_FINE_LOCATION","android.permission.ACCESS_COARSE_LOCATION").any { app.perms.contains(it) }
            val hasBgLocation = if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
                hasLocGranted
            } else {
                try { packageManager.checkPermission("android.permission.ACCESS_BACKGROUND_LOCATION", app.pkg) == android.content.pm.PackageManager.PERMISSION_GRANTED } catch (e: Exception) { false }
            }
            if (hasBgLocation) {
                penalties.add(AppPenalty(app.pkg, app.name, -6, "Hintergrund-Standort"))
            }

            // Stufe 2: Sensible Datenzugriffe = -3 pro Berechtigung, Cap -9 pro App
            val sensitivePerms = app.perms.filter { PERM_MAP[it]?.first == "Hoch" && it !in ALWAYS_FOREGROUND && !app.foregroundOnly.contains(it) }
            val sensitiveDeduct = (sensitivePerms.size * 3.0).coerceAtMost(9.0)
            if (sensitiveDeduct > 0) {
                penalties.add(AppPenalty(app.pkg, app.name, -sensitiveDeduct.toInt(), "Sensible Datenzugriffe"))
            }

            // PKG_PENALTIES (dokumentierte Datensammler)
            var appTotal = 0.0
            if (hasBgLocation) appTotal += 6.0
            appTotal += sensitiveDeduct
            PKG_PENALTIES[app.pkg]?.let { (pts, reason) ->
                appTotal -= pts
                penalties.add(AppPenalty(app.pkg, app.name, pts, reason))
            }
            // System-Apps bekommen nur 40% der Penalties
            if (app.isSystemApp && appTotal > 0) {
                appTotal *= 0.4
                // Penalty-Einträge dieser App in der Liste ebenfalls reduzieren
                val appPenaltyEntries = penalties.filter { it.pkg == app.pkg }
                appPenaltyEntries.forEach { entry ->
                    val idx = penalties.lastIndexOf(entry)
                    if (idx >= 0) penalties[idx] = entry.copy(points = (entry.points * 0.4).toInt())
                }
            }
            // Gesamt-Cap: max. -15 pro App
            val cappedTotal = appTotal.coerceAtMost(15.0)
            score -= cappedTotal
        }

        val finalScore = score.toInt().coerceIn(0, 100)
        return ScoringResult(finalScore, penalties.sortedBy { it.points }, bonuses)
    }

    private fun buildScreen1(): LinearLayout = LinearLayout(this).apply {
        lp(-1,-1); orientation = LinearLayout.VERTICAL; setBackgroundColor(col(C_DARK))
        val sv = ScrollView(this@MainActivity).apply { lp(-1,-1) }
        val inn = LinearLayout(this@MainActivity).apply {
            lp(-1,-2); orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            val p = px(24); setPadding(p, px(12), p, p)

            addView(ImageView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(px(614),px(210)).also{it.gravity=Gravity.CENTER_HORIZONTAL}
                setImageResource(R.drawable.logo); scaleType = ImageView.ScaleType.FIT_CENTER; lpm(0,0,0,px(16))
            })
            addView(tv("Checkst du, was dein Handy checkt?", 26f, col(C_WHITE), Typeface.BOLD).also { it.gravity=Gravity.CENTER; it.lpm(0,0,0,px(8)) })
            addView(tv("Du bist nicht allein, wenn du dein Smartphone nutzt.", 14f, col("#b3ffffff")).also { it.gravity=Gravity.CENTER; it.lpm(0,0,0,px(12)) })

            val pills = LinearLayout(this@MainActivity).apply { lp(-1,-2); orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER }
            listOf("100% lokal","Kostenlos","Anonym").forEach { label ->
                pills.addView(tv(label,12f,col(C_ORANGE)).also { t ->
                    t.setPadding(px(12),px(6),px(12),px(6)); t.background=roundRect(col(C_DARK),px(20).toFloat(),col(C_ORANGE),1.5f)
                    val lpp=LinearLayout.LayoutParams(-2,-2); lpp.setMargins(px(4),0,px(4),0); t.layoutParams=lpp })
            }
            addView(pills.also{it.lpm(0,0,0,px(24))})

            addView(Button(this@MainActivity).apply {
                text="AppCHECK starten ->"; textSize=17f; typeface=Typeface.DEFAULT_BOLD; setTextColor(col(C_WHITE))
                background=roundRect(col(C_ORANGE),px(10).toFloat()); lp(-1,px(80)); lpm(0,0,0,px(20))
                setOnClickListener { startCheck() }
            })
            addView(tv("Kein Account. Kein Upload. Deine Daten! Deine Privatsph\u00e4re!", 12f, col("#66ffffff")).also{it.gravity=Gravity.CENTER;it.lpm(0,0,0,px(36))})

            // Dezenter Sekundär-Button "Wie wird bewertet?"
            val infoBtn = TextView(this@MainActivity).apply {
                text = "Wie wird bewertet?"
                textSize = sp(13f)
                setTextColor(col("#99ffffff"))
                gravity = Gravity.CENTER
                setPadding(px(20), px(14), px(20), px(14))
                background = roundRect(Color.parseColor("#20ffffff"), px(10).toFloat(), Color.parseColor("#40ffffff"), 1f)
                lp(-1, -2); lpm(0, px(16), 0, 0)
            }
            val infoContent = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                visibility = View.GONE
                lp(-1, -2); lpm(0, px(12), 0, 0)
                setBackgroundColor(Color.TRANSPARENT)
            }
            fun addInfoText(text: String) {
                val t = TextView(this@MainActivity)
                t.text = text; t.textSize = sp(12f); t.setTextColor(col("#ccffffff"))
                val lm = LinearLayout.LayoutParams(-1, -2); lm.setMargins(0, 0, 0, px(8)); t.layoutParams = lm
                infoContent.addView(t)
            }
            fun addInfoHeading(text: String) {
                val t = TextView(this@MainActivity)
                t.text = text; t.textSize = sp(13f); t.setTextColor(col(C_WHITE)); t.typeface = Typeface.DEFAULT_BOLD
                val lm = LinearLayout.LayoutParams(-1, -2); lm.setMargins(0, px(10), 0, px(4)); t.layoutParams = lm
                infoContent.addView(t)
            }
            fun addInfoBullet(text: String) {
                val t = TextView(this@MainActivity)
                t.text = "\u2022 $text"; t.textSize = sp(12f); t.setTextColor(col("#ccffffff"))
                val lm = LinearLayout.LayoutParams(-1, -2); lm.setMargins(0, 0, 0, px(4)); t.layoutParams = lm
                infoContent.addView(t)
            }
            addInfoHeading("Womit startest du?")
            addInfoText("Du startest mit 100 Punkten. Dein AppSCORE zeigt, wie gut deine App-Berechtigungen und App-Auswahl aufgestellt sind \u2014 und was du direkt verbessern kannst.")
            addInfoHeading("\uD83D\uDD34 Dauerzugriff: Standort im Hintergrund (\u22126 pro App)")
            addInfoText("Wenn eine App deinen Standort dauerhaft im Hintergrund tracken darf \u2014 also auch wenn du sie nicht benutzt \u2014 ist das der gr\u00f6\u00dfte Eingriff in deine Privatsph\u00e4re.")
            addInfoHeading("\uD83D\uDFE1 Sensible Datenzugriffe (\u22123 pro Berechtigung, max. \u22129/App)")
            addInfoText("Kontakte, Anrufliste, SMS, Telefonnummer \u2014 diese Daten kann eine App jederzeit lesen, auch im Hintergrund. Deshalb kostet jede dieser Berechtigungen Punkte.")
            addInfoHeading("\uD83D\uDFE2 Kamera & Mikrofon (0 Punkte)")
            addInfoText("Android verhindert seit Version 10 systemseitig, dass Apps Kamera oder Mikrofon im Hintergrund nutzen. Deshalb kosten diese Berechtigungen keine Punkte \u2014 das ist kein Weichsp\u00fclen, sondern Android-Realit\u00e4t.")
            addInfoHeading("\u26a0 Bekannte Datensammler (\u22122 bis \u22128 pro App)")
            addInfoText("Manche Apps sammeln Daten, auch wenn du ihnen keine Berechtigungen erteilt hast. Android weist jedem Ger\u00e4t eine Werbe-ID zu \u2014 eine eindeutige Nummer, die Apps ohne Erlaubnis lesen k\u00f6nnen. Zus\u00e4tzlich k\u00f6nnen Apps Ger\u00e4tedaten abrufen: Modell, Bildschirmgr\u00f6\u00dfe, Android-Version. Diese Bewertungen basieren auf \u00f6ffentlich dokumentierten Datenschutzverst\u00f6\u00dfen der jeweiligen Anbieter.")
            addInfoHeading("\uD83D\uDCF1 Vorinstallierte Apps (reduzierte Bewertung)")
            addInfoText("Manche Apps werden vom Hersteller vorinstalliert (z.B. Google-Dienste, Chrome, YouTube). Da du diese Apps nicht selbst installiert hast und sie oft nicht entfernen kannst, flie\u00dfen ihre Punktabz\u00fcge nur zu 40\u00a0% in deinen Score ein \u2014 statt mit dem vollen Wert. So zeigt dein Score vor allem, was du selbst beeinflussen kannst.")
            addInfoHeading("Deckelung")
            addInfoText("Pro App werden maximal 15 Punkte abgezogen \u2014 egal wie viele Berechtigungen aktiv sind.")
            addInfoHeading("Was bedeutet dein AppSCORE?")
            addInfoBullet("\uD83D\uDFE2 80\u2013100: Sehr gut. Deine Berechtigungen und App-Auswahl sind gut aufgestellt.")
            addInfoBullet("\uD83D\uDFE1 50\u201379: Mittel. Es gibt Verbesserungspotenzial \u2014 pr\u00fcfe Berechtigungen und App-Alternativen.")
            addInfoBullet("\uD83D\uDD34 0\u201349: Kritisch. Mehrere Apps greifen auf sensible Daten zu oder sammeln Daten im Hintergrund.")
            addInfoHeading("Was kannst du verbessern?")
            addInfoText("Tippe im Reiter \u201eCheck\u201c auf eine App und dann auf \u201eBerechtigung \u00e4ndern\u201c \u2014 du landest direkt in der richtigen Einstellung. Im Reiter \u201eZugriff\u201c siehst du alle Berechtigungen auf einen Blick. Berechtigungen, die in die Bewertung einflie\u00dfen, ver\u00e4ndern deinen AppSCORE sofort.")
            addInfoHeading("Wichtig zu wissen")
            addInfoText("Diese App liest keine Inhalte, keine Nachrichten, keine Fotos. Sie pr\u00fcft nur welche Berechtigungen deine Apps haben \u2014 100% lokal auf deinem Ger\u00e4t. Nichts wird hochgeladen.")
            val infoCloseBtn = tv("\u25b2 Einklappen", 13f, col(C_ORANGE), Typeface.BOLD)
            infoCloseBtn.gravity = Gravity.CENTER
            infoCloseBtn.setPadding(0, px(14), 0, px(4))
            infoCloseBtn.setOnClickListener { infoContent.visibility = View.GONE; infoBtn.text = "Wie wird bewertet?" }
            infoContent.addView(infoCloseBtn)
            infoBtn.setOnClickListener {
                if (infoContent.visibility == View.VISIBLE) {
                    infoContent.visibility = View.GONE
                    infoBtn.text = "Wie wird bewertet?"
                } else {
                    infoContent.visibility = View.VISIBLE
                    infoBtn.text = "Wie wird bewertet? \u25b2"
                }
            }
            addView(infoBtn)
            addView(infoContent)

            addView(View(this@MainActivity).apply{lp(-1,px(1));setBackgroundColor(Color.parseColor("#30ffffff"));lpm(0,px(28),0,px(20))})
            addView(tv("von checkmeinhandy.de",12f,col("#80ffffff")).also{it.gravity=Gravity.CENTER;it.lpm(0,0,0,px(6));it.setOnClickListener{openUrl("https://checkmeinhandy.de?utm_source=appcheck")}})
            addView(tv("Digital.Gemeinsam.Gestalten. e.V.",11f,col("#60ffffff")).also{it.gravity=Gravity.CENTER;it.lpm(0,0,0,px(24));it.setOnClickListener{openUrl("https://dgg-ev.org?utm_source=appcheck")}})
        }
        sv.addView(inn); addView(sv)
    }

    private lateinit var progressBar: ProgressBar
    private lateinit var statusTv: TextView

    private fun buildScreen2(): LinearLayout = LinearLayout(this).apply {
        lp(-1,-1); orientation=LinearLayout.VERTICAL; setBackgroundColor(col(C_DARK)); gravity=Gravity.CENTER
        val p=px(32); setPadding(p,p,p,p)
        addView(tv("Deine Apps werden geprüft …",20f,col(C_ORANGE),Typeface.BOLD).also{it.gravity=Gravity.CENTER;it.lpm(0,0,0,px(24))})
        addView(tv("Das dauert nur einen Moment. Oft reicht er zum Staunen.",15f,col(C_WHITE)).also{it.gravity=Gravity.CENTER;it.lpm(0,0,0,px(28))})
        progressBar=ProgressBar(this@MainActivity,null,android.R.attr.progressBarStyleHorizontal).apply{lp(-1,px(10));lpm(0,0,0,px(20));max=100;progress=0}
        addView(progressBar)
        statusTv=tv("Installierte Apps werden erkannt …",13f,col("#99ffffff")).also{it.gravity=Gravity.CENTER;it.lpm(0,0,0,px(48))}
        addView(statusTv)
        addView(tv("Alles passiert nur auf deinem Handy. Kein Server. Kein Cloud.",12f,col("#66ffffff")).also{it.gravity=Gravity.CENTER})
    }

    private fun startProgressAnim() {
        val msgs=listOf("Scanne installierte Apps...","Pr\u00fcfe Berechtigungen...","Berechne deinen Score...","Fast fertig...")
        var p=0; var m=0
        val r=object:Runnable{ override fun run(){ if(p<=100){ progressBar.progress=p; if(m<msgs.size&&p>=(m+1)*25){statusTv.text=msgs[m];m++}; p+=3; handler.postDelayed(this,25) } } }
        handler.post(r)
    }

    private fun buildPlaceholder()=FrameLayout(this).apply{lp(-1,-1);setBackgroundColor(col(C_BG))}

    private fun buildScreen3(): FrameLayout = FrameLayout(this).apply {
        lp(-1,-1); setBackgroundColor(col(C_BG))
        val tc=FrameLayout(this@MainActivity).apply{val flp=FrameLayout.LayoutParams(-1,-1);flp.bottomMargin=px(84);layoutParams=flp}
        val scrollCheck=ScrollView(this@MainActivity).apply{layoutParams=FrameLayout.LayoutParams(-1,-1);try{addView(buildTabCheck())}catch(t:Throwable){addView(errMsg(t))}}
        val scCheck=androidx.swiperefreshlayout.widget.SwipeRefreshLayout(this@MainActivity).apply{layoutParams=FrameLayout.LayoutParams(-1,-1);setColorSchemeColors(col(C_ORANGE));addView(scrollCheck);setOnRefreshListener{isRefreshing=false;s3.visibility=View.GONE;startCheck()}}
        val scAccess=ScrollView(this@MainActivity).apply{layoutParams=FrameLayout.LayoutParams(-1,-1);visibility=View.GONE;try{addView(buildTabAccess())}catch(t:Throwable){addView(errV())}}
        val scLimits=ScrollView(this@MainActivity).apply{layoutParams=FrameLayout.LayoutParams(-1,-1);visibility=View.GONE;try{addView(buildTabLimits())}catch(t:Throwable){addView(errV())}}
        tc.addView(scCheck);tc.addView(scAccess);tc.addView(scLimits);addView(tc)
        val navBar=LinearLayout(this@MainActivity).apply{orientation=LinearLayout.HORIZONTAL;setBackgroundColor(col(C_DARK));val flp2=FrameLayout.LayoutParams(-1,px(84));flp2.gravity=Gravity.BOTTOM;layoutParams=flp2}
        val scSurvey=ScrollView(this@MainActivity).apply{layoutParams=FrameLayout.LayoutParams(-1,-1);visibility=View.GONE;try{addView(buildTabSurvey())}catch(t:Throwable){addView(errV())}}
        tc.addView(scSurvey)
        val tabs=listOf(Triple("Check",scCheck,0),Triple("Zugriff",scAccess,1),Triple("Mitwirken",scSurvey,2),Triple("Und?",scLimits,3))
        val navBtns=mutableListOf<TextView>(); val navIcons=mutableListOf<SvgIconView>()
        var refreshFabRef: View? = null
        val r=px(8).toFloat()
        fun tabRadii(i:Int):FloatArray = when(i){
            0->floatArrayOf(0f,0f,r,r,r,r,0f,0f)
            3->floatArrayOf(r,r,0f,0f,0f,0f,r,r)
            else->floatArrayOf(r,r,r,r,r,r,r,r)
        }
        fun updateNav(ai:Int){navBtns.forEachIndexed{i,t->val a=i==ai;t.setTextColor(if(a)col(C_DARK)else Color.parseColor("#aaffffff"));t.typeface=if(a)Typeface.DEFAULT_BOLD else Typeface.DEFAULT;(t.parent as? LinearLayout)?.background=if(a) GradientDrawable().apply{setColor(col(C_ORANGE));cornerRadii=tabRadii(i)} else null};navIcons.forEachIndexed{i,ic->ic.iconColor=if(i==ai)col(C_DARK)else Color.parseColor("#aaffffff");ic.invalidate()};refreshFabRef?.visibility=if(ai==0)View.VISIBLE else View.GONE}
        switchToCheck = { scCheck.visibility=View.VISIBLE;scAccess.visibility=View.GONE;scSurvey.visibility=View.GONE;scLimits.visibility=View.GONE;currentVisibleTab=0;updateNav(0);scrollCheck.scrollTo(0,0) }
        switchToAccess = { scCheck.visibility=View.GONE;scAccess.visibility=View.VISIBLE;scSurvey.visibility=View.GONE;scLimits.visibility=View.GONE;currentVisibleTab=1;updateNav(1);scAccess.scrollTo(0,0) }
        switchToSurvey = { scCheck.visibility=View.GONE;scAccess.visibility=View.GONE;scSurvey.visibility=View.VISIBLE;scLimits.visibility=View.GONE;updateNav(2);scSurvey.scrollTo(0,0) }
        switchToLimits = { scCheck.visibility=View.GONE;scAccess.visibility=View.GONE;scSurvey.visibility=View.GONE;scLimits.visibility=View.VISIBLE;updateNav(3);scLimits.scrollTo(0,0) }

        tabs.forEachIndexed{idx,(label,sc,_)->
            val iconPath=TAB_ICONS[idx]
            val iconView=SvgIconView(this@MainActivity,iconPath,if(idx==0)col(C_DARK)else Color.parseColor("#aaffffff")).apply{layoutParams=LinearLayout.LayoutParams(px(22),px(22)).also{(it as LinearLayout.LayoutParams).gravity=Gravity.CENTER_HORIZONTAL;it.bottomMargin=px(4)}}
            val btnTv=tv(label,11f,if(idx==0)col(C_DARK)else Color.parseColor("#aaffffff"),if(idx==0)Typeface.BOLD else Typeface.NORMAL).also{it.gravity=Gravity.CENTER}
            val btn=LinearLayout(this@MainActivity).apply{layoutParams=LinearLayout.LayoutParams(0,-1,1f);orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setBackgroundColor(Color.TRANSPARENT);elevation=3f*resources.displayMetrics.density;setPadding(0,px(8),0,px(6));addView(iconView);addView(btnTv);setOnClickListener{tabs.forEach{(_,s,_)->s.visibility=View.GONE};sc.visibility=View.VISIBLE;currentVisibleTab=idx;updateNav(idx)}}
            if(idx==0)btn.background=GradientDrawable().apply{setColor(col(C_ORANGE));cornerRadii=tabRadii(0)}
            navBtns.add(btnTv);navIcons.add(iconView);navBar.addView(btn)
        }
        addView(navBar)
        // Apply initial tab selection AFTER navBtns/navLines are populated
        val allScrolls = listOf(scCheck, scAccess, scSurvey, scLimits)
        val startTab = if (initialTab in allScrolls.indices) initialTab else 0
        if (startTab != 0) {
            allScrolls.forEach { it.visibility = View.GONE }
            allScrolls[startTab].visibility = View.VISIBLE
        }
        currentVisibleTab = startTab
        initialTab = 0

        // Home button (floating, top-right)
        val homeBtn = TextView(this@MainActivity)
        homeBtn.text = "\u2302"
        homeBtn.textSize = 22f
        homeBtn.setTextColor(col(C_WHITE))
        homeBtn.gravity = Gravity.CENTER
        homeBtn.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(col(C_ORANGE))
        }
        val homeBtnLp = FrameLayout.LayoutParams(px(48), px(48))
        homeBtnLp.gravity = Gravity.TOP or Gravity.END
        homeBtnLp.setMargins(0, px(16), px(16), 0)
        homeBtn.layoutParams = homeBtnLp
        homeBtn.elevation = 8f * resources.displayMetrics.density
        homeBtn.setOnClickListener { restart() }
        addView(homeBtn)

        // Font size toggle button (Aa)
        val fontBtn = TextView(this@MainActivity)
        fontBtn.text = if (fontScale > 1.1f) "Aa\u2212" else "Aa+"
        fontBtn.textSize = sp(13f)
        fontBtn.setTextColor(col(C_ORANGE))
        fontBtn.gravity = Gravity.CENTER
        fontBtn.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(col(C_WHITE))
        }
        val fontBtnLp = FrameLayout.LayoutParams(px(48), px(48))
        fontBtnLp.gravity = Gravity.TOP or Gravity.END
        fontBtnLp.setMargins(0, px(72), px(16), 0)
        fontBtn.layoutParams = fontBtnLp
        fontBtn.elevation = 8f * resources.displayMetrics.density
        fontBtn.setOnClickListener {
            fontScale = if (fontScale > 1.1f) 1.0f else 1.25f
            prefs.edit().putFloat("font_scale", fontScale).apply()
            fontBtn.text = if (fontScale > 1.1f) "Aa\u2212" else "Aa+"
            // Rebuild current screen without re-scanning
            if (s3.visibility == View.VISIBLE) {
                initialTab = currentVisibleTab
                root.removeView(s3); s3 = buildScreen3(); root.addView(s3); s3.visibility = View.VISIBLE
            }
        }
        addView(fontBtn)
        // Refresh button — white circle below home button
        val refreshFab = TextView(this@MainActivity)
        refreshFab.text = "\u21bb"
        refreshFab.textSize = 20f
        refreshFab.setTextColor(col(C_ORANGE))
        refreshFab.gravity = Gravity.CENTER
        refreshFab.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(col(C_WHITE))
        }
        val refreshFabLp = FrameLayout.LayoutParams(px(48), px(48))
        refreshFabLp.gravity = Gravity.TOP or Gravity.END
        refreshFabLp.setMargins(0, px(128), px(16), 0)
        refreshFab.layoutParams = refreshFabLp
        refreshFab.elevation = 8f * resources.displayMetrics.density
        refreshFab.setOnClickListener { s3.visibility = View.GONE; startCheck() }
        refreshFab.visibility = View.GONE
        refreshFab.tag = "refreshFab"
        addView(refreshFab)
        refreshFabRef = refreshFab
        updateNav(startTab)  // re-apply now that refreshFabRef is set
    }

    private fun errV()=tv("Fehler beim Laden.",14f,col(C_DARK)).apply{setPadding(px(16),px(16),px(16),px(16))}
    private fun errMsg(t:Throwable)=TextView(this).apply{text="Fehler: ${t.javaClass.simpleName}\n${t.message?.take(300)}";textSize=12f;setTextColor(col(C_DARK));setPadding(px(16),px(16),px(16),px(16))}

    private fun buildScoreCard(label:String, scoreVal:Int, scoreColor:Int, subLabel:String, weight:Float, marginLeft:Int, marginRight:Int): LinearLayout {
        val card = LinearLayout(this)
        card.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight).also{it.setMargins(marginLeft,0,marginRight,0)}
        card.orientation = LinearLayout.VERTICAL
        card.gravity = Gravity.CENTER
        card.background = roundRect(col(C_BG), px(10).toFloat(), scoreColor, 2f)
        card.setPadding(px(12), px(16), px(12), px(16))
        val lbl = tv(label, 10f, scoreColor, Typeface.BOLD); lbl.gravity = Gravity.CENTER
        val llm = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); llm.setMargins(0,0,0,px(6)); lbl.layoutParams = llm
        card.addView(lbl)
        val numRow = LinearLayout(this); numRow.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); numRow.gravity = Gravity.CENTER_VERTICAL
        val numTv = tv("$scoreVal", 40f, scoreColor, Typeface.BOLD); numRow.addView(numTv)
        val slashTv = tv("/100", 14f, col(C_TXTLT)); slashTv.setPadding(0, px(14), 0, 0); numRow.addView(slashTv)
        card.addView(numRow)
        val sub = tv(subLabel, 11f, col(C_TXTLT)); sub.gravity = Gravity.CENTER; val slm = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); slm.setMargins(0, px(4), 0, 0); sub.layoutParams = slm
        card.addView(sub)
        if (subLabel != "Deine Apps" && deviceDetail.isNotEmpty()) {
            val detTv = tv(deviceDetail, 9f, col(C_TXTLT))
            detTv.gravity = Gravity.CENTER
            val dtlm = LinearLayout.LayoutParams(-2,-2)
            dtlm.setMargins(0, px(3), 0, 0)
            detTv.layoutParams = dtlm
            card.addView(detTv)
        }
        return card
    }

    private fun buildTabCheck(): LinearLayout {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.layoutParams = LinearLayout.LayoutParams(-1, -2)
        layout.setPadding(0, 0, 0, px(32))
        layout.setBackgroundColor(col(C_BG))
        // header area: white background handled by wrapper below

        val h = apps.count{it.risk=="Hoch"}
        val m = apps.count{it.risk=="Mittel"}
        val l = apps.count{it.risk=="Niedrig"}

        // ── Score-Header ─────────────────────────────────────────────────────
        layout.addView(headlineWithDrawableIcon(R.drawable.icon_check_appcheck, "AppCHECK"))

        val eyebrow = tv("Dein Privacy-Level", 13f, col(C_TXTLT))
                eyebrow.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(px(20), 0, px(20), px(16)) }
        layout.addView(eyebrow)

        // Großer Score-Block
        val scoreBlock = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(px(20), px(20), px(20), px(16))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = px(12).toFloat()
                setColor(col(C_WHITE))
                setStroke(px(2), col(C_ORANGE))
            }
        }

        val scoreColor = when {
            score >= 70 -> Color.parseColor("#38a169")
            score >= 45 -> Color.parseColor("#d69e2e")
            else -> Color.parseColor("#e53e3e")
        }
        val scoreLabel = when {
            score >= 85 -> "Starker Schutz"
            score >= 70 -> "Gute Basis"
            score >= 50 -> "Luft nach oben"
            else -> "Handlungsbedarf"
        }

        // AppSCORE heading + Score label
        scoreBlock.addView(tv("AppSCORE", 11f, col("#888888"), Typeface.BOLD).also {
            it.gravity = Gravity.CENTER
            it.lpm(0, 0, 0, px(2))
        })
        scoreBlock.addView(tv(scoreLabel, 13f, scoreColor, Typeface.BOLD).also {
            it.gravity = Gravity.CENTER
            it.lpm(0, 0, 0, px(2))
        })
        // ── Kreisförmiger Score-Ring ──────────────────────────────────────
        val ringSize = px(148)
        val ringFrame = FrameLayout(this@MainActivity).apply {
            layoutParams = LinearLayout.LayoutParams(-2, ringSize).also {
                (it as LinearLayout.LayoutParams).gravity = Gravity.CENTER_HORIZONTAL
                it.setMargins(0, px(8), 0, px(8))
            }
        }
        val scoreColorFinal = scoreColor
        val scoreValFinal = score
        val ringView = object : View(this@MainActivity) {
            override fun onDraw(canvas: Canvas) {
                val cx = width / 2f; val cy = height / 2f
                val r = minOf(cx, cy) - px(10)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeCap = Paint.Cap.ROUND
                    strokeWidth = px(14).toFloat()
                }
                paint.color = Color.parseColor("#e0e0e0")
                canvas.drawArc(RectF(cx-r, cy-r, cx+r, cy+r), -90f, 360f, false, paint)
                paint.color = scoreColorFinal
                canvas.drawArc(RectF(cx-r, cy-r, cx+r, cy+r), -90f, scoreValFinal / 100f * 360f, false, paint)
            }
        }
        ringView.layoutParams = FrameLayout.LayoutParams(ringSize, ringSize)
        ringFrame.addView(ringView)
        val ringTextLayout = LinearLayout(this@MainActivity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(ringSize, ringSize)
        }
        ringTextLayout.addView(tv("$score", 44f, scoreColor, Typeface.BOLD).also { it.gravity = Gravity.CENTER })
        ringTextLayout.addView(tv("/100", 12f, col("#888888")).also { it.gravity = Gravity.CENTER })
        ringFrame.addView(ringTextLayout)
        scoreBlock.addView(ringFrame)
        scoreBlock.addView(tv("Bewertet werden App-Berechtigungen und bekannte Datensammel-Praktiken \u2014 inklusive vorinstallierter Apps.", 11f, col("#888888")).also {
            it.gravity = Gravity.CENTER
            it.lpm(0, px(2), 0, px(6))
        })

        

        val osInfo = detectDevice()


        val tip = when { h>10 -> "$h Apps haben vollen Zugriff auf Kamera, Mikrofon oder Standort."; h>3 -> "$h Apps haben vollen Zugriff auf Kamera, Mikrofon oder Standort."; h>0 -> "$h App(s) haben vollen Zugriff auf Kamera, Mikrofon oder Standort."; else -> "Guter Stand! Pr\u00fcfe trotzdem deine App-Berechtigungen regelm\u00e4\u00dfig." }
        // tip variable computed but not displayed as orange box

        

        scoreBlock.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(px(16), px(8), px(16), px(8)) }
        layout.addView(scoreBlock)

        val refreshBtn = android.widget.TextView(this)
        refreshBtn.text = "\u21bb Score aktualisieren"
        refreshBtn.textSize = sp(12f)
        refreshBtn.setTextColor(col(C_ORANGE))
        refreshBtn.gravity = Gravity.CENTER
        refreshBtn.setPadding(px(16), px(6), px(16), px(6))
        refreshBtn.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(px(16), 0, px(16), px(4)) }
        refreshBtn.setOnClickListener { s3.visibility = View.GONE; startCheck() }
        layout.addView(refreshBtn)

        // ── Motivations-Quote ──────────────────────────────────────────────────
        val quoteCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(col(C_DARK))
            setPadding(px(20), px(14), px(20), px(14))
            layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(px(16), px(4), px(16), px(4)) }
        }
        quoteCard.addView(tv("„Dein Handy läuft rund um die Uhr. Deine Apps auch.“", 14f, col(C_ORANGE), Typeface.ITALIC).also {
            it.gravity = Gravity.CENTER
        })
        layout.addView(quoteCard)

        // ── App-Liste ─────────────────────────────────────────────────────────
        fun appColorClass(app: AppInfo): Int { // 0=green, 1=amber, 2=red — must mirror buildAppCard logic
            val rp2 = app.perms.filter { PERM_MAP.containsKey(it) }
            // Same 7 categories as buildAppCard allCats
            val locPerms = setOf("android.permission.ACCESS_FINE_LOCATION","android.permission.ACCESS_COARSE_LOCATION","android.permission.ACCESS_BACKGROUND_LOCATION")
            val micPerms = setOf("android.permission.RECORD_AUDIO")
            val camPerms = setOf("android.permission.CAMERA")
            val contactPerms = setOf("android.permission.READ_CONTACTS","android.permission.WRITE_CONTACTS","android.permission.GET_ACCOUNTS")
            val calPerms = setOf("android.permission.READ_CALENDAR","android.permission.WRITE_CALENDAR")
            val mediaPerms = setOf("android.permission.READ_EXTERNAL_STORAGE","android.permission.WRITE_EXTERNAL_STORAGE","android.permission.READ_MEDIA_IMAGES","android.permission.READ_MEDIA_VIDEO","android.permission.READ_MEDIA_AUDIO")
            val phonePerms = setOf("android.permission.READ_PHONE_STATE","android.permission.CALL_PHONE","android.permission.READ_CALL_LOG","android.permission.PROCESS_OUTGOING_CALLS")
            val locGranted = locPerms.any { it in rp2 }
            val hasBgLoc = if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) locGranted
                else ("android.permission.ACCESS_BACKGROUND_LOCATION" in rp2 || try { packageManager.checkPermission("android.permission.ACCESS_BACKGROUND_LOCATION", app.pkg) == android.content.pm.PackageManager.PERMISSION_GRANTED } catch (e: Exception) { false })
            val hasCam = camPerms.any { it in rp2 }
            val hasMic = micPerms.any { it in rp2 }
            // Hintergrund = nur BG-Standort (einzige echte Dauerüberwachung)
            val hasFullBg = hasBgLoc
            // Bei Nutzung = Kamera, Mikrofon, Vordergrund-Standort, oder sensible Daten
            val hasSensitive = contactPerms.any { it in rp2 }
                || calPerms.any { it in rp2 }
                || phonePerms.any { it in rp2 }
            val hasFg = !hasFullBg && (hasCam || hasMic || hasSensitive || (locGranted && !hasBgLoc))
            return when {
                hasFullBg -> 2
                hasFg -> 1
                else -> 0
            }
        }
        val hCount = apps.count { appColorClass(it) == 2 }
        val fgC = apps.count { appColorClass(it) == 1 }
        val noC = apps.count { appColorClass(it) == 0 }
        // Kompakter Ampel-Block horizontal
        val ampelRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(px(16), px(8), px(16), px(12))
            layoutParams = LinearLayout.LayoutParams(-1, -2)
        }
        listOf(
            Triple("● $hCount Dauerzugriff", "#e53935", "Standort rund um die Uhr"),
            Triple("● $fgC Nur bei Nutzung", "#FF9800", "Nur bei Nutzung"),
            Triple("● $noC Kein Zugriff", "#43A047", "Optimal")
        ).forEachIndexed { idx, (label, color, tooltip) ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = android.view.Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                if(idx > 0) (layoutParams as LinearLayout.LayoutParams).setMargins(px(4), 0, 0, 0)
            }
            item.addView(tv(label, 11f, col(color), android.graphics.Typeface.BOLD).also { it.gravity = android.view.Gravity.CENTER })
            item.addView(tv(tooltip, 9f, col(C_TXTLT)).also { it.gravity = android.view.Gravity.CENTER; it.lpm(0, px(1), 0, 0) })
            ampelRow.addView(item)
        }
        layout.addView(ampelRow)

        // Kontext-Block: Vorinstallierte Apps vs. verbesserbar
        val sysAppCount = apps.count { it.isSystemApp }
        val sysAppDeduct = apps.filter { it.isSystemApp }.sumOf { app ->
            var d = 0
            val hasLocGranted = listOf("android.permission.ACCESS_FINE_LOCATION","android.permission.ACCESS_COARSE_LOCATION").any { app.perms.contains(it) }
            val hasBgLoc = if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) hasLocGranted
                else try { packageManager.checkPermission("android.permission.ACCESS_BACKGROUND_LOCATION", app.pkg) == android.content.pm.PackageManager.PERMISSION_GRANTED } catch (e: Exception) { false }
            if (hasBgLoc) d += 6
            val sc = app.perms.count { PERM_MAP[it]?.first == "Hoch" && it !in ALWAYS_FOREGROUND && !app.foregroundOnly.contains(it) }
            d += (sc * 3).coerceAtMost(9)
            PKG_PENALTIES[app.pkg]?.let { (pts, _) -> d -= pts }
            // System-Apps: reduzierte Bewertung (40%)
            val reduced = (d * 0.4).toInt()
            reduced.coerceAtMost(15)
        }
        if (sysAppCount > 0 && sysAppDeduct > 10) {
            val ctxCard = LinearLayout(this).apply {
                lp(-1, -2); orientation = LinearLayout.VERTICAL
                setPadding(px(16), px(12), px(16), px(12))
                val lpm = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(px(16), px(12), px(16), px(4)) }
                layoutParams = lpm
                background = roundRect(Color.parseColor("#fff8e1"), px(10).toFloat(), Color.parseColor("#ffe082"), 1f)
            }
            ctxCard.addView(tv("\uD83D\uDCF1 $sysAppDeduct Punkte gehen durch vorinstallierte Apps verloren", 13f, col(C_DARK), Typeface.BOLD).also { it.lpm(0, 0, 0, px(4)) })
            ctxCard.addView(tv("Diese Apps wurden vom Hersteller installiert und k\u00f6nnen teilweise nicht entfernt werden.", 12f, col("#6b7280")).also { it.lpm(0, 0, 0, px(8)) })
            ctxCard.addView(tv("\uD83D\uDCA1 Ein Google-freies Betriebssystem entfernt die vorinstallierten Apps komplett.", 12f, col(C_DARK)))
            layout.addView(ctxCard)
        }

        val appTitle = tv("Installierte Apps (${apps.size})", 15f, col(C_DARK), Typeface.BOLD)
        appTitle.setPadding(px(20), px(24), px(20), px(8)); layout.addView(appTitle)
        val appHint = tv("Tippe auf eine App f\u00fcr Details und Tipps und zum \u00c4ndern der jeweiligen App-Berechtigungen. Wechsle zum Tab \u201eZugriff\u201c f\u00fcr den Berechtigungs\u00fcberblick je Ger\u00e4tefunktion und zum \u00c4ndern der Berechtigungen f\u00fcr mehrere Apps. \u00c4nderungen an Berechtigungen, die Einfluss auf den Score haben, verbessern deinen Score nach erneutem Scan.", 12f, col(C_TXTLT))
        appHint.setPadding(px(20), 0, px(20), px(12)); layout.addView(appHint)

        val maxInitial = 30
        apps.take(maxInitial).forEach { try { layout.addView(buildAppCard(it)) } catch (_:Throwable) {} }
        if (apps.size > maxInitial) {
            val remaining = apps.size - maxInitial
            val moreBtn = Button(this)
            moreBtn.text = "+ $remaining weitere Apps anzeigen"
            moreBtn.textSize = sp(13f); moreBtn.setTextColor(col(C_ORANGE)); moreBtn.background = roundRect(col(C_WHITE), px(8).toFloat(), col(C_ORANGE), 1.5f)
            val mblm = LinearLayout.LayoutParams(-1, px(48)); mblm.setMargins(px(16), px(8), px(16), px(8)); moreBtn.layoutParams = mblm
            layout.addView(moreBtn)
            moreBtn.setOnClickListener {
                val idx = layout.indexOfChild(moreBtn); layout.removeView(moreBtn)
                apps.drop(maxInitial).forEachIndexed { i, app -> try { layout.addView(buildAppCard(app), idx+i) } catch (_:Throwable) {} }
            }
        }

        // ── Sofortmassnahmen ──────────────────────────────────────────────────
        // ── Schnellzugriff-Button ─────────────────────────────────────────────
        val quickBtn = LinearLayout(this)
        quickBtn.orientation = LinearLayout.HORIZONTAL
        quickBtn.gravity = Gravity.CENTER_VERTICAL
        quickBtn.background = GradientDrawable().apply { shape=GradientDrawable.RECTANGLE; cornerRadius=px(12).toFloat(); setColor(col(C_DARK)) }
        val qblm = LinearLayout.LayoutParams(-1, px(60)); qblm.setMargins(px(16), px(20), px(16), px(4)); quickBtn.layoutParams = qblm
        quickBtn.setPadding(px(20), 0, px(20), 0)
        quickBtn.elevation = 4f * resources.displayMetrics.density
        val qIcon = tv("\u26a1", 20f, col(C_ORANGE)); qIcon.setPadding(0,0,px(10),0); quickBtn.addView(qIcon)
        val qText = LinearLayout(this); qText.orientation = LinearLayout.VERTICAL; qText.layoutParams = LinearLayout.LayoutParams(0,-2,1f)
        qText.addView(tv("Schnellzugriff", 15f, col(C_WHITE), Typeface.BOLD))
        qText.addView(tv("Datenschutz-Einstellungen direkt öffnen", 11f, col("#a0a0a0")).also{val lm=LinearLayout.LayoutParams(-2,-2);lm.setMargins(0,px(2),0,0);it.layoutParams=lm})
        quickBtn.addView(qText)
        quickBtn.addView(tv("\u2192", 18f, col(C_ORANGE)).also{it.setPadding(px(8),0,0,0)})
        quickBtn.setOnClickListener { switchToAccess?.invoke() }
        layout.addView(quickBtn)

        // ── Methodik-Erklärung ────────────────────────────────────────────────
        val methodCard = LinearLayout(this)
        methodCard.orientation = LinearLayout.VERTICAL
        methodCard.background = roundRect(Color.parseColor("#edf2f7"), px(10).toFloat(), Color.parseColor("#cbd5e1"), 1.5f)
        methodCard.setPadding(px(16), px(16), px(16), px(16))
        val methodLp = LinearLayout.LayoutParams(-1, -2)
        methodLp.setMargins(px(16), px(24), px(16), 0)
        methodCard.layoutParams = methodLp

        // Collapsible header
        val methodHeaderRow = LinearLayout(this)
        methodHeaderRow.orientation = LinearLayout.HORIZONTAL
        methodHeaderRow.gravity = Gravity.CENTER_VERTICAL
        methodHeaderRow.layoutParams = LinearLayout.LayoutParams(-1, -2)
        val methodTitleTv = tv("Wie funktioniert die Bewertung?", 15f, col(C_DARK), Typeface.BOLD)
        methodTitleTv.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        val methodArrowTv = tv("\u25bc", 13f, col(C_DARK))
        methodArrowTv.setPadding(px(8), 0, 0, 0)
        methodHeaderRow.addView(methodTitleTv)
        methodHeaderRow.addView(methodArrowTv)
        methodCard.addView(methodHeaderRow)

        val methodContent = LinearLayout(this)
        methodContent.orientation = LinearLayout.VERTICAL
        methodContent.visibility = View.GONE
        methodContent.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, px(8), 0, 0) }
        methodCard.addView(methodContent)

        methodHeaderRow.setOnClickListener {
            if (methodContent.visibility == View.VISIBLE) {
                methodContent.visibility = View.GONE; methodArrowTv.text = "\u25bc"
            } else {
                methodContent.visibility = View.VISIBLE; methodArrowTv.text = "\u25b2"
            }
        }

        fun addMethodHeading(text: String, isMain: Boolean = false) {
            val tv2 = TextView(this)
            tv2.text = text
            tv2.textSize = if (isMain) sp(14f) else sp(13f)
            tv2.setTextColor(col(C_DARK))
            tv2.typeface = Typeface.DEFAULT_BOLD
            val lm2 = LinearLayout.LayoutParams(-1, -2)
            lm2.setMargins(0, if (isMain) 0 else px(12), 0, px(4))
            tv2.layoutParams = lm2
            methodContent.addView(tv2)
        }
        fun addMethodText(text: String) {
            val tv3 = TextView(this)
            tv3.text = text
            tv3.textSize = sp(12f)
            tv3.setTextColor(Color.parseColor("#555555"))
            tv3.layoutParams = LinearLayout.LayoutParams(-1, -2)
            methodContent.addView(tv3)
        }
        fun addMethodBullet(text: String) {
            val tv4 = TextView(this)
            tv4.text = "\u2022 $text"
            tv4.textSize = sp(12f)
            tv4.setTextColor(Color.parseColor("#555555"))
            val lm4 = LinearLayout.LayoutParams(-1, -2)
            lm4.setMargins(0, px(3), 0, 0)
            tv4.layoutParams = lm4
            methodContent.addView(tv4)
        }

        addMethodHeading("Womit startest du?", true)
        addMethodText("Du startest mit 100 Punkten. Dein AppSCORE zeigt, wie gut deine App-Berechtigungen und App-Auswahl aufgestellt sind \u2014 und was du direkt verbessern kannst.")

        addMethodHeading("\uD83D\uDD34 Dauerzugriff: Standort im Hintergrund (\u22126 pro App)")
        addMethodText("Wenn eine App deinen Standort dauerhaft im Hintergrund tracken darf \u2014 also auch wenn du sie nicht benutzt \u2014 ist das der gr\u00f6\u00dfte Eingriff in deine Privatsph\u00e4re.")

        addMethodHeading("\uD83D\uDFE1 Sensible Datenzugriffe (\u22123 pro Berechtigung, max. \u22129/App)")
        addMethodText("Kontakte, Anrufliste, SMS, Telefonnummer \u2014 diese Daten kann eine App jederzeit lesen, auch im Hintergrund. Deshalb kostet jede dieser Berechtigungen Punkte.")

        addMethodHeading("\uD83D\uDFE2 Kamera & Mikrofon (0 Punkte)")
        addMethodText("Android verhindert seit Version 10 systemseitig, dass Apps Kamera oder Mikrofon im Hintergrund nutzen. Deshalb kosten diese Berechtigungen keine Punkte \u2014 das ist kein Weichsp\u00fclen, sondern Android-Realit\u00e4t.")

        addMethodHeading("\u26a0 Bekannte Datensammler (\u22122 bis \u22128 pro App)")
        addMethodText("Manche Apps sammeln Daten, auch wenn du ihnen keine Berechtigungen erteilt hast. Android weist jedem Ger\u00e4t eine Werbe-ID zu \u2014 eine eindeutige Nummer, die Apps ohne Erlaubnis lesen k\u00f6nnen. Zus\u00e4tzlich k\u00f6nnen Apps Ger\u00e4tedaten abrufen: Modell, Bildschirmgr\u00f6\u00dfe, Android-Version. Diese Bewertungen basieren auf \u00f6ffentlich dokumentierten Datenschutzverst\u00f6\u00dfen der jeweiligen Anbieter.")

        addMethodHeading("\uD83D\uDCF1 Vorinstallierte Apps (reduzierte Bewertung)")
        addMethodText("Manche Apps werden vom Hersteller vorinstalliert (z.B. Google-Dienste, Chrome, YouTube). Da du diese Apps nicht selbst installiert hast und sie oft nicht entfernen kannst, flie\u00dfen ihre Punktabz\u00fcge nur zu 40\u00a0% in deinen Score ein \u2014 statt mit dem vollen Wert. So zeigt dein Score vor allem, was du selbst beeinflussen kannst.")
        addMethodHeading("Deckelung")
        addMethodText("Pro App werden maximal 15 Punkte abgezogen \u2014 egal wie viele Berechtigungen aktiv sind.")
        addMethodHeading("Was bedeutet dein AppSCORE?")
        addMethodBullet("\uD83D\uDFE2 80\u2013100: Sehr gut. Deine Berechtigungen und App-Auswahl sind gut aufgestellt.")
        addMethodBullet("\uD83D\uDFE1 50\u201379: Mittel. Es gibt Verbesserungspotenzial \u2014 pr\u00fcfe Berechtigungen und App-Alternativen.")
        addMethodBullet("\uD83D\uDD34 0\u201349: Kritisch. Mehrere Apps greifen auf sensible Daten zu oder sammeln Daten im Hintergrund.")

        addMethodHeading("Was kannst du verbessern?")
        addMethodText("Tippe im Reiter \u201eCheck\u201c auf eine App und dann auf \u201eBerechtigung \u00e4ndern\u201c \u2014 du landest direkt in der richtigen Einstellung. Im Reiter \u201eZugriff\u201c siehst du alle Berechtigungen auf einen Blick. Berechtigungen, die in die Bewertung einflie\u00dfen, ver\u00e4ndern deinen AppSCORE sofort.")

        addMethodHeading("Wichtig zu wissen")
        addMethodText("Diese App liest keine Inhalte, keine Nachrichten, keine Fotos. Sie pr\u00fcft nur welche Berechtigungen deine Apps haben \u2014 100% lokal auf deinem Ger\u00e4t. Nichts wird hochgeladen.")

        val methodCloseBtn = tv("\u25b2 Einklappen", 13f, col(C_ORANGE), Typeface.BOLD)
        methodCloseBtn.gravity = Gravity.CENTER
        methodCloseBtn.setPadding(0, px(14), 0, px(4))
        methodCloseBtn.setOnClickListener { methodContent.visibility = View.GONE; methodArrowTv.text = "\u25bc" }
        methodContent.addView(methodCloseBtn)

        layout.addView(methodCard)

        // Beispielkonfigurationen Ausklapp-Card (im Check-Tab)
        val exCard2 = LinearLayout(this)
        exCard2.orientation = LinearLayout.VERTICAL
        exCard2.background = roundRect(Color.parseColor("#edf2f7"), px(10).toFloat(), Color.parseColor("#cbd5e1"), 1.5f)
        exCard2.setPadding(px(16), px(16), px(16), px(16))
        val exLp = LinearLayout.LayoutParams(-1, -2)
        exLp.setMargins(px(16), px(12), px(16), 0)
        // spacing same as between ex and hist cards
        exCard2.layoutParams = exLp
        val exHeaderRow = LinearLayout(this).apply { lp(-1, -2); orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val exTitleTv = tv("Beispielkonfigurationen", 15f, col(C_DARK), Typeface.BOLD)
        exTitleTv.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        exHeaderRow.addView(exTitleTv)
        val exArrowTv = tv("\u25bc", 13f, col(C_DARK))
        exArrowTv.setPadding(px(8), 0, 0, 0)
        exHeaderRow.addView(exArrowTv)
        exCard2.addView(exHeaderRow)
        val exContent2 = LinearLayout(this)
        exContent2.orientation = LinearLayout.VERTICAL
        exContent2.visibility = View.GONE
        exContent2.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, px(14), 0, 0) }
        exCard2.addView(exContent2)
        exHeaderRow.setOnClickListener {
            if (exContent2.visibility == View.VISIBLE) {
                exContent2.visibility = View.GONE; exArrowTv.text = "\u25bc"
            } else {
                exContent2.visibility = View.VISIBLE; exArrowTv.text = "\u25b2"
            }
        }
        fun exProfile(score: Int, title: String, bgColor: String, borderColor: String, bullets: List<String>, fazit: String) {
            val pc = LinearLayout(this).apply {
                lp(-1, -2); orientation = LinearLayout.VERTICAL
                setPadding(px(14), px(12), px(14), px(12))
                val lm2 = LinearLayout.LayoutParams(-1, -2); lm2.setMargins(0, 0, 0, px(8)); layoutParams = lm2
                background = roundRect(Color.parseColor(bgColor), px(10).toFloat(), Color.parseColor(borderColor), 1.5f)
            }
            val ph = LinearLayout(this).apply { lp(-1, -2); orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            ph.addView(tv("$score", 28f, Color.parseColor(borderColor), Typeface.BOLD).also { it.lpm(0, 0, px(10), 0) })
            ph.addView(tv(title, 13f, col(C_DARK), Typeface.BOLD))
            pc.addView(ph.also { it.lpm(0, 0, 0, px(6)) })
            bullets.forEach { b ->
                pc.addView(tv("\u2022 $b", 11f, col("#555555")).also { it.lpm(0, 0, 0, px(2)) })
            }
            pc.addView(tv(fazit, 11f, col("#777777")).also {
                it.setTypeface(it.typeface, Typeface.ITALIC)
                it.lpm(0, px(6), 0, 0)
            })
            exContent2.addView(pc)
        }
        exProfile(35, "Standard-Android", "#fef2f2", "#e53e3e", listOf(
            "TikTok, Instagram, WhatsApp, Facebook installiert",
            "Alle Berechtigungen erlaubt",
            "Standort: immer erlaubt",
            "Vorinstallierte Apps (Bloatware) vollst\u00e4ndig aktiv"
        ), "Typisches Smartphone ohne Datenschutz-Einstellungen.")
        exProfile(65, "Bewusster Nutzer", "#fffbeb", "#d69e2e", listOf(
            "Signal statt WhatsApp oder Facebook Messenger",
            "Standort: nur bei Nutzung",
            "Chrome deaktiviert \u2192 Brave Browser",
            "Kontakte-Zugriff bei Social Media entzogen",
            "Vorinstallierte Apps: Berechtigungen eingeschr\u00e4nkt"
        ), "Gleiche Apps, aber bewusst eingestellt \u2014 ohne etwas zu deinstallieren.")
        exProfile(90, "Privacy-Setup", "#f0fff4", "#38a169", listOf(
            "Signal, Brave, OsmAnd, NewPipe, K-9 Mail",
            "Nur n\u00f6tige Berechtigungen vergeben",
            "Keine Social-Media-Apps installiert",
            "Alternatives Betriebssystem (z.\u00a0B. freifon mit GrapheneOS): ohne vorinstallierte Google-Apps"
        ), "Maximale Kontrolle \u2014 mit einem freifon erreichbar.")

        val exCloseBtn = tv("\u25b2 Einklappen", 13f, col(C_ORANGE), Typeface.BOLD)
        exCloseBtn.gravity = Gravity.CENTER
        exCloseBtn.setPadding(0, px(14), 0, px(4))
        exCloseBtn.setOnClickListener { exContent2.visibility = View.GONE; exArrowTv.text = "\u25bc" }
        exContent2.addView(exCloseBtn)

        layout.addView(exCard2)

        // Deine AppSCORE-Historie Ausklapp-Card (im Check-Tab)
        val histCard = LinearLayout(this)
        histCard.orientation = LinearLayout.VERTICAL
        histCard.background = roundRect(Color.parseColor("#edf2f7"), px(10).toFloat(), Color.parseColor("#cbd5e1"), 1.5f)
        histCard.setPadding(px(16), px(16), px(16), px(16))
        histCard.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(px(16), px(12), px(16), 0) }
        val histHeaderRow = LinearLayout(this).apply { lp(-1, -2); orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val histTitleTv = tv("Deine AppSCORE-Historie", 15f, col(C_DARK), Typeface.BOLD)
        histTitleTv.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        histHeaderRow.addView(histTitleTv)
        val histArrowTv = tv("\u25bc", 13f, col(C_DARK))
        histArrowTv.setPadding(px(8), 0, 0, 0)
        histHeaderRow.addView(histArrowTv)
        histCard.addView(histHeaderRow)
        val histContent = LinearLayout(this)
        histContent.orientation = LinearLayout.VERTICAL
        histContent.visibility = View.GONE
        histContent.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, px(14), 0, 0) }
        histCard.addView(histContent)
        histHeaderRow.setOnClickListener {
            if (histContent.visibility == View.VISIBLE) { histContent.visibility = View.GONE; histArrowTv.text = "\u25bc" }
            else { histContent.visibility = View.VISIBLE; histArrowTv.text = "\u25b2" }
        }
        // Build history content
        val hp = getSharedPreferences("appcheck_prefs", Context.MODE_PRIVATE)
        val firstScore = hp.getInt("history_first_score", -1)
        if (firstScore == -1) {
            histContent.addView(tv("Nach deinem ersten Check erscheint hier deine pers\u00f6nliche Score-Historie.", sp(13f), col(C_TXTLT)).apply { lpm(0, 0, 0, px(8)) })
        } else {
            val bestScore = hp.getInt("history_best_score", -1)
            val worstScore = hp.getInt("history_worst_score", -1)
            val firstDate = hp.getString("history_first_date", "") ?: ""
            val bestDate = hp.getString("history_best_date", "") ?: ""
            val worstDate = hp.getString("history_worst_date", "") ?: ""
            data class HistCard(val label: String, val value: Int, val date: String, val color: String, val iconRes: Int)
            val hCards = listOf(
                HistCard("Erster Check", firstScore, firstDate, C_ORANGE, R.drawable.icon_hist_erster),
                HistCard("Aktueller Score", score, "", C_DARK, R.drawable.icon_hist_aktueller),
                HistCard("Bester Score", if (bestScore == -1) firstScore else bestScore, if (bestScore == -1) firstDate else bestDate, C_GREEN, R.drawable.icon_hist_bester),
                HistCard("Schlechtester Score", if (worstScore == -1) firstScore else worstScore, if (worstScore == -1) firstDate else worstDate, C_RED, R.drawable.icon_hist_schlechtester)
            )
            fun makeHistCard2(c: HistCard, marginLeft: Int): LinearLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f).also { it.setMargins(marginLeft, 0, 0, 0) }
                background = roundRect(col(C_WHITE), px(12).toFloat())
                setPadding(px(12), px(12), px(12), px(12))
                addView(ImageView(this@MainActivity).apply {
                    setImageResource(c.iconRes); layoutParams = LinearLayout.LayoutParams(px(24), px(24)).also { it.gravity = Gravity.CENTER }; lpm(0, 0, 0, px(6))
                })
                addView(tv(c.label, sp(11f), col(C_TXTLT)).apply { gravity = Gravity.CENTER; lpm(0, 0, 0, px(4)) })
                addView(tv("${c.value}", sp(28f), col(c.color), Typeface.BOLD).apply { gravity = Gravity.CENTER })
                addView(tv(if (c.date.isEmpty()) "\u2014" else c.date, sp(10f), col(C_TXTLT)).apply { gravity = Gravity.CENTER; lpm(0, px(4), 0, 0) })
            }
            histContent.addView(LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(8)) }
                addView(makeHistCard2(hCards[0], 0)); addView(makeHistCard2(hCards[1], px(8)))
            })
            histContent.addView(LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(-1, -2)
                addView(makeHistCard2(hCards[2], 0)); addView(makeHistCard2(hCards[3], px(8)))
            })
        }
        val histCloseBtn = tv("\u25b2 Einklappen", 13f, col(C_ORANGE), Typeface.BOLD)
        histCloseBtn.gravity = Gravity.CENTER
        histCloseBtn.setPadding(0, px(14), 0, px(4))
        histCloseBtn.setOnClickListener { histContent.visibility = View.GONE; histArrowTv.text = "\u25bc" }
        histContent.addView(histCloseBtn)
        layout.addView(histCard)

                // Nächster-Schritt-Button
        val nextBtn = Button(this).apply {
            text = "Nächster Schritt \u2192"
            textSize = sp(16f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = roundRect(col(C_ORANGE), px(10).toFloat())
            lp(-1, px(60))
            lpm(px(16), px(28), px(16), px(32))
            setOnClickListener { switchToAccess?.invoke() }
        }
        layout.addView(nextBtn)

        return layout
    }

    private fun buildTabAccess(): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, px(24))
            setBackgroundColor(col(C_BG))
        }

        layout.addView(headlineWithDrawableIcon(R.drawable.icon_zugriff_app, "Welche App hat Zugriff auf welche Ger\u00e4tefunktionen?", 22f, px(20)).apply { setPadding(px(20), px(40), px(56), px(8)) })

        // Button: AppSCORE aktualisieren (full width, outline style with icon)
        val btnUpdateFull = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            setPadding(px(12), px(12), px(16), px(12))
            background = GradientDrawable().apply { setColor(col(C_WHITE)); cornerRadius = px(8).toFloat(); setStroke(px(1), col(C_BORDER)) }
            layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(px(20), px(16), px(20), px(12)) }
            addView(ImageView(this@MainActivity).apply {
                setImageResource(R.drawable.icon_btn_refresh); layoutParams = LinearLayout.LayoutParams(px(18), px(18)).also { it.setMargins(0, 0, px(8), 0) }
            })
            addView(tv("AppSCORE aktualisieren", 13f, col(C_DARK), Typeface.BOLD))
            setOnClickListener {
                s3.visibility = View.GONE; startCheck()
            }
        }
        layout.addView(btnUpdateFull)

        // Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(col(C_BG))
            setPadding(px(20), 0, px(20), px(20))
        }
        
        layout.addView(header)

        // Permission groups data
        data class PermGroup(val label: String, val abbr: String, val perms: List<String>)
        val permGroups = listOf(
            PermGroup("Standort", "ST", listOf("android.permission.ACCESS_FINE_LOCATION","android.permission.ACCESS_COARSE_LOCATION","android.permission.ACCESS_BACKGROUND_LOCATION")),
            PermGroup("Mikrofon", "MI", listOf("android.permission.RECORD_AUDIO")),
            PermGroup("Kamera", "KA", listOf("android.permission.CAMERA")),
            PermGroup("Kontakte", "KO", listOf("android.permission.READ_CONTACTS","android.permission.WRITE_CONTACTS","android.permission.GET_ACCOUNTS")),
            PermGroup("Kalender", "KL", listOf("android.permission.READ_CALENDAR","android.permission.WRITE_CALENDAR")),
            PermGroup("Medien", "ME", listOf("android.permission.READ_EXTERNAL_STORAGE","android.permission.WRITE_EXTERNAL_STORAGE","android.permission.READ_MEDIA_IMAGES","android.permission.READ_MEDIA_VIDEO","android.permission.READ_MEDIA_AUDIO")),
            PermGroup("Telefon", "TE", listOf("android.permission.READ_PHONE_STATE","android.permission.CALL_PHONE","android.permission.READ_CALL_LOG","android.permission.PROCESS_OUTGOING_CALLS")),
        )

        // Content area
        val contentArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(-1, -2)
        }

        // Chip + content builder
        val chips = mutableListOf<LinearLayout>()

        fun buildGroupContent(group: PermGroup): LinearLayout {
            val gl = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(px(16), px(12), px(16), px(8))
            }

            data class AppEntry(val app: AppInfo, val status: String)

            val entries = mutableListOf<AppEntry>()
            if (group.perms.isEmpty()) {
                // "Alle" group: show all apps with any permission
                for (app in apps) {
                    when {
                        app.perms.isNotEmpty() && app.foregroundOnly.containsAll(app.perms) -> entries.add(AppEntry(app, "foreground"))
                        app.perms.isNotEmpty() -> entries.add(AppEntry(app, "always"))
                        // denied: don't show in Zugriff-Tab (no active access = not relevant here)
                    }
                }
            } else {
                for (app in apps) {
                    val grantedMatch = app.perms.filter { it in group.perms }
                    val fgMatch = app.foregroundOnly.filter { it in group.perms }
                    val requestedMatch = app.requestedPerms.filter { it in group.perms }

                    when {
                        grantedMatch.isNotEmpty() && fgMatch.containsAll(grantedMatch) -> entries.add(AppEntry(app, "foreground"))
                        grantedMatch.isNotEmpty() -> entries.add(AppEntry(app, "always"))
                        // denied match: don't show in Zugriff-Tab
                    }
                }
            }

            val sorted = entries.sortedBy { when(it.status) { "always" -> 0; "foreground" -> 1; else -> 2 } }

            if (sorted.isEmpty()) {
                gl.addView(tv("Keine Apps mit dieser Berechtigung gefunden.", 13f, col("#888888")).also {
                    it.setPadding(0, px(16), 0, px(16))
                })
                return gl
            }

            for (entry in sorted) {
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    background = roundRect(col(C_WHITE), px(8).toFloat(), Color.parseColor("#e2e8f0"), 1f)
                    setPadding(px(14), px(12), px(14), px(12))
                    layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(8)) }
                }

                val isLocCat = group.abbr == "ST"
                val statusColor = when {
                    entry.status == "always" && isLocCat -> Color.parseColor("#e53e3e")
                    entry.status == "always" -> Color.parseColor("#d69e2e")
                    entry.status == "foreground" -> Color.parseColor("#d69e2e")
                    else -> Color.parseColor("#38a169")
                }
                val dot = View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(px(6), px(40)).also { it.setMargins(0, 0, px(12), 0) }
                    background = GradientDrawable().apply { shape = GradientDrawable.RECTANGLE; setColor(statusColor); cornerRadius = px(3).toFloat() }
                }
                row.addView(dot)

                val infoCol = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                }
                infoCol.addView(tv(entry.app.name, 13f, col(C_DARK), Typeface.BOLD))
                val statusLabel = when {
                    entry.status == "always" && isLocCat -> "\uD83D\uDD34 Hintergrund-Zugriff"
                    entry.status == "always" -> "\uD83D\uDFE1 Zugriff gew\u00e4hrt"
                    entry.status == "foreground" -> "\uD83D\uDFE1 Zugriff gew\u00e4hrt"
                    else -> "\u25cf Kein Zugriff"
                }
                infoCol.addView(tv(statusLabel, 11f, col("#555555")).also { it.lpm(0, px(2), 0, 0) })
                row.addView(infoCol)

                val settingsBtn = tv("Berechtigungen \u00e4ndern \u2192", 11f, col(C_ORANGE), Typeface.BOLD).apply {
                    setPadding(px(10), px(6), px(10), px(6))
                    background = roundRect(Color.parseColor("#fff3e0"), px(6).toFloat())
                    setOnClickListener {
                        returnedFromSettings = true
                        try {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", entry.app.pkg, null)
                            }
                            startActivity(intent)
                            android.widget.Toast.makeText(this@MainActivity, "Einstellungen \u2192 Berechtigungen \u2192 ${group.label}", android.widget.Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            startActivity(Intent(Settings.ACTION_SETTINGS))
                        }
                    }
                }
                row.addView(settingsBtn)
                gl.addView(row)
            }
            return gl
        }

        fun setChipColors(chip: LinearLayout, active: Boolean) {
            chip.background = GradientDrawable().apply {
                setColor(Color.parseColor("#4A4949"))
                cornerRadius = px(10).toFloat()
                if(active) setStroke(px(3), col(C_ORANGE))
            }
            val circle = chip.getChildAt(0) as? LinearLayout
            circle?.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(if(active) col(C_ORANGE) else Color.parseColor("#4A4949"))
            }
            val iv = circle?.getChildAt(0) as? android.widget.ImageView
            if(iv != null) {
                val size = px(48)
                val iconSize = (size * 0.72).toInt()
                val abbr = chip.tag as? String ?: ""
                val accentColor = if(active) android.graphics.Color.parseColor("#4A4949") else android.graphics.Color.parseColor("#F5A623")
                if(abbr.isNotEmpty()) iv.setImageBitmap(loadIconRes(abbr, active) ?: drawIconFallback(abbr, iconSize, accentColor))
            }
            val labelTv = chip.getChildAt(1) as? TextView
            labelTv?.setTextColor(if(active) col(C_ORANGE) else col(C_WHITE))
        }

        fun selectChip(idx: Int) {
            chips.forEachIndexed { i, chip -> setChipColors(chip, i == idx) }
            contentArea.removeAllViews()
            contentArea.addView(buildGroupContent(permGroups[idx]))
        }

        val gridContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(col(C_BG))
            setPadding(px(12), px(8), px(12), px(12))
            layoutParams = LinearLayout.LayoutParams(-1, -2)
        }

        fun makeRow(vararg idxs: Int?): LinearLayout {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(-1,-2).also{it.setMargins(0,0,0,px(4))}
            }
            idxs.forEachIndexed { pos, idx ->
                if (idx != null && idx < permGroups.size) {
                    val g = permGroups[idx]
                    val card = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                        layoutParams = LinearLayout.LayoutParams(0,px(80),1f).also{if(pos>0)it.setMargins(px(4),0,0,0)}
                        background = roundRect(Color.parseColor("#4A4949"), px(10).toFloat())
                        setPadding(px(4),px(8),px(4),px(8))
                        setOnClickListener { selectChip(idx) }
                    }
                    card.addView(makeCircleIcon(g.abbr, false))
                    card.addView(tv(g.label, 8f, col(C_WHITE), Typeface.BOLD).also{it.gravity=Gravity.CENTER;it.lpm(px(2),px(2),px(2),0);it.textAlignment=android.view.View.TEXT_ALIGNMENT_CENTER;it.maxLines=2;it.isSingleLine=false;it.ellipsize=null})
                    card.tag = g.abbr
                    chips.add(card)
                    row.addView(card)
                } else {
                    val empty = View(this).apply { layoutParams=LinearLayout.LayoutParams(0,px(80),1f).also{if(pos>0)it.setMargins(px(4),0,0,0)} }
                    row.addView(empty)
                }
            }
            return row
        }
        gridContainer.addView(makeRow(0,1,2,3))
        gridContainer.addView(makeRow(4,5,6,7))
        layout.addView(gridContainer)
        val accessHint = tv(
            "Tippe \u2018Berechtigungen \u00e4ndern\u2019 um direkt zu den App-Berechtigungen zu springen.",
            13f, col(C_TXTLT)
        ).also {
            it.setPadding(px(20), px(8), px(20), px(8))
        }
        layout.addView(accessHint)
        layout.addView(contentArea)

        // Nächster Schritt Button (gleich wie Check-Tab)
        val nextStepBtn = Button(this).apply {
            text = "N\u00e4chster Schritt \u2192"
            textSize = sp(16f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = roundRect(col(C_ORANGE), px(10).toFloat())
            lp(-1, px(60))
            lpm(px(16), px(28), px(16), px(32))
            setOnClickListener {
                initialTab = 2
                if (s3.visibility == View.VISIBLE) {
                    root.removeView(s3); s3 = buildScreen3(); root.addView(s3); s3.visibility = View.VISIBLE
                }
            }
        }
        layout.addView(nextStepBtn)

        selectChip(0)

        return layout
    }

    private fun buildSettingCard(title:String,desc:String,action:String):LinearLayout=LinearLayout(this).apply{
        lp(-1,-2);orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;background=roundRect(col(C_WHITE),px(8).toFloat());setPadding(px(14),px(14),px(14),px(14));lpm(0,0,0,px(8));elevation=1f*resources.displayMetrics.density
        val tc=LinearLayout(this@MainActivity).apply{layoutParams=LinearLayout.LayoutParams(0,-2,1f);orientation=LinearLayout.VERTICAL;addView(tv(title,14f,col(C_DARK),Typeface.BOLD));addView(tv(desc,12f,col(C_TXTLT)).also{it.lpm(0,px(4),0,0)})}
        addView(tc);addView(tv("\u203a",22f,col(C_ORANGE)).also{it.setPadding(px(10),0,0,0)})
        setOnClickListener{returnedFromSettings = true; try{startActivity(Intent(action)); android.widget.Toast.makeText(this@MainActivity, "Einstellung gespeichert? Einfach zurück tippen.", android.widget.Toast.LENGTH_LONG).show()}catch(e:Exception){try{startActivity(Intent(Settings.ACTION_SETTINGS))}catch(_:Exception){}}}
    }

    private fun updateScoreHistory(newScore: Int) {
        val p = getSharedPreferences("appcheck_prefs", Context.MODE_PRIVATE)
        val sdf = java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.GERMANY)
        val today = sdf.format(java.util.Date())
        val ed = p.edit()
        if (p.getInt("history_first_score", -1) == -1) { ed.putInt("history_first_score", newScore); ed.putString("history_first_date", today) }
        val best = p.getInt("history_best_score", -1)
        if (best == -1 || newScore > best) { ed.putInt("history_best_score", newScore); ed.putString("history_best_date", today) }
        val worst = p.getInt("history_worst_score", -1)
        if (worst == -1 || newScore < worst) { ed.putInt("history_worst_score", newScore); ed.putString("history_worst_date", today) }
        ed.apply()
    }

    private fun buildTabLimits(): LinearLayout = LinearLayout(this).apply {
        lp(-1,-2); orientation=LinearLayout.VERTICAL; setBackgroundColor(col(C_BG)); setPadding(px(16),0,px(16),px(32))



        // Bereich 1: Was du bereits erreicht hast
        addView(headlineWithDrawableIcon(R.drawable.icon_und_erreicht, "Was du bereits erreicht hast", leftPad = px(4)).apply { setPadding(px(4), px(40), px(56), px(8)) })
        listOf(
            Pair("Du hast deine Privatsph\u00e4re auf deinem\nSmartphone als wichtig erkannt.", false),
            Pair("Du hast deinen AppSCORE gecheckt und deine Privacy-Einstellungen optimiert.", false),
            Pair("Du hast deinen Score mit Freunden geteilt und sie sensibilisiert.", false),
            Pair("Ihr habt gemeinsam im Freundeskreis euren AppSCORE verbessert.", false),
            Pair("Du ahnst, dass es im Smartphone selbst Komponenten gibt, auf die du keinen Einfluss hast.", true)
        ).forEachIndexed { idx, (text, isOrange) ->
            val borderColor = if (isOrange) col(C_ORANGE) else col(C_GREEN)
            addView(LinearLayout(this@MainActivity).apply {
                lp(-1,-2); orientation=LinearLayout.HORIZONTAL; background=leftBorderBg(borderColor)
                setPadding(px(16),px(12),px(16),px(12)); lpm(0,0,0,px(8))
                gravity=Gravity.CENTER_VERTICAL
                addView(tv("${idx+1}", 13f, borderColor, Typeface.BOLD).also { it.lpm(0,0,px(10),0) })
                addView(tv(text, 13f, col(C_DARK)))
            })
        }

        // Bereich 2: Was kannst du nicht beeinflussen
        addView(View(this@MainActivity).apply{lp(-1,px(1));setBackgroundColor(col(C_BORDER));lpm(0,px(16),0,px(16))})
        addView(headlineWithDrawableIcon(R.drawable.icon_und_entzogen, "Was kannst du nicht beeinflussen", leftPad = px(4)).apply { setPadding(px(4), px(40), px(56), px(8)) })
        addView(tv("Es gibt Bereiche in deinem Smartphone, die sich nicht \u00fcber App-Einstellungen kontrollieren lassen. Es ist eine Designentscheidung der Hersteller.", 13f, col(C_TXTLT)).also{it.lpm(px(4),0,px(4),px(12))})
        listOf(
            Triple("Betriebssystem","Auf Standard-Android laufen Google-Dienste als privilegierte System-Apps, die du nicht vollst\u00e4ndig abschalten kannst. Alternativen wie GrapheneOS oder LineageOS k\u00f6nnen das \u00e4ndern \u2014 aber nicht jedes Ger\u00e4t l\u00e4sst das zu.",col(C_ORANGE)),
            Triple("Ger\u00e4tehersteller / OEM","Hersteller installieren Apps und Dienste vor, die du weder vollst\u00e4ndig entfernen noch kontrollieren kannst. Das gilt unabh\u00e4ngig davon, welche Apps du selbst installierst.",col(C_RED)),
            Triple("Bootloader / Low-Level-Firmware","Was beim Einschalten vor dem Betriebssystem ausgef\u00fchrt wird, liegt vollst\u00e4ndig in Herstellerhand. Manche Ger\u00e4te erlauben das Entsperren des Bootloaders \u2014 die meisten nicht.",col(C_RED)),
            Triple("Baseband-Prozessor / Modem","Der Chip f\u00fcr deine Mobilfunkverbindung l\u00e4uft auf eigener, nicht einsehbarer Firmware. Du hast keinen Einblick \u2014 und keine Kontrolle dar\u00fcber, was er sendet.",col(C_RED)),
            Triple("Firmware- & Update-Infrastruktur","Du bist abh\u00e4ngig davon, dass dein Hersteller Sicherheitsupdates liefert \u2014 und wie lange. Ger\u00e4te ohne aktive Updates sind dauerhaft angreifbar.",col(C_ORANGE)),
            Triple("Chip- / SoC-Hersteller","Der Prozessor deines Smartphones kommt meist von Qualcomm oder MediaTek. Teile der Chip-Firmware sind propriet\u00e4r und k\u00f6nnen nicht unabh\u00e4ngig gepr\u00fcft werden.",col(C_ORANGE))
        ).forEach { (title, desc, borderColor) ->
            val itemCard = LinearLayout(this@MainActivity)
            itemCard.lp(-1,-2); itemCard.orientation=LinearLayout.VERTICAL
            itemCard.background=leftBorderBg(borderColor)
            itemCard.setPadding(px(16),px(14),px(16),px(14)); itemCard.lpm(0,0,0,px(10))
            val hdr = LinearLayout(this@MainActivity).apply{
                lp(-1,-2); orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL
            }
            hdr.addView(View(this@MainActivity).apply{
                layoutParams=LinearLayout.LayoutParams(px(8),px(8)).also{it.setMargins(0,0,px(10),0)}
                background=roundRect(borderColor,px(4).toFloat())
            })
            hdr.addView(tv(title,14f,col(C_DARK),Typeface.BOLD).also{it.layoutParams=LinearLayout.LayoutParams(0,-2,1f)})
            val chevron = tv("\u25be",16f,col(C_TXTLT)).also{it.setPadding(px(8),0,0,0)}
            hdr.addView(chevron)
            itemCard.addView(hdr)
            val descView = tv(desc,13f,col(C_TXTLT)).also{
                it.layoutParams=LinearLayout.LayoutParams(-1,-2).also{lp->lp.setMargins(0,px(8),0,0)}
                it.visibility=View.GONE
            }
            itemCard.addView(descView)
            var expanded = false
            hdr.setOnClickListener {
                expanded = !expanded
                descView.visibility = if (expanded) View.VISIBLE else View.GONE
                chevron.text = if (expanded) "\u25b4" else "\u25be"
            }
            addView(itemCard)
        }



        // Bereich 3: Und jetzt?
        addView(View(this@MainActivity).apply{lp(-1,px(2));setBackgroundColor(col(C_BORDER));lpm(0,px(24),0,px(20))})
        val infoLayout = buildTabInfo()
        infoLayout.setPadding(0,0,0,0)
        addView(infoLayout)

        // Bereich 4: Rechtliches
        addView(View(this@MainActivity).apply{lp(-1,px(2));setBackgroundColor(col(C_BORDER));lpm(0,px(24),0,px(20))})
        addView(tv("Rechtliches",12f,col(C_TXTLT),Typeface.BOLD).also{it.gravity=Gravity.CENTER;it.lp(-1,-2)})
        addView(LinearLayout(this@MainActivity).apply{
            lp(-1,-2);orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER
            val legalLp=LinearLayout.LayoutParams(-1,-2);legalLp.setMargins(0,px(8),0,px(16));layoutParams=legalLp
            val impBtn=tv("Impressum",11f,col(C_ORANGE));impBtn.setPadding(px(12),0,px(12),0)
            impBtn.setOnClickListener{openUrl("https://dgg-ev.org/impressum?utm_source=appcheck")}
            val datBtn=tv("Datenschutz",11f,col(C_ORANGE));datBtn.setPadding(px(12),0,px(12),0)
            datBtn.setOnClickListener{openUrl("https://dgg-ev.org/datenschutz?utm_source=appcheck")}
            addView(impBtn);addView(tv(" \u00b7 ",11f,col(C_TXTLT)));addView(datBtn)
        })
        addView(tv("AppCHECK von checkmeinhandy.de",11f,col(C_TXTLT)).also{it.gravity=Gravity.CENTER;it.lp(-1,-2);it.lpm(0,px(8),0,px(4))})
        addView(tv("Digital.Gemeinsam.Gestalten. e.V.",11f,col(C_TXTLT)).also{it.gravity=Gravity.CENTER;it.lp(-1,-2)})
    }
    private fun buildTabInfo(): LinearLayout = LinearLayout(this).apply {
        lp(-1,-2); orientation=LinearLayout.VERTICAL; setBackgroundColor(col(C_BG)); setPadding(px(16),px(24),px(16),px(32))
        addView(headlineWithDrawableIcon(R.drawable.icon_mitwirken_score, "Deine n\u00e4chsten Schritte", leftPad = px(4)).apply { setPadding(px(4), px(40), px(56), px(8)) })
        addView(tv("Dein Smartphone ist nur der Anfang. Was dahinter liegt, ver\u00e4ndert alles.",14f,col(C_TXTLT)).also{it.lpm(px(4),0,px(4),px(16))})
        // Schritt 1: AppCHECK (erledigt)
        addView(LinearLayout(this@MainActivity).apply{lp(-1,-2);orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;background=roundRect(col(C_WHITE),px(8).toFloat());setPadding(px(16),px(14),px(16),px(14));lpm(0,0,0,px(8));elevation=2f*resources.displayMetrics.density;val c2=LinearLayout(this@MainActivity).apply{layoutParams=LinearLayout.LayoutParams(0,-2,1f);orientation=LinearLayout.VERTICAL;addView(tv("Schritt 1: AppCHECK",14f,col(C_DARK),Typeface.BOLD));addView(tv("Du hast hingeschaut \u2013 und das Wichtigste getan: angefangen. Dein AppSCORE zeigt dir, wo du stehst. Die n\u00e4chsten Schritte zeigen dir, wie weit du gehen kannst.",12f,col(C_TXTLT)).also{it.lpm(0,px(3),0,0)})};addView(c2);addView(tv("\u2713",16f,col(C_GREEN)).also{it.setPadding(px(12),0,0,0)})})
        // Schritt 2: CMH (orange hervorgehoben)
        addView(LinearLayout(this@MainActivity).apply{
            lp(-1,-2);orientation=LinearLayout.VERTICAL;background=roundRect(col(C_ORANGE),px(12).toFloat());setPadding(px(20),px(20),px(20),px(20));lpm(0,0,0,px(16))
            addView(tv("Schritt 2: Mach den PhoneCHECK",17f,col(C_WHITE),Typeface.BOLD).also{it.lpm(0,0,0,px(6))})
            addView(tv("checkmeinhandy.de analysiert deine Hardware und dein Betriebssystem \u2014 was unter der Oberfl\u00e4che deines Smartphones arbeitet.",13f,col("#ccffffff")).also{it.lpm(0,0,0,px(16))})
            addView(Button(this@MainActivity).apply{text="Zu checkmeinhandy.de \u2192";textSize=15f;setTextColor(col(C_ORANGE));background=roundRect(col(C_WHITE),px(8).toFloat());layoutParams=LinearLayout.LayoutParams(-1,px(52));setOnClickListener{openUrl("https://checkmeinhandy.de?utm_source=appcheck")}})
        })
        // Helper for step cards
        fun stepCard(t:String,d:String,u:String){addView(LinearLayout(this@MainActivity).apply{lp(-1,-2);orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;background=roundRect(col(C_WHITE),px(8).toFloat());setPadding(px(16),px(14),px(16),px(14));lpm(0,0,0,px(8));elevation=2f*resources.displayMetrics.density;val c2=LinearLayout(this@MainActivity).apply{layoutParams=LinearLayout.LayoutParams(0,-2,1f);orientation=LinearLayout.VERTICAL;addView(tv(t,14f,col(C_DARK),Typeface.BOLD));addView(tv(d,12f,col(C_TXTLT)).also{it.lpm(0,px(3),0,0)})};addView(c2);addView(tv("\u2192",16f,col(C_ORANGE)).also{it.setPadding(px(12),0,0,0)});setOnClickListener{openUrl(u)}})}
        // Schritte 3-4
        stepCard("Schritt 3: port9.info","Die Community rund ums selbstbestimmte Smartphone. Austauschen, lernen, mitgestalten.","https://port9.info?utm_source=appcheck")
        stepCard("Schritt 4: Initiative FREI VON","Was ein wirklich selbstbestimmtes Smartphone leisten muss.","https://initiative-frei-von.de?utm_source=appcheck")
        // Schritt 5: Deine Stimme z\u00e4hlt (hervorgehobene Kachel mit Umfrage)
        addView(LinearLayout(this@MainActivity).apply {
            lp(-1,-2); orientation=LinearLayout.VERTICAL
            background = roundRect(Color.parseColor("#FFF3E0"), px(12).toFloat(), col(C_ORANGE), 1.5f)
            setPadding(px(20), px(20), px(20), px(20)); lpm(0, 0, 0, px(8))
            addView(tv("Schritt 5: Deine Stimme z\u00e4hlt", 17f, col(C_DARK), Typeface.BOLD).also { it.lpm(0, 0, 0, px(6)) })
            addView(tv("Privacy-Phones werden nur zur Realit\u00e4t, wenn genug Menschen zeigen: Ich will das. Wir sammeln Stimmen \u2014 anonym, einmalig, wirkungsvoll \u2014 und bringen sie direkt zu den Herstellern.", 13f, col(C_TXTLT)).also { it.lpm(0, 0, 0, px(14)) })
            val s5CounterOuter = LinearLayout(this@MainActivity).apply { gravity = Gravity.CENTER; layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(14)) } }
            val s5Pill = LinearLayout(this@MainActivity).apply { background = roundRect(col(C_DARK), px(20).toFloat()); setPadding(px(16), px(10), px(16), px(10)); gravity = Gravity.CENTER_VERTICAL; layoutParams = LinearLayout.LayoutParams(-2, -2) }
            s5Pill.addView(View(this@MainActivity).apply { background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(col(C_GREEN)) }; layoutParams = LinearLayout.LayoutParams(px(8), px(8)).also { it.setMargins(0, 0, px(8), 0) } })
            val s5Tv = tv("\u2026 Menschen haben bereits teilgenommen", 13f, col(C_WHITE)).apply { layoutParams = LinearLayout.LayoutParams(-2, -2) }
            s5Pill.addView(s5Tv); s5CounterOuter.addView(s5Pill); addView(s5CounterOuter)
            Thread {
                try {
                    val url = java.net.URL("https://mitwirken.initiative-frei-von.de/api/results-ifv.php")
                    val conn = url.openConnection() as java.net.HttpURLConnection
                    conn.connectTimeout = 5000; conn.readTimeout = 5000
                    val response = conn.inputStream.bufferedReader().readText()
                    conn.disconnect()
                    val match = Regex(""""total"\s*:\s*(\d+)""").find(response)
                    val total = match?.groupValues?.get(1)?.toIntOrNull()
                    if (total != null) handler.post { s5Tv.text = "$total Menschen haben bereits teilgenommen" }
                } catch (_: Exception) { handler.post { s5CounterOuter.visibility = View.GONE } }
            }.start()
            addView(Button(this@MainActivity).apply { text = "An der Umfrage teilnehmen \u2192"; textSize = 15f; typeface = Typeface.DEFAULT_BOLD; setTextColor(col(C_WHITE)); background = roundRect(col(C_ORANGE), px(8).toFloat()); layoutParams = LinearLayout.LayoutParams(-1, px(52)).also { it.setMargins(0, 0, 0, px(6)) }; setOnClickListener { openUrl("https://mitwirken.initiative-frei-von.de?utm_source=appcheck") } })
            addView(tv("Anonym & datenschutzkonform. Keine pers\u00f6nlichen Daten.", 11f, col(C_TXTLT)).also { it.gravity = Gravity.CENTER })
        })
        // Schritt 6 + DGG
        stepCard("Schritt 6: freifon.shop","Privacy-Smartphones fix & fertig eingerichtet \u2014 GrapheneOS, LineageOS und mehr.","https://freifon.shop?utm_source=appcheck")
        stepCard("Digital.Gemeinsam.Gestalten. e.V.","Der Verein hinter checkmeinhandy.de, appcheck und Initiative FREI VON.","https://dgg-ev.org?utm_source=appcheck")
    }

    private fun buildAppCard(app: AppInfo): LinearLayout {
        val rp = app.perms.filter { PERM_MAP.containsKey(it) }
        val locationPerms = listOf("android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION")
        val hasLocationGranted = locationPerms.any { it in rp }
        val hasBackgroundLoc = if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
            // Android < 10: binary permissions, granted location = full access
            hasLocationGranted
        } else {
            // Android 10+: check for explicit background permission
            "android.permission.ACCESS_BACKGROUND_LOCATION" in rp ||
                try { packageManager.checkPermission("android.permission.ACCESS_BACKGROUND_LOCATION", app.pkg) == android.content.pm.PackageManager.PERMISSION_GRANTED } catch (e: Exception) { false }
        }

        val allCats = listOf(
            "Standort" to listOf("android.permission.ACCESS_FINE_LOCATION","android.permission.ACCESS_COARSE_LOCATION","android.permission.ACCESS_BACKGROUND_LOCATION"),
            "Mikrofon" to listOf("android.permission.RECORD_AUDIO"),
            "Kamera" to listOf("android.permission.CAMERA"),
            "Kontakte" to listOf("android.permission.READ_CONTACTS","android.permission.WRITE_CONTACTS","android.permission.GET_ACCOUNTS"),
            "Kalender" to listOf("android.permission.READ_CALENDAR","android.permission.WRITE_CALENDAR"),
            "Medien" to listOf("android.permission.READ_EXTERNAL_STORAGE","android.permission.WRITE_EXTERNAL_STORAGE","android.permission.READ_MEDIA_IMAGES","android.permission.READ_MEDIA_VIDEO","android.permission.READ_MEDIA_AUDIO"),
            "Telefon" to listOf("android.permission.READ_PHONE_STATE","android.permission.CALL_PHONE","android.permission.READ_CALL_LOG","android.permission.PROCESS_OUTGOING_CALLS")
        )

        // Classify each category
        val fullAccessCats = mutableListOf<String>()  // red
        val inUseCats = mutableListOf<String>()        // orange
        val noAccessCats = mutableListOf<String>()     // green

        // Permissions that are ALWAYS available in background (no system restriction)
        val alwaysBackgroundCats = setOf("Kontakte", "Kalender", "Medien", "Telefon")

        for ((catName, catPerms) in allCats) {
            val granted = catPerms.any { it in rp }
            when {
                !granted -> noAccessCats.add(catName)
                catName == "Standort" && hasBackgroundLoc -> fullAccessCats.add(catName) // explicit background
                catName == "Standort" -> inUseCats.add(catName) // foreground location (Android 10+)
                catName in alwaysBackgroundCats -> fullAccessCats.add(catName) // always background-accessible
                android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.P -> fullAccessCats.add(catName) // Android 8: no system foreground restriction for camera/mic
                else -> inUseCats.add(catName) // Camera, Mic on Android 9+: system-enforced foreground
            }
        }

        // Punktabzug pro App — dreistufig
        // Stufe 1: BG-Standort
        val hasLocInCard = listOf("android.permission.ACCESS_FINE_LOCATION","android.permission.ACCESS_COARSE_LOCATION").any { it in rp }
        val hasBgLocInCard = if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) hasLocInCard
            else ("android.permission.ACCESS_BACKGROUND_LOCATION" in rp || try { packageManager.checkPermission("android.permission.ACCESS_BACKGROUND_LOCATION", app.pkg) == android.content.pm.PackageManager.PERMISSION_GRANTED } catch (e: Exception) { false })
        val locDeduct = if (hasBgLocInCard) 6 else 0
        // Stufe 2: Sensible Datenzugriffe (-3 each, cap -9)
        val sensitiveCount = app.perms.count { PERM_MAP[it]?.first == "Hoch" && it !in ALWAYS_FOREGROUND && !app.foregroundOnly.contains(it) }
        val sensitiveDeduct = (sensitiveCount * 3).coerceAtMost(9)
        // PKG_PENALTY
        val pkgDeduct = -(PKG_PENALTIES[app.pkg]?.first ?: 0)
        val rawDeduct = (locDeduct + sensitiveDeduct + pkgDeduct)
        // System-Apps: reduzierte Bewertung (40%)
        val totalDeduct = if (app.isSystemApp) ((rawDeduct * 0.4).toInt()).coerceAtMost(15) else rawDeduct.coerceAtMost(15)

        // Dot color — basiert auf tatsächlichem Punktabzug
        val dotColor = when {
            totalDeduct > 6 -> Color.parseColor("#e53e3e")     // rot: >6 Punkte Abzug
            totalDeduct > 0 -> Color.parseColor("#d69e2e")     // orange: 1-6 Punkte Abzug
            fullAccessCats.isNotEmpty() -> Color.parseColor("#d69e2e") // orange: Vollzugriff aber kein Scoring-Abzug
            else -> Color.parseColor("#38a169")                // grün: kein Abzug
        }

        // Assessment text
        val assessText = when {
            app.trusted -> "Open Source — der Code ist öffentlich einsehbar und überprüfbar."
            fullAccessCats.isNotEmpty() && totalDeduct > 0 -> "Sensible Berechtigungen aktiv — prüfe in den Einstellungen, ob alles notwendig ist."
            inUseCats.isNotEmpty() -> "Zugriff nur bei aktiver Nutzung. Solange du die App bewusst öffnest, behältst du die Kontrolle."
            else -> "Kein Zugriff auf Kamera, Mikrofon oder Standort. Sieht gut aus."
        }

        val card = card()
        val inn = LinearLayout(this).apply {
            lp(-1, -2); orientation = LinearLayout.VERTICAL
            setPadding(px(16), px(12), px(16), px(12))
        }

        // Header row
        val hdr = LinearLayout(this).apply { lp(-1, -2); orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        hdr.addView(View(this).apply {
            val sz = px(12)
            layoutParams = LinearLayout.LayoutParams(sz, sz).also { it.setMargins(0, 0, px(10), 0) }
            background = roundRect(dotColor, (sz / 2).toFloat())
        })
        val nc = LinearLayout(this).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f); orientation = LinearLayout.VERTICAL }
        val nameRow = LinearLayout(this).apply { lp(-1, -2); orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        nameRow.addView(tv(app.name, 14f, col(C_DARK), Typeface.BOLD))
        if (totalDeduct > 0) {
            val deductTv = tv(" −$totalDeduct Punkte", 11f, col("#c0392b"))
            deductTv.setPadding(px(6), 0, 0, 0)
            nameRow.addView(deductTv)
        }
        nc.addView(nameRow)
        // PKG_PENALTY Begründung anzeigen (auch ohne Berechtigungen sichtbar)
        PKG_PENALTIES[app.pkg]?.let { (_, reason) ->
            val penaltyReasonMap = mapOf(
                "Datensammler" to "Sammelt Nutzerdaten auch ohne Berechtigungen",
                "Tracking" to "Bekannt für Tracking ohne Berechtigungen",
                "Datenprofiling" to "Erstellt Nutzerprofile auch ohne Berechtigungen",
                "Datenschutzbedenken" to "Teilt Daten mit Dritten",
                "Google Mobile Services" to "Überträgt Gerätedaten an Google",
                "Google-Dienste" to "Teilt Daten mit Google"
            )
            val displayReason = penaltyReasonMap[reason] ?: reason
            nc.addView(tv("⚠ $displayReason", 11f, col("#e07b39")).also { it.lpm(0, px(2), 0, 0) })
        }
        if (app.trusted) nc.addView(tv("Datenschutzfreundlich", 11f, col(C_GREEN)).also { it.lpm(0, px(2), 0, 0) })
        if (app.isSystemApp) {
            val DEACTIVATABLE = setOf("com.google.android.youtube", "com.android.chrome", "com.google.android.apps.maps",
                "com.google.android.apps.meetings", "com.google.android.apps.tachyon", "com.google.android.apps.docs",
                "com.google.android.music", "com.google.android.apps.youtube.music", "com.google.android.videos",
                "com.google.android.keep", "com.sec.android.app.sbrowser", "com.microsoft.emmx")
            if (app.pkg in DEACTIVATABLE) {
                nc.addView(tv("\uD83D\uDCF1 Vorinstalliert \u2014 kann deaktiviert werden, Berechtigungen bleiben aber bestehen.", 11f, col("#6b7280")).also { it.lpm(0, px(2), 0, 0) })
            } else {
                nc.addView(tv("\uD83D\uDCF1 Vorinstalliert \u2014 fest in Google Android verbaut. Auf Systemen wie GrapheneOS oder LineageOS nicht vorhanden.", 11f, col("#6b7280")).also { it.lpm(0, px(2), 0, 0) })
            }
        }
        hdr.addView(nc)
        val chv = tv("\u25be", 18f, col(C_TXTLT)).also { it.setPadding(px(8), 0, 0, 0) }
        hdr.addView(chv)
        // Clickable top area (header + status rows)
        val clickArea = LinearLayout(this).apply { lp(-1, -2); orientation = LinearLayout.VERTICAL }
        clickArea.addView(hdr)

        // Always-visible 3 status rows
        val statusBlock = LinearLayout(this).apply { lp(-1, -2); orientation = LinearLayout.VERTICAL; lpm(0, px(6), 0, 0) }

        if (fullAccessCats.isNotEmpty()) {
            statusBlock.addView(tv("\u25cf Dauerzugriff: ${fullAccessCats.joinToString(", ")}", 12f, Color.parseColor("#e53e3e")).also { it.lpm(0, 0, 0, px(2)) })
        }
        val orangeLabel = if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) "Zugriff zugelassen" else "Zugriff bei Nutzung"
        if (inUseCats.isNotEmpty()) {
            statusBlock.addView(tv("\u25cf $orangeLabel: ${inUseCats.joinToString(", ")}", 12f, Color.parseColor("#d69e2e")).also { it.lpm(0, 0, 0, px(2)) })
        }
        val greenText = if (noAccessCats.isNotEmpty()) noAccessCats.joinToString(", ") else "\u2014"
        statusBlock.addView(tv("\u25cf Kein Zugriff: $greenText", 12f, Color.parseColor("#38a169")).also { it.lpm(0, 0, 0, px(2)) })

        clickArea.addView(statusBlock)
        inn.addView(clickArea)

        // Expandable detail
        val det = LinearLayout(this).apply { lp(-1, -2); orientation = LinearLayout.VERTICAL; visibility = View.GONE; lpm(0, px(10), 0, 0) }

        // Assessment
        val assessColor = if (hasBackgroundLoc) Color.parseColor("#e53e3e") else col(C_TXTLT)
        det.addView(tv(assessText, 12f, assessColor).also { it.lpm(0, 0, 0, px(8)) })

        // Kontextbezogene Tipps
        val tips = mutableListOf<String>()
        // App-spezifische Tipps
        when (app.pkg) {
            "com.google.android.apps.maps" -> {
                if (hasBgLocInCard) tips.add("\uD83D\uDCA1 Standort auf \u201eNur bei Nutzung\u201c setzen. F\u00fcr Navigation reicht das.")
                tips.add("\uD83D\uDCA1 Alternative: OsmAnd (F-Droid) \u2014 offline Karten, kein Tracking.")
            }
            "com.whatsapp" -> {
                if (app.perms.any { it.contains("CONTACTS") }) tips.add("\uD83D\uDCA1 Kontakte-Zugriff entziehen \u2014 Nummern k\u00f6nnen manuell eingegeben werden.")
                if (hasBgLocInCard) tips.add("\uD83D\uDCA1 Standort-Berechtigung entziehen \u2014 Standort kann bei Bedarf manuell geteilt werden.")
                tips.add("\uD83D\uDCA1 Datenschutz-Alternative: Signal \u2014 Ende-zu-Ende-verschl\u00fcsselt, kein Datenprofiling.")
            }
            "com.android.chrome" -> {
                tips.add("\uD83D\uDCA1 Chrome deaktivieren und Brave Browser installieren \u2014 blockiert Tracker automatisch.")
            }
            "com.google.android.youtube" -> {
                tips.add("\uD83D\uDCA1 YouTube deaktivieren und NewPipe (F-Droid) nutzen \u2014 gleiche Videos, kein Tracking.")
            }
            "com.google.android.gms" -> {
                tips.add("\uD83D\uDCA1 Google Play-Dienste lassen sich auf Standard-Android nicht entfernen. Ein Google-freies Betriebssystem ist der einzige Weg.")
            }
            "com.google.android.googlequicksearchbox" -> {
                tips.add("\uD83D\uDCA1 Google-Suche deaktivieren. Als Browser-Suche DuckDuckGo oder Startpage verwenden.")
            }
            "com.facebook.katana", "com.facebook.orca" -> {
                tips.add("\uD83D\uDCA1 Facebook sammelt umfangreich Daten \u2014 auch \u00fcber andere Apps. Deinstallieren ist die wirksamste Ma\u00dfnahme.")
                if (app.perms.any { it.contains("CONTACTS") }) tips.add("\uD83D\uDCA1 Mindestens: Kontakte-Zugriff entziehen.")
            }
            "com.instagram.android", "com.instagram.barcelona" -> {
                tips.add("\uD83D\uDCA1 Instagram trackt intensiv. Wenn n\u00f6tig: im Browser nutzen statt als App.")
                if (hasBgLocInCard) tips.add("\uD83D\uDCA1 Standort-Berechtigung entziehen \u2014 wird f\u00fcr normale Nutzung nicht ben\u00f6tigt.")
            }
            "com.zhiliaoapp.musically", "com.tiktok.android" -> {
                tips.add("\uD83D\uDCA1 TikTok \u00fcbertr\u00e4gt umfangreiche Daten an Server in China. Deinstallieren ist die sicherste Option.")
            }
            "com.einnovation.temu", "com.zzkko" -> {
                tips.add("\uD83D\uDCA1 Temu/Shein: massive Datensammlung dokumentiert. Wenn m\u00f6glich deinstallieren \u2014 im Browser bestellen ist sicherer.")
            }
            "com.snapchat.android" -> {
                tips.add("\uD83D\uDCA1 Snapchat: Standort- und Kamera-Dauerzugriff sind die Hauptprobleme. Berechtigungen auf \u201eNur bei Nutzung\u201c einschr\u00e4nken.")
            }
            "com.spotify.music" -> {
                tips.add("\uD83D\uDCA1 Spotify erstellt Nutzungsprofile. Datenschutzeinstellungen in der App pr\u00fcfen und personalisierte Werbung deaktivieren.")
            }
            "com.google.android.gm" -> {
                tips.add("\uD83D\uDCA1 Gmail-Alternative: K-9 Mail / Thunderbird (F-Droid) \u2014 Open Source, kein Google-Tracking.")
            }
            "com.twitter.android" -> {
                tips.add("\uD83D\uDCA1 X/Twitter: Standort-Berechtigung entziehen und im Browser nutzen statt als App.")
            }
        }
        // Generische Tipps basierend auf Berechtigungen
        if (tips.isEmpty() && totalDeduct > 0) {
            if (hasBgLocInCard) tips.add("\uD83D\uDCA1 Standort auf \u201eNur bei Nutzung\u201c setzen \u2014 das reduziert den Punktabzug deutlich.")
            val hasSensitive = app.perms.any { PERM_MAP[it]?.first == "Hoch" && it !in ALWAYS_FOREGROUND && !app.foregroundOnly.contains(it) }
            if (hasSensitive) tips.add("\uD83D\uDCA1 Pr\u00fcfe ob diese App wirklich Zugriff auf sensible Daten braucht \u2014 entziehe Berechtigungen testweise.")
        }
        if (tips.isNotEmpty()) {
            val tipBox = LinearLayout(this).apply {
                lp(-1, -2); orientation = LinearLayout.VERTICAL
                setPadding(px(12), px(10), px(12), px(10))
                background = roundRect(Color.parseColor("#f0faf0"), px(8).toFloat(), Color.parseColor("#c6e6c6"), 1f)
                lpm(0, 0, 0, px(8))
            }
            tips.forEach { tip ->
                tipBox.addView(tv(tip, 12f, col("#2d5016")).also { it.lpm(0, 0, 0, px(4)) })
            }
            det.addView(tipBox)
        }

        // Settings button
        val settingsBtn = Button(this)
        settingsBtn.text = "Berechtigungen \u00e4ndern \u2192"
        settingsBtn.textSize = sp(14f)
        settingsBtn.setTextColor(col(C_WHITE))
        settingsBtn.background = roundRect(col(C_ORANGE), px(10).toFloat())
        settingsBtn.layoutParams = LinearLayout.LayoutParams(-1, px(52)).also { it.setMargins(0, px(4), 0, 0) }
        settingsBtn.setOnClickListener {
            returnedFromSettings = true
            try {
                startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = android.net.Uri.fromParts("package", app.pkg, null)
                })
            } catch (e: Exception) {
                returnedFromSettings = false
                android.widget.Toast.makeText(this, "Einstellungen konnten nicht ge\u00f6ffnet werden", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
        det.addView(settingsBtn)

        // Deinstallieren / Deaktivieren Button
        val removeBtn = Button(this)
        if (app.isSystemApp) {
            removeBtn.text = "App deaktivieren"
            removeBtn.setOnClickListener {
                try {
                    startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = android.net.Uri.fromParts("package", app.pkg, null)
                    })
                } catch (e: Exception) {
                    android.widget.Toast.makeText(this, "Einstellungen konnten nicht ge\u00f6ffnet werden", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            removeBtn.text = "App deinstallieren"
            removeBtn.setOnClickListener {
                returnedFromSettings = true
                try {
                    val uninstallIntent = android.content.Intent(android.content.Intent.ACTION_UNINSTALL_PACKAGE).apply {
                        data = android.net.Uri.parse("package:${app.pkg}")
                        putExtra(android.content.Intent.EXTRA_RETURN_RESULT, true)
                    }
                    startActivity(uninstallIntent)
                } catch (e: Exception) {
                    returnedFromSettings = false
                    android.widget.Toast.makeText(this, "Deinstallation konnte nicht gestartet werden", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
        removeBtn.textSize = sp(13f)
        removeBtn.setTextColor(col("#888888"))
        removeBtn.isClickable = true
        removeBtn.isFocusable = true
        removeBtn.background = roundRect(Color.parseColor("#f0f0f0"), px(10).toFloat(), Color.parseColor("#cccccc"), 1f)
        removeBtn.layoutParams = LinearLayout.LayoutParams(-1, px(44)).also { it.setMargins(0, px(8), 0, 0) }
        det.addView(removeBtn)

        inn.addView(det)

        // Toggle expand/collapse
        var expanded = false
        clickArea.setOnClickListener {
            expanded = !expanded
            det.visibility = if (expanded) View.VISIBLE else View.GONE
            chv.text = if (expanded) "\u25b4" else "\u25be"
        }

        card.addView(inn)
        return card
    }

    private fun generateActions(appList: List<AppInfo>): List<ImmediateAction> {
        val actions=mutableListOf<ImmediateAction>(); val seen=mutableSetOf<String>()
        appList.filter{it.badActor}.take(2).forEach{app->val pair=BAD[app.pkg]?:return@forEach;val(alt,rsn)=pair;actions.add(ImmediateAction(1,"(!)","${app.name} ersetzen","Bessere Alternative: $alt \u2014 $rsn","1. $alt im App Store suchen (F-Droid oder Aurora Store)\n2. $alt installieren\n3. ${app.name} deinstallieren: Einstellungen \u2192 Apps \u2192 ${app.name} \u2192 Deinstallieren"))}
        val hr=appList.filter{it.risk=="Hoch"&&!it.trusted}
        hr.forEach { app ->
            val hp = app.perms.filter { p -> PERM_MAP[p]?.first == "Hoch" && !seen.contains(p) }
            hp.take(1).forEach { perm ->
                val lb = PERM_MAP[perm]?.third ?: return@forEach
                seen.add(perm)
                val affectedApps = hr.filter { it.perms.contains(perm) }.take(3)
                val ex = affectedApps.take(2).joinToString(", ") { it.name }
                val affectedPkgs = affectedApps.map { it.pkg }
                actions.add(ImmediateAction(2, "▶", "$lb einschr\u00e4nken", "$ex hat Zugriff auf: $lb",
                    "Tippe bei der jeweiligen App auf 'Berechtigungen \u00e4ndern' um direkt zu den Berechtigungen zu springen.",
                    affectedPkgs))
            }
        }
        actions.add(ImmediateAction(3,"(i)","Berechtigungsmanager pr\u00fcfen","Vollst\u00e4ndige \u00dcbersicht: Welche App hat welche Berechtigung?","Einstellungen \u2192 Datenschutz \u2192 Berechtigungsmanager\nW\u00e4hle eine Berechtigung aus um alle Apps mit diesem Zugriff zu sehen."))
        actions.add(ImmediateAction(3,"(x)","Ungenutzte Apps deinstallieren","Jede App ist eine potenzielle Schwachstelle \u2014 weniger ist mehr.","Einstellungen \u2192 Apps \u2192 App ausw\u00e4hlen \u2192 Deinstallieren\nFaustregel: Apps die du 3 Monate nicht genutzt hast, brauchst du nicht."))
        return actions.sortedBy{it.priority}.take(5)
    }

    private fun showSurveyThankYou() {
        val overlay = FrameLayout(this)
        overlay.setBackgroundColor(Color.parseColor("#CC000000"))
        overlay.layoutParams = FrameLayout.LayoutParams(-1, -1)
        overlay.elevation = 25f * resources.displayMetrics.density

        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.background = roundRect(col(C_WHITE), px(16).toFloat())
        card.setPadding(px(28), px(36), px(28), px(28))
        val cardLp = FrameLayout.LayoutParams(-1, -2)
        cardLp.gravity = Gravity.CENTER
        cardLp.setMargins(px(28), 0, px(28), 0)
        card.layoutParams = cardLp
        card.elevation = 8f * resources.displayMetrics.density

        val checkIcon = tv("\u2713", 52f, col(C_GREEN), Typeface.BOLD)
        checkIcon.gravity = Gravity.CENTER
        checkIcon.setTextColor(col(C_WHITE))
        checkIcon.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(col(C_ORANGE))
        }
        val iconLp = LinearLayout.LayoutParams(px(80), px(80))
        iconLp.gravity = Gravity.CENTER_HORIZONTAL
        iconLp.setMargins(0, 0, 0, px(20))
        checkIcon.layoutParams = iconLp
        checkIcon.gravity = Gravity.CENTER
        card.addView(checkIcon)

        val pillOuter = LinearLayout(this)
        pillOuter.gravity = Gravity.CENTER
        pillOuter.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(14)) }
        val pill = LinearLayout(this)
        pill.background = roundRect(col(C_ORANGE), px(16).toFloat())
        pill.setPadding(px(12), px(5), px(12), px(5))
        pill.layoutParams = LinearLayout.LayoutParams(-2, -2)
        pill.addView(tv("appcheck von checkmeinhandy.de", 10f, col(C_WHITE), Typeface.BOLD))
        pillOuter.addView(pill)
        card.addView(pillOuter)

        val titleTv = tv("Danke f\u00fcr deine Stimme!", 22f, col(C_DARK), Typeface.BOLD)
        titleTv.gravity = Gravity.CENTER
        titleTv.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(10)) }
        card.addView(titleTv)

        val msgTv = tv("Deine Antworten helfen uns, Datenschutz auf die Agenda von Smartphone-Herstellern zu bringen.\n\nGemeinsam ver\u00e4ndern wir etwas.", 14f, col(C_TXTLT))
        msgTv.gravity = Gravity.CENTER
        msgTv.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(24)) }
        card.addView(msgTv)

        val shareBtn = Button(this)
        shareBtn.text = "Weiterempfehlen \u2014 sag es weiter!"
        shareBtn.textSize = sp(15f)
        shareBtn.setTextColor(col(C_WHITE))
        shareBtn.background = roundRect(col(C_ORANGE), px(10).toFloat())
        shareBtn.layoutParams = LinearLayout.LayoutParams(-1, px(52)).also { it.setMargins(0, 0, 0, px(8)) }
        shareBtn.setOnClickListener { shareScore() }
        card.addView(shareBtn)

        val closeBtn = Button(this)
        closeBtn.text = "Schlie\u00dfen"
        closeBtn.textSize = sp(13f)
        closeBtn.setTextColor(col(C_TXTLT))
        closeBtn.setBackgroundColor(Color.TRANSPARENT)
        closeBtn.layoutParams = LinearLayout.LayoutParams(-1, px(44))
        closeBtn.setOnClickListener { root.removeView(overlay); checkAllDone() }
        card.addView(closeBtn)

        overlay.addView(card)
        root.addView(overlay)
    }

    private fun checkAllDone() {
        val allDone = (1..6).all { prefs.getBoolean("step${it}_done", false) }
        if (allDone) showCompletionPopup()
    }

    private fun showSurveyOverlay() {
        if (prefs.getBoolean("step6_done", false)) return
        val overlay = FrameLayout(this)
        overlay.setBackgroundColor(col(C_BG))
        val flp = FrameLayout.LayoutParams(-1, -1)
        overlay.layoutParams = flp
        overlay.elevation = 20f * resources.displayMetrics.density
        val sv = ScrollView(this)
        sv.layoutParams = FrameLayout.LayoutParams(-1, -1)
        sv.addView(buildSurveyView(overlay))
        overlay.addView(sv)
        root.addView(overlay)
        surveyOverlay = overlay
    }

    private fun buildTabSurvey(): LinearLayout {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.layoutParams = LinearLayout.LayoutParams(-1, -2)
        layout.setPadding(px(16), 0, px(16), px(32))
        layout.setBackgroundColor(col(C_BG))

        // Bereich 1: Dein Score ist erst der Anfang
        layout.addView(headlineWithDrawableIcon(R.drawable.icon_mitwirken_score, "Dein AppSCORE ist der Anfang", leftPad = px(4)).apply { setPadding(px(4), px(40), px(56), px(8)) })
        val intro = tv("Du wei\u00dft jetzt, wie es um die Privatsph\u00e4re deines Smartphones steht. Erst wenn du die Berechtigungen gezielt optimierst, wird dein AppSCORE zum echten Schutz.", 13f, col(C_TXTLT))
        intro.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(px(4), 0, px(56), px(12)) }
        layout.addView(intro)
        listOf(
            Triple("Berechtigungen \u00e4ndern", "Tippe im Check auf eine App und \u00e4ndere ihre Berechtigungen direkt.") { switchToCheck?.invoke() },
            Triple("Zugriff pr\u00fcfen", "Pr\u00fcfe unter Zugriff, welche App worauf zugreift.") { switchToAccess?.invoke() },
            Triple("Apps aufr\u00e4umen", "Deinstalliere Apps, die du nicht mehr nutzt. Weniger Apps = mehr Privatsph\u00e4re = mehr Schutz.") { switchToCheck?.invoke() }
        ).forEach { (title, desc, action) ->
            layout.addView(LinearLayout(this).apply {
                lp(-1,-2); orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                background = roundRect(col(C_WHITE), px(8).toFloat())
                setPadding(px(16), px(14), px(16), px(14)); lpm(0, 0, 0, px(8))
                elevation = 2f * resources.displayMetrics.density
                val c2 = LinearLayout(this@MainActivity).apply {
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f); orientation = LinearLayout.VERTICAL
                    addView(tv(title, 14f, col(C_DARK), Typeface.BOLD))
                    addView(tv(desc, 12f, col(C_TXTLT)).also { it.lpm(0, px(3), 0, 0) })
                }
                addView(c2)
                addView(tv("\u2192", 16f, col(C_ORANGE)).also { it.setPadding(px(12), 0, 0, 0) })
                setOnClickListener { action() }
            })
        }
        layout.addView(View(this).apply { layoutParams = LinearLayout.LayoutParams(-1, px(12)) })

        // Divider
        layout.addView(View(this).apply{lp(-1,px(2));setBackgroundColor(col(C_BORDER));lpm(0,px(24),0,px(20))})

        // Bereich 2+3: Macht es zum Gruppenthema — Teile deinen AppSCORE
        layout.addView(headlineWithDrawableIcon(R.drawable.icon_mitwirken_gruppe, "Mach es zum Gruppenthema: Teile deinen AppSCORE", leftPad = px(4)).apply { setPadding(px(4), px(40), px(56), px(8)) })
        val shareIntro = tv("Dein AppSCORE sagt mehr als tausend Worte. Zeig den Menschen in deinem Umfeld, was du herausgefunden hast \u2014 und hilf ihnen, dasselbe zu tun.\n\nPrivacy ist kein Einzelprojekt. Schickt euch gegenseitig eure Ergebnisse. Optimiert gemeinsam eure Privatsphäre.", 13f, col(C_TXTLT))
        shareIntro.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(px(4), 0, px(4), px(12)) }
        layout.addView(shareIntro)
        val shareBtn = Button(this)
        shareBtn.text = "Meinen Score teilen \u2192"
        shareBtn.textSize = sp(15f)
        shareBtn.setTextColor(col(C_WHITE))
        shareBtn.background = roundRect(col(C_ORANGE), px(10).toFloat())
        shareBtn.layoutParams = LinearLayout.LayoutParams(-1, px(52)).also { it.setMargins(0, 0, 0, px(20)) }
        shareBtn.setOnClickListener {
            val shareText = "Mein Privacy-Score: $score/100 \u2014 gecheckt mit AppCHECK. Wie sicher ist dein Smartphone? Finde es heraus: https://appcheck.me"
            startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, shareText) }, "Score teilen"))
        }
        layout.addView(shareBtn)

        // Divider
        layout.addView(View(this).apply{lp(-1,px(2));setBackgroundColor(col(C_BORDER));lpm(0,px(24),0,px(20))})

        // Bereich 5: Aber es gibt eine Grenze
        layout.addView(headlineWithDrawableIcon(R.drawable.icon_mitwirken_grenze, "Du hast alles getan \u2013 hier beginnt die Systemgrenze", leftPad = px(4)).apply { setPadding(px(4), px(40), px(56), px(8)) })
        val limitCard = LinearLayout(this)
        limitCard.orientation = LinearLayout.VERTICAL
        limitCard.background = roundRect(Color.parseColor("#FFF3E0"), px(10).toFloat(), col(C_ORANGE), 1f)
        limitCard.setPadding(px(16), px(14), px(16), px(14))
        limitCard.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(20)) }
        val limitText = tv("Du hast getan, was in deiner Hand liegt. Aber manche Zugriffe lassen sich nicht abstellen \u2014 sie stecken tief in der Hardware deines Smartphones. Betriebssystem, vorinstallierte Dienste, Baseband-Chip: Bereiche, die dir entzogen sind. Nicht weil du etwas falsch machst \u2014 sondern weil jemand anderes diese Entscheidung f\u00fcr dich getroffen hat.", 13f, col(C_DARK))
        limitText.layoutParams = LinearLayout.LayoutParams(-1, -2)
        limitCard.addView(limitText)
        layout.addView(limitCard)

        // N\u00e4chster Schritt Button -> Und?
        val nextBtn = Button(this).apply {
            text = "N\u00e4chster Schritt \u2192"
            textSize = sp(16f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = roundRect(col(C_ORANGE), px(10).toFloat())
            lp(-1, px(60))
            lpm(0, px(28), 0, px(32))
            setOnClickListener { switchToLimits?.invoke() }
        }
        layout.addView(nextBtn)

        return layout
    }
    private fun buildSurveyView(overlay: FrameLayout): LinearLayout {
        val inner = LinearLayout(this)
        inner.orientation = LinearLayout.VERTICAL
        inner.layoutParams = LinearLayout.LayoutParams(-1, -2)
        inner.setPadding(px(20), px(40), px(20), px(32))

        val closeBtn = tv("\u00d7", 24f, col(C_TXTLT))
        val closeLp = LinearLayout.LayoutParams(-2, -2)
        closeLp.gravity = android.view.Gravity.END
        closeBtn.layoutParams = closeLp
        closeBtn.gravity = android.view.Gravity.END
        closeBtn.setPadding(0, 0, px(4), 0)
        closeBtn.setOnClickListener { root.removeView(overlay); surveyOverlay = null }
        inner.addView(closeBtn)

        val tab = buildTabSurvey()
        inner.addView(tab)
        return inner
    }

    private fun submitSurveyFromTab(answers: Map<Int, Int>, tabLayout: LinearLayout, submitBtn: Button) {
        Thread {
            var success = false
            try {
                val safeDevice = deviceName.replace("\\", "\\\\").replace("\"", "").replace("\n", " ").replace("\r", "")
                val safeVer = Build.VERSION.RELEASE.replace("\\", "\\\\").replace("\"", "")
                val json = "{\"uuid\":\"$deviceUuid\",\"q1\":${answers[0] ?: -1},\"q2\":${answers[1] ?: -1},\"q3\":${answers[2] ?: -1},\"q4\":${answers[3] ?: -1},\"q5\":${answers[4] ?: -1},\"device\":\"$safeDevice\",\"android_ver\":\"$safeVer\"}"
                val url = java.net.URL("https://checkmeinhandy.de/api/survey.php")
                val conn = url.openConnection() as java.net.HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conn.doOutput = true
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                conn.outputStream.bufferedWriter().use { it.write(json) }
                val code = conn.responseCode
                conn.disconnect()
                // 200 = ok, already_submitted also counts as success
                success = code in 200..299
            } catch (_: Exception) {}
            handler.post {
                try {
                    prefs.edit().putBoolean("step6_done", true).apply()
                    if (s1.parent != null) root.removeView(s1)
                    s1 = buildScreen1(); root.addView(s1); s1.visibility = View.GONE
                    initialTab = 2 // jump to Umfrage tab (index 2) which shows done state
                    if (s3.parent != null) root.removeView(s3)
                    s3 = buildScreen3(); root.addView(s3); s3.visibility = View.VISIBLE
                    checkAllDone()
                } catch (_: Exception) {
                    // Fallback: at minimum mark as done and show toast
                    prefs.edit().putBoolean("step6_done", true).apply()
                    android.widget.Toast.makeText(this, "Danke f\u00fcr deine Stimme!", android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun showCompletionPopup() {
        val overlay = FrameLayout(this)
        overlay.setBackgroundColor(Color.parseColor("#CC000000"))
        overlay.layoutParams = FrameLayout.LayoutParams(-1, -1)
        overlay.elevation = 30f * resources.displayMetrics.density

        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.background = roundRect(col(C_WHITE), px(16).toFloat())
        card.setPadding(px(24), px(28), px(24), px(28))
        val cardLp = FrameLayout.LayoutParams(-1, -2)
        cardLp.gravity = Gravity.CENTER
        cardLp.setMargins(px(24), 0, px(24), 0)
        card.layoutParams = cardLp
        card.elevation = 8f * resources.displayMetrics.density

        val logoLbl = tv("appcheck", 11f, col(C_ORANGE), Typeface.BOLD)
        logoLbl.gravity = Gravity.CENTER
        logoLbl.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(8)) }
        card.addView(logoLbl)

        val trophyLbl = tv("*", 44f, col(C_ORANGE), Typeface.BOLD)
        trophyLbl.gravity = Gravity.CENTER
        trophyLbl.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(4)) }
        card.addView(trophyLbl)

        val asc = when { score >= 70 -> col(C_GREEN); score >= 45 -> col(C_ORANGE); else -> col(C_RED) }
        val dsc = when { deviceScore >= 70 -> col(C_GREEN); deviceScore >= 40 -> col(C_ORANGE); else -> col(C_RED) }
        val scoreRow = LinearLayout(this)
        scoreRow.gravity = Gravity.CENTER
        scoreRow.orientation = LinearLayout.HORIZONTAL
        scoreRow.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(4)) }
        scoreRow.addView(tv("$score", 32f, asc, Typeface.BOLD))
        scoreRow.addView(tv("/100   ", 13f, col(C_TXTLT)).also { it.setPadding(px(2), px(14), px(10), 0) })
        scoreRow.addView(tv("$deviceScore", 32f, dsc, Typeface.BOLD))
        scoreRow.addView(tv("/100", 13f, col(C_TXTLT)).also { it.setPadding(px(2), px(14), 0, 0) })
        card.addView(scoreRow)

        val scoreLbl = tv("AppSCORE  |  Ger\u00e4te-Score", 10f, col(C_TXTLT))
        scoreLbl.gravity = Gravity.CENTER
        scoreLbl.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(16)) }
        card.addView(scoreLbl)

        val titleTv = tv("Check abgeschlossen!", 20f, col(C_DARK), Typeface.BOLD)
        titleTv.gravity = Gravity.CENTER
        titleTv.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(8)) }
        card.addView(titleTv)

        val subtitleTv = tv("Du wei\u00dft jetzt, wie es wirklich steht.\nUnd du hast entschieden, es zu \u00e4ndern.", 13f, col(C_TXTLT))
        subtitleTv.gravity = Gravity.CENTER
        subtitleTv.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(20)) }
        card.addView(subtitleTv)

        val shareBtn = Button(this)
        shareBtn.text = "Ergebnis teilen \u2014 sag es weiter!"
        shareBtn.textSize = sp(15f)
        shareBtn.setTextColor(col(C_WHITE))
        shareBtn.background = roundRect(col(C_ORANGE), px(10).toFloat())
        shareBtn.layoutParams = LinearLayout.LayoutParams(-1, px(52)).also { it.setMargins(0, 0, 0, px(8)) }
        shareBtn.setOnClickListener { shareScore() }
        card.addView(shareBtn)

        val freifonBtn = Button(this)
        freifonBtn.text = "Dein selbstbestimmtes Smartphone entdecken"
        freifonBtn.textSize = sp(14f)
        freifonBtn.setTextColor(col(C_ORANGE))
        freifonBtn.background = roundRect(col(C_WHITE), px(10).toFloat(), col(C_ORANGE), 2f)
        freifonBtn.layoutParams = LinearLayout.LayoutParams(-1, px(48)).also { it.setMargins(0, 0, 0, px(8)) }
        freifonBtn.setOnClickListener { openUrl("https://freifon.shop?utm_source=appcheck") }
        card.addView(freifonBtn)

        val newsletterTv = tv("Newsletter abonnieren \u2192", 12f, col(C_TXTLT))
        newsletterTv.gravity = Gravity.CENTER
        newsletterTv.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, 0, 0, px(4)) }
        newsletterTv.setOnClickListener { openUrl("https://dgg-ev.org/newsletter?utm_source=appcheck") }
        card.addView(newsletterTv)

        val closeTv = tv("Schlie\u00dfen", 11f, col(C_TXTLT))
        closeTv.gravity = Gravity.CENTER
        closeTv.layoutParams = LinearLayout.LayoutParams(-1, -2).also { it.setMargins(0, px(8), 0, 0) }
        closeTv.setOnClickListener { root.removeView(overlay) }
        card.addView(closeTv)

        overlay.addView(card)
        root.addView(overlay)
    }

    private fun showScoreInfo() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Wie wird der Score berechnet?")
            .setMessage(
                "Wie wird dein Score berechnet?\n\n" +
                "Startpunkt: 60 von 100 Punkten.\n\n" +
                "Jede App die auf sensible Daten zugreift, zieht Punkte ab:\n" +
                "\u2022 Kamera, Mikrofon, Standort (immer): \u22124 Punkte\n" +
                "\u2022 Kamera, Mikrofon, Standort (nur bei Nutzung): \u22121 Punkt\n" +
                "\u2022 Kalender, Kontakte, Medien: \u22122 Punkte\n" +
                "\u2022 Bekannte Datenschutz-Problemapps: \u22126 Punkte\n\n" +
                "Bonus f\u00fcr datenschutzfreundliche Apps: +2 Punkte\n\n" +
                "Wichtig: 'Nur bei App-Nutzung' ist deutlich besser als 'Immer erlaubt' \u2014 und wird entsprechend niedriger bewertet.\n\n" +
                "Der Score bewertet ausschlie\u00dflich deine App-Berechtigungen \u2014 nicht dein Ger\u00e4t. Du kannst ihn jederzeit verbessern, indem du Apps unn\u00f6tige Berechtigungen entziehst."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun openPermissionManager(permissionGroupHint: String? = null) {
        returnedFromSettings = true
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                startActivity(Intent("android.settings.PERMISSION_USAGE_SETTINGS"))
            } else {
                startActivity(Intent(Settings.ACTION_PRIVACY_SETTINGS))
            }
            android.widget.Toast.makeText(this, "Einstellung gespeichert? Einfach zur\u00fcck tippen.", android.widget.Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun permDisplayName(perm: String): String = when {
        "FINE_LOCATION" in perm || "COARSE_LOCATION" in perm || "BACKGROUND_LOCATION" in perm -> "Standort"
        "RECORD_AUDIO" in perm -> "Mikrofon"
        "CAMERA" in perm -> "Kamera"
        "CONTACTS" in perm || "ACCOUNTS" in perm -> "Kontakte"
        "CALENDAR" in perm -> "Kalender"
        "STORAGE" in perm || "MEDIA" in perm || "EXTERNAL" in perm -> "Medien"
        "PHONE" in perm || "CALL" in perm -> "Telefon"
        "BLUETOOTH" in perm -> "Bluetooth"
        else -> ""
    }

    private fun permToIconKey(perm: String): String = when {
        "LOCATION" in perm -> "ST"
        "AUDIO" in perm || "RECORD" in perm -> "MI"
        "CAMERA" in perm -> "KA"
        "CONTACT" in perm || "ACCOUNT" in perm -> "KO"
        "CALENDAR" in perm -> "KL"
        "STORAGE" in perm || "MEDIA" in perm || "EXTERNAL" in perm -> "ME"
        "PHONE" in perm || "CALL" in perm -> "TE"
        else -> ""
    }

    private fun makeBadgeWithLabel(perm: String, isFg: Boolean): LinearLayout {
        val iconKey = permToIconKey(perm)
        val label = when {
            "LOCATION" in perm -> "Standort"
            "AUDIO" in perm || "RECORD" in perm -> "Mikrofon"
            "CAMERA" in perm -> "Kamera"
            "CONTACT" in perm || "ACCOUNT" in perm -> "Kontakte"
            "CALENDAR" in perm -> "Kalender"
            "STORAGE" in perm || "MEDIA" in perm || "EXTERNAL" in perm -> "Medien"
            "PHONE" in perm || "CALL" in perm -> "Telefon"
            else -> perm.substringAfterLast(".").take(8)
        }
        val bgColor = if(isFg) Color.parseColor("#fff3cd") else col(C_ORANGE)
        val textColor = if(isFg) Color.parseColor("#856404") else col(C_WHITE)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = GradientDrawable().apply { setColor(bgColor); cornerRadius = px(12).toFloat() }
            setPadding(px(8), px(5), px(10), px(5))
            minimumWidth = px(100)
            layoutParams = LinearLayout.LayoutParams(-2, -2).also { it.setMargins(0, 0, px(6), px(4)) }
        }
        val bmp = if(iconKey.isNotEmpty()) loadIconBitmap(iconKey) else null
        if (bmp != null) {
            val iv = android.widget.ImageView(this)
            iv.layoutParams = LinearLayout.LayoutParams(px(14), px(14)).also { it.setMargins(0, 0, px(5), 0) }
            iv.setImageBitmap(bmp)
            row.addView(iv)
        }
        val lbl = TextView(this); lbl.text = label; lbl.textSize = sp(11f)
        lbl.setTextColor(textColor); lbl.typeface = Typeface.DEFAULT_BOLD; lbl.gravity = Gravity.START
        row.addView(lbl)
        return row
    }

    private fun makeBadgeIcon(iconKey: String, isFg: Boolean): FrameLayout {
        val fl = FrameLayout(this)
        val size = px(28)
        fl.layoutParams = LinearLayout.LayoutParams(size, size).also { it.setMargins(0, 0, px(4), 0) }
        val bg = View(this)
        bg.layoutParams = FrameLayout.LayoutParams(-1, -1)
        bg.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(if (isFg) Color.parseColor("#fff3cd") else col(C_ORANGE))
        }
        fl.addView(bg)
        val bmp = loadIconBitmap(iconKey)
        if (bmp != null) {
            val iv = android.widget.ImageView(this)
            iv.layoutParams = FrameLayout.LayoutParams(px(16), px(16)).also { it.gravity = Gravity.CENTER }
            iv.setImageBitmap(bmp)
            fl.addView(iv)
        }
        return fl
    }

    private val iconCache = mutableMapOf<String, android.graphics.Bitmap>()

    private fun appToCategory(appName: String): Pair<String, String> = when {
        appName.contains("Signal", ignoreCase=true) || appName.contains("Threema", ignoreCase=true) || appName.contains("Element", ignoreCase=true) -> Pair("Messenger", "MSG")
        appName.contains("Brave", ignoreCase=true) || appName.contains("Firefox", ignoreCase=true) || appName.contains("Fennec", ignoreCase=true) -> Pair("Browser", "WEB")
        appName.contains("OsmAnd", ignoreCase=true) || appName.contains("Organic", ignoreCase=true) -> Pair("Navigation", "NAV")
        appName.contains("F-Droid", ignoreCase=true) || appName.contains("Aurora", ignoreCase=true) || appName.contains("Accrescent", ignoreCase=true) -> Pair("App-Store", "STO")
        appName.contains("Thunderbird", ignoreCase=true) || appName.contains("Tutanota", ignoreCase=true) || appName.contains("ProtonMail", ignoreCase=true) -> Pair("E-Mail", "MAI")
        appName.contains("NewPipe", ignoreCase=true) || appName.contains("Grayjay", ignoreCase=true) -> Pair("Video", "VID")
        else -> Pair("App", "")
    }

    private fun makeSquareBadge(appName: String): LinearLayout {
        val (catLabel, iconKey) = appToCategory(appName)
        val badge = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable().apply { setColor(Color.parseColor("#4A4949")); cornerRadius = px(10).toFloat() }
            layoutParams = LinearLayout.LayoutParams(px(56), px(56)).also { it.setMargins(0, 0, px(10), 0) }
        }
        val bmp = if (iconKey.isNotEmpty()) loadIconBitmap(iconKey) else null
        if (bmp != null) {
            val iv = android.widget.ImageView(this)
            iv.layoutParams = LinearLayout.LayoutParams(px(32), px(32))
            iv.setImageBitmap(bmp)
            badge.addView(iv)
        }
        val lbl = TextView(this)
        lbl.text = catLabel
        lbl.textSize = sp(8f)
        lbl.setTextColor(col(C_WHITE))
        lbl.typeface = Typeface.DEFAULT_BOLD
        lbl.gravity = Gravity.CENTER
        lbl.setPadding(px(3), px(3), px(3), px(4))
        badge.addView(lbl)
        return badge
    }

    private fun drawIconFallback(type: String, sizePx: Int = 64, accent: Int = android.graphics.Color.parseColor("#F5A623")): android.graphics.Bitmap {
        val bmp = android.graphics.Bitmap.createBitmap(sizePx, sizePx, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)
        val white = android.graphics.Color.WHITE
        val orange = accent
        val s = sizePx.toFloat()
        val c = s / 2f
        val r = s * 0.38f
        val pw = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        fun fill(color: Int) { pw.color = color; pw.style = android.graphics.Paint.Style.FILL; pw.xfermode = null }
        fun stroke(color: Int, w: Float) { pw.color = color; pw.style = android.graphics.Paint.Style.STROKE; pw.strokeWidth = w; pw.xfermode = null }
        when (type) {
            "ST" -> {
                fill(white)
                val path = android.graphics.Path()
                path.moveTo(c, c + r * 0.9f)
                path.cubicTo(c - r * 0.1f, c + r * 0.4f, c - r * 0.9f, c + r * 0.1f, c - r * 0.9f, c - r * 0.2f)
                path.arcTo(android.graphics.RectF(c - r * 0.9f, c - r * 1.1f, c + r * 0.9f, c + r * 0.7f), 180f, 180f, false)
                path.cubicTo(c + r * 0.9f, c + r * 0.1f, c + r * 0.1f, c + r * 0.4f, c, c + r * 0.9f)
                path.close()
                canvas.drawPath(path, pw)
                fill(orange)
                canvas.drawCircle(c, c - r * 0.2f, r * 0.32f, pw)
            }
            "MI" -> {
                fill(white)
                canvas.drawRoundRect(android.graphics.RectF(c - r*0.35f, c - r*0.8f, c + r*0.35f, c + r*0.1f), r*0.35f, r*0.35f, pw)
                stroke(orange, sizePx * 0.06f)
                canvas.drawLine(c - r*0.2f, c - r*0.35f, c + r*0.2f, c - r*0.35f, pw)
                canvas.drawLine(c - r*0.2f, c - r*0.1f, c + r*0.2f, c - r*0.1f, pw)
                fill(white)
                stroke(white, sizePx * 0.07f)
                canvas.drawArc(android.graphics.RectF(c - r*0.55f, c - r*0.3f, c + r*0.55f, c + r*0.45f), 0f, 180f, false, pw)
                canvas.drawLine(c, c + r*0.45f, c, c + r*0.75f, pw)
                canvas.drawLine(c - r*0.3f, c + r*0.75f, c + r*0.3f, c + r*0.75f, pw)
            }
            "KA" -> {
                fill(white)
                canvas.drawRoundRect(android.graphics.RectF(c - r*0.85f, c - r*0.5f, c + r*0.85f, c + r*0.65f), r*0.15f, r*0.15f, pw)
                canvas.drawRoundRect(android.graphics.RectF(c - r*0.3f, c - r*0.75f, c + r*0.3f, c - r*0.5f), r*0.1f, r*0.1f, pw)
                fill(orange)
                canvas.drawCircle(c, c + r*0.08f, r*0.38f, pw)
                fill(white)
                canvas.drawCircle(c, c + r*0.08f, r*0.22f, pw)
            }
            "KO" -> {
                fill(white)
                canvas.drawCircle(c, c - r*0.45f, r*0.35f, pw)
                canvas.drawArc(android.graphics.RectF(c - r*0.65f, c - r*0.05f, c + r*0.65f, c + r*0.95f), 180f, 180f, true, pw)
                fill(orange)
                canvas.drawCircle(c + r*0.55f, c - r*0.6f, r*0.2f, pw)
            }
            "KL" -> {
                fill(orange)
                canvas.drawRoundRect(android.graphics.RectF(c - r*0.75f, c - r*0.65f, c + r*0.75f, c - r*0.15f), r*0.12f, r*0.12f, pw)
                fill(white)
                canvas.drawRoundRect(android.graphics.RectF(c - r*0.75f, c - r*0.25f, c + r*0.75f, c + r*0.75f), r*0.12f, r*0.12f, pw)
                fill(android.graphics.Color.parseColor("#4A4949"))
                val dotR = r * 0.09f
                listOf(c - r*0.35f, c, c + r*0.35f).forEach { x ->
                    listOf(c + r*0.1f, c + r*0.45f).forEach { y ->
                        canvas.drawCircle(x, y, dotR, pw)
                    }
                }
            }
            "ME" -> {
                fill(white)
                canvas.drawRoundRect(android.graphics.RectF(c - r*0.8f, c - r*0.65f, c + r*0.8f, c + r*0.65f), r*0.12f, r*0.12f, pw)
                fill(orange)
                val mountain = android.graphics.Path()
                mountain.moveTo(c - r*0.65f, c + r*0.5f)
                mountain.lineTo(c - r*0.15f, c - r*0.1f)
                mountain.lineTo(c + r*0.2f, c + r*0.2f)
                mountain.lineTo(c + r*0.45f, c - r*0.2f)
                mountain.lineTo(c + r*0.65f, c + r*0.5f)
                mountain.close()
                canvas.drawPath(mountain, pw)
                fill(white)
                canvas.drawCircle(c - r*0.45f, c - r*0.3f, r*0.16f, pw)
            }
            "TE" -> {
                fill(white)
                val top = android.graphics.RectF(c - r*0.6f, c - r*0.85f, c + r*0.05f, c - r*0.3f)
                canvas.drawOval(top, pw)
                val bot = android.graphics.RectF(c - r*0.05f, c + r*0.3f, c + r*0.6f, c + r*0.85f)
                canvas.drawOval(bot, pw)
                stroke(white, sizePx * 0.12f)
                canvas.drawArc(android.graphics.RectF(c - r*0.65f, c - r*0.55f, c + r*0.65f, c + r*0.85f), 200f, 140f, false, pw)
                fill(orange)
                canvas.drawCircle(c + r*0.55f, c - r*0.6f, r*0.18f, pw)
            }
            "BT" -> {
                stroke(white, sizePx * 0.09f)
                val path = android.graphics.Path()
                path.moveTo(c - r*0.45f, c - r*0.45f)
                path.lineTo(c + r*0.45f, c + r*0.45f)
                path.lineTo(c, c + r*0.85f)
                path.lineTo(c, c - r*0.85f)
                path.lineTo(c + r*0.45f, c - r*0.45f)
                path.lineTo(c - r*0.45f, c + r*0.45f)
                canvas.drawPath(path, pw)
                fill(orange)
                canvas.drawCircle(c, c + r*0.85f, r*0.18f, pw)
            }
            "MSG" -> {
                fill(white)
                canvas.drawRoundRect(android.graphics.RectF(c - r*0.75f, c - r*0.65f, c + r*0.75f, c + r*0.25f), r*0.2f, r*0.2f, pw)
                val tail = android.graphics.Path()
                tail.moveTo(c - r*0.15f, c + r*0.25f)
                tail.lineTo(c - r*0.65f, c + r*0.75f)
                tail.lineTo(c + r*0.2f, c + r*0.25f)
                tail.close()
                canvas.drawPath(tail, pw)
                fill(orange)
                canvas.drawCircle(c + r*0.65f, c - r*0.5f, r*0.22f, pw)
                fill(android.graphics.Color.parseColor("#4A4949"))
                listOf(c - r*0.3f, c, c + r*0.3f).forEach { x -> canvas.drawCircle(x, c - r*0.2f, r*0.1f, pw) }
            }
            "WEB" -> {
                stroke(white, sizePx * 0.07f)
                canvas.drawCircle(c, c, r*0.8f, pw)
                canvas.drawLine(c, c - r*0.8f, c, c + r*0.8f, pw)
                stroke(orange, sizePx * 0.07f)
                canvas.drawLine(c - r*0.8f, c, c + r*0.8f, c, pw)
                stroke(white, sizePx * 0.07f)
                canvas.drawOval(android.graphics.RectF(c - r*0.42f, c - r*0.8f, c + r*0.42f, c + r*0.8f), pw)
            }
            "NAV" -> {
                fill(white)
                val path = android.graphics.Path()
                path.moveTo(c, c - r*0.85f)
                path.lineTo(c + r*0.65f, c + r*0.55f)
                path.lineTo(c, c + r*0.2f)
                path.lineTo(c - r*0.65f, c + r*0.55f)
                path.close()
                canvas.drawPath(path, pw)
                fill(orange)
                val tip = android.graphics.Path()
                tip.moveTo(c, c - r*0.85f)
                tip.lineTo(c + r*0.28f, c - r*0.15f)
                tip.lineTo(c, c + r*0.2f)
                tip.lineTo(c - r*0.28f, c - r*0.15f)
                tip.close()
                canvas.drawPath(tip, pw)
            }
            "STO" -> {
                val gs = r * 0.32f
                val gap = r * 0.1f
                for (row in -1..1 step 2) for (col in -1..1 step 2) {
                    val l = c + col * (gs + gap) - gs
                    val t = c + row * (gs + gap) - gs
                    fill(if(row == 1 && col == 1) orange else white)
                    canvas.drawRoundRect(android.graphics.RectF(l, t, l+gs*2, t+gs*2), r*0.1f, r*0.1f, pw)
                }
            }
            "MAI" -> {
                fill(white)
                canvas.drawRoundRect(android.graphics.RectF(c - r*0.78f, c - r*0.45f, c + r*0.78f, c + r*0.55f), r*0.08f, r*0.08f, pw)
                fill(orange)
                val flap = android.graphics.Path()
                flap.moveTo(c - r*0.78f, c - r*0.45f)
                flap.lineTo(c, c + r*0.18f)
                flap.lineTo(c + r*0.78f, c - r*0.45f)
                flap.lineTo(c + r*0.65f, c - r*0.45f)
                flap.lineTo(c, c + r*0.05f)
                flap.lineTo(c - r*0.65f, c - r*0.45f)
                flap.close()
                canvas.drawPath(flap, pw)
            }
            "VID" -> {
                fill(white)
                canvas.drawCircle(c, c, r*0.8f, pw)
                fill(orange)
                val play = android.graphics.Path()
                play.moveTo(c - r*0.25f, c - r*0.42f)
                play.lineTo(c + r*0.5f, c)
                play.lineTo(c - r*0.25f, c + r*0.42f)
                play.close()
                canvas.drawPath(play, pw)
            }
            else -> {
                fill(white)
                canvas.drawCircle(c, c, r*0.5f, pw)
            }
        }
        return bmp
    }

    private val iconCacheActive = mutableMapOf<String, android.graphics.Bitmap>()
    private val iconCacheInactive = mutableMapOf<String, android.graphics.Bitmap>()
    private val iconResCache = mutableMapOf<String, android.graphics.Bitmap?>()

    private fun loadIconRes(abbr: String): android.graphics.Bitmap? {
        return iconResCache.getOrPut(abbr) {
            val resName = "icon_${abbr.lowercase()}"
            val resId = resources.getIdentifier(resName, "drawable", packageName)
            if (resId != 0) {
                android.graphics.BitmapFactory.decodeResource(resources, resId)
            } else {
                drawIconFallback(abbr)
            }
        }
    }

    private fun loadIconRes(abbr: String, active: Boolean): android.graphics.Bitmap? {
        val key = if (active) "${abbr}_active" else abbr
        return iconResCache.getOrPut(key) {
            val resName = if (active) "icon_${abbr.lowercase()}_active" else "icon_${abbr.lowercase()}"
            val resId = resources.getIdentifier(resName, "drawable", packageName)
            if (resId != 0) {
                android.graphics.BitmapFactory.decodeResource(resources, resId)
            } else {
                val fallbackColor = if (active) android.graphics.Color.WHITE else android.graphics.Color.parseColor("#F5A623")
                drawIconFallback(abbr, 64, fallbackColor)
            }
        }
    }

    private fun loadIconBitmap(abbr: String, active: Boolean = false): android.graphics.Bitmap? {
        return loadIconRes(abbr, active)
    }

    private fun makeCircleIcon(label: String, active: Boolean): LinearLayout {
        val size = px(48)
        val ll = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(size, size)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(if(active) col(C_ORANGE) else Color.parseColor("#4A4949"))
            }
        }
        val iconSize = (size * 0.72).toInt()
        val accentColor = if(active) android.graphics.Color.parseColor("#4A4949") else android.graphics.Color.parseColor("#F5A623")
        val bmp = loadIconRes(label, active) ?: drawIconFallback(label, iconSize, accentColor)
        val iv = android.widget.ImageView(this)
        iv.layoutParams = LinearLayout.LayoutParams(iconSize, iconSize)
        iv.setImageBitmap(bmp)
        ll.addView(iv)
        return ll
    }

    private fun col(hex:String)=Color.parseColor(hex)
    private fun px(dp:Int)=(dp*resources.displayMetrics.density).toInt()
    private fun headlineWithIcon(icon: String, text: String, textSizeSp: Float = 22f, leftPad: Int = -1): LinearLayout {
        val lp = if (leftPad < 0) px(20) else leftPad
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(-1, -2)
            setPadding(lp, px(40), px(20), px(8))
        }
        val iconV = TextView(this).apply {
            this.text = icon
            textSize = 10f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(col(C_ORANGE))
            }
            val sz = px(22)
            layoutParams = LinearLayout.LayoutParams(sz, sz).also { it.setMargins(0, 0, px(10), 0) }
        }
        val textV = TextView(this).apply {
            this.text = text
            textSize = sp(textSizeSp)
            setTextColor(col(C_DARK))
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        row.addView(iconV)
        row.addView(textV)
        return row
    }

    private fun headlineWithDrawableIcon(drawableRes: Int, text: String, textSizeSp: Float = 22f, leftPad: Int = -1): LinearLayout {
        val lp = if (leftPad < 0) px(20) else leftPad
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(-1, -2)
            setPadding(lp, px(40), px(20), px(8))
        }
        val iconV = android.widget.ImageView(this).apply {
            setImageResource(drawableRes)
            val sz = px(28)
            layoutParams = LinearLayout.LayoutParams(sz, sz).also { it.setMargins(0, 0, px(10), 0) }
            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
        }
        val textV = TextView(this).apply {
            this.text = text
            textSize = sp(textSizeSp)
            setTextColor(col(C_DARK))
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        row.addView(iconV)
        row.addView(textV)
        return row
    }

    private fun sp(size: Float) = size * fontScale
    private fun tv(text:String,size:Float,color:Int,style:Int=Typeface.NORMAL)=TextView(this).apply{this.text=text;textSize=sp(size);setTextColor(color);typeface=if(style==Typeface.BOLD)Typeface.DEFAULT_BOLD else Typeface.DEFAULT;layoutParams=LinearLayout.LayoutParams(-2,-2)}
    private fun View.lp(w:Int,h:Int){layoutParams=LinearLayout.LayoutParams(w,h)}
    private fun View.lpm(l:Int,t:Int,r:Int,b:Int){(layoutParams as? LinearLayout.LayoutParams)?.setMargins(l,t,r,b)?:run{layoutParams=LinearLayout.LayoutParams(-2,-2).also{it.setMargins(l,t,r,b)}}}
    private fun roundRect(fill:Int,radius:Float,stroke:Int?=null,strokeWidth:Float=0f)=GradientDrawable().apply{shape=GradientDrawable.RECTANGLE;cornerRadius=radius;setColor(fill);stroke?.let{setStroke(strokeWidth.toInt().coerceAtLeast(1),it)}}
    private fun leftBorderBg(bc:Int)=GradientDrawable().apply{shape=GradientDrawable.RECTANGLE;cornerRadius=px(6).toFloat();setColor(col(C_WHITE));setStroke(1,bc)}
    private fun card()=LinearLayout(this).apply{lp(-1,-2);orientation=LinearLayout.VERTICAL;val lp2=LinearLayout.LayoutParams(-1,-2);lp2.setMargins(px(16),px(6),px(16),px(6));layoutParams=lp2;elevation=2f*resources.displayMetrics.density;background=roundRect(col(C_WHITE),px(8).toFloat())}
    private fun shareScore(){val text="Mein App-Datenschutz-Score: $score/100 | Ger\u00e4te-Score: $deviceScore/100\nGemessen mit appcheck von checkmeinhandy.de";startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,text)},"Ergebnis teilen"))}
    private fun openUrl(url:String){try{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))}catch(_:Exception){}}

    private inner class SvgIconView(ctx: Context, pathData: String, var iconColor: Int) : View(ctx) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val iconPath: android.graphics.Path = try {
            PathParser.createPathFromPathData(pathData)
        } catch (e: Exception) { android.graphics.Path() }
        override fun onDraw(canvas: Canvas) {
            paint.color = iconColor
            val b = android.graphics.RectF()
            iconPath.computeBounds(b, true)
            if (b.width() <= 0f || b.height() <= 0f) return
            val s = minOf(width.toFloat(), height.toFloat()) / maxOf(b.width(), b.height())
            canvas.save()
            canvas.translate((width - b.width() * s) / 2f - b.left * s, (height - b.height() * s) / 2f - b.top * s)
            canvas.scale(s, s)
            canvas.drawPath(iconPath, paint)
            canvas.restore()
        }
    }
}
