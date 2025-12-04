package com.example.sensor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MissionResponse {
    private boolean success;
    private String sensorType;
    private List<Integer> rawValues;     // analogRead() 원본 값들
    private double averageValue;         // 평균값
    private double voltage;              // 전압 (V)
    private double standardDeviation;    // 표준편차
    private String result;               // "PASS" or "FAIL"
    private String message;              // 판정 이유
    private SensorReading sensorReading; // 센서별 해석값
}
