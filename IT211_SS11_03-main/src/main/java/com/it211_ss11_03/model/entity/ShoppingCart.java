package com.it211_ss11_03.model.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ShoppingCart {
    private String cartId;
    private String userId;
    private List<CartItem> items = new ArrayList<>();
    private double totalPrice;

    public ShoppingCart(String s, String userId) {
    }
}