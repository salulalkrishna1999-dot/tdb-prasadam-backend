package com.tdb.prasadam_backend.repository;


import com.tdb.prasadam.entity.PrasadamItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrasadamItemRepository
        extends JpaRepository<PrasadamItem, Long> {

    boolean existsByNameIgnoreCase(String name);
}
