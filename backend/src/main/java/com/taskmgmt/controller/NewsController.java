package com.taskmgmt.controller;

import com.taskmgmt.dto.ApiResponse;
import com.taskmgmt.dto.NewsItem;
import com.taskmgmt.service.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;

    @GetMapping("/top")
    public ResponseEntity<ApiResponse<List<NewsItem>>> getTopNews() {
        return ResponseEntity.ok(ApiResponse.success(newsService.getTopNews()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<NewsItem>>> searchNews(
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(ApiResponse.success(newsService.searchNews(keyword)));
    }
}
