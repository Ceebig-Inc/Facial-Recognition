package org.jeecg.modules.fam.pergrp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jeecg.modules.fam.pergrp.entity.FamPermissionGrp;

import java.util.List;

/**
 * @Description: fam_permission_grp
 * @Author: On1on
 * @Date: 2024-09-18
 * @Version: V1.0
 */
public interface FamPermissionGrpMapper extends BaseMapper<FamPermissionGrp> {

    @Select("SELECT MAX(timezone_id) FROM fam_permission_grp")
    Integer selectTimezoneId();

    List<FamPermissionGrp> selectByIds(@Param("ids") List<String> ids);

}
