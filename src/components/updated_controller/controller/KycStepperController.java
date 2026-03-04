package com.investment.trinity.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dto.FinalSubmitRequestDTO;

import com.dto.KycPreviewRequestDTO;
import com.dto.KycPreviewResponse;
import com.dto.KycStepperResponseDTO;
import com.investment.trinity.model.KycStepper;
import com.investment.trinity.service.KycPreviewService;
import com.investment.trinity.service.KycStepperService;

@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
@RestController
@RequestMapping("/api/kyc-stepper")
public class KycStepperController {

    private final KycStepperService kycStepperService;
    private final KycPreviewService kycPreviewService;

    public KycStepperController(
            KycStepperService kycStepperService,
            KycPreviewService kycPreviewService
    ) {
        this.kycStepperService = kycStepperService;
        this.kycPreviewService = kycPreviewService;
    }

    /*
    =========================================================
    INIT / RESUME STEPPER
    =========================================================
    GET /api/kyc-stepper/stepper/{userId}
    */
    @GetMapping("/stepper/{userId}")
    public ResponseEntity<KycStepperResponseDTO> getStepper(
            @PathVariable Long userId) {

        KycStepper stepper = kycStepperService.getOrCreateStepper(userId);

        KycStepperResponseDTO response = new KycStepperResponseDTO(
                stepper.getKycStepId(),
                stepper.getCurrentStep(),
                stepper.isBasicInfoCompleted(),
                stepper.isAddressCompleted(),
                stepper.isIncomeCompleted(),
                stepper.isFinalSubmitted(),
                stepper.getKycStatus()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/create-client/pan/{panId}")
    public ResponseEntity<?> createClientAfterKyc(@PathVariable String panId) {
        try {
            String result = kycStepperService.createClientAfterKyc(panId);
            return ResponseEntity.ok(result);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /*
    =========================================================
    COMPLETE STEP (BASIC / ADDRESS / INCOME)
    =========================================================
    PUT /api/kyc-stepper/step/{userId}
    BODY → { "step": "BASIC" }
    */
    @PutMapping("/step/{userId}")
    public ResponseEntity<KycStepperResponseDTO> updateStep(
            @PathVariable Long userId,
            @RequestBody Map<String, String> body
    ) {

        String step = body.get("step");

        if (step == null || step.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        KycStepper stepper = kycStepperService.updateStep(userId, step);

        KycStepperResponseDTO response = new KycStepperResponseDTO(
                stepper.getKycStepId(),
                stepper.getCurrentStep(),
                stepper.isBasicInfoCompleted(),
                stepper.isAddressCompleted(),
                stepper.isIncomeCompleted(),
                stepper.isFinalSubmitted(),
                stepper.getKycStatus()
        );

        return ResponseEntity.ok(response);
    }

    /*
    =========================================================
    PREVIEW (POST)
    =========================================================
    */
    @PostMapping("/preview")
    public ResponseEntity<KycPreviewResponse> preview(
            @RequestBody KycPreviewRequestDTO requestDTO) {

        return ResponseEntity.ok(
                kycPreviewService.getPreview(requestDTO.getUserId())
        );
    }

    /*
    =========================================================
    PREVIEW BY USER ID
    =========================================================
    */
    @GetMapping("/preview/user/{userId}")
    public ResponseEntity<KycPreviewResponse> previewByUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                kycPreviewService.getPreview(userId)
        );
    }

    /*
    =========================================================
    FINAL SUBMIT
    =========================================================
    POST /api/kyc-stepper/final-submit/{userId}
    */
    @PostMapping("/final-submit")
    public ResponseEntity<?> finalSubmit(@RequestBody FinalSubmitRequestDTO request) {
        return ResponseEntity.ok(kycStepperService.finalSubmit(request.getUserId()));
    }
}