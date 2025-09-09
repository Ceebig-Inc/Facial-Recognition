package org.jeecg.modules.fam.openlog.entity;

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

/**
 * @Description: fam_open_log
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Data
@TableName("fam_open_log")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "fam_open_log对象", description = "fam_open_log")
public class FamOpenLog implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
    /**
     * 创建日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
    /**
     * 更新日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
    /**
     * 所属部门
     */
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
    /**
     * 识别设备
     */
    @Excel(name = "Device ID", width = 15)
    @ApiModelProperty(value = "Device ID")
    private java.lang.String devId;
    /**
     * 设备名称
     */
    @Excel(name = "Device Name", width = 15)
    @ApiModelProperty(value = "Device Name")
    private String devName;
    /**
     * 识别方式
     */
    @Excel(name = "Recognition Type", width = 15, dicCode = "open_type")
    @Dict(dicCode = "open_type")
    @ApiModelProperty(value = "Recognition Type")
    private java.lang.String openType;
    /**
     * 用户ID
     */
    @Excel(name = "User ID", width = 15)
    @ApiModelProperty(value = "User ID")
    private java.lang.String userId;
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
    private java.lang.String userName;
    /**
     * 部门ID
     */
    @Excel(name = "Department ID", width = 15)
    @ApiModelProperty(value = "Department ID")
    private java.lang.String deptId;
    /**
     * 部门名称
     */
    @Excel(name = "Department", width = 15)
    @ApiModelProperty(value = "Department")
    private java.lang.String deptName;
    /**
     * 人员类型
     */
    @Excel(name = "Person Type", width = 15, dicCode = "person_type")
    @Dict(dicCode = "person_type")
    @ApiModelProperty(value = "Person Type")
    private java.lang.Integer personType;
}
