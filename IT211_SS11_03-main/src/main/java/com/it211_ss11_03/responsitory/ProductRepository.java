package com.it211_ss11_03.responsitory;

import com.it211_ss11_03.model.entity.Product;

import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findById(String id);
}