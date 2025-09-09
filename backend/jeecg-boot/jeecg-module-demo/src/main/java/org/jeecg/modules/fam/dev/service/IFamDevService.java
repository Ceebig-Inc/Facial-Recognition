package org.jeecg.modules.fam.dev.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.fam.dev.entity.FamDev;

import java.util.List;

/**
 * @Description: fam_dev
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
public interface IFamDevService extends IService<FamDev> {

    /**
     * 批量更新secretKey
     *
     * @param devList
     */
    void batchUpdateSecretKey(List<FamDev> devList);

}
