package org.jeecg.modules.fam.pergrp.entity;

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
 * @Description: fam_permission_grp
 * @Author: On1ont
 * @Date: 2024-09-18
 * @Version: V1.0
 */
@Data
@TableName("fam_permission_grp")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "fam_permission_grp对象", description = "fam_permission_grp")
public class FamPermissionGrp implements Serializable {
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
    private java.util.Date createTime;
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
    private java.util.Date updateTime;
    /**
     * 所属部门
     */
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
    /**
     * 权限组名称
     */
    @Excel(name = "权限组名称", width = 15)
    @ApiModelProperty(value = "权限组名称")
    private String name;
    /**
     * 有效期
     */
    @Excel(name = "有效期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "UTC")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "有效期")
    private java.util.Date expiryTime;
    /**
     * 日常通行方式
     */
    @Excel(name = "日常通行方式", width = 15, dicCode = "grp_normal_type")
    @Dict(dicCode = "grp_normal_type")
    @ApiModelProperty(value = "日常通行方式")
    private java.lang.Integer groupType;
    /**
     * 日常通行周期
     */
    @Excel(name = "日常通行周期", width = 15, dicCode = "week_day")
    @Dict(dicCode = "week_day")
    @ApiModelProperty(value = "日常通行周期")
    private String groupWeekDays;
    /**
     * 日常通行时段
     */
    @Excel(name = "日常通行时段", width = 15)
    @ApiModelProperty(value = "日常通行时段")
    private String groupPeriodList;
    /**
     * 节假日通行方式
     */
    @Excel(name = "节假日通行方式", width = 15, dicCode = "grp_holiday_type")
    @Dict(dicCode = "grp_holiday_type")
    @ApiModelProperty(value = "节假日通行方式")
    private java.lang.Integer holidayType;
    /**
     * 节假日通行时段
     */
    @Excel(name = "节假日通行时段", width = 15)
    @ApiModelProperty(value = "节假日通行时段")
    private String holidayPeriodList;
    /**
     * 默认组
     */
    @Excel(name = "默认组", width = 15)
    @ApiModelProperty(value = "默认组")
    private String systemDefault;
    /**
     * 摩点ID
     */
    @Excel(name = "摩点ID", width = 15)
    @ApiModelProperty(value = "摩点ID")
    private String moredianId;
    /**
     * ZKTeco时间规则
     */
    @Excel(name = "ZKTeco时间规则", width = 15)
    @ApiModelProperty(value = "ZKTeco时间规则")
    private Integer timezoneId;

}
