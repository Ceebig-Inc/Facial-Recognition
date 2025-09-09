package org.jeecg.modules.fam.devcfg.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.fam.brand.service.IFamBrandService;
import org.jeecg.modules.fam.dev.service.IFamDevService;
import org.jeecg.modules.fam.devcfg.entity.FamDevCfgMse675c;
import org.jeecg.modules.fam.devcfg.entity.FamDevConnectMse675c;
import org.jeecg.modules.fam.devcfg.entity.FamDevNetwork;
import org.jeecg.modules.fam.devcfg.service.IFamDevCfgMse675cService;
import org.jeecg.modules.fam.devcfg.service.IFamDevConnectMse675cService;
import org.jeecg.modules.fam.openremotelog.entity.FamOpenRemoteLog;
import org.jeecg.modules.fam.openremotelog.service.IFamOpenRemoteLogService;
import org.jeecg.modules.utils.MoredianRequestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * @Description: fam_dev_cfg_mse675c
 * @Author: On1on
 * @Date: 2024-09-19
 * @Version: V1.0
 */
@Api(tags = "fam_dev_cfg_mse675c")
@RestController
@RequestMapping("/devConfig/famDevCfgMse675c")
@Slf4j
public class FamDevCfgMse675cController extends JeecgController<FamDevCfgMse675c, IFamDevCfgMse675cService> {
    @Autowired
    private IFamDevCfgMse675cService famDevCfgMse675cService;
    @Autowired
    private IFamDevConnectMse675cService famDevConnectService;
    @Autowired
    private IFamOpenRemoteLogService famOpenRemoteLogService;
    @Autowired
    private IFamDevService famDevService;
    @Autowired
    private IFamBrandService famBrandService;
    @Value("${Moredian.activateDomain}")
    private String activateDomain;
    @Value("${Moredian.dev}")
    private String dev;

    /**
     * 分页列表查询
     *
     * @param famDevCfgMse675c
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "fam_dev_cfg_mse675c-分页列表查询")
    @ApiOperation(value = "fam_dev_cfg_mse675c-分页列表查询", notes = "fam_dev_cfg_mse675c-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<FamDevCfgMse675c>> queryPageList(FamDevCfgMse675c famDevCfgMse675c,
                                                         @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                         @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                         HttpServletRequest req) {
        QueryWrapper<FamDevCfgMse675c> queryWrapper = QueryGenerator.initQueryWrapper(famDevCfgMse675c,
                req.getParameterMap());
        Page<FamDevCfgMse675c> page = new Page<FamDevCfgMse675c>(pageNo, pageSize);
        IPage<FamDevCfgMse675c> pageList = famDevCfgMse675cService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param famDevCfgMse675c
     * @return
     */
    @AutoLog(value = "fam_dev_cfg_mse675c-添加")
    @ApiOperation(value = "fam_dev_cfg_mse675c-添加", notes = "fam_dev_cfg_mse675c-添加")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_dev_cfg_mse675c:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody FamDevCfgMse675c famDevCfgMse675c) {
        famDevCfgMse675cService.save(famDevCfgMse675c);
        return Result.OK("Success!");
    }

    /**
     * 编辑
     *
     * @param famDevCfgMse675c
     * @return
     */
    @AutoLog(value = "fam_dev_cfg_mse675c-编辑")
    @ApiOperation(value = "fam_dev_cfg_mse675c-编辑", notes = "fam_dev_cfg_mse675c-编辑")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_dev_cfg_mse675c:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody FamDevCfgMse675c famDevCfgMse675c) {
        famDevCfgMse675cService.updateById(famDevCfgMse675c);
        return Result.OK("Success!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "fam_dev_cfg_mse675c-通过id删除")
    @ApiOperation(value = "fam_dev_cfg_mse675c-通过id删除", notes = "fam_dev_cfg_mse675c-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_dev_cfg_mse675c:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        famDevCfgMse675cService.removeById(id);
        return Result.OK("Batch deletion successful!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "fam_dev_cfg_mse675c-批量删除")
    @ApiOperation(value = "fam_dev_cfg_mse675c-批量删除", notes = "fam_dev_cfg_mse675c-批量删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_dev_cfg_mse675c:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.famDevCfgMse675cService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("Batch deletion successful!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "fam_dev_cfg_mse675c-通过id查询")
    @ApiOperation(value = "fam_dev_cfg_mse675c-通过id查询", notes = "fam_dev_cfg_mse675c-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<FamDevCfgMse675c> queryById(@RequestParam(name = "id", required = true) String id) {
        FamDevCfgMse675c famDevCfgMse675c = famDevCfgMse675cService.getById(id);
        if (famDevCfgMse675c == null) {
            return Result.error("No corresponding data found.");
        }
        return Result.OK(famDevCfgMse675c);
    }

    /**
     * 通过devId查询
     *
     * @param devId
     * @return
     */
    //@AutoLog(value = "fam_dev_cfg_mse675c-通过id查询")
    @ApiOperation(value = "fam_dev_cfg_mse675c-通过id查询", notes = "fam_dev_cfg_mse675c-通过id查询")
    @GetMapping(value = "/queryByDevId")
    public Result<FamDevCfgMse675c> queryByDevId(@RequestParam(name = "devId", required = true) String devId) {
        FamDevCfgMse675c famDevCfgMse675c =
                famDevCfgMse675cService.getOne(new LambdaQueryWrapper<FamDevCfgMse675c>().eq(FamDevCfgMse675c::getDevId, devId));
        if (famDevCfgMse675c == null) {
            return Result.error("No corresponding data found.");
        }
        return Result.OK(famDevCfgMse675c);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param famDevCfgMse675c
     */
    //@RequiresPermissions("org.jeecg.modules.fam:fam_dev_cfg_mse675c:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, FamDevCfgMse675c famDevCfgMse675c) {
        return super.exportXls(request, famDevCfgMse675c, FamDevCfgMse675c.class, "fam_dev_cfg_mse675c");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("fam_dev_cfg_mse675c:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, FamDevCfgMse675c.class);
    }

    /**
     * mse675c远程开门
     *
     * @param devId
     * @return
     */
    @ApiOperation(value = "fam_dev_cfg_mse675c-通过id查询", notes = "fam_dev_cfg_mse675c-通过id查询")
    @GetMapping(value = "/remoteOpenDoor")
    public Result<FamDevCfgMse675c> remoteOpenDoor(@RequestParam(name = "devId", required = true) String devId) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        MoredianRequestUtils.remoteOpenDoor(Long.parseLong("1829167730314444800"), Long.parseLong(devId));
        FamOpenRemoteLog famOpenRemoteLog = new FamOpenRemoteLog();
        famOpenRemoteLog.setUserId(user.getId());
        famOpenRemoteLog.setUserName(user.getRealname());
        famOpenRemoteLog.setAccount(user.getUsername());
        famOpenRemoteLog.setDevId(devId);
        famOpenRemoteLog.setDevName(famDevService.getById(devId).getName());
        famOpenRemoteLogService.save(famOpenRemoteLog);
        return Result.OK("Success!");
    }

    /**
     * 生成反扫码
     *
     * @param network
     * @return
     */
    @AutoLog(value = "fam_dev_cfg_mse675c-生成反扫码")
    @ApiOperation(value = "fam_dev_cfg_mse675c-生成反扫码", notes = "fam_dev_cfg_mse675c-生成反扫码")
    @RequestMapping(value = "/setNetwork", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> setNetwork(@RequestBody FamDevNetwork network) {
        Result<String> result = new Result<>();

        if (network == null) {
            result.setMessage("Network configuration cannot be null");
            return result;
        }

        try {
            String qrCodeUrl = MoredianRequestUtils.setNetwork(network, activateDomain);
            String path;
            if ("0".equals(dev)) {
                path = qrCodeUrl.substring(qrCodeUrl.indexOf("/subject"));
            } else {
                path = qrCodeUrl;
            }

            QueryWrapper<FamDevConnectMse675c> queryWrapper = new QueryWrapper<>();
            FamDevConnectMse675c existingRecord = null;

            if (network.getNetworkType() == 2 && network.getWifiInfo() != null) {
                queryWrapper.eq("ssid", network.getWifiInfo().getSsid());
                existingRecord = famDevConnectService.getOne(queryWrapper);
            } else if (network.getNetworkType() == 1 && network.getConnectType() == 2 && network.getCableStatic() != null) {
                queryWrapper.eq("ip", network.getCableStatic().getIp())
                        .eq("gateway", network.getCableStatic().getGateway())
                        .eq("mask", network.getCableStatic().getMask())
                        .eq("dns", network.getCableStatic().getDns());
                existingRecord = famDevConnectService.getOne(queryWrapper);
            }

            FamDevConnectMse675c famDevConnectMse675c = existingRecord != null ? existingRecord :
                    new FamDevConnectMse675c();

            famDevConnectMse675c.setNetworkType(network.getNetworkType());
            famDevConnectMse675c.setConnectType(network.getConnectType());
            famDevConnectMse675c.setQrCode(path);

            if (network.getCableStatic() != null) {
                famDevConnectMse675c.setIp(network.getCableStatic().getIp());
                famDevConnectMse675c.setGateway(network.getCableStatic().getGateway());
                famDevConnectMse675c.setMask(network.getCableStatic().getMask());
                famDevConnectMse675c.setDns(network.getCableStatic().getDns());
            }
            if (network.getWifiInfo() != null) {
                famDevConnectMse675c.setSsid(network.getWifiInfo().getSsid());
                famDevConnectMse675c.setPassword(network.getWifiInfo().getPassword());
            }

            famDevConnectService.saveOrUpdate(famDevConnectMse675c);

            result.setMessage("Success!");
            result.setResult(path);
        } catch (Exception e) {
            result.setMessage("An error occurred: " + e.getMessage());
            // Log the exception
            log.error("Error setting network configuration", e);
        }

        return result;
    }

    /**
     * 分页列表查询
     *
     * @param query
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "fam_dev_cfg_mse675c-分页列表查询")
    @ApiOperation(value = "fam_dev_cfg_mse675c-分页列表查询", notes = "fam_dev_cfg_mse675c-分页列表查询")
    @GetMapping(value = "/queryNetworkList")
    public Result<?> queryPageList(@RequestParam(name = "query") String query,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<FamDevConnectMse675c> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("ssid", query);
        queryWrapper.or();
        queryWrapper.like("ip", query);
        Page<FamDevConnectMse675c> page = new Page<>(pageNo, pageSize);
        IPage<FamDevConnectMse675c> pageList = famDevConnectService.page(page, queryWrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        for (FamDevConnectMse675c famDevConnectMse675c : pageList.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            if (famDevConnectMse675c.getNetworkType() == 2) {
                map.put("name", famDevConnectMse675c.getSsid());
                map.put("data", famDevConnectMse675c);
            } else if (famDevConnectMse675c.getNetworkType() == 1) {
                if (famDevConnectMse675c.getConnectType() == 2) {
                    map.put("name", famDevConnectMse675c.getIp());
                    map.put("data", famDevConnectMse675c);
                }
            }
            result.add(map);
        }
        return Result.OK(result);
    }

}
