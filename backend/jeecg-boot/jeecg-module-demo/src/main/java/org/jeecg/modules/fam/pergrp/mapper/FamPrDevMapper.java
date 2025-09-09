package org.jeecg.modules.fam.pergrp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.fam.pergrp.entity.FamPrDev;

import java.util.List;

/**
 * @Description: fam_pr_dev
 * @Author: On1on
 * @Date: 2024-09-18
 * @Version: V1.0
 */
public interface FamPrDevMapper extends BaseMapper<FamPrDev> {

    List<FamPrDev> selectByPrIds(@Param("prIds") List<String> prIds);

}
