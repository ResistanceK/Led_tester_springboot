package com.example.sensor.controller;

import com.example.sensor.dto.MissionRequest;
import com.example.sensor.dto.MissionResponse;
import com.example.sensor.service.SensorMissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sensor")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SensorMissionController {

    private final SensorMissionService sensorMissionService;

    /**
     * 센서 미션 생성 및 전송
     */
    @PostMapping("/mission")
    public ResponseEntity<MissionResponse> createMission(@RequestBody MissionRequest request) {
        MissionResponse response = sensorMissionService.executeMission(request);
        return ResponseEntity.ok(response);
    }

    /**
     * 사용 가능한 센서 목록 조회
     */
    @GetMapping("/sensors")
    public ResponseEntity<?> getAvailableSensors() {
        return ResponseEntity.ok(sensorMissionService.getAvailableSensors());
    }

    /**
     * 아두이노 연결 상태 확인
     */
    @GetMapping("/status")
    public ResponseEntity<?> checkArduinoStatus() {
        return ResponseEntity.ok(sensorMissionService.checkConnection());
    }
}
