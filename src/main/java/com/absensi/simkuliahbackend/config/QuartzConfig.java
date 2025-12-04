package com.absensi.simkuliahbackend.config;

import com.absensi.simkuliahbackend.scheduler.jobs.ProcessAttendanceSessionJob;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuartzConfig {

    private static final String ATTENDANCE_JOB_IDENTITY = "processAttendanceSessionJob";
    private static final String ATTENDANCE_TRIGGER_IDENTITY = "processAttendanceSessionTrigger";
    private static final String ATTENDANCE_GROUP = "attendanceGroup";

    @Bean
    public JobDetail proccessAttendanceSessionJobDetail() {
        return JobBuilder.newJob(ProcessAttendanceSessionJob.class)
            .withIdentity(ATTENDANCE_JOB_IDENTITY, ATTENDANCE_GROUP)
            .storeDurably()
            .withDescription("Job to open and close attendance session and mark absenses.")
            .build();
    }

    @Bean
    public Trigger processAttendanceSessionTrigger(JobDetail proccessAttendanceSessionJobDetail){
        return TriggerBuilder.newTrigger()
            .forJob(proccessAttendanceSessionJobDetail)
            .withIdentity(ATTENDANCE_TRIGGER_IDENTITY, ATTENDANCE_GROUP)
            .withDescription("Trigger running every minute for attendance proccessing.")
            .withSchedule(CronScheduleBuilder.cronSchedule("0 * * * * ?")
                .withMisfireHandlingInstructionFireAndProceed())
            .build();
    }
}
