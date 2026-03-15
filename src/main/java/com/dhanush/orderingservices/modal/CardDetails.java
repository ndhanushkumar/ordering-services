package com.dhanush.orderingservices.modal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardDetails{

    private String cardNumber;
    private String expiryDate;
    private String CVV;

}
