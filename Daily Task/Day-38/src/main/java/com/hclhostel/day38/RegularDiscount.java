package com.hclhostel.day38;
import java.math.BigDecimal;
public class RegularDiscount implements DiscountPolicy {
    public BigDecimal apply(BigDecimal amount) { return amount; }
}
