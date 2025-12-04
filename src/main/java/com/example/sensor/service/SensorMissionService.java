package com.example.sensor.service;

import com.example.sensor.dto.MissionRequest;
import com.example.sensor.dto.MissionResponse;
import com.example.sensor.dto.SensorReading;
import com.example.sensor.dto.ValidationCriteria;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensorMissionService {

    private final ArduinoSerialService arduinoSerialService;
    private final SensorValidator sensorValidator;
    private final ObjectMapper objectMapper;

    public MissionResponse executeMission(MissionRequest request) {
        try {
            // 미션 실행 전 연결 상태 재확인
            if (!arduinoSerialService.isConnected()) {
                log.warn("Arduino not connected, attempting to reconnect...");
                try {
                    arduinoSerialService.connect();
                } catch (Exception e) {
                    return MissionResponse.builder()
                            .success(false)
                            .result("ERROR")
                            .message("아두이노가 연결되어 있지 않습니다. 연결을 확인해주세요.")
                            .build();
                }
            }
            
            // 1. 미션 명령 생성
            String command = buildMissionCommand(request);
            log.info("Sending mission to Arduino: {}", command);

            // 2. 아두이노에 명령 전송 및 응답 수신
            String response = arduinoSerialService.sendCommand(command);
            log.info("Received from Arduino: {}", response);

            // 3. 응답 파싱 (JSON 형태로 받는다고 가정)
            List<Integer> rawValues = parseArduinoResponse(response);

            // 4. 통계 계산
            double average = calculateAverage(rawValues);
            double voltage = (average / 1023.0) * 5.0;
            double stdDev = calculateStandardDeviation(rawValues, average);

            // 5. 센서별 검증
            SensorReading sensorReading = interpretSensorValue(request.getSensorType(), voltage, average);
            boolean isValid = sensorValidator.validate(request.getSensorType(), 
                                                       request.getTestCondition(), 
                                                       voltage, 
                                                       stdDev);

            // 6. 응답 생성
            return MissionResponse.builder()
                    .success(true)
                    .sensorType(request.getSensorType())
                    .rawValues(rawValues)
                    .averageValue(average)
                    .voltage(voltage)
                    .standardDeviation(stdDev)
                    .result(isValid ? "PASS" : "FAIL")
                    .message(generateMessage(request.getSensorType(), isValid, voltage, stdDev))
                    .sensorReading(sensorReading)
                    .build();

        } catch (Exception e) {
            log.error("Mission execution failed", e);
            return MissionResponse.builder()
                    .success(false)
                    .result("ERROR")
                    .message("미션 실행 중 오류 발생: " + e.getMessage())
                    .build();
        }
    }

    private String buildMissionCommand(MissionRequest request) {
        // JSON 형태로 명령 전송
        Map<String, Object> command = new HashMap<>();
        command.put("type", "SENSOR_MISSION");
        command.put("sensor", request.getSensorType());
        command.put("pin", request.getAnalogPin());
        command.put("samples", request.getSampleCount() > 0 ? request.getSampleCount() : 10);
        command.put("interval", request.getSampleInterval() > 0 ? request.getSampleInterval() : 100);

        try {
            return objectMapper.writeValueAsString(command);
        } catch (Exception e) {
            // Fallback to simple format
            return String.format("READ:%d:%d:%d", 
                request.getAnalogPin(), 
                request.getSampleCount() > 0 ? request.getSampleCount() : 10,
                request.getSampleInterval() > 0 ? request.getSampleInterval() : 100);
        }
    }

    private List<Integer> parseArduinoResponse(String response) {
        List<Integer> values = new ArrayList<>();
        try {
            // JSON 형태: {"values": [250, 248, 251, ...]}
            Map<String, Object> jsonResponse = objectMapper.readValue(response, Map.class);
            List<Integer> vals = (List<Integer>) jsonResponse.get("values");
            return vals;
        } catch (Exception e) {
            // Fallback: 쉼표로 구분된 값들
            String[] parts = response.split(",");
            for (String part : parts) {
                try {
                    values.add(Integer.parseInt(part.trim()));
                } catch (NumberFormatException ex) {
                    log.warn("Failed to parse value: {}", part);
                }
            }
        }
        return values;
    }

    private double calculateAverage(List<Integer> values) {
        return values.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
    }

    private double calculateStandardDeviation(List<Integer> values, double mean) {
        double variance = values.stream()
                .mapToDouble(val -> Math.pow(val - mean, 2))
                .average()
                .orElse(0.0);
        return Math.sqrt(variance);
    }

    private SensorReading interpretSensorValue(String sensorType, double voltage, double rawValue) {
        SensorReading.SensorReadingBuilder builder = SensorReading.builder();

        switch (sensorType.toUpperCase()) {
            case "LM35":
                // LM35: 10mV/°C
                double temperature = voltage * 100.0;
                builder.temperature(temperature)
                       .status(getTemperatureStatus(temperature));
                break;

            case "CDS":
                // CDS: 값이 클수록 어두움
                int lightLevel = (int) ((1023 - rawValue) / 1023.0 * 100);
                builder.lightLevel(lightLevel)
                       .status(getLightStatus(lightLevel));
                break;

            case "DHT11":
                // DHT11은 디지털이므로 여기서는 단순 예시
                builder.temperature(25.0)
                       .humidity(60.0)
                       .status("정상");
                break;

            default:
                builder.status("알 수 없음");
        }

        return builder.build();
    }

    private String getTemperatureStatus(double temp) {
        if (temp < 15) return "저온";
        if (temp > 35) return "고온";
        return "정상";
    }

    private String getLightStatus(int lightLevel) {
        if (lightLevel < 30) return "어두움";
        if (lightLevel > 70) return "밝음";
        return "보통";
    }

    private String generateMessage(String sensorType, boolean isValid, double voltage, double stdDev) {
        if (!isValid) {
            if (stdDev > 10) {
                return "노이즈가 너무 큽니다. 회로 연결을 확인하세요.";
            }
            if (voltage < 0.1 || voltage > 4.9) {
                return "센서 출력값이 비정상 범위입니다. 연결을 확인하세요.";
            }
            return "센서 값이 예상 범위를 벗어났습니다.";
        }
        return "센서가 정상적으로 동작합니다.";
    }

    public List<Map<String, String>> getAvailableSensors() {
        List<Map<String, String>> sensors = new ArrayList<>();
        
        Map<String, String> lm35 = new HashMap<>();
        lm35.put("type", "LM35");
        lm35.put("name", "LM35 온도센서");
        lm35.put("description", "아날로그 온도 센서 (10mV/°C)");
        sensors.add(lm35);

        Map<String, String> cds = new HashMap<>();
        cds.put("type", "CDS");
        cds.put("name", "CDS 조도센서");
        cds.put("description", "빛의 밝기를 측정하는 포토레지스터");
        sensors.add(cds);

        Map<String, String> dht11 = new HashMap<>();
        dht11.put("type", "DHT11");
        dht11.put("name", "DHT11 온습도센서");
        dht11.put("description", "디지털 온습도 센서");
        sensors.add(dht11);

        return sensors;
    }

    public MissionResponse executeMissionWithCriteria(MissionRequest request, ValidationCriteria criteria) {
        try {
            // 미션 실행 전 연결 상태 재확인
            if (!arduinoSerialService.isConnected()) {
                log.warn("Arduino not connected, attempting to reconnect...");
                try {
                    arduinoSerialService.connect();
                } catch (Exception e) {
                    return MissionResponse.builder()
                            .success(false)
                            .result("ERROR")
                            .message("아두이노가 연결되어 있지 않습니다. 연결을 확인해주세요.")
                            .build();
                }
            }
            
            // 1. 미션 명령 생성
            String command = buildMissionCommand(request);
            log.info("Sending mission to Arduino: {}", command);

            // 2. 아두이노에 명령 전송 및 응답 수신
            String response = arduinoSerialService.sendCommand(command);
            log.info("Received from Arduino: {}", response);

            // 3. 응답 파싱
            List<Integer> rawValues = parseArduinoResponse(response);

            // 4. 통계 계산
            double average = calculateAverage(rawValues);
            double voltage = (average / 1023.0) * 5.0;
            double stdDev = calculateStandardDeviation(rawValues, average);

            // 5. 센서별 해석
            SensorReading sensorReading = interpretSensorValue(request.getSensorType(), voltage, average);
            
            // 6. 미션 기준으로 검증
            boolean isValid = validateWithCriteria(voltage, stdDev, sensorReading, criteria);

            // 7. 응답 생성
            return MissionResponse.builder()
                    .success(true)
                    .sensorType(request.getSensorType())
                    .rawValues(rawValues)
                    .averageValue(average)
                    .voltage(voltage)
                    .standardDeviation(stdDev)
                    .result(isValid ? "PASS" : "FAIL")
                    .message(generateMissionMessage(isValid, voltage, stdDev, sensorReading, criteria))
                    .sensorReading(sensorReading)
                    .build();

        } catch (Exception e) {
            log.error("Mission execution failed", e);
            return MissionResponse.builder()
                    .success(false)
                    .result("ERROR")
                    .message("미션 실행 중 오류 발생: " + e.getMessage())
                    .build();
        }
    }

    private boolean validateWithCriteria(double voltage, double stdDev, SensorReading reading, ValidationCriteria criteria) {
        // 전압 범위 확인
        if (voltage < criteria.getMinVoltage() || voltage > criteria.getMaxVoltage()) {
            return false;
        }

        // 노이즈 확인
        if (stdDev > criteria.getMaxStdDev()) {
            return false;
        }

        // 온도 범위 확인 (있는 경우)
        if (criteria.getMinTemperature() != null && reading.getTemperature() != null) {
            if (reading.getTemperature() < criteria.getMinTemperature() || 
                reading.getTemperature() > criteria.getMaxTemperature()) {
                return false;
            }
        }

        // 조도 범위 확인 (있는 경우)
        if (criteria.getMinLightLevel() != null && reading.getLightLevel() != null) {
            if (reading.getLightLevel() < criteria.getMinLightLevel() || 
                reading.getLightLevel() > criteria.getMaxLightLevel()) {
                return false;
            }
        }

        return true;
    }

    private String generateMissionMessage(boolean isValid, double voltage, double stdDev, 
                                         SensorReading reading, ValidationCriteria criteria) {
        if (!isValid) {
            StringBuilder msg = new StringBuilder();
            
            if (voltage < criteria.getMinVoltage() || voltage > criteria.getMaxVoltage()) {
                msg.append(String.format("전압이 범위를 벗어났습니다. (%.2fV, 기준: %.2f~%.2fV) ", 
                    voltage, criteria.getMinVoltage(), criteria.getMaxVoltage()));
            }
            
            if (stdDev > criteria.getMaxStdDev()) {
                msg.append(String.format("노이즈가 너무 큽니다. (%.2f, 최대: %.2f) ", 
                    stdDev, criteria.getMaxStdDev()));
            }
            
            if (criteria.getMinTemperature() != null && reading.getTemperature() != null) {
                if (reading.getTemperature() < criteria.getMinTemperature() || 
                    reading.getTemperature() > criteria.getMaxTemperature()) {
                    msg.append(String.format("온도가 범위를 벗어났습니다. (%.1f°C, 기준: %.1f~%.1f°C) ", 
                        reading.getTemperature(), criteria.getMinTemperature(), criteria.getMaxTemperature()));
                }
            }
            
            if (criteria.getMinLightLevel() != null && reading.getLightLevel() != null) {
                if (reading.getLightLevel() < criteria.getMinLightLevel() || 
                    reading.getLightLevel() > criteria.getMaxLightLevel()) {
                    msg.append(String.format("조도가 범위를 벗어났습니다. (%d%%, 기준: %d~%d%%) ", 
                        reading.getLightLevel(), criteria.getMinLightLevel(), criteria.getMaxLightLevel()));
                }
            }
            
            return msg.toString().trim();
        }
        
        return "모든 검증 기준을 통과했습니다!";
    }

    public Map<String, Object> checkConnection() {
        Map<String, Object> status = new HashMap<>();
        try {
            // 실시간 연결 상태 확인
            boolean connected = arduinoSerialService.isConnected();
            String portName = arduinoSerialService.getPortName();
            
            status.put("connected", connected);
            status.put("port", portName);
            
            if (connected) {
                status.put("message", "아두이노 연결됨");
            } else {
                status.put("message", "아두이노 미연결 또는 연결 끊김");
                
                // 사용 가능한 포트 목록 추가
                List<String> availablePorts = getAvailablePortNames();
                status.put("availablePorts", availablePorts);
            }
        } catch (Exception e) {
            status.put("connected", false);
            status.put("message", "연결 확인 실패: " + e.getMessage());
        }
        return status;
    }
    
    private List<String> getAvailablePortNames() {
        List<String> portNames = new ArrayList<>();
        com.fazecast.jSerialComm.SerialPort[] ports = com.fazecast.jSerialComm.SerialPort.getCommPorts();
        for (com.fazecast.jSerialComm.SerialPort port : ports) {
            String name = port.getSystemPortName();
            if (name.contains("usbmodem") || name.contains("ttyACM") || name.contains("ttyUSB") || 
                name.toLowerCase().contains("arduino")) {
                portNames.add(name);
            }
        }
        return portNames;
    }
}
