package org.jeecg.modules.fam.openlog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.fam.openlog.entity.FamOpenLogTimeCount;
import org.jeecg.modules.fam.openlog.mapper.FamOpenLogTimeMapper;
import org.jeecg.modules.fam.openlog.service.IFamOpenLogTimeService;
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
public class FamOpenLogTimeServiceImpl extends ServiceImpl<FamOpenLogTimeMapper, FamOpenLogTimeCount> implements IFamOpenLogTimeService {

    private final static Logger logger = LoggerFactory.getLogger(FamOpenLogTimeServiceImpl.class);

    @Resource
    private FamOpenLogTimeMapper famOpenLogTimeMapper;


    @Override
    @Transactional
    public void updateFamOpenLogTimeCount(String orgCode, String time) {
        int retryCount = 3;
        int retryInterval = 1000;

        for (int i = 0; i < retryCount; i++) {
            try {
                // 使用悲观锁查询
                FamOpenLogTimeCount logTimeCount =
                        famOpenLogTimeMapper.selectOne(new QueryWrapper<FamOpenLogTimeCount>()
                                .eq("time", time)
                                .eq("sys_org_code", orgCode)
                                .last("FOR UPDATE"));

                if (logTimeCount != null) {
                    famOpenLogTimeMapper.update(new FamOpenLogTimeCount()
                                    .setCount(logTimeCount.getCount() + 1),
                            new QueryWrapper<FamOpenLogTimeCount>()
                                    .eq("time", time)
                                    .eq("sys_org_code", orgCode));
                } else {
                    famOpenLogTimeMapper.insert(new FamOpenLogTimeCount()
                            .setCount(1)
                            .setTime(time)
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
