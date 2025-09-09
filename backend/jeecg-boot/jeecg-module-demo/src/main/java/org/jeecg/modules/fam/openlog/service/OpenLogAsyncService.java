package org.jeecg.modules.fam.openlog.service;

import org.jeecg.modules.fam.dev.entity.FamDev;
import org.jeecg.modules.fam.openlog.entity.FamOpenLog;
import org.jeecg.modules.fam.openlog.service.impl.FamOpenLogTimeServiceImpl;
import org.jeecg.modules.fam.personexternal.entity.FamPersonExternal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @Description: fam_open_log
 * @Author: On1on
 * @Date: 2024-09-17
 * @Version: V1.0
 */
@Service
public class OpenLogAsyncService implements ApplicationListener<LogTaskEvent> {

    private final static Logger logger = LoggerFactory.getLogger(OpenLogAsyncService.class);

    private final Queue<LogTask> logQueue = new ConcurrentLinkedQueue<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    @Autowired
    private IFamOpenLogService openLogService;
    @Autowired
    private IFamOpenLogTimeService openLogTimeService;
    @Autowired
    private IFamOpenLogDevService openLogDevService;

    @PostConstruct
    public void init() {
        scheduler.scheduleAtFixedRate(this::processQueue, 0, 1000, TimeUnit.MILLISECONDS);
    }

    @PreDestroy
    public void shutdownScheduler() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void onApplicationEvent(LogTaskEvent event) {
        logQueue.offer(new LogTask(
                event.getPerson(),
                event.getDevice(),
                event.getAccessTime()
        ));
    }

    private void processQueue() {
        while (!logQueue.isEmpty()) {
            LogTask task = logQueue.poll();
            if (task != null) {
                processSingleTask(task);
            }
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    private void processSingleTask(LogTask task) {
        try {
            FamOpenLog openLog = createOpenLog(task.person, task.device);
            openLogService.save(openLog);

            // 格式化日期
            String formattedDate = task.accessTime.format(DateTimeFormatter.ofPattern("yyyyMM"));

            openLogTimeService.updateFamOpenLogTimeCount(task.person.getSysOrgCode(), formattedDate);
            openLogDevService.updateFamOpenLogDevCount(
                    task.device.getName(),
                    task.person.getSysOrgCode(),
                    formattedDate
            );
        } catch (Exception e) {
            logger.error("处理日志任务失败: person={}, device={}, time={}",
                    task.person.getId(), task.device.getId(), task.accessTime, e);
        }
    }

    private FamOpenLog createOpenLog(FamPersonExternal person, FamDev device) {
        FamOpenLog log = new FamOpenLog();
        log.setUserId(person.getId());
        log.setOpenType("600");
        log.setDevId(device.getId());
        log.setDevName(device.getName());
        log.setSysOrgCode(person.getSysOrgCode());
        log.setUserName(person.getName());
        log.setDeptId(person.getSysOrgCode());
        log.setAccount(person.getIdnum());
        log.setDeptName(person.getOrgName());
        log.setCreateBy(person.getCreateBy());
        log.setPersonType(3);
        return log;
    }

    private static class LogTask {
        final FamPersonExternal person;
        final FamDev device;
        final LocalDateTime accessTime;

        LogTask(FamPersonExternal person, FamDev device, LocalDateTime accessTime) {
            this.person = person;
            this.device = device;
            this.accessTime = accessTime;
        }
    }
}
