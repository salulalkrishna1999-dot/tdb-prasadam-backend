package com.tdb.prasadam_backend.dto;


package com.tdb.prasadam.dto;

import java.math.BigDecimal;

public record DailyCollectionItemResponse(
        String itemName,
        Long totalQuantity,
        BigDecimal totalAmount
) {
}

