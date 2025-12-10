package com.yangy.service;

import com.yangy.entity.ExamDifficulty;
import com.yangy.entity.ScoreDistribution;
import com.yangy.entity.StudentProgress;

import java.util.List;
import java.util.Map;

/**
 * 成绩分析服务接口
 */
public interface ScoreAnalysisService {
    
    /**
     * 生成成绩分布数据
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @param classId 班级ID，为空表示全年级
     * @return 成绩分布数据列表
     */
    List<ScoreDistribution> generateScoreDistribution(String examId, String subjectId, String classId);
    
    /**
     * 计算考试难度系数
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @return 考试难度系数
     */
    ExamDifficulty calculateExamDifficulty(String examId, String subjectId);
    
    /**
     * 分析学生成绩进步情况
     * @param studentId 学生ID
     * @param examIdBefore 前一次考试ID
     * @param examIdAfter 后一次考试ID
     * @param subjectId 学科ID
     * @return 学生成绩进步情况
     */
    StudentProgress analyzeStudentProgress(String studentId, String examIdBefore, String examIdAfter, String subjectId);
    
    /**
     * 获取成绩分布图表数据
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @param classId 班级ID，为空表示全年级
     * @return 图表数据，包含x轴（分数段）和y轴（学生数量）
     */
    Map<String, Object> getScoreDistributionChartData(String examId, String subjectId, String classId);
    
    /**
     * 获取班级排名段数据
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @param classId 班级ID
     * @param rankingRange 排名范围，如"1-10"
     * @return 排名段数据
     */
    Map<String, Object> getClassRankSegmentData(String examId, String subjectId, String classId, String rankingRange);
    
    /**
     * 检测成绩异常波动
     * @param studentId 学生ID
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @return 是否存在异常波动
     */
    boolean detectScoreAnomaly(String studentId, String examId, String subjectId);
    
    /**
     * 生成考试质量分析报告
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @return 分析报告数据
     */
    Map<String, Object> generateExamQualityReport(String examId, String subjectId);
}
