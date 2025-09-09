package org.jeecg.modules.fam.pergrp.controller;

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
import org.jeecg.modules.fam.devcfg.service.IFamDevCfgMse675cService;
import org.jeecg.modules.fam.pergrp.entity.FamPrDev;
import org.jeecg.modules.fam.pergrp.service.IFamPrDevService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

/**
 * @Description: fam_pr_dev
 * @Author: On1on
 * @Date: 2024-09-18
 * @Version: V1.0
 */
@Api(tags = "fam_pr_dev")
@RestController
@RequestMapping("/pergrp/famPrDev")
@Slf4j
public class FamPrDevController extends JeecgController<FamPrDev, IFamPrDevService> {
    @Autowired
    private IFamPrDevService famPrDevService;
    @Autowired
    private IFamDevCfgMse675cService famDevCfgMse675cService;

    /**
     * 分页列表查询
     *
     * @param famPrDev
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "fam_pr_dev-分页列表查询")
    @ApiOperation(value = "fam_pr_dev-分页列表查询", notes = "fam_pr_dev-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<FamPrDev>> queryPageList(FamPrDev famPrDev,
                                                 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                 HttpServletRequest req) {
        QueryWrapper<FamPrDev> queryWrapper = QueryGenerator.initQueryWrapper(famPrDev, req.getParameterMap());
        Page<FamPrDev> page = new Page<FamPrDev>(pageNo, pageSize);
        IPage<FamPrDev> pageList = famPrDevService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param famPrDev
     * @return
     */
    @AutoLog(value = "fam_pr_dev-添加")
    @ApiOperation(value = "fam_pr_dev-添加", notes = "fam_pr_dev-添加")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_pr_dev:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody FamPrDev famPrDev) {
        famPrDevService.save(famPrDev);
        return Result.OK("Success!");
    }

    /**
     * 编辑
     *
     * @param famPrDev
     * @return
     */
    @AutoLog(value = "fam_pr_dev-编辑")
    @ApiOperation(value = "fam_pr_dev-编辑", notes = "fam_pr_dev-编辑")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_pr_dev:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody FamPrDev famPrDev) {
        famPrDevService.updateById(famPrDev);
        return Result.OK("Success!");
    }

    /**
     * 编辑
     *
     * @param famPrDev
     * @return
     */
    @AutoLog(value = "fam_pr_dev-编辑")
    @ApiOperation(value = "fam_pr_dev-编辑", notes = "fam_pr_dev-编辑")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_pr_dev:edit")
    @RequestMapping(value = "/save", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> save(@RequestBody FamPrDev famPrDev) {
        famPrDevService.save2All(famPrDev);
        return Result.OK("Success!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "fam_pr_dev-通过id删除")
    @ApiOperation(value = "fam_pr_dev-通过id删除", notes = "fam_pr_dev-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_pr_dev:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        famPrDevService.removeById(id);
        return Result.OK("Success!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "fam_pr_dev-批量删除")
    @ApiOperation(value = "fam_pr_dev-批量删除", notes = "fam_pr_dev-批量删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_pr_dev:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.famPrDevService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("Batch deletion successful!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "fam_pr_dev-通过id查询")
    @ApiOperation(value = "fam_pr_dev-通过id查询", notes = "fam_pr_dev-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<FamPrDev> queryById(@RequestParam(name = "id", required = true) String id) {
        FamPrDev famPrDev = famPrDevService.getById(id);
        if (famPrDev == null) {
            return Result.error("No corresponding data found.");
        }
        return Result.OK(famPrDev);
    }

    /**
     * 通过devId查询
     *
     * @param devId
     * @return
     */
    //@AutoLog(value = "fam_pr_dev-通过id查询")
    @ApiOperation(value = "fam_pr_dev-通过id查询", notes = "fam_pr_dev-通过id查询")
    @GetMapping(value = "/queryByDevId")
    public Result<List<FamPrDev>> queryByDevId(@RequestParam(name = "devId", required = true) String devId) {
        List<FamPrDev> list = famPrDevService.list(new LambdaQueryWrapper<FamPrDev>().eq(FamPrDev::getDevId, devId));
        return Result.OK(list);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param famPrDev
     */
    //@RequiresPermissions("org.jeecg.modules.fam:fam_pr_dev:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, FamPrDev famPrDev) {
        return super.exportXls(request, famPrDev, FamPrDev.class, "fam_pr_dev");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("fam_pr_dev:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, FamPrDev.class);
    }

}
