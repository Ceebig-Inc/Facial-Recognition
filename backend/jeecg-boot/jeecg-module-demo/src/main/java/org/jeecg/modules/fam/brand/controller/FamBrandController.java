package org.jeecg.modules.fam.brand.controller;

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
import org.jeecg.modules.fam.brand.entity.FamBrand;
import org.jeecg.modules.fam.brand.service.IFamBrandService;
import org.jeecg.modules.utils.AppendStarUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

/**
 * @Description: fam_brand
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Api(tags = "fam_brand")
@RestController
@RequestMapping("/brand/famBrand")
@Slf4j
public class FamBrandController extends JeecgController<FamBrand, IFamBrandService> {
    @Autowired
    private IFamBrandService famBrandService;

    /**
     * 分页列表查询
     *
     * @param famBrand
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "fam_brand-分页列表查询")
    @ApiOperation(value = "fam_brand-分页列表查询", notes = "fam_brand-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<FamBrand>> queryPageList(FamBrand famBrand,
                                                 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                 HttpServletRequest req) {
        AppendStarUtils.appendStar(famBrand, "name");
        QueryWrapper<FamBrand> queryWrapper = QueryGenerator.initQueryWrapper(famBrand, req.getParameterMap());
        Page<FamBrand> page = new Page<>(pageNo, pageSize);
        IPage<FamBrand> pageList = famBrandService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param famBrand
     * @return
     */
    @AutoLog(value = "fam_brand-添加")
    @ApiOperation(value = "fam_brand-添加", notes = "fam_brand-添加")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_brand:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody FamBrand famBrand) {
        QueryWrapper<FamBrand> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("platform_type", famBrand.getPlatformType());
        List<FamBrand> list = famBrandService.list(queryWrapper);
        if (!list.isEmpty()) {
            return Result.error("This platform type already exists, please do not add it twice!");
        }
        famBrandService.save(famBrand);
        return Result.OK("Success!");
    }

    /**
     * 编辑
     *
     * @param famBrand
     * @return
     */
    @AutoLog(value = "fam_brand-编辑")
    @ApiOperation(value = "fam_brand-编辑", notes = "fam_brand-编辑")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_brand:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody FamBrand famBrand) {
        QueryWrapper<FamBrand> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("platform_type", famBrand.getPlatformType());
        List<FamBrand> list = famBrandService.list(queryWrapper);
        if (!list.isEmpty() && !list.get(0).getId().equals(famBrand.getId())) {
            return Result.error("This platform type already exists, please do not add it twice!");
        }
        famBrandService.updateById(famBrand);
        return Result.OK("Success!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "fam_brand-通过id删除")
    @ApiOperation(value = "fam_brand-通过id删除", notes = "fam_brand-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_brand:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        famBrandService.removeById(id);
        return Result.OK("Batch deletion successful!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "fam_brand-批量删除")
    @ApiOperation(value = "fam_brand-批量删除", notes = "fam_brand-批量删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_brand:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.famBrandService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("Batch deletion successful!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "fam_brand-通过id查询")
    @ApiOperation(value = "fam_brand-通过id查询", notes = "fam_brand-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<FamBrand> queryById(@RequestParam(name = "id", required = true) String id) {
        FamBrand famBrand = famBrandService.getById(id);
        if (famBrand == null) {
            return Result.error("No corresponding data found.");
        }
        return Result.OK(famBrand);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param famBrand
     */
    //@RequiresPermissions("org.jeecg.modules.fam:fam_brand:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, FamBrand famBrand) {
        return super.exportXls(request, famBrand, FamBrand.class, "fam_brand");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("fam_brand:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, FamBrand.class);
    }

}
