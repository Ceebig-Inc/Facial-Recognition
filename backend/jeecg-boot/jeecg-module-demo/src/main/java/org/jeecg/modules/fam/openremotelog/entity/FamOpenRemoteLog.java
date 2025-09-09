package org.jeecg.modules.fam.openremotelog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: fam_open_remote_log
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Data
@TableName("fam_open_remote_log")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "fam_open_remote_log对象", description = "fam_open_remote_log")
public class FamOpenRemoteLog implements Serializable {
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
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
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "UTC")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;
    /**
     * 所属部门
     */
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
    /**
     * 用户ID
     */
    @Excel(name = "User ID", width = 15)
    @ApiModelProperty(value = "User ID")
    private String userId;
    /**
     * 用户名称
     */
    @Excel(name = "Account", width = 15)
    @ApiModelProperty(value = "Account")
    private java.lang.String account;
    /**
     * 用户名称
     */
    @Excel(name = "User Name", width = 15)
    @ApiModelProperty(value = "User Name")
    private String userName;
    /**
     * 设备ID
     */
    @Excel(name = "Device ID", width = 15)
    @ApiModelProperty(value = "Device ID")
    private String devId;
    /**
     * 设备名称
     */
    @Excel(name = "Device Name", width = 15)
    @ApiModelProperty(value = "Device Name")
    private String devName;
}
