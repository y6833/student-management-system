package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.LearningEfficiencyAnalysis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学习效率分析Mapper接口
 */
@Mapper
public interface LearningEfficiencyAnalysisMapper extends BaseMapper<LearningEfficiencyAnalysis> {
    
    /**
     * 获取学生的学习效率分析记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param period 分析周期：daily(每日)、weekly(每周)、monthly(每月)
     * @param limit 限制数量
     * @return 学习效率分析记录列表
     */
    @Select("<script>" +
            "SELECT * FROM tb_learning_efficiency_analysis " +
            "WHERE student_id = #{studentId} " +
            "<if test='subjectId != null and subjectId != \"\"'>" +
            "AND subject_id = #{subjectId} " +
            "</if>" +
            "AND period = #{period} " +
            "ORDER BY end_date DESC " +
            "LIMIT #{limit}" +
            "</script>")
    List<LearningEfficiencyAnalysis> findByStudentIdAndPeriod(
            @Param("studentId") String studentId,
            @Param("subjectId") String subjectId,
            @Param("period") String period,
            @Param("limit") int limit);
    
    /**
     * 获取学生最新的学习效率分析记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param period 分析周期：daily(每日)、weekly(每周)、monthly(每月)
     * @return 学习效率分析记录
     */
    @Select("<script>" +
            "SELECT * FROM tb_learning_efficiency_analysis " +
            "WHERE student_id = #{studentId} " +
            "<if test='subjectId != null and subjectId != \"\"'>" +
            "AND subject_id = #{subjectId} " +
            "</if>" +
            "AND period = #{period} " +
            "ORDER BY end_date DESC " +
            "LIMIT 1" +
            "</script>")
    LearningEfficiencyAnalysis findLatestAnalysis(
            @Param("studentId") String studentId,
            @Param("subjectId") String subjectId,
            @Param("period") String period);
}
