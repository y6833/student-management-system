package com.yangy.controller.student;

import com.yangy.entity.AiTutoring;
import com.yangy.entity.AiTutoringMessage;
import com.yangy.service.AiTutoringService;
import com.yangy.util.AuthContextHolder;
import com.yangy.util.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 学生AI辅导控制器
 */
@Api(tags = "学生AI辅导")
@RestController
@RequestMapping("/sms/student/ai/tutoring")
public class StudentAiTutoringController {

    @Autowired
    private AiTutoringService aiTutoringService;

    @Autowired
    private HttpServletRequest request;

    /**
     * 创建辅导会话
     * @param aiTutoring 辅导会话
     * @return 创建结果
     */
    @ApiOperation("创建辅导会话")
    @PostMapping("/create")
    public Result createTutoring(@RequestBody AiTutoring aiTutoring) {
        // 从请求头中获取学生ID
        String studentId = AuthContextHolder.getUserIdToken(request);
        aiTutoring.setStudentId(studentId);

        AiTutoring tutoring = aiTutoringService.createTutoring(aiTutoring);

        if (tutoring != null) {
            return Result.ok(tutoring).message("创建辅导会话成功");
        } else {
            return Result.fail().message("创建辅导会话失败");
        }
    }

    /**
     * 获取辅导会话
     * @param id 会话ID
     * @return 辅导会话
     */
    @ApiOperation("获取辅导会话")
    @GetMapping("/{id}")
    public Result getTutoring(@PathVariable String id) {
        // 从请求头中获取学生ID
        String studentId = AuthContextHolder.getUserIdToken(request);

        AiTutoring tutoring = aiTutoringService.getTutoringById(id);

        if (tutoring != null && tutoring.getStudentId().equals(studentId)) {
            return Result.ok(tutoring).message("获取辅导会话成功");
        } else {
            return Result.fail().message("获取辅导会话失败");
        }
    }

    /**
     * 获取我的辅导会话列表
     * @param limit 限制数量
     * @return 辅导会话列表
     */
    @ApiOperation("获取我的辅导会话列表")
    @GetMapping("/my")
    public Result getMyTutorings(
            @ApiParam(value = "限制数量", defaultValue = "10") @RequestParam(defaultValue = "10") int limit) {

        // 从请求头中获取学生ID
        String studentId = AuthContextHolder.getUserIdToken(request);

        List<AiTutoring> tutorings = aiTutoringService.getStudentTutorings(studentId, limit);

        return Result.ok(tutorings).message("获取我的辅导会话列表成功");
    }

    /**
     * 获取我的活跃辅导会话
     * @return 活跃辅导会话列表
     */
    @ApiOperation("获取我的活跃辅导会话")
    @GetMapping("/my/active")
    public Result getMyActiveTutorings() {
        // 从请求头中获取学生ID
        String studentId = AuthContextHolder.getUserIdToken(request);

        List<AiTutoring> tutorings = aiTutoringService.getStudentActiveTutorings(studentId);

        return Result.ok(tutorings).message("获取我的活跃辅导会话成功");
    }

    /**
     * 获取我的已完成辅导会话
     * @param limit 限制数量
     * @return 已完成辅导会话列表
     */
    @ApiOperation("获取我的已完成辅导会话")
    @GetMapping("/my/completed")
    public Result getMyCompletedTutorings(
            @ApiParam(value = "限制数量", defaultValue = "10") @RequestParam(defaultValue = "10") int limit) {

        // 从请求头中获取学生ID
        String studentId = AuthContextHolder.getUserIdToken(request);

        List<AiTutoring> tutorings = aiTutoringService.getStudentCompletedTutorings(studentId, limit);

        return Result.ok(tutorings).message("获取我的已完成辅导会话成功");
    }

    /**
     * 获取我的特定类型辅导会话
     * @param type 会话类型
     * @param limit 限制数量
     * @return 特定类型辅导会话列表
     */
    @ApiOperation("获取我的特定类型辅导会话")
    @GetMapping("/my/type/{type}")
    public Result getMyTutoringsByType(
            @PathVariable String type,
            @ApiParam(value = "限制数量", defaultValue = "10") @RequestParam(defaultValue = "10") int limit) {

        // 从请求头中获取学生ID
        String studentId = AuthContextHolder.getUserIdToken(request);

        List<AiTutoring> tutorings = aiTutoringService.getStudentTutoringsByType(studentId, type, limit);

        return Result.ok(tutorings).message("获取我的特定类型辅导会话成功");
    }

    /**
     * 获取我的特定学科辅导会话
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 特定学科辅导会话列表
     */
    @ApiOperation("获取我的特定学科辅导会话")
    @GetMapping("/my/subject/{subjectId}")
    public Result getMyTutoringsBySubject(
            @PathVariable String subjectId,
            @ApiParam(value = "限制数量", defaultValue = "10") @RequestParam(defaultValue = "10") int limit) {

        // 从请求头中获取学生ID
        String studentId = AuthContextHolder.getUserIdToken(request);

        List<AiTutoring> tutorings = aiTutoringService.getStudentTutoringsBySubject(studentId, subjectId, limit);

        return Result.ok(tutorings).message("获取我的特定学科辅导会话成功");
    }

    /**
     * 更新辅导会话状态
     * @param id 会话ID
     * @param status 状态
     * @return 更新结果
     */
    @ApiOperation("更新辅导会话状态")
    @PutMapping("/{id}/status")
    public Result updateTutoringStatus(
            @PathVariable String id,
            @ApiParam(value = "状态", required = true) @RequestParam String status) {

        // 从请求头中获取学生ID
        String studentId = AuthContextHolder.getUserIdToken(request);

        // 验证会话所有权
        AiTutoring tutoring = aiTutoringService.getTutoringById(id);
        if (tutoring == null || !tutoring.getStudentId().equals(studentId)) {
            return Result.fail().message("无权操作此辅导会话");
        }

        boolean success = aiTutoringService.updateTutoringStatus(id, status);

        if (success) {
            return Result.ok().message("更新辅导会话状态成功");
        } else {
            return Result.fail().message("更新辅导会话状态失败");
        }
    }

    /**
     * 删除辅导会话
     * @param id 会话ID
     * @return 删除结果
     */
    @ApiOperation("删除辅导会话")
    @DeleteMapping("/{id}")
    public Result deleteTutoring(@PathVariable String id) {
        // 从请求头中获取学生ID
        String studentId = AuthContextHolder.getUserIdToken(request);

        // 验证会话所有权
        AiTutoring tutoring = aiTutoringService.getTutoringById(id);
        if (tutoring == null || !tutoring.getStudentId().equals(studentId)) {
            return Result.fail().message("无权操作此辅导会话");
        }

        boolean success = aiTutoringService.deleteTutoring(id);

        if (success) {
            return Result.ok().message("删除辅导会话成功");
        } else {
            return Result.fail().message("删除辅导会话失败");
        }
    }

    /**
     * 获取会话的消息列表
     * @param tutoringId 会话ID
     * @return 消息列表
     */
    @ApiOperation("获取会话的消息列表")
    @GetMapping("/{tutoringId}/messages")
    public Result getMessages(@PathVariable String tutoringId) {
        // 从请求头中获取学生ID
        String studentId = AuthContextHolder.getUserIdToken(request);

        // 验证会话所有权
        AiTutoring tutoring = aiTutoringService.getTutoringById(tutoringId);
        if (tutoring == null || !tutoring.getStudentId().equals(studentId)) {
            return Result.fail().message("无权查看此辅导会话");
        }

        List<AiTutoringMessage> messages = aiTutoringService.getMessagesByTutoringId(tutoringId);

        // 标记消息为已读
        aiTutoringService.markMessagesAsRead(tutoringId, "assistant");

        return Result.ok(messages).message("获取会话的消息列表成功");
    }

    /**
     * 发送消息
     * @param tutoringId 会话ID
     * @param message 消息
     * @return 发送结果
     */
    @ApiOperation("发送消息")
    @PostMapping("/{tutoringId}/send")
    public Result sendMessage(
            @PathVariable String tutoringId,
            @ApiParam(value = "消息内容", required = true) @RequestBody Map<String, String> message) {

        // 从请求头中获取学生ID
        String studentId = AuthContextHolder.getUserIdToken(request);

        // 验证会话所有权
        AiTutoring tutoring = aiTutoringService.getTutoringById(tutoringId);
        if (tutoring == null || !tutoring.getStudentId().equals(studentId)) {
            return Result.fail().message("无权操作此辅导会话");
        }

        String content = message.get("content");
        if (content == null || content.trim().isEmpty()) {
            return Result.fail().message("消息内容不能为空");
        }

        AiTutoringMessage response = aiTutoringService.sendAiTutoringMessage(tutoringId, content);

        if (response != null) {
            return Result.ok(response).message("发送消息成功");
        } else {
            return Result.fail().message("发送消息失败");
        }
    }

    /**
     * 获取我的辅导会话统计数据
     * @return 统计数据
     */
    @ApiOperation("获取我的辅导会话统计数据")
    @GetMapping("/my/statistics")
    public Result getMyTutoringStatistics() {
        // 从请求头中获取学生ID
        String studentId = AuthContextHolder.getUserIdToken(request);

        Map<String, Object> statistics = aiTutoringService.getStudentTutoringStatistics(studentId);

        return Result.ok(statistics).message("获取我的辅导会话统计数据成功");
    }
}
