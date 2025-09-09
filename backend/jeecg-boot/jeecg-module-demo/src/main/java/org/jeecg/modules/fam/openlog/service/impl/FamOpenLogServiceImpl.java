package org.jeecg.modules.fam.openlog.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.Getter;
import lombok.Setter;
import org.jeecg.modules.fam.dev.entity.FamDev;
import org.jeecg.modules.fam.dev.mapper.FamDevMapper;
import org.jeecg.modules.fam.openlog.entity.FamOpenLog;
import org.jeecg.modules.fam.openlog.mapper.FamOpenLogDevMapper;
import org.jeecg.modules.fam.openlog.mapper.FamOpenLogMapper;
import org.jeecg.modules.fam.openlog.mapper.FamOpenLogTimeMapper;
import org.jeecg.modules.fam.openlog.service.*;
import org.jeecg.modules.fam.pergrp.entity.FamPermissionGrp;
import org.jeecg.modules.fam.pergrp.entity.FamPrDev;
import org.jeecg.modules.fam.pergrp.entity.FamPrUser;
import org.jeecg.modules.fam.pergrp.mapper.FamPermissionGrpMapper;
import org.jeecg.modules.fam.pergrp.mapper.FamPrDevMapper;
import org.jeecg.modules.fam.pergrp.mapper.FamPrUserMapper;
import org.jeecg.modules.fam.personexternal.entity.FamPersonExternal;
import org.jeecg.modules.fam.personexternal.mapper.FamPersonExternalMapper;
import org.jeecg.modules.fam.timezones.entity.FamTimezones;
import org.jeecg.modules.fam.timezones.mapper.FamTimezonesMapper;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: fam_open_log
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Service
public class FamOpenLogServiceImpl extends ServiceImpl<FamOpenLogMapper, FamOpenLog> implements IFamOpenLogService {

    @Autowired
    private FamPersonExternalMapper famPersonExternalMapper;
    @Autowired
    private FamPrDevMapper prDevMapper;
    @Autowired
    private FamPrUserMapper famPrUserMapper;
    @Autowired
    private FamPermissionGrpMapper famPermissionGrpMapper;
    @Autowired
    private FamDevMapper devMapper;
    @Autowired
    private FamTimezonesMapper timezonesMapper;
    @Autowired
    private FamOpenLogMapper openLogMapper;
    @Autowired
    private IFamOpenLogTimeService openLogTimeService;
    @Autowired
    private IFamOpenLogDevService openLogDevService;
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    private static final String OPEN_LOG_QR_CODE_TYPE = "600";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public boolean hasAccess(String qrCode, String deviceSn, long timestampMillis) {

        if (qrCode == null || deviceSn == null) {
            return false;
        }
        qrCode = qrCode.trim();

        // 拉设备信息
        FamDev device = devMapper.selectOne(new QueryWrapper<FamDev>()
                .select("id", "name", "sn")
                .eq("sn", deviceSn)
                .eq("status", "1"));
        if (device == null) {
            return false;
        }
        String deviceId = device.getId();

        // 查时区
        FamTimezones tzCfg = timezonesMapper.selectOne(new QueryWrapper<FamTimezones>()
                .eq("device_id", deviceId));
        ZoneId zone = ZoneId.systemDefault();
        if (tzCfg != null && tzCfg.getTimeZone() != null && !tzCfg.getTimeZone().isEmpty()) {
            try {
                zone = ZoneId.of(tzCfg.getTimeZone());
            } catch (Exception ignored) {}
        }

        // 外部人员
        FamPersonExternal person = famPersonExternalMapper.selectOne(
                new QueryWrapper<FamPersonExternal>().eq("qr_code", qrCode)
        );
        if (person == null) {
            return false;
        }

        // 查权限用户记录
        List<FamPrUser> prUsers = famPrUserMapper.selectList(
                new QueryWrapper<FamPrUser>()
                        .eq("user_id", person.getId())
                        .eq("is_external", "Y")
        );
        if (CollectionUtils.isEmpty(prUsers)) {
            return false;
        }

        // collect prIds
        List<String> prIds = prUsers.stream()
                .map(FamPrUser::getPrId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (prIds.isEmpty()) {
            return false;
        }

        //  批量拉出 permission groups
        List<FamPermissionGrp> permissionGroups = famPermissionGrpMapper.selectByIds(prIds);
        if (CollectionUtils.isEmpty(permissionGroups)) {
            return false;
        }
        // 取出
        List<FamPrDev> prDevList = prDevMapper.selectByPrIds(prIds);
        Map<String, List<String>> prToDeviceIds = new HashMap<>();
        if (!CollectionUtils.isEmpty(prDevList)) {
            prDevList.forEach(pd -> {
                prToDeviceIds.computeIfAbsent(pd.getPrId(), k -> new ArrayList<>()).add(pd.getDevId());
            });
        }

        LocalDateTime accessTime = Instant.ofEpochMilli(timestampMillis).atZone(zone).toLocalDateTime();

        int currentWeekday = accessTime.getDayOfWeek().getValue() + 1;
        currentWeekday = currentWeekday == 8 ? 1 : currentWeekday;

        String currentTimeStr = accessTime.toLocalTime().format(TIME_FORMAT);
        ZonedDateTime accessZoned = accessTime.atZone(zone);

        // 将 permissionGroups 预解析成 DTO，避免循环里重复解析 JSON
        Map<String, PermissionGroupParsed> parsedMap = new HashMap<>();

        for (FamPermissionGrp grp : permissionGroups) {
            PermissionGroupParsed p = new PermissionGroupParsed();
            p.setGrp(grp);

            // 转换星期几
            String gw = grp.getGroupWeekDays();
            if (gw != null && !gw.isEmpty()) {
                List<Integer> days = Arrays.stream(gw.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(Integer::parseInt)
                        .collect(Collectors.toList());
                p.setAllowedWeekDays(days);
            } else {
                p.setAllowedWeekDays(Collections.emptyList());
            }

            if (grp.getGroupType() != null && grp.getGroupType() == 1 && grp.getGroupPeriodList() != null) {
                try {
                    JSONArray arr = JSON.parseArray(grp.getGroupPeriodList());
                    List<Period> periods = new ArrayList<>();
                    for (Object o : arr) {
                        JSONObject jo = (JSONObject) o;
                        String st = jo.getString("st");
                        String et = jo.getString("et");
                        if (st != null && et != null) {
                            periods.add(new Period(st, et));
                        }
                    }
                    p.setPeriods(periods);
                } catch (Exception ignored) {
                    p.setPeriods(Collections.emptyList());
                }
            } else {
                p.setPeriods(Collections.emptyList());
            }

            // 获取绑定的设备
            List<String> devIds = prToDeviceIds.getOrDefault(grp.getId(), Collections.emptyList());
            p.setAllowedDeviceIds(new HashSet<>(devIds));

            parsedMap.put(grp.getId(), p);
        }

        // 逐个检查（内存判断，尽量少逻辑）
        for (String prId : prIds) {
            PermissionGroupParsed parsed = parsedMap.get(prId);
            if (parsed == null) {
                continue;
            }
            FamPermissionGrp permissionGrp = parsed.getGrp();

            if (permissionGrp.getExpiryTime() != null) {
                Instant expiryInstant = permissionGrp.getExpiryTime().toInstant();
                // 以 expiry 原始日期的 0 点（按 UTC 转换成目标时区比较）
                LocalDate originalExpiryDate = expiryInstant.atZone(ZoneOffset.UTC).toLocalDate();
                ZonedDateTime expiryInTargetZone = originalExpiryDate.atStartOfDay(zone);
                if (accessZoned.isAfter(expiryInTargetZone)) {
                    continue;
                }
            }

            List<Integer> allowedWeekDays = parsed.getAllowedWeekDays();
            if (allowedWeekDays != null && !allowedWeekDays.isEmpty() && !allowedWeekDays.contains(currentWeekday)) {
                continue;
            }

            if (permissionGrp.getGroupType() != null && permissionGrp.getGroupType() == 1) {
                boolean inPeriod = parsed.getPeriods().stream().anyMatch(p -> currentTimeStr.compareTo(p.getStart()) >= 0 && currentTimeStr.compareTo(p.getEnd()) <= 0);
                if (!inPeriod) {
                    continue;
                }
            }

            Set<String> allowedDeviceIds = parsed.getAllowedDeviceIds();
            if (allowedDeviceIds != null && !allowedDeviceIds.isEmpty() && !allowedDeviceIds.contains(deviceId)) {
                continue;
            }

            eventPublisher.publishEvent(new LogTaskEvent(this, person, device, accessTime));
            return true;
        }

        return false;
    }

    @Setter
    @Getter
    private static class PermissionGroupParsed {
        private FamPermissionGrp grp;
        private List<Integer> allowedWeekDays;
        private List<Period> periods;
        private Set<String> allowedDeviceIds;

    }

    @Getter
    private static class Period {
        private final String start;
        private final String end;
        public Period(String s, String e) { this.start = s; this.end = e; }
    }

    @NotNull
    private static FamOpenLog getOpenLog(FamPersonExternal person, FamDev device) {
        FamOpenLog openLog = new FamOpenLog();
        openLog.setUserId(person.getId());
        openLog.setOpenType(OPEN_LOG_QR_CODE_TYPE);
        openLog.setDevId(device.getId());
        openLog.setDevName(device.getName());
        openLog.setSysOrgCode(person.getSysOrgCode());
        openLog.setUserName(person.getName());
        openLog.setDeptId(person.getSysOrgCode());
        openLog.setAccount(person.getIdnum());
        openLog.setDeptName(person.getOrgName());
        openLog.setCreateBy(person.getCreateBy());
        openLog.setPersonType(3);
        return openLog;
    }
}
