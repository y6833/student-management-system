package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 知识点关联实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_knowledge_relations")
public class KnowledgeRelation {
    /**
     * 关联ID
     */
    private String id;
    
    /**
     * 源知识点ID
     */
    private String sourceId;
    
    /**
     * 目标知识点ID
     */
    private String targetId;
    
    /**
     * 关联类型：prerequisite(前置)、related(相关)、extension(扩展)
     */
    private String relationType;
    
    /**
     * 关联权重
     */
    private BigDecimal weight;
    
    /**
     * 关联描述
     */
    private String description;
    
    /**
     * 创建时间
     */
    private Date createTime;
}
