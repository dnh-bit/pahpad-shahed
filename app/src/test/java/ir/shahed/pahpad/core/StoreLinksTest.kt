package ir.shahed.pahpad.core

import ir.shahed.pahpad.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** لینک هر بیلد فقط باید به فروشگاه خودش برود — کنترل منفی هم دارد. */
class StoreLinksTest {

    private val pkg = "com.hoda.hoda"

    @Test fun bazaarBuildOnlyLinksToBazaar() {
        // همین تست دو بار اجرا می‌شود: یک بار در بیلد bazaar، یک بار در بیلد myket
        val store = BuildConfig.PROMO_STORE
        assertTrue("فروشگاه بیلد باید bazaar یا myket باشد", store == "bazaar" || store == "myket")

        val deep = StoreLinks.deep(store, pkg)
        val web = StoreLinks.web(store, pkg)
        if (store == "bazaar") {
            assertEquals("bazaar://details?id=$pkg", deep)
            assertEquals("https://cafebazaar.ir/app/$pkg", web)
            assertFalse("بیلد کافه‌بازار نباید لینک مایکت داشته باشد", deep.contains("myket"))
            assertFalse("بیلد کافه‌بازار نباید لینک مایکت داشته باشد", web.contains("myket"))
        } else {
            assertEquals("myket://details?id=$pkg", deep)
            assertEquals("https://myket.ir/app/$pkg", web)
            assertFalse("بیلد مایکت نباید لینک کافه‌بازار داشته باشد", deep.contains("bazaar"))
            assertFalse("بیلد مایکت نباید لینک کافه‌بازار داشته باشد", web.contains("bazaar"))
        }
    }

    @Test fun packageIsHoda() {
        assertEquals("com.hoda.hoda", HodaPromoBanner.HODA_PACKAGE)
    }
}
