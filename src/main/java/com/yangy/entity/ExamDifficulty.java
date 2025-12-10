package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 考试难度系数实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_exam_difficulty")
public class ExamDifficulty {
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
     * 难度系数：0-1，越大越难
     */
    private BigDecimal difficultyCoefficient;
    
    /**
     * 平均分
     */
    private BigDecimal averageScore;
    
    /**
     * 最高分
     */
    private BigDecimal highestScore;
    
    /**
     * 最低分
     */
    private BigDecimal lowestScore;
    
    /**
     * 标准差
     */
    private BigDecimal standardDeviation;
    
    /**
     * 及格率
     */
    private BigDecimal passRate;
    
    /**
     * 优秀率
     */
    private BigDecimal excellentRate;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
