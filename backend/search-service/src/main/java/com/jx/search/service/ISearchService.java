package com.jx.search.service;

import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.search.domain.vo.DocVO;
import com.jx.search.domain.vo.HotWordVO;

import java.util.List;

public interface ISearchService {

    /** 综合搜索(记录热词与历史) */
    PageDTO<DocVO> search(String q, String city, Integer type, PageQuery pageQuery);

    /** 联想词 */
    List<String> suggest(String q, int limit);

    /** 热搜榜 */
    List<HotWordVO> hotWords();

    /** 我的搜索历史 */
    List<String> myHistory();

    /** 清空我的搜索历史 */
    void clearHistory();

    /** 同步索引(type:1景点 2酒店 3交通, null为全部) */
    void sync(Integer type);
}
