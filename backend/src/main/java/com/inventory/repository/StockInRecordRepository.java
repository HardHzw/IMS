package com.inventory.repository;

import com.inventory.entity.StockInRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockInRecordRepository extends JpaRepository<StockInRecord, Long> {

    Page<StockInRecord> findByStatus(String status, Pageable pageable);
}
