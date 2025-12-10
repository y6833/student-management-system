package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.StudentAbilityLevel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学生能力水平Mapper接口
 */
@Mapper
public interface StudentAbilityLevelMapper extends BaseMapper<StudentAbilityLevel> {
    
    /**
     * 根据学生ID获取能力水平
     * @param studentId 学生ID
     * @return 能力水平列表
     */
    @Select("SELECT * FROM tb_student_ability_level WHERE student_id = #{studentId}")
    List<StudentAbilityLevel> findByStudentId(@Param("studentId") String studentId);
    
    /**
     * 根据学生ID和学科ID获取能力水平
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 能力水平
     */
    @Select("SELECT * FROM tb_student_ability_level WHERE student_id = #{studentId} AND subject_id = #{subjectId}")
    StudentAbilityLevel findByStudentIdAndSubjectId(@Param("studentId") String studentId, @Param("subjectId") String subjectId);
}
