package com.example.shopping;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class CartItemTest {

    private Product product;
    private CartItem cartItem;

    @BeforeAll
    static void startSuite() {
    }

    @BeforeEach
    void createCartItem() {
        product = new Product(
                "Coffee",
                "Fresh coffee",
                new BigDecimal("12.50"),
                20
        );
        cartItem = new CartItem(product, 1);
    }

    @AfterEach
    void clearCartItem() {
        cartItem = null;
        product = null;
    }

    @AfterAll
    static void finishSuite() {
    }

    @Test
    void constructorStoresProductAndQuantity() {
        assertAll(
                () -> assertSame(product, cartItem.getProduct()),
                () -> assertEquals(1, cartItem.getQuantity())
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 10})
    void settersAcceptValidQuantities(int quantity) {
        cartItem.setQuantity(quantity);

        assertEquals(quantity, cartItem.getQuantity());
    }

    @Test
    void idCanBeAssignedByPersistence() {
        cartItem.setId(42L);

        assertEquals(42L, cartItem.getId());
    }
}
