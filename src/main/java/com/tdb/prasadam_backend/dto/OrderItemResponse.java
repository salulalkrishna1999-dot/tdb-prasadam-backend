package com.tdb.prasadam_backend.dto;

package com.tdb.prasadam.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long itemId,
        String itemName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {}
