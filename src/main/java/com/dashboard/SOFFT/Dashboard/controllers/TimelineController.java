package com.dashboard.SOFFT.Dashboard.controllers;

import com.dashboard.SOFFT.Dashboard.dto.TimelineSummary;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ITimelineService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/timeline")
@RequiredArgsConstructor
public class TimelineController {
     private final ITimelineService timelineService;

    @GetMapping
    public TimelineSummary getTimelineSummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate
    ) {
        
        if (startDate != null && endDate == null) {
            endDate = LocalDateTime.now();
        }

        return timelineService.getTimelineSummary(startDate, endDate);
    }
}
