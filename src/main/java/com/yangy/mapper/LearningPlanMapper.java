package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.LearningPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学习计划Mapper接口
 */
@Mapper
public interface LearningPlanMapper extends BaseMapper<LearningPlan> {
    
    /**
     * 根据学生ID获取学习计划
     * @param studentId 学生ID
     * @return 学习计划列表
     */
    @Select("SELECT * FROM tb_learning_plans WHERE student_id = #{studentId} ORDER BY create_time DESC")
    List<LearningPlan> findByStudentId(@Param("studentId") String studentId);
    
    /**
     * 根据学生ID和状态获取学习计划
     * @param studentId 学生ID
     * @param status 状态
     * @return 学习计划列表
     */
    @Select("SELECT * FROM tb_learning_plans WHERE student_id = #{studentId} AND status = #{status} ORDER BY create_time DESC")
    List<LearningPlan> findByStudentIdAndStatus(@Param("studentId") String studentId, @Param("status") String status);
}
