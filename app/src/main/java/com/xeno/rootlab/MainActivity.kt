package com.xeno.rootlab

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import java.io.File
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private val bg = Color.parseColor("#030712")
    private val cardBg = Color.parseColor("#0A1428")
    private val neon = Color.parseColor("#00D4FF")
    private val blue = Color.parseColor("#2563EB")
    private val gold = Color.parseColor("#F5C542")
    private val textCol = Color.parseColor("#E6F4FF")
    private val muted = Color.parseColor("#8FB3CC")
    private val green = Color.parseColor("#22C55E")
    private val red = Color.parseColor("#F87171")
    private lateinit var content: LinearLayout
    private var lastReport = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        // Header
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(16), dp(14), dp(16), dp(8)) }
        val logo = ImageView(this).apply {
            try { setImageResource(resources.getIdentifier("xeno_logo", "drawable", packageName)) } catch (_: Exception) {}
            layoutParams = LinearLayout.LayoutParams(dp(52), dp(52))
        }
        header.addView(logo)
        val titles = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        titles.addView(tv("XENO UNIVERSAL ROOT LAB", 19f, neon, true))
        titles.addView(tv("Root Compatibility & Privilege Platform • XENO Technology", 12f, muted, false))
        header.addView(titles)
        root.addView(header)
        // Tabs
        val tabs = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val tabRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(dp(10), dp(4), dp(10), dp(4)) }
        listOf("🔍 Scanner", "👑 Root", "📱 Profiles", "💻 Session", "🛟 Guide").forEachIndexed { i, label ->
            tabRow.addView(Button(this).apply {
                text = label; setTextColor(textCol); textSize = 13f; isAllCaps = false
                background = rounded(if (i == 0) blue else cardBg, neon)
                layoutParams = LinearLayout.LayoutParams(-2, dp(42)).apply { setMargins(dp(4), 0, dp(4), 0) }
                setOnClickListener {
                    for (j in 0 until tabRow.childCount) (tabRow.getChildAt(j) as Button).background = rounded(cardBg, neon)
                    background = rounded(blue, neon)
                    when (i) { 0 -> showScanner(); 1 -> showRoot(); 2 -> showProfiles(); 3 -> showSession(); 4 -> showGuide() }
                }
            })
        }
        tabs.addView(tabRow); root.addView(tabs)
        val scroll = ScrollView(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) }
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(10), dp(14), dp(24)) }
        scroll.addView(content); root.addView(scroll)
        setContentView(root)
        showScanner()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun tv(s: String, size: Float, col: Int, bold: Boolean) = TextView(this).apply {
        text = s; textSize = size; setTextColor(col); if (bold) setTypeface(typeface, Typeface.BOLD)
        setPadding(0, dp(2), 0, dp(2))
    }
    private fun rounded(fill: Int, stroke: Int) = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(14).toFloat(); setStroke(dp(1), stroke)
    }
    private fun card(title: String): LinearLayout {
        val c = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = rounded(cardBg, Color.parseColor("#164E63"))
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(6), 0, dp(6)) }
        }
        c.addView(tv(title, 16f, neon, true)); content.addView(c); return c
    }
    private fun row(c: LinearLayout, k: String, v: String, col: Int = textCol) {
        val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(3), 0, dp(3)) }
        r.addView(tv(k, 13f, muted, false).apply { layoutParams = LinearLayout.LayoutParams(dp(150), -2) })
        r.addView(tv(v.ifBlank { "—" }, 13f, col, false).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        c.addView(r)
    }
    private fun btn(label: String, fill: Int = blue, onClick: () -> Unit) = Button(this).apply {
        text = label; setTextColor(Color.WHITE); isAllCaps = false; textSize = 14f
        background = rounded(fill, neon)
        layoutParams = LinearLayout.LayoutParams(-1, dp(48)).apply { setMargins(0, dp(6), 0, dp(6)) }
        setOnClickListener { onClick() }
    }
    private fun prop(name: String): String = try {
        val p = ProcessBuilder("/system/bin/getprop", name).redirectErrorStream(true).start()
        p.inputStream.bufferedReader().readText().trim().also { p.waitFor() }
    } catch (_: Exception) { "" }
    private fun shell(cmd: String): Pair<Int, String> = try {
        val p = ProcessBuilder("/system/bin/sh", "-c", cmd).redirectErrorStream(true).start()
        val out = p.inputStream.bufferedReader().readText().trim(); Pair(p.waitFor(), out)
    } catch (e: Exception) { Pair(-1, e.message ?: "error") }
    private fun suShell(cmd: String): Pair<Int, String> = try {
        val p = ProcessBuilder("su", "-c", cmd).redirectErrorStream(true).start()
        val out = p.inputStream.bufferedReader().readText().trim(); Pair(p.waitFor(), out)
    } catch (e: Exception) { Pair(-1, e.message ?: "su not available") }
    private fun pkgInstalled(pkg: String) = try { packageManager.getPackageInfo(pkg, 0); true } catch (_: PackageManager.NameNotFoundException) { false }

    private fun deviceInfo(): LinkedHashMap<String, String> {
        val m = linkedMapOf<String, String>()
        m["Manufacturer"] = Build.MANUFACTURER; m["Brand"] = Build.BRAND; m["Model"] = Build.MODEL
        m["Device"] = Build.DEVICE; m["Product"] = Build.PRODUCT; m["Hardware"] = Build.HARDWARE
        m["Android"] = "${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})"
        m["Security patch"] = Build.VERSION.SECURITY_PATCH ?: "unknown"
        m["Build ID"] = Build.ID; m["Fingerprint"] = Build.FINGERPRINT
        m["ABI"] = Build.SUPPORTED_ABIS.joinToString(", ")
        m["Arch"] = System.getProperty("os.arch") ?: "unknown"
        m["Kernel"] = System.getProperty("os.version") ?: "unknown"
        m["Kernel detail"] = try { File("/proc/version").readText().trim() } catch (_: Exception) { "unreadable" }
        m["SELinux"] = shell("getenforce").second.ifBlank { prop("ro.boot.selinux") }
        m["Verified boot"] = prop("ro.boot.verifiedbootstate")
        m["VBMeta state"] = prop("ro.boot.vbmeta.device_state")
        m["Flash locked"] = prop("ro.boot.flash.locked")
        m["Bootloader"] = Build.BOOTLOADER
        m["Treble"] = prop("ro.treble.enabled"); m["Dynamic partitions"] = prop("ro.boot.dynamic_partitions")
        m["A/B slots"] = prop("ro.build.ab_update")
        return m
    }

    private fun rootInfo(): LinkedHashMap<String, String> {
        val m = linkedMapOf<String, String>()
        val suPaths = listOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/su/bin/su", "/data/adb/ksu/bin/su", "/data/adb/magisk/magisk", "/data/adb/ap/bin/su")
        m["su paths found"] = suPaths.filter { File(it).exists() }.joinToString(", ").ifBlank { "none visible (may be hidden)" }
        m["Magisk app"] = if (pkgInstalled("com.topjohnwu.magisk")) "installed" else "not detected"
        m["KernelSU app"] = if (pkgInstalled("me.weishu.kernelsu")) "installed" else "not detected"
        m["APatch app"] = if (pkgInstalled("me.bmax.apatch")) "installed" else "not detected"
        m["/data/adb/magisk"] = if (File("/data/adb/magisk").exists()) "present" else "not visible without root"
        m["/data/adb/ksu"] = if (File("/data/adb/ksu").exists()) "present" else "not visible without root"
        m["/data/adb/ap"] = if (File("/data/adb/ap").exists()) "present" else "not visible without root"
        m["Test keys"] = if (Build.TAGS?.contains("test-keys") == true) "test-keys (custom build)" else (Build.TAGS ?: "")
        return m
    }

    private fun showScanner() {
        content.removeAllViews()
        val info = deviceInfo()
        val c = card("🔍 Universal Device Scanner")
        info.forEach { (k, v) -> row(c, k, v) }
        val c2 = card("⚠️ DirtyFrag — Information Only")
        c2.addView(tv("Kernel: ${info["Kernel"]}\nSecurity patch: ${info["Security patch"]}\n\nThis app does NOT include, test or run any vulnerability exploit. Kernel/patch level alone cannot confirm exploitability. Temporary-root compatibility depends on exact kernel build, config and vendor patches — no universal claim is made. Keep your device updated for security.", 13f, gold, false))
        content.addView(btn("🔄 Rescan Device") { showScanner() })
        content.addView(btn("📋 Copy Diagnostics Report") { copyReport() })
        content.addView(btn("📤 Share Diagnostics Report") { shareReport() })
    }

    private fun showRoot() {
        content.removeAllViews()
        val c = card("👑 Root Verification (Real, Never Faked)")
        rootInfo().forEach { (k, v) -> row(c, k, v, if (v.contains("installed") || v.contains("present")) green else textCol) }
        val result = tv("Tap below to request real su authorization. Your root manager will ask you to allow or deny.", 13f, muted, false)
        content.addView(btn("🔐 Test Root Access (su -c id)") {
            result.text = "Waiting for authorization…"
            thread {
                val (code, out) = suShell("id; echo ---; ls /data/adb 2>/dev/null; which ksud magisk apd 2>/dev/null")
                runOnUiThread {
                    result.text = if (code == 0 && out.contains("uid=0")) "✅ ROOT GRANTED\n$out" else "❌ Root not granted (exit $code)\n$out"
                    result.setTextColor(if (code == 0) green else red)
                }
            }
        })
        val rc = card("Result"); rc.addView(result)
        val note = card("ℹ️ Honest Status")
        note.addView(tv("No su found ≠ impossible to root, and su found ≠ safe. This app never fakes root, never patches or flashes boot images, and never installs modules silently.", 13f, muted, false))
    }

    private data class Profile(val brand: String, val methods: String, val unlock: String, val risks: String, val support: String)
    private fun profiles() = listOf(
        Profile("Samsung", "Magisk (patched AP), KernelSU (custom kernel/LKM where available), APatch (limited)", "OEM unlock in Developer Options; some carrier models cannot unlock", "Knox trips permanently, warranty/banking/OTA issues, VaultKeeper relock", "Supported on unlockable models; locked carrier models UNSUPPORTED"),
        Profile("Xiaomi / Redmi / POCO", "Magisk, KernelSU, APatch", "Mi Unlock tool, waiting period, Mi account binding", "Data wipe, anti-rollback, HyperOS restrictions on newer models", "Generally supported where unlock allowed"),
        Profile("Realme / Oppo / OnePlus", "Magisk, KernelSU (OnePlus best)", "Oppo/Realme: deep-test/in-depth unlock app (region/model dependent); OnePlus: fastboot oem unlock", "Wipe, Widevine L1→L3 possible, OTA care", "OnePlus supported; some Realme/Oppo models UNSUPPORTED"),
        Profile("Vivo", "Magisk (limited models)", "Bootloader unlock usually not officially offered", "High brick risk without official unlock", "Mostly UNSUPPORTED — no universal method"),
        Profile("Google Pixel", "Magisk, KernelSU, APatch", "fastboot flashing unlock (carrier models may be locked)", "Wipe, Play Integrity, OTA sideload care", "Best supported; carrier-locked UNSUPPORTED"),
        Profile("Motorola", "Magisk, KernelSU", "Official unlock code via Motorola site (some models excluded)", "Warranty void, wipe", "Supported on eligible models"),
        Profile("Other brands", "Magisk if bootloader unlockable + boot/init_boot image available", "Depends entirely on vendor", "Unknown — research your exact model first", "Check XDA/your model forum; never assume")
    )

    private fun showProfiles() {
        content.removeAllViews()
        val mine = Build.MANUFACTURER.lowercase()
        profiles().forEach { p ->
            val isMine = p.brand.lowercase().contains(mine) || mine.contains(p.brand.lowercase().split(" ")[0])
            val c = card((if (isMine) "⭐ " else "") + p.brand + if (isMine) "  ← your device" else "")
            row(c, "Methods", p.methods); row(c, "Unlock", p.unlock); row(c, "Risks", p.risks)
            row(c, "Support", p.support, if (p.support.contains("UNSUPPORTED")) gold else green)
        }
        val c = card("🧩 Modular Architecture")
        c.addView(tv("Each root method is a separate module: Magisk module, KernelSU module, APatch module, Temporary-root research profile. New device profiles can be added without changing the scanner core.", 13f, muted, false))
    }

    private fun showSession() {
        content.removeAllViews()
        val c = card("💻 Root Session Manager")
        c.addView(tv("Runs one command through real su, only after your confirmation. No command runs silently.", 13f, muted, false))
        val input = EditText(this).apply {
            hint = "e.g. id  •  ls /data/adb  •  getenforce"; setTextColor(textCol); setHintTextColor(muted)
            background = rounded(Color.parseColor("#020617"), neon); setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(8), 0, dp(8)) }
        }
        c.addView(input)
        val out = tv("", 13f, Color.parseColor("#7DD3FC"), false).apply { typeface = Typeface.MONOSPACE }
        content.addView(btn("▶ Run as Root (with confirmation)") {
            val cmd = input.text.toString().trim()
            if (cmd.isBlank()) { toast("Command likho age"); return@btn }
            AlertDialog.Builder(this).setTitle("Run as root?")
                .setMessage("Command:\n$cmd\n\nThis runs with full root privilege. Only continue if you understand it.")
                .setPositiveButton("Run") { _, _ ->
                    out.text = "Running…"
                    thread { val (code, o) = suShell(cmd); runOnUiThread { out.text = "[exit $code]\n$o" } }
                }.setNegativeButton("Cancel", null).show()
        })
        val oc = card("Output"); oc.addView(out)
        listOf("id", "getenforce", "ls /data/adb", "cat /proc/version", "ls /data/adb/modules 2>/dev/null || echo no-modules-visible").forEach { q ->
            content.addView(btn("⚡ $q", cardBg) { input.setText(q) })
        }
    }

    private fun showGuide() {
        content.removeAllViews()
        val items = listOf(
            "🛟 Recovery Guidance" to "• Bootloop after module: boot Safe Mode / disable modules via your root manager recovery method.\n• Keep stock boot/init_boot image backup before any modification.\n• Know your device's download/fastboot mode keys before you start.\n• Never flash another model's image.",
            "🔐 Safety Rules" to "• This app never patches/flashes boot images.\n• No exploit code is included.\n• Root = full control: only grant su to apps you trust.\n• Banking/payment apps may detect root; hiding is never guaranteed.",
            "📚 Official Sources" to "• Magisk: github.com/topjohnwu/Magisk\n• KernelSU: github.com/tiann/KernelSU\n• APatch: github.com/bmax121/APatch\nAlways download from official releases only.",
            "ℹ️ About" to "XENO UNIVERSAL ROOT LAB v1.0\nXENO Technology\nUniversal scanner + compatibility profiles + real privilege verification.\nUnsupported devices are labelled honestly — no universal root claim."
        )
        items.forEach { (t, b) -> val c = card(t); c.addView(tv(b, 13f, textCol, false)) }
        content.addView(btn("📋 Copy Diagnostics Report") { copyReport() })
        content.addView(btn("📤 Share Diagnostics Report") { shareReport() })
    }

    private fun buildReport(): String {
        val sb = StringBuilder("XENO UNIVERSAL ROOT LAB — Diagnostics\n================================\n")
        deviceInfo().forEach { (k, v) -> sb.append("$k: $v\n") }
        sb.append("\n-- Root --\n"); rootInfo().forEach { (k, v) -> sb.append("$k: $v\n") }
        sb.append("\nNote: informational only. No exploit included or tested.\n")
        lastReport = sb.toString(); return lastReport
    }
    private fun copyReport() {
        val cm = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
        cm.setPrimaryClip(android.content.ClipData.newPlainText("XENO Root Lab", buildReport()))
        toast("Report copied ✅")
    }
    private fun shareReport() {
        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"; putExtra(Intent.EXTRA_SUBJECT, "XENO Root Lab Diagnostics"); putExtra(Intent.EXTRA_TEXT, buildReport())
        }, "Share diagnostics"))
    }
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
}
