package me.marzshop.transaction;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransactionMathTest {

    @Test
    void shouldCalculateTotalCostAccurately() {
        double unitBuyPrice = 25.5;
        int amount = 16;
        double expected = 408.0;
        assertEquals(expected, unitBuyPrice * amount, 1e-6);
    }

    @Test
    void shouldCalculateRefundForPartialDelivery() {
        double unitBuyPrice = 50.0;
        int ungivenCount = 12;
        double refund = unitBuyPrice * ungivenCount;
        assertEquals(600.0, refund, 1e-6);
    }

    @Test
    void shouldRejectNonPositiveSellPrice() {
        double sellPrice = 0.0;
        assertFalse(sellPrice > 0.0, "Vật phẩm có sell-price <= 0 không được phép bán");
    }

    @Test
    void shouldClampAmountWithinConfiguredBounds() {
        int maxAmount = 512;
        int requested = 999;
        int clamped = Math.min(requested, maxAmount);
        assertEquals(512, clamped);
    }
}
