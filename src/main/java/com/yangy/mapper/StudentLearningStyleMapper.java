package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.StudentLearningStyle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学生学习风格Mapper接口
 */
@Mapper
public interface StudentLearningStyleMapper extends BaseMapper<StudentLearningStyle> {
    
    /**
     * 根据学生ID获取学习风格
     * @param studentId 学生ID
     * @return 学习风格
     */
    @Select("SELECT * FROM tb_student_learning_styles WHERE student_id = #{studentId}")
    StudentLearningStyle findByStudentId(@Param("studentId") String studentId);
    
    /**
     * 根据学习风格类型获取学生列表
     * @param styleType 风格类型
     * @return 学生学习风格列表
     */
    @Select("SELECT * FROM tb_student_learning_styles WHERE style_type = #{styleType}")
    List<StudentLearningStyle> findByStyleType(@Param("styleType") String styleType);
}
