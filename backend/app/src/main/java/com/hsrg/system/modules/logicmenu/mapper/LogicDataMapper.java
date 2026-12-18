package com.hsrg.system.modules.logicmenu.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 逻辑菜单通用数据 Mapper。
 *
 * <p>表名/列名运行时确定，不对应固定实体：标识符由 service 层正则白名单校验后内联，
 * 值通过预编译参数（#{p0},#{p1}...）绑定，杜绝 SQL 注入与转义边界问题。</p>
 */
@Mapper
public interface LogicDataMapper {

    /** 查询：SQL 含 #{p0},#{p1} 占位符，params 提供具名绑定值 */
    @Select("${sql}")
    List<Map<String, Object>> selectRows(@Param("sql") String sql, @Param("params") Map<String, Object> params);

    /** 统计总数 */
    @Select("${sql}")
    long selectCount(@Param("sql") String sql, @Param("params") Map<String, Object> params);

    /** 执行 INSERT / UPDATE / DELETE */
    @Update("${sql}")
    int execute(@Param("sql") String sql, @Param("params") Map<String, Object> params);
}
