package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.LearningSuggestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学习建议Mapper接口
 */
@Mapper
public interface LearningSuggestionMapper extends BaseMapper<LearningSuggestion> {
    
    /**
     * 根据学生ID获取学习建议
     * @param studentId 学生ID
     * @return 学习建议列表
     */
    @Select("SELECT * FROM tb_learning_suggestions WHERE student_id = #{studentId} ORDER BY create_time DESC")
    List<LearningSuggestion> findByStudentId(@Param("studentId") String studentId);
    
    /**
     * 根据学生ID和建议类型获取学习建议
     * @param studentId 学生ID
     * @param suggestionType 建议类型
     * @return 学习建议列表
     */
    @Select("SELECT * FROM tb_learning_suggestions WHERE student_id = #{studentId} AND suggestion_type = #{suggestionType} ORDER BY priority DESC, create_time DESC")
    List<LearningSuggestion> findByStudentIdAndType(@Param("studentId") String studentId, @Param("suggestionType") String suggestionType);
    
    /**
     * 获取学生未读的学习建议
     * @param studentId 学生ID
     * @return 未读的学习建议列表
     */
    @Select("SELECT * FROM tb_learning_suggestions WHERE student_id = #{studentId} AND is_read = 0 ORDER BY priority DESC, create_time DESC")
    List<LearningSuggestion> findUnreadSuggestions(@Param("studentId") String studentId);
    
    /**
     * 获取学生高优先级的学习建议
     * @param studentId 学生ID
     * @param minPriority 最小优先级
     * @return 高优先级的学习建议列表
     */
    @Select("SELECT * FROM tb_learning_suggestions WHERE student_id = #{studentId} AND priority >= #{minPriority} ORDER BY priority DESC, create_time DESC")
    List<LearningSuggestion> findHighPrioritySuggestions(@Param("studentId") String studentId, @Param("minPriority") int minPriority);
    
    /**
     * 根据学生ID和学科ID获取学习建议
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 学习建议列表
     */
    @Select("SELECT * FROM tb_learning_suggestions WHERE student_id = #{studentId} AND subject_id = #{subjectId} ORDER BY priority DESC, create_time DESC")
    List<LearningSuggestion> findByStudentIdAndSubjectId(@Param("studentId") String studentId, @Param("subjectId") String subjectId);
}
