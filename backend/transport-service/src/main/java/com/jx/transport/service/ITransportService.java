package com.jx.transport.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.transport.domain.dto.TransportFormDTO;
import com.jx.transport.domain.po.Transport;
import com.jx.transport.domain.vo.TransportVO;

import java.time.LocalDate;
import java.util.List;

public interface ITransportService extends IService<Transport> {

    /** 前台分页查询(仅在售) */
    PageDTO<TransportVO> pageTransports(PageQuery pageQuery, Integer type, String fromCity,
                                        String toCity, LocalDate departDate);

    /** 前台详情(含舱位与最低价) */
    TransportVO getDetail(Long id);

    /** 管理员分页查询 */
    PageDTO<TransportVO> pageAdmin(PageQuery pageQuery, Integer type, Integer status);

    void create(TransportFormDTO dto);

    void update(Long id, TransportFormDTO dto);

    void updateStatus(Long id, Integer status);

    /** 内部：在售班次列表 */
    List<Transport> listOnShelf();
}
