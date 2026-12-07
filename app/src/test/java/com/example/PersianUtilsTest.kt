package com.example

import com.example.data.model.MenuItem
import com.example.data.model.OrderStatus
import com.example.util.ModularShetabGatewayAdapter
import com.example.util.NeshanBaladMapAdapter
import com.example.util.PersianUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class PersianUtilsTest {
    @Test
    fun `persian normalization unifies arabic yeh and kaf and digits`() {
        val raw = "كباب كوبيده ١۲۳"
        val normalized = PersianUtils.normalizePersian(raw)
        assertEquals("کباب کوبیده 123", normalized)
    }

    @Test
    fun `toman formatting uses persian digits and integer currency`() {
        assertEquals("۴۸۰,۰۰۰ تومان", PersianUtils.formatToman(480000))
    }

    @Test
    fun `iranian mobile validation accepts valid formats and rejects invalid`() {
        assertTrue(PersianUtils.isValidIranianMobile("09123456789"))
        assertTrue(PersianUtils.isValidIranianMobile("۰۹۱۲۳۴۵۶۷۸۹"))
        assertTrue(PersianUtils.isValidIranianMobile("+989123456789"))
        assertFalse(PersianUtils.isValidIranianMobile("12345"))
    }

    @Test
    fun `jalali calendar converts gregorian date accurately`() {
        val cal = Calendar.getInstance().apply { set(2026, Calendar.MARCH, 21) }
        val jalali = PersianUtils.toJalaliDate(cal.time)
        assertEquals("۱۴۰۵/۰۱/۰۱", jalali)
    }

    @Test
    fun `menu item parses option groups and calculates promo price`() {
        val item = MenuItem(
            priceToman = 480000L,
            promoPriceToman = 415000L,
            optionSpecs = listOf("نوع برنج|ساده:0,زعفرانی:35000|SINGLE")
        )
        assertEquals(415000, item.effectivePriceToman())
        val groups = item.parsedOptionGroups()
        assertEquals(1, groups.size)
        assertEquals(35000, groups[0].choices[1].extraPriceToman)
    }

    @Test
    fun `map and payment adapters compute distance and verify transaction`() {
        val map = NeshanBaladMapAdapter()
        val km = map.calculateDistanceKm(35.7367, 51.4094, 35.7819, 51.3752)
        assertTrue(km > 3.0)
        val gw = ModularShetabGatewayAdapter()
        assertTrue(gw.initiateAndVerify(350000, true).verified)
        assertFalse(gw.initiateAndVerify(350000, false).verified)
        assertEquals(8, OrderStatus.activeTimeline.size)
    }
}
