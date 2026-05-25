package com.inventory.repository;

import com.inventory.entity.StockOutRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockOutRecordRepository extends JpaRepository<StockOutRecord, Long> {

    Page<StockOutRecord> findByStatus(String status, Pageable pageable);
}
