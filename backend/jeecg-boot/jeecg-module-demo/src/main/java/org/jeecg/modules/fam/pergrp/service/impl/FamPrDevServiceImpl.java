package org.jeecg.modules.fam.pergrp.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.fam.devcfg.entity.FamDevCfgMse675c;
import org.jeecg.modules.fam.devcfg.mapper.FamDevCfgMse675cMapper;
import org.jeecg.modules.fam.pergrp.entity.FamPermissionGrp;
import org.jeecg.modules.fam.pergrp.entity.FamPrDev;
import org.jeecg.modules.fam.pergrp.entity.FamPrUser;
import org.jeecg.modules.fam.pergrp.entity.MordianPermissionGrp;
import org.jeecg.modules.fam.pergrp.mapper.FamPermissionGrpMapper;
import org.jeecg.modules.fam.pergrp.mapper.FamPrDevMapper;
import org.jeecg.modules.fam.pergrp.mapper.FamPrUserMapper;
import org.jeecg.modules.fam.pergrp.service.IFamPrDevService;
import org.jeecg.modules.fam.personexternal.entity.FamPersonExternal;
import org.jeecg.modules.fam.personexternal.mapper.FamPersonExternalMapper;
import org.jeecg.modules.fam.zkteco.service.IFamZKTecoService;
import org.jeecg.modules.utils.MoredianRequestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: fam_pr_dev
 * @Author: On1on
 * @Date: 2024-09-18
 * @Version: V1.0
 */
@Service
public class FamPrDevServiceImpl extends ServiceImpl<FamPrDevMapper, FamPrDev> implements IFamPrDevService {

    private final String IDS_DELIMITER = ",";
    private final String PERSON_TYPE_INTERNAL = "N";
    private final String PERSON_TYPE_EXTERNAL = "Y";

    @Resource
    private FamPrDevMapper devMapper;
    @Resource
    private FamPermissionGrpMapper prGrpMapper;
    @Resource
    private FamDevCfgMse675cMapper devCfgMse675cMapper;
    @Resource
    private FamPrUserMapper famPrUserMapper;
    @Autowired
    private IFamZKTecoService famZKTecoService;
    @Resource
    private FamPersonExternalMapper personExternalMapper;


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void save2All(FamPrDev famPrDev) {
        String prIdStr = famPrDev.getPrId();
        String[] prArr;
        List<FamPrDev> famPrDevList = devMapper.selectList(new QueryWrapper<FamPrDev>().eq("dev_id",
                famPrDev.getDevId()));
        List<String> prIdList = famPrDevList.stream().map(FamPrDev::getPrId).collect(Collectors.toList());
        if (prIdStr == null || prIdStr.isEmpty()) {
            prArr = new String[0];
        } else if (prIdStr.contains(IDS_DELIMITER)) {
            prArr = prIdStr.split(IDS_DELIMITER);
        } else {
            prArr = new String[]{prIdStr};
        }

        List<String> prList = Arrays.asList(prArr);


        for (String f : prIdList) {
            if (!prList.contains(f)) {
                // 删除权限组
                MordianPermissionGrp permissionGrp = new MordianPermissionGrp();
                // 重新给权限组赋值
                FamPermissionGrp famPermissionGrp = prGrpMapper.selectById(f);
                permissionGrp.setGroupId(famPermissionGrp.getMoredianId());
                permissionGrp.setGroupName(famPermissionGrp.getName());
                permissionGrp.setAllMemberFlag(false);
                permissionGrp.setSystemDefault(PERSON_TYPE_EXTERNAL.equals(famPermissionGrp.getSystemDefault()));
                List<FamPrUser> famPrUserList = famPrUserMapper.selectList(new QueryWrapper<FamPrUser>().eq("pr_id",
                        f));
                // 获取内部人员的 userIds
                List<Long> userIds = famPrUserList.stream()
                        .filter(famPrUser -> PERSON_TYPE_INTERNAL.equals(famPrUser.getIsExternal()))
                        .map(famPrUser -> Long.parseLong(famPrUser.getUserId())).collect(Collectors.toList());
                // 获取外部人员的 userIds
                List<Long> exUserIds = famPrUserList.stream()
                        .filter(famPrUser -> PERSON_TYPE_EXTERNAL.equals(famPrUser.getIsExternal()))
                        .map(famPrUser -> Long.parseLong(famPrUser.getUserId())).collect(Collectors.toList());
                // 获取外部人员的 moredianIds
                List<Long> externalIds = new ArrayList<>();
                if (!exUserIds.isEmpty()) {
                    for (Long exId : exUserIds) {
                        FamPersonExternal famPersonExternal = personExternalMapper.selectById(exId);
                        externalIds.add(Long.parseLong(famPersonExternal.getMoredianId()));
                    }
                }
                permissionGrp.setTpPersonIds(userIds);
                permissionGrp.setExternalIds(externalIds);
                // 获取设备列表，并删除当前移除的设备
                List<Long> devIdList = famPrDevList.stream()
                        .filter(famPrDev1 -> famPrDev1.getPrId().equals(f))
                        .map(famPrDev1 -> Long.parseLong(famPrDev1.getDevId()))
                        .collect(Collectors.toList());
                devIdList.remove(Long.parseLong(famPrDev.getDevId()));
                permissionGrp.setDeviceIds(devIdList);
                // 获取周末设置
                List<Integer> weekDays = new ArrayList<>();
                if (famPermissionGrp.getGroupWeekDays() != null && !famPermissionGrp.getGroupWeekDays().isEmpty()) {
                    for (String weekDay : famPermissionGrp.getGroupWeekDays().split(IDS_DELIMITER)) {
                        weekDays.add(Integer.parseInt(weekDay));
                    }
                }
                permissionGrp.setOpenWeekDays(weekDays);
                // 获取时间段设置
                if (famPermissionGrp.getExpiryTime() != null) {
                    // 获取当前日期并格式化为 YYYY-MM-DD
                    LocalDate currentDate = LocalDate.now();
                    String formattedCurrentDate = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

                    // 将 expiryTime 格式化为 YYYY-MM-DD
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    String formattedExpiryDate = dateFormat.format(famPermissionGrp.getExpiryTime());

                    // 设置 beginDay 为当前日期，endDay 为 expiryTime 格式化后的日期
                    permissionGrp.setBeginDay(formattedCurrentDate);
                    permissionGrp.setEndDay(formattedExpiryDate);
                }
                // 获取时间段设置
                List<MordianPermissionGrp.GroupPeriod> groupPeriods = new ArrayList<>();
                if (famPermissionGrp.getGroupType() == 0) {
                    MordianPermissionGrp.GroupPeriod groupPeriod = new MordianPermissionGrp.GroupPeriod();
                    groupPeriod.setTimeIndex(1);
                    groupPeriod.setBeginTime("00:00");
                    groupPeriod.setEndTime("23:59");
                    groupPeriods.add(groupPeriod);
                } else {
                    if (StringUtils.hasText(famPermissionGrp.getGroupPeriodList())) {
                        JSONArray jsonArray = JSON.parseArray(famPermissionGrp.getGroupPeriodList());
                        for (int i = 0; i < jsonArray.size(); i++) {
                            MordianPermissionGrp.GroupPeriod groupPeriod = new MordianPermissionGrp.GroupPeriod();
                            JSONObject jo = jsonArray.getJSONObject(i);
                            String st = jo.getString("st");
                            String et = jo.getString("et");
                            groupPeriod.setTimeIndex(i + 1);
                            groupPeriod.setBeginTime(st);
                            groupPeriod.setEndTime(et);
                            groupPeriods.add(groupPeriod);
                        }
                    }
                }

                permissionGrp.setGroupPeriodList(groupPeriods);
                MoredianRequestUtils.updatePermissionGrp(permissionGrp);
            }
        }
        // 删除原有关联关系
        devMapper.delete(new LambdaQueryWrapper<FamPrDev>().eq(FamPrDev::getDevId, famPrDev.getDevId()));
        for (String s : prList) {
            if (!prIdList.contains(s)) {
                // 设备绑定权限组
                FamPermissionGrp famPermissionGrp = prGrpMapper.selectById(s);
                long value = Long.parseLong(famPrDev.getDevId());
                // 创建一个只有一个元素的 List<Long>
                List<Long> deviceList = Collections.singletonList(value);
                MoredianRequestUtils.resetDeviceIdListByGroupId(famPermissionGrp.getMoredianId(), deviceList);
            }
            devMapper.insert(new FamPrDev().setDevId(famPrDev.getDevId()).setPrId(s));
        }

        QueryWrapper<FamDevCfgMse675c> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("dev_id", famPrDev.getDevId());
        FamDevCfgMse675c famDevCfgMse675c = devCfgMse675cMapper.selectOne(queryWrapper);
        if (famDevCfgMse675c != null) {
            famDevCfgMse675c.setVoiceType(famPrDev.getVoiceType());
            devCfgMse675cMapper.updateById(famDevCfgMse675c);
        }
        MoredianRequestUtils.updateControlInfo(famPrDev.getDevId(), famPrDev.getVoiceType());
    }
}
