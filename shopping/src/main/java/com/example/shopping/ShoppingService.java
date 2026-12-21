package com.example.shopping;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Service
public class ShoppingService {

    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public ShoppingService(
            ProductRepository productRepository,
            CartItemRepository cartItemRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository
    ) {
        this.productRepository = productRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    public Product createProduct(Product product) {
        validateProduct(product);
        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
    }

    public Product updateProduct(Long id, Product product) {
        validateProduct(product);
        Product existing = getProduct(id);
        existing.setName(product.getName().trim());
        existing.setDescription(product.getDescription());
        existing.setPrice(product.getPrice());
        existing.setStock(product.getStock());
        return productRepository.save(existing);
    }

    public CartItem addToCart(Long productId, Integer quantity) {
        validateQuantity(quantity);
        Product product = getProduct(productId);
        checkStock(product, quantity);

        CartItem cartItem = cartItemRepository.findByProductId(productId).orElse(null);
        if (cartItem == null) {
            cartItem = new CartItem(product, quantity);
        } else {
            int newQuantity = cartItem.getQuantity() + quantity;
            checkStock(product, newQuantity);
            cartItem.setQuantity(newQuantity);
        }
        return cartItemRepository.save(cartItem);
    }

    @Transactional(readOnly = true)
    public List<CartItem> getCartItems() {
        return cartItemRepository.findAll();
    }

    public CartItem updateCartQuantity(Long cartItemId, Integer quantity) {
        validateQuantity(quantity);
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new EntityNotFoundException("Cart item not found: " + cartItemId));
        checkStock(cartItem.getProduct(), quantity);
        cartItem.setQuantity(quantity);
        return cartItemRepository.save(cartItem);
    }

    public void removeCartItem(Long cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new EntityNotFoundException("Cart item not found: " + cartItemId));
        cartItemRepository.delete(cartItem);
    }

    public BigDecimal calculateCartTotal() {
        List<CartItem> cartItems = cartItemRepository.findAll();
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            BigDecimal subtotal = item.getProduct().getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(subtotal);
        }
        return total;
    }

    @Transactional
    public Order checkout() {
        List<CartItem> cartItems = cartItemRepository.findAll();
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            Product product = getProduct(cartItem.getProduct().getId());
            checkStock(product, cartItem.getQuantity());
            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            total = total.add(subtotal);
        }

        Order order = new Order(total, LocalDateTime.now());
        order = orderRepository.save(order);

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            Product product = getProduct(cartItem.getProduct().getId());
            OrderItem orderItem = new OrderItem(
                    order,
                    product,
                    cartItem.getQuantity(),
                    product.getPrice()
            );
            orderItems.add(orderItem);
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);
        }

        orderItemRepository.saveAll(orderItems);
        order.setOrderItems(orderItems);
        cartItemRepository.deleteAll();
        return order;
    }

    @Transactional(readOnly = true)
    public Order getOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + id));
        order.setOrderItems(orderItemRepository.findByOrderId(id));
        return order;
    }

    private void validateProduct(Product product) {
        if (product == null
                || product.getName() == null
                || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required");
        }
        if (product.getPrice() == null || product.getPrice().signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        if (product.getStock() == null || product.getStock() < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
    }

    private void validateQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
    }

    private void checkStock(Product product, Integer quantity) {
        if (quantity > product.getStock()) {
            throw new IllegalArgumentException(
                    "Not enough stock for product: " + product.getName()
            );
        }
    }
}
