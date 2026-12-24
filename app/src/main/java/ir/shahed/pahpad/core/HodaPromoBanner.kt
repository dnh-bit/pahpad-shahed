package ir.shahed.pahpad.core

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.net.Uri
import android.os.SystemClock
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import ir.shahed.pahpad.BuildConfig
import ir.shahed.pahpad.MainActivity

/**
 * کارتِ معرفی برنامهٔ «هدا — همراه معنوی روزانه» (اثر خود سازنده).
 *
 * کاملاً آفلاین است: هیچ درخواست شبکه‌ای ندارد و تصویرش داخل خود APK است
 * (assets/gfx/hoda_banner.jpg؛ هر فروشگاه بنر خودش را دارد). از پایین صفحه
 * بالا می‌آید، چند ثانیه می‌ماند و خودش برمی‌گردد؛ دو دکمه دارد: «بستن» و
 * «دیگر نشان نده». زدن روی تصویر، صفحهٔ برنامه در همان فروشگاه را باز می‌کند
 * (اول دیپ‌لینک فروشگاه، اگر نصب نبود لینک وب همان فروشگاه).
 *
 * اگر تصویر نهایی هنوز در assets نباشد، یک نسخهٔ متنیِ سادهٔ همان کارت
 * کشیده می‌شود تا همه‌چیز بدون آن هم کار کند.
 */
class HodaPromoBanner(private val game: MainActivity) : View(game) {

    companion object {
        const val ASSET = "gfx/hoda_banner.jpg"
        const val VISIBLE_MS = 6_000L
        const val HODA_PACKAGE = "com.hoda.hoda"
        private const val SLIDE_MS = 220L
    }

    private val d = resources.displayMetrics.density
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val imgPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val clip = Path()
    private val card = RectF()
    private val closeRect = RectF()
    private val neverRect = RectF()

    private val banner: Bitmap? = try {
        game.assets.open(ASSET).use { BitmapFactory.decodeStream(it) }
    } catch (e: Exception) {
        null
    }

    private val barH get() = dp(30f)

    private var closed = false
    private var downX = 0f
    private var downY = 0f
    private var downAt = 0L

    private fun dp(v: Float) = v * d

    /** اندازهٔ کارت متناسب با صفحه؛ نسبت تصویر (پیش‌فرض ۳:۱) رعایت می‌شود. */
    fun sizeFor(vw: Float, vh: Float): Pair<Float, Float> {
        val ratio = banner?.let { it.width.toFloat() / it.height.toFloat() } ?: 3f
        var w = vw * 0.50f
        var h = w / ratio
        val maxH = vh * 0.30f
        if (h > maxH) {
            h = maxH
            w = h * ratio
        }
        return w to (h + barH)
    }

    /** کارت را اضافه می‌کند، بالا می‌آورد و برای رفتن خودکار زمان می‌گذارد. */
    fun begin(parent: FrameLayout, w: Float, h: Float) {
        val lp = FrameLayout.LayoutParams(w.toInt(), h.toInt(), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
        lp.bottomMargin = dp(12f).toInt()
        alpha = 0f
        translationY = h
        parent.addView(this, lp)
        animate().translationY(0f).alpha(1f).setDuration(SLIDE_MS).start()
        postDelayed({ dismiss() }, VISIBLE_MS)
    }

    private fun tryOpen(uri: String): Boolean = try {
        val i = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        game.startActivity(i)
        true
    } catch (e: Exception) {
        false
    }

    /** زدن روی بنر: اول خود فروشگاه (اگر نصب باشد)، وگرنه نسخهٔ وب همان فروشگاه. */
    private fun openStore() {
        game.audio.click()
        // لینک‌ها از BuildConfig همان طعم می‌آیند؛ پس در APK هر فروشگاه
        // اصلاً رشتهٔ فروشگاه دیگر وجود ندارد (نه فقط استفاده نمی‌شود).
        if (tryOpen(BuildConfig.PROMO_DEEP) || tryOpen(BuildConfig.PROMO_WEB)) dismiss()
    }

    private fun dismiss() {
        if (closed) return
        closed = true
        animate().translationY(height.toFloat()).alpha(0f).setDuration(SLIDE_MS).withEndAction {
            (parent as? FrameLayout)?.removeView(this)
        }.start()
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = e.x
                downY = e.y
                downAt = SystemClock.uptimeMillis()
                return true
            }
            MotionEvent.ACTION_UP -> {
                val moved = kotlin.math.abs(e.x - downX) > dp(16f) || kotlin.math.abs(e.y - downY) > dp(16f)
                if (!moved && SystemClock.uptimeMillis() - downAt < 900L) {
                    if (neverRect.contains(e.x, e.y)) {
                        game.save.promoOn = false
                        game.audio.click()
                        dismiss()
                    } else if (closeRect.contains(e.x, e.y)) {
                        game.audio.click()
                        dismiss()
                    } else if (e.y < height - barH) {
                        openStore()
                    }
                }
                return true
            }
        }
        return true
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val imgH = h - barH
        val r = dp(14f)
        card.set(0f, 0f, w, h)
        clip.reset()
        clip.addRoundRect(card, r, r, Path.Direction.CW)
        c.save()
        c.clipPath(clip)

        val bmp = banner
        if (bmp != null) {
            c.drawBitmap(bmp, null, RectF(0f, 0f, w, imgH), imgPaint)
        } else {
            fill.color = Theme.PANEL_HI
            c.drawRect(0f, 0f, w, imgH, fill)
            text.typeface = Fonts.bold(context)
            text.color = Theme.MINT
            text.textSize = dp(17f)
            c.drawText("هدا — همراه معنوی روزانه", w / 2f, imgH * 0.46f, text)
            text.typeface = Fonts.regular(context)
            text.color = Theme.TEXT_DIM
            text.textSize = dp(11f)
            c.drawText("نماز، دعا، قرآن و حدیث در یک برنامه", w / 2f, imgH * 0.46f + dp(20f), text)
        }

        // نوار دکمه‌ها زیر تصویر
        fill.color = Theme.PANEL
        c.drawRect(0f, imgH, w, h, fill)
        stroke.color = Theme.LINE
        stroke.strokeWidth = dp(1f)
        c.drawLine(0f, imgH, w, imgH, stroke)

        neverRect.set(w * 0.44f, imgH, w - dp(6f), h)
        closeRect.set(dp(6f), imgH, w * 0.36f, h)

        text.typeface = Fonts.regular(context)
        text.textSize = dp(10.5f)
        text.color = Theme.TEXT_DIM
        c.drawText("بستن", closeRect.centerX(), baseline(closeRect), text)
        text.typeface = Fonts.bold(context)
        text.textSize = dp(10.5f)
        text.color = Theme.AMBER
        c.drawText("دیگر نشان نده", neverRect.centerX(), baseline(neverRect), text)

        c.restore()

        // حاشیهٔ نازک دور کارت تا روی پس‌زمینهٔ تاریک جدا دیده شود
        stroke.color = Theme.withAlpha(Theme.TEXT, 0.18f)
        stroke.strokeWidth = dp(1f)
        c.drawRoundRect(card, r, r, stroke)
    }

    private fun baseline(r: RectF): Float =
        r.centerY() - (text.ascent() + text.descent()) / 2f
}
