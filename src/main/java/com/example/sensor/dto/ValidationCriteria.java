package com.example.sensor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationCriteria {
    private double minVoltage;          // 최소 전압
    private double maxVoltage;          // 최대 전압
    private double maxStdDev;           // 최대 표준편차 (노이즈)
    private Double minTemperature;      // 최소 온도 (optional)
    private Double maxTemperature;      // 최대 온도 (optional)
    private Integer minLightLevel;      // 최소 조도 (optional)
    private Integer maxLightLevel;      // 최대 조도 (optional)
    private int sampleCount;            // 측정 횟수
    private int sampleInterval;         // 측정 간격 (ms)
}
