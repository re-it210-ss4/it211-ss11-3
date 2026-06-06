package com.it211_ss11_03.service;
import com.it211_ss11_03.model.dto.CartItemDto;
import com.it211_ss11_03.model.dto.ShoppingCartDto;
import com.it211_ss11_03.model.entity.CartItem;
import com.it211_ss11_03.model.entity.Product;
import com.it211_ss11_03.model.entity.ShoppingCart;
import com.it211_ss11_03.responsitory.CartRepository;
import com.it211_ss11_03.responsitory.ProductRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ShoppingCartService {

    private final ProductRepository productRepository;
    private final CartRepository cartRepository;

    public ShoppingCartService(ProductRepository productRepository, CartRepository cartRepository) {
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
    }

    private ShoppingCart getOrCreateCart(String userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> new ShoppingCart("CART_" + userId, userId));
    }

    private void recalculateTotalPrice(ShoppingCart cart) {
        double total = 0;
        for (CartItem item : cart.getItems()) {
            Optional<Product> productOpt = productRepository.findById(item.getProductId());
            if (productOpt.isPresent()) {
                total += productOpt.get().getCurrentPrice() * item.getQuantity();
            }
        }
        cart.setTotalPrice(total);
    }

    // Ánh xạ (Map) dữ liệu từ Model Entity sang DTO để trả về Client an toàn
    public ShoppingCartDto convertToDto(ShoppingCart cart) {
        List<CartItemDto> itemDtos = cart.getItems().stream().map(item -> {
            Optional<Product> productOpt = productRepository.findById(item.getProductId());
            String productName = productOpt.map(Product::getName).orElse("Sản phẩm đã ngừng kinh doanh");
            double unitPrice = productOpt.map(Product::getCurrentPrice).orElse(0.0);
            double subTotal = unitPrice * item.getQuantity();

            return new CartItemDto(item.getProductId(), productName, item.getQuantity(), unitPrice, subTotal);
        }).collect(Collectors.toList());

        return new ShoppingCartDto(cart.getCartId(), cart.getUserId(), itemDtos, cart.getTotalPrice());
    }

    public ShoppingCartDto addProductToCart(String userId, String productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        if (product.getStockQuantity() < quantity) {
            throw new IllegalArgumentException("Not enough stock available");
        }

        ShoppingCart cart = getOrCreateCart(userId);

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            int newQuantity = existingItem.get().getQuantity() + quantity;
            if (product.getStockQuantity() < newQuantity) {
                throw new IllegalArgumentException("Combined quantity exceeds available stock");
            }
            existingItem.get().setQuantity(newQuantity);
        } else {
            cart.getItems().add(new CartItem(productId, quantity));
        }

        recalculateTotalPrice(cart);
        return convertToDto(cartRepository.save(cart));
    }

    public ShoppingCartDto updateProductQuantity(String userId, String productId, int newQuantity) {
        if (newQuantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        ShoppingCart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));

        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item not found in cart"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        if (product.getStockQuantity() < newQuantity) {
            throw new IllegalArgumentException("Requested quantity exceeds dynamic current stock");
        }

        cartItem.setQuantity(newQuantity);
        recalculateTotalPrice(cart);
        return convertToDto(cartRepository.save(cart));
    }

    public ShoppingCartDto removeProductFromCart(String userId, String productId) {
        ShoppingCart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));

        boolean removed = cart.getItems().removeIf(item -> item.getProductId().equals(productId));
        if (!removed) {
            throw new IllegalArgumentException("Item not found in cart");
        }

        recalculateTotalPrice(cart);
        return convertToDto(cartRepository.save(cart));
    }
}