package com.example.shopping;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShoppingServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @InjectMocks
    private ShoppingService shoppingService;

    @Test
    void addToCartCreatesAndSavesNewCartItem() {
        Product product = product(1L, 10);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByProductId(1L)).thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartItem result = shoppingService.addToCart(1L, 3);

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(cartItemRepository).save(captor.capture());
        CartItem captured = captor.getValue();
        assertAll(
                () -> assertSame(product, captured.getProduct()),
                () -> assertEquals(3, captured.getQuantity()),
                () -> assertSame(captured, result)
        );
    }

    @Test
    void addToCartIncreasesExistingQuantity() {
        Product product = product(1L, 10);
        CartItem existing = new CartItem(product, 2);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByProductId(1L)).thenReturn(Optional.of(existing));
        when(cartItemRepository.save(existing)).thenReturn(existing);

        CartItem result = shoppingService.addToCart(1L, 3);

        assertAll(
                () -> assertEquals(5, result.getQuantity()),
                () -> assertSame(existing, result)
        );
        verify(cartItemRepository).save(existing);
    }

    @Test
    void invalidQuantityFailsBeforeRepositoryCalls() {
        assertThrows(
                IllegalArgumentException.class,
                () -> shoppingService.addToCart(1L, 0)
        );

        verifyNoInteractions(productRepository, cartItemRepository);
        verify(orderRepository, never()).save(any());
        verify(orderItemRepository, never()).saveAll(any());
    }

    private Product product(Long id, Integer stock) {
        Product product = new Product(
                "Coffee",
                "Fresh coffee",
                new BigDecimal("12.50"),
                stock
        );
        product.setId(id);
        return product;
    }
}
