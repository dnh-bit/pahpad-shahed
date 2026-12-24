package ir.shahed.pahpad.core

import ir.shahed.pahpad.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * لینک هر بیلد فقط باید به فروشگاه خودش برود.
 * این تست دو بار اجرا می‌شود: یک بار در بیلد bazaar، یک بار در بیلد myket.
 * کنترل منفی: رشته‌های فروشگاه رقیب نباید حتی در ثابت‌های بیلد وجود داشته باشند.
 */
class StoreLinksTest {

    @Test fun bazaarBuildOnlyLinksToBazaar() {
        val store = BuildConfig.PROMO_STORE
        assertTrue("فروشگاه بیلد باید bazaar یا myket باشد", store == "bazaar" || store == "myket")

        val deep = BuildConfig.PROMO_DEEP
        val web = BuildConfig.PROMO_WEB
        if (store == "bazaar") {
            assertEquals("bazaar://details?id=com.hoda.hoda", deep)
            assertEquals("https://cafebazaar.ir/app/com.hoda.hoda", web)
            assertFalse("بیلد کافه‌بازار نباید لینک مایکت داشته باشد", deep.contains("myket"))
            assertFalse("بیلد کافه‌بازار نباید لینک مایکت داشته باشد", web.contains("myket"))
        } else {
            assertEquals("myket://details?id=com.hoda.hoda", deep)
            assertEquals("https://myket.ir/app/com.hoda.hoda", web)
            assertFalse("بیلد مایکت نباید لینک کافه‌بازار داشته باشد", deep.contains("bazaar"))
            assertFalse("بیلد مایکت نباید لینک کافه‌بازار داشته باشد", web.contains("bazaar"))
        }
    }

    @Test fun packageIsHoda() {
        assertEquals("com.hoda.hoda", HodaPromoBanner.HODA_PACKAGE)
        assertTrue(BuildConfig.PROMO_DEEP.contains(HodaPromoBanner.HODA_PACKAGE))
    }
}
