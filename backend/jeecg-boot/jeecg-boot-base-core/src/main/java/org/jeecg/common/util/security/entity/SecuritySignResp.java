package org.jeecg.common.util.security.entity;

import lombok.Data;

/**
 * @Description: SecuritySignResp
 * @Author:  On1on
 */
@Data
public class SecuritySignResp {
    private String data;
    private String signData;
    private String aesKey;
}
