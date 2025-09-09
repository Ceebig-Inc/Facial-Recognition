package org.jeecg.modules.dashboard.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Data
public class DashboardTotal implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 员工数量
     */
    @Excel(name = "员工数量", width = 15)
    @ApiModelProperty(value = "员工数量")
    private Long employeeCount;

    /**
     * 访问者数量
     */
    @Excel(name = "访问者数量", width = 15)
    @ApiModelProperty(value = "访问者数量")
    private Integer visitorCount;

    /**
     * 门禁数量
     */
    @Excel(name = "门禁数量", width = 15)
    @ApiModelProperty(value = "门禁数量")
    private Integer entranceCount;

    /**
     * 门闸数量
     */
    @Excel(name = "门闸数量", width = 15)
    @ApiModelProperty(value = "门闸数量")
    private Integer gateCount;

    /**
     * 权限组未过期数量
     */
    @Excel(name = "权限组未过期数量", width = 15)
    @ApiModelProperty(value = "权限组未过期数量")
    private Integer activePrGroupCount;

    /**
     * 权限组已过期数量
     */
    @Excel(name = "权限组已过期数量", width = 15)
    @ApiModelProperty(value = "权限组已过期数量")
    private Integer expiredPrGroupCount;

    /**
     * 昨日远程开门次数
     */
    @Excel(name = "昨日远程开门次数", width = 15)
    @ApiModelProperty(value = "昨日远程开门次数")
    private Integer yesterdayRemoteOpenCount;

    /**
     * 今日远程开门次数
     */
    @Excel(name = "今日远程开门次数", width = 15)
    @ApiModelProperty(value = "今日远程开门次数")
    private Integer todayRemoteOpenCount;
}
