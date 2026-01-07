package com.dashboard.SOFFT.Dashboard.dto;

import java.time.OffsetDateTime;

public class AnomalyDTO {
public String id;
public String type;
public String category;
public String level;
public String rootCause;
public OffsetDateTime detectedAt;
public int relatedCount;
}
