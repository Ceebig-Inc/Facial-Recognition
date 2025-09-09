package org.jeecg.modules.fam.brand.entity;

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
 * @Description: fam_brand
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Data
@TableName("fam_brand")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "fam_brand对象", description = "fam_brand")
public class FamBrand implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
    /**
     * 名称
     */
    @Excel(name = "Name", width = 15)
    @ApiModelProperty(value = "Name")
    private String name;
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
     * 品牌标识
     */
    @Excel(name = "logoUri", width = 15)
    @ApiModelProperty(value = "logoUri")
    private String logoUri;
    /**
     * 描述
     */
    @Excel(name = "Description", width = 15)
    @ApiModelProperty(value = "Description")
    private String description;
    /**
     * 平台类型
     */
    @Excel(name = "Platform Type", width = 15, dicCode = "platform_type")
    @Dict(dicCode = "platform_type")
    @ApiModelProperty(value = "Platform Type")
    private Integer platformType;
    /**
     * 平台认证地址
     */
    @Excel(name = "Platform Url", width = 15)
    @ApiModelProperty(value = "Platform Url")
    private String platformUrl;
    /**
     * 平台认证id
     */
    @Excel(name = "Platform Appid", width = 15)
    @ApiModelProperty(value = "Platform Appid")
    private String platformAppid;
    /**
     * 平台认证key
     */
    @Excel(name = "Platform Appkey", width = 15)
    @ApiModelProperty(value = "Platform Appkey")
    private String platformAppkey;
    /**
     * 认证机构id
     */
    @Excel(name = "Organization ID", width = 15)
    @ApiModelProperty(value = "Organization ID")
    private String platformOrgid;
    /**
     * 认证机构key
     */
    @Excel(name = "Organization Key", width = 15)
    @ApiModelProperty(value = "Organization Key")
    private String platformOrgAuthKey;
}
