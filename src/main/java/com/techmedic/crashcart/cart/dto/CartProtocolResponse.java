package com.techmedic.crashcart.cart.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CartProtocolResponse {

    private Long id;
    private String name;
    private String description;
    private boolean active;
    private List<ProtocolItemResponse> items;
}
