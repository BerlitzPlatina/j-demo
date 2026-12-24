package com.example.gacha.gachaengine.mapper;

import java.time.ZoneId;

import com.example.gacha.gachaengine.dto.PullResultResponse;
import com.example.gacha.gachaengine.entity.PullHistory;
import com.example.gacha.item.entity.Item;

/** The one place a pull becomes a response, so a fresh pull and its history entry look the same. */
public final class PullHistoryMapper {

    private PullHistoryMapper() {
    }

    public static PullResultResponse toResponse(PullHistory history, Item item) {
        return PullResultResponse.builder()
                .id(history.getId())
                .code(history.getCode())
                .userCode(history.getUserCode())
                .bannerCode(history.getBannerCode())
                .itemCode(history.getItemCode())
                .itemName(item.getName())
                .rarity(history.getRarity())
                .itemImageUrl(item.getImageUrl())
                .isFeatured(history.getIsFeatured())
                .pullType(history.getPullType().toString())
                .pityAtPull(history.getPityAtPull())
                .guaranteedAtPull(history.getGuaranteedAtPull())
                .softPityAtPull(history.getSoftPityAtPull())
                .wasGuaranteed(history.getWasGuaranteed())
                .pulledAt(history.getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime())
                .build();
    }
}
