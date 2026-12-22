package com.tdb.prasadam_backend.repository;


package com.tdb.prasadam.repository;

import com.tdb.prasadam.entity.DailyLimitUsage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface DailyLimitUsageRepository
        extends JpaRepository<DailyLimitUsage, Long> {

    Optional<DailyLimitUsage> findByItemIdAndCollectionDate(
            Long itemId,
            LocalDate collectionDate
    );
}

