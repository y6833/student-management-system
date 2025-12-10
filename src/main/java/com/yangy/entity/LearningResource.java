package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 学习资源实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_learning_resources")
public class LearningResource {
    /**
     * 资源ID
     */
    private String id;
    
    /**
     * 资源标题
     */
    private String title;
    
    /**
     * 资源描述
     */
    private String description;
    
    /**
     * 资源类型：video、document、exercise、link等
     */
    private String resourceType;
    
    /**
     * 资源URL
     */
    private String url;
    
    /**
     * 文件ID（关联文件表）
     */
    private String fileId;
    
    /**
     * 学科ID
     */
    private String subjectId;
    
    /**
     * 适用年级
     */
    private String grade;
    
    /**
     * 难度级别：1-5
     */
    private Integer difficultyLevel;
    
    /**
     * 时长（分钟）
     */
    private Integer duration;
    
    /**
     * 作者/来源
     */
    private String author;
    
    /**
     * 查看次数
     */
    private Integer viewCount;
    
    /**
     * 评分：0-5
     */
    private BigDecimal rating;
    
    /**
     * 是否推荐：0-否，1-是
     */
    private Boolean isRecommended;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Boolean status;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
