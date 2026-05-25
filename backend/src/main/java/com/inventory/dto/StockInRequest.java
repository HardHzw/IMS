package com.inventory.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class StockInRequest {
    private String recordCode;
    private Long warehouseId;
    private Long supplierId;
    private Long purchaseOrderId;
    private String notes;
    private List<StockInItemDto> items;

    @Data
    public static class StockInItemDto {
        private Long productId;
        private Integer quantity;
        private BigDecimal unitPrice;
        private String batchNo;
        private String productionDate;
        private String expiryDate;
    }
}
