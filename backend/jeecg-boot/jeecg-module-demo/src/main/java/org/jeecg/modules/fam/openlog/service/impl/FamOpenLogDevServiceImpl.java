package org.jeecg.modules.fam.openlog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.fam.openlog.entity.FamOpenLogDevCount;
import org.jeecg.modules.fam.openlog.mapper.FamOpenLogDevMapper;
import org.jeecg.modules.fam.openlog.service.IFamOpenLogDevService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * @Description: fam_open_log_time_count
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Service
public class FamOpenLogDevServiceImpl extends ServiceImpl<FamOpenLogDevMapper, FamOpenLogDevCount> implements IFamOpenLogDevService {

    private final static Logger logger = LoggerFactory.getLogger(FamOpenLogDevServiceImpl.class);

    @Resource
    private FamOpenLogDevMapper famOpenLogDevMapper;


    @Override
    @Transactional
    public void updateFamOpenLogDevCount(String devName, String orgCode, String time) {
        int retryCount = 3;
        int retryInterval = 1000;

        for (int i = 0; i < retryCount; i++) {
            try {
                FamOpenLogDevCount logTimeCount = famOpenLogDevMapper.selectOne(new QueryWrapper<FamOpenLogDevCount>()
                        .eq("time", time)
                        .eq("sys_org_code", orgCode)
                        .eq("dev_name", devName)
                        .last("FOR UPDATE"));
                if (logTimeCount != null) {
                    famOpenLogDevMapper.update(new FamOpenLogDevCount()
                                    .setCount(logTimeCount.getCount() + 1),
                            new QueryWrapper<FamOpenLogDevCount>()
                                    .eq("time", time)
                                    .eq("sys_org_code", orgCode)
                                    .eq("dev_name", devName));
                } else {
                    famOpenLogDevMapper.insert(new FamOpenLogDevCount()
                            .setCount(1)
                            .setTime(time)
                            .setDevName(devName)
                            .setSysOrgCode(orgCode));
                }
                return;
            } catch (Exception e) {
                if (i < retryCount - 1) {
                    logger.warn("更新统计表失败，重试第 {} 次，原因：{}", i + 1, e.getMessage());
                    try {
                        Thread.sleep(retryInterval);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("线程中断", ie);
                    }
                } else {
                    logger.error("更新统计表失败，达到最大重试次数", e);
                    throw new RuntimeException("更新统计表失败", e);
                }
            }
        }
    }

}
