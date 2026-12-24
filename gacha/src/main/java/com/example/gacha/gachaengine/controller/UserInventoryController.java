package com.example.gacha.gachaengine.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.common.web.dto.ApiResponse;
import com.example.common.web.dto.PageResponse;
import com.example.gacha.common.constant.Constants;
import com.example.gacha.gachaengine.dto.InventoryItemResponse;
import com.example.gacha.gachaengine.service.UserInventoryService;

import lombok.extern.slf4j.Slf4j;

/**
 * REST API for user inventory.
 * 
 * API Endpoints:
 * - GET /api/gacha/inventory/{userCode} - Get user inventory
 * - GET /api/gacha/inventory/{userCode}/active - Get active inventory
 * - GET /api/gacha/inventory/{userCode}/item/{itemId} - Get specific inventory item
 */
@Slf4j
@RestController
@RequestMapping("/api/gacha/inventory")
public class UserInventoryController {

    private final UserInventoryService inventoryService;

    public UserInventoryController(UserInventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * Get user inventory.
     */
    @GetMapping("/{userCode}")
    public ResponseEntity<ApiResponse<PageResponse<InventoryItemResponse>>> getInventory(@PathVariable String userCode,
            @PageableDefault(size = Constants.DEFAULT_PAGE_SIZE, sort = {Constants.LAST_UPDATE_TIME, Constants.ID},
                    direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Getting inventory for user: {}", userCode);

        PageResponse<InventoryItemResponse> inventory = inventoryService.getInventory(userCode, pageable);
        return ResponseEntity.ok(ApiResponse.success(inventory));
    }

    /**
     * Get active user inventory.
     */
    @GetMapping("/{userCode}/active")
    public ResponseEntity<ApiResponse<PageResponse<InventoryItemResponse>>> getActiveInventory(@PathVariable String userCode,
            @PageableDefault(size = Constants.DEFAULT_PAGE_SIZE, sort = {Constants.LAST_UPDATE_TIME, Constants.ID},
                    direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Getting active inventory for user: {}", userCode);

        PageResponse<InventoryItemResponse> inventory = inventoryService.getActiveInventory(userCode, pageable);
        return ResponseEntity.ok(ApiResponse.success(inventory));
    }

    /**
     * Get specific inventory item.
     */
    @GetMapping("/{userCode}/item/{itemId}")
    public ResponseEntity<ApiResponse<InventoryItemResponse>> getInventoryItem(@PathVariable String userCode,
            @PathVariable Long itemId) {
        log.info("Getting inventory item {} for user: {}", itemId, userCode);

        InventoryItemResponse item = inventoryService.getInventoryItem(userCode, itemId);
        return ResponseEntity.ok(ApiResponse.success(item));
    }
}
