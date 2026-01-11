package com.books.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.books.common.PageResult;
import com.books.entity.RecommendationBook;
import com.books.entity.RecommendationList;
import com.books.mapper.BookMapper;
import com.books.mapper.RecommendationBookMapper;
import com.books.mapper.RecommendationListMapper;
import com.books.service.RecommendationService;
import com.books.service.UserBehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationServiceImpl extends ServiceImpl<RecommendationListMapper, RecommendationList> implements RecommendationService {

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private RecommendationBookMapper recommendationBookMapper;

    @Override
    @Transactional
    public boolean createRecommendationList(RecommendationList list) {
        list.setCreatedAt(LocalDateTime.now());
        list.setUpdatedAt(LocalDateTime.now());
        list.setViewCount(0);
        list.setLikeCount(0);
        
        // creator_id应该在Controller中设置，这里不再设置默认值
        if (list.getCreatorId() == null) {
            throw new IllegalArgumentException("创建者ID不能为空");
        }

        boolean flag = save(list);
        if (!CollectionUtils.isEmpty(list.getBookIds()) && flag) {
            Long listId = list.getId();
            if (listId == null) {
                throw new RuntimeException("书单创建失败：未获取到书单ID");
            }

            LinkedHashSet<Long> uniqueBookIds = new LinkedHashSet<>(list.getBookIds());
            int sortOrder = 1;
            for (Long bookId : uniqueBookIds) {
                if (bookId == null) {
                    continue;
                }
                RecommendationBook recommendationBook = new RecommendationBook();
                recommendationBook.setListId(listId);
                recommendationBook.setBookId(bookId);
                recommendationBook.setSortOrder(sortOrder++);
                int inserted = recommendationBookMapper.insert(recommendationBook);
                if (inserted != 1) {
                    throw new RuntimeException("书单图书关联保存失败");
                }
            }
        }

        
        return flag;
    }

    @Override
    public PageResult<RecommendationList> getRecommendationLists(Integer current, Integer size, String keyword, Long creatorId) {
        Page<RecommendationList> page = new Page<>(current, size);
        QueryWrapper<RecommendationList> wrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like("title", keyword)
                    .or().like("description", keyword));
        }
        
        if (creatorId != null) {
            wrapper.eq("creator_id", creatorId);
        }
        
        // 注意：这里不添加状态过滤，让Controller决定是否需要过滤
        // 普通用户查询时会过滤，管理员在书单管理页查询时不过滤
        
        wrapper.orderByDesc("created_at");
        Page<RecommendationList> result = page(page, wrapper);
        
        // 填充创建者信息
        if (!CollectionUtils.isEmpty(result.getRecords())) {
            result.getRecords().forEach(list -> {
                // 这里可以查询创建者信息并设置到list对象中
                // list.setCreatorInfo(userMapper.selectById(list.getCreatorId()));
                
                // 设置创建者名称（临时处理）
                if (list.getCreatorId() != null) {
                    if (list.getCreatorId() == 1L) {
                        list.setCreatorName("管理员");
                    } else {
                        list.setCreatorName("用户" + list.getCreatorId());
                    }
                }
            });
        }
        
        return new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
    }

    @Override
    public RecommendationList getRecommendationList(Long id) {
        RecommendationList list = getById(id);
        if (list != null) {
            // 填充创建者信息
            // list.setCreatorInfo(userMapper.selectById(list.getCreatorId()));
            
            // 设置创建者名称（临时处理）
            if (list.getCreatorId() != null) {
                if (list.getCreatorId() == 1L) {
                    list.setCreatorName("管理员");
                } else {
                    list.setCreatorName("用户" + list.getCreatorId());
                }
            }
            
            // 填充图书列表
            // list.setBooks(getBooksInList(id));
        }
        return list;
    }

    @Override
    public boolean updateRecommendationList(RecommendationList list) {
        list.setUpdatedAt(LocalDateTime.now());
        return updateById(list);
    }

    @Override
    public boolean deleteRecommendationList(Long id) {
        // 这里需要先删除书单中的图书关联关系
        // recommendationListBookMapper.deleteByListId(id);
        return removeById(id);
    }

    @Override
    public boolean updateRecommendationStatus(Long id, Integer status) {
        RecommendationList list = new RecommendationList();
        list.setId(id);
        list.setStatus(status);
        list.setUpdatedAt(LocalDateTime.now());
        return updateById(list);
    }

    @Override
    public boolean addBooksToList(Long listId, List<Long> bookIds) {
        if (CollectionUtils.isEmpty(bookIds)) {
            return false;
        }
        
        // 这里需要实现向书单添加图书的逻辑
        // 可能需要创建一个关联表来存储书单和图书的关系
        // 暂时返回true
        return true;
    }

    @Override
    public boolean removeBookFromList(Long listId, Long bookId) {
        // 这里需要实现从书单移除图书的逻辑
        // 暂时返回true
        return true;
    }

    @Override
    public boolean updateBookSort(Long listId, List<Map<String, Object>> bookSorts) {
        if (CollectionUtils.isEmpty(bookSorts)) {
            return false;
        }
        
        // 这里需要实现更新图书排序的逻辑
        // 暂时返回true
        return true;
    }

    @Override
    public boolean likeRecommendationList(Long id) {
        RecommendationList list = getById(id);
        if (list == null || list.getStatus() != 1) { // 只允许点赞上架的书单
            return false;
        }
        
        list.setLikeCount((list.getLikeCount() != null ? list.getLikeCount() : 0) + 1);
        list.setUpdatedAt(LocalDateTime.now());
        return updateById(list);
    }

    @Override
    public List<RecommendationList> getHotRecommendationLists(Integer limit) {
        QueryWrapper<RecommendationList> wrapper = new QueryWrapper<>();
        
        // 只查询上架状态的书单
        wrapper.eq("status", 1);
        wrapper.orderByDesc("view_count", "like_count");
        wrapper.last("LIMIT " + limit);
        
        List<RecommendationList> hotLists = list(wrapper);
        
        // 填充创建者信息
        hotLists.forEach(list -> {
            // list.setCreatorInfo(userMapper.selectById(list.getCreatorId()));
            
            // 设置创建者名称（临时处理）
            if (list.getCreatorId() != null) {
                if (list.getCreatorId() == 1L) {
                    list.setCreatorName("管理员");
                } else {
                    list.setCreatorName("用户" + list.getCreatorId());
                }
            }
        });
        
        return hotLists;
    }

    @Override
    public List<RecommendationList> getPersonalizedRecommendations(Long userId, Integer limit) {
        List<RecommendationList> personalizedLists = new ArrayList<>();
        
        // 获取用户的个性化图书推荐
        UserBehaviorService userBehaviorService = null; // 需要注入
        // 这里需要注入UserBehaviorService，但由于循环依赖问题，我们先简化实现
        
        // 简化实现：基于用户兴趣推荐书单
        // 实际应该根据用户行为分析用户偏好，推荐相关书单
        
        QueryWrapper<RecommendationList> wrapper = new QueryWrapper<>();
        
        // 只查询上架状态的书单
        wrapper.eq("status", 1);
        
        // 这里可以根据用户偏好添加过滤条件
        // 例如：wrapper.like("tags", userPreferredCategory);
        
        wrapper.orderByDesc("like_count", "view_count");
        wrapper.last("LIMIT " + limit);
        
        personalizedLists = list(wrapper);
        
        // 填充创建者信息
        personalizedLists.forEach(list -> {
            // 设置创建者名称（临时处理）
            if (list.getCreatorId() != null) {
                if (list.getCreatorId() == 1L) {
                    list.setCreatorName("管理员");
                } else {
                    list.setCreatorName("用户" + list.getCreatorId());
                }
            }
        });
        
        return personalizedLists;
    }

    @Override
    public List<RecommendationList> getRecommendationsByCategory(Long categoryId, Integer limit) {
        QueryWrapper<RecommendationList> wrapper = new QueryWrapper<>();
        
        wrapper.eq("category_id", categoryId);
        // 只查询上架状态的书单
        wrapper.eq("status", 1);
        wrapper.orderByDesc("created_at");
        wrapper.last("LIMIT " + limit);
        
        List<RecommendationList> categoryLists = list(wrapper);
        
        // 填充创建者信息
        categoryLists.forEach(list -> {
            // list.setCreatorInfo(userMapper.selectById(list.getCreatorId()));
            
            // 设置创建者名称（临时处理）
            if (list.getCreatorId() != null) {
                if (list.getCreatorId() == 1L) {
                    list.setCreatorName("管理员");
                } else {
                    list.setCreatorName("用户" + list.getCreatorId());
                }
            }
        });
        
        return categoryLists;
    }

    @Override
    public PageResult<RecommendationList> searchRecommendationLists(String keyword, Integer current, Integer size) {
        Page<RecommendationList> page = new Page<>(current, size);
        QueryWrapper<RecommendationList> wrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like("title", keyword)
                    .or().like("description", keyword)
                    .or().like("tags", keyword));
        }
        
        // 只搜索上架状态的书单
        wrapper.eq("status", 1);
        wrapper.orderByDesc("created_at");
        
        Page<RecommendationList> result = page(page, wrapper);
        
        // 填充创建者信息
        if (!CollectionUtils.isEmpty(result.getRecords())) {
            result.getRecords().forEach(list -> {
                // list.setCreatorInfo(userMapper.selectById(list.getCreatorId()));
                
                // 设置创建者名称（临时处理）
                if (list.getCreatorId() != null) {
                    if (list.getCreatorId() == 1L) {
                        list.setCreatorName("管理员");
                    } else {
                        list.setCreatorName("用户" + list.getCreatorId());
                    }
                }
            });
        }
        
        return new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
    }

    @Override
    public List<Map<String, Object>> getBooksInList(Long listId) {
        List<Map<String, Object>> books = new ArrayList<>();

        QueryWrapper<RecommendationBook> wrapper = new QueryWrapper<>();
        wrapper.eq("list_id", listId)
                .orderByAsc("sort_order")
                .orderByAsc("id");
        List<RecommendationBook> relations = recommendationBookMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(relations)) {
            return books;
        }

        List<Long> bookIds = relations.stream()
                .map(RecommendationBook::getBookId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(bookIds)) {
            return books;
        }

        List<com.books.entity.Book> bookList = bookMapper.selectBatchIds(bookIds);
        Map<Long, com.books.entity.Book> bookById = bookList.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(com.books.entity.Book::getId, b -> b, (a, b) -> a));

        for (RecommendationBook relation : relations) {
            com.books.entity.Book book = bookById.get(relation.getBookId());
            if (book == null) {
                continue;
            }
            if (book.getStatus() != null && book.getStatus() != 1) {
                continue;
            }

            Map<String, Object> bookInfo = new HashMap<>();
            bookInfo.put("id", book.getId());
            bookInfo.put("title", book.getTitle());
            bookInfo.put("author", book.getAuthor());
            bookInfo.put("coverImage", book.getCoverImage());
            bookInfo.put("price", book.getPrice());
            bookInfo.put("description", book.getDescription());
            bookInfo.put("ageRange", book.getAgeRange());
            bookInfo.put("sortOrder", relation.getSortOrder() != null ? relation.getSortOrder() : 0);
            books.add(bookInfo);
        }

        return books;
    }

    @Override
    public boolean incrementViewCount(Long id) {
        RecommendationList list = getById(id);
        if (list == null || list.getStatus() != 1) { // 只允许增加上架书单的浏览量
            return false;
        }
        
        list.setViewCount((list.getViewCount() != null ? list.getViewCount() : 0) + 1);
        list.setUpdatedAt(LocalDateTime.now());
        return updateById(list);
    }

    // 新增方法：专门用于管理员查询所有状态的书单
    public PageResult<RecommendationList> getAllRecommendationLists(Integer current, Integer size, String keyword, Long creatorId, Integer status) {
        Page<RecommendationList> page = new Page<>(current, size);
        QueryWrapper<RecommendationList> wrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like("title", keyword)
                    .or().like("description", keyword));
        }
        
        if (creatorId != null) {
            wrapper.eq("creator_id", creatorId);
        }
        
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByDesc("created_at");
        Page<RecommendationList> result = page(page, wrapper);
        
        // 填充创建者信息
        if (!CollectionUtils.isEmpty(result.getRecords())) {
            result.getRecords().forEach(list -> {
                // 设置创建者名称（临时处理）
                if (list.getCreatorId() != null) {
                    if (list.getCreatorId() == 1L) {
                        list.setCreatorName("管理员");
                    } else {
                        list.setCreatorName("用户" + list.getCreatorId());
                    }
                }
            });
        }
        
        return new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
    }
}
