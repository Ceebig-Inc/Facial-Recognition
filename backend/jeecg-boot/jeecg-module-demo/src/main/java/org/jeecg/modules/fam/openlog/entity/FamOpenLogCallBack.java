package org.jeecg.modules.fam.openlog.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description: fam_open_log
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Data
public class FamOpenLogCallBack implements Serializable {
    private static final long serialVersionUID = 1L;

    // 回调类型
    private String callbackTag;

    // 数据
    private OpenDoorData data;

    @Data
    public static class OpenDoorData {
        // 人员 ID
        private String personId;

        // 设备 SN
        private String deviceSn;

        // 识别时间（时间戳，毫秒）
        private Long recognizeTime;

        // 识别类型：20-人脸，300-指纹，400-密码，500-卡片，600-扫码开门
        private Integer recognizeType;

        // 第三方人员 ID
        private String tpPersonId;

        // 抓拍照片的文件名
        private String fireKey;
    }
}
