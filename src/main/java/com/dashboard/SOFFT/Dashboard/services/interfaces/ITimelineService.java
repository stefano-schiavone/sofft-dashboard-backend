package com.dashboard.SOFFT.Dashboard.services.interfaces;

import com.dashboard.SOFFT.Dashboard.dto.TimelineSummary;
import java.time.LocalDateTime;

public interface ITimelineService {
    TimelineSummary getTimelineSummary(LocalDateTime startDate, LocalDateTime endDate);
}
