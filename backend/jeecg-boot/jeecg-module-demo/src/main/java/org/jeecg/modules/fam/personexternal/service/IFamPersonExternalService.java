package org.jeecg.modules.fam.personexternal.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.fam.personexternal.entity.FamPersonExternal;

/**
 * @Description: fam_person_external
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
public interface IFamPersonExternalService extends IService<FamPersonExternal> {

    public int savePerson(FamPersonExternal famPersonExternal);

    public int updatePersonById(FamPersonExternal famPersonExternal);

    public int removePersonById(String id);
}
