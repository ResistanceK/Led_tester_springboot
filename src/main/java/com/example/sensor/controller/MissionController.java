package com.example.sensor.controller;

import com.example.sensor.dto.Mission;
import com.example.sensor.dto.MissionResponse;
import com.example.sensor.service.MissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mission")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MissionController {

    private final MissionService missionService;

    /**
     * 모든 미션 조회
     */
    @GetMapping
    public ResponseEntity<List<Mission>> getAllMissions() {
        return ResponseEntity.ok(missionService.getAllMissions());
    }

    /**
     * 활성화된 미션만 조회 (사용자용)
     */
    @GetMapping("/active")
    public ResponseEntity<List<Mission>> getActiveMissions() {
        return ResponseEntity.ok(missionService.getActiveMissions());
    }

    /**
     * 특정 미션 조회
     */
    @GetMapping("/{id}")
    public ResponseEntity<Mission> getMission(@PathVariable Long id) {
        return missionService.getMissionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 미션 생성 (관리자용)
     */
    @PostMapping
    public ResponseEntity<Mission> createMission(@RequestBody Mission mission) {
        Mission created = missionService.createMission(mission);
        return ResponseEntity.ok(created);
    }

    /**
     * 미션 수정 (관리자용)
     */
    @PutMapping("/{id}")
    public ResponseEntity<Mission> updateMission(@PathVariable Long id, @RequestBody Mission mission) {
        mission.setId(id);
        Mission updated = missionService.updateMission(mission);
        return ResponseEntity.ok(updated);
    }

    /**
     * 미션 삭제 (관리자용)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMission(@PathVariable Long id) {
        missionService.deleteMission(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 미션 실행 (핵심 기능)
     */
    @PostMapping("/{id}/execute")
    public ResponseEntity<MissionResponse> executeMission(@PathVariable Long id) {
        MissionResponse response = missionService.executeMission(id);
        return ResponseEntity.ok(response);
    }
}
