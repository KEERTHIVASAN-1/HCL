package com.example.shopping;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Shopping Cart API", description = "Product, cart, and checkout operations")
public class ShoppingController {

    private final ShoppingService service;

    public ShoppingController(ShoppingService service) {
        this.service = service;
    }

    @PostMapping("/products")
    @Operation(summary = "Add a product", description = "Creates a product in PostgreSQL")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createProduct(product));
    }

    @GetMapping("/products")
    @Operation(summary = "View all products")
    public List<Product> getAllProducts() {
        return service.getAllProducts();
    }

    @GetMapping("/products/{id}")
    @Operation(summary = "View a product by ID")
    public Product getProduct(@PathVariable Long id) {
        return service.getProduct(id);
    }

    @PutMapping("/products/{id}")
    @Operation(summary = "Update a product", description = "Updates name, description, price, and stock")
    public Product updateProduct(
            @PathVariable Long id,
            @RequestBody Product product
    ) {
        return service.updateProduct(id, product);
    }

    @PostMapping("/cart")
    @Operation(summary = "Add a product to the shared cart")
    public ResponseEntity<CartItem> addToCart(
            @Parameter(description = "Product ID") @RequestParam Long productId,
            @Parameter(description = "Quantity to add") @RequestParam Integer quantity
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addToCart(productId, quantity));
    }

    @GetMapping("/cart")
    @Operation(summary = "View the shared cart and total")
    public CartSummary getCart() {
        return new CartSummary(
                service.getCartItems(),
                service.calculateCartTotal()
        );
    }

    @PutMapping("/cart/{id}")
    @Operation(summary = "Update a cart item quantity")
    public CartItem updateCartQuantity(
            @PathVariable Long id,
            @Parameter(description = "New quantity") @RequestParam Integer quantity
    ) {
        return service.updateCartQuantity(id, quantity);
    }

    @DeleteMapping("/cart/{id}")
    @Operation(summary = "Remove a cart item")
    public ResponseEntity<Void> removeCartItem(@PathVariable Long id) {
        service.removeCartItem(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/checkout")
    @Operation(summary = "Complete checkout", description = "Creates one order and reduces stock in one transaction")
    public ResponseEntity<CheckoutResponse> checkout() {
        Order order = service.checkout();
        CheckoutResponse response = new CheckoutResponse(
                order.getId(),
                order.getTotalAmount()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/orders/{id}")
    @Operation(summary = "View order details")
    public Order getOrder(@PathVariable Long id) {
        return service.getOrder(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> handleNotFound(EntityNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(exception.getMessage());
    }

    public static class CartSummary {
        private List<CartItem> items;
        private BigDecimal total;

        public CartSummary(List<CartItem> items, BigDecimal total) {
            this.items = items;
            this.total = total;
        }

        public List<CartItem> getItems() {
            return items;
        }

        public void setItems(List<CartItem> items) {
            this.items = items;
        }

        public BigDecimal getTotal() {
            return total;
        }

        public void setTotal(BigDecimal total) {
            this.total = total;
        }
    }

    public static class CheckoutResponse {
        private Long orderId;
        private BigDecimal totalAmount;

        public CheckoutResponse(Long orderId, BigDecimal totalAmount) {
            this.orderId = orderId;
            this.totalAmount = totalAmount;
        }

        public Long getOrderId() {
            return orderId;
        }

        public void setOrderId(Long orderId) {
            this.orderId = orderId;
        }

        public BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
        }
    }
}
