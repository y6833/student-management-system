package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 知识点实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_knowledge_points")
public class KnowledgePoint {
    /**
     * 知识点ID
     */
    private String id;
    
    /**
     * 知识点名称
     */
    private String name;
    
    /**
     * 知识点描述
     */
    private String description;
    
    /**
     * 所属学科ID
     */
    private String subjectId;
    
    /**
     * 父知识点ID，用于构建知识点层级关系
     */
    private String parentId;
    
    /**
     * 知识点难度级别：1-5
     */
    private Integer level;
    
    /**
     * 同级知识点的排序
     */
    private Integer orderNum;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
