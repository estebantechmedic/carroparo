package com.techmedic.crashcart.notification.dto;

import com.techmedic.crashcart.cart.CartStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CartStatusNotification {
    private Long cartId;
    private String cartName;
    private String cartLocation;
    private CartStatus status;       // OPEN o SEALED
    private Long openingId;          // presente solo cuando status = OPEN
    private LocalDateTime timestamp;
}
