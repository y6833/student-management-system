package com.yangy.service.impl;

import com.yangy.entity.ExamDifficulty;
import com.yangy.entity.Score;
import com.yangy.entity.ScoreDistribution;
import com.yangy.entity.StudentProgress;
import com.yangy.mapper.ExamDifficultyMapper;
import com.yangy.mapper.ScoreMapper;
import com.yangy.mapper.StudentProgressMapper;
import com.yangy.service.ExaminationService;
import com.yangy.service.ScoreAnalysisService;
import com.yangy.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 成绩分析服务实现类
 */
@Service
public class ScoreAnalysisServiceImpl implements ScoreAnalysisService {

    @Autowired
    private ScoreMapper scoreMapper;
    
    @Autowired
    private ExamDifficultyMapper examDifficultyMapper;
    
    @Autowired
    private StudentProgressMapper studentProgressMapper;
    
    @Autowired
    private ScoreService scoreService;
    
    @Autowired
    private ExaminationService examinationService;
    
    /**
     * 生成成绩分布数据
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @param classId 班级ID，为空表示全年级
     * @return 成绩分布数据列表
     */
    @Override
    @Transactional
    public List<ScoreDistribution> generateScoreDistribution(String examId, String subjectId, String classId) {
        // 获取考试成绩表名
        String tableName = "ts_score_" + examId;
        
        // 获取考试成绩列表
        List<Score> scoreList;
        if (classId != null && !classId.isEmpty()) {
            // 获取班级学生的成绩
            scoreList = scoreService.getScoresByClassAndSubject(tableName, classId, subjectId);
        } else {
            // 获取全年级学生的成绩
            scoreList = scoreService.getScoresBySubject(tableName, subjectId);
        }
        
        // 如果没有成绩数据，返回空列表
        if (scoreList == null || scoreList.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 定义分数段
        double[] ranges = {0, 60, 70, 80, 90, 100};
        List<ScoreDistribution> distributionList = new ArrayList<>();
        
        // 计算总人数
        int totalStudents = scoreList.size();
        
        // 按分数段统计学生数量
        for (int i = 0; i < ranges.length - 1; i++) {
            double minScore = ranges[i];
            double maxScore = ranges[i + 1];
            
            // 统计该分数段的学生数量
            int count = 0;
            for (Score score : scoreList) {
                if (score.getScore() >= minScore && score.getScore() < maxScore) {
                    count++;
                }
            }
            
            // 计算百分比
            BigDecimal percentage = BigDecimal.ZERO;
            if (totalStudents > 0) {
                percentage = new BigDecimal(count).divide(new BigDecimal(totalStudents), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP);
            }
            
            // 创建分布数据
            ScoreDistribution distribution = new ScoreDistribution();
            distribution.setId(UUID.randomUUID().toString().replace("-", ""));
            distribution.setExamId(examId);
            distribution.setSubjectId(subjectId);
            distribution.setClassId(classId);
            distribution.setScoreRangeMin(new BigDecimal(minScore));
            distribution.setScoreRangeMax(new BigDecimal(maxScore));
            distribution.setStudentCount(count);
            distribution.setPercentage(percentage);
            distribution.setCreateTime(new Date());
            
            distributionList.add(distribution);
        }
        
        return distributionList;
    }
    
    /**
     * 计算考试难度系数
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @return 考试难度系数
     */
    @Override
    @Transactional
    public ExamDifficulty calculateExamDifficulty(String examId, String subjectId) {
        // 获取考试成绩表名
        String tableName = "ts_score_" + examId;
        
        // 获取考试成绩列表
        List<Score> scoreList = scoreService.getScoresBySubject(tableName, subjectId);
        
        // 如果没有成绩数据，返回null
        if (scoreList == null || scoreList.isEmpty()) {
            return null;
        }
        
        // 计算平均分
        double sum = 0;
        double max = Double.MIN_VALUE;
        double min = Double.MAX_VALUE;
        
        for (Score score : scoreList) {
            double scoreValue = score.getScore();
            sum += scoreValue;
            max = Math.max(max, scoreValue);
            min = Math.min(min, scoreValue);
        }
        
        double average = sum / scoreList.size();
        
        // 计算标准差
        double variance = 0;
        for (Score score : scoreList) {
            variance += Math.pow(score.getScore() - average, 2);
        }
        variance /= scoreList.size();
        double standardDeviation = Math.sqrt(variance);
        
        // 计算及格率和优秀率
        int passCount = 0;
        int excellentCount = 0;
        for (Score score : scoreList) {
            if (score.getScore() >= 60) {
                passCount++;
            }
            if (score.getScore() >= 90) {
                excellentCount++;
            }
        }
        
        double passRate = (double) passCount / scoreList.size() * 100;
        double excellentRate = (double) excellentCount / scoreList.size() * 100;
        
        // 计算难度系数 (1 - 平均分/满分)
        double fullMarks = 100; // 假设满分为100
        double difficultyCoefficient = 1 - (average / fullMarks);
        
        // 创建难度系数对象
        ExamDifficulty examDifficulty = new ExamDifficulty();
        examDifficulty.setId(UUID.randomUUID().toString().replace("-", ""));
        examDifficulty.setExamId(examId);
        examDifficulty.setSubjectId(subjectId);
        examDifficulty.setDifficultyCoefficient(new BigDecimal(difficultyCoefficient).setScale(2, RoundingMode.HALF_UP));
        examDifficulty.setAverageScore(new BigDecimal(average).setScale(2, RoundingMode.HALF_UP));
        examDifficulty.setHighestScore(new BigDecimal(max).setScale(2, RoundingMode.HALF_UP));
        examDifficulty.setLowestScore(new BigDecimal(min).setScale(2, RoundingMode.HALF_UP));
        examDifficulty.setStandardDeviation(new BigDecimal(standardDeviation).setScale(2, RoundingMode.HALF_UP));
        examDifficulty.setPassRate(new BigDecimal(passRate).setScale(2, RoundingMode.HALF_UP));
        examDifficulty.setExcellentRate(new BigDecimal(excellentRate).setScale(2, RoundingMode.HALF_UP));
        examDifficulty.setCreateTime(new Date());
        examDifficulty.setUpdateTime(new Date());
        
        return examDifficulty;
    }
    
    /**
     * 分析学生成绩进步情况
     * @param studentId 学生ID
     * @param examIdBefore 前一次考试ID
     * @param examIdAfter 后一次考试ID
     * @param subjectId 学科ID
     * @return 学生成绩进步情况
     */
    @Override
    @Transactional
    public StudentProgress analyzeStudentProgress(String studentId, String examIdBefore, String examIdAfter, String subjectId) {
        // 获取考试成绩表名
        String tableNameBefore = "ts_score_" + examIdBefore;
        String tableNameAfter = "ts_score_" + examIdAfter;
        
        // 获取学生前后两次考试的成绩
        Score scoreBefore = scoreService.getScoreByStudentAndSubject(tableNameBefore, studentId, subjectId);
        Score scoreAfter = scoreService.getScoreByStudentAndSubject(tableNameAfter, studentId, subjectId);
        
        // 如果没有成绩数据，返回null
        if (scoreBefore == null || scoreAfter == null) {
            return null;
        }
        
        // 获取学生前后两次考试的排名
        int rankBefore = scoreService.getStudentRank(tableNameBefore, studentId, subjectId);
        int rankAfter = scoreService.getStudentRank(tableNameAfter, studentId, subjectId);
        
        // 计算进步值和进步率
        double progressValue = scoreAfter.getScore() - scoreBefore.getScore();
        double progressRate = 0;
        if (scoreBefore.getScore() > 0) {
            progressRate = progressValue / scoreBefore.getScore() * 100;
        }
        
        // 计算排名变化（排名下降为正，上升为负）
        int rankChange = rankBefore - rankAfter;
        
        // 创建进步情况对象
        StudentProgress progress = new StudentProgress();
        progress.setId(UUID.randomUUID().toString().replace("-", ""));
        progress.setStudentId(studentId);
        progress.setSubjectId(subjectId);
        progress.setExamIdBefore(examIdBefore);
        progress.setExamIdAfter(examIdAfter);
        progress.setScoreBefore(new BigDecimal(scoreBefore.getScore()).setScale(2, RoundingMode.HALF_UP));
        progress.setScoreAfter(new BigDecimal(scoreAfter.getScore()).setScale(2, RoundingMode.HALF_UP));
        progress.setProgressValue(new BigDecimal(progressValue).setScale(2, RoundingMode.HALF_UP));
        progress.setProgressRate(new BigDecimal(progressRate).setScale(2, RoundingMode.HALF_UP));
        progress.setRankBefore(rankBefore);
        progress.setRankAfter(rankAfter);
        progress.setRankChange(rankChange);
        progress.setCreateTime(new Date());
        
        return progress;
    }
    
    /**
     * 获取成绩分布图表数据
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @param classId 班级ID，为空表示全年级
     * @return 图表数据，包含x轴（分数段）和y轴（学生数量）
     */
    @Override
    public Map<String, Object> getScoreDistributionChartData(String examId, String subjectId, String classId) {
        // 生成成绩分布数据
        List<ScoreDistribution> distributionList = generateScoreDistribution(examId, subjectId, classId);
        
        // 准备图表数据
        List<String> xAxisData = new ArrayList<>(); // 分数段
        List<Integer> yAxisData = new ArrayList<>(); // 学生数量
        List<BigDecimal> percentageData = new ArrayList<>(); // 百分比
        
        for (ScoreDistribution distribution : distributionList) {
            String range = distribution.getScoreRangeMin() + "-" + distribution.getScoreRangeMax();
            xAxisData.add(range);
            yAxisData.add(distribution.getStudentCount());
            percentageData.add(distribution.getPercentage());
        }
        
        // 返回图表数据
        Map<String, Object> chartData = new HashMap<>();
        chartData.put("xAxis", xAxisData);
        chartData.put("yAxis", yAxisData);
        chartData.put("percentage", percentageData);
        
        return chartData;
    }
    
    /**
     * 获取班级排名段数据
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @param classId 班级ID
     * @param rankingRange 排名范围，如"1-10"
     * @return 排名段数据
     */
    @Override
    public Map<String, Object> getClassRankSegmentData(String examId, String subjectId, String classId, String rankingRange) {
        // 解析排名范围
        String[] parts = rankingRange.split("-");
        int minRank = Integer.parseInt(parts[0]);
        int maxRank = Integer.parseInt(parts[1]);
        
        // 获取考试成绩表名
        String tableName = "ts_score_" + examId;
        
        // 获取班级学生的成绩并按分数降序排序
        List<Score> scoreList = scoreService.getScoresByClassAndSubject(tableName, classId, subjectId);
        scoreList.sort((s1, s2) -> Double.compare(s2.getScore(), s1.getScore()));
        
        // 统计排名在指定范围内的学生数量
        int count = 0;
        for (int i = minRank - 1; i < maxRank && i < scoreList.size(); i++) {
            count++;
        }
        
        // 计算班级总人数
        int totalStudents = scoreList.size();
        
        // 计算百分比
        double percentage = 0;
        if (totalStudents > 0) {
            percentage = (double) count / totalStudents * 100;
        }
        
        // 返回排名段数据
        Map<String, Object> segmentData = new HashMap<>();
        segmentData.put("examId", examId);
        segmentData.put("subjectId", subjectId);
        segmentData.put("classId", classId);
        segmentData.put("rankingRange", rankingRange);
        segmentData.put("studentCount", count);
        segmentData.put("totalStudents", totalStudents);
        segmentData.put("percentage", new BigDecimal(percentage).setScale(2, RoundingMode.HALF_UP));
        
        return segmentData;
    }
    
    /**
     * 检测成绩异常波动
     * @param studentId 学生ID
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @return 是否存在异常波动
     */
    @Override
    public boolean detectScoreAnomaly(String studentId, String examId, String subjectId) {
        // 获取学生历史考试成绩
        List<Score> historyScores = scoreService.getStudentHistoryScores(studentId, subjectId);
        
        // 如果历史成绩少于3次，无法判断异常波动
        if (historyScores.size() < 3) {
            return false;
        }
        
        // 获取当前考试成绩
        String tableName = "ts_score_" + examId;
        Score currentScore = scoreService.getScoreByStudentAndSubject(tableName, studentId, subjectId);
        
        if (currentScore == null) {
            return false;
        }
        
        // 计算历史成绩的平均值和标准差
        double sum = 0;
        for (Score score : historyScores) {
            sum += score.getScore();
        }
        double average = sum / historyScores.size();
        
        double variance = 0;
        for (Score score : historyScores) {
            variance += Math.pow(score.getScore() - average, 2);
        }
        variance /= historyScores.size();
        double standardDeviation = Math.sqrt(variance);
        
        // 计算当前成绩与平均值的差距（以标准差为单位）
        double deviation = Math.abs(currentScore.getScore() - average) / standardDeviation;
        
        // 如果偏差超过2个标准差，认为存在异常波动
        return deviation > 2;
    }
    
    /**
     * 生成考试质量分析报告
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @return 分析报告数据
     */
    @Override
    public Map<String, Object> generateExamQualityReport(String examId, String subjectId) {
        // 计算考试难度系数
        ExamDifficulty difficulty = calculateExamDifficulty(examId, subjectId);
        
        if (difficulty == null) {
            return null;
        }
        
        // 获取考试成绩表名
        String tableName = "ts_score_" + examId;
        
        // 获取考试成绩列表
        List<Score> scoreList = scoreService.getScoresBySubject(tableName, subjectId);
        
        // 计算成绩分布
        Map<String, Object> distributionData = getScoreDistributionChartData(examId, subjectId, null);
        
        // 准备分析报告数据
        Map<String, Object> reportData = new HashMap<>();
        reportData.put("examId", examId);
        reportData.put("subjectId", subjectId);
        reportData.put("difficulty", difficulty);
        reportData.put("distribution", distributionData);
        reportData.put("totalStudents", scoreList.size());
        
        // 添加评语
        String comment = generateExamQualityComment(difficulty);
        reportData.put("comment", comment);
        
        return reportData;
    }
    
    /**
     * 根据难度系数生成考试质量评语
     * @param difficulty 难度系数
     * @return 评语
     */
    private String generateExamQualityComment(ExamDifficulty difficulty) {
        StringBuilder comment = new StringBuilder();
        
        // 评价难度
        double difficultyValue = difficulty.getDifficultyCoefficient().doubleValue();
        if (difficultyValue < 0.3) {
            comment.append("本次考试难度较低，");
        } else if (difficultyValue < 0.5) {
            comment.append("本次考试难度适中，");
        } else if (difficultyValue < 0.7) {
            comment.append("本次考试难度较高，");
        } else {
            comment.append("本次考试难度很高，");
        }
        
        // 评价平均分
        double averageScore = difficulty.getAverageScore().doubleValue();
        if (averageScore < 60) {
            comment.append("平均分较低，需要加强教学。");
        } else if (averageScore < 70) {
            comment.append("平均分一般，有提升空间。");
        } else if (averageScore < 80) {
            comment.append("平均分良好，教学效果不错。");
        } else {
            comment.append("平均分优秀，教学效果显著。");
        }
        
        // 评价及格率和优秀率
        double passRate = difficulty.getPassRate().doubleValue();
        double excellentRate = difficulty.getExcellentRate().doubleValue();
        
        comment.append(" 及格率为").append(passRate).append("%，");
        
        if (passRate < 60) {
            comment.append("较低，");
        } else if (passRate < 80) {
            comment.append("一般，");
        } else {
            comment.append("较高，");
        }
        
        comment.append("优秀率为").append(excellentRate).append("%，");
        
        if (excellentRate < 10) {
            comment.append("较低。");
        } else if (excellentRate < 30) {
            comment.append("一般。");
        } else {
            comment.append("较高。");
        }
        
        // 添加建议
        comment.append(" 建议：");
        
        if (passRate < 60) {
            comment.append("加强基础知识教学，提高学生掌握程度；");
        }
        
        if (excellentRate < 20) {
            comment.append("注重培养学生的解题能力，提高优秀率；");
        }
        
        if (difficultyValue > 0.6) {
            comment.append("适当降低考试难度，增强学生信心；");
        }
        
        if (difficultyValue < 0.3) {
            comment.append("适当提高考试难度，增加区分度；");
        }
        
        return comment.toString();
    }
}
