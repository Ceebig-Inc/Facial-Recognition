package org.jeecg.modules.fam.zkteco.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.fam.brand.entity.FamBrand;
import org.jeecg.modules.fam.brand.service.IFamBrandService;
import org.jeecg.modules.fam.dev.entity.FamDev;
import org.jeecg.modules.fam.dev.service.IFamDevService;
import org.jeecg.modules.fam.zkteco.entity.FamZKTeco;
import org.jeecg.modules.fam.zkteco.service.IFamZKTecoService;
import org.jeecg.modules.utils.ZKTecoUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * @Description: fam_zkteco
 * @Author: On1on
 * @Date: 2024-11-04
 */
@Api(tags = "fam_zkteco")
@RestController
@RequestMapping("/iclock")
@Slf4j
public class FamZKTecoController extends JeecgController<FamZKTeco, IFamZKTecoService> {
    @Autowired
    private IFamDevService famDevService;
    @Autowired
    private IFamZKTecoService famZKTecoService;
    @Autowired
    private IFamBrandService famBrandService;
    @Autowired
    private ZKTecoUtils zkTecoUtils;

    /**
     * 信息交互接口
     */
    @AutoLog(value = "zkteco信息交互接口")
    @ApiOperation(value = "zkteco信息交互接口", notes = "zkteco信息交互接口")
    @GetMapping(value = "/cdata")
    public String cdata(String SN, String pushver, String options, HttpServletRequest req) {
        log.info("/cdata SN:{},pushver:{},options:{}", SN, pushver, options);
        FamDev famDev = famDevService.getOne(new QueryWrapper<FamDev>().eq("sn", SN));
        if (famDev == null) {
            return "OK";
        }
        StringBuilder result = new StringBuilder();
        result.append("registry=ok\n");
        result.append("RegistryCode=").append(famDev.getRegistryCode()).append("\n");
        result.append("ServerVersion=3.0.1\n");

        return result.toString();
    }

    /**
     * zkteco注册接口
     */
    @AutoLog(value = "zkteco注册接口")
    @ApiOperation(value = "zkteco注册接口", notes = "zkteco注册接口")
    @PostMapping(value = "/registry")
    public String registry(@RequestParam(name = "SN") String SN,
                           @RequestBody String deviceData) {
        log.info("/registry SN:{},deviceData:{}", SN, deviceData);
        String registryCode;
        try {
            Map<String, String> deviceDataMap = zkTecoUtils.parseStringToMap(deviceData);
            FamBrand famBrand = famBrandService.getOne(new QueryWrapper<FamBrand>().eq("platform_type", 2));
            registryCode = "R" + System.currentTimeMillis();
            FamDev famDev = new FamDev();
            famDev.setName(deviceDataMap.get("DeviceName"));
            // TODO 品牌ID现在是Others
            famDev.setBrandId(famBrand.getId());
            famDev.setType("3");
            famDev.setEntryExitType("1");
            famDev.setSn(SN);
            famDev.setRegistryCode(registryCode);
            famDevService.save(famDev);
        } catch (Exception e) {
            return "RegistryCode=406";
        }
        return "RegistryCode=" + registryCode;
    }

    /**
     * 信息交互接口
     */
    @AutoLog(value = "下载配置参数")
    @ApiOperation(value = "下载配置参数", notes = "下载配置参数")
    @GetMapping(value = "/push")
    public String push(@RequestParam(name = "SN") String SN) {
        log.info("/push SN:{}", SN);
        StringBuilder result = new StringBuilder();
        result.append("ServerVersion=3.0.1\n");
        result.append("ServerName=ADMS\n");
        result.append("PushVersion=3.0.1\n");
        result.append("ErrorDelay=30\n");
        result.append("RequestDelay=5\n");
        result.append("TransTimes=00:0014:00\n");
        result.append("TransInterval=1\n");
        result.append("TransTables=User Transaction\n");
        result.append("Realtime=1\n");
        result.append("SessionID=30BFB04B2C8AECC72C01C03BFD549D15\n");
        result.append("TimeoutSec=10\n");
        return result.toString();
    }

    /**
     * 下载缓存命令
     */
    @AutoLog(value = "下载缓存命令")
    @ApiOperation(value = "下载缓存命令", notes = "下载缓存命令")
    @GetMapping(value = "/getrequest")
    public String getrequest(@RequestParam(name = "SN") String SN) {
        log.info("/getrequest SN:{}", SN);
        StringBuilder commands = new StringBuilder();
        String lineSeparator = "\r\n\r\n";
        List<FamZKTeco> famZKTeco = famZKTecoService.list(new QueryWrapper<FamZKTeco>().eq("sn", SN).or().eq("sn",
                "All").orderByAsc("create_time").last("LIMIT 150"));

        if (famZKTeco == null || famZKTeco.isEmpty()) {
            return "OK";
        }
        for (FamZKTeco zkteco : famZKTeco) {
            commands.append(zkteco.getCmd()).append(lineSeparator);
        }
        // 移除最后的多余换行符（如果存在）
        if (commands.length() > 0 && commands.charAt(commands.length() - 1) == lineSeparator.charAt(0)) {
            commands.deleteCharAt(commands.length() - 1);
        }

        return commands.toString();
    }

    /**
     * 维持心跳
     */
    @AutoLog(value = "维持心跳")
    @ApiOperation(value = "维持心跳", notes = "维持心跳")
    @GetMapping(value = "/ping")
    public String ping(HttpServletRequest req) {
        log.info("/ping");
        log.info("#######请求的URL:{}", req.getServletPath());
        return "OK";
    }

    /**
     * 上传设备参数
     */
    @AutoLog(value = "上传设备参数")
    @ApiOperation(value = "上传设备参数", notes = "上传设备参数")
    @PostMapping(value = "/cdata")
    public String devicecmd(@RequestBody String data, String SN, HttpServletRequest req, String table,
                            String AuthType) {
        log.info("/cdata");
        log.info("上传的表名为：{}", table);
        log.info("设备上传的实时记录为:{}", data);
        log.info("设备SN号为：{}", SN);
        return "OK";
    }

    /**
     * 同步时间
     */
    @AutoLog(value = "维持心跳")
    @ApiOperation(value = "维持心跳", notes = "维持心跳")
    @GetMapping(value = "/rtdata")
    public String rtdata(HttpServletRequest req) {
        log.info("/rtdata");

        int dateTimeInSeconds = zkTecoUtils.encodeDateToTime(new Date());

        // 获取服务器时区信息 (假设服务器时区为+0800)
        String serverTZ = "+0800";

        // 返回格式化的字符串
        return "DateTime=" + dateTimeInSeconds + "," + "ServerTZ=" + serverTZ;
    }


    /**
     * 下载命令回执
     */
    @AutoLog(value = "下载命令回执")
    @ApiOperation(value = "下载命令回执", notes = "下载命令回执")
    @PostMapping(value = "/devicecmd")
    public String devicecmd(@RequestParam(name = "SN") String SN,
                            @RequestBody String dataRecord) {
        log.info("/devicecmd SN:{},dataRecord:{}", SN, dataRecord);
        String lineSeparator = System.lineSeparator();
        String[] commands = dataRecord.split(lineSeparator);
        List<String> cmdIds = new ArrayList<>();

        // 解析每条命令的执行情况
        for (String command : commands) {
            Map<String, String> commandResult = parseCommand(command);
            if (commandResult != null) {
                String returnCode = commandResult.get("Return");
                // 判断执行情况
                Boolean status = evaluateReturnStatus(returnCode);
                if (status) {
                    String cmdId = commandResult.get("ID");
                    cmdIds.add(cmdId);
                }
            }
        }
        famZKTecoService.remove(new QueryWrapper<FamZKTeco>().eq("sn", SN).or().eq("sn", "All").in("cmd_id", cmdIds));
        return "OK";
    }

    /**
     * 解析单条回执命令数据
     */
    private Map<String, String> parseCommand(String command) {
        Map<String, String> commandMap = new HashMap<>();
        String[] params = command.split("&");

        // 解析命令的每个参数字段
        for (String param : params) {
            String[] keyValue = param.split("=");
            if (keyValue.length == 2) {
                commandMap.put(keyValue[0], keyValue[1]);
            }
        }
        // 检查必需的字段
        if (commandMap.containsKey("ID") && commandMap.containsKey("Return") &&
                commandMap.containsKey("CMD")) {
            return commandMap;
        } else {
            return null;
        }
    }

    /**
     * 根据Return值判断执行状态
     */
    private Boolean evaluateReturnStatus(String returnCode) {
        int code = Integer.parseInt(returnCode);
        // 失败
        if (code == -5000) {
            return false; // 已接收待执行
        } else return code >= 0; // 成功
    }

}
