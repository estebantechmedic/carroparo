package com.techmedic.crashcart.opening.dto;

import com.techmedic.crashcart.opening.OpeningReason;
import com.techmedic.crashcart.opening.OpeningStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class CartOpeningResponse {

    private Long id;
    private Long cartId;
    private String cartName;
    private String cartLocation;
    private LocalDate openingDate;
    private OpeningReason openingReason;
    private String openingReasonDisplayName;
    private String openingLockNumber;
    private String closingLockNumber;
    private String verifiedByName;
    private String witnessedByName;
    private String witnessedByPosition;
    private OpeningStatus status;
    private String notes;
    private List<CartOpeningLineResponse> lines;

    // Resumen de cumplimiento vs protocolo
    private int totalRequired;
    private int totalFound;
    private int totalMissing;
    private boolean compliant;
}
