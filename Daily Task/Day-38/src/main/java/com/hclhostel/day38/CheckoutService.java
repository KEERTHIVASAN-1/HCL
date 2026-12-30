package com.hclhostel.day38;
import java.math.BigDecimal;
public class CheckoutService {
    private final DiscountPolicy discount;
    public CheckoutService(DiscountPolicy discount) { this.discount = discount; }
    public BigDecimal total(BigDecimal amount) { return discount.apply(amount); }
}
