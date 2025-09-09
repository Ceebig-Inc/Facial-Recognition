package org.jeecg.modules.fam.devcfg.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * @author On1on
 */
@Data
public class FamDevNetwork implements Serializable {
    private static final long serialVersionUID = 1L;

    private int networkType;
    private int connectType;
    private CableStatic cableStatic;
    private WifiInfo wifiInfo;

    @Data
    public static class CableStatic implements Serializable {
        private static final long serialVersionUID = 1L;

        private String ip;
        private String gateway;
        private String mask;
        private String dns;
    }

    @Data
    public static class WifiInfo implements Serializable {
        private static final long serialVersionUID = 1L;

        private String ssid;
        private String password;
    }
}
