package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.StudentWrongQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学生错题Mapper接口
 */
@Mapper
public interface StudentWrongQuestionMapper extends BaseMapper<StudentWrongQuestion> {
    
    /**
     * 根据学生ID获取错题列表
     * @param studentId 学生ID
     * @return 错题列表
     */
    @Select("SELECT * FROM tb_student_wrong_questions WHERE student_id = #{studentId} ORDER BY last_wrong_time DESC")
    List<StudentWrongQuestion> findByStudentId(@Param("studentId") String studentId);
    
    /**
     * 根据学生ID和考试ID获取错题列表
     * @param studentId 学生ID
     * @param examId 考试ID
     * @return 错题列表
     */
    @Select("SELECT * FROM tb_student_wrong_questions WHERE student_id = #{studentId} AND exam_id = #{examId}")
    List<StudentWrongQuestion> findByStudentIdAndExamId(@Param("studentId") String studentId, @Param("examId") String examId);
    
    /**
     * 获取学生未解决的错题列表
     * @param studentId 学生ID
     * @return 未解决的错题列表
     */
    @Select("SELECT * FROM tb_student_wrong_questions WHERE student_id = #{studentId} AND is_resolved = 0 ORDER BY wrong_count DESC")
    List<StudentWrongQuestion> findUnresolvedWrongQuestions(@Param("studentId") String studentId);
    
    /**
     * 获取学生错误次数最多的题目
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 错题列表
     */
    @Select("SELECT * FROM tb_student_wrong_questions WHERE student_id = #{studentId} ORDER BY wrong_count DESC LIMIT #{limit}")
    List<StudentWrongQuestion> findMostFrequentWrongQuestions(@Param("studentId") String studentId, @Param("limit") int limit);
}
