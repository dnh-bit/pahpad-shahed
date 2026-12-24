package ir.shahed.pahpad

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import ir.shahed.pahpad.core.BaseScreen
import ir.shahed.pahpad.core.GameAudio
import ir.shahed.pahpad.core.Gfx
import ir.shahed.pahpad.core.HodaPromoBanner
import ir.shahed.pahpad.core.PromoPolicy
import ir.shahed.pahpad.core.SaveManager
import ir.shahed.pahpad.core.Theme
import ir.shahed.pahpad.screens.ResultScreen
import ir.shahed.pahpad.screens.SplashScreen

/**
 * تنها اکتیویتی بازی. صفحه‌ها به صورت View روی همین اکتیویتی جابه‌جا می‌شوند.
 */
class MainActivity : Activity() {

    lateinit var save: SaveManager
    lateinit var audio: GameAudio
    companion object {
        @Volatile private var crashHandlerInstalled = false
    }

    private lateinit var root: FrameLayout
    private var current: BaseScreen? = null

    private val promoPolicy = PromoPolicy()
    private var promo: HodaPromoBanner? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        save = SaveManager(this)
        audio = GameAudio(this, save)

        // ذخیرهٔ آخرین کرش برای نمایش در تنظیمات (فقط یک بار روی کل فرآیند تا اکتیویتی نشت نکند)
        if (!crashHandlerInstalled) {
            crashHandlerInstalled = true
            val appSave = SaveManager(applicationContext)
            val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { t, e ->
                appSave.reportCrash(t, e)
                defaultHandler?.uncaughtException(t, e)
            }
        }

        root = FrameLayout(this)
        root.setBackgroundColor(Theme.BG)
        setContentView(root)
        immersive()

        show(SplashScreen(this))
    }

    /** نمایش یک صفحه‌ی جدید و آزادسازی صفحه‌ی قبلی */
    fun show(screen: BaseScreen) {
        if (isFinishing || isDestroyed) return
        val prev = current
        reallyShow(screen)
        // پایان ماموریت → خروج از صفحهٔ نتیجه: شاید کارت معرفی «هدا»
        if (prev is ResultScreen) maybeShowPromo(prev)
    }

    /** کارت معرفی هدا — فقط بعد از بردِ چند مرحلهٔ داستانی، کاملاً آفلاین. */
    private fun maybeShowPromo(from: ResultScreen) {
        val now = System.currentTimeMillis()
        if (!promoPolicy.shouldShow(
                won = from.won,
                aborted = from.aborted,
                storyOrdinal = from.storyOrdinal,
                enabled = save.promoOn,
                shownCount = save.promoShown,
                lastShownMs = save.promoLastMs,
                lastShownOrdinal = save.promoLastOrdinal,
                nowMs = now,
            )) return
        val rw = root.width.toFloat()
        val rh = root.height.toFloat()
        if (rw <= 0f || rh <= 0f) return
        save.promoShown = save.promoShown + 1
        save.promoLastMs = now
        save.promoLastOrdinal = from.storyOrdinal
        promo?.let { (it.parent as? ViewGroup)?.removeView(it) }
        val card = HodaPromoBanner(this)
        val (cw, ch) = card.sizeFor(rw, rh)
        card.begin(root, cw, ch)
        promo = card
    }

    private fun reallyShow(screen: BaseScreen) {
        if (isFinishing || isDestroyed) return
        current?.let {
            it.stopLoop()
            it.onExit()
        }
        root.removeAllViews()
        root.addView(
            screen,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        current = screen
        screen.onEnter()
        screen.startLoop()
        immersive()
    }

    fun currentScreen(): BaseScreen? = current

    private fun immersive() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            )
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) immersive()
    }

    override fun onResume() {
        super.onResume()
        audio.resume()
        current?.onScreenResume()
    }

    override fun onPause() {
        super.onPause()
        current?.onScreenPause()
        audio.pause()
    }

    override fun onDestroy() {
        current?.stopLoop()
        current?.onExit()
        current = null
        root.removeAllViews()
        audio.release()
        Gfx.clear()
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        val handled = current?.onBack() ?: false
        if (!handled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) finish()
            else super.onBackPressed()
        }
    }
}
