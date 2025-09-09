package org.jeecg.modules.fam.pergrp.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.fam.pergrp.entity.FamPermissionGrp;
import org.jeecg.modules.fam.pergrp.vo.FamPermissionGrpVO;

import java.util.List;

/**
 * @Description: fam_permission_grp
 * @Author: On1on
 * @Date: 2024-09-18
 * @Version: V1.0
 */
public interface IFamPermissionGrpService extends IService<FamPermissionGrp> {

    IPage<FamPermissionGrpVO> page2All(Page<FamPermissionGrp> page, QueryWrapper<FamPermissionGrp> queryWrapper);

    void save2All(FamPermissionGrpVO famPermissionGrp);

    void updateById2All(FamPermissionGrpVO famPermissionGrp);

    void removeById2All(String id);

    void removeByIds2All(List<String> list);

    Integer generateTimezoneId();
}
