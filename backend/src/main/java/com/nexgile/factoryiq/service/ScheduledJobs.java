package com.nexgile.factoryiq.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Background jobs. Switch off with app.jobs.enabled=false (done in tests). */
@Component
@ConditionalOnProperty(name = "app.jobs.enabled", havingValue = "true", matchIfMissing = true)
public class ScheduledJobs {
    private final NotificationService notifications;
    private final ReportService reports;

    public ScheduledJobs(NotificationService notifications, ReportService reports) {
        this.notifications = notifications;
        this.reports = reports;
    }

    /** Certification expiry, late POs/shipments, low stock - every 6 hours, first run 30s after start. */
    @Scheduled(initialDelay = 30_000, fixedRate = 6 * 3600 * 1000L)
    public void riskScan() {
        notifications.scanRisks();
    }

    /** Scheduled exports of saved reports (DAILY / WEEKLY on Mondays) at 02:00. */
    @Scheduled(cron = "0 0 2 * * *")
    public void scheduledExports() {
        reports.runScheduledExports();
    }
}
