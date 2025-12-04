package com.example.sensor.service;

import com.example.sensor.dto.Mission;
import com.example.sensor.dto.ValidationCriteria;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class MissionRepository {
    
    private final Map<Long, Mission> missions = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public MissionRepository() {
        // 초기 샘플 미션 추가
        initializeSampleMissions();
    }

    private void initializeSampleMissions() {
        // ========== 카테고리 1: 온도센서 기초 ==========
        
        // 미션 1: LM35 실온 측정
        Mission mission1 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[기초] 실내 온도 측정하기")
                .description("LM35 온도센서를 사용하여 현재 실내 온도를 측정하세요.")
                .materials(Arrays.asList("LM35 온도센서", "점퍼선 3개", "브레드보드"))
                .sensorType("LM35")
                .analogPin(0)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(0.15)
                        .maxVoltage(0.35)
                        .maxStdDev(5.0)
                        .minTemperature(15.0)
                        .maxTemperature(35.0)
                        .sampleCount(10)
                        .sampleInterval(100)
                        .build())
                .difficulty("EASY")
                .active(true)
                .build();

        // 미션 2: LM35 손 온도 측정
        Mission mission2 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[기초] 손의 온도 측정하기")
                .description("LM35 센서에 손을 가까이 대고 체온을 측정하세요. (30°C 이상)")
                .materials(Arrays.asList("LM35 온도센서", "점퍼선 3개", "브레드보드"))
                .sensorType("LM35")
                .analogPin(0)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(0.30)
                        .maxVoltage(0.45)
                        .maxStdDev(5.0)
                        .minTemperature(30.0)
                        .maxTemperature(40.0)
                        .sampleCount(15)
                        .sampleInterval(100)
                        .build())
                .difficulty("EASY")
                .active(true)
                .build();

        // 미션 3: LM35 고온 측정
        Mission mission3 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[중급] 따뜻한 물 온도 측정")
                .description("LM35을 따뜻한 물 근처에 배치하여 35°C 이상의 온도를 측정하세요.")
                .materials(Arrays.asList("LM35 온도센서", "점퍼선 3개", "브레드보드", "따뜻한 물"))
                .sensorType("LM35")
                .analogPin(0)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(0.35)
                        .maxVoltage(0.60)
                        .maxStdDev(5.0)
                        .minTemperature(35.0)
                        .maxTemperature(60.0)
                        .sampleCount(10)
                        .sampleInterval(100)
                        .build())
                .difficulty("MEDIUM")
                .active(true)
                .build();

        // 미션 4: LM35 저온 측정
        Mission mission4 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[중급] 차가운 환경 온도 측정")
                .description("LM35을 차가운 물이나 얼음 근처에 배치하여 저온을 측정하세요.")
                .materials(Arrays.asList("LM35 온도센서", "점퍼선 3개", "브레드보드", "얼음물"))
                .sensorType("LM35")
                .analogPin(0)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(0.0)
                        .maxVoltage(0.15)
                        .maxStdDev(5.0)
                        .minTemperature(0.0)
                        .maxTemperature(15.0)
                        .sampleCount(10)
                        .sampleInterval(100)
                        .build())
                .difficulty("MEDIUM")
                .active(true)
                .build();

        // 미션 5: LM35 정밀 측정
        Mission mission5 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[고급] 안정적인 온도 측정")
                .description("센서를 안정적으로 배치하여 노이즈가 매우 낮은 측정을 수행하세요.")
                .materials(Arrays.asList("LM35 온도센서", "점퍼선 3개", "브레드보드", "테이프"))
                .sensorType("LM35")
                .analogPin(0)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(0.15)
                        .maxVoltage(0.35)
                        .maxStdDev(2.0)  // 매우 낮은 노이즈 요구
                        .minTemperature(15.0)
                        .maxTemperature(35.0)
                        .sampleCount(20)
                        .sampleInterval(150)
                        .build())
                .difficulty("HARD")
                .active(true)
                .build();

        // ========== 카테고리 2: 조도센서 ==========

        // 미션 6: CDS 밝은 환경
        Mission mission6 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[기초] 밝은 환경 감지하기")
                .description("CDS 조도센서를 밝은 곳에 배치하여 높은 조도를 측정하세요.")
                .materials(Arrays.asList("CDS 조도센서", "저항 10kΩ", "점퍼선 3개", "브레드보드"))
                .sensorType("CDS")
                .analogPin(1)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(0.0)
                        .maxVoltage(1.5)
                        .maxStdDev(8.0)
                        .minLightLevel(70)
                        .maxLightLevel(100)
                        .sampleCount(10)
                        .sampleInterval(100)
                        .build())
                .difficulty("EASY")
                .active(true)
                .build();

        // 미션 7: CDS 어두운 환경
        Mission mission7 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[기초] 어두운 환경 감지하기")
                .description("CDS 센서를 손으로 가리거나 어두운 곳에 배치하여 낮은 조도를 측정하세요.")
                .materials(Arrays.asList("CDS 조도센서", "저항 10kΩ", "점퍼선 3개", "브레드보드"))
                .sensorType("CDS")
                .analogPin(1)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(3.5)
                        .maxVoltage(5.0)
                        .maxStdDev(8.0)
                        .minLightLevel(0)
                        .maxLightLevel(30)
                        .sampleCount(10)
                        .sampleInterval(100)
                        .build())
                .difficulty("EASY")
                .active(true)
                .build();

        // 미션 8: CDS 보통 조도
        Mission mission8 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[중급] 실내 조도 측정하기")
                .description("일반적인 실내 환경의 조도를 측정하세요.")
                .materials(Arrays.asList("CDS 조도센서", "저항 10kΩ", "점퍼선 3개", "브레드보드"))
                .sensorType("CDS")
                .analogPin(1)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(1.5)
                        .maxVoltage(3.5)
                        .maxStdDev(8.0)
                        .minLightLevel(30)
                        .maxLightLevel(70)
                        .sampleCount(10)
                        .sampleInterval(100)
                        .build())
                .difficulty("MEDIUM")
                .active(true)
                .build();

        // 미션 9: CDS 빠른 변화 감지
        Mission mission9 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[중급] 조도 변화 빠르게 감지하기")
                .description("짧은 간격으로 조도를 측정하여 빠른 변화를 감지하세요.")
                .materials(Arrays.asList("CDS 조도센서", "저항 10kΩ", "점퍼선 3개", "브레드보드"))
                .sensorType("CDS")
                .analogPin(1)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(0.0)
                        .maxVoltage(5.0)
                        .maxStdDev(10.0)
                        .minLightLevel(0)
                        .maxLightLevel(100)
                        .sampleCount(20)
                        .sampleInterval(50)  // 빠른 측정
                        .build())
                .difficulty("MEDIUM")
                .active(true)
                .build();

        // 미션 10: CDS 안정적 측정
        Mission mission10 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[고급] 안정적인 조도 측정")
                .description("조도 센서를 고정하여 노이즈가 적은 안정적인 측정을 수행하세요.")
                .materials(Arrays.asList("CDS 조도센서", "저항 10kΩ", "점퍼선 3개", "브레드보드", "테이프"))
                .sensorType("CDS")
                .analogPin(1)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(1.5)
                        .maxVoltage(3.5)
                        .maxStdDev(5.0)  // 낮은 노이즈
                        .minLightLevel(30)
                        .maxLightLevel(70)
                        .sampleCount(15)
                        .sampleInterval(100)
                        .build())
                .difficulty("HARD")
                .active(true)
                .build();

        // ========== 카테고리 3: 회로 안정성 테스트 ==========

        // 미션 11: 저노이즈 회로 제작
        Mission mission11 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[고급] 저노이즈 회로 만들기")
                .description("LM35 센서 회로를 깔끔하게 배선하여 표준편차 3.0 이하를 달성하세요.")
                .materials(Arrays.asList("LM35 온도센서", "점퍼선 3개", "브레드보드"))
                .sensorType("LM35")
                .analogPin(0)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(0.15)
                        .maxVoltage(0.35)
                        .maxStdDev(3.0)
                        .minTemperature(15.0)
                        .maxTemperature(35.0)
                        .sampleCount(20)
                        .sampleInterval(100)
                        .build())
                .difficulty("HARD")
                .active(true)
                .build();

        // 미션 12: 장시간 측정
        Mission mission12 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[중급] 장시간 안정 측정")
                .description("30회 이상 측정하여 회로의 안정성을 검증하세요.")
                .materials(Arrays.asList("LM35 온도센서", "점퍼선 3개", "브레드보드"))
                .sensorType("LM35")
                .analogPin(0)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(0.15)
                        .maxVoltage(0.35)
                        .maxStdDev(5.0)
                        .minTemperature(15.0)
                        .maxTemperature(35.0)
                        .sampleCount(30)
                        .sampleInterval(100)
                        .build())
                .difficulty("MEDIUM")
                .active(true)
                .build();

        // ========== 카테고리 4: 다양한 핀 활용 ==========

        // 미션 13: A1 핀 활용
        Mission mission13 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[기초] A1 핀에 온도센서 연결")
                .description("LM35 센서를 A1 핀에 연결하고 실온을 측정하세요.")
                .materials(Arrays.asList("LM35 온도센서", "점퍼선 3개", "브레드보드"))
                .sensorType("LM35")
                .analogPin(1)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(0.15)
                        .maxVoltage(0.35)
                        .maxStdDev(5.0)
                        .minTemperature(15.0)
                        .maxTemperature(35.0)
                        .sampleCount(10)
                        .sampleInterval(100)
                        .build())
                .difficulty("EASY")
                .active(true)
                .build();

        // 미션 14: A2 핀 조도센서
        Mission mission14 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[기초] A2 핀에 조도센서 연결")
                .description("CDS 센서를 A2 핀에 연결하고 밝은 환경을 감지하세요.")
                .materials(Arrays.asList("CDS 조도센서", "저항 10kΩ", "점퍼선 3개", "브레드보드"))
                .sensorType("CDS")
                .analogPin(2)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(0.0)
                        .maxVoltage(1.5)
                        .maxStdDev(8.0)
                        .minLightLevel(70)
                        .maxLightLevel(100)
                        .sampleCount(10)
                        .sampleInterval(100)
                        .build())
                .difficulty("EASY")
                .active(true)
                .build();

        // 미션 15: A3 핀 정밀 온도
        Mission mission15 = Mission.builder()
                .id(idGenerator.getAndIncrement())
                .title("[고급] A3 핀 정밀 온도 측정")
                .description("A3 핀에 LM35를 연결하고 노이즈 2.5 이하로 정밀 측정하세요.")
                .materials(Arrays.asList("LM35 온도센서", "점퍼선 3개", "브레드보드", "테이프"))
                .sensorType("LM35")
                .analogPin(3)
                .criteria(ValidationCriteria.builder()
                        .minVoltage(0.15)
                        .maxVoltage(0.35)
                        .maxStdDev(2.5)
                        .minTemperature(15.0)
                        .maxTemperature(35.0)
                        .sampleCount(20)
                        .sampleInterval(100)
                        .build())
                .difficulty("HARD")
                .active(true)
                .build();

        // 모든 미션 저장
        missions.put(mission1.getId(), mission1);
        missions.put(mission2.getId(), mission2);
        missions.put(mission3.getId(), mission3);
        missions.put(mission4.getId(), mission4);
        missions.put(mission5.getId(), mission5);
        missions.put(mission6.getId(), mission6);
        missions.put(mission7.getId(), mission7);
        missions.put(mission8.getId(), mission8);
        missions.put(mission9.getId(), mission9);
        missions.put(mission10.getId(), mission10);
        missions.put(mission11.getId(), mission11);
        missions.put(mission12.getId(), mission12);
        missions.put(mission13.getId(), mission13);
        missions.put(mission14.getId(), mission14);
        missions.put(mission15.getId(), mission15);
    }

    public List<Mission> findAll() {
        return new ArrayList<>(missions.values());
    }

    public List<Mission> findAllActive() {
        return missions.values().stream()
                .filter(Mission::isActive)
                .collect(Collectors.toList());
    }

    public Optional<Mission> findById(Long id) {
        return Optional.ofNullable(missions.get(id));
    }

    public Mission save(Mission mission) {
        if (mission.getId() == null) {
            mission.setId(idGenerator.getAndIncrement());
        }
        missions.put(mission.getId(), mission);
        return mission;
    }

    public void deleteById(Long id) {
        missions.remove(id);
    }

    public boolean existsById(Long id) {
        return missions.containsKey(id);
    }
}
