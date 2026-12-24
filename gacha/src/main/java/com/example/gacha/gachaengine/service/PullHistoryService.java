package com.example.gacha.gachaengine.service;

import java.util.List;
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
import com.example.gacha.gachaengine.dto.PullResultResponse;
import com.example.gacha.gachaengine.entity.PullHistory;
import com.example.gacha.gachaengine.mapper.PullHistoryMapper;
import com.example.gacha.gachaengine.repository.PullHistoryDao;
import com.example.gacha.item.entity.Item;
import com.example.gacha.item.repository.ItemDao;

/**
 * Pull history management service.
 */
@Service
@Transactional(readOnly = true)
public class PullHistoryService {

    /** Same ceiling as {@code spring.data.web.pageable.max-page-size}, which a plain limit bypasses. */
    static final int MAX_LATEST = 100;

    private static final Set<String> SORTABLE_FIELDS = PageableSupport.sortableFields("rarity");

    private final PullHistoryDao historyDao;
    private final ItemDao itemDao;

    public PullHistoryService(PullHistoryDao historyDao, ItemDao itemDao) {
        this.historyDao = historyDao;
        this.itemDao = itemDao;
    }

    /**
     * Get one page of a user's pulls on a banner.
     */
    public PageResponse<PullResultResponse> getPullHistory(String userCode, Long bannerId, Pageable pageable) {
        return toPage(historyDao.findByUserCodeAndBannerId(userCode, bannerId,
                PageableSupport.sanitize(pageable, SORTABLE_FIELDS)));
    }

    /**
     * Get the latest pulls of a user on a banner, newest first.
     *
     * @throws IllegalArgumentException if the limit is not between 1 and {@link #MAX_LATEST}
     */
    public List<PullResultResponse> getLatestPulls(String userCode, Long bannerId, int limit) {
        if (limit < 1 || limit > MAX_LATEST) {
            throw new IllegalArgumentException("limit: must be between 1 and " + MAX_LATEST);
        }
        return toResponses(historyDao.findLatestByUserCodeAndBannerId(userCode, bannerId, limit));
    }

    /**
     * Get one page of a user's pulls of a specific rarity or higher.
     */
    public PageResponse<PullResultResponse> getPullsByRarity(String userCode, Integer minRarity, Pageable pageable) {
        return toPage(historyDao.findByUserCodeAndRarityGreaterThanEqual(userCode, minRarity,
                PageableSupport.sanitize(pageable, SORTABLE_FIELDS)));
    }

    /**
     * Get total pull count.
     */
    public long getTotalPullCount(String userCode, Long bannerId) {
        return historyDao.countByUserCodeAndBannerId(userCode, bannerId);
    }

    /**
     * Get featured pull count.
     */
    public long getFeaturedPullCount(String userCode, Long bannerId) {
        return historyDao.countFeaturedByUserCodeAndBannerId(userCode, bannerId);
    }

    /**
     * Get one page of a user's pulls across all banners.
     */
    public PageResponse<PullResultResponse> getUserPullHistory(String userCode, Pageable pageable) {
        return toPage(historyDao.findByUserCode(userCode, PageableSupport.sanitize(pageable, SORTABLE_FIELDS)));
    }

    private PageResponse<PullResultResponse> toPage(Page<PullHistory> page) {
        return PageResponse.of(page, toResponses(page.getContent()));
    }

    /** Loads the items of all rows in one query instead of one per row. */
    private List<PullResultResponse> toResponses(List<PullHistory> pulls) {
        Set<Long> itemIds = pulls.stream().map(PullHistory::getItemId).collect(Collectors.toSet());
        Map<Long, Item> items = itemDao.findAllById(itemIds).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));
        return pulls.stream().map(pull -> {
            Item item = items.get(pull.getItemId());
            if (item == null) {
                throw new IllegalArgumentException("Item not found: " + pull.getItemId());
            }
            return PullHistoryMapper.toResponse(pull, item);
        }).toList();
    }
}
