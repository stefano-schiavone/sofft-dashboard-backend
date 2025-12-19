package com.dashboard.SOFFT.Dashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.dashboard.SOFFT")
@EnableAsync
@EnableCaching
@EnableScheduling
public class SofftDashboardApplication {
   public static void main(String[] args) {
      SpringApplication.run(SofftDashboardApplication.class, args);
   }
}
