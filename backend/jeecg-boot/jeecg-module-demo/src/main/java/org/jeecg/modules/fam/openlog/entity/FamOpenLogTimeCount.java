package org.jeecg.modules.fam.openlog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: fam_open_log_time_count
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Data
@TableName("fam_open_log_time_count")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "fam_open_log_time_count对象", description = "fam_open_log_time_count")
public class FamOpenLogTimeCount implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @Excel(name = "Time", width = 15)
    @ApiModelProperty(value = "Time")
    private String time;

    @Excel(name = "sysOrgCode", width = 15)
    @ApiModelProperty(value = "sysOrgCode")
    private String sysOrgCode;

    @Excel(name = "count", width = 15)
    @ApiModelProperty(value = "count")
    private Integer count;

}
