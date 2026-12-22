package com.tdb.prasadam_backend.dto;

package com.tdb.prasadam.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public record CreateOrderRequest(

        @NotBlank(message = "Devotee name is required")
        String devoteeName,

        @NotBlank(message = "Phone number is required")
        @Pattern(
                regexp = "^[0-9]{10}$",
                message = "Phone number must contain exactly 10 digits"
        )
        String phoneNumber,

        @NotNull(message = "Collection date is required")
        LocalDate collectionDate,

        @NotBlank(message = "Collection counter is required")
        String collectionCounter,

        @NotEmpty(message = "At least one item is required")
        List<@Valid OrderItemRequest> items

) {}
