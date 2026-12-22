package com.tdb.prasadam_backend.dto;


package com.tdb.prasadam.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DailyCollectionReportResponse(
        LocalDate reportDate,
        List<DailyCollectionItemResponse> items,
        BigDecimal totalAmount
) {
}

