package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.QuestionKnowledge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 试题知识点关联Mapper接口
 */
@Mapper
public interface QuestionKnowledgeMapper extends BaseMapper<QuestionKnowledge> {
    
    /**
     * 根据试题ID获取知识点关联
     * @param questionId 试题ID
     * @return 知识点关联列表
     */
    @Select("SELECT * FROM tb_question_knowledge WHERE question_id = #{questionId}")
    List<QuestionKnowledge> findByQuestionId(@Param("questionId") String questionId);
    
    /**
     * 根据知识点ID获取试题关联
     * @param knowledgeId 知识点ID
     * @return 试题关联列表
     */
    @Select("SELECT * FROM tb_question_knowledge WHERE knowledge_id = #{knowledgeId}")
    List<QuestionKnowledge> findByKnowledgeId(@Param("knowledgeId") String knowledgeId);
}
