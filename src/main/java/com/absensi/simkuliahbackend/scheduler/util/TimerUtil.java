package com.absensi.simkuliahbackend.scheduler.util;

import com.absensi.simkuliahbackend.scheduler.info.TimerInfo;
import org.quartz.JobBuilder;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;

public final class TimerUtil {
    private TimerUtil() {}

    public static JobDetail buildJobDetail(final Class jobClass, final TimerInfo timerInfo){
        final var jobDataMap = new JobDataMap();
        jobDataMap.put(jobClass.getSimpleName(), timerInfo);

        return JobBuilder
            .newJob(jobClass)
            .withIdentity(jobClass.getSimpleName())
            .setJobData(jobDataMap)
            .build();
    }
}
