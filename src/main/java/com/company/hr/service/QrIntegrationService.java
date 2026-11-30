package com.company.hr.service;

import com.company.hr.dto.Dtos.QrPunchRequest;
import com.company.hr.dto.Dtos.QrPunchResponse;
import com.company.hr.entity.User;
import com.company.hr.enums.AttendanceType;
import com.company.hr.enums.PunchSource;
import com.company.hr.exception.BusinessException;
import com.company.hr.exception.ResourceNotFoundException;
import com.company.hr.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;

/** Entry point for the QR / Wi-Fi tracking project: API-key check and QR attendance. */
@Slf4j
@Service
@RequiredArgsConstructor
public class QrIntegrationService {

    private final AttendanceService attendanceService;
    private final UserRepository userRepository;

    @Value("${app.integrations.qr-api-key:}")
    private String apiKey;

    /** If no key is configured, every call is rejected (the endpoint is never open by accident). */
    public void verifyKey(String provided) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("QR integration rejected: QR_API_KEY is not configured on the server");
            throw new AccessDeniedException("Invalid or missing API key");
        }
        if (provided == null || !MessageDigest.isEqual(apiKey.getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8))) {
            log.warn("QR integration rejected: X-API-Key header {}", provided == null ? "is missing" : "does not match");
            throw new AccessDeniedException("Invalid or missing API key");
        }
    }

    /** Same business rules as a fingerprint punch: duplicates ignored, lateness and deduction on first check-in. */
    public QrPunchResponse punch(QrPunchRequest req) {
        String machineId = req.machineId().trim();
        User user = userRepository.findByMachineId(machineId)
                .orElseThrow(() -> new ResourceNotFoundException("No employee is linked to machine ID " + machineId));
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new BusinessException("Employee is inactive");
        }
        LocalDateTime timestamp = req.timestamp() != null ? req.timestamp() : LocalDateTime.now();
        AttendanceType type = req.type() != null ? req.type() : AttendanceType.CHECK_IN;

        AttendanceService.PunchOutcome outcome =
                attendanceService.recordPunch(machineId, timestamp, type, PunchSource.QR);
        return new QrPunchResponse(outcome.name(), user.getFullName(), timestamp, type);
    }
}