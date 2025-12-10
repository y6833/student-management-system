package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * AI辅导会话实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_ai_tutoring")
public class AiTutoring {
    /**
     * 会话ID
     */
    private String id;
    
    /**
     * 学生ID
     */
    private String studentId;
    
    /**
     * 会话标题
     */
    private String title;
    
    /**
     * 学科ID，可为空
     */
    private String subjectId;
    
    /**
     * 知识点ID，可为空
     */
    private String knowledgePointId;
    
    /**
     * 会话状态：active(进行中)、completed(已完成)
     */
    private String status;
    
    /**
     * 会话类型：homework_help(作业辅导)、concept_explanation(概念讲解)、exam_preparation(考试准备)、problem_solving(解题辅导)、general(通用辅导)
     */
    private String type;
    
    /**
     * 会话摘要
     */
    private String summary;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
    
    /**
     * 最后一条消息时间
     */
    private Date lastMessageTime;
    
    /**
     * 消息数量
     */
    private Integer messageCount;
}
