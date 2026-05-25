package com.inventory.dto;

import lombok.Data;

import java.util.List;

@Data
public class TransferRequest {
    private String transferCode;
    private Long sourceWarehouseId;
    private Long targetWarehouseId;
    private String notes;
    private List<TransferItemDto> items;

    @Data
    public static class TransferItemDto {
        private Long productId;
        private Integer quantity;
        private String batchNo;
    }
}
