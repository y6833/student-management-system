package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 学习建议记录实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_learning_suggestions")
public class LearningSuggestion {
    /**
     * 建议ID
     */
    private String id;
    
    /**
     * 学生ID
     */
    private String studentId;
    
    /**
     * 建议标题
     */
    private String title;
    
    /**
     * 建议内容
     */
    private String content;
    
    /**
     * 建议类型：weak_point(薄弱环节)、method(学习方法)、resource(学习资源)、plan(学习计划)、review(复习重点)
     */
    private String suggestionType;
    
    /**
     * 相关学科ID
     */
    private String subjectId;
    
    /**
     * 相关知识点ID
     */
    private String knowledgeId;
    
    /**
     * 优先级：1-5，越大越重要
     */
    private Integer priority;
    
    /**
     * 是否已读：0-未读，1-已读
     */
    private Boolean isRead;
    
    /**
     * 阅读时间
     */
    private Date readTime;
    
    /**
     * 是否已执行：0-未执行，1-已执行
     */
    private Boolean isImplemented;
    
    /**
     * 学生反馈
     */
    private String feedback;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
