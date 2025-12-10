package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 成绩分布实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_score_distribution")
public class ScoreDistribution {
    /**
     * 记录ID
     */
    private String id;
    
    /**
     * 考试ID
     */
    private String examId;
    
    /**
     * 学科ID
     */
    private String subjectId;
    
    /**
     * 班级ID，为空表示全年级
     */
    private String classId;
    
    /**
     * 分数范围最小值
     */
    private BigDecimal scoreRangeMin;
    
    /**
     * 分数范围最大值
     */
    private BigDecimal scoreRangeMax;
    
    /**
     * 学生数量
     */
    private Integer studentCount;
    
    /**
     * 百分比
     */
    private BigDecimal percentage;
    
    /**
     * 创建时间
     */
    private Date createTime;
}
