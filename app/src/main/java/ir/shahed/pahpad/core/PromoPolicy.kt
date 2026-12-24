package ir.shahed.pahpad.core

/**
 * تصمیمِ «کارت معرفی هدا کِی دیده شود» — کاملاً خالص (بدون اندروید) تا تست‌پذیر باشد.
 *
 * قواعد:
 *  - فقط بعد از **بردِ** یک مرحلهٔ داستانی. باخت، لغو، حالت بی‌نهایت و چالش روزانه: هرگز.
 *  - فقط در پایان «تعداد کمی از مراحل»: هر [everyNthLevel] مرحله یک بار (پیش‌فرض ۵ → ۵، ۱۰، ۱۵، …).
 *  - هر مرحله حداکثر یک بار (بردِ دوبارهٔ همان مرحله کارت را تکرار نمی‌کند).
 *  - بین دو نمایش دست‌کم [minGapMs] فاصله.
 *  - سقف کل [maxShows] نمایش در هر نصب؛ و «دیگر نشان نده» (enabled=false) همیشه خاموشش می‌کند.
 *
 * این تبلیغ هیچ ارتباط شبکه‌ای ندارد؛ فقط یک کارت داخلی است.
 */
class PromoPolicy(
    private val everyNthLevel: Int = 5,
    private val minGapMs: Long = 120_000L,
    private val maxShows: Int = 6,
) {
    fun shouldShow(
        won: Boolean,
        aborted: Boolean,
        storyOrdinal: Int,
        enabled: Boolean,
        shownCount: Int,
        lastShownMs: Long,
        lastShownOrdinal: Int,
        nowMs: Long,
    ): Boolean {
        if (!enabled) return false
        if (!won || aborted) return false
        if (storyOrdinal <= 0 || storyOrdinal % everyNthLevel != 0) return false
        if (storyOrdinal == lastShownOrdinal) return false
        if (shownCount >= maxShows) return false
        if (lastShownMs > 0L && nowMs - lastShownMs < minGapMs) return false
        return true
    }
}
