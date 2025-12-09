package com.udhayan.flagship.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class DashboardStatsDTO {
    private long totalUsers;
    private long activeUsers;
    private List<Integer> monthlyGrowth; // Dummy data for the chart
}