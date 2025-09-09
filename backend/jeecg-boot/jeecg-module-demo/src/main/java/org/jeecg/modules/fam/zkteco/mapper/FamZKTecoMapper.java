package org.jeecg.modules.fam.zkteco.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import org.jeecg.modules.fam.zkteco.entity.FamZKTeco;

/**
 * @Description: fam_dev
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
public interface FamZKTecoMapper extends BaseMapper<FamZKTeco> {

    @Select("SELECT MAX(cmd_id) FROM fam_dev_cfg_zkteco")
    Integer selectMaxCmdId();
}
