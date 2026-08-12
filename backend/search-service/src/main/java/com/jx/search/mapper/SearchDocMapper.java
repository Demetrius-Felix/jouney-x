package com.jx.search.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jx.search.domain.po.SearchDoc;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SearchDocMapper extends BaseMapper<SearchDoc> {

    /** 联想词：文档标题前缀匹配 + 副标题匹配 */
    @Select("SELECT DISTINCT title FROM search_doc " +
            "WHERE status = 1 AND title LIKE CONCAT(#{q}, '%') LIMIT #{limit}")
    List<String> suggestTitles(@Param("q") String q, @Param("limit") int limit);
}
