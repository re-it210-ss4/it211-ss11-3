package com.it211_ss11_03.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class ShoppingCartDto {
    private String cartId;
    private String userId;
    private List<CartItemDto> items = new ArrayList<>();
    private double totalPrice;
}
