package org.jeecg.modules.fam.dev.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.fam.dev.entity.FamDev;

import java.util.List;

/**
 * @Description: fam_dev
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
public interface FamDevMapper extends BaseMapper<FamDev> {

    /**
     * 批量更新 secretKey
     */
    void batchUpdateSecretKey(@Param("list") List<FamDev> list);

}
