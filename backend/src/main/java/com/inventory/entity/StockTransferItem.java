package com.inventory.entity;

import javax.persistence.*;
import lombok.Data;

@Entity
@Table(name = "stock_transfer_items")
@Data
public class StockTransferItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transfer_id", nullable = false)
    private Long transferId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "batch_no", length = 50)
    private String batchNo;
}
