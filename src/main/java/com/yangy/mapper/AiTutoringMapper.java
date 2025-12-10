package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.AiTutoring;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * AI辅导会话Mapper接口
 */
@Mapper
public interface AiTutoringMapper extends BaseMapper<AiTutoring> {
    
    /**
     * 获取学生的辅导会话列表
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 辅导会话列表
     */
    @Select("SELECT * FROM tb_ai_tutoring WHERE student_id = #{studentId} ORDER BY last_message_time DESC LIMIT #{limit}")
    List<AiTutoring> findByStudentId(@Param("studentId") String studentId, @Param("limit") int limit);
    
    /**
     * 获取学生的活跃辅导会话
     * @param studentId 学生ID
     * @return 活跃辅导会话列表
     */
    @Select("SELECT * FROM tb_ai_tutoring WHERE student_id = #{studentId} AND status = 'active' ORDER BY last_message_time DESC")
    List<AiTutoring> findActiveByStudentId(@Param("studentId") String studentId);
    
    /**
     * 获取学生的已完成辅导会话
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 已完成辅导会话列表
     */
    @Select("SELECT * FROM tb_ai_tutoring WHERE student_id = #{studentId} AND status = 'completed' ORDER BY last_message_time DESC LIMIT #{limit}")
    List<AiTutoring> findCompletedByStudentId(@Param("studentId") String studentId, @Param("limit") int limit);
    
    /**
     * 获取学生的特定类型辅导会话
     * @param studentId 学生ID
     * @param type 会话类型
     * @param limit 限制数量
     * @return 特定类型辅导会话列表
     */
    @Select("SELECT * FROM tb_ai_tutoring WHERE student_id = #{studentId} AND type = #{type} ORDER BY last_message_time DESC LIMIT #{limit}")
    List<AiTutoring> findByStudentIdAndType(@Param("studentId") String studentId, @Param("type") String type, @Param("limit") int limit);
    
    /**
     * 获取学生的特定学科辅导会话
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 特定学科辅导会话列表
     */
    @Select("SELECT * FROM tb_ai_tutoring WHERE student_id = #{studentId} AND subject_id = #{subjectId} ORDER BY last_message_time DESC LIMIT #{limit}")
    List<AiTutoring> findByStudentIdAndSubject(@Param("studentId") String studentId, @Param("subjectId") String subjectId, @Param("limit") int limit);
    
    /**
     * 更新会话状态
     * @param id 会话ID
     * @param status 状态
     * @return 更新结果
     */
    @Update("UPDATE tb_ai_tutoring SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") String id, @Param("status") String status);
    
    /**
     * 更新会话消息数量
     * @param id 会话ID
     * @param count 消息数量
     * @return 更新结果
     */
    @Update("UPDATE tb_ai_tutoring SET message_count = #{count}, last_message_time = NOW(), update_time = NOW() WHERE id = #{id}")
    int updateMessageCount(@Param("id") String id, @Param("count") int count);
    
    /**
     * 获取学生辅导会话统计数据
     * @param studentId 学生ID
     * @return 统计数据
     */
    @Select("SELECT " +
            "COUNT(*) as totalSessions, " +
            "SUM(CASE WHEN status = 'active' THEN 1 ELSE 0 END) as activeSessions, " +
            "SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completedSessions, " +
            "SUM(message_count) as totalMessages " +
            "FROM tb_ai_tutoring WHERE student_id = #{studentId}")
    Map<String, Object> getStudentTutoringStatistics(@Param("studentId") String studentId);
}
