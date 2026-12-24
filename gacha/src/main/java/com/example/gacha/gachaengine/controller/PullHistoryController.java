package com.example.gacha.gachaengine.controller;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.common.web.dto.ApiResponse;
import com.example.common.web.dto.PageResponse;
import com.example.gacha.common.constant.Constants;
import com.example.gacha.gachaengine.dto.PullResultResponse;
import com.example.gacha.gachaengine.service.PullHistoryService;

import lombok.extern.slf4j.Slf4j;

/**
 * REST API for pull history.
 * 
 * API Endpoints:
 * - GET /api/gacha/history/{userCode}/{bannerId} - Get pull history
 * - GET /api/gacha/history/{userCode}/{bannerId}/latest - Get latest pulls
 * - GET /api/gacha/history/{userCode}/all - Get all user pulls
 * - GET /api/gacha/history/{userCode}/rarity - Get pulls by minimum rarity
 * 
 * Everything but {@code latest} is paged: ?page=0&amp;size=10&amp;sort=rarity,desc
 */
@Slf4j
@RestController
@RequestMapping("/api/gacha/history")
public class PullHistoryController {

    private final PullHistoryService historyService;

    public PullHistoryController(PullHistoryService historyService) {
        this.historyService = historyService;
    }

    /**
     * Get pull history for a user on a banner.
     */
    @GetMapping("/{userCode}/{bannerId}")
    public ResponseEntity<ApiResponse<PageResponse<PullResultResponse>>> getPullHistory(@PathVariable String userCode,
            @PathVariable Long bannerId,
            @PageableDefault(size = Constants.DEFAULT_PAGE_SIZE, sort = Constants.ID,
                    direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Getting pull history for user: {}, banner ID: {}", userCode, bannerId);

        PageResponse<PullResultResponse> history = historyService.getPullHistory(userCode, bannerId, pageable);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    /**
     * Get latest pulls for a user on a banner.
     */
    @GetMapping("/{userCode}/{bannerId}/latest")
    public ResponseEntity<ApiResponse<List<PullResultResponse>>> getLatestPulls(@PathVariable String userCode,
            @PathVariable Long bannerId, @RequestParam(defaultValue = "10") int limit) {
        log.info("Getting latest {} pulls for user: {}, banner ID: {}", limit, userCode, bannerId);

        List<PullResultResponse> history = historyService.getLatestPulls(userCode, bannerId, limit);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    /**
     * Get all pulls for a user across all banners.
     */
    @GetMapping("/{userCode}/all")
    public ResponseEntity<ApiResponse<PageResponse<PullResultResponse>>> getUserPullHistory(@PathVariable String userCode,
            @PageableDefault(size = Constants.DEFAULT_PAGE_SIZE, sort = Constants.ID,
                    direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Getting all pull history for user: {}", userCode);

        PageResponse<PullResultResponse> history = historyService.getUserPullHistory(userCode, pageable);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    /**
     * Get pulls by rarity for a user.
     */
    @GetMapping("/{userCode}/rarity")
    public ResponseEntity<ApiResponse<PageResponse<PullResultResponse>>> getPullsByRarity(@PathVariable String userCode,
            @RequestParam Integer minRarity,
            @PageableDefault(size = Constants.DEFAULT_PAGE_SIZE, sort = Constants.ID,
                    direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Getting pulls with rarity >= {} for user: {}", minRarity, userCode);

        PageResponse<PullResultResponse> history = historyService.getPullsByRarity(userCode, minRarity, pageable);
        return ResponseEntity.ok(ApiResponse.success(history));
    }
}
