package org.jeecg.modules.fam.dev.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecg.common.aspect.annotation.Dict;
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
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "FamDevVO", description = "fam_dev 返回 VO（脱敏）")
public class FamDevVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;

    @ApiModelProperty(value = "更新人")
    private String updateBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;

    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;

    @ApiModelProperty(value = "名称")
    private String name;

    @Dict(dictTable = "fam_brand", dicText = "name", dicCode = "id")
    @ApiModelProperty(value = "品牌")
    private String brandId;

    @Dict(dicCode = "dev_type")
    @ApiModelProperty(value = "类型")
    private String type;

    @Dict(dicCode = "entry_exit_type")
    @ApiModelProperty(value = "出入方式")
    private String entryExitType;

    @ApiModelProperty(value = "序列号")
    private String sn;

    @ApiModelProperty(value = "容量")
    private Integer capacity;

    @ApiModelProperty(value = "位置")
    private String location;

    @ApiModelProperty(value = "楼层")
    private Integer floor;

    @ApiModelProperty(value = "状态")
    private String status;
}
