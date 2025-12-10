package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 学习效率记录实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_learning_efficiency")
public class LearningEfficiency {
    /**
     * 记录ID
     */
    private String id;
    
    /**
     * 学生ID
     */
    private String studentId;
    
    /**
     * 学科ID，为空表示综合
     */
    private String subjectId;
    
    /**
     * 日期
     */
    private Date date;
    
    /**
     * 学习时长（分钟）
     */
    private Integer studyDuration;
    
    /**
     * 完成任务数
     */
    private Integer taskCompleted;
    
    /**
     * 效率得分：0-100
     */
    private BigDecimal efficiencyScore;
    
    /**
     * 专注度：0-100
     */
    private BigDecimal focusLevel;
    
    /**
     * 中断次数
     */
    private Integer interruptionCount;
    
    /**
     * 备注
     */
    private String notes;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
