package org.jeecg.modules.fam.zkteco.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.fam.zkteco.entity.FamZKTeco;

/**
 * @Description: fam_dev
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
public interface IFamZKTecoService extends IService<FamZKTeco> {

    Integer generateCmdId();
}
