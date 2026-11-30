package com.company.hr.controller;

import com.company.hr.dto.Dtos.PresenceBatchRequest;
import com.company.hr.dto.Dtos.PresenceBatchResponse;
import com.company.hr.dto.Dtos.QrPunchRequest;
import com.company.hr.dto.Dtos.QrPunchResponse;
import com.company.hr.service.PresenceService;
import com.company.hr.service.QrIntegrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Server-to-server endpoints for the QR / Wi-Fi tracking project. Protected by the X-API-Key header, not by JWT. */
@RestController
@RequestMapping("/api/integrations/qr")
@RequiredArgsConstructor
public class QrIntegrationController {

    private final QrIntegrationService qrService;
    private final PresenceService presenceService;

    @PostMapping("/punch")
    public ResponseEntity<QrPunchResponse> punch(
            @RequestHeader(value = "X-API-Key", required = false) String apiKey,
            @Valid @RequestBody QrPunchRequest req) {
        qrService.verifyKey(apiKey);
        QrPunchResponse response = qrService.punch(req);
        HttpStatus status = "RECORDED".equals(response.outcome()) ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(response);
    }

    @PostMapping("/presence")
    public PresenceBatchResponse presence(
            @RequestHeader(value = "X-API-Key", required = false) String apiKey,
            @Valid @RequestBody PresenceBatchRequest req) {
        qrService.verifyKey(apiKey);
        return presenceService.recordBatch(req.entries());
    }
}
