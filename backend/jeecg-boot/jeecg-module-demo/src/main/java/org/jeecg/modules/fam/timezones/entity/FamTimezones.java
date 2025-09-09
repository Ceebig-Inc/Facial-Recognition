package org.jeecg.modules.fam.timezones.entity;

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
 * @Description: fam_timezones
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Data
@TableName("fam_dev_timezone")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "fam_dev_timezone对象", description = "fam_dev_timezone")
public class FamTimezones implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
    /**
     * 设备ID
     */
    @ApiModelProperty(value = "设备ID")
    private String deviceId;

    /**
     * 设备SN
     */
    @ApiModelProperty(value = "设备SN")
    private String deviceSn;

    /**
     * 时区
     */
    @ApiModelProperty(value = "时区")
    private String timeZone;

    /**
     * 语言范围
     */
    @ApiModelProperty(value = "语言范围")
    private String languageRange;

    /**
     * 是否启用夏令时 (0: 关闭, 1: 开启)
     */
    @ApiModelProperty(value = "是否启用夏令时")
    private Integer enableDaylightSavingTime;

    /**
     * 夏令时开始时间 (如果启用)
     */
    @Excel(name = "夏令时开始时间", width = 15, format = "yyyy-MM-dd HH:mm")
    @JsonFormat(timezone = "UTC", pattern = "yyyy-MM-dd HH:mm")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @ApiModelProperty(value = "夏令时开始时间")
    private Date startTime;

    /**
     * 夏令时结束时间 (如果启用)
     */
    @Excel(name = "夏令时结束时间", width = 15, format = "yyyy-MM-dd HH:mm")
    @JsonFormat(timezone = "UTC", pattern = "yyyy-MM-dd HH:mm")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @ApiModelProperty(value = "夏令时结束时间")
    private Date endTime;

    /**
     * 夏令时偏移时间 (秒, 默认3600)
     */
    @ApiModelProperty(value = "夏令时偏移时间")
    private Long offset;

}
