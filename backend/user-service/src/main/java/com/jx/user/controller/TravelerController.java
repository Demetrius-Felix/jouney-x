package com.jx.user.controller;

import com.jx.common.domain.Result;
import com.jx.user.domain.dto.TravelerDTO;
import com.jx.user.domain.vo.TravelerVO;
import com.jx.user.service.ITravelerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users/me/travelers")
@RequiredArgsConstructor
public class TravelerController {

    private final ITravelerService travelerService;

    @GetMapping
    public Result<List<TravelerVO>> list() {
        return Result.ok(travelerService.listMy());
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody TravelerDTO dto) {
        travelerService.add(dto);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable("id") Long id, @Valid @RequestBody TravelerDTO dto) {
        travelerService.update(id, dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable("id") Long id) {
        travelerService.remove(id);
        return Result.ok();
    }

    @PutMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable("id") Long id) {
        travelerService.setDefault(id);
        return Result.ok();
    }
}
