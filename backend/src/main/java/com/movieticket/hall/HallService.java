package com.movieticket.hall;

import com.movieticket.common.PageResponse;
import com.movieticket.common.PageValidator;
import com.movieticket.common.exception.ApiException;
import com.movieticket.hall.dto.HallRequest;
import com.movieticket.hall.dto.HallResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HallService {

    private final HallRepository hallRepository;

    public HallService(HallRepository hallRepository) {
        this.hallRepository = hallRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<HallResponse> list(int page, int pageSize) {
        PageValidator.validate(page, pageSize);
        Page<Hall> halls = hallRepository.findAll(
                PageRequest.of(page - 1, pageSize, Sort.by(Sort.Order.asc("id")))
        );
        return PageResponse.of(halls.map(HallResponse::from));
    }

    @Transactional
    public HallResponse create(HallRequest request) {
        String name = request.name().trim();
        if (hallRepository.existsByName(name)) {
            throw new ApiException(HttpStatus.CONFLICT, "影厅名称已存在");
        }
        Hall hall = new Hall(name, request.type(), request.rowCount(), request.columnCount());
        try {
            return HallResponse.from(hallRepository.saveAndFlush(hall));
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(HttpStatus.CONFLICT, "影厅名称已存在");
        }
    }

    @Transactional
    public HallResponse update(Long id, HallRequest request) {
        Hall hall = findHall(id);
        String name = request.name().trim();
        if (hallRepository.existsByNameAndIdNot(name, id)) {
            throw new ApiException(HttpStatus.CONFLICT, "影厅名称已存在");
        }
        hall.update(name, request.type(), request.rowCount(), request.columnCount());
        try {
            return HallResponse.from(hallRepository.saveAndFlush(hall));
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(HttpStatus.CONFLICT, "影厅名称已存在");
        }
    }

    private Hall findHall(Long id) {
        return hallRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "影厅不存在"));
    }
}
