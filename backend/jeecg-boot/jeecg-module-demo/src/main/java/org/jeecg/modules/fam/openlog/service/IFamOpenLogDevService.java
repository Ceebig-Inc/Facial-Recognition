package org.jeecg.modules.fam.openlog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.fam.openlog.entity.FamOpenLogDevCount;

/**
 * @Description: fam_open_log_time_count
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
public interface IFamOpenLogDevService extends IService<FamOpenLogDevCount> {

    void updateFamOpenLogDevCount(String devName, String orgCode, String time);

}
