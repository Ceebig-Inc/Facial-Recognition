package org.jeecg.modules.fam.openlog.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import javassist.expr.NewArray;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;
import org.jeecg.common.api.vo.MoredianResult;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.fam.dev.entity.FamDev;
import org.jeecg.modules.fam.dev.service.IFamDevService;
import org.jeecg.modules.fam.openlog.entity.FamAuthenticationCallBack;
import org.jeecg.modules.fam.openlog.entity.FamOpenLog;
import org.jeecg.modules.fam.openlog.entity.FamOpenLogCallBack;
import org.jeecg.modules.fam.openlog.service.IFamOpenLogDevService;
import org.jeecg.modules.fam.openlog.service.IFamOpenLogService;
import org.jeecg.modules.fam.openlog.service.IFamOpenLogTimeService;
import org.jeecg.modules.fam.personexternal.entity.FamPersonExternal;
import org.jeecg.modules.fam.personexternal.service.IFamPersonExternalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: fam_open_log
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Api(tags = "fam_open_log")
@RestController
@RequestMapping("/openlog/famOpenLog")
@Slf4j
public class FamOpenLogController extends JeecgController<FamOpenLog, IFamOpenLogService> {
    private static final Logger logger = LoggerFactory.getLogger(FamOpenLogController.class);
    @Autowired
    private IFamOpenLogService famOpenLogService;
    @Autowired
    private IFamDevService famDevService;
    @Autowired
    private IFamPersonExternalService famPersonExternalService;
    @Autowired
    private ISysBaseAPI sysBaseAPI;

    @Autowired
    private IFamOpenLogTimeService famOpenLogTimeService;
    @Autowired
    private IFamOpenLogDevService famOpenLogDevService;


    /**
     * 分页列表查询
     *
     * @param famOpenLog
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "fam_open_log-分页列表查询")
    @PermissionData(pageComponent = "fam/openlog/FamOpenLogList")
    @ApiOperation(value = "fam_open_log-分页列表查询", notes = "fam_open_log-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<FamOpenLog>> queryPageList(FamOpenLog famOpenLog,
                                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                   HttpServletRequest req) {
        QueryWrapper<FamOpenLog> queryWrapper = QueryGenerator.initQueryWrapper(famOpenLog, req.getParameterMap());
        queryWrapper.exists(
                "SELECT 1 FROM fam_dev WHERE fam_dev.id = fam_open_log.dev_id AND fam_dev.status = 1"
        );
        Page<FamOpenLog> page = new Page<>(pageNo, pageSize);
        IPage<FamOpenLog> pageList = famOpenLogService.page(page, queryWrapper);

        return Result.OK(pageList);
    }

    /**
     * fam_open_log-添加
     *
     * @param famOpenLogCallBack 回调的请求体数据
     * @param nonce              随机字符串
     * @param timestamp          时间戳（毫秒）
     * @param signVersion        签名版本
     * @param signature          签名值
     * @param orgId              机构 ID
     * @return 处理结果
     */
    @AutoLog(value = "fam_open_log-添加")
    @ApiOperation(value = "fam_open_log-添加", notes = "fam_open_log-添加")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody FamOpenLogCallBack famOpenLogCallBack, @RequestParam String nonce,
                              @RequestParam String timestamp, @RequestParam String signVersion,
                              @RequestParam String signature, @RequestParam String orgId) {
        logger.info("CALLBACK Start");
        logger.info("famOpenLogCallBack: " + JSON.toJSONString(famOpenLogCallBack));
        logger.info("nonce: " + nonce);
        logger.info("timestamp: " + timestamp);
        logger.info("signVersion: " + signVersion);
        logger.info("signature: " + signature);
        logger.info("orgId: " + orgId);

        if ("OPENDOOR_RECORD".equals(famOpenLogCallBack.getCallbackTag())) {
            // 获取回调数据中的 OpenDoorData
            FamOpenLogCallBack.OpenDoorData openDoorData = famOpenLogCallBack.getData();
            logger.info("OpenDoorData: " + JSON.toJSONString(openDoorData));

            // 将 OpenDoorData 中的数据赋值给 FamOpenLog
            FamOpenLog famOpenLog = new FamOpenLog();
            famOpenLog.setUserId(openDoorData.getTpPersonId());
            famOpenLog.setOpenType(String.valueOf(openDoorData.getRecognizeType()));
            FamDev famDev = famDevService.getOne(new QueryWrapper<FamDev>().eq("sn", openDoorData.getDeviceSn()).eq(
                    "status", "1"));
            String deviceName = "";
            if (famDev != null) {
                famOpenLog.setDevId(famDev.getId());
                deviceName = famDev.getName();
                famOpenLog.setDevName(deviceName);
            }
            famOpenLog.setCreateTime(new Date(openDoorData.getRecognizeTime()));
            FamPersonExternal famPersonExternal =
                    famPersonExternalService.getOne(new QueryWrapper<FamPersonExternal>().eq("id",
                            openDoorData.getTpPersonId()));
            String orgCode;
            if (famPersonExternal != null) {
                orgCode = famPersonExternal.getSysOrgCode();
                famOpenLog.setSysOrgCode(famPersonExternal.getSysOrgCode());
                famOpenLog.setUserName(famPersonExternal.getName());
                famOpenLog.setDeptId(famPersonExternal.getSysOrgCode());
                famOpenLog.setAccount(famPersonExternal.getIdnum());
                famOpenLog.setDeptName(famPersonExternal.getOrgName());
                famOpenLog.setCreateBy(famPersonExternal.getCreateBy());
                famOpenLog.setPersonType(3);
            } else {
                LoginUser sysUser = sysBaseAPI.getUserById(openDoorData.getTpPersonId());
                famOpenLog.setCreateBy(sysUser.getUsername());
                orgCode = sysBaseAPI.getParentOrgCodeByUserId(sysUser.getId());
                famOpenLog.setSysOrgCode(orgCode);
                famOpenLog.setUserName(sysUser.getRealname());
                famOpenLog.setAccount(sysUser.getUsername());
                famOpenLog.setDeptId(sysUser.getOrgCode());
                List<String> departNames = sysBaseAPI.getDepartNamesByUsername(sysUser.getUsername());
                if (departNames != null && !departNames.isEmpty()) {
                    String lastDepartName = departNames.get(departNames.size() - 1);
                    famOpenLog.setDeptName(lastDepartName);
                }
                famOpenLog.setPersonType(1);
            }

            // 统计数据 start
            LocalDate currentDate = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMM");
            String formattedDate = currentDate.format(formatter);
            famOpenLogTimeService.updateFamOpenLogTimeCount(orgCode, formattedDate);
            famOpenLogDevService.updateFamOpenLogDevCount(deviceName, orgCode, formattedDate);
            // 统计数据 end

            // 保存日志
            famOpenLogService.save(famOpenLog);
        }

        logger.info("CALLBACK End");

        return Result.OK("Success!");
    }

    /**
     * 第三方鉴权回调
     *
     * @return 处理结果
     */
    @AutoLog(value = "第三方鉴权回调")
    @ApiOperation(value = "第三方鉴权回调", notes = "第三方鉴权回调")
    @PostMapping(value = "/authentication")
    public MoredianResult<?> authentication(HttpServletRequest request) throws IOException {
        logger.info("AUTHENTICATION Start");

        String body = new BufferedReader(new InputStreamReader(request.getInputStream()))
                .lines().collect(Collectors.joining(System.lineSeparator()));

        // 其他参数（signVersion、nonce 等）可以从 request.getParameter() 获取
        String signVersion = request.getParameter("signVersion");
        String nonce = request.getParameter("nonce");
        String orgId = request.getParameter("orgId");
        String deviceSn = request.getParameter("deviceSn");
        String timestamp = request.getParameter("timestamp");
        String sign = request.getParameter("sign");



        // 1. 获取callbackSecretKey（这里需要你根据实际情况获取）
        String callbackSecretKey = getCallbackSecretKey(deviceSn);
        if (callbackSecretKey == null) {
            return MoredianResult.fail("404", "未找到对应的callbackSecretKey");
        }

        try {
            // 2. 计算body的MD5
            String bodyMd5 = DigestUtils.md5Hex(body);
            // 3. 构造签名字符串
            String stringToSign = nonce + orgId + deviceSn + signVersion + timestamp + bodyMd5;
            // 4. 计算HMAC-SHA1签名
            String calculatedSign = encodeBase64(stringToSign, callbackSecretKey);
            // 5. 验证签名
            sign = sign.replace(' ', '+');
            if (!calculatedSign.equals(sign)) {
                logger.error("签名验证失败, 计算签名: {}, 传入签名: {}", calculatedSign, sign);
                return MoredianResult.fail("500", "签名验证失败");
            }
            long longTimestamp = Long.parseLong(timestamp);

             //6. 验证时间戳（可选，防止重放攻击）
            if (System.currentTimeMillis() - longTimestamp > 5 * 60 * 1000) {
                return MoredianResult.fail("500", "请求已过期");
            }
            // 现在 body 就是原始的 JSON 字符串，你可以自己解析
            FamAuthenticationCallBack callBack = new ObjectMapper().readValue(body, FamAuthenticationCallBack.class);
            // 执行业务逻辑
            boolean access = famOpenLogService.hasAccess(callBack.getData().getQrCode(), deviceSn, longTimestamp);

            MoredianResult.Data data = getData(access);
            return MoredianResult.ok(data);
        } catch (Exception e) {
            logger.error("鉴权回调处理异常", e);
            return MoredianResult.fail("500", "处理失败: " + e.getMessage());
        }
    }

    private static MoredianResult.Data getData(boolean access) {
        MoredianResult.Data data = new MoredianResult.Data();
        if (access) {
            data.setIsOpenDoor(1);
            data.setIsAttence(0);
            data.setDisplayContent("Welcome");
            data.setBgColorType(1);
            data.setIsFullName(0);
        } else {
            data.setIsOpenDoor(0);
            data.setIsAttence(0);
            data.setDisplayContent("No entry");
            data.setBgColorType(2);
            data.setIsFullName(0);
        }
        return data;
    }

    private static String encodeBase64(String data, String key) throws Exception{
        Mac mac = getMac(key);
        byte[] bs = mac.doFinal(data.getBytes("UTF-8"));
        return new String(Base64.encodeBase64(bs), "ISO-8859-1");
    }

    private static Mac getMac(String key) throws Exception{
        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA1"));
        return mac;
    }

    // 获取callbackSecretKey（需要你根据实际情况实现）
    private String getCallbackSecretKey(String deviceSn) {
        return famDevService.lambdaQuery()
                .select(FamDev::getSecretKey)
                .eq(FamDev::getSn, deviceSn)
                .eq(FamDev::getStatus, "1")
                .eq(FamDev::getType, "1")
                .eq(FamDev::getModel, "127")
                .oneOpt()
                .map(FamDev::getSecretKey)
                .orElse(null);
    }


    /**
     * 编辑
     *
     * @param famOpenLog
     * @return
     */
    @AutoLog(value = "fam_open_log-编辑")
    @ApiOperation(value = "fam_open_log-编辑", notes = "fam_open_log-编辑")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_open_log:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody FamOpenLog famOpenLog) {
        famOpenLogService.updateById(famOpenLog);
        return Result.OK("Success!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "fam_open_log-通过id删除")
    @ApiOperation(value = "fam_open_log-通过id删除", notes = "fam_open_log-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_open_log:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        famOpenLogService.removeById(id);
        return Result.OK("Success!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "fam_open_log-批量删除")
    @ApiOperation(value = "fam_open_log-批量删除", notes = "fam_open_log-批量删除")
    //@RequiresPermissions("org.jeecg.modules.fam:fam_open_log:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.famOpenLogService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("Batch deletion successful!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "fam_open_log-通过id查询")
    @ApiOperation(value = "fam_open_log-通过id查询", notes = "fam_open_log-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<FamOpenLog> queryById(@RequestParam(name = "id", required = true) String id) {
        FamOpenLog famOpenLog = famOpenLogService.getById(id);
        if (famOpenLog == null) {
            return Result.error("No corresponding data found.");
        }
        return Result.OK(famOpenLog);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param famOpenLog
     */
    //@RequiresPermissions("org.jeecg.modules.fam:fam_open_log:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, FamOpenLog famOpenLog) {
        return super.exportXls(request, famOpenLog, FamOpenLog.class, "fam_open_log");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("fam_open_log:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, FamOpenLog.class);
    }

}
