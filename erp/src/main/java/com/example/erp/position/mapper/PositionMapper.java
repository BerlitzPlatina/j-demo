package com.example.erp.position.mapper;

import com.example.erp.position.dto.PositionResponse;
import com.example.erp.position.entity.Position;

/** Entity to response. */
public final class PositionMapper {

    private PositionMapper() {
    }

    public static PositionResponse toResponse(Position position) {
        return new PositionResponse(
                position.getId(),
                position.getLegalEntity() == null ? null : position.getLegalEntity().getId(),
                position.getLegacyPositionId(),
                position.getPositionCode(),
                position.getLegacyPositionCode(),
                position.getPositionName(),
                position.getPositionStatus(),
                position.getReferenceQuality(),
                position.getSource(),
                position.getCreateTime(),
                position.getLastUpdateTime());
    }
}
