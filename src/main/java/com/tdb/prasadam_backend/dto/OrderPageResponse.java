package com.tdb.prasadam_backend.dto;


import java.util.List;

public record OrderPageResponse(
        List<OrderResponse> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}

