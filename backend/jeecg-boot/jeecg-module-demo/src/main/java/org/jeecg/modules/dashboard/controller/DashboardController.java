package org.jeecg.modules.dashboard.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.dashboard.entity.DashboardAccessLogs;
import org.jeecg.modules.dashboard.entity.DashboardLogs;
import org.jeecg.modules.dashboard.entity.DashboardTotal;
import org.jeecg.modules.fam.dev.entity.FamDev;
import org.jeecg.modules.fam.dev.service.IFamDevService;
import org.jeecg.modules.fam.openlog.entity.FamOpenLog;
import org.jeecg.modules.fam.openlog.entity.FamOpenLogDevCount;
import org.jeecg.modules.fam.openlog.entity.FamOpenLogTimeCount;
import org.jeecg.modules.fam.openlog.service.IFamOpenLogDevService;
import org.jeecg.modules.fam.openlog.service.IFamOpenLogService;
import org.jeecg.modules.fam.openlog.service.IFamOpenLogTimeService;
import org.jeecg.modules.fam.openremotelog.entity.FamOpenRemoteLog;
import org.jeecg.modules.fam.openremotelog.service.IFamOpenRemoteLogService;
import org.jeecg.modules.fam.pergrp.entity.FamPermissionGrp;
import org.jeecg.modules.fam.pergrp.entity.FamPrDev;
import org.jeecg.modules.fam.pergrp.entity.FamPrUser;
import org.jeecg.modules.fam.pergrp.service.IFamPermissionGrpService;
import org.jeecg.modules.fam.pergrp.service.IFamPrDevService;
import org.jeecg.modules.fam.pergrp.service.IFamPrUserService;
import org.jeecg.modules.fam.personexternal.entity.FamPersonExternal;
import org.jeecg.modules.fam.personexternal.service.IFamPersonExternalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: fam_brand
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Api(tags = "fam_brand")
@RestController
@RequestMapping("/dashboard")
@Slf4j
public class DashboardController {
    @Autowired
    private IFamPersonExternalService famPersonExternalService;
    @Autowired
    private IFamPermissionGrpService famPermissionGrpService;
    @Autowired
    private IFamOpenRemoteLogService famOpenRemoteLogService;
    @Autowired
    private IFamOpenLogService famOpenLogService;
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private IFamDevService famDevService;
    @Autowired
    private IFamOpenLogTimeService famOpenLogTimeService;
    @Autowired
    private IFamOpenLogDevService famOpenLogDevService;
    @Autowired
    private IFamPrUserService famPrUserService;
    @Autowired
    private IFamPrDevService famPrDevService;


    /**
     * 首页统计信息
     *
     * @return
     */
    @ApiOperation(value = "dashboard-首页统计信息", notes = "dashboard-首页统计信息")
    @GetMapping(value = "/getTotalInfo")
    public Result<?> getTotalInfo() {
        // 获取登录用户信息
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        // 获取当前日期
        LocalDate currentLocalDate = LocalDate.now();
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.MIN);
        LocalDateTime yesterday = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MIN);
        DashboardTotal dashboardTotal = new DashboardTotal();
        dashboardTotal.setEmployeeCount(sysBaseAPI.queryUserCountInCurrentOrg());
        dashboardTotal.setVisitorCount((int) famPersonExternalService.count(new QueryWrapper<FamPersonExternal>().likeRight("sys_org_code", sysUser.getOrgCode())));
        List<String> activePrGroupIds = famPermissionGrpService.list(new QueryWrapper<FamPermissionGrp>()
                        .select("id")
                        .ge("expiry_time", currentLocalDate.atStartOfDay())
                        .or().isNull("expiry_time"))
                .stream()
                .map(FamPermissionGrp::getId)
                .collect(Collectors.toList());
        List<String> expiredPrGroupIds = famPermissionGrpService.list(new QueryWrapper<FamPermissionGrp>()
                        .select("id")
                        .lt("expiry_time", currentLocalDate.atStartOfDay()))
                .stream()
                .map(FamPermissionGrp::getId)
                .collect(Collectors.toList());
        List<String> activePrUserPrIds;
        if (!activePrGroupIds.isEmpty()) {
            activePrUserPrIds = famPrUserService.list(new QueryWrapper<FamPrUser>()
                            .select("DISTINCT pr_id")
                            .in("pr_id", activePrGroupIds)
                            .eq("user_id", sysUser.getId()))
                    .stream()
                    .map(FamPrUser::getPrId)
                    .collect(Collectors.toList());
        } else {
            activePrUserPrIds = Collections.emptyList();
        }
        List<String> expiredPrUserPrIds;
        if (!expiredPrGroupIds.isEmpty()) {
            expiredPrUserPrIds = famPrUserService.list(new QueryWrapper<FamPrUser>()
                            .select("DISTINCT pr_id")
                            .in("pr_id", expiredPrGroupIds)
                            .eq("user_id", sysUser.getId()))
                    .stream()
                    .map(FamPrUser::getPrId)
                    .collect(Collectors.toList());
        } else {
            expiredPrUserPrIds = Collections.emptyList();
        }
        dashboardTotal.setActivePrGroupCount(activePrUserPrIds.size());
        dashboardTotal.setExpiredPrGroupCount(expiredPrUserPrIds.size());

        List<String> entranceDevIds = famDevService.list(new QueryWrapper<FamDev>()
                        .select("id")
                        .eq("type", "1"))
                .stream()
                .map(FamDev::getId)
                .collect(Collectors.toList());
        List<String> gateDevIds = famDevService.list(new QueryWrapper<FamDev>()
                        .select("id")
                        .eq("type", "2"))
                .stream()
                .map(FamDev::getId)
                .collect(Collectors.toList());
        List<String> entrancePrDevIds;
        if (!entranceDevIds.isEmpty() && !activePrUserPrIds.isEmpty()) {
            entrancePrDevIds = famPrDevService
                    .list(new QueryWrapper<FamPrDev>()
                            .select("DISTINCT dev_id")
                            .in("pr_id", activePrUserPrIds)
                            .in("dev_id", entranceDevIds))
                    .stream()
                    .map(FamPrDev::getDevId)
                    .collect(Collectors.toList());
        } else {
            entrancePrDevIds = Collections.emptyList();
        }
        List<String> gatePrDevIds;
        if (!gateDevIds.isEmpty() && !activePrUserPrIds.isEmpty()) {
            gatePrDevIds = famPrDevService.list(new QueryWrapper<FamPrDev>()
                            .select("DISTINCT dev_id")
                            .in("pr_id", activePrUserPrIds)
                            .in("dev_id", gateDevIds))
                    .stream()
                    .map(FamPrDev::getDevId)
                    .collect(Collectors.toList());
        } else {
            gatePrDevIds = Collections.emptyList();
        }
        dashboardTotal.setEntranceCount(entrancePrDevIds.size());
        dashboardTotal.setGateCount(gatePrDevIds.size());
        dashboardTotal.setTodayRemoteOpenCount((int) famOpenRemoteLogService.count(new QueryWrapper<FamOpenRemoteLog>().ge("create_time", startOfDay).le("create_time", endOfDay).likeRight("sys_org_code", sysUser.getOrgCode())));
        dashboardTotal.setYesterdayRemoteOpenCount((int) famOpenRemoteLogService.count(new QueryWrapper<FamOpenRemoteLog>().ge("create_time", yesterday).lt("create_time", startOfDay).likeRight("sys_org_code", sysUser.getOrgCode())));

        return Result.OK(dashboardTotal);
    }


    /**
     * 首页-历史记录
     *
     * @return
     */
    @ApiOperation(value = "首页-历史记录", notes = "首页-历史记录")
    @GetMapping(value = "/getLogsInfo")
    public Result<?> getLogsInfo(@RequestParam(name = "type", defaultValue = "1") Integer type) {
        DashboardLogs dashboardLogs = new DashboardLogs();
        LocalDate currentDate = LocalDate.now();
        LocalDate startOfWeek = currentDate.with(DayOfWeek.MONDAY);

        DateTimeFormatter formatterYear = DateTimeFormatter.ofPattern("yyyy");
        String currentYear = currentDate.format(formatterYear);

        DateTimeFormatter formatterMonth = DateTimeFormatter.ofPattern("yyyyMM");
        String currentMonth = currentDate.format(formatterMonth);

        // 获取登录用户信息
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        QueryWrapper<FamOpenLog> queryWrapper = new QueryWrapper<>();
        String orgCode = "";
        if (sysUser != null && !sysUser.getOrgCode().isEmpty()) {
            orgCode = sysUser.getOrgCode();
            queryWrapper.likeRight("sys_org_code", orgCode);
        }

        if (type == 1) {
            // 按天统计本周开门记录数
            List<Map<String, Object>> weekLogs = famOpenLogService.listMaps(
                    queryWrapper.clone()
                            .select("DATE(create_time) as day", "COUNT(*) as count")
                            .between("create_time", startOfWeek.atStartOfDay(), currentDate.plusDays(1).atStartOfDay())
                            .groupBy("DATE(create_time)")
            );
            List<Long> weekLogsList = new ArrayList<>(Collections.nCopies(7, 0L));
            for (Map<String, Object> log : weekLogs) {
                LocalDate day = LocalDate.parse(log.get("day").toString());
                int index = (int) ChronoUnit.DAYS.between(startOfWeek, day);
                weekLogsList.set(index, ((Number) log.get("count")).longValue());
            }
            dashboardLogs.setLogsList(weekLogsList);

            // 统计设备开门次数排名
            Map<String, Long> weekDevRankList = famOpenLogService.listMaps(
                    queryWrapper.clone()
                            .select("dev_name", "COUNT(*) as count")
                            .gt("create_time", startOfWeek.atStartOfDay())
                            .groupBy("dev_name")
            ).stream().collect(Collectors.toMap(
                    map -> map.get("dev_name").toString(),
                    map -> ((Number) map.get("count")).longValue()
            ));
            dashboardLogs.setDevRankList(weekDevRankList);

        } else if (type == 2) {
            // 查询本年度每月的开门记录总数
            List<FamOpenLogTimeCount> monthLogs = famOpenLogTimeService.list(
                    new QueryWrapper<FamOpenLogTimeCount>()
                            .select("time", "SUM(count) as count")
                            .likeRight("sys_org_code", orgCode)
                            .likeRight("time", currentYear)
                            .groupBy("SUBSTRING(time, 1, 6)")
            );

            List<Long> monthlyList = new ArrayList<>(Collections.nCopies(12, 0L));
            for (FamOpenLogTimeCount monthLog : monthLogs) {
                String time = monthLog.getTime();
                int month = Integer.parseInt(time.substring(4, 6)) - 1;
                monthlyList.set(month, monthLog.getCount().longValue());
            }
            dashboardLogs.setLogsList(monthlyList);


            List<FamOpenLogDevCount> monthDevRankList = famOpenLogDevService.list(
                    new QueryWrapper<FamOpenLogDevCount>()
                            .select("dev_name", "SUM(count) as count")
                            .likeRight("sys_org_code", orgCode)
                            .eq("time", currentMonth)
                            .groupBy("dev_name")
                            .orderByDesc("SUM(count)")
            );

            Map<String, Long> monthDevRankMap = new LinkedHashMap<>();

            monthDevRankList.stream()
                    .sorted((a, b) -> b.getCount().compareTo(a.getCount()))
                    .forEach(devCount -> monthDevRankMap.put(devCount.getDevName(), devCount.getCount().longValue()));

            dashboardLogs.setDevRankList(monthDevRankMap);

        } else if (type == 3) {
            // 获取当前年份
            int currentYearInt = LocalDate.now().getYear();

            String startYear = String.valueOf(currentYearInt - 4);

            List<FamOpenLogTimeCount> yearLogs = famOpenLogTimeService.list(
                    new QueryWrapper<FamOpenLogTimeCount>()
                            .select("SUBSTRING(time, 1, 4) as time", "SUM(count) as count")
                            .likeRight("sys_org_code", orgCode)
                            .ge("time", startYear)
                            .groupBy("SUBSTRING(time, 1, 4)")
            );

            List<Long> yearlyList = new ArrayList<>(Collections.nCopies(5, 0L));
            for (FamOpenLogTimeCount yearLog : yearLogs) {
                int year = Integer.parseInt(yearLog.getTime());
                int index = year - (currentYearInt - 4);
                if (index >= 0 && index < 5) {
                    yearlyList.set(index, yearLog.getCount().longValue());
                }
            }

            dashboardLogs.setLogsList(yearlyList);

            // 查询近五年按设备分组的开门记录总数
            List<FamOpenLogDevCount> yearDevRankList = famOpenLogDevService.list(
                    new QueryWrapper<FamOpenLogDevCount>()
                            .select("dev_name", "SUM(count) as count")
                            .likeRight("sys_org_code", orgCode)
                            .ge("time", startYear)
                            .groupBy("dev_name")
            );

            Map<String, Long> yearDevRankMap = new LinkedHashMap<>();

            yearDevRankList.stream()
                    .sorted((a, b) -> b.getCount().compareTo(a.getCount()))
                    .forEach(devCount -> yearDevRankMap.put(devCount.getDevName(), devCount.getCount().longValue()));

            dashboardLogs.setDevRankList(yearDevRankMap);
        }

        return Result.OK(dashboardLogs);
    }


    /**
     * 首页-历史记录
     *
     * @return
     */
    @ApiOperation(value = "大屏-历史记录", notes = "大屏-历史记录")
    @GetMapping(value = "/getAccessLog")
    public Result<?> getAccessLog(@RequestParam(value = "floor", defaultValue = "1") Integer floor) {
        List<DashboardAccessLogs> accessLogList = new ArrayList<>();

        List<FamDev> famDev = famDevService.list(new QueryWrapper<FamDev>().eq("floor", floor));
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneWeekAgo = now.minusWeeks(1);

        List<String> devIds = famDev.stream()
                .map(FamDev::getId)
                .collect(Collectors.toList());

        if (!devIds.isEmpty()) {
            List<FamOpenLog> weekDevCountList = famOpenLogService.list(new QueryWrapper<FamOpenLog>().between(
                    "create_time", oneWeekAgo, now).in("dev_id", devIds));
            List<FamOpenRemoteLog> weekRemoteCountList =
                    famOpenRemoteLogService.list(new QueryWrapper<FamOpenRemoteLog>().between("create_time",
                            oneWeekAgo, now).in("dev_id", devIds));


            for (FamOpenLog famOpenLog : weekDevCountList) {
                DashboardAccessLogs accessLogs = new DashboardAccessLogs();
                accessLogs.setType(famOpenLog.getOpenType());
                Optional<FamDev> optionalDev = famDev.stream()
                        .filter(dev -> dev.getId().equals(famOpenLog.getDevId()))
                        .findFirst();
                if (optionalDev.isPresent()) {
                    accessLogs.setLocation(optionalDev.get().getLocation());
                } else {
                    accessLogs.setLocation("未知位置");
                }
                accessLogs.setCreateTime(famOpenLog.getCreateTime());
                accessLogs.setDevName(famOpenLog.getDevName());
                accessLogs.setUserName(famOpenLog.getUserName());
                accessLogList.add(accessLogs);
            }

            for (FamOpenRemoteLog famOpenRemoteLog : weekRemoteCountList) {
                DashboardAccessLogs accessLogs = new DashboardAccessLogs();
                accessLogs.setType("0");
                Optional<FamDev> optionalDev = famDev.stream()
                        .filter(dev -> dev.getId().equals(famOpenRemoteLog.getDevId()))
                        .findFirst();
                if (optionalDev.isPresent()) {
                    accessLogs.setLocation(optionalDev.get().getLocation());
                } else {
                    accessLogs.setLocation("未知位置");
                }
                accessLogs.setCreateTime(famOpenRemoteLog.getCreateTime());
                accessLogs.setDevName(famOpenRemoteLog.getDevName());
                accessLogs.setUserName(famOpenRemoteLog.getUserName());
                accessLogList.add(accessLogs);
            }
        }

        // 按时间倒序排序
        accessLogList.sort(Comparator.comparing(DashboardAccessLogs::getCreateTime).reversed());
        return Result.OK(accessLogList);
    }
}
