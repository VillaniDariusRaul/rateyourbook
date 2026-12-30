package com.villanidarius.rateyourbook.rating;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class AverageRatingJob {

    private final RatingService service;

    //runs once at startup, then every minute
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.MINUTES)
    public void recalculateAverages() {
        int updated = service.recalculateAverages();
        log.info("Average ratings recalculated, {} books updated", updated);
    }
}
