package org.jeecg.modules.fam.openlog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.fam.openlog.entity.FamOpenLogTimeCount;

/**
 * @Description: fam_open_log_time_count
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
public interface IFamOpenLogTimeService extends IService<FamOpenLogTimeCount> {

    void updateFamOpenLogTimeCount(String userId, String time);

}
