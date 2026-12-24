package ir.shahed.pahpad.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** قانون نمایش کارت معرفی هدا — هر ادعا با یک کنترل منفی سنجیده می‌شود. */
class PromoPolicyTest {

    private val p = PromoPolicy(everyNthLevel = 5, minGapMs = 120_000L, maxShows = 6)

    private fun ask(
        won: Boolean = true,
        aborted: Boolean = false,
        ordinal: Int = 5,
        enabled: Boolean = true,
        shown: Int = 0,
        lastMs: Long = 0L,
        lastOrdinal: Int = 0,
        now: Long = 1_000_000L,
    ) = p.shouldShow(won, aborted, ordinal, enabled, shown, lastMs, lastOrdinal, now)

    @Test fun fifthLevelShows() {
        assertTrue(ask(ordinal = 5))
    }

    @Test fun otherLevelsDoNotShow() {
        assertFalse(ask(ordinal = 4))
        assertFalse(ask(ordinal = 6))
        assertTrue(ask(ordinal = 10))
    }

    @Test fun lossNeverShows() {
        assertFalse(ask(won = false, ordinal = 5))
        assertFalse(ask(won = false, aborted = true, ordinal = 5))
    }

    @Test fun endlessAndDailyNeverShow() {
        // حالت بی‌نهایت/چالش روزانه شمارهٔ مرحلهٔ داستانی ندارند → صفر
        assertFalse(ask(ordinal = 0))
    }

    @Test fun disabledByToggleNeverShows() {
        assertFalse(ask(enabled = false))
    }

    @Test fun sameLevelTwiceIsBlocked() {
        assertFalse(ask(ordinal = 5, lastOrdinal = 5))
    }

    @Test fun gapBlocksTooFrequent() {
        assertFalse(ask(ordinal = 10, lastOrdinal = 5, lastMs = 950_000L, now = 1_000_000L))
        assertTrue(ask(ordinal = 10, lastOrdinal = 5, lastMs = 500_000L, now = 1_000_000L))
    }

    @Test fun maxShowsCapStopsPromo() {
        assertFalse(ask(shown = 6))
    }
}
