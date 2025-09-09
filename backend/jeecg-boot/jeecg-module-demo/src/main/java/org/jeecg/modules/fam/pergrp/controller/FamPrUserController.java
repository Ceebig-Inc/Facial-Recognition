package org.jeecg.modules.fam.pergrp.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.fam.dev.entity.FamDev;
import org.jeecg.modules.fam.dev.service.IFamDevService;
import org.jeecg.modules.fam.pergrp.entity.FamPermissionGrp;
import org.jeecg.modules.fam.pergrp.entity.FamPrDev;
import org.jeecg.modules.fam.pergrp.entity.FamPrUser;
import org.jeecg.modules.fam.pergrp.service.IFamPermissionGrpService;
import org.jeecg.modules.fam.pergrp.service.IFamPrDevService;
import org.jeecg.modules.fam.pergrp.service.IFamPrUserService;
import org.jeecg.modules.fam.pergrp.vo.FamPrUserSeVo;
import org.jeecg.modules.fam.pergrp.vo.PrDev2GrpVO;
import org.jeecg.modules.fam.pergrp.vo.PrGrp2DevVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description: fam_pr_user
 * @Author: On1on
 * @Date: 2024-09-18
 * @Version: V1.0
 */
@Api(tags = "fam_pr_user")
@RestController
@RequestMapping("/pergrp/famPrUser")
@Slf4j
public class FamPrUserController extends JeecgController<FamPrUser, IFamPrUserService> {

    @Autowired
    private IFamPermissionGrpService prGrpService;
    @Autowired
    private IFamDevService devService;
    @Autowired
    private IFamPrUserService famPrUserService;
    @Autowired
    private IFamPrDevService famPrDevService;

    /**
     * 分页列表查询
     *
     * @param famPrUser
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "fam_pr_user-分页列表查询")
    @ApiOperation(value = "fam_pr_user-分页列表查询", notes = "fam_pr_user-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<FamPrUser>> queryPageList(FamPrUser famPrUser,
                                                  @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                  @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                  HttpServletRequest req) {
        QueryWrapper<FamPrUser> queryWrapper = QueryGenerator.initQueryWrapper(famPrUser, req.getParameterMap());
        Page<FamPrUser> page = new Page<FamPrUser>(pageNo, pageSize);
        IPage<FamPrUser> pageList = famPrUserService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param famPrUser
     * @return
     */
    @AutoLog(value = "fam_pr_user-添加")
    @ApiOperation(value = "fam_pr_user-添加", notes = "fam_pr_user-添加")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_pr_user:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody FamPrUser famPrUser) {
        famPrUserService.save(famPrUser);
        return Result.OK("Success!");
    }

    /**
     * 编辑
     *
     * @param famPrUser
     * @return
     */
    @AutoLog(value = "fam_pr_user-编辑")
    @ApiOperation(value = "fam_pr_user-编辑", notes = "fam_pr_user-编辑")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_pr_user:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody FamPrUser famPrUser) {
        famPrUserService.updateById(famPrUser);
        return Result.OK("Success!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "fam_pr_user-通过id删除")
    @ApiOperation(value = "fam_pr_user-通过id删除", notes = "fam_pr_user-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_pr_user:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        famPrUserService.removeById(id);
        return Result.OK("Success!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "fam_pr_user-批量删除")
    @ApiOperation(value = "fam_pr_user-批量删除", notes = "fam_pr_user-批量删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_pr_user:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.famPrUserService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("Batch deletion successful!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "fam_pr_user-通过id查询")
    @ApiOperation(value = "fam_pr_user-通过id查询", notes = "fam_pr_user-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<FamPrUser> queryById(@RequestParam(name = "id", required = true) String id) {
        FamPrUser famPrUser = famPrUserService.getById(id);
        if (famPrUser == null) {
            return Result.error("No corresponding data found.");
        }
        return Result.OK(famPrUser);
    }

    /**
     * 通过UserId查询
     *
     * @param userId
     * @return
     */
    //@AutoLog(value = "fam_pr_user-通过id查询")
    @ApiOperation(value = "fam_pr_user-通过id查询", notes = "fam_pr_user-通过id查询")
    @GetMapping(value = "/queryByUserId")
    public Result<FamPrUserSeVo> queryByUserId(@RequestParam(name = "userId", required = true) String userId) {
        if (userId.contains(",")) {
            // TODO 暂不支持查询多人
            return Result.error("Not supported for multiple users.");
        }
        // 获取用户所有权限-组
        List<FamPrUser> prUsers = famPrUserService.list(new LambdaQueryWrapper<FamPrUser>().eq(FamPrUser::getUserId,
                userId));
        if (prUsers == null || prUsers.isEmpty()) {
            return Result.error("No relevant data found.");
        }
        FamPrUserSeVo seVo = new FamPrUserSeVo();
        List<String> prIds = prUsers.stream().map(FamPrUser::getPrId).distinct().collect(Collectors.toList());
        Map<String, FamPermissionGrp> prMap =
                prGrpService.listByIds(prIds).stream().collect(Collectors.toMap(FamPermissionGrp::getId,
                        Function.identity()));

        // 获取用户所有权限-设备
        List<FamPrDev> prDevs = famPrDevService.list(new LambdaQueryWrapper<FamPrDev>().in(FamPrDev::getPrId, prIds));
        Map<String, List<FamPrDev>> prDevMap = prDevs.stream().collect(Collectors.groupingBy(FamPrDev::getPrId));
        List<String> dIds = prDevs.stream().map(FamPrDev::getDevId).distinct().collect(Collectors.toList());
        Map<String, FamDev> devMap = devService.listByIds(dIds).stream().collect(Collectors.toMap(FamDev::getId,
                Function.identity()));

        ArrayList<PrGrp2DevVO> grpVOS = new ArrayList<>();
        ArrayList<PrDev2GrpVO> devVOS = new ArrayList<>();
        for (String prId : prIds) {
            FamPermissionGrp entity = prMap.get(prId);
            PrGrp2DevVO vo = new PrGrp2DevVO();
            BeanUtils.copyProperties(entity, vo);
            ArrayList<String> devNameList = new ArrayList<>();
            for (FamPrDev famPrDev : prDevMap.get(prId)) {
                devNameList.add(devMap.get(famPrDev.getDevId()).getName());
            }
            vo.setDevNameList(devNameList);
            vo.setNormalPlan(getNormalPlan(entity));
            vo.setHolidayPlan(getHolidayPlan(entity));
            grpVOS.add(vo);
        }
        Map<String, List<FamPrDev>> prGrpMap = prDevs.stream().collect(Collectors.groupingBy(FamPrDev::getDevId));
        for (String devId : dIds) {
            PrDev2GrpVO vo = new PrDev2GrpVO();
            BeanUtils.copyProperties(devMap.get(devId), vo);
            for (FamPrDev famPrDev : prDevs) {
                if (famPrDev.getDevId().contentEquals(devId)) {
                    FamPermissionGrp pg = prMap.get(famPrDev.getPrId());
                    String normalPlan = vo.getNormalPlan();
                    if (StringUtils.hasText(normalPlan)) {
                        normalPlan += ";";
                    } else {
                        normalPlan = "";
                    }
                    normalPlan += getNormalPlan(pg);
                    vo.setNormalPlan(normalPlan);
                    String holidayPlan = vo.getHolidayPlan();
                    if (StringUtils.hasText(holidayPlan)) {
                        holidayPlan += ";";
                    } else {
                        holidayPlan = "";
                    }
                    holidayPlan += getHolidayPlan(pg);
                    vo.setNormalPlan(normalPlan);
                    vo.setHolidayPlan(holidayPlan);
                }
            }

            devVOS.add(vo);
        }
        seVo.setGrpList(grpVOS);
        seVo.setDevList(devVOS);
        return Result.OK(seVo);
    }

    /**
     * 通过DevId查询
     *
     * @param devId
     * @return
     */
    //@AutoLog(value = "fam_pr_user-通过id查询")
    @ApiOperation(value = "fam_pr_user-通过id查询", notes = "fam_pr_user-通过id查询")
    @GetMapping(value = "/queryUserByDevId")
    public Result<List<String>> queryUserByDevId(@RequestParam(name = "devId", required = true) String devId) {
        if (devId.contains(",")) {
            // TODO 暂不支持查询多设备
            return Result.error("暂不支持查询多设备");
        }
        List<String> prIds =
                famPrDevService.list(new LambdaQueryWrapper<FamPrDev>().eq(FamPrDev::getDevId, devId)).stream()
                .map(FamPrDev::getPrId).distinct().collect(Collectors.toList());
        List<FamPrUser> famPrUsers = famPrUserService.list(new LambdaQueryWrapper<FamPrUser>().in(FamPrUser::getPrId,
                prIds));
        List<String> uIds = famPrUsers.stream().map(FamPrUser::getUserId).distinct().collect(Collectors.toList());
        return Result.OK(uIds);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param famPrUser
     */
    //@RequiresPermissions("org.jeecg.modules.fam:fam_pr_user:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, FamPrUser famPrUser) {
        return super.exportXls(request, famPrUser, FamPrUser.class, "fam_pr_user");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("fam_pr_user:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, FamPrUser.class);
    }

    private String getNormalPlan(FamPermissionGrp grp) {
        String groupWeekDays = grp.getGroupWeekDays();
        String groupPeriodJson = grp.getGroupPeriodList();
        return weekDaysFormat(groupWeekDays) + ":" + (grp.getGroupType() == 1 ? timeJsonFormat(groupPeriodJson) :
                "All day");
    }

    private String getHolidayPlan(FamPermissionGrp grp) {
        switch (grp.getHolidayType()) {
            case 0:
                return "Same as usual";
            case 1:
                return timeJsonFormat(grp.getHolidayPeriodList());
            case 99:
                return "Prohibited access";
            default:
                return "";
        }
    }

    private String weekDaysFormat(String weekDays) {
        String[] week = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        StringBuilder dayStr = new StringBuilder();
        int[] days = Arrays.stream(weekDays.split(",")).mapToInt(Integer::parseInt).toArray();
        if (days.length == 1) {
            return week[days[0]];
        }
        Arrays.sort(days);
        if (days.length > (days[days.length - 1] - days[0])) {
            return week[0] + "~" + week[days.length - 1];
        } else {
            for (int day : days) {
                dayStr.append(week[day - 1]).append(",");
            }
        }
        return dayStr.deleteCharAt(dayStr.length() - 1).toString();
    }

    private String timeJsonFormat(String timesJson) {
        if (!StringUtils.hasText(timesJson)) return "";
        JSONArray jsonArray = JSON.parseArray(timesJson);
        StringBuilder timeStr = new StringBuilder();
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject jo = jsonArray.getJSONObject(i);
            String st = jo.getString("st");
            String et = jo.getString("et");
            if (i != 0) {
                timeStr.append(",");
            }
            timeStr.append(st).append("~").append(et);
        }
        return timeStr.toString();
    }

}
