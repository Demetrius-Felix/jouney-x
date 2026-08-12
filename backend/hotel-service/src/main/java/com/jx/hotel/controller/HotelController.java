package com.jx.hotel.controller;

import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.domain.Result;
import com.jx.hotel.domain.vo.HotelVO;
import com.jx.hotel.service.IHotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final IHotelService hotelService;

    @GetMapping("/page")
    public Result<PageDTO<HotelVO>> page(PageQuery pageQuery,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) String city,
                                         @RequestParam(required = false) Integer starLevel) {
        return Result.ok(hotelService.pageHotels(pageQuery, keyword, city, starLevel));
    }

    @GetMapping("/{id}")
    public Result<HotelVO> detail(@PathVariable("id") Long id) {
        return Result.ok(hotelService.getDetail(id));
    }

    @GetMapping("/cities")
    public Result<List<String>> cities() {
        return Result.ok(hotelService.listCities());
    }
}
