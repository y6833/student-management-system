package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.LearningMethodSuggestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学习方法建议Mapper接口
 */
@Mapper
public interface LearningMethodSuggestionMapper extends BaseMapper<LearningMethodSuggestion> {
    
    /**
     * 根据学习风格获取方法建议
     * @param learningStyle 学习风格
     * @return 方法建议列表
     */
    @Select("SELECT * FROM tb_learning_method_suggestions WHERE learning_style = #{learningStyle}")
    List<LearningMethodSuggestion> findByLearningStyle(@Param("learningStyle") String learningStyle);
    
    /**
     * 根据学科ID获取方法建议
     * @param subjectId 学科ID
     * @return 方法建议列表
     */
    @Select("SELECT * FROM tb_learning_method_suggestions WHERE subject_id = #{subjectId}")
    List<LearningMethodSuggestion> findBySubjectId(@Param("subjectId") String subjectId);
    
    /**
     * 根据学习风格和学科ID获取方法建议
     * @param learningStyle 学习风格
     * @param subjectId 学科ID
     * @return 方法建议列表
     */
    @Select("SELECT * FROM tb_learning_method_suggestions WHERE learning_style = #{learningStyle} AND subject_id = #{subjectId}")
    List<LearningMethodSuggestion> findByLearningStyleAndSubjectId(@Param("learningStyle") String learningStyle, @Param("subjectId") String subjectId);
}
