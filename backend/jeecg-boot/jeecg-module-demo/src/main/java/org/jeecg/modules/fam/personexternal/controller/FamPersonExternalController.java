package org.jeecg.modules.fam.personexternal.controller;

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
import org.jeecg.modules.fam.pergrp.entity.FamPrUser;
import org.jeecg.modules.fam.pergrp.service.IFamPrUserService;
import org.jeecg.modules.fam.personexternal.entity.FamPersonExternal;
import org.jeecg.modules.fam.personexternal.service.IFamPersonExternalService;
import org.jeecg.modules.utils.AppendStarUtils;
import org.jeecg.modules.utils.KeyGeneratorUtils;
import org.jeecg.modules.utils.SendGridMailUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: fam_person_external
 * @Author: On1ont
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Api(tags = "fam_person_external")
@RestController
@RequestMapping("/personexternal/famPersonExternal")
@Slf4j
public class FamPersonExternalController extends JeecgController<FamPersonExternal, IFamPersonExternalService> {
    @Autowired
    private IFamPersonExternalService famPersonExternalService;
    @Autowired
    private SendGridMailUtil mailUtil;
    @Autowired
    private IFamPrUserService prUserService;

    private final String PERSON_TYPE_EXTERNAL = "Y";


    /**
     * 分页列表查询
     */
    //@AutoLog(value = "fam_person_external-分页列表查询")
    @ApiOperation(value = "fam_person_external-分页列表查询", notes = "fam_person_external-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<FamPersonExternal>> queryPageList(FamPersonExternal famPersonExternal,
                                                          @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                          @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                          HttpServletRequest req) {

        AppendStarUtils.appendStar(famPersonExternal, "name");
        AppendStarUtils.appendStar(famPersonExternal, "idnum");
        AppendStarUtils.appendStar(famPersonExternal, "phone");

        QueryWrapper<FamPersonExternal> queryWrapper = QueryGenerator.initQueryWrapper(famPersonExternal,
                req.getParameterMap());
        Page<FamPersonExternal> page = new Page<>(pageNo, pageSize);
        IPage<FamPersonExternal> pageList = famPersonExternalService.page(page, queryWrapper);

        // 收集所有 userId
        List<String> userIds = pageList.getRecords().stream()
                .map(FamPersonExternal::getId)
                .collect(Collectors.toList());

        if (!userIds.isEmpty()) {
            // 批量查询权限
            List<FamPrUser> prUsers = prUserService.list(
                    new LambdaQueryWrapper<FamPrUser>()
                            .select(FamPrUser::getUserId, FamPrUser::getPrId)
                            .in(FamPrUser::getUserId, userIds)
                            .eq(FamPrUser::getIsExternal, PERSON_TYPE_EXTERNAL)
            );

            // 按 userId 分组
            Map<String, String> userPermissionsMap = prUsers.stream()
                    .collect(Collectors.groupingBy(
                            FamPrUser::getUserId,
                            Collectors.mapping(FamPrUser::getPrId, Collectors.joining(","))
                    ));

            // 设置权限字段
            pageList.getRecords().forEach(person ->
                    person.setPermissions(userPermissionsMap.getOrDefault(person.getId(), ""))
            );
        }

        return Result.OK(pageList);
    }

    /**
     * 添加
     */
    @AutoLog(value = "fam_person_external-添加")
    @ApiOperation(value = "fam_person_external-添加", notes = "fam_person_external-添加")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_person_external:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody FamPersonExternal famPersonExternal) {
        famPersonExternalService.savePerson(famPersonExternal);
        return Result.OK("Success!");
    }

    /**
     * 编辑
     */
    @AutoLog(value = "fam_person_external-编辑")
    @ApiOperation(value = "fam_person_external-编辑", notes = "fam_person_external-编辑")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_person_external:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody FamPersonExternal famPersonExternal) {
        famPersonExternalService.updatePersonById(famPersonExternal);
        return Result.OK("Success!");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "fam_person_external-通过id删除")
    @ApiOperation(value = "fam_person_external-通过id删除", notes = "fam_person_external-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_person_external:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        famPersonExternalService.removePersonById(id);
        return Result.OK("Success!");
    }

    /**
     * 批量删除
     */
    @AutoLog(value = "fam_person_external-批量删除")
    @ApiOperation(value = "fam_person_external-批量删除", notes = "fam_person_external-批量删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_person_external:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        this.famPersonExternalService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("Batch deletion successful!");
    }

    /**
     * 通过id查询
     */
    //@AutoLog(value = "fam_person_external-通过id查询")
    @ApiOperation(value = "fam_person_external-通过id查询", notes = "fam_person_external-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<FamPersonExternal> queryById(@RequestParam(name = "id") String id) {
        FamPersonExternal famPersonExternal = famPersonExternalService.getById(id);
        if (famPersonExternal == null) {
            return Result.error("No corresponding data found.");
        }
        famPersonExternal.setPermissions(prUserService
                .list(new LambdaQueryWrapper<FamPrUser>()
                        .select(FamPrUser::getPrId)
                        .eq(FamPrUser::getUserId, famPersonExternal.getId())
                        .eq(FamPrUser::getIsExternal, PERSON_TYPE_EXTERNAL))
                .stream()
                .map(FamPrUser::getPrId)
                .collect(Collectors.joining(",")));
        return Result.OK(famPersonExternal);
    }

    /**
     * 编辑
     */
    @AutoLog(value = "二维码生成")
    @ApiOperation(value = "二维码生成", notes = "二维码生成")
    @RequestMapping(value = "/qrCode/generate", method = {RequestMethod.POST})
    public Result<String> generate(@RequestBody FamPersonExternal famPersonExternal) {
        FamPersonExternal existingPerson = famPersonExternalService.getById(famPersonExternal.getId());
        if (existingPerson == null) {
            return Result.error("Person not found.");
        }
        // 生成二维码
        String qrCode = KeyGeneratorUtils.generateRandomHex(16);
        existingPerson.setQrCode(qrCode);
        // 更新二维码到数据库
        famPersonExternalService.updateById(existingPerson);
        return Result.OK(qrCode);
    }

    /**
     * 编辑
     */
    @AutoLog(value = "二维码发送")
    @ApiOperation(value = "二维码发送", notes = "二维码发送")
    @RequestMapping(value = "/qrCode/send", method = {RequestMethod.POST})
    public Result<String> send(@RequestBody FamPersonExternal famPersonExternal) {
        if (famPersonExternal.getQrCode() != null && famPersonExternal.getEmail() != null &&
                !famPersonExternal.getEmail().isEmpty() && !famPersonExternal.getQrCode().isEmpty()) {
            mailUtil.send(famPersonExternal.getEmail(), famPersonExternal.getQrCode(), "qrcode.png");
            return Result.OK("Success!");
        } else {
            return Result.error("Email and QR code cannot be empty!");
        }
    }

    /**
     * 导出excel
     */
    //@RequiresPermissions("org.jeecg.modules.fam:fam_person_external:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, FamPersonExternal famPersonExternal) {
        return super.exportXls(request, famPersonExternal, FamPersonExternal.class, "fam_person_external");
    }

    /**
     * 通过excel导入数据
     */
    //@RequiresPermissions("fam_person_external:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, FamPersonExternal.class);
    }

}
