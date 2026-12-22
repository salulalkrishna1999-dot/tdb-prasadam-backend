package com.tdb.prasadam_backend.service;



package com.tdb.prasadam.service;

import com.tdb.prasadam.dto.DailyCollectionItemResponse;
import com.tdb.prasadam.dto.DailyCollectionReportResponse;
import com.tdb.prasadam.repository.DailyCollectionProjectionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class DailyCollectionReportService {

    private static final ZoneId BUSINESS_ZONE =
            ZoneId.of("Asia/Kolkata");

    private final DailyCollectionProjectionRepository reportRepository;

    public DailyCollectionReportService(
            DailyCollectionProjectionRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @Transactional(readOnly = true)
    public DailyCollectionReportResponse getDailyReport(
            LocalDate date) {

        // Start of the requested business day in IST.
        var start = date.atStartOfDay(BUSINESS_ZONE).toInstant();

        // Start of the following day in IST.
        var end = date.plusDays(1)
                .atStartOfDay(BUSINESS_ZONE)
                .toInstant();

        List<DailyCollectionItemResponse> items =
                reportRepository.findDailyCollection(start, end);

        // Calculate grand total from the item totals.
        BigDecimal grandTotal = items.stream()
                .map(DailyCollectionItemResponse::totalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DailyCollectionReportResponse(
                date,
                items,
                grandTotal
        );
    }
}
