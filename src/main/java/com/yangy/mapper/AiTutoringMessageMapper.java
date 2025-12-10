package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.AiTutoringMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * AI辅导消息Mapper接口
 */
@Mapper
public interface AiTutoringMessageMapper extends BaseMapper<AiTutoringMessage> {
    
    /**
     * 获取会话的消息列表
     * @param tutoringId 会话ID
     * @return 消息列表
     */
    @Select("SELECT * FROM tb_ai_tutoring_message WHERE tutoring_id = #{tutoringId} ORDER BY sequence ASC")
    List<AiTutoringMessage> findByTutoringId(@Param("tutoringId") String tutoringId);
    
    /**
     * 获取会话的最后一条消息
     * @param tutoringId 会话ID
     * @return 最后一条消息
     */
    @Select("SELECT * FROM tb_ai_tutoring_message WHERE tutoring_id = #{tutoringId} ORDER BY sequence DESC LIMIT 1")
    AiTutoringMessage findLastMessageByTutoringId(@Param("tutoringId") String tutoringId);
    
    /**
     * 获取会话的消息数量
     * @param tutoringId 会话ID
     * @return 消息数量
     */
    @Select("SELECT COUNT(*) FROM tb_ai_tutoring_message WHERE tutoring_id = #{tutoringId}")
    int countByTutoringId(@Param("tutoringId") String tutoringId);
    
    /**
     * 获取会话的未读消息数量
     * @param tutoringId 会话ID
     * @param role 角色
     * @return 未读消息数量
     */
    @Select("SELECT COUNT(*) FROM tb_ai_tutoring_message WHERE tutoring_id = #{tutoringId} AND role = #{role} AND is_read = 0")
    int countUnreadByTutoringIdAndRole(@Param("tutoringId") String tutoringId, @Param("role") String role);
    
    /**
     * 标记消息为已读
     * @param tutoringId 会话ID
     * @param role 角色
     * @return 更新结果
     */
    @Update("UPDATE tb_ai_tutoring_message SET is_read = 1 WHERE tutoring_id = #{tutoringId} AND role = #{role}")
    int markAsRead(@Param("tutoringId") String tutoringId, @Param("role") String role);
    
    /**
     * 获取会话的最大序号
     * @param tutoringId 会话ID
     * @return 最大序号
     */
    @Select("SELECT MAX(sequence) FROM tb_ai_tutoring_message WHERE tutoring_id = #{tutoringId}")
    Integer getMaxSequence(@Param("tutoringId") String tutoringId);
}
