package com.example.sensor.service;

import com.example.sensor.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MissionService {

    private final MissionRepository missionRepository;
    private final SensorMissionService sensorMissionService;

    public List<Mission> getAllMissions() {
        return missionRepository.findAll();
    }

    public List<Mission> getActiveMissions() {
        return missionRepository.findAllActive();
    }

    public Optional<Mission> getMissionById(Long id) {
        return missionRepository.findById(id);
    }

    public Mission createMission(Mission mission) {
        mission.setActive(true);
        return missionRepository.save(mission);
    }

    public Mission updateMission(Mission mission) {
        if (!missionRepository.existsById(mission.getId())) {
            throw new RuntimeException("Mission not found: " + mission.getId());
        }
        return missionRepository.save(mission);
    }

    public void deleteMission(Long id) {
        missionRepository.deleteById(id);
    }

    public MissionResponse executeMission(Long missionId) {
        // 미션 조회
        Optional<Mission> missionOpt = missionRepository.findById(missionId);
        if (missionOpt.isEmpty()) {
            return MissionResponse.builder()
                    .success(false)
                    .result("ERROR")
                    .message("미션을 찾을 수 없습니다: " + missionId)
                    .build();
        }

        Mission mission = missionOpt.get();
        ValidationCriteria criteria = mission.getCriteria();

        // MissionRequest 생성
        MissionRequest request = new MissionRequest();
        request.setSensorType(mission.getSensorType());
        request.setAnalogPin(mission.getAnalogPin());
        request.setSampleCount(criteria.getSampleCount());
        request.setSampleInterval(criteria.getSampleInterval());

        // 센서 미션 실행
        MissionResponse response = sensorMissionService.executeMissionWithCriteria(request, criteria);

        // 미션 정보 추가
        if (response.isSuccess()) {
            String detailedMessage = String.format(
                    "[%s] %s\n결과: %s",
                    mission.getTitle(),
                    response.getMessage(),
                    response.getResult().equals("PASS") ? "✅ 미션 성공!" : "❌ 미션 실패"
            );
            response.setMessage(detailedMessage);
        }

        return response;
    }
}
