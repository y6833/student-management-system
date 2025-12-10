package com.yangy.service;

import com.yangy.entity.StudentWrongQuestion;

import java.util.List;
import java.util.Map;

/**
 * 学习诊断服务接口
 */
public interface LearningDiagnosisService {
    
    /**
     * 添加学生错题记录
     * @param wrongQuestion 错题信息
     * @return 是否添加成功
     */
    boolean addStudentWrongQuestion(StudentWrongQuestion wrongQuestion);
    
    /**
     * 更新学生错题记录
     * @param wrongQuestion 错题信息
     * @return 是否更新成功
     */
    boolean updateStudentWrongQuestion(StudentWrongQuestion wrongQuestion);
    
    /**
     * 标记错题为已解决
     * @param id 错题记录ID
     * @param note 解决笔记
     * @return 是否标记成功
     */
    boolean resolveWrongQuestion(String id, String note);
    
    /**
     * 获取学生错题列表
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param isResolved 是否已解决，可为空
     * @return 错题列表
     */
    List<Map<String, Object>> getStudentWrongQuestions(String studentId, String subjectId, Boolean isResolved);
    
    /**
     * 获取学生错题分析
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 错题分析结果
     */
    Map<String, Object> analyzeStudentWrongQuestions(String studentId, String subjectId);
    
    /**
     * 获取学生错题知识点分布
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 知识点分布数据
     */
    Map<String, Object> getWrongQuestionKnowledgeDistribution(String studentId, String subjectId);
    
    /**
     * 获取学生错题类型分布
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 类型分布数据
     */
    Map<String, Object> getWrongQuestionTypeDistribution(String studentId, String subjectId);
    
    /**
     * 获取学生错题频率最高的知识点
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 知识点列表
     */
    List<Map<String, Object>> getMostFrequentWrongKnowledgePoints(String studentId, String subjectId, int limit);
    
    /**
     * 智能识别学生薄弱环节
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 薄弱环节列表
     */
    List<Map<String, Object>> identifyWeakPoints(String studentId, String subjectId);
    
    /**
     * 获取学生能力评估
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 能力评估结果
     */
    Map<String, Object> getStudentAbilityAssessment(String studentId, String subjectId);
    
    /**
     * 获取学生学习状态诊断
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 学习状态诊断结果
     */
    Map<String, Object> getLearningStatusDiagnosis(String studentId, String subjectId);
    
    /**
     * 获取学生错题推荐练习
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 推荐练习列表
     */
    List<Map<String, Object>> getRecommendedExercises(String studentId, String subjectId, int limit);
}
