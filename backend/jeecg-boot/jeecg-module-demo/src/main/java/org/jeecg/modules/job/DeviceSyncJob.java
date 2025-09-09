package org.jeecg.modules.job;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.fam.brand.entity.FamBrand;
import org.jeecg.modules.fam.brand.service.IFamBrandService;
import org.jeecg.modules.fam.dev.entity.FamDev;
import org.jeecg.modules.fam.dev.service.IFamDevService;
import org.jeecg.modules.fam.devcfg.entity.FamDevCfgMse675c;
import org.jeecg.modules.fam.devcfg.service.IFamDevCfgMse675cService;
import org.jeecg.modules.utils.MoredianRequestUtils;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 同步魔点设备定时任务
 *
 * @author Scott
 */
@Component
public class DeviceSyncJob implements Job {

    @Autowired
    private IFamDevService famDevService;
    @Autowired
    private IFamBrandService famBrandService;
    @Autowired
    private IFamDevCfgMse675cService famDevCfgMse675cService;
    @Value("${Moredian.callback-url}")
    private String callbackUrl;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        QueryWrapper<FamBrand> brandQueryWrapper = new QueryWrapper<>();
        brandQueryWrapper.eq("platform_type", 1).last("limit 1");
        FamBrand brand = famBrandService.getOne(brandQueryWrapper);
        if (brand == null) {
            return;
        }
        String brandId = brand.getId();
        // 1. 获取当前品牌下的所有设备
        QueryWrapper<FamDev> brandDevQuery = new QueryWrapper<>();
        brandDevQuery.eq("brand_id", brandId);
        List<FamDev> currentBrandDevices = famDevService.list(brandDevQuery);

        // 2. 获取外部设备列表
        List<FamDev> deviceList = MoredianRequestUtils.getDeviceList();

        // 3. 构建外部设备ID集合（用于快速判断是否存在）
        Set<String> externalDeviceIds = deviceList.stream()
                .map(FamDev::getId)
                .collect(Collectors.toSet());

        // 4. 准备批量操作数据
        List<FamDev> devicesToAdd = new ArrayList<>();
        List<FamDev> devicesToUpdate = new ArrayList<>();
        List<FamDevCfgMse675c> configsToAdd = new ArrayList<>();

        // 5. 处理本地设备：与外部设备列表对比，更新状态
        for (FamDev localDev : currentBrandDevices) {
            if (externalDeviceIds.contains(localDev.getId())) {
                // 设备在外部列表里，确保 status=1
                if (!"1".equals(localDev.getStatus())) {
                    localDev.setStatus("1");
                    devicesToUpdate.add(localDev);
                }
            } else {
                // 设备不在外部列表里，设置 status=0
                if (!"0".equals(localDev.getStatus())) {
                    localDev.setStatus("0");
                    devicesToUpdate.add(localDev);
                }
            }
        }

        // 6. 处理外部设备列表：新增本地不存在的设备
        Set<String> localDeviceIds = currentBrandDevices.stream()
                .map(FamDev::getId)
                .collect(Collectors.toSet());

        for (FamDev externalDev : deviceList) {
            if (!localDeviceIds.contains(externalDev.getId())) {
                // 新设备，添加到本地
                externalDev.setBrandId(brandId);
                externalDev.setStatus("1");
                devicesToAdd.add(externalDev);

                // 同时添加默认配置
                FamDevCfgMse675c mse675c = new FamDevCfgMse675c();
                mse675c.setDevId(externalDev.getId());
                mse675c.setVoiceType(1);
                configsToAdd.add(mse675c);
            }
        }

        // 7. 执行批量操作
        if (!devicesToUpdate.isEmpty()) {
            famDevService.updateBatchById(devicesToUpdate);
        }
        if (!devicesToAdd.isEmpty()) {
            List<FamDev> needEncrypt = devicesToAdd.stream()
                    .filter(dev -> "127".equals(dev.getModel()))
                    .collect(Collectors.toList());

            if (!needEncrypt.isEmpty()) {
                Map<String, String> updateSecretKey = MoredianRequestUtils.addAuthenticationCallBack(
                        1,
                        "QR_CODE",
                        callbackUrl + "/jeecg-boot/openlog/famOpenLog/authentication",
                        needEncrypt.stream().map(FamDev::getId).collect(Collectors.toList()),
                        1);

                needEncrypt.forEach(dev -> dev.setSecretKey(updateSecretKey.get(dev.getId())));
            }

            famDevService.saveBatch(devicesToAdd);
        }
        if (!configsToAdd.isEmpty()) {
            famDevCfgMse675cService.saveBatch(configsToAdd);
        }
    }
}
