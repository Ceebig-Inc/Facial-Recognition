package org.jeecg.modules.utils;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.util.RestUtil;
import org.jeecg.modules.fam.brand.entity.FamBrand;
import org.jeecg.modules.fam.brand.service.IFamBrandService;
import org.jeecg.modules.fam.dev.entity.FamDev;
import org.jeecg.modules.fam.dev.service.IFamDevService;
import org.jeecg.modules.fam.devcfg.entity.FamDevNetwork;
import org.jeecg.modules.fam.pergrp.entity.MordianPermissionGrp;
import org.jeecg.modules.fam.timezones.entity.FamTimezones;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import javax.annotation.PostConstruct;
import java.io.File;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 魔点设备对接工具类
 * @author: Xavier
 * @Date: 2024年09月12日 19:02
 */
@Component
public class MoredianRequestUtils {
    private static final Logger logger = LoggerFactory.getLogger(MoredianRequestUtils.class);
    @Autowired
    private IFamBrandService famBrandServiceTemp;
    @Autowired
    private IFamDevService famDevService;
    @Value("${Moredian.callback-url}")
    private String callbackUrl;

    private static String baseUrl = "";
    private static String appId = "";
    private static String appKey = "";
    private static String orgId = "";
    private static String orgAuthKey = "";

    private static String appToken = "";
    private static String accessToken = "";

    private static String getLocalAccessToken() {
        if (StringUtils.isEmpty(accessToken)) {
            return getAccessToken();
        } else {
            return accessToken;
        }
    }

    private static String getLocalAppsToken() {
        if (StringUtils.isEmpty(appToken)) {
            return getAppToken();
        } else {
            return appToken;
        }
    }

    @PostConstruct
    public void init() { //程序启动后会自动执行该方法
        logger.info("MoredianRequestUtils init start");
        IFamBrandService famBrandService = famBrandServiceTemp;
        logger.info("MoredianRequestUtils init get brandCode");
        FamBrand brand = famBrandService.getByBrandCode(1);
        baseUrl = brand.getPlatformUrl();
        appId = brand.getPlatformAppid();
        appKey = brand.getPlatformAppkey();
        orgId = brand.getPlatformOrgid();
        orgAuthKey = brand.getPlatformOrgAuthKey();
        logger.info("MoredianRequestUtils init addCallBack");
        boolean addCallBack = addCallBack("OPENDOOR_RECORD", callbackUrl + "/jeecg-boot/openlog/famOpenLog/add");
        if (!addCallBack) {
            logger.error("Failed to register callback URL: {}", callbackUrl);
            throw new RuntimeException("Failed to register callback URL: " + callbackUrl);
        }
        // 获取所有设备列表
        List<String> deviceIdList = famDevService.list(
                        new LambdaQueryWrapper<FamDev>()
                                .select(FamDev::getId)
                                .eq(FamDev::getStatus, "1")
                                .eq(FamDev::getType, "1")
                                .eq(FamDev::getModel, "127")
                ).stream()
                .map(FamDev::getId)
                .collect(Collectors.toList());
        if (!deviceIdList.isEmpty()) {
            Map<String, String> updateSecretKey = addAuthenticationCallBack(1, "QR_CODE",
                    callbackUrl + "/jeecg-boot/openlog/famOpenLog/authentication",
                    deviceIdList, 1);

            List<FamDev> batchList = updateSecretKey.entrySet().stream()
                    .map(e -> new FamDev().setId(e.getKey()).setSecretKey(e.getValue()))
                    .collect(Collectors.toList());

            famDevService.batchUpdateSecretKey(batchList);

        }
        logger.info("MoredianRequestUtils init end");
    }

    // 获取应用token
    public static String getAppToken() {
        String uri = "/oapi/v5/app/getAppToken";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("appId", appId);
        variables.put("appKey", appKey);
        JSONObject body = RestUtil.request(url, HttpMethod.GET, variables, new JSONObject()).getBody();
        String result = "";
        String message = "";
        if (body != null) {
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            String newAppToken = body.getJSONObject("data").getString("appToken");
            appToken = newAppToken;
            return newAppToken;
        } else {
            logger.error(message);
            message = result;
            throw new RuntimeException(message);
        }
    }

    // 获取访问token
    public static String getAccessToken() {
        logger.info("getAccessToken start");
        String uri = "/oapi/v5/org/getOrgAccessToken";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("appId", appId);
        variables.put("appKey", appKey);
        variables.put("orgId", orgId);
        variables.put("orgAuthKey", orgAuthKey);
        JSONObject body = RestUtil.request(url, HttpMethod.GET, variables, new JSONObject()).getBody();
        logger.info("getAccessToken result:");
        String result = "";
        String message = "";
        if (body != null) {
            logger.info(body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        logger.info("getAccessToken end");
        if ("0".equals(result)) {
            accessToken = body.getJSONObject("data").getString("accessToken");
            return accessToken;
        } else {
            logger.error(message);
            message = result;
            throw new RuntimeException(message);
        }
    }

    // 创建组织
    public static Map<String, String> createOrg(String orgCode, String orgName, String parentOrgId) {
        String uri = "/oapi/v5/app/createOrg";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("appToken", getLocalAppsToken());
        JSONObject params = new JSONObject();
        params.put("orgName", orgName);
        params.put("tpOrgId", orgCode);
        if (StringUtils.isNotEmpty(parentOrgId)) {
            params.put("parentOrgId", parentOrgId);
        }
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";
        if (body != null) {
            logger.info(body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            Map<String, String> map = new HashMap<>();
            map.put("orgId", body.getJSONObject("data").getString("orgId"));
            map.put("orgAuthKey", body.getJSONObject("data").getString("orgAuthKey"));
            return map;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                appToken = getAppToken();
                return createOrg(orgCode, orgName, parentOrgId);
            } else {
                message = result;
            }
            throw new RuntimeException(message);
        }
    }

    // 创建人员
    public static String createPerson(String personType, String personId, String personName, File verifyFace) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> params = new LinkedMultiValueMap<>();
        params.add("personType", Integer.parseInt(personType));
        params.add("tpPersonId", personId);
        params.add("name", personName);
        if (verifyFace != null) {
            File compressedFile = ImageCompressor.compressImage(verifyFace, 2, 0.85f);
            FileSystemResource fileResource = new FileSystemResource(compressedFile);
            params.add("verifyFace", fileResource);
        }
        String uri = "/oapi/v5/person/create";
        String url = baseUrl + uri + "?accessToken=" + getLocalAccessToken();
        HttpEntity<MultiValueMap<String, Object>> httpEntity = new HttpEntity<>(params, headers);
        JSONObject body = RestUtil.postForEntity(url, httpEntity);
        String result = body.getString("result");
        if ("0".equals(result)) {
            return String.valueOf(body.getLong("data"));
        } else {
            String message = body.getString("message");
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return createPerson(personType, personId, personName, verifyFace);
            } else if ("照片太模糊".equals(message) || "010141015".equals(result)) {
                message = "The photo is too blurry.";
            } else if ("请上传合格的人脸图片".equals(message) || "010140006".equals(result)) {
                message = "Unqualified photographs.";
            } else if ("010140020".equals(result)) {
                message = "Face already exists.";
            } else if ("010140023".equals(result)) {
                message = "The face photo is too small.";
            } else if ("010142003".equals(result)) {
                message = "The face is blocked.";
            } else {
                message = result;
            }
            throw new RuntimeException(message);
        }
    }

    // 更新人员
    public static boolean updatePerson(String personType, String personId, String personName, File verifyFace) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> params = new LinkedMultiValueMap<>();
        params.add("personType", Integer.parseInt(personType));
        params.add("tpPersonId", personId);
        params.add("name", personName);
        if (verifyFace != null) {
            File compressedFile = ImageCompressor.compressImage(verifyFace, 2, 0.85f);
            FileSystemResource fileResource = new FileSystemResource(compressedFile);
            params.add("verifyFace", fileResource);
        }
        String uri = "/oapi/v5/person/update";
        String url = baseUrl + uri + "?accessToken=" + getLocalAccessToken();
        HttpEntity<MultiValueMap<String, Object>> httpEntity = new HttpEntity<>(params, headers);
        JSONObject body = RestUtil.postForEntity(url, httpEntity);
        String result = body.getString("result");
        if ("0".equals(result)) {
            return true;
        } else {
            String message = body.getString("message");
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return updatePerson(personType, personId, personName, verifyFace);
            } else if ("照片太模糊".equals(message) || "010141015".equals(result)) {
                message = "The photo is too blurry.";
            } else if ("请上传合格的人脸图片".equals(message) || "010140006".equals(result)) {
                message = "Unqualified photographs.";
            } else if ("010140020".equals(result)) {
                message = "Face already exists.";
            } else if ("010140023".equals(result)) {
                message = "The face photo is too small.";
            } else if ("010142003".equals(result)) {
                message = "The face is blocked.";
            } else {
                message = result;
            }
            throw new RuntimeException(message);
        }
    }

    // 删除人员
    public static boolean deletePerson(String personType, String personId) {
        String uri = "/oapi/v5/person/delete";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());
        JSONObject params = new JSONObject();
        params.put("personType", personType);
        params.put("tpPersonId", personId);
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";
        if (body != null) {
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return true;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return deletePerson(personType, personId);
            } else if ("010000001".equals(result)) {
                message = "Unable to find the corresponding personnel information based on the third-party ID.";
            } else {
                message = result;
            }
            throw new RuntimeException(message);
        }
    }

    // 注册OpenLog回调
    public static boolean addCallBack(String callbackTag, String callbackUrl) {
        String uri = "/oapi/v5/callback/addOrgCallback";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());
        JSONObject params = new JSONObject();
        params.put("callbackTag", callbackTag);
        params.put("callbackUrl", callbackUrl);
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";
        logger.info("addCallBack result:");
        if (body != null) {
            logger.info(body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return true;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return deletePerson(callbackTag, callbackUrl);
            } else {
                message = result;
            }
            throw new RuntimeException(message);
        }
    }

    // 注册OpenLog回调
    public static Map<String, String> addAuthenticationCallBack(Integer callbackSwitch, String callbackAction,
                                                                String callbackUrl,
                                                                List<String> deviceIdList,
                                                                Integer callbackOfflineSwitch) {
        String uri = "/oapi/v5/device/updateCallbackConfig";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());

        Map<String, String> id2Key = new HashMap<>();

        for (String deviceId : deviceIdList) {
            JSONObject params = new JSONObject();
            String secretKey = generateCallbackSecretKey();

            params.put("deviceId", deviceId);
            params.put("callbackSwitch", callbackSwitch);
            params.put("callbackUrl", callbackUrl);
            params.put("callbackAction", callbackAction);
            params.put("callbackSecretKey", secretKey);
            params.put("callbackOfflineSwitch", callbackOfflineSwitch);

            id2Key.put(deviceId, secretKey);

            JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
            String result = "";
            String message = "";
            logger.info("addAuthenticationCallBack result:");
            if (body != null) {
                logger.info(body.toJSONString());
                result = body.getString("result");
                message = body.getString("message");
            }
            if (!"0".equals(result)) {
                logger.error(message);
                if ("010170022".equals(result) && "token无效".equals(message)) {
                    accessToken = getAccessToken();
                    return addAuthenticationCallBack(callbackSwitch, callbackAction, callbackUrl, deviceIdList,
                            callbackOfflineSwitch);
                } else {
                    message = result;
                }
                throw new RuntimeException(message);
            }
        }
        return id2Key;
    }

    // 生成 32 位安全密钥
    public static String generateCallbackSecretKey() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(32);
        for (int i = 0; i < 32; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    // 获取设备列表
    public static List<FamDev> getDeviceList() {
        String uri = "/oapi/v5/device/getAllDeviceInfo";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());
        JSONObject body = RestUtil.get(url, variables);
        String result = body.getString("result");
        if ("0".equals(result)) {
            List<JSONObject> list = body.getJSONArray("data").toJavaList(JSONObject.class);
            List<FamDev> resultList = new ArrayList<>();
            for (JSONObject json : list) {
                FamDev device = new FamDev();
                String deviceSn = json.getString("deviceSn");
                String deviceId = json.getString("deviceId");
                String deviceName = json.getString("deviceName");
                String deviceType = json.getString("deviceType");
                device.setSn(deviceSn);
                device.setName(deviceName);
                device.setId(deviceId);
                device.setModel(deviceType);
                resultList.add(device);
            }
            return resultList;
        } else {
            String message = body.getString("message");
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return getDeviceList();
            } else {
                message = result;
            }
            throw new RuntimeException(message);
        }
    }

    // 获取设备状态
    public static int getDeviceStatus(String deviceId) {
        String uri = "/oapi/v5/device/status";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());
        variables.put("deviceId", deviceId);
        JSONObject body = RestUtil.get(url, variables);
        String result = body.getString("result");
        if ("0".equals(result)) {
            boolean status = body.getJSONObject("data").getBoolean("onLine");
            return status ? 1 : 0;
        } else {
            String message = body.getString("message");
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return getDeviceStatus(deviceId);
            } else {
                return 2;
            }
        }
    }

    // 设置权限组
    public static String createPermissionGrp(MordianPermissionGrp permissionGrp) {
        String uri = "/oapi/v5/accesscontrol/createGroup";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());
        // 将实体类转换为 JSONObject
        JSONObject params = (JSONObject) JSONObject.toJSON(permissionGrp);
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";
        logger.info("createPermissionGrp result:");
        if (body != null) {
            logger.info(body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return String.valueOf(body.getLong("data"));
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return createPermissionGrp(permissionGrp);
            } else {
                message = result;
            }
            throw new RuntimeException(message);
        }
    }

    // 更新权限组
    public static boolean updatePermissionGrp(MordianPermissionGrp permissionGrp) {
        String uri = "/oapi/v5/accesscontrol/updateGroup";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());

        // 将实体类转换为 JSONObject
        JSONObject params = (JSONObject) JSONObject.toJSON(permissionGrp);

        // 如果需要单独处理 null 值或者某些字段，可以在这里做补充
        if (permissionGrp.getBeginDay() != null && permissionGrp.getEndDay() != null) {
            params.put("beginDay", permissionGrp.getBeginDay());
            params.put("endDay", permissionGrp.getEndDay());
        }
        // 注意这里把params传入
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";
        logger.info("updatePermissionGrp result:");
        if (body != null) {
            logger.info(body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return true;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return updatePermissionGrp(permissionGrp);
            } else {
                message = result;
            }
            throw new RuntimeException(permissionGrp.getGroupName() + ":" + message);
        }
    }


    // 删除权限组
    public static boolean deletePermissionGrp(String groupId) {
        String uri = "/oapi/v5/accesscontrol/deleteGroup";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());
        JSONObject params = new JSONObject();
        params.put("groupId", groupId);
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";
        logger.info("deletePermissionGrp result:");
        if (body != null) {
            logger.info(body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return true;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return deletePermissionGrp(groupId);
            } else {
                message = result;
            }
            throw new RuntimeException(message);
        }
    }

    // 设备绑定权限组
    public static boolean resetDeviceIdListByGroupId(String groupId, List<Long> deviceIdList) {
        String uri = "/oapi/v5/accesscontrol/resetDeviceIdListByGroupId";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());
        JSONObject params = new JSONObject();
        params.put("groupId", groupId);
        params.put("deviceIdList", deviceIdList);
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";
        logger.info("resetDeviceIdListByGroupId result:");
        if (body != null) {
            logger.info(body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return true;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return resetDeviceIdListByGroupId(groupId, deviceIdList);
            } else {
                message = result;
            }
            throw new RuntimeException(message);
        }
    }

    // 设备配置
    public static boolean updateControlInfo(String deviceId, Integer enableVoice) {
        String uri = "/oapi/v5/device/updateControlInfo";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());
        JSONObject params = new JSONObject();
        params.put("deviceId", deviceId);
        params.put("enableVoice", enableVoice);
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";
        logger.info("updateControlInfo result:");
        if (body != null) {
            logger.info(body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return true;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return updateControlInfo(deviceId, enableVoice);
            } else {
                message = result;
            }

            throw new RuntimeException(message);
        }
    }

    // 远程开门
    public static boolean remoteOpenDoor(Long personId, Long deviceId) {
        String uri = "/oapi/v5/accesscontrol/remoteOpenDoor";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());
        JSONObject params = new JSONObject();
        params.put("personId", personId);
        params.put("deviceId", deviceId);
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";
        logger.info("remoteOpenDoor result:");
        if (body != null) {
            logger.info(body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return true;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return remoteOpenDoor(personId, deviceId);
            } else if ("010610040".equals(result)) {
                message = "You're doing it too frequently.";
            } else if ("010610128".equals(result)) {
                message = "Personnel does not exist.";
            } else if ("010610152".equals(result)) {
                message = "The device does not online.";
            } else {
                message = result;
            }

            throw new RuntimeException(message);
        }
    }

    // 生成设备反扫码
    public static String setNetwork(FamDevNetwork network, String ip) {
        String uri = "/oapi/v5/device/activation";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());

        JSONObject params = new JSONObject();

        // 添加 networkType 和 connectType
        params.put("networkType", network.getNetworkType());
        params.put("connectType", network.getConnectType());

        // 定义 cableStatic 和 wifiInfo 的 JSON 对象
        JSONObject cableStatic = new JSONObject();
        JSONObject wifiInfo = new JSONObject();

        // 根据 networkType 设置对应的属性
        if (network.getNetworkType() == 1) {
            // networkType 为 1，传递 cableStatic，不传 wifiInfo
            if (network.getCableStatic() != null) {
                cableStatic.put("ip", network.getCableStatic().getIp());
                cableStatic.put("gateway", network.getCableStatic().getGateway());
                cableStatic.put("mask", network.getCableStatic().getMask());
                cableStatic.put("dns", network.getCableStatic().getDns());
                params.put("cableStatic", cableStatic);
            }
        } else if (network.getNetworkType() == 2) {
            // networkType 为 2，传递 wifiInfo，不传 cableStatic
            if (network.getWifiInfo() != null) {
                wifiInfo.put("ssid", network.getWifiInfo().getSsid());
                wifiInfo.put("password", network.getWifiInfo().getPassword());
                params.put("wifiInfo", wifiInfo);
            }

            // 依然可以传递 cableStatic 的字段
            if (network.getCableStatic() != null && network.getConnectType() == 2) {
                cableStatic.put("ip", network.getCableStatic().getIp());
                cableStatic.put("gateway", network.getCableStatic().getGateway());
                cableStatic.put("mask", network.getCableStatic().getMask());
                cableStatic.put("dns", network.getCableStatic().getDns());
                params.put("cableStatic", cableStatic);
            }
        }
        params.put("deviceAddressName", "Test");

        JSONObject privateCloud = new JSONObject();
        privateCloud.put("ip", ip);
        params.put("privateCloud", privateCloud);

        // 最终的 params 格式将根据 networkType 的不同而有所变化
        System.out.println(params.toJSONString());
        logger.info("setNetwork params:");
        logger.info(params.toJSONString());
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";
        String data = "";
        logger.info("setNetwork result:");
        if (body != null) {
            logger.info(body.toJSONString());
            result = body.getString("result");
            data = body.getString("data");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return data;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return setNetwork(network, ip);
            } else {
                message = result;
            }
            throw new RuntimeException(message);
        }
    }

    // 设置时区
    public static boolean setTimezone(FamTimezones famTimezones) {
        String uri = "/oapi/v5/attence/updateTimezoneAndLanguage";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());

        JSONObject params = new JSONObject();
        params.put("deviceId", Long.valueOf(famTimezones.getDeviceId()));

        if (StringUtils.isNotEmpty(famTimezones.getDeviceSn())) {
            params.put("deviceSn", famTimezones.getDeviceSn());
        }
        if (StringUtils.isNotEmpty(famTimezones.getTimeZone())) {
            params.put("timeZone", famTimezones.getTimeZone());
        }
        if (StringUtils.isNotEmpty(famTimezones.getLanguageRange())) {
            params.put("languageRange", famTimezones.getLanguageRange());
        }

        params.put("enableDaylightSavingTime", famTimezones.getEnableDaylightSavingTime());

        if (famTimezones.getEnableDaylightSavingTime() == 1) {
            if (famTimezones.getStartTime() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                params.put("startTime", sdf.format(famTimezones.getStartTime()));
            }
            if (famTimezones.getEndTime() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                params.put("endTime", sdf.format(famTimezones.getEndTime()));
            }
            if (famTimezones.getOffset() != null) {
                params.put("offset", famTimezones.getOffset());
            } else {
                params.put("offset", 3600L);
            }
        }

        logger.info("setTimezone params: {}", params.toJSONString());
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";

        if (body != null) {
            logger.info("setTimezone result: {}", body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return true;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return setTimezone(famTimezones);
            } else {
                message = result;
            }

            throw new RuntimeException(message);
        }
    }

    // 人员绑定卡片
    public static boolean bindCard(String personType, String personId, String cardNo) {
        String uri = "/oapi/v5/person/bindCard";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());

        JSONObject params = new JSONObject();
        params.put("personType", Integer.parseInt(personType));
        params.put("tpPersonId", personId);
        params.put("cardNoList", new String[]{cardNo});

        logger.info("bindCard params: {}", params.toJSONString());
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";

        if (body != null) {
            logger.info("bindCard result: {}", body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return true;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return bindCard(personType, personId, cardNo);
            } else {
                message = result;
            }

            throw new RuntimeException(message);
        }
    }

    // 人员解绑卡
    public static boolean unbindCard(String personType, String personId, String cardNo) {
        String uri = "/oapi/v5/person/unbindCard";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());

        JSONObject params = new JSONObject();
        params.put("personType", Integer.parseInt(personType));
        params.put("tpPersonId", personId);
        params.put("cardNoList", new String[]{cardNo});

        logger.info("unbindCard params: {}", params.toJSONString());
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";

        if (body != null) {
            logger.info("unbindCard result: {}", body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return true;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return unbindCard(personType, personId, cardNo);
            } else {
                message = result;
            }

            throw new RuntimeException(message);
        }
    }

    // 权限组绑定人员
    public static boolean updateByGroupIdAndTpId(Integer personType, String personId, String groupId) {
        String uri = "/oapi/v5/accesscontrol/batchUpdateByGroupIdAndTpIds";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());

        JSONObject params = new JSONObject();
        params.put("personType", personType);
        params.put("tpPersonIds", new String[]{personId});
        params.put("groupId", groupId);

        logger.info("updateByGroupIdAndTpId params: {}", params.toJSONString());
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";

        if (body != null) {
            logger.info("updateByGroupIdAndTpId result: {}", body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return true;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return updateByGroupIdAndTpId(personType, personId, groupId);
            } else {
                message = result;
            }

            throw new RuntimeException(message);
        }
    }

    // 权限组绑定人员
    public static boolean removeByGroupIdAndTpId(Integer personType, String personId, String groupId) {
        String uri = "/oapi/v5/accesscontrol/batchRemoveByGroupIdAndTpIds";
        String url = baseUrl + uri;
        JSONObject variables = new JSONObject();
        variables.put("accessToken", getLocalAccessToken());

        JSONObject params = new JSONObject();
        params.put("personType", personType);
        params.put("tpPersonIds", new String[]{personId});
        params.put("groupId", Long.parseLong(groupId));

        logger.info("removeByGroupIdAndTpId params: {}", params.toJSONString());
        JSONObject body = RestUtil.request(url, HttpMethod.POST, variables, params).getBody();
        String result = "";
        String message = "";

        if (body != null) {
            logger.info("removeByGroupIdAndTpId result: {}", body.toJSONString());
            result = body.getString("result");
            message = body.getString("message");
        }
        if ("0".equals(result)) {
            return true;
        } else {
            logger.error(message);
            if ("010170022".equals(result) && "token无效".equals(message)) {
                accessToken = getAccessToken();
                return removeByGroupIdAndTpId(personType, personId, groupId);
            } else {
                message = result;
            }

            throw new RuntimeException(message);
        }
    }

}
