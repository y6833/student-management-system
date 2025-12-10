package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 知识点能力关联实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_knowledge_ability")
public class KnowledgeAbility {
    /**
     * 关联ID
     */
    private String id;
    
    /**
     * 知识点ID
     */
    private String knowledgeId;
    
    /**
     * 能力ID
     */
    private String abilityId;
    
    /**
     * 权重
     */
    private BigDecimal weight;
    
    /**
     * 创建时间
     */
    private Date createTime;
}
