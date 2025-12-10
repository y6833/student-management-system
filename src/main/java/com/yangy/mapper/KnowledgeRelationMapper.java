package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.KnowledgeRelation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 知识点关联Mapper接口
 */
@Mapper
public interface KnowledgeRelationMapper extends BaseMapper<KnowledgeRelation> {
    
    /**
     * 根据源知识点ID获取关联
     * @param sourceId 源知识点ID
     * @return 关联列表
     */
    @Select("SELECT * FROM tb_knowledge_relations WHERE source_id = #{sourceId}")
    List<KnowledgeRelation> findBySourceId(@Param("sourceId") String sourceId);
    
    /**
     * 根据目标知识点ID获取关联
     * @param targetId 目标知识点ID
     * @return 关联列表
     */
    @Select("SELECT * FROM tb_knowledge_relations WHERE target_id = #{targetId}")
    List<KnowledgeRelation> findByTargetId(@Param("targetId") String targetId);
    
    /**
     * 根据关联类型获取关联
     * @param relationType 关联类型
     * @return 关联列表
     */
    @Select("SELECT * FROM tb_knowledge_relations WHERE relation_type = #{relationType}")
    List<KnowledgeRelation> findByRelationType(@Param("relationType") String relationType);
}
