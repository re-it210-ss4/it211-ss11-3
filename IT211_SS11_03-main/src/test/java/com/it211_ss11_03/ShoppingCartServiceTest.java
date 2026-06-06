package com.it211_ss11_03;

import com.it211_ss11_03.model.dto.ShoppingCartDto;
import com.it211_ss11_03.model.entity.Product;
import com.it211_ss11_03.model.entity.ShoppingCart;
import com.it211_ss11_03.responsitory.CartRepository;
import com.it211_ss11_03.responsitory.ProductRepository;
import com.it211_ss11_03.service.ShoppingCartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShoppingCartServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private CartRepository cartRepository;

    private ShoppingCartService shoppingCartService;
    private final String USER_ID = "USER_123";
    private final String PRODUCT_ID = "PROD_999";

    @BeforeEach
    void setUp() {
        shoppingCartService = new ShoppingCartService(productRepository, cartRepository);
    }

    @Test
    @DisplayName("Happy Path: Thêm sản phẩm mới vào giỏ hàng thành công")
    void addProduct_Success() {
        Product product = new Product(PRODUCT_ID, "Áo sơ mi", 10, 150.0);
        ShoppingCart cart = new ShoppingCart("CART_1", USER_ID);

        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(ShoppingCart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Khi gọi dịch vụ, kết quả nhận lại là DTO rõ ràng
        ShoppingCartDto updatedCartDto = shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 2);

        assertThat(updatedCartDto.getItems()).hasSize(1);
        assertThat(updatedCartDto.getItems().get(0).getQuantity()).isEqualTo(2);
        assertThat(updatedCartDto.getTotalPrice()).isEqualTo(300.0);

        verify(cartRepository, times(1)).save(any(ShoppingCart.class));
    }
}