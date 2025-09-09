package org.jeecg.common.util.security.entity;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * @Description: SecurityResp
 * @Author:  On1on
 */
@Data
public class SecurityResp {
    private Boolean success;
    private JSONObject data;
}
