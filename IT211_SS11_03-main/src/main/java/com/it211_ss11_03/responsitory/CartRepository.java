package com.it211_ss11_03.responsitory;

import com.it211_ss11_03.model.entity.ShoppingCart;
import java.util.Optional;

public interface CartRepository {
    Optional<ShoppingCart> findByUserId(String userId);
    ShoppingCart save(ShoppingCart cart);
}