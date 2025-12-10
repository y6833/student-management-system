package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 学习效率分析实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_learning_efficiency_analysis")
public class LearningEfficiencyAnalysis {
    /**
     * 分析ID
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
     * 分析周期：daily(每日)、weekly(每周)、monthly(每月)
     */
    private String period;
    
    /**
     * 开始日期
     */
    private Date startDate;
    
    /**
     * 结束日期
     */
    private Date endDate;
    
    /**
     * 平均效率得分
     */
    private BigDecimal averageEfficiencyScore;
    
    /**
     * 平均专注度
     */
    private BigDecimal averageFocusLevel;
    
    /**
     * 总学习时长（分钟）
     */
    private Integer totalStudyDuration;
    
    /**
     * 总完成任务数
     */
    private Integer totalTaskCompleted;
    
    /**
     * 平均每日学习时长
     */
    private BigDecimal averageDailyStudyDuration;
    
    /**
     * 最高效率得分
     */
    private BigDecimal highestEfficiencyScore;
    
    /**
     * 最高效率日期
     */
    private Date highestEfficiencyDate;
    
    /**
     * 最低效率得分
     */
    private BigDecimal lowestEfficiencyScore;
    
    /**
     * 最低效率日期
     */
    private Date lowestEfficiencyDate;
    
    /**
     * 效率趋势：improving(提升)、stable(稳定)、declining(下降)
     */
    private String efficiencyTrend;
    
    /**
     * 分析结论
     */
    private String conclusion;
    
    /**
     * 改进建议
     */
    private String suggestions;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
