package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 学习方法建议实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_learning_method_suggestions")
public class LearningMethodSuggestion {
    /**
     * 建议ID
     */
    private String id;
    
    /**
     * 建议标题
     */
    private String title;
    
    /**
     * 建议内容
     */
    private String content;
    
    /**
     * 适用学科ID，为空表示通用
     */
    private String subjectId;
    
    /**
     * 适用知识点ID，为空表示通用
     */
    private String knowledgeId;
    
    /**
     * 适用学习风格：visual(视觉型)、auditory(听觉型)、reading(读写型)、kinesthetic(动觉型)等
     */
    private String learningStyle;
    
    /**
     * 适用难度级别：easy(简单)、medium(中等)、hard(困难)等
     */
    private String difficultyLevel;
    
    /**
     * 标签，逗号分隔
     */
    private String tags;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
