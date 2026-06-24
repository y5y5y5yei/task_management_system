package com.taskmgmt.service;

import com.taskmgmt.dto.NewsItem;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class NewsService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${news.api.url}")
    private String newsApiUrl;

    @Value("${news.api.enabled}")
    private boolean newsEnabled;

    @Value("${news.api.cache-minutes}")
    private int cacheMinutes;

    // 简单缓存
    private final ConcurrentHashMap<String, Object> cache = new ConcurrentHashMap<>();
    private volatile long lastCacheTime = 0;

    public List<NewsItem> getTopNews() {
        if (!newsEnabled) {
            return List.of();
        }

        // 检查缓存
        if (System.currentTimeMillis() - lastCacheTime < cacheMinutes * 60 * 1000L) {
            @SuppressWarnings("unchecked")
            List<NewsItem> cached = (List<NewsItem>) cache.get("topNews");
            if (cached != null) {
                return cached;
            }
        }

        try {
            // 获取Hacker News Top Stories
            String topStoriesUrl = newsApiUrl + "/topstories.json";
            String response = restTemplate.getForObject(topStoriesUrl, String.class);

            JsonNode arrayNode = objectMapper.readTree(response);
            List<NewsItem> newsItems = new ArrayList<>();

            // 取前20条
            int limit = Math.min(arrayNode.size(), 20);
            for (int i = 0; i < limit; i++) {
                long storyId = arrayNode.get(i).asLong();
                try {
                    NewsItem item = getStoryDetail(storyId);
                    if (item != null && item.getTitle() != null) {
                        newsItems.add(item);
                    }
                } catch (Exception e) {
                    log.warn("获取新闻详情失败, id={}: {}", storyId, e.getMessage());
                }
            }

            // 更新缓存
            cache.put("topNews", newsItems);
            lastCacheTime = System.currentTimeMillis();

            return newsItems;
        } catch (Exception e) {
            log.error("获取新闻列表失败: {}", e.getMessage());
            return List.of();
        }
    }

    public List<NewsItem> searchNews(String keyword) {
        List<NewsItem> allNews = getTopNews();
        if (keyword == null || keyword.isEmpty()) {
            return allNews;
        }
        String lowerKeyword = keyword.toLowerCase();
        return allNews.stream()
                .filter(item -> item.getTitle() != null
                        && item.getTitle().toLowerCase().contains(lowerKeyword))
                .toList();
    }

    private NewsItem getStoryDetail(long storyId) {
        try {
            String url = newsApiUrl + "/item/" + storyId + ".json";
            String response = restTemplate.getForObject(url, String.class);
            JsonNode node = objectMapper.readTree(response);

            if (node == null || !node.has("title")) {
                return null;
            }

            String timeStr = "";
            if (node.has("time")) {
                long timestamp = node.get("time").asLong();
                LocalDateTime dateTime = LocalDateTime.ofInstant(Instant.ofEpochSecond(timestamp), ZoneId.systemDefault());
                timeStr = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            }

            return NewsItem.builder()
                    .id(String.valueOf(storyId))
                    .title(node.path("title").asText())
                    .url(node.has("url") ? node.get("url").asText() : "")
                    .author(node.path("by").asText())
                    .type(node.path("type").asText())
                    .score(node.has("score") ? node.get("score").asLong() : 0L)
                    .time(timeStr)
                    .build();
        } catch (Exception e) {
            log.warn("获取故事详情失败: {}", e.getMessage());
            return null;
        }
    }
}
