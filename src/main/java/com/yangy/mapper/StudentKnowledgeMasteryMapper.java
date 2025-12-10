package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.StudentKnowledgeMastery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学生知识点掌握度Mapper接口
 */
@Mapper
public interface StudentKnowledgeMasteryMapper extends BaseMapper<StudentKnowledgeMastery> {
    
    /**
     * 根据学生ID获取知识点掌握度列表
     * @param studentId 学生ID
     * @return 知识点掌握度列表
     */
    @Select("SELECT * FROM tb_student_knowledge_mastery WHERE student_id = #{studentId}")
    List<StudentKnowledgeMastery> findByStudentId(@Param("studentId") String studentId);
    
    /**
     * 根据学生ID和学科ID获取知识点掌握度列表
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 知识点掌握度列表
     */
    @Select("SELECT m.* FROM tb_student_knowledge_mastery m " +
            "JOIN tb_knowledge_points k ON m.knowledge_id = k.id " +
            "WHERE m.student_id = #{studentId} AND k.subject_id = #{subjectId}")
    List<StudentKnowledgeMastery> findByStudentIdAndSubjectId(@Param("studentId") String studentId, @Param("subjectId") String subjectId);
    
    /**
     * 获取学生掌握度低于阈值的知识点
     * @param studentId 学生ID
     * @param threshold 阈值
     * @return 知识点掌握度列表
     */
    @Select("SELECT * FROM tb_student_knowledge_mastery WHERE student_id = #{studentId} AND mastery_level < #{threshold}")
    List<StudentKnowledgeMastery> findWeakKnowledgePoints(@Param("studentId") String studentId, @Param("threshold") double threshold);
}
