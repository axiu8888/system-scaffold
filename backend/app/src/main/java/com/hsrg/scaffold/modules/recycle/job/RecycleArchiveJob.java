package com.hsrg.scaffold.modules.recycle.job;

import com.hsrg.scaffold.modules.recycle.service.RecycleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "scaffold.recycle", name = "archive-enabled", havingValue = "true", matchIfMissing = true)
public class RecycleArchiveJob {

    private final RecycleService recycleService;

    @Scheduled(cron = "${scaffold.recycle.cron:0 0 2 * * ?}")
    public void archiveExpired() {
        int count = recycleService.archiveExpired();
        if (count > 0) {
            log.info("Recycle archive job archived {} expired records", count);
        }
    }
}
