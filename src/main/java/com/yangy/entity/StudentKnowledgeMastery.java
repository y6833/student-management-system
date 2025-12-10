package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 学生知识点掌握度实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_student_knowledge_mastery")
public class StudentKnowledgeMastery {
    /**
     * 记录ID
     */
    private String id;
    
    /**
     * 学生ID
     */
    private String studentId;
    
    /**
     * 知识点ID
     */
    private String knowledgeId;
    
    /**
     * 掌握程度：0-100
     */
    private BigDecimal masteryLevel;
    
    /**
     * 最后练习时间
     */
    private Date lastPracticeTime;
    
    /**
     * 练习次数
     */
    private Integer practiceCount;
    
    /**
     * 正确次数
     */
    private Integer correctCount;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
