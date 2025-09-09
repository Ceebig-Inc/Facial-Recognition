package org.jeecg.modules.fam.pergrp.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.modules.fam.pergrp.entity.FamPermissionGrp;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class FamPermissionGrpVO extends FamPermissionGrp {
    private String bindUser;
    private String bindExUser;
    private String bindDev;
}
