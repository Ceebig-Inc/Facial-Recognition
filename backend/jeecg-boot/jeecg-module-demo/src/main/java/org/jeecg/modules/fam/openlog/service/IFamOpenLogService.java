package org.jeecg.modules.fam.openlog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.fam.openlog.entity.FamOpenLog;

/**
 * @Description: fam_open_log
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
public interface IFamOpenLogService extends IService<FamOpenLog> {

    boolean hasAccess(String qrCode, String deviceSn, long timestampMillis);

}
