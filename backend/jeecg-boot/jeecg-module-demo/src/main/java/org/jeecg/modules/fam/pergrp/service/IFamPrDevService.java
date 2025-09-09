package org.jeecg.modules.fam.pergrp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.fam.pergrp.entity.FamPrDev;

/**
 * @Description: fam_pr_dev
 * @Author: On1on
 * @Date: 2024-09-18
 * @Version: V1.0
 */
public interface IFamPrDevService extends IService<FamPrDev> {

    void save2All(FamPrDev famPrDev);
}
