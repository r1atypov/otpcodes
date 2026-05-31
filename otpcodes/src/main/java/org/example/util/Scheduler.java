package org.example.util;



import org.example.service.OtpService;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Scheduler {
    public static void start(OtpService otpService) {
        var scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(
                otpService::expireOld,
                60, // initial delay
                60, // every 60 seconds
                TimeUnit.SECONDS
        );
    }
}
