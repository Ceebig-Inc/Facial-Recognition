package org.jeecg.modules.fam.pergrp.vo;

import lombok.Data;

import java.util.List;

@Data
public class FamPrUserSeVo {
    private List<PrDev2GrpVO> devList;
    private List<PrGrp2DevVO> grpList;
}
