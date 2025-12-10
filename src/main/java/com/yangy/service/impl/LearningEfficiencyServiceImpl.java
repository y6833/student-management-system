package com.yangy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yangy.entity.LearningEfficiency;
import com.yangy.entity.LearningEfficiencyAnalysis;
import com.yangy.entity.LearningPlan;
import com.yangy.entity.LearningPlanItem;
import com.yangy.mapper.LearningEfficiencyAnalysisMapper;
import com.yangy.mapper.LearningEfficiencyMapper;
import com.yangy.mapper.LearningPlanItemMapper;
import com.yangy.mapper.LearningPlanMapper;
import com.yangy.service.LearningEfficiencyService;
import com.yangy.service.LearningSuggestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 学习效率服务实现类
 */
@Service
public class LearningEfficiencyServiceImpl implements LearningEfficiencyService {

    @Autowired
    private LearningEfficiencyMapper learningEfficiencyMapper;

    @Autowired
    private LearningEfficiencyAnalysisMapper learningEfficiencyAnalysisMapper;

    @Autowired
    private LearningPlanMapper learningPlanMapper;

    @Autowired
    private LearningPlanItemMapper learningPlanItemMapper;

    @Autowired
    private LearningSuggestionService learningSuggestionService;

    /**
     * 记录学习效率
     * @param learningEfficiency 学习效率记录
     * @return 是否记录成功
     */
    @Override
    @Transactional
    public boolean recordLearningEfficiency(LearningEfficiency learningEfficiency) {
        // 检查是否已存在当天的记录
        LearningEfficiency existingRecord = getLearningEfficiencyByDate(
                learningEfficiency.getStudentId(),
                learningEfficiency.getSubjectId(),
                learningEfficiency.getDate()
        );

        if (existingRecord != null) {
            // 已存在记录，更新
            learningEfficiency.setId(existingRecord.getId());
            return updateLearningEfficiency(learningEfficiency);
        }

        // 生成ID
        learningEfficiency.setId(UUID.randomUUID().toString().replace("-", ""));

        // 设置创建和更新时间
        Date now = new Date();
        learningEfficiency.setCreateTime(now);
        learningEfficiency.setUpdateTime(now);

        // 计算效率得分
        if (learningEfficiency.getEfficiencyScore() == null) {
            double efficiencyScore = calculateEfficiencyScore(
                    learningEfficiency.getStudyDuration(),
                    learningEfficiency.getTaskCompleted(),
                    learningEfficiency.getFocusLevel().doubleValue(),
                    learningEfficiency.getInterruptionCount()
            );
            learningEfficiency.setEfficiencyScore(new BigDecimal(efficiencyScore).setScale(2, RoundingMode.HALF_UP));
        }

        return learningEfficiencyMapper.insert(learningEfficiency) > 0;
    }

    /**
     * 更新学习效率记录
     * @param learningEfficiency 学习效率记录
     * @return 是否更新成功
     */
    @Override
    @Transactional
    public boolean updateLearningEfficiency(LearningEfficiency learningEfficiency) {
        // 设置更新时间
        learningEfficiency.setUpdateTime(new Date());

        // 计算效率得分
        double efficiencyScore = calculateEfficiencyScore(
                learningEfficiency.getStudyDuration(),
                learningEfficiency.getTaskCompleted(),
                learningEfficiency.getFocusLevel().doubleValue(),
                learningEfficiency.getInterruptionCount()
        );
        learningEfficiency.setEfficiencyScore(new BigDecimal(efficiencyScore).setScale(2, RoundingMode.HALF_UP));

        return learningEfficiencyMapper.updateById(learningEfficiency) > 0;
    }

    /**
     * 获取学生在指定日期的学习效率记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param date 日期
     * @return 学习效率记录
     */
    @Override
    public LearningEfficiency getLearningEfficiencyByDate(String studentId, String subjectId, Date date) {
        return learningEfficiencyMapper.findByStudentIdAndDate(studentId, subjectId, date);
    }

    /**
     * 获取学生在指定日期范围内的学习效率记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 学习效率记录列表
     */
    @Override
    public List<LearningEfficiency> getLearningEfficiencyByDateRange(String studentId, String subjectId, Date startDate, Date endDate) {
        return learningEfficiencyMapper.findByStudentIdAndDateRange(studentId, subjectId, startDate, endDate);
    }

    /**
     * 分析学生的学习效率
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param period 分析周期：daily(每日)、weekly(每周)、monthly(每月)
     * @return 学习效率分析结果
     */
    @Override
    @Transactional
    public LearningEfficiencyAnalysis analyzeLearningEfficiency(String studentId, String subjectId, Date startDate, Date endDate, String period) {
        // 获取日期范围内的学习效率记录
        List<LearningEfficiency> efficiencyRecords = getLearningEfficiencyByDateRange(studentId, subjectId, startDate, endDate);

        if (efficiencyRecords.isEmpty()) {
            return null;
        }

        // 获取平均效率数据
        Map<String, Object> avgData = learningEfficiencyMapper.getAverageEfficiencyData(studentId, subjectId, startDate, endDate);

        // 获取最高效率记录
        LearningEfficiency highestRecord = learningEfficiencyMapper.findHighestEfficiencyRecord(studentId, subjectId, startDate, endDate);

        // 创建分析结果
        LearningEfficiencyAnalysis analysis = new LearningEfficiencyAnalysis();
        analysis.setId(UUID.randomUUID().toString().replace("-", ""));
        analysis.setStudentId(studentId);
        analysis.setSubjectId(subjectId);
        analysis.setPeriod(period);
        analysis.setStartDate(startDate);
        analysis.setEndDate(endDate);

        // 设置平均数据
        if (avgData != null) {
            if (avgData.get("avgEfficiencyScore") != null) {
                analysis.setAverageEfficiencyScore(new BigDecimal(avgData.get("avgEfficiencyScore").toString()).setScale(2, RoundingMode.HALF_UP));
            }

            if (avgData.get("avgFocusLevel") != null) {
                analysis.setAverageFocusLevel(new BigDecimal(avgData.get("avgFocusLevel").toString()).setScale(2, RoundingMode.HALF_UP));
            }

            if (avgData.get("totalStudyDuration") != null) {
                analysis.setTotalStudyDuration(Integer.parseInt(avgData.get("totalStudyDuration").toString()));
            }

            if (avgData.get("totalTaskCompleted") != null) {
                analysis.setTotalTaskCompleted(Integer.parseInt(avgData.get("totalTaskCompleted").toString()));
            }

            if (avgData.get("avgStudyDuration") != null) {
                analysis.setAverageDailyStudyDuration(new BigDecimal(avgData.get("avgStudyDuration").toString()).setScale(2, RoundingMode.HALF_UP));
            }

            if (avgData.get("maxEfficiencyScore") != null) {
                analysis.setHighestEfficiencyScore(new BigDecimal(avgData.get("maxEfficiencyScore").toString()).setScale(2, RoundingMode.HALF_UP));
            }

            if (avgData.get("minEfficiencyScore") != null) {
                analysis.setLowestEfficiencyScore(new BigDecimal(avgData.get("minEfficiencyScore").toString()).setScale(2, RoundingMode.HALF_UP));
            }
        }

        // 设置最高效率日期
        if (highestRecord != null) {
            analysis.setHighestEfficiencyDate(highestRecord.getDate());
        }

        // 分析效率趋势
        String trend = analyzeEfficiencyTrend(efficiencyRecords);
        analysis.setEfficiencyTrend(trend);

        // 生成分析结论
        String conclusion = generateAnalysisConclusion(analysis, efficiencyRecords);
        analysis.setConclusion(conclusion);

        // 生成改进建议
        String suggestions = generateImprovementSuggestions(analysis, efficiencyRecords);
        analysis.setSuggestions(suggestions);

        // 设置创建和更新时间
        Date now = new Date();
        analysis.setCreateTime(now);
        analysis.setUpdateTime(now);

        // 保存分析结果
        learningEfficiencyAnalysisMapper.insert(analysis);

        return analysis;
    }

    /**
     * 获取学生的学习效率分析记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param period 分析周期：daily(每日)、weekly(每周)、monthly(每月)
     * @param limit 限制数量
     * @return 学习效率分析记录列表
     */
    @Override
    public List<LearningEfficiencyAnalysis> getLearningEfficiencyAnalysis(String studentId, String subjectId, String period, int limit) {
        return learningEfficiencyAnalysisMapper.findByStudentIdAndPeriod(studentId, subjectId, period, limit);
    }

    /**
     * 获取学生最新的学习效率分析记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param period 分析周期：daily(每日)、weekly(每周)、monthly(每月)
     * @return 学习效率分析记录
     */
    @Override
    public LearningEfficiencyAnalysis getLatestLearningEfficiencyAnalysis(String studentId, String subjectId, String period) {
        return learningEfficiencyAnalysisMapper.findLatestAnalysis(studentId, subjectId, period);
    }

    /**
     * 获取学习效率趋势数据
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 学习效率趋势数据
     */
    @Override
    public Map<String, Object> getLearningEfficiencyTrend(String studentId, String subjectId, Date startDate, Date endDate) {
        // 获取日期范围内的学习效率记录
        List<LearningEfficiency> efficiencyRecords = getLearningEfficiencyByDateRange(studentId, subjectId, startDate, endDate);

        if (efficiencyRecords.isEmpty()) {
            return new HashMap<>();
        }

        // 按日期排序
        efficiencyRecords.sort(Comparator.comparing(LearningEfficiency::getDate));

        // 准备趋势数据
        Map<String, Object> trendData = new HashMap<>();

        // 日期列表
        List<String> dateList = new ArrayList<>();
        // 效率得分列表
        List<BigDecimal> efficiencyScoreList = new ArrayList<>();
        // 专注度列表
        List<BigDecimal> focusLevelList = new ArrayList<>();
        // 学习时长列表
        List<Integer> studyDurationList = new ArrayList<>();
        // 完成任务数列表
        List<Integer> taskCompletedList = new ArrayList<>();

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        for (LearningEfficiency record : efficiencyRecords) {
            dateList.add(dateFormat.format(record.getDate()));
            efficiencyScoreList.add(record.getEfficiencyScore());
            focusLevelList.add(record.getFocusLevel());
            studyDurationList.add(record.getStudyDuration());
            taskCompletedList.add(record.getTaskCompleted());
        }

        trendData.put("dates", dateList);
        trendData.put("efficiencyScores", efficiencyScoreList);
        trendData.put("focusLevels", focusLevelList);
        trendData.put("studyDurations", studyDurationList);
        trendData.put("taskCompleted", taskCompletedList);

        // 添加趋势分析
        trendData.put("trend", analyzeEfficiencyTrend(efficiencyRecords));

        return trendData;
    }

    /**
     * 获取学习效率统计数据
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 学习效率统计数据
     */
    @Override
    public Map<String, Object> getLearningEfficiencyStatistics(String studentId, String subjectId, Date startDate, Date endDate) {
        // 获取平均效率数据
        Map<String, Object> avgData = learningEfficiencyMapper.getAverageEfficiencyData(studentId, subjectId, startDate, endDate);

        if (avgData == null || avgData.isEmpty()) {
            return new HashMap<>();
        }

        // 获取最高效率记录
        LearningEfficiency highestRecord = learningEfficiencyMapper.findHighestEfficiencyRecord(studentId, subjectId, startDate, endDate);

        // 准备统计数据
        Map<String, Object> statisticsData = new HashMap<>();

        // 添加平均数据
        statisticsData.put("averageEfficiencyScore", avgData.get("avgEfficiencyScore"));
        statisticsData.put("averageFocusLevel", avgData.get("avgFocusLevel"));
        statisticsData.put("totalStudyDuration", avgData.get("totalStudyDuration"));
        statisticsData.put("totalTaskCompleted", avgData.get("totalTaskCompleted"));
        statisticsData.put("averageDailyStudyDuration", avgData.get("avgStudyDuration"));
        statisticsData.put("highestEfficiencyScore", avgData.get("maxEfficiencyScore"));
        statisticsData.put("lowestEfficiencyScore", avgData.get("minEfficiencyScore"));

        // 添加最高效率日期
        if (highestRecord != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            statisticsData.put("highestEfficiencyDate", dateFormat.format(highestRecord.getDate()));
        }

        // 获取日期范围内的学习效率记录
        List<LearningEfficiency> efficiencyRecords = getLearningEfficiencyByDateRange(studentId, subjectId, startDate, endDate);

        // 计算学习天数
        statisticsData.put("studyDays", efficiencyRecords.size());

        // 计算平均每天完成任务数
        if (efficiencyRecords.size() > 0) {
            double avgTasksPerDay = (double) Integer.parseInt(avgData.get("totalTaskCompleted").toString()) / efficiencyRecords.size();
            statisticsData.put("averageTasksPerDay", new BigDecimal(avgTasksPerDay).setScale(2, RoundingMode.HALF_UP));
        }

        return statisticsData;
    }

    /**
     * 生成学习效率改进建议
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @return 改进建议
     */
    @Override
    public List<Map<String, Object>> generateEfficiencyImprovementSuggestions(String studentId, String subjectId) {
        // 获取最近一周的学习效率记录
        Calendar calendar = Calendar.getInstance();
        Date endDate = calendar.getTime();
        calendar.add(Calendar.DAY_OF_MONTH, -7);
        Date startDate = calendar.getTime();

        List<LearningEfficiency> recentRecords = getLearningEfficiencyByDateRange(studentId, subjectId, startDate, endDate);

        if (recentRecords.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取平均效率数据
        Map<String, Object> avgData = learningEfficiencyMapper.getAverageEfficiencyData(studentId, subjectId, startDate, endDate);

        if (avgData == null || avgData.isEmpty()) {
            return new ArrayList<>();
        }

        // 准备建议列表
        List<Map<String, Object>> suggestions = new ArrayList<>();

        // 分析学习时长
        if (avgData.get("avgStudyDuration") != null) {
            double avgDuration = Double.parseDouble(avgData.get("avgStudyDuration").toString());

            Map<String, Object> durationSuggestion = new HashMap<>();
            durationSuggestion.put("type", "studyDuration");

            if (avgDuration < 60) {
                durationSuggestion.put("title", "增加学习时长");
                durationSuggestion.put("content", "您的平均每日学习时长较短，建议适当增加学习时间，每天至少保持2小时的高质量学习。");
                durationSuggestion.put("priority", 5);
            } else if (avgDuration > 240) {
                durationSuggestion.put("title", "优化学习时间分配");
                durationSuggestion.put("content", "您的学习时间较长，但可能存在效率不高的问题。建议采用番茄工作法，每25分钟专注学习后休息5分钟，提高学习效率。");
                durationSuggestion.put("priority", 4);
            } else {
                durationSuggestion.put("title", "保持良好的学习时长");
                durationSuggestion.put("content", "您的学习时长安排合理，建议继续保持，并尝试在高效率时段安排重要学习任务。");
                durationSuggestion.put("priority", 3);
            }

            suggestions.add(durationSuggestion);
        }

        // 分析专注度
        if (avgData.get("avgFocusLevel") != null) {
            double avgFocus = Double.parseDouble(avgData.get("avgFocusLevel").toString());

            Map<String, Object> focusSuggestion = new HashMap<>();
            focusSuggestion.put("type", "focusLevel");

            if (avgFocus < 70) {
                focusSuggestion.put("title", "提高学习专注度");
                focusSuggestion.put("content", "您的学习专注度较低，建议：1. 创建无干扰的学习环境；2. 使用专注力训练应用；3. 设定明确的学习目标；4. 采用番茄工作法提高专注力。");
                focusSuggestion.put("priority", 5);
            } else {
                focusSuggestion.put("title", "保持良好的专注状态");
                focusSuggestion.put("content", "您的学习专注度良好，建议继续保持，并尝试在高专注度时段安排难度较大的学习任务。");
                focusSuggestion.put("priority", 3);
            }

            suggestions.add(focusSuggestion);
        }

        // 分析中断情况
        double avgInterruptions = recentRecords.stream()
                .mapToInt(LearningEfficiency::getInterruptionCount)
                .average()
                .orElse(0);

        if (avgInterruptions > 3) {
            Map<String, Object> interruptionSuggestion = new HashMap<>();
            interruptionSuggestion.put("type", "interruption");
            interruptionSuggestion.put("title", "减少学习中断");
            interruptionSuggestion.put("content", "您的学习经常被中断，建议：1. 将手机设为勿扰模式；2. 使用网页屏蔽工具阻止社交媒体；3. 告知他人您的学习时间，减少打扰；4. 选择安静的学习环境。");
            interruptionSuggestion.put("priority", 4);

            suggestions.add(interruptionSuggestion);
        }

        // 分析效率得分
        if (avgData.get("avgEfficiencyScore") != null) {
            double avgEfficiency = Double.parseDouble(avgData.get("avgEfficiencyScore").toString());

            Map<String, Object> efficiencySuggestion = new HashMap<>();
            efficiencySuggestion.put("type", "efficiencyScore");

            if (avgEfficiency < 60) {
                efficiencySuggestion.put("title", "提高学习效率");
                efficiencySuggestion.put("content", "您的学习效率较低，建议：1. 制定明确的学习计划；2. 使用任务分解技术，将大任务拆分为小任务；3. 尝试不同的学习方法，找到最适合自己的；4. 定期回顾和总结学习内容。");
                efficiencySuggestion.put("priority", 5);
            } else if (avgEfficiency < 80) {
                efficiencySuggestion.put("title", "进一步提升学习效率");
                efficiencySuggestion.put("content", "您的学习效率中等，建议：1. 优化学习环境；2. 尝试主动学习法，如费曼学习法；3. 建立学习复习机制；4. 使用思维导图等工具辅助学习。");
                efficiencySuggestion.put("priority", 4);
            } else {
                efficiencySuggestion.put("title", "保持高效学习状态");
                efficiencySuggestion.put("content", "您的学习效率很高，建议继续保持，并尝试：1. 分享您的学习方法；2. 挑战更高难度的学习任务；3. 定期反思和优化您的学习策略。");
                efficiencySuggestion.put("priority", 3);
            }

            suggestions.add(efficiencySuggestion);
        }

        return suggestions;
    }

    /**
     * 计算学习效率得分
     * @param studyDuration 学习时长（分钟）
     * @param taskCompleted 完成任务数
     * @param focusLevel 专注度
     * @param interruptionCount 中断次数
     * @return 效率得分
     */
    @Override
    public double calculateEfficiencyScore(int studyDuration, int taskCompleted, double focusLevel, int interruptionCount) {
        // 基础分数：专注度占50%
        double baseScore = focusLevel * 0.5;

        // 任务完成情况：每完成一个任务加5分，最高30分
        double taskScore = Math.min(taskCompleted * 5, 30);

        // 中断惩罚：每次中断减3分，最多减15分
        double interruptionPenalty = Math.min(interruptionCount * 3, 15);

        // 时长奖励：学习时长在60-180分钟之间，每30分钟加2分，最高10分
        double durationBonus = 0;
        if (studyDuration >= 60) {
            durationBonus = Math.min((studyDuration - 60) / 30 * 2, 10);
        }

        // 计算总分
        double totalScore = baseScore + taskScore + durationBonus - interruptionPenalty;

        // 确保分数在0-100之间
        return Math.max(0, Math.min(100, totalScore));
    }

    /**
     * 分析效率趋势
     * @param efficiencyRecords 效率记录列表
     * @return 趋势：improving(提升)、stable(稳定)、declining(下降)
     */
    private String analyzeEfficiencyTrend(List<LearningEfficiency> efficiencyRecords) {
        if (efficiencyRecords.size() < 3) {
            return "stable"; // 数据不足，默认为稳定
        }

        // 按日期排序
        efficiencyRecords.sort(Comparator.comparing(LearningEfficiency::getDate));

        // 计算线性回归
        double sumX = 0;
        double sumY = 0;
        double sumXY = 0;
        double sumXX = 0;

        for (int i = 0; i < efficiencyRecords.size(); i++) {
            double x = i;
            double y = efficiencyRecords.get(i).getEfficiencyScore().doubleValue();

            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumXX += x * x;
        }

        int n = efficiencyRecords.size();
        double slope = (n * sumXY - sumX * sumY) / (n * sumXX - sumX * sumX);

        // 根据斜率判断趋势
        if (slope > 0.5) {
            return "improving";
        } else if (slope < -0.5) {
            return "declining";
        } else {
            return "stable";
        }
    }

    /**
     * 生成分析结论
     * @param analysis 分析结果
     * @param efficiencyRecords 效率记录列表
     * @return 分析结论
     */
    private String generateAnalysisConclusion(LearningEfficiencyAnalysis analysis, List<LearningEfficiency> efficiencyRecords) {
        StringBuilder conclusion = new StringBuilder();

        // 添加总体评价
        double avgEfficiency = analysis.getAverageEfficiencyScore().doubleValue();
        if (avgEfficiency >= 80) {
            conclusion.append("您的学习效率处于优秀水平，");
        } else if (avgEfficiency >= 60) {
            conclusion.append("您的学习效率处于良好水平，");
        } else {
            conclusion.append("您的学习效率有待提高，");
        }

        // 添加趋势评价
        String trend = analysis.getEfficiencyTrend();
        if ("improving".equals(trend)) {
            conclusion.append("且呈现上升趋势，继续保持！");
        } else if ("stable".equals(trend)) {
            conclusion.append("且保持稳定，建议尝试新的学习方法进一步提升。");
        } else {
            conclusion.append("且呈现下降趋势，建议及时调整学习状态。");
        }

        // 添加时长评价
        double avgDuration = analysis.getAverageDailyStudyDuration().doubleValue();
        conclusion.append("您平均每天学习").append(avgDuration).append("分钟，");

        if (avgDuration < 60) {
            conclusion.append("学习时间偏短，建议增加学习时长。");
        } else if (avgDuration > 240) {
            conclusion.append("学习时间较长，注意劳逸结合，提高学习质量。");
        } else {
            conclusion.append("学习时间安排合理。");
        }

        // 添加专注度评价
        double avgFocus = analysis.getAverageFocusLevel().doubleValue();
        conclusion.append("学习专注度为").append(avgFocus).append("%，");

        if (avgFocus < 70) {
            conclusion.append("专注度有待提高，建议减少干扰因素。");
        } else {
            conclusion.append("专注度良好，有助于提高学习效率。");
        }

        return conclusion.toString();
    }

    /**
     * 生成改进建议
     * @param analysis 分析结果
     * @param efficiencyRecords 效率记录列表
     * @return 改进建议
     */
    private String generateImprovementSuggestions(LearningEfficiencyAnalysis analysis, List<LearningEfficiency> efficiencyRecords) {
        StringBuilder suggestions = new StringBuilder();

        // 根据效率得分提供建议
        double avgEfficiency = analysis.getAverageEfficiencyScore().doubleValue();
        if (avgEfficiency < 60) {
            suggestions.append("1. 制定明确的学习计划，将大目标分解为小任务。\n");
            suggestions.append("2. 尝试番茄工作法，每25分钟专注学习后休息5分钟。\n");
            suggestions.append("3. 创建无干扰的学习环境，减少手机和社交媒体的干扰。\n");
            suggestions.append("4. 找到适合自己的学习方法，如费曼学习法、思维导图等。\n");
        } else if (avgEfficiency < 80) {
            suggestions.append("1. 优化学习环境，确保光线充足、安静舒适。\n");
            suggestions.append("2. 尝试主动学习法，如提问、总结、教授他人等。\n");
            suggestions.append("3. 建立学习复习机制，定期回顾所学内容。\n");
            suggestions.append("4. 使用思维导图等工具辅助学习，提高知识连接。\n");
        } else {
            suggestions.append("1. 挑战更高难度的学习任务，拓展知识边界。\n");
            suggestions.append("2. 定期反思和优化您的学习策略，持续提升。\n");
            suggestions.append("3. 尝试教授他人，巩固自己的知识体系。\n");
            suggestions.append("4. 保持良好的学习习惯，避免松懈。\n");
        }

        // 根据专注度提供建议
        double avgFocus = analysis.getAverageFocusLevel().doubleValue();
        if (avgFocus < 70) {
            suggestions.append("\n提高专注度建议：\n");
            suggestions.append("1. 使用专注力训练应用，如Forest、Focus To-Do等。\n");
            suggestions.append("2. 学习时将手机设为勿扰模式，远离干扰源。\n");
            suggestions.append("3. 使用白噪音或轻音乐辅助专注。\n");
            suggestions.append("4. 设定明确的学习目标，增强学习动力。\n");
        }

        // 根据学习时长提供建议
        double avgDuration = analysis.getAverageDailyStudyDuration().doubleValue();
        if (avgDuration < 60) {
            suggestions.append("\n关于学习时长的建议：\n");
            suggestions.append("1. 每天固定学习时间，养成习惯。\n");
            suggestions.append("2. 逐步增加学习时长，避免突然增加导致疲劳。\n");
            suggestions.append("3. 利用碎片时间学习，如通勤、等待时间等。\n");
        } else if (avgDuration > 240) {
            suggestions.append("\n关于学习时长的建议：\n");
            suggestions.append("1. 注意劳逸结合，避免长时间连续学习导致效率下降。\n");
            suggestions.append("2. 采用番茄工作法，每25分钟学习后休息5分钟。\n");
            suggestions.append("3. 关注学习质量而非数量，提高单位时间的学习效率。\n");
        }

        return suggestions.toString();
    }
}
