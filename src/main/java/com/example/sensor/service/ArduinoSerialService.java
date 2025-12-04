package com.example.sensor.service;

import com.fazecast.jSerialComm.SerialPort;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class ArduinoSerialService {

    @Value("${arduino.port:/dev/ttyACM0}")
    private String portName;

    @Value("${arduino.baudrate:9600}")
    private int baudRate;

    private SerialPort serialPort;
    private PrintWriter output;
    private BufferedReader input;

    @PostConstruct
    public void init() {
        try {
            connect();
        } catch (Exception e) {
            log.error("Failed to connect to Arduino on startup", e);
        }
    }

    public void connect() throws Exception {
        // 기존 연결이 있으면 닫기
        if (serialPort != null && serialPort.isOpen()) {
            disconnect();
        }

        // 포트 찾기
        SerialPort[] ports = SerialPort.getCommPorts();
        for (SerialPort port : ports) {
            log.info("Available port: {}", port.getSystemPortName());
            if (port.getSystemPortName().equals(portName) || 
                port.getDescriptivePortName().contains("Arduino")) {
                serialPort = port;
                break;
            }
        }

        if (serialPort == null) {
            // 포트 이름으로 직접 열기 시도
            serialPort = SerialPort.getCommPort(portName);
        }

        // 포트 설정
        serialPort.setComPortParameters(baudRate, 8, 1, SerialPort.NO_PARITY);
        serialPort.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 5000, 0);

        if (!serialPort.openPort()) {
            throw new RuntimeException("Failed to open port: " + portName);
        }

        log.info("Connected to Arduino on port: {}", serialPort.getSystemPortName());

        // 입출력 스트림 설정
        output = new PrintWriter(serialPort.getOutputStream(), true, StandardCharsets.UTF_8);
        input = new BufferedReader(new InputStreamReader(serialPort.getInputStream(), StandardCharsets.UTF_8));

        // 아두이노 초기화 대기
        Thread.sleep(2000);
        
        // 버퍼 비우기
        while (input.ready()) {
            input.readLine();
        }
    }

    public String sendCommand(String command) throws Exception {
        if (!isConnected()) {
            throw new IllegalStateException("Arduino not connected");
        }

        // 명령 전송
        output.println(command);
        output.flush();
        log.debug("Sent command: {}", command);

        // 응답 대기 (최대 10초)
        StringBuilder response = new StringBuilder();
        long startTime = System.currentTimeMillis();
        long timeout = 10000; // 10초

        while (System.currentTimeMillis() - startTime < timeout) {
            if (input.ready()) {
                String line = input.readLine();
                if (line != null && !line.trim().isEmpty()) {
                    log.debug("Received line: {}", line);
                    
                    // 종료 신호 확인
                    if (line.contains("END") || line.contains("}")) {
                        response.append(line);
                        break;
                    }
                    
                    response.append(line);
                    
                    // 단순 쉼표 구분 데이터면 한 줄만 읽기
                    if (line.contains(",") && !line.contains("{")) {
                        break;
                    }
                }
            }
            Thread.sleep(50);
        }

        String result = response.toString().trim();
        if (result.isEmpty()) {
            throw new RuntimeException("No response from Arduino within timeout");
        }

        return result;
    }

    public boolean isConnected() {
        if (serialPort == null) {
            return false;
        }
        
        // 실제 포트 상태 확인
        if (!serialPort.isOpen()) {
            return false;
        }
        
        // 포트가 여전히 유효한지 확인
        SerialPort[] availablePorts = SerialPort.getCommPorts();
        String currentPortName = serialPort.getSystemPortName();
        
        for (SerialPort port : availablePorts) {
            if (port.getSystemPortName().equals(currentPortName)) {
                return true;
            }
        }
        
        // 포트가 목록에 없으면 연결 끊김
        log.warn("Arduino port {} is no longer available", currentPortName);
        disconnect();
        return false;
    }

    public String getPortName() {
        return serialPort != null ? serialPort.getSystemPortName() : "Not connected";
    }

    @PreDestroy
    public void disconnect() {
        try {
            if (output != null) {
                output.close();
            }
            if (input != null) {
                input.close();
            }
            if (serialPort != null && serialPort.isOpen()) {
                serialPort.closePort();
                log.info("Disconnected from Arduino");
            }
        } catch (Exception e) {
            log.error("Error during disconnect", e);
        }
    }
}
