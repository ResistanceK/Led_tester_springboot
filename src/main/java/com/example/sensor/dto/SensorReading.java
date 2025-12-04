package com.example.sensor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorReading {
    private Double temperature;  // 온도 (°C) - LM35, DHT11
    private Double humidity;     // 습도 (%) - DHT11
    private Integer lightLevel;  // 조도 레벨 (0-100) - CDS
    private String status;       // "정상", "어두움", "밝음" 등
}
