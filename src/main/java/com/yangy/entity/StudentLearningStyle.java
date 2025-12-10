package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 学生学习风格实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_student_learning_styles")
public class StudentLearningStyle {
    /**
     * 记录ID
     */
    private String id;
    
    /**
     * 学生ID
     */
    private String studentId;
    
    /**
     * 视觉型得分：0-100
     */
    private BigDecimal visualScore;
    
    /**
     * 听觉型得分：0-100
     */
    private BigDecimal auditoryScore;
    
    /**
     * 读写型得分：0-100
     */
    private BigDecimal readingScore;
    
    /**
     * 动觉型得分：0-100
     */
    private BigDecimal kinestheticScore;
    
    /**
     * 主要学习风格
     */
    private String primaryStyle;
    
    /**
     * 次要学习风格
     */
    private String secondaryStyle;
    
    /**
     * 评估日期
     */
    private Date assessmentDate;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
