package com.tdb.prasadam_backend.repository;


import com.tdb.prasadam.entity.PrasadamItem;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PrasadamItemRepository
        extends JpaRepository<PrasadamItem, Long> {

    boolean existsByNameIgnoreCase(String name);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT i FROM PrasadamItem i
    WHERE i.id = :itemId
    """)
    Optional<PrasadamItem> findByIdForUpdate(
            @Param("itemId") Long itemId
    );

}
