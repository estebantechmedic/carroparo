package com.techmedic.crashcart.cart.dto;

import com.techmedic.crashcart.cart.CartStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CartResponse {

    private Long id;
    private String name;
    private String location;
    private CartStatus status;
    private String statusDisplayName;
    private String currentSealNumber;
    private Long protocolId;
    private String protocolName;
    private LocalDateTime lastOpeningAt;
}
