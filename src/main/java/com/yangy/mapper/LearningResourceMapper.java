package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.LearningResource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学习资源Mapper接口
 */
@Mapper
public interface LearningResourceMapper extends BaseMapper<LearningResource> {
    
    /**
     * 根据学科ID获取学习资源
     * @param subjectId 学科ID
     * @return 学习资源列表
     */
    @Select("SELECT * FROM tb_learning_resources WHERE subject_id = #{subjectId} AND status = 1 ORDER BY is_recommended DESC, rating DESC")
    List<LearningResource> findBySubjectId(@Param("subjectId") String subjectId);
    
    /**
     * 根据知识点ID获取相关学习资源
     * @param knowledgeId 知识点ID
     * @return 学习资源列表
     */
    @Select("SELECT r.* FROM tb_learning_resources r " +
            "JOIN tb_resource_knowledge rk ON r.id = rk.resource_id " +
            "WHERE rk.knowledge_id = #{knowledgeId} AND r.status = 1 " +
            "ORDER BY rk.relevance DESC, r.is_recommended DESC, r.rating DESC")
    List<LearningResource> findByKnowledgeId(@Param("knowledgeId") String knowledgeId);
    
    /**
     * 根据资源类型和学科ID获取学习资源
     * @param resourceType 资源类型
     * @param subjectId 学科ID
     * @return 学习资源列表
     */
    @Select("SELECT * FROM tb_learning_resources WHERE resource_type = #{resourceType} AND subject_id = #{subjectId} AND status = 1 " +
            "ORDER BY is_recommended DESC, rating DESC")
    List<LearningResource> findByTypeAndSubjectId(@Param("resourceType") String resourceType, @Param("subjectId") String subjectId);
    
    /**
     * 获取推荐的学习资源
     * @param limit 限制数量
     * @return 推荐的学习资源列表
     */
    @Select("SELECT * FROM tb_learning_resources WHERE is_recommended = 1 AND status = 1 ORDER BY rating DESC, view_count DESC LIMIT #{limit}")
    List<LearningResource> findRecommendedResources(@Param("limit") int limit);
    
    /**
     * 根据难度级别和学科ID获取学习资源
     * @param difficultyLevel 难度级别
     * @param subjectId 学科ID
     * @return 学习资源列表
     */
    @Select("SELECT * FROM tb_learning_resources WHERE difficulty_level = #{difficultyLevel} AND subject_id = #{subjectId} AND status = 1 " +
            "ORDER BY is_recommended DESC, rating DESC")
    List<LearningResource> findByDifficultyAndSubjectId(@Param("difficultyLevel") int difficultyLevel, @Param("subjectId") String subjectId);
}
