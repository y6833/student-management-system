package com.yangy.controller.admin;

import com.yangy.entity.ExamDifficulty;
import com.yangy.entity.ScoreDistribution;
import com.yangy.entity.StudentProgress;
import com.yangy.service.ScoreAnalysisService;
import com.yangy.util.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 成绩分析控制器
 */
@Api(tags = "成绩分析管理")
@RestController
@RequestMapping("/sms/admin/score/analysis")
public class ScoreAnalysisController {

    @Autowired
    private ScoreAnalysisService scoreAnalysisService;

    /**
     * 获取成绩分布图表数据
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @param classId 班级ID，为空表示全年级
     * @return 图表数据
     */
    @ApiOperation("获取成绩分布图表数据")
    @GetMapping("/getScoreDistributionChart")
    public Result getScoreDistributionChart(
            @ApiParam(value = "考试ID", required = true) @RequestParam String examId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId,
            @ApiParam(value = "班级ID") @RequestParam(required = false) String classId) {

        Map<String, Object> chartData = scoreAnalysisService.getScoreDistributionChartData(examId, subjectId, classId);

        if (chartData == null) {
            return Result.fail().message("获取成绩分布图表数据失败");
        }

        return Result.ok(chartData).message("获取成绩分布图表数据成功");
    }

    /**
     * 获取考试难度系数
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @return 考试难度系数
     */
    @ApiOperation("获取考试难度系数")
    @GetMapping("/getExamDifficulty")
    public Result getExamDifficulty(
            @ApiParam(value = "考试ID", required = true) @RequestParam String examId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId) {

        ExamDifficulty difficulty = scoreAnalysisService.calculateExamDifficulty(examId, subjectId);

        if (difficulty == null) {
            return Result.fail().message("获取考试难度系数失败");
        }

        return Result.ok(difficulty).message("获取考试难度系数成功");
    }

    /**
     * 分析学生成绩进步情况
     * @param studentId 学生ID
     * @param examIdBefore 前一次考试ID
     * @param examIdAfter 后一次考试ID
     * @param subjectId 学科ID
     * @return 学生成绩进步情况
     */
    @ApiOperation("分析学生成绩进步情况")
    @GetMapping("/analyzeStudentProgress")
    public Result analyzeStudentProgress(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "前一次考试ID", required = true) @RequestParam String examIdBefore,
            @ApiParam(value = "后一次考试ID", required = true) @RequestParam String examIdAfter,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId) {

        StudentProgress progress = scoreAnalysisService.analyzeStudentProgress(studentId, examIdBefore, examIdAfter, subjectId);

        if (progress == null) {
            return Result.fail().message("分析学生成绩进步情况失败");
        }

        return Result.ok(progress).message("分析学生成绩进步情况成功");
    }

    /**
     * 获取班级排名段数据
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @param classId 班级ID
     * @param rankingRange 排名范围，如"1-10"
     * @return 排名段数据
     */
    @ApiOperation("获取班级排名段数据")
    @GetMapping("/getClassRankSegment")
    public Result getClassRankSegment(
            @ApiParam(value = "考试ID", required = true) @RequestParam String examId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId,
            @ApiParam(value = "班级ID", required = true) @RequestParam String classId,
            @ApiParam(value = "排名范围", required = true) @RequestParam String rankingRange) {

        Map<String, Object> segmentData = scoreAnalysisService.getClassRankSegmentData(examId, subjectId, classId, rankingRange);

        if (segmentData == null) {
            return Result.fail().message("获取班级排名段数据失败");
        }

        return Result.ok(segmentData).message("获取班级排名段数据成功");
    }

    /**
     * 检测成绩异常波动
     * @param studentId 学生ID
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @return 是否存在异常波动
     */
    @ApiOperation("检测成绩异常波动")
    @GetMapping("/detectScoreAnomaly")
    public Result detectScoreAnomaly(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "考试ID", required = true) @RequestParam String examId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId) {

        boolean hasAnomaly = scoreAnalysisService.detectScoreAnomaly(studentId, examId, subjectId);

        return Result.ok(hasAnomaly).message(hasAnomaly ? "检测到成绩异常波动" : "未检测到成绩异常波动");
    }

    /**
     * 生成考试质量分析报告
     * @param examId 考试ID
     * @param subjectId 学科ID
     * @return 分析报告数据
     */
    @ApiOperation("生成考试质量分析报告")
    @GetMapping("/generateExamQualityReport")
    public Result generateExamQualityReport(
            @ApiParam(value = "考试ID", required = true) @RequestParam String examId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId) {

        Map<String, Object> reportData = scoreAnalysisService.generateExamQualityReport(examId, subjectId);

        if (reportData == null) {
            return Result.fail().message("生成考试质量分析报告失败");
        }

        return Result.ok(reportData).message("生成考试质量分析报告成功");
    }
}
