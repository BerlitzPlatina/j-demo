package com.example.erp.position.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.common.web.dto.ApiResponse;
import com.example.common.web.dto.PageResponse;
import com.example.erp.common.constant.ApiPaths;
import com.example.erp.common.constant.ErpConstants;
import com.example.erp.position.dto.PositionResponse;
import com.example.erp.position.service.PositionService;

/**
 * Position API. Every method answers with the {@link ApiResponse} envelope
 * and
 * {@link PositionResponse} transfer objects; entities never leave the service
 * layer.
 */
@RestController
@RequestMapping(ApiPaths.POSITIONS)
public class PositionController {
    private final PositionService positionService;

    public PositionController(PositionService positionService) {
        this.positionService = positionService;
    }

    /** GET /api/positions?page=0&amp;size=10&amp;sort=positionCode,asc */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PositionResponse>>> getPositions(
            @PageableDefault(size = ErpConstants.DEFAULT_PAGE_SIZE, sort = ErpConstants.ID,
                    direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(positionService.getPositions(pageable)));
    }
}
