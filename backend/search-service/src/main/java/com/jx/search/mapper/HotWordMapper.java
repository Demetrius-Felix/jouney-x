package com.jx.search.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.search.domain.po.HotWord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface HotWordMapper extends BaseMapper<HotWord> {

    /** 搜索计数+1 */
    @Update("UPDATE search_hot_word SET search_count = search_count + 1 WHERE word = #{word}")
    int increment(@Param("word") String word);
}
