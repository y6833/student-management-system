package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.KnowledgePoint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 知识点Mapper接口
 */
@Mapper
public interface KnowledgePointMapper extends BaseMapper<KnowledgePoint> {

    /**
     * 根据学科ID获取知识点列表
     * @param subjectId 学科ID
     * @return 知识点列表
     */
    @Select("SELECT * FROM tb_knowledge_points WHERE subject_id = #{subjectId} ORDER BY order_num")
    List<KnowledgePoint> findBySubjectId(@Param("subjectId") String subjectId);

    /**
     * 根据父知识点ID获取子知识点列表
     * @param parentId 父知识点ID
     * @return 子知识点列表
     */
    @Select("SELECT * FROM tb_knowledge_points WHERE parent_id = #{parentId} ORDER BY order_num")
    List<KnowledgePoint> findByParentId(@Param("parentId") String parentId);

    /**
     * 获取根知识点列表（没有父知识点的知识点）
     * @param subjectId 学科ID
     * @return 根知识点列表
     */
    @Select("SELECT * FROM tb_knowledge_points WHERE subject_id = #{subjectId} AND parent_id IS NULL ORDER BY order_num")
    List<KnowledgePoint> findRootKnowledgePoints(@Param("subjectId") String subjectId);

    /**
     * 获取与指定知识点相关的知识点
     * @param knowledgeId 知识点ID
     * @return 相关知识点列表
     */
    @Select("SELECT kp.id, kp.name, kp.description, kp.level, kr.relation_type, kr.weight " +
            "FROM tb_knowledge_relations kr " +
            "JOIN tb_knowledge_points kp ON kr.target_id = kp.id " +
            "WHERE kr.source_id = #{knowledgeId} " +
            "UNION " +
            "SELECT kp.id, kp.name, kp.description, kp.level, kr.relation_type, kr.weight " +
            "FROM tb_knowledge_relations kr " +
            "JOIN tb_knowledge_points kp ON kr.source_id = kp.id " +
            "WHERE kr.target_id = #{knowledgeId}")
    List<Map<String, Object>> findRelatedKnowledgePoints(@Param("knowledgeId") String knowledgeId);
}
