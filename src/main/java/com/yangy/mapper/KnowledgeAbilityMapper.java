package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.KnowledgeAbility;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 知识点能力关联Mapper接口
 */
@Mapper
public interface KnowledgeAbilityMapper extends BaseMapper<KnowledgeAbility> {
    
    /**
     * 根据知识点ID获取能力关联
     * @param knowledgeId 知识点ID
     * @return 能力关联列表
     */
    @Select("SELECT * FROM tb_knowledge_abilities WHERE knowledge_id = #{knowledgeId}")
    List<KnowledgeAbility> findByKnowledgeId(@Param("knowledgeId") String knowledgeId);
    
    /**
     * 根据能力ID获取知识点关联
     * @param abilityId 能力ID
     * @return 知识点关联列表
     */
    @Select("SELECT * FROM tb_knowledge_abilities WHERE ability_id = #{abilityId}")
    List<KnowledgeAbility> findByAbilityId(@Param("abilityId") String abilityId);
}
