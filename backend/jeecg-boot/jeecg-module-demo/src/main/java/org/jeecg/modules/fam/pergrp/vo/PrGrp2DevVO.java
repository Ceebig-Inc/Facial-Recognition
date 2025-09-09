package org.jeecg.modules.fam.pergrp.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecg.modules.fam.pergrp.entity.FamPermissionGrp;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class PrGrp2DevVO extends FamPermissionGrp {
    private List<String> devNameList;
    private String normalPlan;
    private String holidayPlan;
}
