package com.techmedic.crashcart.item.dto;

import com.techmedic.crashcart.item.ItemCategory;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ItemCatalogResponse {

    private Long id;
    private String name;
    private ItemCategory category;
    private String categoryDisplayName;
    private String invimaRegistry;
    private String inventoryCode;
    private boolean requiresLot;
}
