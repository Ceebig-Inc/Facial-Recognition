package org.jeecg.modules.fam.timezones.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.fam.timezones.entity.FamTimezones;
import org.jeecg.modules.fam.timezones.service.IFamTimezonesService;
import org.jeecg.modules.utils.MoredianRequestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author On1on
 */
@Api(tags = "fam_dev")
@RestController
@RequestMapping("/dev/timezones")
@Slf4j
public class FamTimezonesController extends JeecgController<FamTimezones, IFamTimezonesService> {

    @Autowired
    private IFamTimezonesService famTimezonesService;

    @AutoLog("fam_dev-编辑")
    @ApiOperation("fam_dev-编辑")
    @RequestMapping(value = "/update", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> update(@RequestBody FamTimezones famTimezones) {
        FamTimezones existingRecord = famTimezonesService.getOne(
                new QueryWrapper<FamTimezones>().eq("device_id", famTimezones.getDeviceId())
        );
        if (existingRecord != null) {
            famTimezones.setId(existingRecord.getId());
            famTimezonesService.updateById(famTimezones);
        } else {
            famTimezonesService.save(famTimezones);
        }
        MoredianRequestUtils.setTimezone(famTimezones);
        return Result.OK("Success!");
    }


    @ApiOperation("fam_dev-通过id查询")
    @GetMapping("/queryByDevId")
    public Result<FamTimezones> queryById(@RequestParam(name = "devId") String devId) {
        FamTimezones famTimezones = famTimezonesService.getOne(new QueryWrapper<FamTimezones>().eq("device_id", devId));
        if (famTimezones == null) {
            return Result.OK();
        }
        return Result.OK(famTimezones);
    }
}