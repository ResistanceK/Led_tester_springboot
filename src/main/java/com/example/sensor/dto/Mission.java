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
public class Mission {
    private Long id;
    private String title;                    // 미션 제목
    private String description;              // 미션 설명
    private List<String> materials;          // 필요 재료 목록
    private String sensorType;               // 센서 종류
    private int analogPin;                   // 아날로그 핀
    private ValidationCriteria criteria;     // 검증 기준
    private String difficulty;               // 난이도 (EASY, MEDIUM, HARD)
    private boolean active;                  // 활성화 여부
}
