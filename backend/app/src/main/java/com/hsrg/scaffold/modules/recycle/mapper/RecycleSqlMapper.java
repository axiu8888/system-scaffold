package com.hsrg.scaffold.modules.recycle.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * Raw SQL for recycle restore/purge. Table names are allow-listed in RecycleServiceImpl.
 * physicalDelete uses @Update wrapper so logic-delete interceptor does not rewrite DELETE.
 */
@Mapper
public interface RecycleSqlMapper {

    @Update("UPDATE ${table} SET del_flag = 0 WHERE id = #{id}")
    int restoreLogic(@Param("table") String table, @Param("id") String id);

    @Update("DELETE FROM ${table} WHERE id = #{id}")
    int physicalDelete(@Param("table") String table, @Param("id") String id);
}
