package com.battv.browser

import android.content.Context
import android.net.Uri
import android.util.Log
import android.util.Patterns
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.GeckoView
import org.mozilla.geckoview.StorageController
import org.mozilla.geckoview.WebExtension
import org.mozilla.geckoview.WebExtensionController
import java.io.File
import java.util.concurrent.ConcurrentHashMap

class BatTvGeckoViewManager(
    private val context: Context,
    private val geckoView: GeckoView
) {

    companion object {
        private const val TAG = "BatTvGeckoManager"

        const val BATTV_SHIELD_ID = "shield_v61@battv.browser"
        const val BATTV_SHIELD_URI = "resource://android/assets/extensions/battv_shield_v61/"

        const val NATIVE_BRIDGE_NAME = "battv_bridge"

        const val PC_MODE_USER_AGENT =
            "Mozilla/5.0 (X11; Linux x86_64; rv:130.0) Gecko/20100101 Firefox/130.0"

        private val AD_AND_POPUP_DOMAINS = hashSetOf(
            "vidoomy.com", "viwom.com", "wortise.com", "aniview.com", "primis.tech",
            "adinplay.com", "brid.tv", "doubleclick.net", "googlesyndication.com",
            "googleadservices.com", "google-analytics.com", "googletagmanager.com",
            "imasdk.googleapis.com", "static.ads-twitter.com",
            "popads.net", "popcash.net", "propellerads.com", "exoclick.com", "exosrv.com",
            "exdynsrv.com", "orbsrv.com", "magsrv.com", "realsrv.com", "juicyads.com",
            "adsterra.com", "monetag.com", "acscdn.com", "onclckmn.com", "onclicka.com",
            "onclickads.net", "hilltopads.net", "yellowishgather.com", "galaksion.com",
            "clickadu.com", "adcash.com", "richads.com", "admaven.com", "bidgear.com",
            "trafficjunky.net", "trafficstars.com", "tsyndicate.com", "rollerads.com",
            "evadav.com", "optad360.io", "teads.tv", "taboola.com", "outbrain.com",
            "mgid.com", "revcontent.com", "criteo.com", "pubmatic.com",
            "rubiconproject.com", "openx.net", "smartadserver.com", "1xbet.com",
            "bet365.com", "mostbet.com", "caliente.mx", "codere.mx", "betano.com",
            "bwin.com", "pin-up.bet", "pin-up.casino", "20bet.com", "22bet.com",
            "melbet.com", "1win.pro", "1win.com", "apuestasroyal.com",
            "pushground.com", "yllix.com", "plugrush.com", "adspyglass.com",
            "clksite.com", "clkmon.com", "betteradsystem.com", "blurtsbrerd.com",
            "capsidsflyleaf.com", "skypipevatican.com", "21wiz.com", "aarems.org",
            "phruk.org", "cartographicalrunafoulstreet.com", "chaliceguzzlerlandlord.com",
            "periodpennavigation.com", "openfpcdn.io",
            "americanacademyofthermology.org", "ydheypen.com", "runative-syndicate.com",
            "lockoutphotons.cyou", "blockadsnot.com", "jtouggwtel.com", "ywxnxynechcps.com",
            "werefilledwit.org", "dgoldsaidthewal.org",
            "d2pf0ys5xus6n.cloudfront.net", "dnhfi5nn2dt67.cloudfront.net", "d7oc8z3lu6svo.cloudfront.net",
            "twinrdsyn.com", "adsco.re", "a-ads.com", "adskeeper.com",
            "adskeeper.co.uk", "wpadmngr.com", "onmarshtompor.com", "alwingulla.com",
            "profitablecpmrate.com", "highperformanceformat.com", "effectivegatecpm.com",
            "topcreativeformat.com", "wayfarerorthodox.com", "surfe.pro",
            "go2buddyspin.com", "cactusheadroomscaling.com", "ero-advertising.com",
            "adtng.com", "xlivrdr.com", "bngpt.com", "bongacams.com",
            "livejasmin.com", "awempire.com", "jerkmate.com", "cam4.com",
            "stripchat.com", "chatmate.tv", "chatmate.com", "adxpansion.com",
            "spotscenered.info", "traforama.com", "mondiad.com",
            "t6r-rotator-marketingg.com", "rotator-marketingg.com",
            "358g46.fun", "dfuybl-bclxb.love", "fbpbpmjjg-f.club",
            "cmonbae.com", "clothoff.app", "spicyart.ai", "easyoff.ai",
            "medfoodsafety.com", "theporndude.com", "beganiwishram.com",
            "janitorprecisiontrio.com", "subgumgutwise.com", "lumbarssweepup.com",
            "fulahunslack.com", "crittereasilyhangover.com", "llvpn.com",
            "cloudflareinsights.com", "doomsarchaic.com", "ym.doomsarchaic.com",
            "users.vidy.st",
            "soakysecrets.com", "rokavitynagejy.com", "greatdexchange.com",
            "xadsmart.com", "agqhqaqfpiarm.com", "xblunfely.com", "mdstats.info",
            "d11enq2rymy0yl.cloudfront.net", "greentrafsa.com", "advtpe.com",
            "voltogruels.com", "tybacogytygogi.com",
            "rapidadexchange.com", "usrpubtrck.com", "secutorlunts.cfd",
            "ventagedecreebinnite.cyou", "nwfjkktlhmkvk.online",
            "ghr5tbb4cvo1gbyetrb866x.cfd", "xalvnqgaundhl.website", "s0-greate.net",
            "7xc5wfiyp92v65fy4.cfd", "outboxcharcomopeder.cfd", "hillscodger.qpon",
            "sxlzbz.com", "antsyunboned.com", "ozotypealisp.com",
            "nwr.mmcdn.com", "bam.nr-data.net", "analytics.google.com"
        )

        private val SCAM_AND_AD_URL_PATTERNS = listOf(
            "/popunder", "/tabunder", "/clickunder", "utm_source=pop", "ad_type=pop",
            "/apu.php", "/afu.php", "/cig.", "/0/p.", "zoneid=", "directlink",
            "reclama-tu", "felicitaciones", "spin-wheel", "lucky-winner",
            "phone-cleaner", "virus-scan", "battery-alert", "/splash.php",
            "rotator-marketing", "/adcash-lib.php", "/wp-content/plugins/advanced-ads",
            "/wp-content/ajax-handler.php", "/wp-statistics/assets/js/tracker.js",
            "syfpd=", "gtoastr.min.js", "mtoastr.min.js", "psat.min.js", "tsat.min.js",
            "/sdk/v1/p.js", "/scripts/movy.js", "/suurl5.php"
        )

        private val GECKO_DISPOSABLE_CACHE_DIRS = setOf(
            "OfflineCache",
            "thumbnails",
            "safebrowsing",
            "crashes",
            "minidumps",
            "saved-telemetry-pings",
            "datareporting"
        )

        private val GECKO_RUNTIME_STOPPED_CACHE_DIRS = setOf(
            "cache2",
            "startupCache",
            "jumpListCache",
            "shader-cache"
        )

        @Volatile
        private var sharedRuntime: GeckoRuntime? = null

        private val installedExtensions = ConcurrentHashMap<String, WebExtension>()
    }

    lateinit var runtime: GeckoRuntime
        private set

    lateinit var session: GeckoSession
        private set

    private var bridgeMessageDelegate: WebExtension.MessageDelegate? = null

    fun initialize(
        isDesktopMode: Boolean,
        messageDelegate: WebExtension.MessageDelegate
    ): GeckoSession {
        bridgeMessageDelegate = messageDelegate
        runtime = getOrCreateRuntime(context.applicationContext)

        val sessionSettings = GeckoSessionSettings.Builder()
            .usePrivateMode(false)
            .useTrackingProtection(false)
            .suspendMediaWhenInactive(true)
            .userAgentMode(
                if (isDesktopMode) GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
                else GeckoSessionSettings.USER_AGENT_MODE_MOBILE
            )
            .viewportMode(
                if (isDesktopMode) GeckoSessionSettings.VIEWPORT_MODE_DESKTOP
                else GeckoSessionSettings.VIEWPORT_MODE_MOBILE
            )
            .apply {
                if (isDesktopMode) {
                    userAgentOverride(PC_MODE_USER_AGENT)
                }
            }
            .build()

        session = GeckoSession(sessionSettings)

        setupPermissionDelegate(session)
        setupNativeShieldExtension(runtime.webExtensionController)

        session.open(runtime)
        geckoView.setDynamicToolbarMaxHeight(0)
        geckoView.setSession(session)
        session.setActive(true)
        session.setFocused(true)
        try {
            session.setPriorityHint(GeckoSession.PRIORITY_HIGH)
        } catch (_: Exception) {}

        installedExtensions[BATTV_SHIELD_ID]?.let { shieldExt ->
            attachBridgeToExtension(shieldExt)
        }

        return session
    }

    private fun getOrCreateRuntime(appContext: Context): GeckoRuntime {
        return sharedRuntime ?: synchronized(Companion) {
            sharedRuntime ?: run {
                val mozillaDir = File(appContext.filesDir, "mozilla")
                try {
                    appContext.externalCacheDir?.let { deleteDirectoryContents(it) }
                    if (mozillaDir.exists()) {
                        cleanDisposableGeckoDirs(mozillaDir, sanitizePrefs = true, runtimeStopped = true)
                    }
                } catch (_: Exception) {}

                val cfgFile = writeHighPerformanceTvGeckoConfig(appContext)
                val builder = GeckoRuntimeSettings.Builder()
                    .javaScriptEnabled(true)
                    .consoleOutput(false)
                    .remoteDebuggingEnabled(false)
                    .aboutConfigEnabled(false)
                    .doubleTapZoomingEnabled(false)
                    .inputAutoZoomEnabled(false)
                    .automaticFontSizeAdjustment(false)

                resolveAdaptiveTvDensityOverride(appContext)?.let { adaptiveDensity ->
                    builder.displayDensityOverride(adaptiveDensity)
                }

                runCatching {
                    builder.javaClass
                        .getMethod("useMaxScreenDepth", Boolean::class.javaPrimitiveType)
                        .invoke(builder, false)
                }

                if (cfgFile != null) {
                    builder.configFilePath(cfgFile.absolutePath)
                }

                GeckoRuntime.create(appContext, builder.build()).also {
                    sharedRuntime = it
                }
            }
        }
    }

    /**
     * Calcula una densidad lógica adaptativa únicamente en pantallas TV que reportan un ancho CSS
     * excesivamente estrecho (p. ej. 640px CSS en TCL 720p@2.0 o 1080p@3.0) sin alterar pantallas
     * ya amplias ni reducir globalmente el zoom en todos los dispositivos.
     */
    private fun resolveAdaptiveTvDensityOverride(appContext: Context): Float? {
        return try {
            val dm = appContext.resources.displayMetrics
            val maxPx = maxOf(dm.widthPixels, dm.heightPixels)
            val minPx = minOf(dm.widthPixels, dm.heightPixels)
            val reportedDensity = dm.density
            if (maxPx <= 0 || minPx <= 0 || reportedDensity <= 0f) return null
            val cssWidth = maxPx / reportedDensity
            if (maxPx >= 1100 && cssWidth < 920f && reportedDensity > 1.25f) {
                val targetDensity = (maxPx / 960f).coerceIn(1.0f, reportedDensity)
                if (reportedDensity - targetDensity >= 0.1f) targetDensity else null
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Perfil optimizado para Chromecast con Google TV y Android TV (TCL, Cortex-A35/A55, Mali-G31):
     * - Decodificacion por hardware (MediaCodec) con cola equilibrada (default=4, hw-accel=3, compositor=1) para evitar retencion de buffers y desincronizacion A/V.
     * - AudioSink con margen seguro (450 ms) para audio Bluetooth sin introducir desfase excesivo en VOD.
     * - Escalado adaptativo de viewport permitido via APZ (allow_zooming=true) manteniendo desactivado double-tap e input auto-zoom.
     */
    private fun writeHighPerformanceTvGeckoConfig(appContext: Context): File? {
        return try {
            val cfgFile = File(appContext.filesDir, "battv_gecko_config.yaml")
            val yamlContent = """
                prefs:
                  media.hardware-video-decoding.enabled: true
                  media.hardware-video-decoding.force-enabled: false
                  media.android-media-codec.enabled: true
                  media.android-media-codec.preferred: true
                  media.decoder.recycle.enabled: false
                  media.decoder.skip-to-next-key-frame.enabled: true
                  media.ruin-av-sync.enabled: false
                  media.audio.audiosink.threshold_ms: 450.0
                  media.video-queue.default-size: 4
                  media.video-queue.hw-accel-size: 3
                  media.video-queue.send-to-compositor-size: 1
                  media.av1.enabled: false
                  media.suspend-bkgnd-video.enabled: true
                  media.autoplay.default: 0
                  media.autoplay.blocking_policy: 0
                  media.hls.enabled: true
                  media.eme.enabled: true
                  media.mediasource.enabled: true
                  media.mediasource.mp4.enabled: true
                  media.mediasource.webm.enabled: true
                  media.cache_size: 65536
                  media.memory_cache_max_size: 24576
                  media.memory_caches_combined_limit_kb: 32768
                  media.cache_readahead_limit: 90
                  media.cache_resume_threshold: 45
                  gfx.webrender.all: true
                  gfx.webrender.software: false
                  gfx.webrender.picture-caching: true
                  gfx.webrender.batched-texture-uploads: true
                  gfx.webrender.pbo-uploads: false
                  gfx.canvas.accelerated: true
                  layers.omtp.enabled: true
                  apz.frame_delay.enabled: false
                  layout.css.backdrop-filter.enabled: false
                  layout.css.scroll-driven-animations.enabled: false
                  general.smoothScroll: false
                  general.smoothScroll.msdPhysics.enabled: false
                  nglayout.initialpaint.delay: 0
                  nglayout.initialpaint.delay_in_oopif: 0
                  browser.sessionhistory.max_total_viewers: 0
                  browser.cache.memory.enable: true
                  browser.cache.memory.capacity: 32768
                  browser.cache.disk.enable: true
                  browser.cache.disk.capacity: 8192
                  browser.cache.disk.smart_size.enabled: false
                  browser.cache.offline.enable: false
                  dom.ipc.processCount: 1
                  javascript.options.compact_on_user_inactive: false
                  javascript.options.compact_on_user_inactive_delay: 120000
                  image.cache.size: 4194304
                  image.decode-immediately.enabled: false
                  image.mem.decode_bytes_at_a_time: 16384
                  image.mem.surfacecache.max_size_kb: 6144
                  image.mem.discardable: true
                  image.mem.min_discardable_timeout_ms: 4000
                  dom.min_background_timeout_value: 2000
                  dom.timeout.throttling_delay: 4000
                  browser.safebrowsing.malware.enabled: false
                  browser.safebrowsing.phishing.enabled: false
                  browser.safebrowsing.downloads.enabled: false
                  datareporting.policy.dataSubmissionEnabled: false
                  datareporting.healthreport.uploadEnabled: false
                  toolkit.telemetry.enabled: false
                  apz.overscroll.enabled: false
                  apz.allow_zooming: true
                  apz.allow_zooming_out: true
                  formhelper.autozoom: false
                  ui.touch.radius.enabled: false
                  ui.touch.radius.topmm: 0
                  ui.touch.radius.rightmm: 0
                  ui.touch.radius.bottommm: 0
                  ui.touch.radius.leftmm: 0
                  ui.mouse.radius.enabled: false
                  ui.mouse.radius.reposition: false
                  ui.mouse.radius.topmm: 0
                  ui.mouse.radius.rightmm: 0
                  ui.mouse.radius.bottommm: 0
                  ui.mouse.radius.leftmm: 0
                  dom.disable_open_during_load: true
                  dom.popup_maximum: 0
                  full-screen-api.enabled: true
                  full-screen-api.allow-trusted-requests-only: false
                  full-screen-api.warning.delay: -1
                  full-screen-api.warning.timeout: 0
                  network.http.http3.enable: false
                  network.http.max-connections: 64
                  network.http.max-persistent-connections-per-server: 8
                  network.http.pacing.requests.enabled: false
                  network.http.sendRefererHeader: 2
                  network.dns.disablePrefetch: false
                  network.dnsCacheEntries: 256
                  network.dnsCacheExpiration: 1800
                  network.predictor.enabled: false
                  network.cookie.cookieBehavior: 0
                  network.cookie.sameSite.laxByDefault: false
                  network.cookie.sameSite.noneRequiresSecure: false
                  security.mixed_content.block_active_content: false
                  security.mixed_content.block_display_content: false
                  dom.security.https_only_mode: false
                  dom.webdriver.enabled: false
                  xpinstall.signatures.required: false
                  extensions.langpacks.signatures.required: false
            """.trimIndent()
            cfgFile.writeText(yamlContent)
            cfgFile
        } catch (e: Exception) {
            Log.w(TAG, "No se pudo escribir battv_gecko_config.yaml", e)
            null
        }
    }

    private fun setupPermissionDelegate(geckoSession: GeckoSession) {
        geckoSession.permissionDelegate = object : GeckoSession.PermissionDelegate {
            override fun onContentPermissionRequest(
                session: GeckoSession,
                perm: GeckoSession.PermissionDelegate.ContentPermission
            ): GeckoResult<Int>? {
                return when (perm.permission) {
                    GeckoSession.PermissionDelegate.PERMISSION_DESKTOP_NOTIFICATION,
                    GeckoSession.PermissionDelegate.PERMISSION_GEOLOCATION,
                    GeckoSession.PermissionDelegate.PERMISSION_PERSISTENT_STORAGE ->
                        GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY)
                    else ->
                        GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW)
                }
            }
        }
    }

    private fun setupNativeShieldExtension(controller: WebExtensionController) {
        controller.promptDelegate = object : WebExtensionController.PromptDelegate {
            override fun onOptionalPrompt(
                extension: WebExtension,
                permissions: Array<out String>,
                origins: Array<out String>
            ): GeckoResult<AllowOrDeny>? {
                return GeckoResult.allow()
            }
        }

        controller.list().accept({ existingList ->
            existingList?.forEach { ext ->
                if (ext.id != BATTV_SHIELD_ID) {
                    controller.uninstall(ext)
                }
            }
        }, {})

        controller.ensureBuiltIn(BATTV_SHIELD_URI, BATTV_SHIELD_ID).accept(
            { extension ->
                if (extension != null) {
                    installedExtensions[extension.id] = extension
                    attachBridgeToExtension(extension)
                    Log.i(TAG, "Escudo nativo activo: ${extension.id}")
                }
            },
            { err ->
                Log.e(TAG, "Error al cargar escudo nativo", err)
            }
        )
    }

    private fun attachBridgeToExtension(extension: WebExtension) {
        val delegate = bridgeMessageDelegate ?: return
        try {
            extension.setMessageDelegate(delegate, NATIVE_BRIDGE_NAME)
        } catch (_: Exception) {}
        try {
            if (::session.isInitialized) {
                session.webExtensionController.setMessageDelegate(
                    extension,
                    delegate,
                    NATIVE_BRIDGE_NAME
                )
            }
        } catch (_: Exception) {}
    }

    private fun isHostBlocked(host: String): Boolean {
        if (host.isEmpty()) return false
        if (AD_AND_POPUP_DOMAINS.contains(host)) return true
        var idx = host.indexOf('.')
        while (idx != -1) {
            val sub = host.substring(idx + 1)
            if (AD_AND_POPUP_DOMAINS.contains(sub)) return true
            idx = host.indexOf('.', idx + 1)
        }
        return false
    }

    fun isKnownAdOrPopupUri(uriString: String): Boolean {
        val parsed = runCatching { Uri.parse(uriString) }.getOrNull() ?: return false
        val host = parsed.host?.lowercase()?.removePrefix("www.") ?: ""
        if (isHostBlocked(host)) return true

        val lower = uriString.lowercase()
        for (pattern in SCAM_AND_AD_URL_PATTERNS) {
            if (lower.contains(pattern)) {
                return true
            }
        }
        val path = parsed.path ?: ""
        if (path.length > 20 && (path.startsWith("/ciG.") || path.startsWith("/cIg.") || path.contains("/0/P."))) {
            return true
        }
        return false
    }

    fun applyDisplayMode(isDesktopMode: Boolean, reloadIfActive: Boolean, currentUrl: String) {
        if (!::session.isInitialized) return
        session.settings.userAgentMode = if (isDesktopMode) {
            GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
        } else {
            GeckoSessionSettings.USER_AGENT_MODE_MOBILE
        }
        session.settings.viewportMode = if (isDesktopMode) {
            GeckoSessionSettings.VIEWPORT_MODE_DESKTOP
        } else {
            GeckoSessionSettings.VIEWPORT_MODE_MOBILE
        }
        session.settings.userAgentOverride = if (isDesktopMode) {
            PC_MODE_USER_AGENT
        } else {
            null
        }

        if (reloadIfActive && currentUrl.isNotBlank() && currentUrl != "about:blank") {
            session.stop()
            session.reload()
        }
    }

    fun isExtensionLoaded(@Suppress("UNUSED_PARAMETER") extensionId: String): Boolean {
        return installedExtensions.containsKey(BATTV_SHIELD_ID)
    }

    fun resolveInputToUrl(rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            return "https://www.google.com/"
        }

        val isHttp = trimmed.startsWith("http://", ignoreCase = true)
        val isHttps = trimmed.startsWith("https://", ignoreCase = true)
        val isAbout = trimmed.startsWith("about:", ignoreCase = true)
        val isMozExt = trimmed.startsWith("moz-extension://", ignoreCase = true)

        if (isHttp || isHttps || isAbout || isMozExt) {
            return trimmed
        }

        val looksLikeDomain = !trimmed.contains(" ") &&
            trimmed.contains(".") &&
            Patterns.WEB_URL.matcher("https://$trimmed").matches()

        return if (looksLikeDomain) {
            "https://$trimmed"
        } else {
            "https://www.google.com/search?q=${Uri.encode(trimmed)}&hl=es"
        }
    }

    fun pruneDisposableStorageNow() {
        Thread {
            try {
                context.externalCacheDir?.let { deleteDirectoryContents(it) }
                val mozillaDir = File(context.filesDir, "mozilla")
                if (mozillaDir.exists()) {
                    cleanDisposableGeckoDirs(mozillaDir)
                }
            } catch (_: Exception) {}
        }.start()
    }

    fun releasePageMemoryCaches(clearNetworkToo: Boolean = false) {
        if (::runtime.isInitialized) {
            try {
                val flags = if (clearNetworkToo) {
                    StorageController.ClearFlags.IMAGE_CACHE or
                        StorageController.ClearFlags.NETWORK_CACHE
                } else {
                    StorageController.ClearFlags.IMAGE_CACHE
                }
                runtime.storageController.clearData(flags)
            } catch (_: Exception) {}
        }
    }

    fun clearSafeCaches(onComplete: (Long) -> Unit) {
        releasePageMemoryCaches(clearNetworkToo = true)

        Thread {
            var freedBytes = 0L
            try {
                freedBytes += deleteDirectoryContents(context.cacheDir)
                context.externalCacheDir?.let { freedBytes += deleteDirectoryContents(it) }
                val mozillaDir = File(context.filesDir, "mozilla")
                if (mozillaDir.exists()) {
                    freedBytes += cleanDisposableGeckoDirs(mozillaDir)
                }
            } catch (_: Exception) {}
            onComplete(freedBytes)
        }.start()
    }

    private fun sanitizePrefsFile(prefsFile: File) {
        try {
            val sanitized = prefsFile.readLines().filterNot { line ->
                line.contains("dom.ipc.processCount") ||
                    line.contains("layers.acceleration") ||
                    line.contains("network.http.http3") ||
                    line.contains("network.http.max-connections") ||
                    line.contains("browser.cache.disk.enable") ||
                    line.contains("browser.cache.memory.capacity") ||
                    line.contains("media.cache_resume_threshold") ||
                    line.contains("media.cache_readahead_limit") ||
                    line.contains("media.memory_cache_max_size") ||
                    line.contains("media.memory_caches_combined_limit_kb") ||
                    line.contains("media.cache_size") ||
                    line.contains("media.audio.audiosink") ||
                    line.contains("media.video-queue") ||
                    line.contains("media.cubeb") ||
                    line.contains("media.decoder.recycle") ||
                    line.contains("gfx.webrender.batched-texture-uploads") ||
                    line.contains("gfx.webrender.pbo-uploads") ||
                    line.contains("apz.allow_zooming") ||
                    line.contains("formhelper.autozoom") ||
                    line.contains("image.mem.surfacecache.max_size_kb") ||
                    line.contains("image.cache.size") ||
                    line.contains("javascript.options.compact_on_user_inactive") ||
                    line.contains("force-enabled") ||
                    line.contains("skip-to-next-key-frame") ||
                    line.contains("places.history.enabled") ||
                    line.contains("browser.chrome.site_icons") ||
                    line.contains("browser.chrome.favicons") ||
                    line.contains("network.cookie.cookieBehavior") ||
                    line.contains("media.hls.enabled")
            }
            prefsFile.writeText(sanitized.joinToString("\n") + "\n")
        } catch (_: Exception) {}
    }

    private fun cleanDisposableGeckoDirs(
        dir: File,
        sanitizePrefs: Boolean = true,
        runtimeStopped: Boolean = false
    ): Long {
        var bytes = 0L
        val children = dir.listFiles() ?: return 0L
        for (child in children) {
            if (child.isDirectory) {
                if (GECKO_DISPOSABLE_CACHE_DIRS.contains(child.name) ||
                    (runtimeStopped && GECKO_RUNTIME_STOPPED_CACHE_DIRS.contains(child.name))
                ) {
                    bytes += getFolderSize(child)
                    child.deleteRecursively()
                } else if (child.name == "storage") {
                    val tempDir = File(child, "temporary")
                    if (tempDir.exists()) {
                        bytes += getFolderSize(tempDir)
                        tempDir.deleteRecursively()
                    }
                    if (runtimeStopped) {
                        val defaultDir = File(child, "default")
                        if (defaultDir.exists()) {
                            bytes += pruneStoppedStorageOriginBlobs(defaultDir)
                        }
                    }
                } else if (child.name != "extensions") {
                    bytes += cleanDisposableGeckoDirs(child, sanitizePrefs, runtimeStopped)
                }
            } else if (sanitizePrefs && child.isFile && child.name == "prefs.js") {
                sanitizePrefsFile(child)
            }
        }
        return bytes
    }

    private fun pruneStoppedStorageOriginBlobs(defaultStorageDir: File): Long {
        var bytes = 0L
        val origins = defaultStorageDir.listFiles() ?: return 0L
        for (originDir in origins) {
            if (!originDir.isDirectory) continue
            val lowerName = originDir.name.lowercase()
            if (lowerName.contains("hdfull")) {
                continue
            }
            for (heavySub in arrayOf("idb", "cache", "morgue")) {
                val sub = File(originDir, heavySub)
                if (sub.exists()) {
                    bytes += getFolderSize(sub)
                    sub.deleteRecursively()
                }
            }
            if ((!lowerName.contains("movy") && !lowerName.contains("vivarium")) || getFolderSize(originDir) > 32768L) {
                bytes += getFolderSize(originDir)
                originDir.deleteRecursively()
            }
        }
        return bytes
    }

    private fun deleteDirectoryContents(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var bytes = 0L
        val files = dir.listFiles() ?: return 0L
        for (f in files) {
            bytes += getFolderSize(f)
            f.deleteRecursively()
        }
        return bytes
    }

    private fun getFolderSize(file: File): Long {
        if (!file.exists()) return 0L
        if (!file.isDirectory) return file.length()
        var total = 0L
        val children = file.listFiles() ?: return 0L
        for (c in children) {
            total += getFolderSize(c)
        }
        return total
    }

    fun closeSessionCleanly(onShutdownComplete: (() -> Unit)? = null) {
        try {
            geckoView.releaseSession()
        } catch (_: Exception) {}
        try {
            if (::session.isInitialized) {
                session.stop()
                session.setActive(false)
                session.setFocused(false)
                session.close()
            }
        } catch (_: Exception) {}
        try {
            if (::runtime.isInitialized) {
                val rt = runtime
                sharedRuntime = null
                if (onShutdownComplete != null) {
                    rt.delegate = GeckoRuntime.Delegate {
                        Thread {
                            try {
                                context.cacheDir?.let { deleteDirectoryContents(it) }
                                context.externalCacheDir?.let { deleteDirectoryContents(it) }
                                val mozillaDir = File(context.filesDir, "mozilla")
                                if (mozillaDir.exists()) {
                                    cleanDisposableGeckoDirs(
                                        mozillaDir,
                                        sanitizePrefs = false,
                                        runtimeStopped = true
                                    )
                                }
                            } catch (_: Exception) {}
                            onShutdownComplete()
                        }.start()
                    }
                }
                rt.shutdown()
            } else {
                onShutdownComplete?.invoke()
            }
        } catch (_: Exception) {
            onShutdownComplete?.invoke()
        }
    }
}
