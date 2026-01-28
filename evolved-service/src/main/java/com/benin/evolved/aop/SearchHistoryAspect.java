package com.benin.evolved.aop;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.benin.evolved.model.entity.SearchHistory;
import com.benin.evolved.service.ISearchHistoryService;
import com.benin.evolved.service.IUserService;
import com.benin.evolved.utils.DatabaseLock;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/4 21:31
 */
@Aspect
@Component
public class SearchHistoryAspect {
    @Resource
    private ISearchHistoryService searchHistoryService;
    @Resource
    private IUserService userService;

    @Before("execution(* com.benin.evolved.controller.SearchController.search*(..))")
    public void logBeforeSearch(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (joinPoint.getSignature().getName().equals("searchNode") && args[4] != null)
            return;
        if (args != null && args.length > 0) {
            DatabaseLock.acquireLock();
            var userId = userService.getLoginUser((HttpServletRequest) args[3]).getId();
            var existData = searchHistoryService.getOne(Wrappers.lambdaQuery(SearchHistory.class).eq(SearchHistory::getUserId, userId).eq(SearchHistory::getContent, (String) args[0]));
            if (existData != null) {
                existData.setCreateTime(LocalDateTime.now());
                searchHistoryService.saveOrUpdate(existData);
                DatabaseLock.releaseLock();
            } else {
                SearchHistory searchHistory = new SearchHistory();
                searchHistory.setContent((String) args[0]);
                searchHistory.setUserId(userId);
                searchHistoryService.save(searchHistory);
                DatabaseLock.releaseLock();
            }

        }
    }
}
