package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 资源知识点关联实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_resource_knowledge")
public class ResourceKnowledge {
    
    /**
     * 关联ID
     */
    private String id;
    
    /**
     * 资源ID
     */
    private String resourceId;
    
    /**
     * 知识点ID
     */
    private String knowledgeId;
    
    /**
     * 关联权重（1-5，表示资源对该知识点的覆盖程度）
     */
    private Integer weight;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
