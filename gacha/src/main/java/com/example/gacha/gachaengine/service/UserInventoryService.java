package com.example.gacha.gachaengine.service;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.common.web.dto.PageResponse;
import com.example.gacha.common.page.PageableSupport;
import com.example.gacha.gachaengine.dto.InventoryItemResponse;
import com.example.gacha.gachaengine.entity.UserInventory;
import com.example.gacha.gachaengine.repository.UserInventoryDao;
import com.example.gacha.item.entity.Item;
import com.example.gacha.item.repository.ItemDao;
import lombok.extern.slf4j.Slf4j;

/**
 * User inventory management service.
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class UserInventoryService {

    private static final Set<String> SORTABLE_FIELDS =
            PageableSupport.sortableFields("itemCode", "quantity", "timesObtained");

    private final UserInventoryDao inventoryDao;
    private final ItemDao itemDao;

    public UserInventoryService(UserInventoryDao inventoryDao, ItemDao itemDao) {
        this.inventoryDao = inventoryDao;
        this.itemDao = itemDao;
    }

    /**
     * Get one page of the user inventory (all items).
     */
    public PageResponse<InventoryItemResponse> getInventory(String userCode, Pageable pageable) {
        return toPage(inventoryDao.findByUserCode(userCode, PageableSupport.sanitize(pageable, SORTABLE_FIELDS)));
    }

    /**
     * Get one page of the user inventory (active items only).
     */
    public PageResponse<InventoryItemResponse> getActiveInventory(String userCode, Pageable pageable) {
        return toPage(inventoryDao.findByUserCodeAndActiveTrue(userCode,
                PageableSupport.sanitize(pageable, SORTABLE_FIELDS)));
    }

    /**
     * Get specific item from inventory.
     */
    public InventoryItemResponse getInventoryItem(String userCode, Long itemId) {
        return inventoryDao.findByUserCodeAndItemId(userCode, itemId)
                .map(inventory -> mapToResponse(inventory, itemDao.findById(itemId).orElse(null)))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Item not found in inventory: " + itemId));
    }

    /**
     * Get total item count in inventory.
     */
    public Integer getTotalItemCount(String userCode) {
        return inventoryDao.getTotalItemCount(userCode);
    }

    /**
     * Get number of unique item types owned.
     */
    public long getUniqueItemCount(String userCode) {
        return inventoryDao.countItemTypesOwned(userCode);
    }

    /** Loads the items of the whole page in one query instead of one per row. */
    private PageResponse<InventoryItemResponse> toPage(Page<UserInventory> page) {
        Set<Long> itemIds = page.getContent().stream().map(UserInventory::getItemId).collect(Collectors.toSet());
        Map<Long, Item> items = itemDao.findAllById(itemIds).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));
        return PageResponse.from(page, inventory -> mapToResponse(inventory, items.get(inventory.getItemId())));
    }

    private InventoryItemResponse mapToResponse(UserInventory inventory, Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item not found: " + inventory.getItemId());
        }

        return InventoryItemResponse.builder()
                .id(inventory.getId())
                .itemId(inventory.getItemId())
                .itemCode(inventory.getItemCode())
                .itemName(item.getName())
                .itemType(item.getItemType().toString())
                .rarity(item.getRarity())
                .quantity(inventory.getQuantity())
                .timesObtained(inventory.getTimesObtained())
                .itemImageUrl(item.getImageUrl())
                .build();
    }
}
