package com.example.erp.position.service;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.common.web.dto.PageResponse;
import com.example.erp.common.page.PageableSupport;
import com.example.erp.position.dto.PositionResponse;
import com.example.erp.position.entity.Position;
import com.example.erp.position.mapper.PositionMapper;
import com.example.erp.position.repository.PositionDao;

@Service
@Transactional(readOnly = true)
public class PositionService {

    /** Properties a client may sort by; anything else is rejected instead of reaching the SQL. */
    private static final Set<String> SORTABLE_FIELDS =
            PageableSupport.sortableFields("positionCode", "positionStatus");

    private final PositionDao positionDao;

    public PositionService(PositionDao positionDao) {
        this.positionDao = positionDao;
    }

    /** One page of positions. */
    public PageResponse<PositionResponse> getPositions(Pageable pageable) {
        Page<Position> page = positionDao.findAll(PageableSupport.sanitize(pageable, SORTABLE_FIELDS));
        return PageResponse.from(page, PositionMapper::toResponse);
    }
}
