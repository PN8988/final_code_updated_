package com.investment.trinity.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.dto.KycPreviewResponse;
import com.investment.trinity.dao.AddressRepo;
import com.investment.trinity.dao.IncomeCredentialRepository;
import com.investment.trinity.dao.KycFormRepository;
import com.investment.trinity.dao.KycStepperRepository;
import com.investment.trinity.model.KycForm;

import jakarta.transaction.Transactional;

@Service
public class KycPreviewService {

    private final AddressRepo addressRepo;
    private final KycFormRepository kycFormRepo;
    private final IncomeCredentialRepository incomeRepo;
    private final KycStepperRepository kycStepperRepository;

    public KycPreviewService(
            AddressRepo addressRepo,
            KycFormRepository kycFormRepo,
            IncomeCredentialRepository incomeRepo,
            KycStepperRepository kycStepperRepository
    ) {
        this.addressRepo = addressRepo;
        this.kycFormRepo = kycFormRepo;
        this.incomeRepo = incomeRepo;
        this.kycStepperRepository = kycStepperRepository;
    }
    
    
    @Transactional
    public KycPreviewResponse getPreviewByPan(String panId) {
        KycForm kycForm = kycFormRepo.findByPanNumber(panId)
                .orElseThrow(() -> new IllegalStateException("No KYC form found for PAN: " + panId));

        KycPreviewResponse dto = new KycPreviewResponse();
        dto.setFullName(kycForm.getFullName());
        dto.setPanNumber(kycForm.getPanNumber());
        dto.setAadhaarNumber(kycForm.getAadhaarNumber());
        dto.setDateOfBirth(kycForm.getDateOfBirth());

        // Fetch address
        addressRepo.findFirstByUser_UserId(kycForm.getUser().getUserId())
                .ifPresent(address -> {
                    dto.setAddress1(address.getAddress1());
                    dto.setAddress2(address.getAddress2());
                    dto.setCity(address.getCity());
                    dto.setDistrict(address.getDistrict());
                    dto.setState(address.getState());
                    dto.setPincode(address.getPincode());
                });

        // Fetch income
        incomeRepo.findFirstByClientProfile_User_UserId(kycForm.getUser().getUserId())
                .ifPresent(income -> {
                    dto.setIncomeCredentialId(income.getIncomeCredentialId());
                    dto.setIncomeCredentialPassword(income.getIncomeCredentialPassword());
                });

        // Fetch stepper info
        kycStepperRepository.findByKycForm_KycId(kycForm.getKycId())
                .ifPresent(stepper -> {
                    dto.setBasicInfoCompleted(stepper.isBasicInfoCompleted());
                    dto.setAddressCompleted(stepper.isAddressCompleted());
                    dto.setIncomeCompleted(stepper.isIncomeCompleted());
                    dto.setFinalSubmitted(stepper.isFinalSubmitted());
                    dto.setCurrentStep(stepper.getCurrentStep());
                    dto.setKycStatus(stepper.getKycStatus() != null ? stepper.getKycStatus().name() : null);
                });

        return dto;
    }

    /*
    =====================================================
    GET PREVIEW BY USER ID
    =====================================================
    */
    @Transactional
    public KycPreviewResponse getPreview(Long userId) {

        KycPreviewResponse dto = new KycPreviewResponse();

        // ---------------------------------------------------
        // 1️⃣ FETCH KYC FORM (Basic Info)
        // ---------------------------------------------------
        Optional<KycForm> kycFormOpt =
                kycFormRepo.findTopByUser_UserIdOrderByKycIdDesc(userId);

        if (kycFormOpt.isEmpty()) {
            return defaultPreviewResponse();
        }

        KycForm kycForm = kycFormOpt.get();

        dto.setFullName(kycForm.getFullName());
        dto.setPanNumber(kycForm.getPanNumber());
        dto.setAadhaarNumber(kycForm.getAadhaarNumber());
        dto.setDateOfBirth(kycForm.getDateOfBirth());

        // ---------------------------------------------------
        // 2️⃣ FETCH ADDRESS
        // ---------------------------------------------------
        addressRepo.findFirstByUser_UserId(userId)
                .ifPresent(address -> {
                    dto.setAddress1(address.getAddress1());
                    dto.setAddress2(address.getAddress2());
                    dto.setCity(address.getCity());
                    dto.setDistrict(address.getDistrict());
                    dto.setState(address.getState());
                    dto.setPincode(address.getPincode());
                });

        // ---------------------------------------------------
        // 3️⃣ FETCH INCOME CREDENTIALS
        // ---------------------------------------------------
        incomeRepo.findFirstByClientProfile_User_UserId(userId)
                .ifPresent(income -> {
                    dto.setIncomeCredentialId(income.getIncomeCredentialId());
                    dto.setIncomeCredentialPassword(income.getIncomeCredentialPassword());
                });

        // ---------------------------------------------------
        // 4️⃣ FETCH STEPPER
        // ---------------------------------------------------
        kycStepperRepository.findByKycForm_KycId(kycForm.getKycId())
                .ifPresent(stepper -> {

                    dto.setBasicInfoCompleted(stepper.isBasicInfoCompleted());
                    dto.setAddressCompleted(stepper.isAddressCompleted());
                    dto.setIncomeCompleted(stepper.isIncomeCompleted());
                    dto.setFinalSubmitted(stepper.isFinalSubmitted());
                    dto.setCurrentStep(stepper.getCurrentStep());

                    dto.setKycStatus(
                            stepper.getKycStatus() != null
                                    ? stepper.getKycStatus().name()
                                    : null
                    );
                });

        return dto;
    }

    /*
    =====================================================
    DEFAULT RESPONSE
    =====================================================
    */
    private KycPreviewResponse defaultPreviewResponse() {

        KycPreviewResponse dto = new KycPreviewResponse();

        dto.setFullName(null);
        dto.setPanNumber(null);
        dto.setAadhaarNumber(null);
        dto.setDateOfBirth(null);

        dto.setBasicInfoCompleted(false);
        dto.setAddressCompleted(false);
        dto.setIncomeCompleted(false);
        dto.setFinalSubmitted(false);
        dto.setCurrentStep(0);

        dto.setProfileStatus(null);
        dto.setKycStatus(null);

        dto.setBasicInfoMessage("Basic KYC not started");
        dto.setAddressMessage("Address not started");
        dto.setIncomeMessage("Income not started");

        return dto;
    }
}