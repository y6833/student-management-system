package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 个性化学习计划实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_learning_plans")
public class LearningPlan {
    /**
     * 计划ID
     */
    private String id;
    
    /**
     * 学生ID
     */
    private String studentId;
    
    /**
     * 计划标题
     */
    private String title;
    
    /**
     * 计划描述
     */
    private String description;
    
    /**
     * 开始日期
     */
    private Date startDate;
    
    /**
     * 结束日期
     */
    private Date endDate;
    
    /**
     * 涉及学科IDs，逗号分隔
     */
    private String subjectIds;
    
    /**
     * 重点关注领域
     */
    private String focusAreas;
    
    /**
     * 学习目标
     */
    private String goals;
    
    /**
     * 状态：draft(草稿)、active(进行中)、completed(已完成)、cancelled(已取消)
     */
    private String status;
    
    /**
     * 完成率：0-100
     */
    private BigDecimal completionRate;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
