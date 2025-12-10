package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 学生成绩进步实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_student_progress")
public class StudentProgress {
    /**
     * 记录ID
     */
    private String id;
    
    /**
     * 学生ID
     */
    private String studentId;
    
    /**
     * 学科ID
     */
    private String subjectId;
    
    /**
     * 前一次考试ID
     */
    private String examIdBefore;
    
    /**
     * 后一次考试ID
     */
    private String examIdAfter;
    
    /**
     * 前一次分数
     */
    private BigDecimal scoreBefore;
    
    /**
     * 后一次分数
     */
    private BigDecimal scoreAfter;
    
    /**
     * 进步值
     */
    private BigDecimal progressValue;
    
    /**
     * 进步率
     */
    private BigDecimal progressRate;
    
    /**
     * 前一次排名
     */
    private Integer rankBefore;
    
    /**
     * 后一次排名
     */
    private Integer rankAfter;
    
    /**
     * 排名变化
     */
    private Integer rankChange;
    
    /**
     * 创建时间
     */
    private Date createTime;
}
