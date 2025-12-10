package com.yangy.controller.admin;

import com.yangy.entity.AiTutoring;
import com.yangy.entity.AiTutoringMessage;
import com.yangy.service.AiTutoringService;
import com.yangy.util.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI辅导控制器
 */
@Api(tags = "AI辅导管理")
@RestController
@RequestMapping("/sms/admin/ai/tutoring")
public class AiTutoringController {

    @Autowired
    private AiTutoringService aiTutoringService;

    /**
     * 创建辅导会话
     * @param aiTutoring 辅导会话
     * @return 创建结果
     */
    @ApiOperation("创建辅导会话")
    @PostMapping("/create")
    public Result createTutoring(@RequestBody AiTutoring aiTutoring) {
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
        AiTutoring tutoring = aiTutoringService.getTutoringById(id);

        if (tutoring != null) {
            return Result.ok(tutoring).message("获取辅导会话成功");
        } else {
            return Result.fail().message("获取辅导会话失败");
        }
    }

    /**
     * 获取学生的辅导会话列表
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 辅导会话列表
     */
    @ApiOperation("获取学生的辅导会话列表")
    @GetMapping("/student/{studentId}")
    public Result getStudentTutorings(
            @PathVariable String studentId,
            @ApiParam(value = "限制数量", defaultValue = "10") @RequestParam(defaultValue = "10") int limit) {

        List<AiTutoring> tutorings = aiTutoringService.getStudentTutorings(studentId, limit);

        return Result.ok(tutorings).message("获取学生的辅导会话列表成功");
    }

    /**
     * 获取学生的活跃辅导会话
     * @param studentId 学生ID
     * @return 活跃辅导会话列表
     */
    @ApiOperation("获取学生的活跃辅导会话")
    @GetMapping("/student/{studentId}/active")
    public Result getStudentActiveTutorings(@PathVariable String studentId) {
        List<AiTutoring> tutorings = aiTutoringService.getStudentActiveTutorings(studentId);

        return Result.ok(tutorings).message("获取学生的活跃辅导会话成功");
    }

    /**
     * 获取学生的已完成辅导会话
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 已完成辅导会话列表
     */
    @ApiOperation("获取学生的已完成辅导会话")
    @GetMapping("/student/{studentId}/completed")
    public Result getStudentCompletedTutorings(
            @PathVariable String studentId,
            @ApiParam(value = "限制数量", defaultValue = "10") @RequestParam(defaultValue = "10") int limit) {

        List<AiTutoring> tutorings = aiTutoringService.getStudentCompletedTutorings(studentId, limit);

        return Result.ok(tutorings).message("获取学生的已完成辅导会话成功");
    }

    /**
     * 更新辅导会话
     * @param aiTutoring 辅导会话
     * @return 更新结果
     */
    @ApiOperation("更新辅导会话")
    @PutMapping("/update")
    public Result updateTutoring(@RequestBody AiTutoring aiTutoring) {
        boolean success = aiTutoringService.updateTutoring(aiTutoring);

        if (success) {
            return Result.ok().message("更新辅导会话成功");
        } else {
            return Result.fail().message("更新辅导会话失败");
        }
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
        List<AiTutoringMessage> messages = aiTutoringService.getMessagesByTutoringId(tutoringId);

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
     * 添加消息
     * @param message 消息
     * @return 添加结果
     */
    @ApiOperation("添加消息")
    @PostMapping("/message/add")
    public Result addMessage(@RequestBody AiTutoringMessage message) {
        AiTutoringMessage addedMessage = aiTutoringService.addMessage(message);

        if (addedMessage != null) {
            return Result.ok(addedMessage).message("添加消息成功");
        } else {
            return Result.fail().message("添加消息失败");
        }
    }

    /**
     * 标记消息为已读
     * @param tutoringId 会话ID
     * @param role 角色
     * @return 标记结果
     */
    @ApiOperation("标记消息为已读")
    @PutMapping("/{tutoringId}/read")
    public Result markMessagesAsRead(
            @PathVariable String tutoringId,
            @ApiParam(value = "角色", required = true) @RequestParam String role) {

        boolean success = aiTutoringService.markMessagesAsRead(tutoringId, role);

        if (success) {
            return Result.ok().message("标记消息为已读成功");
        } else {
            return Result.fail().message("标记消息为已读失败");
        }
    }

    /**
     * 获取学生辅导会话统计数据
     * @param studentId 学生ID
     * @return 统计数据
     */
    @ApiOperation("获取学生辅导会话统计数据")
    @GetMapping("/student/{studentId}/statistics")
    public Result getStudentTutoringStatistics(@PathVariable String studentId) {
        Map<String, Object> statistics = aiTutoringService.getStudentTutoringStatistics(studentId);

        return Result.ok(statistics).message("获取学生辅导会话统计数据成功");
    }

    /**
     * 生成辅导会话摘要
     * @param tutoringId 会话ID
     * @return 生成结果
     */
    @ApiOperation("生成辅导会话摘要")
    @PostMapping("/{tutoringId}/summary")
    public Result generateTutoringSummary(@PathVariable String tutoringId) {
        boolean success = aiTutoringService.generateTutoringSummary(tutoringId);

        if (success) {
            return Result.ok().message("生成辅导会话摘要成功");
        } else {
            return Result.fail().message("生成辅导会话摘要失败");
        }
    }
}
