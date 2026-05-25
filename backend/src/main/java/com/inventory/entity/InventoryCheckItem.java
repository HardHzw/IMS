package com.inventory.entity;

import javax.persistence.*;
import lombok.Data;

@Entity
@Table(name = "inventory_check_items")
@Data
public class InventoryCheckItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "check_id", nullable = false)
    private Long checkId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "expected_quantity")
    private Integer expectedQuantity = 0;

    @Column(name = "actual_quantity")
    private Integer actualQuantity;

    private Integer variance;

    @Column(length = 500)
    private String notes;
}
