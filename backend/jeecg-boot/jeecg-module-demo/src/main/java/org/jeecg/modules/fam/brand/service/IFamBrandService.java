package org.jeecg.modules.fam.brand.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.fam.brand.entity.FamBrand;

/**
 * @Description: fam_brand
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
public interface IFamBrandService extends IService<FamBrand> {
    public FamBrand getByBrandCode(Integer platformType);

}
