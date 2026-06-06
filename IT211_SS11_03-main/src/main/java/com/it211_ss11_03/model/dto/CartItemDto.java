package com.it211_ss11_03.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CartItemDto {
    private String productId;
    private String productName;
    private int quantity;
    private double unitPrice;
    private double subTotal;
}