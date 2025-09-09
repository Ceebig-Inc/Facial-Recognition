package org.jeecg.modules.dashboard.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Data
public class DashboardLogs implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 周设备开门排名
     */
    @Excel(name = "周设备开门排名", width = 15)
    @ApiModelProperty(value = "周设备开门排名")
    private Map<String, Long> devRankList;

    /**
     * 周历史记录
     */
    @Excel(name = "周历史记录", width = 15)
    @ApiModelProperty(value = "周历史记录")
    private List<Long> logsList;


}
