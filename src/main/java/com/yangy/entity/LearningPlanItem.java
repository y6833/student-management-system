package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 学习计划项目实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_learning_plan_items")
public class LearningPlanItem {
    /**
     * 项目ID
     */
    private String id;
    
    /**
     * 计划ID
     */
    private String planId;
    
    /**
     * 项目标题
     */
    private String title;
    
    /**
     * 项目描述
     */
    private String description;
    
    /**
     * 关联资源ID
     */
    private String resourceId;
    
    /**
     * 关联知识点ID
     */
    private String knowledgeId;
    
    /**
     * 计划日期
     */
    private Date scheduledDate;
    
    /**
     * 计划时间
     */
    private Date scheduledTime;
    
    /**
     * 预计时长（分钟）
     */
    private Integer duration;
    
    /**
     * 优先级：1-5，越大越重要
     */
    private Integer priority;
    
    /**
     * 状态：pending(待完成)、in_progress(进行中)、completed(已完成)、skipped(已跳过)
     */
    private String status;
    
    /**
     * 完成时间
     */
    private Date completionTime;
    
    /**
     * 反馈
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
