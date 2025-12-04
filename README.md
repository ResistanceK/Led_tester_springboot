# 센서 검증 시스템 (Sensor Mission System)

웹 API를 통해 아두이노 센서 회로를 자동으로 검증하는 시스템입니다.

## 📁 프로젝트 구조

```
sensor-mission-system/
├── src/main/java/com/example/sensor/
│   ├── controller/
│   │   └── SensorMissionController.java    # REST API 컨트롤러
│   ├── service/
│   │   ├── SensorMissionService.java       # 미션 실행 로직
│   │   ├── ArduinoSerialService.java       # 시리얼 통신
│   │   └── SensorValidator.java            # 센서 검증 규칙
│   └── dto/
│       ├── MissionRequest.java             # 요청 DTO
│       ├── MissionResponse.java            # 응답 DTO
│       └── SensorReading.java              # 센서 해석값 DTO
├── src/main/resources/
│   └── application.properties              # 설정 파일
├── arduino/
│   └── sensor_mission_arduino.ino          # 아두이노 코드
├── docs/
│   └── API_DOCUMENTATION.md                # API 문서
├── pom.xml                                 # Maven 의존성
└── README.md                               # 이 파일
```

## 🚀 빠른 시작

### 1. 아두이노 설정

1. Arduino IDE에서 `arduino/sensor_mission_arduino.ino` 파일 열기
2. ArduinoJson 라이브러리 설치 (선택사항, 없어도 동작함)
3. 아두이노에 업로드
4. 센서 연결 (예: LM35를 A0 핀에)

### 2. Spring Boot 실행

```bash
# Maven으로 빌드 및 실행
mvn spring-boot:run

# 또는 JAR 빌드 후 실행
mvn clean package
java -jar target/sensor-mission-1.0.0.jar
```

### 3. 포트 설정

`src/main/resources/application.properties` 파일에서 아두이노 포트 설정:

```properties
# Windows
arduino.port=COM3

# Linux
arduino.port=/dev/ttyACM0

# Mac
arduino.port=/dev/cu.usbmodem14101
```

### 4. API 테스트

```bash
curl -X POST http://localhost:8080/api/sensor/mission \
  -H "Content-Type: application/json" \
  -d '{
    "sensorType": "LM35",
    "analogPin": 0,
    "sampleCount": 10,
    "sampleInterval": 100,
    "testCondition": "ROOM_TEMP"
  }'
```

## 📡 주요 API

### 센서 미션 실행
**POST** `/api/sensor/mission`

센서값을 측정하고 정답/오답을 자동 판정합니다.

### 센서 목록 조회
**GET** `/api/sensor/sensors`

사용 가능한 센서 목록을 반환합니다.

### 연결 상태 확인
**GET** `/api/sensor/status`

아두이노 연결 상태를 확인합니다.

자세한 내용은 `docs/API_DOCUMENTATION.md`를 참조하세요.

## 🔍 검증 기준

### LM35 온도센서
- **ROOM_TEMP**: 0.15V ~ 0.35V (15°C ~ 35°C)
- **HOT**: 0.35V ~ 0.60V (35°C ~ 60°C)
- **COLD**: 0.0V ~ 0.15V (0°C ~ 15°C)
- **노이즈 기준**: 표준편차 < 5.0

### CDS 조도센서
- **BRIGHT**: 0.0V ~ 1.5V
- **DARK**: 3.5V ~ 5.0V
- **NORMAL**: 1.5V ~ 3.5V
- **노이즈 기준**: 표준편차 < 8.0

## 🛠️ 기술 스택

- **Backend**: Spring Boot 3.2.0, Java 17
- **Serial Communication**: jSerialComm 2.10.3
- **Arduino**: Arduino Uno/Nano (5V, 16MHz)
- **Build Tool**: Maven

## 📝 의존성

주요 라이브러리:
- Spring Boot Web
- jSerialComm (시리얼 통신)
- Lombok (보일러플레이트 코드 제거)
- Jackson (JSON 처리)

## 🔧 커스터마이징

### 새로운 센서 추가

1. `SensorValidator.java`에 검증 규칙 추가
2. `SensorMissionService.java`의 `interpretSensorValue()` 메서드에 해석 로직 추가
3. `getAvailableSensors()`에 센서 정보 등록

### 검증 기준 수정

`SensorValidator.java`의 `VALIDATION_RULES`에서 전압 범위와 노이즈 기준을 조정할 수 있습니다.

## 📄 라이선스

MIT License

## 👨‍💻 개발자

정우 @ Busan Software Meister High School
