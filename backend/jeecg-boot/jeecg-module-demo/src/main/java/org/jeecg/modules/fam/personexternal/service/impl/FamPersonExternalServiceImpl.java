package org.jeecg.modules.fam.personexternal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.api.CommonAPI;
import org.jeecg.modules.fam.pergrp.entity.FamPermissionGrp;
import org.jeecg.modules.fam.pergrp.entity.FamPrUser;
import org.jeecg.modules.fam.pergrp.mapper.FamPermissionGrpMapper;
import org.jeecg.modules.fam.pergrp.mapper.FamPrUserMapper;
import org.jeecg.modules.fam.personexternal.entity.FamPersonExternal;
import org.jeecg.modules.fam.personexternal.mapper.FamPersonExternalMapper;
import org.jeecg.modules.fam.personexternal.service.IFamPersonExternalService;
import org.jeecg.modules.utils.MoredianRequestUtils;
import org.jeecg.modules.utils.ZKTecoUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: fam_person_external
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Service
public class FamPersonExternalServiceImpl extends ServiceImpl<FamPersonExternalMapper, FamPersonExternal> implements IFamPersonExternalService {

    @Autowired
    private FamPersonExternalMapper famPersonExternalMapper;
    @Value(value = "${jeecg.path.upload}")
    private String uploadpath;
    @Autowired
    private ZKTecoUtils zkTecoUtils;
    @Resource
    private FamPrUserMapper prUserMapper;
    @Autowired
    private CommonAPI commonApi;
    @Autowired
    private FamPermissionGrpMapper prGrpMapper;

    private final String PERSON_TYPE_EXTERNAL = "Y";

    /**
     * 生成ZKTeco用户信息
     */
    @NotNull
    private static Map<String, String> updateZKTecoUserMap(FamPersonExternal famPersonExternal) {
        Map<String, String> userMap = new HashMap<>();
        //卡号
        userMap.put("CardNo", "");
        userMap.put("Pin", famPersonExternal.getWorkNo());
        userMap.put("Password", "1234");
        // 1:EMPLOYEE 2:VISITOR
        userMap.put("Group", "2");
        userMap.put("StartTime", "0");
        userMap.put("EndTime", "0");
        userMap.put("Name", famPersonExternal.getName());
        //Privilege：用户权限值，值意义如下
        //0普通用户
        //2登记员
        //6管理员
        //10用户自定义
        //14超级管理员
        userMap.put("Privilege", "0");
        return userMap;
    }

    /**
     * 生成DeleteZKTeco用户信息
     */
    @NotNull
    private static Map<String, String> deleteZKTecoUserMap(String workNo) {
        Map<String, String> userMap = new HashMap<>();
        userMap.put("Pin", workNo);
        return userMap;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int savePerson(FamPersonExternal famPersonExternal) {
        int result = famPersonExternalMapper.insert(famPersonExternal);
        String filePath = uploadpath + "/" + famPersonExternal.getFaceUri();
        File file = new File(filePath);
        if (file.length() > 10 * 1024 * 1024) {
            throw new RuntimeException("File size exceeds 10MB limit.");
        }
        String personId = MoredianRequestUtils.createPerson("3", famPersonExternal.getId(),
                famPersonExternal.getName(), file);
        if (personId != null) {
            famPersonExternal.setMoredianId(personId);
        }
        famPersonExternal.setSysOrgCode(commonApi.getOrgCodeByDepartId(famPersonExternal.getDepartment()));
        famPersonExternalMapper.updateById(famPersonExternal);

        Set<String> newIds = Arrays.stream(famPersonExternal.getPermissions().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());

        Map<String, String> prId2MoredianId = prGrpMapper
                .selectList(new LambdaQueryWrapper<FamPermissionGrp>()
                        .select(FamPermissionGrp::getId, FamPermissionGrp::getMoredianId)
                        .in(FamPermissionGrp::getId, newIds))
                .stream()
                .collect(Collectors.toMap(FamPermissionGrp::getId,
                        FamPermissionGrp::getMoredianId));

        newIds.forEach(id -> {
            prUserMapper.insert(new FamPrUser().setPrId(id).setUserId(famPersonExternal.getId()).setIsExternal(PERSON_TYPE_EXTERNAL));
            MoredianRequestUtils.updateByGroupIdAndTpId(3, famPersonExternal.getId(), prId2MoredianId.get(id));
        });

        zkTecoUtils.generateCommand("DATA", "UPDATE", "user", updateZKTecoUserMap(famPersonExternal), "All");
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updatePersonById(FamPersonExternal famPersonExternal) {
        FamPersonExternal oldPerson = this.getById(famPersonExternal.getId());
        famPersonExternal.setSysOrgCode(commonApi.getOrgCodeByDepartId(famPersonExternal.getDepartment()));

        int updateResult = famPersonExternalMapper.updateById(famPersonExternal);

        if (oldPerson != null && (!oldPerson.getName().equals(famPersonExternal.getName()) ||
                !oldPerson.getFaceUri().equals(famPersonExternal.getFaceUri()))) {
            String filePath = uploadpath + "/" + famPersonExternal.getFaceUri();
            File file = new File(filePath);
            MoredianRequestUtils.updatePerson("3", famPersonExternal.getId(), famPersonExternal.getName(), file);
        }

        // 1. 新权限ID集合（前端传来的）
        Set<String> newPrIds = Arrays.stream(famPersonExternal.getPermissions().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());

        List<String> oldPrIds = prUserMapper.selectObjs(
                        new LambdaQueryWrapper<FamPrUser>()
                                .select(FamPrUser::getPrId)
                                .eq(FamPrUser::getUserId, famPersonExternal.getId())
                                .eq(FamPrUser::getIsExternal, PERSON_TYPE_EXTERNAL))
                .stream()
                .map(String::valueOf)
                .collect(Collectors.toList());

        // 3. 计算新增 / 删除的 prId
        Set<String> toAddPrIds = new HashSet<>(newPrIds);
        oldPrIds.forEach(toAddPrIds::remove);

        Set<String> toDeletePrIds = new HashSet<>(oldPrIds);
        toDeletePrIds.removeAll(newPrIds);

        // 4. 需要拿 moredianId 的全部 prId
        Set<String> allNeedPrIds = new HashSet<>();
        allNeedPrIds.addAll(toAddPrIds);
        allNeedPrIds.addAll(toDeletePrIds);

        if (!allNeedPrIds.isEmpty()) {
            Map<String, String> prId2MoredianId = prGrpMapper
                    .selectList(new LambdaQueryWrapper<FamPermissionGrp>()
                            .select(FamPermissionGrp::getId, FamPermissionGrp::getMoredianId)
                            .in(FamPermissionGrp::getId, allNeedPrIds))
                    .stream()
                    .collect(Collectors.toMap(FamPermissionGrp::getId,
                            FamPermissionGrp::getMoredianId));

            // 6. 新增
            toAddPrIds.forEach(prId -> {
                prUserMapper.insert(new FamPrUser()
                        .setPrId(prId)
                        .setUserId(famPersonExternal.getId())
                        .setIsExternal(PERSON_TYPE_EXTERNAL));

                MoredianRequestUtils.updateByGroupIdAndTpId(3, famPersonExternal.getId(),
                        prId2MoredianId.get(prId));
            });

            // 7. 删除
            toDeletePrIds.forEach(prId -> {
                prUserMapper.delete(new LambdaQueryWrapper<FamPrUser>()
                        .eq(FamPrUser::getUserId, famPersonExternal.getId())
                        .eq(FamPrUser::getPrId, prId)
                        .eq(FamPrUser::getIsExternal, PERSON_TYPE_EXTERNAL));

                MoredianRequestUtils.removeByGroupIdAndTpId(3, famPersonExternal.getId(),
                        prId2MoredianId.get(prId));
            });
        }

        zkTecoUtils.generateCommand("DATA", "UPDATE", "user", updateZKTecoUserMap(famPersonExternal), "All");
        return updateResult;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int removePersonById(String id) {
        FamPersonExternal famPersonExternal = famPersonExternalMapper.selectById(id);
        if (famPersonExternal == null) {
            return 1;
        }

        MoredianRequestUtils.deletePerson("3", id);
        zkTecoUtils.generateCommand("DATA", "DELETE", "user", deleteZKTecoUserMap(famPersonExternal.getWorkNo()),
                "All");
        zkTecoUtils.generateCommand("DATA", "DELETE", "userauthorize",
                deleteZKTecoUserMap(famPersonExternal.getWorkNo()), "All");

        prUserMapper.delete(new QueryWrapper<FamPrUser>().eq("user_id", id));
        return famPersonExternalMapper.deleteById(id);
    }
}
