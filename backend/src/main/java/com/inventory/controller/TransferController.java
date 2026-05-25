package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.PageResult;
import com.inventory.dto.TransferRequest;
import com.inventory.entity.StockTransfer;
import com.inventory.entity.StockTransferItem;
import com.inventory.service.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<StockTransfer>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return ResponseEntity.ok(ApiResponse.ok(transferService.list(page, pageSize)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getById(@PathVariable Long id) {
        StockTransfer transfer = transferService.getById(id);
        List<StockTransferItem> items = transferService.getItems(id);
        Map<String, Object> data = new HashMap<>();
        data.put("transfer", transfer);
        data.put("items", items);
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StockTransfer>> create(@RequestBody TransferRequest request) {
        StockTransfer transfer = new StockTransfer();
        transfer.setTransferCode(request.getTransferCode());
        transfer.setSourceWarehouseId(request.getSourceWarehouseId());
        transfer.setTargetWarehouseId(request.getTargetWarehouseId());
        transfer.setNotes(request.getNotes());
        transfer.setCreatedBy(1L);

        List<StockTransferItem> items = new ArrayList<>();
        if (request.getItems() != null) {
            for (TransferRequest.TransferItemDto dto : request.getItems()) {
                StockTransferItem item = new StockTransferItem();
                item.setProductId(dto.getProductId());
                item.setQuantity(dto.getQuantity());
                item.setBatchNo(dto.getBatchNo());
                items.add(item);
            }
        }

        return ResponseEntity.ok(ApiResponse.ok(transferService.create(transfer, items)));
    }

    @PutMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<?>> confirm(@PathVariable Long id) {
        transferService.confirm(id);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
