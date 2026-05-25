package com.inventory.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class StockOutRequest {
    private String recordCode;
    private Long warehouseId;
    private String outType;
    private String notes;
    private List<StockOutItemDto> items;

    @Data
    public static class StockOutItemDto {
        private Long productId;
        private Integer quantity;
        private BigDecimal unitPrice;
        private String batchNo;
    }
}
