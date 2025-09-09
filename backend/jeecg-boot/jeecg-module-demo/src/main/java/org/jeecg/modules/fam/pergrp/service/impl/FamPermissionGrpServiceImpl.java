package org.jeecg.modules.fam.pergrp.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.api.CommonAPI;
import org.jeecg.modules.fam.dev.entity.FamDev;
import org.jeecg.modules.fam.dev.mapper.FamDevMapper;
import org.jeecg.modules.fam.pergrp.entity.FamPermissionGrp;
import org.jeecg.modules.fam.pergrp.entity.FamPrDev;
import org.jeecg.modules.fam.pergrp.entity.FamPrUser;
import org.jeecg.modules.fam.pergrp.entity.MordianPermissionGrp;
import org.jeecg.modules.fam.pergrp.mapper.FamPermissionGrpMapper;
import org.jeecg.modules.fam.pergrp.mapper.FamPrDevMapper;
import org.jeecg.modules.fam.pergrp.mapper.FamPrUserMapper;
import org.jeecg.modules.fam.pergrp.service.IFamPermissionGrpService;
import org.jeecg.modules.fam.pergrp.vo.FamPermissionGrpVO;
import org.jeecg.modules.fam.personexternal.entity.FamPersonExternal;
import org.jeecg.modules.fam.personexternal.service.IFamPersonExternalService;
import org.jeecg.modules.utils.MoredianRequestUtils;
import org.jeecg.modules.utils.ZKTecoUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: fam_permission_grp
 * @Author: On1on
 * @Date: 2024-09-18
 * @Version: V1.0
 */
@Service
public class FamPermissionGrpServiceImpl extends ServiceImpl<FamPermissionGrpMapper, FamPermissionGrp> implements IFamPermissionGrpService {

    private final String IDS_DELIMITER = ",";
    private final String PERSON_TYPE_INTERNAL = "N";
    private final String PERSON_TYPE_EXTERNAL = "Y";

    @Resource
    private FamPermissionGrpMapper prGrpMapper;
    @Resource
    private FamPrUserMapper prUserMapper;
    @Resource
    private FamPrDevMapper prDevMapper;
    @Resource
    private FamDevMapper devMapper;
    @Autowired
    private IFamPersonExternalService famPersonExternalService;
    @Autowired
    private CommonAPI commonApi;
    @Autowired
    private ZKTecoUtils zkTecoUtils;

    /**
     * 生成updateZKTeco用户信息
     */
    @NotNull
    private static Map<String, String> updateZKTecoAuthMap(String pin, String timezoneId) {
        Map<String, String> userMap = new HashMap<>();
        //卡号
        userMap.put("Pin", pin);
        userMap.put("AuthorizeTimezoneId", timezoneId);
        userMap.put("AuthorizeDoorId", "1");
        userMap.put("DevID", "");
        return userMap;
    }

    /**
     * 生成deleteZKTeco用户信息
     */
    @NotNull
    private static Map<String, String> deleteZKTecoAuthMap(String pin) {
        Map<String, String> userMap = new HashMap<>();
        //卡号
        userMap.put("Pin", pin);
        return userMap;
    }

    /**
     * 生成deleteZKTeco用户信息
     */
    @NotNull
    private static Map<String, String> deleteZKTecoTimezoneMap(String timezoneId) {
        Map<String, String> userMap = new HashMap<>();
        //卡号
        userMap.put("TimezoneId", timezoneId);
        return userMap;
    }

    @Override
    public IPage<FamPermissionGrpVO> page2All(Page<FamPermissionGrp> page,
                                              QueryWrapper<FamPermissionGrp> queryWrapper) {
        Page<FamPermissionGrp> main = prGrpMapper.selectPage(page, queryWrapper);
        List<FamPermissionGrp> records = main.getRecords();
        Page<FamPermissionGrpVO> voPage = new Page<>();
        BeanUtils.copyProperties(main, voPage);
        if (!records.isEmpty()) {

            List<String> mainIds = records.stream().map(FamPermissionGrp::getId).collect(Collectors.toList());

            LambdaQueryWrapper<FamPrUser> uQw = new LambdaQueryWrapper<>();
            uQw.in(FamPrUser::getPrId, mainIds);
            List<FamPrUser> famPrUsers = prUserMapper.selectList(uQw);
            Map<String, List<FamPrUser>> uMap = new HashMap<>();
            if (famPrUsers != null && !famPrUsers.isEmpty()) {
                uMap = famPrUsers.stream().collect(Collectors.groupingBy(FamPrUser::getPrId));
            }

            LambdaQueryWrapper<FamPrDev> dQw = new LambdaQueryWrapper<>();
            dQw.in(FamPrDev::getPrId, mainIds);
            List<FamPrDev> famPrDevs = prDevMapper.selectList(dQw);
            Map<String, List<FamPrDev>> dMap = new HashMap<>();
            if (famPrDevs != null && !famPrDevs.isEmpty()) {
                dMap = famPrDevs.stream().collect(Collectors.groupingBy(FamPrDev::getPrId));
            }

            ArrayList<FamPermissionGrpVO> famPermissionGrpVOS = new ArrayList<>();
            for (FamPermissionGrp record : records) {
                FamPermissionGrpVO grpVO = new FamPermissionGrpVO();
                BeanUtils.copyProperties(record, grpVO);
                if (uMap.containsKey(record.getId())) {
                    Map<String, List<FamPrUser>> map =
                            uMap.get(record.getId()).stream().collect(Collectors.groupingBy(FamPrUser::getIsExternal));

                    List<FamPrUser> uList = map.get(PERSON_TYPE_EXTERNAL);
                    if (uList != null && !uList.isEmpty()) {
                        grpVO.setBindExUser(uList.stream().map(FamPrUser::getUserId).collect(Collectors.joining(IDS_DELIMITER)));
                    }
                    List<FamPrUser> euList = map.get(PERSON_TYPE_INTERNAL);
                    if (euList != null && !euList.isEmpty()) {
                        grpVO.setBindUser(euList.stream().map(FamPrUser::getUserId).collect(Collectors.joining(IDS_DELIMITER)));
                    }
                }
                if (dMap.containsKey(record.getId())) {
                    List<FamPrDev> dList = dMap.get(record.getId());
                    if (dList != null && !dList.isEmpty()) {
                        grpVO.setBindDev(dList.stream().map(FamPrDev::getDevId).collect(Collectors.joining(IDS_DELIMITER)));
                    }
                }
                famPermissionGrpVOS.add(grpVO);
            }
            voPage.setRecords(famPermissionGrpVOS);
        }
        return voPage;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void save2All(FamPermissionGrpVO vo) {
        FamPermissionGrp entity = new FamPermissionGrp();
        BeanUtils.copyProperties(vo, entity);
        //生成ZKTeco时间规则Id
        Integer timezoneId = generateTimezoneId();
        entity.setTimezoneId(timezoneId);

        prGrpMapper.insert(entity);
        insertPrUser(entity, vo.getBindUser(), PERSON_TYPE_INTERNAL);
        insertPrUser(entity, vo.getBindExUser(), PERSON_TYPE_EXTERNAL);
        String bindDev = vo.getBindDev();
        insertPrDev(entity, bindDev);
        //创建ZKTeco工号列表
        List<String> userWorkNumbers = new ArrayList<>();

        // 保存到 Moredian
        MordianPermissionGrp mordianPermissionGrp = new MordianPermissionGrp();
        mordianPermissionGrp.setGroupName(vo.getName());
        mordianPermissionGrp.setAllMemberFlag(false);
        mordianPermissionGrp.setSystemDefault(PERSON_TYPE_EXTERNAL.equals(vo.getSystemDefault()));
        //绑定员工
        List<Long> userIds = Collections.emptyList();
        if (vo.getBindUser() != null && !vo.getBindUser().isEmpty()) {
            List<String> bindUsers = Arrays.asList(vo.getBindUser().split(IDS_DELIMITER));
            userIds = bindUsers.stream()
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            userWorkNumbers.addAll(commonApi.getUserIds(bindUsers));
        }
        mordianPermissionGrp.setTpPersonIds(userIds);
        //绑定外部人员
        List<Long> exUserIds = Collections.emptyList();
        if (vo.getBindExUser() != null && !vo.getBindExUser().isEmpty()) {
            List<FamPersonExternal> famPersonExternals =
                    famPersonExternalService.list(new QueryWrapper<FamPersonExternal>().in("id",
                            Arrays.asList(vo.getBindExUser().split(IDS_DELIMITER))));
            exUserIds = famPersonExternals.stream()
                    .map(FamPersonExternal::getMoredianId)
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            userWorkNumbers.addAll(famPersonExternals.stream().map(FamPersonExternal::getWorkNo).collect(Collectors.toList()));
        }
        mordianPermissionGrp.setExternalIds(exUserIds);
        //绑定设备
        List<Long> deviceIds = Collections.emptyList();
        List<FamDev> famDevs = Collections.emptyList();
        if (vo.getBindDev() != null && !vo.getBindDev().isEmpty()) {
            deviceIds =
                    Arrays.stream(vo.getBindDev().split(IDS_DELIMITER)).map(Long::parseLong).collect(Collectors.toList());
            famDevs = devMapper.selectList(new QueryWrapper<FamDev>().in("id", deviceIds).eq("type", 3));

            // 移除 deviceIds 中 famDevs 包含的 id
            List<Long> famDevIds = famDevs.stream()
                    .map(FamDev::getId)
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            deviceIds.removeIf(famDevIds::contains);
        }
        mordianPermissionGrp.setDeviceIds(deviceIds);

        List<Integer> weekDays = Collections.emptyList();
        int[] groupWeekDays = null;
        if (vo.getGroupWeekDays() != null && !vo.getGroupWeekDays().isEmpty()) {
            groupWeekDays = Arrays.stream(vo.getGroupWeekDays().split(IDS_DELIMITER))
                    .mapToInt(Integer::parseInt)
                    .toArray();
            weekDays = Arrays.stream(groupWeekDays)
                    .boxed()
                    .collect(Collectors.toList());
        }
        mordianPermissionGrp.setOpenWeekDays(weekDays);

        if (vo.getExpiryTime() != null) {
            // 获取当前日期并格式化为 YYYY-MM-DD
            LocalDate currentDate = LocalDate.now();
            String formattedCurrentDate = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // 将 expiryTime 格式化为 YYYY-MM-DD
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String formattedExpiryDate = dateFormat.format(vo.getExpiryTime());

            // 设置 beginDay 为当前日期，endDay 为 expiryTime 格式化后的日期
            mordianPermissionGrp.setBeginDay(formattedCurrentDate);
            mordianPermissionGrp.setEndDay(formattedExpiryDate);
        }


        List<MordianPermissionGrp.GroupPeriod> groupPeriods = new ArrayList<>();
        String[][] timeRanges = null;
        if (vo.getGroupType() == 0) {
            MordianPermissionGrp.GroupPeriod groupPeriod = new MordianPermissionGrp.GroupPeriod();
            String st = "00:00";
            String et = "23:59";
            groupPeriod.setTimeIndex(1);
            groupPeriod.setBeginTime(st);
            groupPeriod.setEndTime(et);
            groupPeriods.add(groupPeriod);
            timeRanges = new String[1][2];
            timeRanges[0][0] = st;
            timeRanges[0][1] = et;

        } else {
            if (StringUtils.hasText(vo.getGroupPeriodList())) {
                JSONArray jsonArray = JSON.parseArray(vo.getGroupPeriodList());
                timeRanges = new String[jsonArray.size()][2];
                for (int i = 0; i < jsonArray.size(); i++) {
                    MordianPermissionGrp.GroupPeriod groupPeriod = new MordianPermissionGrp.GroupPeriod();
                    JSONObject jo = jsonArray.getJSONObject(i);
                    String st = jo.getString("st");
                    String et = jo.getString("et");
                    groupPeriod.setTimeIndex(i + 1);
                    groupPeriod.setBeginTime(st);
                    groupPeriod.setEndTime(et);
                    groupPeriods.add(groupPeriod);
                    timeRanges[i][0] = st;
                    timeRanges[i][1] = et;
                }
            }
        }
        mordianPermissionGrp.setGroupPeriodList(groupPeriods);
        //保存ZKTeco命令
        zkTecoUtils.generateTimeRule(timezoneId, groupWeekDays, timeRanges, new Date(), vo.getExpiryTime());
        if (!famDevs.isEmpty()) {
            for (FamDev famDev : famDevs) {
                for (String workNumber : userWorkNumbers) {
                    zkTecoUtils.generateCommand("DATA", "UPDATE", "userauthorize", updateZKTecoAuthMap(workNumber,
                            String.valueOf(timezoneId)), famDev.getSn());
                }
            }
        }

        String moredianGrpId = MoredianRequestUtils.createPermissionGrp(mordianPermissionGrp);
        entity.setMoredianId(moredianGrpId);
        prGrpMapper.updateById(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeByIds2All(List<String> ids) {
        prGrpMapper.deleteBatchIds(ids);
        prUserMapper.delete(new LambdaQueryWrapper<FamPrUser>().in(FamPrUser::getPrId, ids));
        prDevMapper.delete(new LambdaQueryWrapper<FamPrDev>().in(FamPrDev::getPrId, ids));
    }

    @Transactional(rollbackFor = Exception.class)
    public void insertPrUser(FamPermissionGrp entity, String bindUser, String personTypeExternal) {
        if (StringUtils.hasText(bindUser)) {
            if (bindUser.contains(IDS_DELIMITER)) {
                String[] userArr = bindUser.split(IDS_DELIMITER);
                //prUserMapper.insertBatch();
                for (String s : userArr) {
                    prUserMapper.insert(new FamPrUser().setUserId(s).setPrId(entity.getId()).setIsExternal(personTypeExternal));
                }
            } else {
                prUserMapper.insert(new FamPrUser().setUserId(bindUser).setPrId(entity.getId()).setIsExternal(personTypeExternal));
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updatePrUser(FamPermissionGrp entity, String bindUser, String personTypeInternal) {
        List<FamPrUser> allUser = prUserMapper.selectList(new LambdaQueryWrapper<FamPrUser>().eq(FamPrUser::getPrId,
                entity.getId()).eq(FamPrUser::getIsExternal, personTypeInternal));
        if (allUser == null || allUser.isEmpty()) {
            insertPrUser(entity, bindUser, personTypeInternal);
        } else {
            List<String> nIdx = Arrays.stream(bindUser.split(IDS_DELIMITER)).collect(Collectors.toList());
            List<String> oIdx = allUser.stream().map(FamPrUser::getUserId).collect(Collectors.toList());
            insertPrUser(entity, String.join(IDS_DELIMITER, CollUtil.subtract(nIdx, oIdx)), personTypeInternal);
            delPrUser(entity, String.join(IDS_DELIMITER, CollUtil.subtract(oIdx, nIdx)));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void delPrUser(FamPermissionGrp entity, String bindUser) {
        if (StringUtils.hasText(bindUser)) {
            if (bindUser.contains(IDS_DELIMITER)) {
                String[] userArr = bindUser.split(IDS_DELIMITER);
                //prUserMapper.delBatch();
                for (String s : userArr) {
                    prUserMapper.delete(new LambdaQueryWrapper<FamPrUser>().eq(FamPrUser::getPrId, entity.getId()).eq(FamPrUser::getUserId, s));
                }
            } else {
                prUserMapper.delete(new LambdaQueryWrapper<FamPrUser>().eq(FamPrUser::getPrId, entity.getId()).eq(FamPrUser::getUserId, bindUser));
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void insertPrDev(FamPermissionGrp entity, String bindDev) {
        if (StringUtils.hasText(bindDev)) {
            if (bindDev.contains(IDS_DELIMITER)) {
                String[] userArr = bindDev.split(IDS_DELIMITER);
                for (String s : userArr) {
                    prDevMapper.insert(new FamPrDev().setDevId(s).setPrId(entity.getId()));
                }
            } else {
                prDevMapper.insert(new FamPrDev().setDevId(bindDev).setPrId(entity.getId()));
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updatePrDev(FamPermissionGrp entity, String bindDev) {
        List<FamPrDev> allDev = prDevMapper.selectList(new LambdaQueryWrapper<FamPrDev>().eq(FamPrDev::getPrId,
                entity.getId()));
        if (allDev == null || allDev.isEmpty()) {
            insertPrDev(entity, bindDev);
        } else {
            List<String> nIdx = Arrays.stream(bindDev.split(IDS_DELIMITER)).collect(Collectors.toList());
            List<String> oIdx = allDev.stream().map(FamPrDev::getDevId).collect(Collectors.toList());
            insertPrDev(entity, String.join(IDS_DELIMITER, CollUtil.subtract(nIdx, oIdx)));
            delPrDev(entity, String.join(IDS_DELIMITER, CollUtil.subtract(oIdx, nIdx)));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void delPrDev(FamPermissionGrp entity, String bindDev) {
        if (StringUtils.hasText(bindDev)) {
            if (bindDev.contains(IDS_DELIMITER)) {
                String[] userArr = bindDev.split(IDS_DELIMITER);
                for (String s : userArr) {
                    prDevMapper.delete(new LambdaQueryWrapper<FamPrDev>().eq(FamPrDev::getPrId, entity.getId()).eq(FamPrDev::getDevId, s));
                }
            } else {
                prDevMapper.delete(new LambdaQueryWrapper<FamPrDev>().eq(FamPrDev::getPrId, entity.getId()).eq(FamPrDev::getDevId, bindDev));
            }
        }
    }

    @Override
    public Integer generateTimezoneId() {
        Integer maxTimezoneId = prGrpMapper.selectTimezoneId();
        if (maxTimezoneId == null) {
            return 1;
        }
        if (maxTimezoneId == 9999) {
            for (int timezoneId = 1; timezoneId <= 9999; timezoneId++) {
                Integer existingCmdId = prGrpMapper.selectOne(new QueryWrapper<FamPermissionGrp>().eq("timezone_id",
                        timezoneId)).getTimezoneId();
                if (existingCmdId == null) {
                    // 找到未被占用的 ID
                    return timezoneId;
                }
            }
        } else {
            return maxTimezoneId + 1;
        }

        throw new RuntimeException("maxTimezoneId exhausted！");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateById2All(FamPermissionGrpVO vo) {
        FamPermissionGrp entity = new FamPermissionGrp();
        BeanUtils.copyProperties(vo, entity);

        // 1. 查询与当前权限组ID关联的设备ID列表 (在 prDevMapper 中一次查询出所有关联的设备ID)
        List<String> prDevIds = prDevMapper
                .selectList(new LambdaQueryWrapper<FamPrDev>().eq(FamPrDev::getPrId, vo.getId()))
                .stream().map(FamPrDev::getDevId).collect(Collectors.toList());
        //新增设备
        List<FamDev> addedDevices = Collections.emptyList();
        //减少设备
        List<FamDev> removedDevices = Collections.emptyList();
        //未变动设备
        List<FamDev> unchangedDevices = Collections.emptyList();
        //变更后的设备ID集合
        Set<String> devArrSet = Optional.ofNullable(vo.getBindDev())
                .filter(StringUtils::hasText)
                .map(bindDev -> Arrays.stream(bindDev.split(IDS_DELIMITER))
                        .filter(StringUtils::hasText)
                        .collect(Collectors.toSet()))
                .orElse(Collections.emptySet());

        if (!prDevIds.isEmpty() || !devArrSet.isEmpty()) {
            List<FamDev> prDevList = Collections.emptyList();
            //变更前设备不为空
            if (!prDevIds.isEmpty()) {
                prDevList = devMapper
                        .selectList(new LambdaQueryWrapper<FamDev>()
                                .in(FamDev::getId, prDevIds)
                                .eq(FamDev::getType, 3));
            }

            Set<String> prDevIdSet = prDevList.stream()
                    .map(FamDev::getId).collect(Collectors.toSet());
            //变更前不为空，变更后为空：删除所有设备
            if (!prDevIdSet.isEmpty() && devArrSet.isEmpty()) {
                removedDevices = prDevList;
            }//变更前为空，变更后不为空，新增所有设备
            else if (prDevIdSet.isEmpty() && !devArrSet.isEmpty()) {
                addedDevices = devMapper.selectList(new LambdaQueryWrapper<FamDev>()
                        .in(FamDev::getId, devArrSet)
                        .eq(FamDev::getType, 3));
            } //变更前不为空，变更后不为空，新增或减少设备
            else if (!prDevIdSet.isEmpty()) {
                // 找出新增的设备ID和减少的设备ID
                Set<String> addedDeviceIds = new HashSet<>(devArrSet);
                addedDeviceIds.removeAll(prDevIdSet);

                Set<String> removedDeviceIds = new HashSet<>(prDevIdSet);
                removedDeviceIds.removeAll(devArrSet);

                // 筛选出新增、删除和未变动的设备详细信息
                if (!addedDeviceIds.isEmpty()) {
                    addedDevices = devMapper.selectList(new LambdaQueryWrapper<FamDev>()
                            .in(FamDev::getId, addedDeviceIds)
                            .eq(FamDev::getType, 3));
                }

                if (!removedDeviceIds.isEmpty()) {
                    removedDevices = prDevList.stream()
                            .filter(dev -> removedDeviceIds.contains(dev.getId()))
                            .collect(Collectors.toList());
                }

                Set<String> unchangedDeviceIds = new HashSet<>(prDevIdSet);
                unchangedDeviceIds.retainAll(devArrSet);

                unchangedDevices = prDevList.stream()
                        .filter(dev -> unchangedDeviceIds.contains(dev.getId()))
                        .collect(Collectors.toList());
            }
        }
        // 初始化新增和删除用户工号集合
        Set<String> addedWorkNumbers = new HashSet<>();
        Set<String> removedWorkNumbers = new HashSet<>();
        Set<String> currentWorkNumbersSet = new HashSet<>();

        // 获取旧的权限组绑定的用户工号集合
        Set<String> existingWorkNumbersSet = new HashSet<>();
        List<String> existingExUserIds = prUserMapper
                .selectList(new LambdaQueryWrapper<FamPrUser>().eq(FamPrUser::getPrId, vo.getId()))
                .stream()
                .map(FamPrUser::getUserId)
                .collect(Collectors.toList());
        if(!existingExUserIds.isEmpty()){
            existingWorkNumbersSet.addAll(commonApi.getUserIds(existingExUserIds));
            existingWorkNumbersSet.addAll(
                    famPersonExternalService.list(new QueryWrapper<FamPersonExternal>().in("id", existingExUserIds))
                            .stream()
                            .map(FamPersonExternal::getWorkNo)
                            .collect(Collectors.toSet())
            );
        }

        prGrpMapper.updateById(entity);
        updatePrUser(entity, vo.getBindUser(), PERSON_TYPE_INTERNAL);
        updatePrUser(entity, vo.getBindExUser(), PERSON_TYPE_EXTERNAL);
        updatePrDev(entity, vo.getBindDev());

        MordianPermissionGrp mordianPermissionGrp = new MordianPermissionGrp();
        mordianPermissionGrp.setGroupId(vo.getMoredianId());
        mordianPermissionGrp.setGroupName(vo.getName());
        mordianPermissionGrp.setAllMemberFlag(false);
        mordianPermissionGrp.setSystemDefault(PERSON_TYPE_EXTERNAL.equals(vo.getSystemDefault()));
        // 绑定员工
        List<Long> userIds = Collections.emptyList();
        if (vo.getBindUser() != null && !vo.getBindUser().isEmpty()) {
            List<String> bindUsers = Arrays.asList(vo.getBindUser().split(IDS_DELIMITER));
            userIds = bindUsers.stream()
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            if(!bindUsers.isEmpty()){
                currentWorkNumbersSet.addAll(commonApi.getUserIds(bindUsers));
            }
        }
        mordianPermissionGrp.setTpPersonIds(userIds);

        // 绑定外部人员
        List<Long> exUserIds = Collections.emptyList();
        if (vo.getBindExUser() != null && !vo.getBindExUser().isEmpty()) {
            List<FamPersonExternal> famPersonExternals = famPersonExternalService.list(
                    new QueryWrapper<FamPersonExternal>().in("id",
                            Arrays.asList(vo.getBindExUser().split(IDS_DELIMITER)))
            );
            exUserIds = famPersonExternals.stream()
                    .map(FamPersonExternal::getMoredianId)
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            currentWorkNumbersSet.addAll(
                    famPersonExternals.stream()
                            .map(FamPersonExternal::getWorkNo)
                            .collect(Collectors.toSet())
            );
        }
        mordianPermissionGrp.setExternalIds(exUserIds);

        // 计算新增和减少的工号集合
        addedWorkNumbers.addAll(currentWorkNumbersSet);
        addedWorkNumbers.removeAll(existingWorkNumbersSet);

        removedWorkNumbers.addAll(existingWorkNumbersSet);
        removedWorkNumbers.removeAll(currentWorkNumbersSet);

        //绑定设备
        List<Long> deviceIds = Collections.emptyList();
        if (vo.getBindDev() != null && !vo.getBindDev().isEmpty()) {
            deviceIds =
                    Arrays.stream(vo.getBindDev().split(IDS_DELIMITER)).map(Long::parseLong).collect(Collectors.toList());
            List<FamDev> famZKTecoDevs = devMapper.selectList(new QueryWrapper<FamDev>().in("id", deviceIds).eq("type"
                    , 3));

            List<Long> famDevIds = famZKTecoDevs.stream()
                    .map(FamDev::getId)
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            deviceIds.removeIf(famDevIds::contains);
        }
        mordianPermissionGrp.setDeviceIds(deviceIds);

        List<Integer> weekDays = Collections.emptyList();
        int[] groupWeekDays = null;
        if (vo.getGroupWeekDays() != null && !vo.getGroupWeekDays().isEmpty()) {
            groupWeekDays = Arrays.stream(vo.getGroupWeekDays().split(IDS_DELIMITER))
                    .mapToInt(Integer::parseInt)
                    .toArray();
            weekDays = Arrays.stream(groupWeekDays)
                    .boxed()
                    .collect(Collectors.toList());
        }
        mordianPermissionGrp.setOpenWeekDays(weekDays);

        if (vo.getExpiryTime() != null) {
            // 获取当前日期并格式化为 YYYY-MM-DD
            LocalDate currentDate = LocalDate.now();
            String formattedCurrentDate = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // 将 expiryTime 格式化为 YYYY-MM-DD
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String formattedExpiryDate = dateFormat.format(vo.getExpiryTime());

            // 设置 beginDay 为当前日期，endDay 为 expiryTime 格式化后的日期
            mordianPermissionGrp.setBeginDay(formattedCurrentDate);
            mordianPermissionGrp.setEndDay(formattedExpiryDate);
        }

        List<MordianPermissionGrp.GroupPeriod> groupPeriods = new ArrayList<>();
        String[][] timeRanges = null;
        if (vo.getGroupType() == 0) {
            MordianPermissionGrp.GroupPeriod groupPeriod = new MordianPermissionGrp.GroupPeriod();
            String st = "00:00";
            String et = "23:59";
            groupPeriod.setTimeIndex(1);
            groupPeriod.setBeginTime(st);
            groupPeriod.setEndTime(et);
            groupPeriods.add(groupPeriod);
            timeRanges = new String[1][2];
            timeRanges[0][0] = st;
            timeRanges[0][1] = et;
        } else {
            if (StringUtils.hasText(vo.getGroupPeriodList())) {
                JSONArray jsonArray = JSON.parseArray(vo.getGroupPeriodList());
                timeRanges = new String[jsonArray.size()][2];
                for (int i = 0; i < jsonArray.size(); i++) {
                    MordianPermissionGrp.GroupPeriod groupPeriod = new MordianPermissionGrp.GroupPeriod();
                    JSONObject jo = jsonArray.getJSONObject(i);
                    String st = jo.getString("st");
                    String et = jo.getString("et");
                    groupPeriod.setTimeIndex(i + 1);
                    groupPeriod.setBeginTime(st);
                    groupPeriod.setEndTime(et);
                    groupPeriods.add(groupPeriod);
                    timeRanges[i][0] = st;
                    timeRanges[i][1] = et;
                }
            }
        }
        zkTecoUtils.generateTimeRule(vo.getTimezoneId(), groupWeekDays, timeRanges, new Date(), vo.getExpiryTime());
        //新增ZKTeco设备命令：新增所有当前用户
        for (FamDev famDev : addedDevices) {
            for (String workNumber : currentWorkNumbersSet) {
                zkTecoUtils.generateCommand("DATA", "UPDATE", "userauthorize", updateZKTecoAuthMap(workNumber,
                        String.valueOf(vo.getTimezoneId())), famDev.getSn());
            }
        }
        //删除ZKTeco设备命令：删除当前所有用户
        for (FamDev famDev : removedDevices) {
            for (String workNumber : existingWorkNumbersSet) {
                zkTecoUtils.generateCommand("DATA", "DELETE", "userauthorize", deleteZKTecoAuthMap(workNumber),
                        famDev.getSn());
            }
        }
        //已存在的ZKTeco设备命令：更新新增和减少的用户
        for (FamDev famDev : unchangedDevices) {
            for (String workNumber : addedWorkNumbers) {
                zkTecoUtils.generateCommand("DATA", "UPDATE", "userauthorize", updateZKTecoAuthMap(workNumber,
                        String.valueOf(vo.getTimezoneId())), famDev.getSn());
            }
            for (String workNumber : removedWorkNumbers) {
                zkTecoUtils.generateCommand("DATA", "DELETE", "userauthorize", deleteZKTecoAuthMap(workNumber),
                        famDev.getSn());
            }
        }

        mordianPermissionGrp.setGroupPeriodList(groupPeriods);
        MoredianRequestUtils.updatePermissionGrp(mordianPermissionGrp);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeById2All(String id) {
        FamPermissionGrp famPermissionGrp = prGrpMapper.selectById(id);
        MoredianRequestUtils.deletePermissionGrp(famPermissionGrp.getMoredianId());

        Set<String> zkTecoSnList = devMapper.selectList(
                        new LambdaQueryWrapper<FamDev>()
                                .inSql(FamDev::getId, "SELECT dev_id FROM fam_pr_dev WHERE pr_id = " + id)
                                .eq(FamDev::getType, 3))
                .stream()
                .map(FamDev::getSn)
                .collect(Collectors.toSet());
        if (!zkTecoSnList.isEmpty()) {
            List<String> userIds = prUserMapper.selectList(
                            new LambdaQueryWrapper<FamPrUser>().eq(FamPrUser::getPrId, id))
                    .stream()
                    .map(FamPrUser::getUserId)
                    .collect(Collectors.toList());
            Set<String> workNumbers = new HashSet<>();
            if (!userIds.isEmpty()) {
                workNumbers.addAll(commonApi.getUserIds(userIds));
                workNumbers.addAll(
                        famPersonExternalService.list(
                                        new QueryWrapper<FamPersonExternal>().in("id", userIds))
                                .stream()
                                .map(FamPersonExternal::getWorkNo)
                                .collect(Collectors.toSet()));
            }

            for (String sn : zkTecoSnList) {
                for (String workNumber : workNumbers) {
                    zkTecoUtils.generateCommand("DATA", "DELETE", "userauthorize", deleteZKTecoAuthMap(workNumber), sn);
                }
            }
        }
        zkTecoUtils.generateCommand("DATA", "DELETE", "timezone",
                deleteZKTecoTimezoneMap(String.valueOf(famPermissionGrp.getTimezoneId())), "All");

        prGrpMapper.deleteById(id);
        prUserMapper.delete(new LambdaQueryWrapper<FamPrUser>().eq(FamPrUser::getPrId, id));
        prDevMapper.delete(new LambdaQueryWrapper<FamPrDev>().eq(FamPrDev::getPrId, id));
    }

}
