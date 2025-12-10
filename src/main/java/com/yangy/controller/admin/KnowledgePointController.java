package com.yangy.controller.admin;

import com.yangy.entity.KnowledgePoint;
import com.yangy.entity.KnowledgeRelation;
import com.yangy.entity.StudentKnowledgeMastery;
import com.yangy.service.KnowledgePointService;
import com.yangy.util.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 知识点管理控制器
 */
@Api(tags = "知识点管理")
@RestController
@RequestMapping("/sms/admin/knowledge")
public class KnowledgePointController {

    @Autowired
    private KnowledgePointService knowledgePointService;

    /**
     * 添加知识点
     * @param knowledgePoint 知识点信息
     * @return 添加结果
     */
    @ApiOperation("添加知识点")
    @PostMapping("/add")
    public Result addKnowledgePoint(@RequestBody KnowledgePoint knowledgePoint) {
        boolean success = knowledgePointService.addKnowledgePoint(knowledgePoint);

        if (success) {
            return Result.ok().message("添加知识点成功");
        } else {
            return Result.fail().message("添加知识点失败");
        }
    }

    /**
     * 更新知识点
     * @param knowledgePoint 知识点信息
     * @return 更新结果
     */
    @ApiOperation("更新知识点")
    @PutMapping("/update")
    public Result updateKnowledgePoint(@RequestBody KnowledgePoint knowledgePoint) {
        boolean success = knowledgePointService.updateKnowledgePoint(knowledgePoint);

        if (success) {
            return Result.ok().message("更新知识点成功");
        } else {
            return Result.fail().message("更新知识点失败");
        }
    }

    /**
     * 删除知识点
     * @param id 知识点ID
     * @return 删除结果
     */
    @ApiOperation("删除知识点")
    @DeleteMapping("/delete/{id}")
    public Result deleteKnowledgePoint(@PathVariable String id) {
        boolean success = knowledgePointService.deleteKnowledgePoint(id);

        if (success) {
            return Result.ok().message("删除知识点成功");
        } else {
            return Result.fail().message("删除知识点失败，可能存在子知识点");
        }
    }

    /**
     * 根据ID获取知识点
     * @param id 知识点ID
     * @return 知识点信息
     */
    @ApiOperation("根据ID获取知识点")
    @GetMapping("/get/{id}")
    public Result getKnowledgePointById(@PathVariable String id) {
        KnowledgePoint knowledgePoint = knowledgePointService.getKnowledgePointById(id);

        if (knowledgePoint != null) {
            return Result.ok(knowledgePoint).message("获取知识点成功");
        } else {
            return Result.fail().message("获取知识点失败，知识点不存在");
        }
    }

    /**
     * 根据学科ID获取知识点列表
     * @param subjectId 学科ID
     * @return 知识点列表
     */
    @ApiOperation("根据学科ID获取知识点列表")
    @GetMapping("/list/{subjectId}")
    public Result getKnowledgePointsBySubjectId(@PathVariable String subjectId) {
        List<KnowledgePoint> knowledgePoints = knowledgePointService.getKnowledgePointsBySubjectId(subjectId);

        return Result.ok(knowledgePoints).message("获取知识点列表成功");
    }

    /**
     * 根据父知识点ID获取子知识点列表
     * @param parentId 父知识点ID
     * @return 子知识点列表
     */
    @ApiOperation("根据父知识点ID获取子知识点列表")
    @GetMapping("/children/{parentId}")
    public Result getKnowledgePointsByParentId(@PathVariable String parentId) {
        List<KnowledgePoint> knowledgePoints = knowledgePointService.getKnowledgePointsByParentId(parentId);

        return Result.ok(knowledgePoints).message("获取子知识点列表成功");
    }

    /**
     * 获取知识点树结构
     * @param subjectId 学科ID
     * @return 知识点树结构
     */
    @ApiOperation("获取知识点树结构")
    @GetMapping("/tree/{subjectId}")
    public Result getKnowledgePointTree(@PathVariable String subjectId) {
        List<Map<String, Object>> tree = knowledgePointService.getKnowledgePointTree(subjectId);

        return Result.ok(tree).message("获取知识点树结构成功");
    }

    /**
     * 添加知识点关联
     * @param relation 知识点关联信息
     * @return 添加结果
     */
    @ApiOperation("添加知识点关联")
    @PostMapping("/relation/add")
    public Result addKnowledgeRelation(@RequestBody KnowledgeRelation relation) {
        boolean success = knowledgePointService.addKnowledgeRelation(relation);

        if (success) {
            return Result.ok().message("添加知识点关联成功");
        } else {
            return Result.fail().message("添加知识点关联失败");
        }
    }

    /**
     * 删除知识点关联
     * @param id 关联ID
     * @return 删除结果
     */
    @ApiOperation("删除知识点关联")
    @DeleteMapping("/relation/delete/{id}")
    public Result deleteKnowledgeRelation(@PathVariable String id) {
        boolean success = knowledgePointService.deleteKnowledgeRelation(id);

        if (success) {
            return Result.ok().message("删除知识点关联成功");
        } else {
            return Result.fail().message("删除知识点关联失败");
        }
    }

    /**
     * 获取知识点关联列表
     * @param knowledgeId 知识点ID
     * @return 关联列表
     */
    @ApiOperation("获取知识点关联列表")
    @GetMapping("/relation/list/{knowledgeId}")
    public Result getKnowledgeRelations(@PathVariable String knowledgeId) {
        List<KnowledgeRelation> relations = knowledgePointService.getKnowledgeRelations(knowledgeId);

        return Result.ok(relations).message("获取知识点关联列表成功");
    }

    /**
     * 获取知识点关联图数据
     * @param subjectId 学科ID
     * @return 关联图数据
     */
    @ApiOperation("获取知识点关联图数据")
    @GetMapping("/relation/graph/{subjectId}")
    public Result getKnowledgeRelationGraph(@PathVariable String subjectId) {
        Map<String, Object> graphData = knowledgePointService.getKnowledgeRelationGraph(subjectId);

        return Result.ok(graphData).message("获取知识点关联图数据成功");
    }

    /**
     * 更新学生知识点掌握度
     * @param studentId 学生ID
     * @param knowledgeId 知识点ID
     * @param isCorrect 是否回答正确
     * @return 更新结果
     */
    @ApiOperation("更新学生知识点掌握度")
    @PostMapping("/mastery/update")
    public Result updateStudentKnowledgeMastery(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "知识点ID", required = true) @RequestParam String knowledgeId,
            @ApiParam(value = "是否回答正确", required = true) @RequestParam boolean isCorrect) {

        boolean success = knowledgePointService.updateStudentKnowledgeMastery(studentId, knowledgeId, isCorrect);

        if (success) {
            return Result.ok().message("更新学生知识点掌握度成功");
        } else {
            return Result.fail().message("更新学生知识点掌握度失败");
        }
    }

    /**
     * 获取学生知识点掌握度
     * @param studentId 学生ID
     * @param knowledgeId 知识点ID
     * @return 掌握度信息
     */
    @ApiOperation("获取学生知识点掌握度")
    @GetMapping("/mastery/get")
    public Result getStudentKnowledgeMastery(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "知识点ID", required = true) @RequestParam String knowledgeId) {

        StudentKnowledgeMastery mastery = knowledgePointService.getStudentKnowledgeMastery(studentId, knowledgeId);

        if (mastery != null) {
            return Result.ok(mastery).message("获取学生知识点掌握度成功");
        } else {
            return Result.ok().message("学生尚未学习该知识点");
        }
    }

    /**
     * 获取学生知识点掌握度列表
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 掌握度列表
     */
    @ApiOperation("获取学生知识点掌握度列表")
    @GetMapping("/mastery/list")
    public Result getStudentKnowledgeMasteryList(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId) {

        List<StudentKnowledgeMastery> masteryList = knowledgePointService.getStudentKnowledgeMasteryList(studentId, subjectId);

        return Result.ok(masteryList).message("获取学生知识点掌握度列表成功");
    }

    /**
     * 获取学生薄弱知识点
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param threshold 阈值，低于该值的视为薄弱知识点
     * @return 薄弱知识点列表
     */
    @ApiOperation("获取学生薄弱知识点")
    @GetMapping("/mastery/weak")
    public Result getStudentWeakKnowledgePoints(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId,
            @ApiParam(value = "阈值", required = true) @RequestParam double threshold) {

        List<Map<String, Object>> weakPoints = knowledgePointService.getStudentWeakKnowledgePoints(studentId, subjectId, threshold);

        return Result.ok(weakPoints).message("获取学生薄弱知识点成功");
    }

    /**
     * 获取知识点掌握度雷达图数据
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 雷达图数据
     */
    @ApiOperation("获取知识点掌握度雷达图数据")
    @GetMapping("/mastery/radar")
    public Result getKnowledgeMasteryRadarData(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId) {

        Map<String, Object> radarData = knowledgePointService.getKnowledgeMasteryRadarData(studentId, subjectId);

        return Result.ok(radarData).message("获取知识点掌握度雷达图数据成功");
    }
}
