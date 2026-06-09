package com.techmedic.crashcart.cart.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProtocolItemResponse {

    private Long id;
    private Long itemCatalogId;
    private String itemName;
    private String itemCategory;
    private int requiredQuantity;
    private String notes;
}
