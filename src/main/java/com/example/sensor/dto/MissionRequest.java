package com.example.sensor.dto;

import lombok.Data;

@Data
public class MissionRequest {
    private String sensorType;      // "LM35", "CDS", "DHT11" 등
    private int analogPin;           // A0, A1, A2... (0, 1, 2로 표현)
    private int sampleCount;         // 측정 횟수 (기본 10회)
    private int sampleInterval;      // 샘플링 간격 ms (기본 100ms)
    private String testCondition;    // "ROOM_TEMP", "BRIGHT", "DARK" 등
}
