package org.jeecg.modules.fam.personexternal.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * @Description: fam_person_external
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Data
@TableName("fam_person_external")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "fam_person_external对象", description = "fam_person_external")
public class FamPersonExternal implements Serializable {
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
     * 所属部门
     */
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
    /**
     * 更新日期
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;
    /**
     * 姓名
     */
    @Excel(name = "姓名", width = 15)
    @ApiModelProperty(value = "姓名")
    private String name;
    /**
     * 身份证号
     */
    @Excel(name = "身份证号", width = 15)
    @ApiModelProperty(value = "身份证号")
    private String idnum;
    /**
     * 身份证认证
     */
    @Excel(name = "身份证认证", width = 15)
    @ApiModelProperty(value = "身份证认证")
    private String idnumVerfied;
    /**
     * 手机号
     */
    @Excel(name = "手机号", width = 15)
    @ApiModelProperty(value = "手机号")
    private String phone;
    /**
     * 工号，唯一键
     */
    @Excel(name = "工号", width = 15)
    private String workNo;
    /**
     * 组织名称
     */
    @Excel(name = "组织名称", width = 15)
    @ApiModelProperty(value = "组织名称")
    private String orgName;
    /**
     * 行业
     */
    @Excel(name = "行业", width = 15)
    @ApiModelProperty(value = "行业")
    private String industry;
    /**
     * 职位
     */
    @Excel(name = "职位", width = 15)
    @ApiModelProperty(value = "职位")
    private String post;
    /**
     * 邮箱
     */
    @Excel(name = "邮箱", width = 15)
    @ApiModelProperty(value = "邮箱")
    private String email;
    /**
     * 人员来源
     */
    @Excel(name = "人员来源", width = 15, dicCode = "nonstaff_personnel_source")
    @Dict(dicCode = "nonstaff_personnel_source")
    @ApiModelProperty(value = "人员来源")
    private Integer source;
    /**
     * 人脸资源
     */
    @Excel(name = "人脸资源", width = 15)
    @ApiModelProperty(value = "人脸资源")
    private String faceUri;
    /**
     * 状态
     */
    @Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private Integer status;
    /**
     * 标签
     */
    @Excel(name = "标签", width = 15)
    @ApiModelProperty(value = "标签")
    private String tagList;
    /**
     * 部门
     */
    @Excel(name = "department", width = 15)
    @ApiModelProperty(value = "department")
    private String department;
    /**
     * 备注
     */
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
    /**
     * 摩点ID
     */
    @Excel(name = "摩点ID", width = 15)
    @ApiModelProperty(value = "摩点ID")
    private String moredianId;
    /**
     * qrCode
     */
    @ApiModelProperty(value = "qrCode")
    private String qrCode;
    /**
     * permissions
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "permissions")
    private String permissions;

}
