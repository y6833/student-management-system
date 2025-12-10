package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.LearningEfficiency;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 学习效率Mapper接口
 */
@Mapper
public interface LearningEfficiencyMapper extends BaseMapper<LearningEfficiency> {
    
    /**
     * 获取学生在指定日期范围内的学习效率记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 学习效率记录列表
     */
    @Select("<script>" +
            "SELECT * FROM tb_learning_efficiency " +
            "WHERE student_id = #{studentId} " +
            "<if test='subjectId != null and subjectId != \"\"'>" +
            "AND subject_id = #{subjectId} " +
            "</if>" +
            "AND date BETWEEN #{startDate} AND #{endDate} " +
            "ORDER BY date ASC" +
            "</script>")
    List<LearningEfficiency> findByStudentIdAndDateRange(
            @Param("studentId") String studentId,
            @Param("subjectId") String subjectId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);
    
    /**
     * 获取学生在指定日期的学习效率记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param date 日期
     * @return 学习效率记录
     */
    @Select("<script>" +
            "SELECT * FROM tb_learning_efficiency " +
            "WHERE student_id = #{studentId} " +
            "<if test='subjectId != null and subjectId != \"\"'>" +
            "AND subject_id = #{subjectId} " +
            "</if>" +
            "AND date = #{date}" +
            "</script>")
    LearningEfficiency findByStudentIdAndDate(
            @Param("studentId") String studentId,
            @Param("subjectId") String subjectId,
            @Param("date") Date date);
    
    /**
     * 获取学生的平均学习效率数据
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 平均学习效率数据
     */
    @Select("<script>" +
            "SELECT " +
            "AVG(efficiency_score) as avgEfficiencyScore, " +
            "AVG(focus_level) as avgFocusLevel, " +
            "SUM(study_duration) as totalStudyDuration, " +
            "SUM(task_completed) as totalTaskCompleted, " +
            "AVG(study_duration) as avgStudyDuration, " +
            "MAX(efficiency_score) as maxEfficiencyScore, " +
            "MIN(efficiency_score) as minEfficiencyScore " +
            "FROM tb_learning_efficiency " +
            "WHERE student_id = #{studentId} " +
            "<if test='subjectId != null and subjectId != \"\"'>" +
            "AND subject_id = #{subjectId} " +
            "</if>" +
            "AND date BETWEEN #{startDate} AND #{endDate}" +
            "</script>")
    Map<String, Object> getAverageEfficiencyData(
            @Param("studentId") String studentId,
            @Param("subjectId") String subjectId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);
    
    /**
     * 获取学生的最高效率记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 最高效率记录
     */
    @Select("<script>" +
            "SELECT * FROM tb_learning_efficiency " +
            "WHERE student_id = #{studentId} " +
            "<if test='subjectId != null and subjectId != \"\"'>" +
            "AND subject_id = #{subjectId} " +
            "</if>" +
            "AND date BETWEEN #{startDate} AND #{endDate} " +
            "ORDER BY efficiency_score DESC " +
            "LIMIT 1" +
            "</script>")
    LearningEfficiency findHighestEfficiencyRecord(
            @Param("studentId") String studentId,
            @Param("subjectId") String subjectId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);
}
