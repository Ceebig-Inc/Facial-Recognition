package org.jeecg.modules.fam.zkteco.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.fam.zkteco.entity.FamZKTeco;
import org.jeecg.modules.fam.zkteco.mapper.FamZKTecoMapper;
import org.jeecg.modules.fam.zkteco.service.IFamZKTecoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description: fam_dev
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Service
public class FamZKTecoServiceImpl extends ServiceImpl<FamZKTecoMapper, FamZKTeco> implements IFamZKTecoService {

    @Autowired
    private FamZKTecoMapper famZKTecoMapper;

    @Override
    public Integer generateCmdId() {
        Integer maxCmdId = famZKTecoMapper.selectMaxCmdId();
        if (maxCmdId == null) {
            return 1;
        }
        if (maxCmdId == 9999) {
            for (int cmdId = 1; cmdId <= 9999; cmdId++) {
                Integer existingCmdId =
                        famZKTecoMapper.selectOne(new QueryWrapper<FamZKTeco>().eq("cmd_id", cmdId)).getCmdId();
                if (existingCmdId == null) {
                    // 找到未被占用的 ID
                    return cmdId;
                }
            }
        } else {
            return maxCmdId + 1;
        }

        throw new RuntimeException("cmd_id exhausted！");
    }
}
