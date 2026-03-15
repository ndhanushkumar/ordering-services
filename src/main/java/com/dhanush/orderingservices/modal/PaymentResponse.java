package com.dhanush.orderingservices.modal;

import com.dhanush.orderingservices.exception.ErrorBlock;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class PaymentResponse {
    private String cartId;
    private Double balanceAmount;
    private Boolean fulfillment;

}
