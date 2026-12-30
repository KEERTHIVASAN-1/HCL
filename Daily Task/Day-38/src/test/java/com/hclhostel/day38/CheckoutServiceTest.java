package com.hclhostel.day38;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
class CheckoutServiceTest {
    @Test void seasonalPolicyIsInjectable() {
        assertEquals(0, new BigDecimal("90.00").compareTo(
            new CheckoutService(new SeasonalDiscount()).total(new BigDecimal("100.00"))));
    }
}
