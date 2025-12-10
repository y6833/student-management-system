package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.StudentResourceFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 学生资源收藏Mapper接口
 */
@Mapper
public interface StudentResourceFavoriteMapper extends BaseMapper<StudentResourceFavorite> {

    /**
     * 根据学生ID获取收藏
     * @param studentId 学生ID
     * @return 收藏列表
     */
    @Select("SELECT * FROM tb_student_resource_favorites WHERE student_id = #{studentId} ORDER BY create_time DESC")
    List<StudentResourceFavorite> findByStudentId(@Param("studentId") String studentId);

    /**
     * 根据学生ID和分组获取收藏
     * @param studentId 学生ID
     * @param groupName 分组名称
     * @return 收藏列表
     */
    @Select("SELECT * FROM tb_student_resource_favorites WHERE student_id = #{studentId} AND group_name = #{groupName} ORDER BY create_time DESC")
    List<StudentResourceFavorite> findByStudentIdAndGroup(@Param("studentId") String studentId, @Param("groupName") String groupName);

    /**
     * 根据学生ID和资源ID获取收藏
     * @param studentId 学生ID
     * @param resourceId 资源ID
     * @return 收藏
     */
    @Select("SELECT * FROM tb_student_resource_favorites WHERE student_id = #{studentId} AND resource_id = #{resourceId}")
    StudentResourceFavorite findByStudentIdAndResourceId(@Param("studentId") String studentId, @Param("resourceId") String resourceId);

    /**
     * 获取学生收藏的资源列表（包含资源详情）
     * @param studentId 学生ID
     * @param groupName 分组名称，可为空
     * @return 收藏的资源列表
     */
    @Select("<script>" +
            "SELECT r.*, f.favorite_time, f.group_name, f.remark " +
            "FROM tb_student_resource_favorites f " +
            "JOIN tb_learning_resources r ON f.resource_id = r.id " +
            "WHERE f.student_id = #{studentId} " +
            "<if test='groupName != null and groupName != \"\"'>" +
            "AND f.group_name = #{groupName} " +
            "</if>" +
            "ORDER BY f.favorite_time DESC" +
            "</script>")
    List<Map<String, Object>> findStudentFavoriteResources(@Param("studentId") String studentId, @Param("groupName") String groupName);
}
