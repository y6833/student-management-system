package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 学生资源收藏实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_student_resource_favorites")
public class StudentResourceFavorite {
    
    /**
     * 收藏ID
     */
    private String id;
    
    /**
     * 学生ID
     */
    private String studentId;
    
    /**
     * 资源ID
     */
    private String resourceId;
    
    /**
     * 收藏时间
     */
    private Date favoriteTime;
    
    /**
     * 收藏备注
     */
    private String remark;
    
    /**
     * 收藏分组
     */
    private String groupName;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
