# 센서 검증 시스템 API 문서

## 1. 사용 가능한 센서 목록 조회

**GET** `/api/sensor/sensors`

응답 예시:
```json
[
  {
    "type": "LM35",
    "name": "LM35 온도센서",
    "description": "아날로그 온도 센서 (10mV/°C)"
  },
  {
    "type": "CDS",
    "name": "CDS 조도센서",
    "description": "빛의 밝기를 측정하는 포토레지스터"
  }
]
```

## 2. 아두이노 연결 상태 확인

**GET** `/api/sensor/status`

응답 예시:
```json
{
  "connected": true,
  "port": "/dev/ttyACM0",
  "message": "아두이노 연결됨"
}
```

## 3. 센서 미션 실행 (핵심 API)

**POST** `/api/sensor/mission`

요청 본문:
```json
{
  "sensorType": "LM35",
  "analogPin": 0,
  "sampleCount": 10,
  "sampleInterval": 100,
  "testCondition": "ROOM_TEMP"
}
```

파라미터 설명:
- `sensorType`: 센서 종류 ("LM35", "CDS", "DHT11")
- `analogPin`: 아날로그 핀 번호 (0=A0, 1=A1, ..., 5=A5)
- `sampleCount`: 측정 횟수 (기본 10회)
- `sampleInterval`: 샘플링 간격 ms (기본 100ms)
- `testCondition`: 테스트 조건 ("ROOM_TEMP", "HOT", "COLD", "BRIGHT", "DARK")

응답 예시 (성공):
```json
{
  "success": true,
  "sensorType": "LM35",
  "rawValues": [248, 250, 249, 251, 248, 250, 249, 250, 251, 249],
  "averageValue": 249.5,
  "voltage": 1.22,
  "standardDeviation": 1.08,
  "result": "PASS",
  "message": "센서가 정상적으로 동작합니다.",
  "sensorReading": {
    "temperature": 24.4,
    "humidity": null,
    "lightLevel": null,
    "status": "정상"
  }
}
```

응답 예시 (실패 - 노이즈):
```json
{
  "success": true,
  "sensorType": "LM35",
  "rawValues": [150, 320, 180, 400, 120, 350, 160, 380, 140, 360],
  "averageValue": 256.0,
  "voltage": 1.25,
  "standardDeviation": 107.33,
  "result": "FAIL",
  "message": "노이즈가 너무 큽니다. 회로 연결을 확인하세요.",
  "sensorReading": {
    "temperature": 25.0,
    "humidity": null,
    "lightLevel": null,
    "status": "정상"
  }
}
```

응답 예시 (실패 - 범위 벗어남):
```json
{
  "success": true,
  "sensorType": "LM35",
  "rawValues": [10, 12, 11, 10, 11, 12, 10, 11, 12, 11],
  "averageValue": 11.0,
  "voltage": 0.054,
  "standardDeviation": 0.82,
  "result": "FAIL",
  "message": "센서 값이 예상 범위를 벗어났습니다.",
  "sensorReading": {
    "temperature": 1.08,
    "humidity": null,
    "lightLevel": null,
    "status": "저온"
  }
}
```

## 4. 테스트 시나리오

### 시나리오 1: LM35 실온 테스트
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

예상 결과: 
- 전압 0.15V ~ 0.35V (15°C ~ 35°C)
- 표준편차 < 5.0
- result: "PASS"

### 시나리오 2: CDS 밝은 환경 테스트
```bash
curl -X POST http://localhost:8080/api/sensor/mission \
  -H "Content-Type: application/json" \
  -d '{
    "sensorType": "CDS",
    "analogPin": 1,
    "sampleCount": 10,
    "sampleInterval": 100,
    "testCondition": "BRIGHT"
  }'
```

예상 결과:
- 전압 0.0V ~ 1.5V (밝을수록 낮은 저항)
- result: "PASS"

### 시나리오 3: 센서 미연결 테스트 (floating)
```bash
curl -X POST http://localhost:8080/api/sensor/mission \
  -H "Content-Type: application/json" \
  -d '{
    "sensorType": "LM35",
    "analogPin": 2,
    "sampleCount": 10,
    "sampleInterval": 100,
    "testCondition": "ROOM_TEMP"
  }'
```

예상 결과:
- rawValues가 0 근처 또는 1023 근처에서 불규칙하게 튐
- 표준편차 매우 큼
- result: "FAIL"
- message: "노이즈가 너무 큽니다. 회로 연결을 확인하세요."

## 5. 검증 기준

### LM35 온도센서
- ROOM_TEMP: 0.15V ~ 0.35V (15°C ~ 35°C)
- HOT: 0.35V ~ 0.60V (35°C ~ 60°C)
- COLD: 0.0V ~ 0.15V (0°C ~ 15°C)
- 최대 표준편차: 5.0

### CDS 조도센서
- BRIGHT: 0.0V ~ 1.5V
- DARK: 3.5V ~ 5.0V
- NORMAL: 1.5V ~ 3.5V
- 최대 표준편차: 8.0

## 6. 프론트엔드 연동 예시 (React)

```javascript
const testSensor = async () => {
  try {
    const response = await fetch('http://localhost:8080/api/sensor/mission', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        sensorType: 'LM35',
        analogPin: 0,
        sampleCount: 10,
        sampleInterval: 100,
        testCondition: 'ROOM_TEMP'
      })
    });
    
    const result = await response.json();
    
    if (result.result === 'PASS') {
      console.log('✅ 센서 테스트 통과!');
      console.log(`온도: ${result.sensorReading.temperature}°C`);
    } else {
      console.log('❌ 센서 테스트 실패');
      console.log(`이유: ${result.message}`);
    }
  } catch (error) {
    console.error('API 호출 실패:', error);
  }
};
```
