package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * AI辅导消息实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_ai_tutoring_message")
public class AiTutoringMessage {
    /**
     * 消息ID
     */
    private String id;
    
    /**
     * 会话ID
     */
    private String tutoringId;
    
    /**
     * 发送者角色：user(用户)、assistant(AI助手)
     */
    private String role;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 消息类型：text(文本)、image(图片)、file(文件)
     */
    private String type;
    
    /**
     * 文件URL，当消息类型为image或file时有效
     */
    private String fileUrl;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 是否包含代码
     */
    private Boolean hasCode;
    
    /**
     * 是否包含公式
     */
    private Boolean hasFormula;
    
    /**
     * 是否已读
     */
    private Boolean isRead;
    
    /**
     * 消息序号，用于排序
     */
    private Integer sequence;
}
