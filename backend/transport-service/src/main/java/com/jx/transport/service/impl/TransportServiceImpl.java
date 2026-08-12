package com.jx.transport.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.exception.BadRequestException;
import com.jx.common.utils.BeanUtils;
import com.jx.transport.domain.dto.TransportFormDTO;
import com.jx.transport.domain.po.Transport;
import com.jx.transport.domain.po.TransportSeat;
import com.jx.transport.domain.vo.SeatVO;
import com.jx.transport.domain.vo.TransportVO;
import com.jx.transport.mapper.TransportMapper;
import com.jx.transport.mapper.TransportSeatMapper;
import com.jx.transport.service.ITransportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransportServiceImpl extends ServiceImpl<TransportMapper, Transport> implements ITransportService {

    private static final Set<String> SORTABLE = Set.of("departTime", "price");

    private final TransportSeatMapper transportSeatMapper;

    @Override
    public PageDTO<TransportVO> pageTransports(PageQuery pageQuery, Integer type, String fromCity,
                                               String toCity, LocalDate departDate) {
        var wrapper = Wrappers.<Transport>lambdaQuery()
                .eq(Transport::getStatus, 1)
                .eq(type != null, Transport::getType, type)
                .eq(StrUtil.isNotBlank(fromCity), Transport::getFromCity, fromCity)
                .eq(StrUtil.isNotBlank(toCity), Transport::getToCity, toCity)
                .ge(departDate != null, Transport::getDepartTime, departDate == null ? null : departDate.atStartOfDay())
                .lt(departDate != null, Transport::getDepartTime, departDate == null ? null : departDate.plusDays(1).atStartOfDay());
        applySort(wrapper, pageQuery);
        Page<Transport> page = page(new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        return toVOPage(page);
    }

    @Override
    public TransportVO getDetail(Long id) {
        Transport transport = getById(id);
        if (transport == null || !Objects.equals(transport.getStatus(), 1)) {
            throw new BadRequestException("班次不存在或已停售");
        }
        TransportVO vo = toVO(transport);
        List<TransportSeat> seats = transportSeatMapper.selectList(Wrappers.<TransportSeat>lambdaQuery()
                .eq(TransportSeat::getTransportId, id)
                .eq(TransportSeat::getStatus, 1)
                .orderByAsc(TransportSeat::getPrice));
        vo.setSeats(BeanUtils.copyList(seats, SeatVO.class));
        return vo;
    }

    @Override
    public PageDTO<TransportVO> pageAdmin(PageQuery pageQuery, Integer type, Integer status) {
        var wrapper = Wrappers.<Transport>lambdaQuery()
                .eq(type != null, Transport::getType, type)
                .eq(status != null, Transport::getStatus, status)
                .orderByDesc(Transport::getDepartTime);
        Page<Transport> page = page(new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        return toVOPage(page);
    }

    @Override
    public void create(TransportFormDTO dto) {
        if (!dto.getArriveTime().isAfter(dto.getDepartTime())) {
            throw new BadRequestException("到达时间必须晚于出发时间");
        }
        Transport transport = BeanUtils.copyBean(dto, Transport.class);
        transport.setStatus(1);
        save(transport);
    }

    @Override
    public void update(Long id, TransportFormDTO dto) {
        Transport transport = getById(id);
        if (transport == null) {
            throw new BadRequestException("班次不存在");
        }
        BeanUtils.copyBean(dto, transport);
        updateById(transport);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Transport transport = new Transport();
        transport.setId(id);
        transport.setStatus(status);
        updateById(transport);
    }

    @Override
    public List<Transport> listOnShelf() {
        return list(Wrappers.<Transport>lambdaQuery().eq(Transport::getStatus, 1));
    }

    private void applySort(LambdaQueryWrapper<Transport> wrapper, PageQuery pageQuery) {
        String sortBy = pageQuery.getSortBy();
        boolean asc = Boolean.TRUE.equals(pageQuery.getIsAsc());
        if ("departTime".equals(sortBy)) {
            wrapper.orderBy(true, asc, Transport::getDepartTime);
        } else {
            wrapper.orderByAsc(Transport::getDepartTime);
        }
    }

    private PageDTO<TransportVO> toVOPage(Page<Transport> page) {
        List<TransportVO> list = page.getRecords().stream().map(this::toVO).toList();
        return PageDTO.of(list, page.getTotal(), (int) page.getCurrent(), (int) page.getSize());
    }

    private TransportVO toVO(Transport transport) {
        TransportVO vo = BeanUtils.copyBean(transport, TransportVO.class);
        vo.setTypeDesc(Objects.equals(transport.getType(), 1) ? "航班" : "火车");
        List<Long> ids = List.of(transport.getId());
        Map<Long, BigDecimal> minPriceMap = transportSeatMapper.selectMinPriceByTransportIds(ids).stream()
                .collect(Collectors.toMap(
                        m -> ((Number) m.get("transportId")).longValue(),
                        m -> new BigDecimal(m.get("minPrice").toString()),
                        (a, b) -> a));
        vo.setMinPrice(minPriceMap.get(transport.getId()));
        return vo;
    }
}
