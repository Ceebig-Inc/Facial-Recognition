package org.jeecg.modules.fam.dev.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.fam.dev.entity.FamDev;
import org.jeecg.modules.fam.dev.mapper.FamDevMapper;
import org.jeecg.modules.fam.dev.service.IFamDevService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: fam_dev
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Service
public class FamDevServiceImpl extends ServiceImpl<FamDevMapper, FamDev> implements IFamDevService {

    @Autowired
    FamDevMapper famDevMapper;

    /**
     * @param devList
     */
    @Override
    public void batchUpdateSecretKey(List<FamDev> devList) {
        famDevMapper.batchUpdateSecretKey(devList);
    }
}
