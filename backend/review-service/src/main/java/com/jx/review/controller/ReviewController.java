package com.jx.review.controller;

import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.domain.Result;
import com.jx.review.domain.dto.ReviewCreateDTO;
import com.jx.review.domain.vo.ReviewStatsVO;
import com.jx.review.domain.vo.ReviewVO;
import com.jx.review.service.IReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final IReviewService reviewService;

    @GetMapping("/page")
    public Result<PageDTO<ReviewVO>> pageByTarget(PageQuery pageQuery,
                                                  @RequestParam("targetType") Integer targetType,
                                                  @RequestParam("targetId") Long targetId) {
        return Result.ok(reviewService.pageByTarget(pageQuery, targetType, targetId));
    }

    @GetMapping("/stats")
    public Result<ReviewStatsVO> stats(@RequestParam("targetType") Integer targetType,
                                       @RequestParam("targetId") Long targetId) {
        return Result.ok(reviewService.stats(targetType, targetId));
    }

    @GetMapping("/mine")
    public Result<PageDTO<ReviewVO>> pageMine(PageQuery pageQuery) {
        return Result.ok(reviewService.pageMine(pageQuery));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody ReviewCreateDTO dto) {
        reviewService.create(dto);
        return Result.ok();
    }

    @PostMapping("/{id}/like")
    public Result<Boolean> toggleLike(@PathVariable("id") Long id) {
        return Result.ok(reviewService.toggleLike(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable("id") Long id) {
        reviewService.remove(id);
        return Result.ok();
    }
}
