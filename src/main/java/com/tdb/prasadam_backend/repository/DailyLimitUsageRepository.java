package com.tdb.prasadam_backend.repository;


package com.tdb.prasadam.repository;

import com.tdb.prasadam.entity.DailyLimitUsage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DailyLimitUsageRepository
        extends JpaRepository<DailyLimitUsage, Long> {

    Optional<DailyLimitUsage> findByItemIdAndCollectionDate(
            Long itemId,
            LocalDate collectionDate
    );


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT u FROM DailyLimitUsage u
    WHERE u.item.id = :itemId
      AND u.collectionDate = :collectionDate
    """)
    Optional<DailyLimitUsage> findByItemIdAndCollectionDateForUpdate(
            @Param("itemId") Long itemId,
            @Param("collectionDate") LocalDate collectionDate
    );

}

