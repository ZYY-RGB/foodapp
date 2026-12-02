package com.foodapp.model;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Food {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String image_url;
    private String category;
    private String cook_time;
    private BigDecimal rating;
    private Integer status;
    private String createTime;
    private String updateTime;
} 