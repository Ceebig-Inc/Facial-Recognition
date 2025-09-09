package org.jeecg.modules.fam.pergrp.controller;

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
import org.jeecg.modules.fam.pergrp.entity.FamPermissionGrp;
import org.jeecg.modules.fam.pergrp.service.IFamPermissionGrpService;
import org.jeecg.modules.fam.pergrp.vo.FamPermissionGrpVO;
import org.jeecg.modules.utils.AppendStarUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * @Description: fam_permission_grp
 * @Author: On1on
 * @Date: 2024-09-18
 * @Version: V1.0
 */
@Api(tags = "fam_permission_grp")
@RestController
@RequestMapping("/pergrp/famPermissionGrp")
@Slf4j
public class FamPermissionGrpController extends JeecgController<FamPermissionGrp, IFamPermissionGrpService> {
    private static final String IDS_DELIMITER = ",";
    private static final String PERSON_TYPE_EXTERNAL = "Y";
    @Autowired
    private IFamPermissionGrpService famPermissionGrpService;

    /**
     * 分页列表查询
     *
     * @param famPermissionGrp
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "fam_permission_grp-分页列表查询")
    @ApiOperation(value = "fam_permission_grp-分页列表查询", notes = "fam_permission_grp-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<FamPermissionGrpVO>> queryPageList(FamPermissionGrp famPermissionGrp,
                                                           @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                           @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                           HttpServletRequest req) {
        AppendStarUtils.appendStar(famPermissionGrp, "name");
        QueryWrapper<FamPermissionGrp> queryWrapper = QueryGenerator.initQueryWrapper(famPermissionGrp,
                req.getParameterMap());
        Page<FamPermissionGrp> page = new Page<FamPermissionGrp>(pageNo, pageSize);
        IPage<FamPermissionGrpVO> pageList = famPermissionGrpService.page2All(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param famPermissionGrp
     * @return
     */
    @AutoLog(value = "fam_permission_grp-添加")
    @ApiOperation(value = "fam_permission_grp-添加", notes = "fam_permission_grp-添加")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_permission_grp:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody FamPermissionGrpVO famPermissionGrp) {
        if (PERSON_TYPE_EXTERNAL.equals(famPermissionGrp.getSystemDefault())) {
            QueryWrapper<FamPermissionGrp> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("system_default", PERSON_TYPE_EXTERNAL);
            FamPermissionGrp externalPermissionGrp = famPermissionGrpService.getOne(queryWrapper);
            if (externalPermissionGrp != null && !externalPermissionGrp.getId().equals(famPermissionGrp.getId())) {
                return Result.error("The system can only have one default permission group!！");
            }
        }
        famPermissionGrpService.save2All(famPermissionGrp);
        return Result.OK("Success!");
    }

    /**
     * 编辑
     *
     * @param famPermissionGrp
     * @return
     */
    @AutoLog(value = "fam_permission_grp-编辑")
    @ApiOperation(value = "fam_permission_grp-编辑", notes = "fam_permission_grp-编辑")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_permission_grp:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody FamPermissionGrpVO famPermissionGrp) {
        if (PERSON_TYPE_EXTERNAL.equals(famPermissionGrp.getSystemDefault())) {
            QueryWrapper<FamPermissionGrp> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("system_default", PERSON_TYPE_EXTERNAL);
            FamPermissionGrp externalPermissionGrp = famPermissionGrpService.getOne(queryWrapper);
            if (externalPermissionGrp != null && !externalPermissionGrp.getId().equals(famPermissionGrp.getId())) {
                return Result.error("There can only be one system default permission group!");
            }
        }
        famPermissionGrpService.updateById2All(famPermissionGrp);
        return Result.OK("Success!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "fam_permission_grp-通过id删除")
    @ApiOperation(value = "fam_permission_grp-通过id删除", notes = "fam_permission_grp-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_permission_grp:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        famPermissionGrpService.removeById2All(id);
        return Result.OK("Success!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "fam_permission_grp-批量删除")
    @ApiOperation(value = "fam_permission_grp-批量删除", notes = "fam_permission_grp-批量删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_permission_grp:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.famPermissionGrpService.removeByIds2All(Arrays.asList(ids.split(IDS_DELIMITER)));
        return Result.OK("Batch deletion successful!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "fam_permission_grp-通过id查询")
    @ApiOperation(value = "fam_permission_grp-通过id查询", notes = "fam_permission_grp-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<FamPermissionGrp> queryById(@RequestParam(name = "id", required = true) String id) {
        FamPermissionGrp famPermissionGrp = famPermissionGrpService.getById(id);
        if (famPermissionGrp == null) {
            return Result.error("No corresponding data found.");
        }
        return Result.OK(famPermissionGrp);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param famPermissionGrp
     */
    //@RequiresPermissions("org.jeecg.modules.fam:fam_permission_grp:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, FamPermissionGrp famPermissionGrp) {
        return super.exportXls(request, famPermissionGrp, FamPermissionGrp.class, "fam_permission_grp");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("fam_permission_grp:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, FamPermissionGrp.class);
    }

}
