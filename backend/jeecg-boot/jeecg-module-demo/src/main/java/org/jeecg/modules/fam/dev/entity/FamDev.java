package org.jeecg.modules.fam.dev.entity;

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
 * @Description: fam_dev
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Data
@TableName("fam_dev")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "fam_dev对象", description = "fam_dev")
public class FamDev implements Serializable {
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
     * 名称
     */
    @Excel(name = "名称", width = 15)
    @ApiModelProperty(value = "名称")
    private String name;
    /**
     * 品牌
     */
    @Excel(name = "品牌", width = 15, dictTable = "fam_brand", dicText = "name", dicCode = "id")
    @Dict(dictTable = "fam_brand", dicText = "name", dicCode = "id")
    @ApiModelProperty(value = "品牌")
    private String brandId;
    /**
     * 类型
     */
    @Excel(name = "状态", width = 15, dicCode = "dev_type")
    @Dict(dicCode = "dev_type")
    @ApiModelProperty(value = "类型")
    private String type;
    /**
     * 状态
     */
    @Excel(name = "出入方式", width = 15, dicCode = "entry_exit_type")
    @Dict(dicCode = "entry_exit_type")
    @ApiModelProperty(value = "出入方式")
    private String entryExitType;
    /**
     * 序列号
     */
    @Excel(name = "序列号", width = 15)
    @ApiModelProperty(value = "序列号")
    private String sn;
    /**
     * 容量
     */
    @Excel(name = "容量", width = 15)
    @ApiModelProperty(value = "容量")
    private Integer capacity;
    /**
     * 位置
     */
    @Excel(name = "位置", width = 15)
    @ApiModelProperty(value = "位置")
    private String location;
    /**
     * 楼层
     */
    @Excel(name = "floor", width = 15)
    @ApiModelProperty(value = "floor")
    private Integer floor;
    /**
     * 注册码
     */
    @Excel(name = "registryCode", width = 15)
    @ApiModelProperty(value = "registryCode")
    private String registryCode;
    /**
     * 状态
     */
    @Excel(name = "状态", width = 15, dicCode = "dev_status_code")
    @Dict(dicCode = "dev_status_code")
    @ApiModelProperty(value = "状态")
    private String status;
    /**
     * 设备型号（109：MSE675C  127：MSE948CIQ 带二维码扫描）
     */
    @Excel(name = "model", width = 15)
    @ApiModelProperty(value = "model")
    private String model;
    /**
     * 设备secretKey
     */
    @ApiModelProperty(value = "secretKey")
    private String secretKey;

}
