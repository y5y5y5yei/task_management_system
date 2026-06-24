package com.taskmgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsItem {

    private String id;
    private String title;
    private String url;
    private String author;
    private String type;
    private Long score;
    private String time;
}
