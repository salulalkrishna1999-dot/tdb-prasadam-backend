package com.tdb.prasadam_backend.repository;


import com.tdb.prasadam.entity.CustomerOrder;
import com.tdb.prasadam_backend.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.awt.print.Pageable;
import java.time.LocalDate;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CustomerOrderRepository
        extends JpaRepository<CustomerOrder, Long> {

    @Query("""
        SELECT o FROM CustomerOrder o
        WHERE (:phoneNumber IS NULL OR o.phoneNumber = :phoneNumber)
          AND (:collectionDate IS NULL OR o.collectionDate = :collectionDate)
          AND (:status IS NULL OR o.status = :status)
        """)
    Page<CustomerOrder> searchOrders(
            @Param("phoneNumber") String phoneNumber,
            @Param("collectionDate") LocalDate collectionDate,
            @Param("status") OrderStatus status,
            Pageable pageable
    );


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT o FROM CustomerOrder o
    WHERE o.id = :orderId
    """)
    Optional<CustomerOrder> findByIdForUpdate(
            @Param("orderId") Long orderId
    );

}
