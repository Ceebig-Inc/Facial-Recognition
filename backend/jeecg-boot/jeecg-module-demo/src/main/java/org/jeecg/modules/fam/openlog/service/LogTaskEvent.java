package org.jeecg.modules.fam.openlog.service;

import lombok.Getter;
import org.jeecg.modules.fam.dev.entity.FamDev;
import org.jeecg.modules.fam.personexternal.entity.FamPersonExternal;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;

/**
 * @author On1on
 */
public class LogTaskEvent extends ApplicationEvent {
    @Getter
    private final FamPersonExternal person;
    @Getter
    private final FamDev device;
    @Getter
    private final LocalDateTime accessTime;

    public LogTaskEvent(Object source, FamPersonExternal person, FamDev device, LocalDateTime accessTime) {
        super(source);
        this.person = person;
        this.device = device;
        this.accessTime = accessTime;
    }

}