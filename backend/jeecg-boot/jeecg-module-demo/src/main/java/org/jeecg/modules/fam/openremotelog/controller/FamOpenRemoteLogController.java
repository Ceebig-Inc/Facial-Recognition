package org.jeecg.modules.fam.openremotelog.controller;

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
import org.jeecg.modules.fam.openremotelog.entity.FamOpenRemoteLog;
import org.jeecg.modules.fam.openremotelog.service.IFamOpenRemoteLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * @Description: fam_open_remote_log
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Api(tags = "fam_open_remote_log")
@RestController
@RequestMapping("/openremotelog/famOpenRemoteLog")
@Slf4j
public class FamOpenRemoteLogController extends JeecgController<FamOpenRemoteLog, IFamOpenRemoteLogService> {
    @Autowired
    private IFamOpenRemoteLogService famOpenRemoteLogService;

    /**
     * 分页列表查询
     *
     * @param famOpenRemoteLog
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "fam_open_remote_log-分页列表查询")
    @ApiOperation(value = "fam_open_remote_log-分页列表查询", notes = "fam_open_remote_log-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<FamOpenRemoteLog>> queryPageList(FamOpenRemoteLog famOpenRemoteLog,
                                                         @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                         @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                         HttpServletRequest req) {
        QueryWrapper<FamOpenRemoteLog> queryWrapper = QueryGenerator.initQueryWrapper(famOpenRemoteLog,
                req.getParameterMap());
        queryWrapper.exists(
                "SELECT 1 FROM fam_dev WHERE fam_dev.id = fam_open_remote_log.dev_id AND fam_dev.status = 1"
        );
        Page<FamOpenRemoteLog> page = new Page<FamOpenRemoteLog>(pageNo, pageSize);
        IPage<FamOpenRemoteLog> pageList = famOpenRemoteLogService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param famOpenRemoteLog
     * @return
     */
    @AutoLog(value = "fam_open_remote_log-添加")
    @ApiOperation(value = "fam_open_remote_log-添加", notes = "fam_open_remote_log-添加")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_open_remote_log:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody FamOpenRemoteLog famOpenRemoteLog) {
        famOpenRemoteLogService.save(famOpenRemoteLog);
        return Result.OK("Success!");
    }

    /**
     * 编辑
     *
     * @param famOpenRemoteLog
     * @return
     */
    @AutoLog(value = "fam_open_remote_log-编辑")
    @ApiOperation(value = "fam_open_remote_log-编辑", notes = "fam_open_remote_log-编辑")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_open_remote_log:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody FamOpenRemoteLog famOpenRemoteLog) {
        famOpenRemoteLogService.updateById(famOpenRemoteLog);
        return Result.OK("Success!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "fam_open_remote_log-通过id删除")
    @ApiOperation(value = "fam_open_remote_log-通过id删除", notes = "fam_open_remote_log-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_open_remote_log:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        famOpenRemoteLogService.removeById(id);
        return Result.OK("Success!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "fam_open_remote_log-批量删除")
    @ApiOperation(value = "fam_open_remote_log-批量删除", notes = "fam_open_remote_log-批量删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_open_remote_log:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.famOpenRemoteLogService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("Batch deletion successful!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "fam_open_remote_log-通过id查询")
    @ApiOperation(value = "fam_open_remote_log-通过id查询", notes = "fam_open_remote_log-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<FamOpenRemoteLog> queryById(@RequestParam(name = "id", required = true) String id) {
        FamOpenRemoteLog famOpenRemoteLog = famOpenRemoteLogService.getById(id);
        if (famOpenRemoteLog == null) {
            return Result.error("No corresponding data found.");
        }
        return Result.OK(famOpenRemoteLog);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param famOpenRemoteLog
     */
    //@RequiresPermissions("org.jeecg.modules.fam:fam_open_remote_log:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, FamOpenRemoteLog famOpenRemoteLog) {
        return super.exportXls(request, famOpenRemoteLog, FamOpenRemoteLog.class, "fam_open_remote_log");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("fam_open_remote_log:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, FamOpenRemoteLog.class);
    }

}
