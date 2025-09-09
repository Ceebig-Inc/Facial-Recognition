package org.jeecg.modules.fam.pergrp.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecg.modules.fam.dev.entity.FamDev;

@EqualsAndHashCode(callSuper = true)
@Data
public class PrDev2GrpVO extends FamDev {
    private String normalPlan;
    private String holidayPlan;
}
