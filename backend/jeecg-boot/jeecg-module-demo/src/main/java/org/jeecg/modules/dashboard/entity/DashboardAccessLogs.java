package org.jeecg.modules.dashboard.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Data
public class DashboardAccessLogs implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 创建日期
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
    /**
     * 用户名称
     */
    @Excel(name = "User Name", width = 15)
    @ApiModelProperty(value = "User Name")
    private String userName;
    /**
     * 设备名称
     */
    @Excel(name = "Device Name", width = 15)
    @ApiModelProperty(value = "Device Name")
    private String devName;
    /**
     * 位置
     */
    @Excel(name = "location", width = 15)
    @ApiModelProperty(value = "location")
    private String location;
    /**
     * 类型
     */
    @Excel(name = "type", width = 15)
    @ApiModelProperty(value = "type")
    private String type;

}
