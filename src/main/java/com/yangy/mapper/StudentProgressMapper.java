package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.StudentProgress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学生成绩进步Mapper接口
 */
@Mapper
public interface StudentProgressMapper extends BaseMapper<StudentProgress> {
    
    /**
     * 根据学生ID获取成绩进步记录
     * @param studentId 学生ID
     * @return 成绩进步记录列表
     */
    @Select("SELECT * FROM tb_student_progress WHERE student_id = #{studentId} ORDER BY create_time DESC")
    List<StudentProgress> findByStudentId(@Param("studentId") String studentId);
    
    /**
     * 根据学生ID和学科ID获取成绩进步记录
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 成绩进步记录列表
     */
    @Select("SELECT * FROM tb_student_progress WHERE student_id = #{studentId} AND subject_id = #{subjectId} ORDER BY create_time DESC")
    List<StudentProgress> findByStudentIdAndSubjectId(@Param("studentId") String studentId, @Param("subjectId") String subjectId);
    
    /**
     * 获取学生最近的成绩进步记录
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 成绩进步记录列表
     */
    @Select("SELECT * FROM tb_student_progress WHERE student_id = #{studentId} ORDER BY create_time DESC LIMIT #{limit}")
    List<StudentProgress> findRecentProgressByStudentId(@Param("studentId") String studentId, @Param("limit") int limit);
    
    /**
     * 获取班级学生的平均进步率
     * @param classId 班级ID
     * @param examIdBefore 前一次考试ID
     * @param examIdAfter 后一次考试ID
     * @param subjectId 学科ID
     * @return 平均进步率
     */
    @Select("SELECT AVG(progress_rate) FROM tb_student_progress p " +
            "JOIN tb_students s ON p.student_id = s.id " +
            "WHERE s.class_id = #{classId} AND p.exam_id_before = #{examIdBefore} " +
            "AND p.exam_id_after = #{examIdAfter} AND p.subject_id = #{subjectId}")
    double getClassAverageProgressRate(@Param("classId") String classId, @Param("examIdBefore") String examIdBefore, 
                                      @Param("examIdAfter") String examIdAfter, @Param("subjectId") String subjectId);
}
