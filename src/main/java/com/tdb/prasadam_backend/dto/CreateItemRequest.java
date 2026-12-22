package com.tdb.prasadam_backend.dto;

package com.tdb.prasadam.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateItemRequest(

        @NotBlank(message = "Item name is required")
        String name,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero")
        BigDecimal price,

        Boolean active
        @Positive(message = "Daily limit must be greater than zero")
                Integer dailyLimit

) {}
