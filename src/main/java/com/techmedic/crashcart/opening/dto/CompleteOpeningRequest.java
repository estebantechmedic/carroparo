package com.techmedic.crashcart.opening.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CompleteOpeningRequest {

    @Size(max = 30)
    private String closingLockNumber;

    @Size(max = 500)
    private String notes;
}
