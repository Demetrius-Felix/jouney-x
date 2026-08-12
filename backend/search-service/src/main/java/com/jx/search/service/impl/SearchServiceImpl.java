package com.jx.search.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jx.api.client.AttractionClient;
import com.jx.api.client.HotelClient;
import com.jx.api.client.TransportClient;
import com.jx.api.dto.AttractionDTO;
import com.jx.api.dto.HotelDTO;
import com.jx.api.dto.RoomTypeDTO;
import com.jx.api.dto.SeatDTO;
import com.jx.api.dto.SkuDTO;
import com.jx.api.dto.TransportDTO;
import com.jx.common.domain.PageDTO;
import com.jx.common.domain.PageQuery;
import com.jx.common.utils.BeanUtils;
import com.jx.common.utils.UserContext;
import com.jx.search.domain.po.HotWord;
import com.jx.search.domain.po.SearchDoc;
import com.jx.search.domain.po.SearchHistory;
import com.jx.search.domain.vo.DocVO;
import com.jx.search.domain.vo.HotWordVO;
import com.jx.search.mapper.HotWordMapper;
import com.jx.search.mapper.SearchDocMapper;
import com.jx.search.mapper.SearchHistoryMapper;
import com.jx.search.service.ISearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements ISearchService {

    private final SearchDocMapper searchDocMapper;
    private final HotWordMapper hotWordMapper;
    private final SearchHistoryMapper searchHistoryMapper;
    private final AttractionClient attractionClient;
    private final HotelClient hotelClient;
    private final TransportClient transportClient;

    @Override
    public PageDTO<DocVO> search(String q, String city, Integer type, PageQuery pageQuery) {
        LambdaQueryWrapper<SearchDoc> wrapper = Wrappers.<SearchDoc>lambdaQuery()
                .eq(SearchDoc::getStatus, 1)
                .eq(type != null, SearchDoc::getDocType, type)
                .eq(StrUtil.isNotBlank(city), SearchDoc::getCity, city);
        if (StrUtil.isNotBlank(q)) {
            wrapper.and(w -> w.like(SearchDoc::getTitle, q)
                    .or().like(SearchDoc::getSubTitle, q)
                    .or().like(SearchDoc::getTags, q));
        }
        applySort(wrapper, pageQuery);
        Page<SearchDoc> page = searchDocMapper.selectPage(
                new Page<>(pageQuery.getPage(), pageQuery.getPageSize()), wrapper);
        // 记录热词与搜索历史
        if (StrUtil.isNotBlank(q)) {
            recordWord(q);
        }
        PageDTO<DocVO> pageDTO = BeanUtils.toBeanPage(page, DocVO.class);
        pageDTO.getList().forEach(d -> d.setDocTypeDesc(docTypeDesc(d.getDocType())));
        return pageDTO;
    }

    private String docTypeDesc(Integer docType) {
        return switch (docType) {
            case 1 -> "景点";
            case 2 -> "酒店";
            case 3 -> "交通";
            default -> "";
        };
    }

    @Override
    public List<String> suggest(String q, int limit) {
        if (StrUtil.isBlank(q)) {
            return List.of();
        }
        Set<String> result = new LinkedHashSet<>();
        result.addAll(searchDocMapper.suggestTitles(q, limit));
        // 补充热词联想
        List<HotWord> hotWords = hotWordMapper.selectList(Wrappers.<HotWord>lambdaQuery()
                .likeRight(HotWord::getWord, q)
                .orderByDesc(HotWord::getSearchCount)
                .last("LIMIT " + limit));
        hotWords.forEach(h -> result.add(h.getWord()));
        return new ArrayList<>(result);
    }

    @Override
    public List<HotWordVO> hotWords() {
        List<HotWord> list = hotWordMapper.selectList(Wrappers.<HotWord>lambdaQuery()
                .orderByDesc(HotWord::getSearchCount)
                .last("LIMIT 20"));
        return BeanUtils.copyList(list, HotWordVO.class);
    }

    @Override
    public List<String> myHistory() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return List.of();
        }
        return searchHistoryMapper.selectList(Wrappers.<SearchHistory>lambdaQuery()
                        .eq(SearchHistory::getUserId, userId)
                        .orderByDesc(SearchHistory::getCreateTime)
                        .last("LIMIT 20"))
                .stream().map(SearchHistory::getWord).toList();
    }

    @Override
    public void clearHistory() {
        Long userId = UserContext.getUserId();
        if (userId != null) {
            searchHistoryMapper.delete(Wrappers.<SearchHistory>lambdaQuery()
                    .eq(SearchHistory::getUserId, userId));
        }
    }

    @Override
    @Transactional
    public void sync(Integer type) {
        if (type == null || type == 1) {
            syncAttractions();
        }
        if (type == null || type == 2) {
            syncHotels();
        }
        if (type == null || type == 3) {
            syncTransports();
        }
    }

    /** 每日凌晨3点全量同步 */
    @Scheduled(cron = "0 0 3 * * ?")
    public void scheduledSync() {
        log.info("开始每日搜索索引全量同步");
        try {
            sync(null);
            log.info("搜索索引全量同步完成");
        } catch (Exception e) {
            log.error("搜索索引同步失败", e);
        }
    }

    // ---------- 私有方法 ----------

    private void applySort(LambdaQueryWrapper<SearchDoc> wrapper, PageQuery pageQuery) {
        String sortBy = pageQuery.getSortBy();
        boolean asc = Boolean.TRUE.equals(pageQuery.getIsAsc());
        if ("price".equals(sortBy)) {
            wrapper.orderBy(true, asc, SearchDoc::getPrice);
        } else if ("reviewCount".equals(sortBy)) {
            wrapper.orderBy(true, asc, SearchDoc::getReviewCount);
        } else {
            wrapper.orderByDesc(SearchDoc::getScore).orderByDesc(SearchDoc::getReviewCount);
        }
    }

    private void recordWord(String q) {
        String word = q.trim();
        if (word.isBlank() || word.length() > 50) {
            return;
        }
        try {
            int rows = hotWordMapper.increment(word);
            if (rows == 0) {
                HotWord hotWord = new HotWord();
                hotWord.setWord(word);
                hotWord.setSearchCount(1);
                hotWordMapper.insert(hotWord);
            }
            Long userId = UserContext.getUserId();
            if (userId != null) {
                SearchHistory history = new SearchHistory();
                history.setUserId(userId);
                history.setWord(word);
                searchHistoryMapper.insert(history);
            }
        } catch (Exception e) {
            log.warn("记录搜索词失败: {}", word, e);
        }
    }

    private void syncAttractions() {
        List<AttractionDTO> list = safeCall(attractionClient.listAll());
        List<SearchDoc> docs = list.stream().map(a -> {
            SearchDoc doc = new SearchDoc();
            doc.setDocType(1);
            doc.setRefId(a.getId());
            doc.setTitle(a.getName());
            doc.setSubTitle(a.getCity() + " · " + StrUtil.nullToEmpty(a.getLevel()));
            doc.setCity(a.getCity());
            doc.setCoverImage(a.getCoverImage());
            doc.setPrice(minPrice(a.getSkus()));
            doc.setScore(a.getScore() == null ? BigDecimal.ZERO : BigDecimal.valueOf(a.getScore()));
            doc.setReviewCount(a.getReviewCount());
            doc.setTags(a.getLevel());
            doc.setStatus(a.getStatus() == null ? 1 : a.getStatus());
            return doc;
        }).toList();
        rebuild(1, docs);
    }

    private void syncHotels() {
        List<HotelDTO> list = safeCall(hotelClient.listAll());
        List<SearchDoc> docs = list.stream().map(h -> {
            SearchDoc doc = new SearchDoc();
            doc.setDocType(2);
            doc.setRefId(h.getId());
            doc.setTitle(h.getName());
            doc.setSubTitle(h.getCity() + " " + (h.getDistrict() == null ? "" : h.getDistrict()) + " · " + h.getStarLevel() + "星");
            doc.setCity(h.getCity());
            doc.setCoverImage(h.getCoverImage());
            doc.setPrice(minRoomPrice(h.getRoomTypes()));
            doc.setScore(h.getScore() == null ? BigDecimal.ZERO : BigDecimal.valueOf(h.getScore()));
            doc.setReviewCount(h.getReviewCount());
            doc.setTags(h.getStarLevel() + "星");
            doc.setStatus(h.getStatus() == null ? 1 : h.getStatus());
            return doc;
        }).toList();
        rebuild(2, docs);
    }

    private void syncTransports() {
        List<TransportDTO> list = safeCall(transportClient.listAll());
        List<SearchDoc> docs = list.stream().map(t -> {
            SearchDoc doc = new SearchDoc();
            doc.setDocType(3);
            doc.setRefId(t.getId());
            doc.setTitle(t.getCode() + " " + t.getFromCity() + "→" + t.getToCity());
            doc.setSubTitle((t.getCarrier() == null ? "" : t.getCarrier()) + " · " +
                    (t.getDepartTime() == null ? "" : t.getDepartTime().toLocalTime().toString()));
            doc.setCity(t.getFromCity());
            doc.setPrice(minSeatPrice(t.getSeats()));
            doc.setScore(BigDecimal.ZERO);
            doc.setReviewCount(0);
            doc.setTags(t.getType() == 1 ? "航班" : "火车");
            doc.setStatus(t.getStatus() == null ? 1 : t.getStatus());
            return doc;
        }).toList();
        rebuild(3, docs);
    }

    private BigDecimal minPrice(List<SkuDTO> skus) {
        return skus == null ? null : skus.stream()
                .filter(s -> s.getPrice() != null)
                .map(SkuDTO::getPrice)
                .min(BigDecimal::compareTo).orElse(null);
    }

    private BigDecimal minRoomPrice(List<RoomTypeDTO> roomTypes) {
        return roomTypes == null ? null : roomTypes.stream()
                .filter(r -> r.getPrice() != null)
                .map(RoomTypeDTO::getPrice)
                .min(BigDecimal::compareTo).orElse(null);
    }

    private BigDecimal minSeatPrice(List<SeatDTO> seats) {
        return seats == null ? null : seats.stream()
                .filter(s -> s.getPrice() != null)
                .map(SeatDTO::getPrice)
                .min(BigDecimal::compareTo).orElse(null);
    }

    private <T> List<T> safeCall(com.jx.common.domain.Result<List<T>> result) {
        if (result == null || !result.success() || result.getData() == null) {
            return List.of();
        }
        return result.getData();
    }

    @Transactional
    protected void rebuild(Integer docType, List<SearchDoc> docs) {
        searchDocMapper.delete(Wrappers.<SearchDoc>lambdaQuery().eq(SearchDoc::getDocType, docType));
        if (!docs.isEmpty()) {
            docs.forEach(searchDocMapper::insert);
        }
        log.info("索引重建完成: docType={}, 数量={}", docType, docs.size());
    }
}
