package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.StudentResourceLearning;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 学生资源学习记录Mapper接口
 */
@Mapper
public interface StudentResourceLearningMapper extends BaseMapper<StudentResourceLearning> {

    /**
     * 根据学生ID获取学习记录
     * @param studentId 学生ID
     * @return 学习记录列表
     */
    @Select("SELECT * FROM tb_student_resource_learning WHERE student_id = #{studentId} ORDER BY last_learn_time DESC")
    List<StudentResourceLearning> findByStudentId(@Param("studentId") String studentId);

    /**
     * 根据学生ID和资源ID获取学习记录
     * @param studentId 学生ID
     * @param resourceId 资源ID
     * @return 学习记录
     */
    @Select("SELECT * FROM tb_student_resource_learning WHERE student_id = #{studentId} AND resource_id = #{resourceId}")
    StudentResourceLearning findByStudentIdAndResourceId(@Param("studentId") String studentId, @Param("resourceId") String resourceId);

    /**
     * 根据学生ID和完成状态获取学习记录
     * @param studentId 学生ID
     * @param completed 完成状态
     * @return 学习记录列表
     */
    @Select("SELECT * FROM tb_student_resource_learning WHERE student_id = #{studentId} AND completed = #{completed} ORDER BY last_learn_time DESC")
    List<StudentResourceLearning> findByStudentIdAndCompleted(@Param("studentId") String studentId, @Param("completed") Boolean completed);

    /**
     * 获取学生的资源学习记录（包含资源详情）
     * @param studentId 学生ID
     * @param isCompleted 是否完成，可为空
     * @return 学习记录列表
     */
    @Select("<script>" +
            "SELECT l.*, r.title, r.resource_type, r.subject_id, r.difficulty_level " +
            "FROM tb_student_resource_learning l " +
            "JOIN tb_learning_resources r ON l.resource_id = r.id " +
            "WHERE l.student_id = #{studentId} " +
            "<if test='isCompleted != null'>" +
            "AND l.is_completed = #{isCompleted} " +
            "</if>" +
            "ORDER BY l.last_learn_time DESC" +
            "</script>")
    List<Map<String, Object>> findStudentLearningRecords(@Param("studentId") String studentId, @Param("isCompleted") Boolean isCompleted);
}
