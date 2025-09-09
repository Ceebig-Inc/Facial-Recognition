package org.jeecg.modules.fam.pergrp.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class MordianPermissionGrp implements Serializable {
    private static final long serialVersionUID = 1L;

    // 权限组ID
    private String groupId;

    // 权限组名称
    private String groupName;

    // 是否包含所有成员
    private boolean allMemberFlag;

    // 是否系统默认
    private boolean systemDefault;

    // 人员 ID 列表
    private List<Long> personIds;

    // 第三方人员 ID 列表
    private List<Long> tpPersonIds;

    // 部门 ID 列表
    private List<Long> deptIds;

    // 第三方部门 ID 列表
    private List<Long> tpDeptIds;

    // 外部 ID 列表
    private List<Long> externalIds;

    // 设备 ID 列表
    private List<Long> deviceIds;

    // 开门的工作日（周几）
    private List<Integer> openWeekDays;

    // 开始日期
    private String beginDay;

    // 结束日期
    private String endDay;

    // 开门时间段列表
    private List<GroupPeriod> groupPeriodList;

    @Data
    public static class GroupPeriod implements Serializable {
        private static final long serialVersionUID = 1L;

        // 时间段索引
        private int timeIndex;

        // 开始时间
        private String beginTime;

        // 结束时间
        private String endTime;
    }
}
