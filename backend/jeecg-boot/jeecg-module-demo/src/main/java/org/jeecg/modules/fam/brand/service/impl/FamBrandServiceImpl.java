package org.jeecg.modules.fam.brand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.fam.brand.entity.FamBrand;
import org.jeecg.modules.fam.brand.mapper.FamBrandMapper;
import org.jeecg.modules.fam.brand.service.IFamBrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description: fam_brand
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Service
public class FamBrandServiceImpl extends ServiceImpl<FamBrandMapper, FamBrand> implements IFamBrandService {

    @Autowired
    private FamBrandMapper famBrandMapper;

    @Override
    public FamBrand getByBrandCode(Integer platformType) {
        QueryWrapper<FamBrand> wrapper = new QueryWrapper<>();
        wrapper.eq("platform_type", platformType);
        return famBrandMapper.selectOne(wrapper);
    }
}
