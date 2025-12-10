package com.yangy.service;

import com.yangy.entity.LearningEfficiency;
import com.yangy.entity.LearningEfficiencyAnalysis;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 学习效率服务接口
 */
public interface LearningEfficiencyService {
    
    /**
     * 记录学习效率
     * @param learningEfficiency 学习效率记录
     * @return 是否记录成功
     */
    boolean recordLearningEfficiency(LearningEfficiency learningEfficiency);
    
    /**
     * 更新学习效率记录
     * @param learningEfficiency 学习效率记录
     * @return 是否更新成功
     */
    boolean updateLearningEfficiency(LearningEfficiency learningEfficiency);
    
    /**
     * 获取学生在指定日期的学习效率记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param date 日期
     * @return 学习效率记录
     */
    LearningEfficiency getLearningEfficiencyByDate(String studentId, String subjectId, Date date);
    
    /**
     * 获取学生在指定日期范围内的学习效率记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 学习效率记录列表
     */
    List<LearningEfficiency> getLearningEfficiencyByDateRange(String studentId, String subjectId, Date startDate, Date endDate);
    
    /**
     * 分析学生的学习效率
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param period 分析周期：daily(每日)、weekly(每周)、monthly(每月)
     * @return 学习效率分析结果
     */
    LearningEfficiencyAnalysis analyzeLearningEfficiency(String studentId, String subjectId, Date startDate, Date endDate, String period);
    
    /**
     * 获取学生的学习效率分析记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param period 分析周期：daily(每日)、weekly(每周)、monthly(每月)
     * @param limit 限制数量
     * @return 学习效率分析记录列表
     */
    List<LearningEfficiencyAnalysis> getLearningEfficiencyAnalysis(String studentId, String subjectId, String period, int limit);
    
    /**
     * 获取学生最新的学习效率分析记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param period 分析周期：daily(每日)、weekly(每周)、monthly(每月)
     * @return 学习效率分析记录
     */
    LearningEfficiencyAnalysis getLatestLearningEfficiencyAnalysis(String studentId, String subjectId, String period);
    
    /**
     * 获取学习效率趋势数据
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 学习效率趋势数据
     */
    Map<String, Object> getLearningEfficiencyTrend(String studentId, String subjectId, Date startDate, Date endDate);
    
    /**
     * 获取学习效率统计数据
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 学习效率统计数据
     */
    Map<String, Object> getLearningEfficiencyStatistics(String studentId, String subjectId, Date startDate, Date endDate);
    
    /**
     * 生成学习效率改进建议
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @return 改进建议
     */
    List<Map<String, Object>> generateEfficiencyImprovementSuggestions(String studentId, String subjectId);
    
    /**
     * 计算学习效率得分
     * @param studyDuration 学习时长（分钟）
     * @param taskCompleted 完成任务数
     * @param focusLevel 专注度
     * @param interruptionCount 中断次数
     * @return 效率得分
     */
    double calculateEfficiencyScore(int studyDuration, int taskCompleted, double focusLevel, int interruptionCount);
}
