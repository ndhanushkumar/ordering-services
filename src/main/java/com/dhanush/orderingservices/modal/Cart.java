package com.dhanush.orderingservices.modal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cart {

    private String cartId;
    private String userId;
    private LocalDateTime createDateTime;
    private LocalDateTime updateDateTime;
    private List<CartItem> cartItems;
}
