package org.jeecg.modules.fam.dev.controller;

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
import org.jeecg.modules.fam.dev.vo.FamDevVO;
import org.jeecg.modules.utils.AppendStarUtils;
import org.jeecg.modules.utils.MoredianRequestUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * @Description: fam_dev
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Api(tags = "fam_dev")
@RestController
@RequestMapping("/dev/famDev")
@Slf4j
public class FamDevController extends JeecgController<FamDev, IFamDevService> {
    @Autowired
    private IFamDevService famDevService;

    /**
     * 分页列表查询
     *
     * @param famDev
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "fam_dev-分页列表查询")
    @ApiOperation(value = "fam_dev-分页列表查询", notes = "fam_dev-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<FamDevVO>> queryPageList(FamDev famDev,
                                                 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                 @RequestParam(name = "isOnline", defaultValue = "0") String isOnline,
                                                 HttpServletRequest req) {
        AppendStarUtils.appendStar(famDev, "name");
        AppendStarUtils.appendStar(famDev, "sn");
        QueryWrapper<FamDev> queryWrapper = QueryGenerator.initQueryWrapper(famDev, req.getParameterMap());
        Page<FamDev> page = new Page<>(pageNo, pageSize);
        queryWrapper.eq("status", "1");
        queryWrapper.orderByDesc("create_time");

        IPage<FamDev> pageList = famDevService.page(page, queryWrapper);

        // 转换为 VO 列表
        IPage<FamDevVO> voPage = pageList.convert(entity -> {
            FamDevVO vo = new FamDevVO();
            BeanUtils.copyProperties(entity, vo);
            if ("1".equals(isOnline)) {
                int status = MoredianRequestUtils.getDeviceStatus(entity.getId());
                vo.setStatus(String.valueOf(status));
            }
            return vo;
        });

        return Result.OK(voPage);
    }

    /**
     * 添加
     *
     * @param famDev
     * @return
     */
    @AutoLog(value = "fam_dev-添加")
    @ApiOperation(value = "fam_dev-添加", notes = "fam_dev-添加")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_dev:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody FamDev famDev) {
        famDevService.save(famDev);
        return Result.OK("Success!");
    }

    /**
     * 编辑
     *
     * @param famDev
     * @return
     */
    @AutoLog(value = "fam_dev-编辑")
    @ApiOperation(value = "fam_dev-编辑", notes = "fam_dev-编辑")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_dev:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody FamDev famDev) {
        famDev.setStatus("1");
        famDevService.updateById(famDev);
        return Result.OK("Success!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "fam_dev-通过id删除")
    @ApiOperation(value = "fam_dev-通过id删除", notes = "fam_dev-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_dev:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        famDevService.removeById(id);
        return Result.OK("Batch deletion successful!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "fam_dev-批量删除")
    @ApiOperation(value = "fam_dev-批量删除", notes = "fam_dev-批量删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_dev:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.famDevService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("Batch deletion successful!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "fam_dev-通过id查询")
    @ApiOperation(value = "fam_dev-通过id查询", notes = "fam_dev-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<FamDevVO> queryById(@RequestParam(name = "id", required = true) String id) {
        FamDev famDev = famDevService.getById(id);
        if (famDev == null) {
            return Result.error("No corresponding data found.");
        }
        FamDevVO vo = new FamDevVO();
        BeanUtils.copyProperties(famDev, vo);
        return Result.OK(vo);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param famDev
     */
    //@RequiresPermissions("org.jeecg.modules.fam:fam_dev:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, FamDev famDev) {
        return super.exportXls(request, famDev, FamDev.class, "fam_dev");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("fam_dev:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, FamDev.class);
    }

}
