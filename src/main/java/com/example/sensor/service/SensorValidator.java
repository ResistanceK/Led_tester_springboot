package com.example.sensor.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class SensorValidator {

    // 센서별 정상 범위 설정
    private static final Map<String, ValidationRule> VALIDATION_RULES = new HashMap<>();

    static {
        // LM35 온도센서 규칙
        VALIDATION_RULES.put("LM35_ROOM_TEMP", 
            new ValidationRule(0.15, 0.35, 5.0, "실온 (15-35°C)"));
        VALIDATION_RULES.put("LM35_HOT", 
            new ValidationRule(0.35, 0.60, 5.0, "고온 (35-60°C)"));
        VALIDATION_RULES.put("LM35_COLD", 
            new ValidationRule(0.0, 0.15, 5.0, "저온 (0-15°C)"));

        // CDS 조도센서 규칙
        VALIDATION_RULES.put("CDS_BRIGHT", 
            new ValidationRule(0.0, 1.5, 8.0, "밝음"));
        VALIDATION_RULES.put("CDS_DARK", 
            new ValidationRule(3.5, 5.0, 8.0, "어두움"));
        VALIDATION_RULES.put("CDS_NORMAL", 
            new ValidationRule(1.5, 3.5, 8.0, "보통"));

        // DHT11 (디지털이지만 예시로)
        VALIDATION_RULES.put("DHT11_ROOM_TEMP", 
            new ValidationRule(0.15, 0.35, 5.0, "실온"));
    }

    public boolean validate(String sensorType, String testCondition, double voltage, double stdDev) {
        String key = sensorType.toUpperCase() + "_" + 
                     (testCondition != null ? testCondition.toUpperCase() : "ROOM_TEMP");

        ValidationRule rule = VALIDATION_RULES.get(key);
        if (rule == null) {
            // 기본 검증: 노이즈만 확인
            return stdDev < 10.0 && voltage >= 0.0 && voltage <= 5.0;
        }

        // 전압 범위 확인
        if (voltage < rule.minVoltage || voltage > rule.maxVoltage) {
            return false;
        }

        // 노이즈 확인
        if (stdDev > rule.maxStdDev) {
            return false;
        }

        return true;
    }

    public ValidationRule getRule(String sensorType, String testCondition) {
        String key = sensorType.toUpperCase() + "_" + 
                     (testCondition != null ? testCondition.toUpperCase() : "ROOM_TEMP");
        return VALIDATION_RULES.get(key);
    }

    // 내부 클래스: 검증 규칙
    public static class ValidationRule {
        public final double minVoltage;
        public final double maxVoltage;
        public final double maxStdDev;
        public final String description;

        public ValidationRule(double minVoltage, double maxVoltage, 
                            double maxStdDev, String description) {
            this.minVoltage = minVoltage;
            this.maxVoltage = maxVoltage;
            this.maxStdDev = maxStdDev;
            this.description = description;
        }
    }
}
