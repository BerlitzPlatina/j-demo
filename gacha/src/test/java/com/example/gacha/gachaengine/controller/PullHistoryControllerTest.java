package com.example.gacha.gachaengine.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.gacha.exception.GachaExceptionHandler;
import com.example.gacha.gachaengine.entity.PullHistory;
import com.example.gacha.gachaengine.entity.PullType;
import com.example.gacha.gachaengine.repository.PullHistoryDao;
import com.example.gacha.gachaengine.service.PullHistoryService;
import com.example.gacha.item.entity.Item;
import com.example.gacha.item.repository.ItemDao;

/** The JSON the history endpoints answer with, and the queries behind one page. */
class PullHistoryControllerTest {

    private final PullHistoryDao historyDao = mock(PullHistoryDao.class);
    private final ItemDao itemDao = mock(ItemDao.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders
                .standaloneSetup(new PullHistoryController(new PullHistoryService(historyDao, itemDao)))
                .setControllerAdvice(new GachaExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void pageIsWrappedInTheEnvelopeAndLoadsItemsOnce() throws Exception {
        Pageable expected = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "id"));
        when(historyDao.findByUserCodeAndBannerId("u1", 1L, expected))
                .thenReturn(new PageImpl<>(List.of(pull(12L, 7L), pull(11L, 8L)), expected, 25));
        when(itemDao.findAllById(anyCollection())).thenReturn(List.of(item(7L, "Sword"), item(8L, "Bow")));

        mvc.perform(get("/api/gacha/history/u1/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data.content.length()").value(2))
                .andExpect(jsonPath("$.data.content[0].itemName").value("Sword"))
                .andExpect(jsonPath("$.data.content[1].itemName").value("Bow"))
                .andExpect(jsonPath("$.data.totalElements").value(25))
                .andExpect(jsonPath("$.data.totalPages").value(3));

        verify(itemDao, times(1)).findAllById(anyCollection());
        verify(itemDao, never()).findById(anyLong());
    }

    @Test
    void latestIsAPlainListInTheEnvelope() throws Exception {
        when(historyDao.findLatestByUserCodeAndBannerId("u1", 1L, 10)).thenReturn(List.of(pull(12L, 7L)));
        when(itemDao.findAllById(anyCollection())).thenReturn(List.of(item(7L, "Sword")));

        mvc.perform(get("/api/gacha/history/u1/1/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].itemName").value("Sword"));
    }

    @Test
    void outOfRangeLimitIsRejected() throws Exception {
        for (String limit : List.of("0", "101")) {
            mvc.perform(get("/api/gacha/history/u1/1/latest").param("limit", limit))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(400));
        }
        verifyNoInteractions(historyDao);
    }

    @Test
    void unknownSortPropertyIsRejected() throws Exception {
        mvc.perform(get("/api/gacha/history/u1/all").param("sort", "notes,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
        verify(historyDao, never()).findByUserCode(eq("u1"), any());
    }

    private static PullHistory pull(Long id, Long itemId) {
        PullHistory pull = PullHistory.builder()
                .code("pull-" + id).userCode("u1").bannerId(1L).bannerCode("b1")
                .itemId(itemId).itemCode("item-" + itemId).rarity(5).isFeatured(true)
                .pullType(PullType.SINGLE).pityAtPull(0).guaranteedAtPull(0).softPityAtPull(0)
                .wasGuaranteed(false).build();
        pull.setId(id);
        pull.setCreatedAt(new Date());
        return pull;
    }

    private static Item item(Long id, String name) {
        Item item = Item.builder().code("item-" + id).name(name).rarity(5).active(true).build();
        item.setId(id);
        return item;
    }
}
