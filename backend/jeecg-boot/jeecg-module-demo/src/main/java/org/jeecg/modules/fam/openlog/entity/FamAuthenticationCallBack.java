package org.jeecg.modules.fam.openlog.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 接收元石平台三方鉴权回调的顶层实体类
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Data
public class FamAuthenticationCallBack implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 业务类型
     * RECOGNIZE: 人脸识别
     * QR_CODE:   二维码扫码识别
     * CARD:      刷卡
     */
    private String action;

    /**
     * 业务数据对象
     */
    private Data data;

    /**
     * 业务数据内部类
     * 这个类包含了所有可能的字段，但具体哪个字段有效取决于 action 的值。
     */
    @lombok.Data
    public static class Data {
        // 二维码扫码识别场景下必传
        private String qrCode;
    }
}
