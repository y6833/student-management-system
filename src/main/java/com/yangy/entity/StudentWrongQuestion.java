package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 学生错题实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_student_wrong_questions")
public class StudentWrongQuestion {
    /**
     * 记录ID
     */
    private String id;
    
    /**
     * 学生ID
     */
    private String studentId;
    
    /**
     * 试题ID
     */
    private String questionId;
    
    /**
     * 考试ID
     */
    private String examId;
    
    /**
     * 错误次数
     */
    private Integer wrongCount;
    
    /**
     * 最后错误时间
     */
    private Date lastWrongTime;
    
    /**
     * 最后一次的错误答案
     */
    private String lastAnswer;
    
    /**
     * 是否已解决：0-未解决，1-已解决
     */
    private Boolean isResolved;
    
    /**
     * 解决时间
     */
    private Date resolvedTime;
    
    /**
     * 学生笔记
     */
    private String note;
}
