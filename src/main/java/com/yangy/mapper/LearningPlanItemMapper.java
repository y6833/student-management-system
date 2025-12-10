package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.LearningPlanItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学习计划项目Mapper接口
 */
@Mapper
public interface LearningPlanItemMapper extends BaseMapper<LearningPlanItem> {
    
    /**
     * 根据计划ID获取计划项目
     * @param planId 计划ID
     * @return 计划项目列表
     */
    @Select("SELECT * FROM tb_learning_plan_items WHERE plan_id = #{planId} ORDER BY scheduled_date, priority DESC")
    List<LearningPlanItem> findByPlanId(@Param("planId") String planId);
    
    /**
     * 根据计划ID和状态获取计划项目
     * @param planId 计划ID
     * @param status 状态
     * @return 计划项目列表
     */
    @Select("SELECT * FROM tb_learning_plan_items WHERE plan_id = #{planId} AND status = #{status} ORDER BY scheduled_date, priority DESC")
    List<LearningPlanItem> findByPlanIdAndStatus(@Param("planId") String planId, @Param("status") String status);
}
