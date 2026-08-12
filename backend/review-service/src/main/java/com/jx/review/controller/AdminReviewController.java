package com.jx.review.controller;

import com.jx.common.domain.Result;
import com.jx.review.domain.dto.StatusDTO;
import com.jx.review.service.IReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 评价审核（网关拦截 /api/admin/** 仅管理员可访问）
 */
@RestController
@RequestMapping("/admin/reviews")
@RequiredArgsConstructor
public class AdminReviewController {

    private final IReviewService reviewService;

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusDTO dto) {
        reviewService.updateStatus(id, dto.getStatus());
        return Result.ok();
    }
}
