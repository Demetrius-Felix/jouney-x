package com.jx.common.utils;

import cn.hutool.core.bean.BeanUtil;
import com.jx.common.domain.PageDTO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * Bean 拷贝工具：PO/VO/DTO 互转
 */
public class BeanUtils {

    public static <T> T copyBean(Object source, Class<T> target) {
        if (source == null) {
            return null;
        }
        return BeanUtil.toBean(source, target);
    }

    /** 将 source 属性拷贝到已有对象 target 中 */
    public static void copyBean(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }
        BeanUtil.copyProperties(source, target);
    }

    public static <T> List<T> copyList(List<?> source, Class<T> target) {
        if (source == null || source.isEmpty()) {
            return List.of();
        }
        return source.stream().map(s -> copyBean(s, target)).toList();
    }

    public static <R> PageDTO<R> toBeanPage(Page<?> page, Class<R> target) {
        return PageDTO.of(copyList(page.getRecords(), target), page.getTotal(),
                (int) page.getCurrent(), (int) page.getSize());
    }
}
