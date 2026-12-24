package ir.shahed.pahpad.render

import android.graphics.BitmapFactory
import ir.shahed.pahpad.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * بنر هر فروشگاه باید واقعاً داخل همان APK باشد؛ اگر روزی کسی
 * assets یکی از دو طعم را جا بگذارد، همین تست قرمز می‌شود.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class PromoAssetTest {

    private val ctx = RuntimeEnvironment.getApplication()

    @Test fun bannerAssetExistsAndIsThreeToOne() {
        val bytes = ctx.assets.open("gfx/hoda_banner.jpg").use { it.readBytes() }
        assertTrue("حجم بنر نباید صفر باشد", bytes.size > 20_000)
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        assertNotNull("بنر باید قابل رمزگشایی باشد", bmp)
        assertTrue("نسبت تصویر باید نزدیک ۳:۱ باشد", bmp.width in 1430..1450 && bmp.height in 470..490)
    }

    @Test fun storeOfThisBuildIsKnown() {
        assertTrue(BuildConfig.PROMO_STORE == "bazaar" || BuildConfig.PROMO_STORE == "myket")
    }

    /** کنترل منفی: مسیر قدیمیِ png دیگر نباید وجود داشته باشد */
    @Test fun oldPngPathIsGone() {
        var found = true
        try {
            ctx.assets.open("gfx/hoda_banner.png").close()
        } catch (e: Exception) {
            found = false
        }
        assertFalse("مسیر قدیمی بنر نباید در APK باشد", found)
    }

    /** هر APK فقط یک بنر دارد: بنر فروشگاه دیگر نباید در آن باشد */
    @Test fun otherStoreBannerIsAbsent() {
        val other = if (BuildConfig.PROMO_STORE == "bazaar") "myket" else "bazaar"
        var found = true
        try {
            ctx.assets.open("gfx/hoda_banner_$other.jpg").close()
        } catch (e: Exception) {
            found = false
        }
        assertFalse("بنر فروشگاه دیگر نباید در این APK باشد", found)
    }
}
