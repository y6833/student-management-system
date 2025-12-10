package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.ExamDifficulty;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 考试难度系数Mapper接口
 */
@Mapper
public interface ExamDifficultyMapper extends BaseMapper<ExamDifficulty> {
    
    /**
     * 根据考试ID获取难度系数
     * @param examId 考试ID
     * @return 难度系数列表
     */
    @Select("SELECT * FROM tb_exam_difficulty WHERE exam_id = #{examId}")
    List<ExamDifficulty> findByExamId(@Param("examId") String examId);
    
    /**
     * 根据考试ID和学科ID获取难度系数
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @return 难度系数
     */
    @Select("SELECT * FROM tb_exam_difficulty WHERE exam_id = #{examId} AND subject_id = #{subjectId}")
    ExamDifficulty findByExamIdAndSubjectId(@Param("examId") String examId, @Param("subjectId") String subjectId);
    
    /**
     * 获取指定年级和学科的考试难度系数列表
     * @param grade 年级
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 难度系数列表
     */
    @Select("SELECT d.* FROM tb_exam_difficulty d " +
            "JOIN ts_examination e ON d.exam_id = e.id " +
            "WHERE e.exam_grade = #{grade} AND d.subject_id = #{subjectId} " +
            "ORDER BY e.exam_date DESC LIMIT #{limit}")
    List<ExamDifficulty> findByGradeAndSubjectId(@Param("grade") String grade, @Param("subjectId") String subjectId, @Param("limit") int limit);
}
