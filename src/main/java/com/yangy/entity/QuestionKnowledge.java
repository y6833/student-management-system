package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 试题知识点关联实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_question_knowledge")
public class QuestionKnowledge {
    /**
     * 关联ID
     */
    private String id;
    
    /**
     * 试题ID
     */
    private String questionId;
    
    /**
     * 知识点ID
     */
    private String knowledgeId;
    
    /**
     * 权重（表示该试题对应知识点的覆盖程度）
     */
    private BigDecimal weight;
    
    /**
     * 创建时间
     */
    private Date createTime;
}
