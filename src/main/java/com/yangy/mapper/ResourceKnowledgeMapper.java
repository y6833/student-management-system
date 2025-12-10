package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.LearningResource;
import com.yangy.entity.ResourceKnowledge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 资源知识点关联Mapper接口
 */
@Mapper
public interface ResourceKnowledgeMapper extends BaseMapper<ResourceKnowledge> {

    /**
     * 根据资源ID获取知识点关联
     * @param resourceId 资源ID
     * @return 知识点关联列表
     */
    @Select("SELECT * FROM tb_resource_knowledge WHERE resource_id = #{resourceId}")
    List<ResourceKnowledge> findByResourceId(@Param("resourceId") String resourceId);

    /**
     * 根据知识点ID获取资源关联
     * @param knowledgeId 知识点ID
     * @return 资源关联列表
     */
    @Select("SELECT * FROM tb_resource_knowledge WHERE knowledge_id = #{knowledgeId}")
    List<ResourceKnowledge> findByKnowledgeId(@Param("knowledgeId") String knowledgeId);

    /**
     * 根据资源ID获取知识点详细信息
     * @param resourceId 资源ID
     * @return 知识点详细信息列表
     */
    @Select("SELECT k.id, k.name, k.description, k.level, rk.weight " +
            "FROM tb_resource_knowledge rk " +
            "JOIN tb_knowledge_points k ON rk.knowledge_id = k.id " +
            "WHERE rk.resource_id = #{resourceId}")
    List<Map<String, Object>> findKnowledgePointsByResourceId(@Param("resourceId") String resourceId);

    /**
     * 根据知识点ID获取资源列表
     * @param knowledgeId 知识点ID
     * @return 资源列表
     */
    @Select("SELECT r.* FROM tb_learning_resources r " +
            "JOIN tb_resource_knowledge rk ON r.id = rk.resource_id " +
            "WHERE rk.knowledge_id = #{knowledgeId} AND r.status = true")
    List<LearningResource> findResourcesByKnowledgeId(@Param("knowledgeId") String knowledgeId);
}
