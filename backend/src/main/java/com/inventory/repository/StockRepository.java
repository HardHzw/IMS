package com.inventory.repository;

import com.inventory.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.stereotype.Repository;

import javax.persistence.LockModeType;
import javax.persistence.QueryHint;
import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "javax.persistence.lock.timeout", value = "3000"))
    Optional<Stock> findByWarehouseIdAndProductId(Long warehouseId, Long productId);

    List<Stock> findByWarehouseId(Long warehouseId);

    List<Stock> findByWarehouseIdAndProductIdIn(Long warehouseId, List<Long> productIds);

    List<Stock> findByProductIdIn(List<Long> productIds);
}
