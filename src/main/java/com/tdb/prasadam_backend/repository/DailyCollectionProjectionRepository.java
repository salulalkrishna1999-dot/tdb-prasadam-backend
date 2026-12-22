package com.tdb.prasadam_backend.repository;


package com.tdb.prasadam.repository;

import com.tdb.prasadam.dto.DailyCollectionItemResponse;
import com.tdb.prasadam.entity.CustomerOrder;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface DailyCollectionProjectionRepository
        extends JpaRepository<CustomerOrder, Long> {

    @Query("""
        SELECT new com.tdb.prasadam.dto.DailyCollectionItemResponse(
            line.itemName,
            SUM(line.quantity),
            SUM(line.subtotal)
        )
        FROM CustomerOrder o
        JOIN o.items line
        WHERE o.status <> com.tdb.prasadam.entity.OrderStatus.CANCELLED
          AND o.createdAt >= :start
          AND o.createdAt < :end
        GROUP BY line.itemName
        ORDER BY line.itemName
        """)
    List<DailyCollectionItemResponse> findDailyCollection(
            @Param("start") Instant start,
            @Param("end") Instant end
    );
}
