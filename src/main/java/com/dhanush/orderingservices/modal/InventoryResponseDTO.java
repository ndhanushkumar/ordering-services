package com.dhanush.orderingservices.modal;

import com.dhanush.orderingservices.exception.ErrorBlock;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryResponseDTO {

   // private Long productId;
    private Status status;
    private ErrorBlock error;

}
