package com.jx.review.controller;

import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.domain.Result;
import com.jx.review.domain.dto.FavoriteDTO;
import com.jx.review.domain.vo.FavoriteVO;
import com.jx.review.service.IFavoriteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final IFavoriteService favoriteService;

    @PostMapping
    public Result<Void> add(@Valid @RequestBody FavoriteDTO dto) {
        favoriteService.add(dto);
        return Result.ok();
    }

    @DeleteMapping
    public Result<Void> remove(@RequestParam("targetType") Integer targetType,
                               @RequestParam("targetId") Long targetId) {
        favoriteService.remove(targetType, targetId);
        return Result.ok();
    }

    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam("targetType") Integer targetType,
                                 @RequestParam("targetId") Long targetId) {
        return Result.ok(favoriteService.check(targetType, targetId));
    }

    @GetMapping("/page")
    public Result<PageDTO<FavoriteVO>> pageMine(PageQuery pageQuery,
                                                @RequestParam(required = false) Integer targetType) {
        return Result.ok(favoriteService.pageMine(pageQuery, targetType));
    }
}
