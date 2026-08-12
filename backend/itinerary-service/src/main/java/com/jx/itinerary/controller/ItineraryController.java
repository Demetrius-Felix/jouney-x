package com.jx.itinerary.controller;

import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.domain.Result;
import com.jx.itinerary.domain.dto.ItemCreateDTO;
import com.jx.itinerary.domain.dto.ItineraryCreateDTO;
import com.jx.itinerary.domain.dto.ItineraryUpdateDTO;
import com.jx.itinerary.domain.vo.ItineraryVO;
import com.jx.itinerary.service.IItineraryService;
import com.jx.itinerary.service.IItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/itineraries")
@RequiredArgsConstructor
public class ItineraryController {

    private final IItineraryService itineraryService;
    private final IItemService itemService;

    // ---------- 行程 ----------
    @GetMapping("/page")
    public Result<PageDTO<ItineraryVO>> pageMine(PageQuery pageQuery,
                                                 @RequestParam(required = false) Integer status) {
        return Result.ok(itineraryService.pageMine(pageQuery, status));
    }

    @GetMapping("/shared")
    public Result<PageDTO<ItineraryVO>> pageShared(PageQuery pageQuery) {
        return Result.ok(itineraryService.pageShared(pageQuery));
    }

    @PostMapping
    public Result<ItineraryVO> create(@Valid @RequestBody ItineraryCreateDTO dto) {
        return Result.ok(itineraryService.create(dto));
    }

    @GetMapping("/{id}")
    public Result<ItineraryVO> detail(@PathVariable("id") Long id) {
        return Result.ok(itineraryService.getDetail(id));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable("id") Long id, @Valid @RequestBody ItineraryUpdateDTO dto) {
        itineraryService.update(id, dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable("id") Long id) {
        itineraryService.remove(id);
        return Result.ok();
    }

    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable("id") Long id) {
        itineraryService.publish(id);
        return Result.ok();
    }

    // ---------- 行程项 ----------
    @GetMapping("/{id}/items")
    public Result<List<com.jx.itinerary.domain.vo.ItemVO>> items(@PathVariable("id") Long id) {
        return Result.ok(itemService.listByItinerary(id));
    }

    @PostMapping("/{id}/items")
    public Result<Void> addItem(@PathVariable("id") Long id, @Valid @RequestBody ItemCreateDTO dto) {
        itemService.add(id, dto);
        return Result.ok();
    }

    @PutMapping("/{id}/items/{itemId}")
    public Result<Void> updateItem(@PathVariable("id") Long id, @PathVariable("itemId") Long itemId,
                                   @Valid @RequestBody ItemCreateDTO dto) {
        itemService.update(itemId, dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public Result<Void> removeItem(@PathVariable("id") Long id, @PathVariable("itemId") Long itemId) {
        itemService.remove(itemId);
        return Result.ok();
    }
}
