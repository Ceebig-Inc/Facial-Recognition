package org.jeecg.modules.fam.devcfg.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: fam_dev_connect
 * @Author: On1on
 * @Date: 2024-09-19
 * @Version: V1.0
 */
@Data
@TableName("fam_dev_connect_mse675c")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "fam_dev_connect_mse675c对象", description = "fam_dev_connect_mse675c")
public class FamDevConnectMse675c implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private String createBy;
    /**
     * 创建日期
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人")
    private String updateBy;
    /**
     * 更新日期
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;
    /**
     * 所属部门
     */
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
    /**
     * 设备ID
     */
    @Excel(name = "设备ID", width = 15)
    @ApiModelProperty(value = "设备ID")
    private String devId;
    /**
     * 设备音量
     */
    @Excel(name = "有线无线", width = 15, dicCode = "dev_network_type")
    @Dict(dicCode = "dev_network_type")
    @ApiModelProperty(value = "有线无线")
    private Integer networkType;
    /**
     * 设备音量
     */
    @Excel(name = "连接方式", width = 15, dicCode = "dev_connect_type")
    @Dict(dicCode = "dev_connect_type")
    @ApiModelProperty(value = "连接方式")
    private Integer connectType;
    /**
     * ip
     */
    @Excel(name = "设备音量", width = 15)
    @ApiModelProperty(value = "设备音量")
    private String ip;

    @Excel(name = "dns", width = 15)
    @ApiModelProperty(value = "dns")
    private String dns;

    @Excel(name = "mask", width = 15)
    @ApiModelProperty(value = "mask")
    private String mask;

    @Excel(name = "gateway", width = 15)
    @ApiModelProperty(value = "gateway")
    private String gateway;

    @Excel(name = "ssid", width = 15)
    @ApiModelProperty(value = "ssid")
    private String ssid;

    @Excel(name = "password", width = 15)
    @ApiModelProperty(value = "password")
    private String password;

    @Excel(name = "qrCode", width = 15)
    @ApiModelProperty(value = "qrCode")
    private String qrCode;

}
