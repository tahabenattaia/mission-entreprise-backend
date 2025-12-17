package com.example.missionentreprise.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceStatisticsDTO {
    private long total;
    private long present;
    private long absent;
    private double percentage;
}
