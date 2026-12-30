package com.hclhostel.day38;
import java.math.BigDecimal;
public class SeasonalDiscount implements DiscountPolicy {
    public BigDecimal apply(BigDecimal amount) { return amount.multiply(new BigDecimal("0.90")); }
}
