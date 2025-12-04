/*
 * 센서 검증 시스템 - 아두이노 코드
 * 백엔드로부터 미션을 받아서 센서값을 측정하고 응답
 */

#include <ArduinoJson.h>

// 핀 설정
const int MAX_ANALOG_PINS = 6;  // A0-A5

void setup() {
  Serial.begin(9600);
  while (!Serial) {
    ; // 시리얼 포트 연결 대기
  }
  
  // 아날로그 핀 초기화
  for (int i = 0; i < MAX_ANALOG_PINS; i++) {
    pinMode(A0 + i, INPUT);
  }
  
  Serial.println("Arduino Sensor Mission System Ready");
}

void loop() {
  if (Serial.available() > 0) {
    String command = Serial.readStringUntil('\n');
    command.trim();
    
    if (command.length() > 0) {
      handleCommand(command);
    }
  }
}

void handleCommand(String command) {
  // JSON 파싱 시도
  StaticJsonDocument<256> doc;
  DeserializationError error = deserializeJson(doc, command);
  
  if (!error && doc.containsKey("type")) {
    // JSON 형식 명령
    handleJsonCommand(doc);
  } else {
    // 단순 형식 명령: "READ:pin:samples:interval"
    handleSimpleCommand(command);
  }
}

void handleJsonCommand(JsonDocument& doc) {
  const char* type = doc["type"];
  
  if (strcmp(type, "SENSOR_MISSION") == 0) {
    int pin = doc["pin"] | 0;
    int samples = doc["samples"] | 10;
    int interval = doc["interval"] | 100;
    
    executeSensorMission(pin, samples, interval);
  }
}

void handleSimpleCommand(String command) {
  // 형식: "READ:pin:samples:interval"
  if (command.startsWith("READ:")) {
    int firstColon = command.indexOf(':');
    int secondColon = command.indexOf(':', firstColon + 1);
    int thirdColon = command.indexOf(':', secondColon + 1);
    
    int pin = command.substring(firstColon + 1, secondColon).toInt();
    int samples = command.substring(secondColon + 1, thirdColon).toInt();
    int interval = command.substring(thirdColon + 1).toInt();
    
    executeSensorMission(pin, samples, interval);
  }
}

void executeSensorMission(int pin, int samples, int interval) {
  // 유효성 검사
  if (pin < 0 || pin >= MAX_ANALOG_PINS) {
    Serial.println("{\"error\":\"Invalid pin number\"}");
    return;
  }
  
  if (samples <= 0 || samples > 100) {
    samples = 10;
  }
  
  if (interval < 10 || interval > 5000) {
    interval = 100;
  }
  
  // 센서값 측정
  int values[100];
  for (int i = 0; i < samples; i++) {
    values[i] = analogRead(A0 + pin);
    if (i < samples - 1) {
      delay(interval);
    }
  }
  
  // JSON 형태로 응답 전송
  Serial.print("{\"values\":[");
  for (int i = 0; i < samples; i++) {
    Serial.print(values[i]);
    if (i < samples - 1) {
      Serial.print(",");
    }
  }
  Serial.println("]}");
}

// 단순 쉼표 구분 형식으로 응답하는 버전 (JSON 라이브러리 없을 때)
void executeSensorMissionSimple(int pin, int samples, int interval) {
  if (pin < 0 || pin >= MAX_ANALOG_PINS) {
    Serial.println("ERROR:Invalid pin");
    return;
  }
  
  if (samples <= 0 || samples > 100) samples = 10;
  if (interval < 10 || interval > 5000) interval = 100;
  
  // 측정 및 전송
  for (int i = 0; i < samples; i++) {
    int value = analogRead(A0 + pin);
    Serial.print(value);
    if (i < samples - 1) {
      Serial.print(",");
      delay(interval);
    }
  }
  Serial.println(); // 종료
}
