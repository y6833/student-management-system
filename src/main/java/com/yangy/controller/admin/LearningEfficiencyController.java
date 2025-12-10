package com.yangy.controller.admin;

import com.yangy.entity.LearningEfficiency;
import com.yangy.entity.LearningEfficiencyAnalysis;
import com.yangy.service.LearningEfficiencyService;
import com.yangy.util.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 学习效率管理控制器
 */
@Api(tags = "学习效率管理")
@RestController
@RequestMapping("/sms/admin/learning/efficiency")
public class LearningEfficiencyController {

    @Autowired
    private LearningEfficiencyService learningEfficiencyService;

    /**
     * 记录学习效率
     * @param learningEfficiency 学习效率记录
     * @return 记录结果
     */
    @ApiOperation("记录学习效率")
    @PostMapping("/record")
    public Result recordLearningEfficiency(@RequestBody LearningEfficiency learningEfficiency) {
        boolean success = learningEfficiencyService.recordLearningEfficiency(learningEfficiency);

        if (success) {
            return Result.ok().message("记录学习效率成功");
        } else {
            return Result.fail().message("记录学习效率失败");
        }
    }

    /**
     * 更新学习效率记录
     * @param learningEfficiency 学习效率记录
     * @return 更新结果
     */
    @ApiOperation("更新学习效率记录")
    @PutMapping("/update")
    public Result updateLearningEfficiency(@RequestBody LearningEfficiency learningEfficiency) {
        boolean success = learningEfficiencyService.updateLearningEfficiency(learningEfficiency);

        if (success) {
            return Result.ok().message("更新学习效率记录成功");
        } else {
            return Result.fail().message("更新学习效率记录失败");
        }
    }

    /**
     * 获取学生在指定日期的学习效率记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param date 日期
     * @return 学习效率记录
     */
    @ApiOperation("获取学生在指定日期的学习效率记录")
    @GetMapping("/getByDate")
    public Result getLearningEfficiencyByDate(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID") @RequestParam(required = false) String subjectId,
            @ApiParam(value = "日期", required = true) @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {

        LearningEfficiency efficiency = learningEfficiencyService.getLearningEfficiencyByDate(studentId, subjectId, date);

        if (efficiency != null) {
            return Result.ok(efficiency).message("获取学习效率记录成功");
        } else {
            return Result.ok().message("未找到学习效率记录");
        }
    }

    /**
     * 获取学生在指定日期范围内的学习效率记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 学习效率记录列表
     */
    @ApiOperation("获取学生在指定日期范围内的学习效率记录")
    @GetMapping("/getByDateRange")
    public Result getLearningEfficiencyByDateRange(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID") @RequestParam(required = false) String subjectId,
            @ApiParam(value = "开始日期", required = true) @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @ApiParam(value = "结束日期", required = true) @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {

        List<LearningEfficiency> efficiencyList = learningEfficiencyService.getLearningEfficiencyByDateRange(studentId, subjectId, startDate, endDate);

        return Result.ok(efficiencyList).message("获取学习效率记录列表成功");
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
    @ApiOperation("分析学生的学习效率")
    @GetMapping("/analyze")
    public Result analyzeLearningEfficiency(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID") @RequestParam(required = false) String subjectId,
            @ApiParam(value = "开始日期", required = true) @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @ApiParam(value = "结束日期", required = true) @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate,
            @ApiParam(value = "分析周期", required = true) @RequestParam String period) {

        LearningEfficiencyAnalysis analysis = learningEfficiencyService.analyzeLearningEfficiency(studentId, subjectId, startDate, endDate, period);

        if (analysis != null) {
            return Result.ok(analysis).message("分析学习效率成功");
        } else {
            return Result.fail().message("分析学习效率失败，可能是数据不足");
        }
    }

    /**
     * 获取学生的学习效率分析记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param period 分析周期：daily(每日)、weekly(每周)、monthly(每月)
     * @param limit 限制数量
     * @return 学习效率分析记录列表
     */
    @ApiOperation("获取学生的学习效率分析记录")
    @GetMapping("/getAnalysis")
    public Result getLearningEfficiencyAnalysis(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID") @RequestParam(required = false) String subjectId,
            @ApiParam(value = "分析周期", required = true) @RequestParam String period,
            @ApiParam(value = "限制数量", defaultValue = "5") @RequestParam(defaultValue = "5") int limit) {

        List<LearningEfficiencyAnalysis> analysisList = learningEfficiencyService.getLearningEfficiencyAnalysis(studentId, subjectId, period, limit);

        return Result.ok(analysisList).message("获取学习效率分析记录列表成功");
    }

    /**
     * 获取学生最新的学习效率分析记录
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param period 分析周期：daily(每日)、weekly(每周)、monthly(每月)
     * @return 学习效率分析记录
     */
    @ApiOperation("获取学生最新的学习效率分析记录")
    @GetMapping("/getLatestAnalysis")
    public Result getLatestLearningEfficiencyAnalysis(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID") @RequestParam(required = false) String subjectId,
            @ApiParam(value = "分析周期", required = true) @RequestParam String period) {

        LearningEfficiencyAnalysis analysis = learningEfficiencyService.getLatestLearningEfficiencyAnalysis(studentId, subjectId, period);

        if (analysis != null) {
            return Result.ok(analysis).message("获取最新学习效率分析记录成功");
        } else {
            return Result.ok().message("未找到学习效率分析记录");
        }
    }

    /**
     * 获取学习效率趋势数据
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 学习效率趋势数据
     */
    @ApiOperation("获取学习效率趋势数据")
    @GetMapping("/getTrend")
    public Result getLearningEfficiencyTrend(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID") @RequestParam(required = false) String subjectId,
            @ApiParam(value = "开始日期", required = true) @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @ApiParam(value = "结束日期", required = true) @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {

        Map<String, Object> trendData = learningEfficiencyService.getLearningEfficiencyTrend(studentId, subjectId, startDate, endDate);

        return Result.ok(trendData).message("获取学习效率趋势数据成功");
    }

    /**
     * 获取学习效率统计数据
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 学习效率统计数据
     */
    @ApiOperation("获取学习效率统计数据")
    @GetMapping("/getStatistics")
    public Result getLearningEfficiencyStatistics(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID") @RequestParam(required = false) String subjectId,
            @ApiParam(value = "开始日期", required = true) @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @ApiParam(value = "结束日期", required = true) @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {

        Map<String, Object> statisticsData = learningEfficiencyService.getLearningEfficiencyStatistics(studentId, subjectId, startDate, endDate);

        return Result.ok(statisticsData).message("获取学习效率统计数据成功");
    }

    /**
     * 生成学习效率改进建议
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @return 改进建议
     */
    @ApiOperation("生成学习效率改进建议")
    @GetMapping("/generateSuggestions")
    public Result generateEfficiencyImprovementSuggestions(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID") @RequestParam(required = false) String subjectId) {

        List<Map<String, Object>> suggestions = learningEfficiencyService.generateEfficiencyImprovementSuggestions(studentId, subjectId);

        return Result.ok(suggestions).message("生成学习效率改进建议成功");
    }
}
