package com.example.erp.position.dto;

import java.util.Date;

/** What the API answers with, so the entity never reaches the JSON layer. */
public record PositionResponse(
        Long id,
        Long legalEntityId,
        Integer legacyPositionId,
        String positionCode,
        String legacyPositionCode,
        String positionName,
        String positionStatus,
        String referenceQuality,
        String source,
        Date createTime,
        Date lastUpdateTime) {
}
