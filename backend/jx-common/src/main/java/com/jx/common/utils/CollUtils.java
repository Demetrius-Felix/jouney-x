package com.jx.common.utils;

import cn.hutool.core.collection.CollUtil;

import java.util.Collection;
import java.util.List;

public class CollUtils {

    public static <T> boolean isEmpty(Collection<T> coll) {
        return CollUtil.isEmpty(coll);
    }

    public static <T> boolean isNotEmpty(Collection<T> coll) {
        return !isEmpty(coll);
    }

    public static <T> List<T> emptyToNull(List<T> list) {
        return isEmpty(list) ? null : list;
    }
}
