package com.investment.trinity.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dto.FinalSubmitResponseDTO;
import com.dto.KycPreviewResponse;
import com.enumdata.KycStatus;
import com.enumdata.ProfileStatus;
import com.exception.KycAlreadySubmittedException;
import com.investment.trinity.dao.ClientProfileRepository;
import com.investment.trinity.dao.ClientRepository;
import com.investment.trinity.dao.FinancialYearRepository;
import com.investment.trinity.service.FinancialYearService;
import com.investment.trinity.dao.KycFormRepository;
import com.investment.trinity.dao.KycStepperRepository;
import com.investment.trinity.model.Client;
import com.investment.trinity.model.ClientProfile;
import com.investment.trinity.model.FinancialYear;
import com.investment.trinity.model.KycForm;
import com.investment.trinity.model.KycStepper;
import com.investment.trinity.model.UserEntity;

@Service
public class KycStepperService {

    private final KycStepperRepository stepperRepo;
    private final KycPreviewService kycPreviewService;
    private final KycFormRepository kycFormRepo;
    private final ClientRepository clientRepo;
    private final ClientProfileRepository clientProfileRepo;
    private final FinancialYearRepository financialYearRepo;
    private final FinancialYearService financialYearService;

    public KycStepperService(
            KycStepperRepository stepperRepo,
            KycFormRepository kycFormRepo,
            KycPreviewService kycPreviewService,
            ClientRepository clientRepo,
            ClientProfileRepository clientProfileRepo,
            FinancialYearRepository financialYearRepo,
            FinancialYearService financialYearService) {

        this.stepperRepo = stepperRepo;
        this.kycFormRepo = kycFormRepo;
        this.kycPreviewService = kycPreviewService;
        this.clientRepo = clientRepo;
        this.clientProfileRepo = clientProfileRepo;
        this.financialYearRepo = financialYearRepo;
        this.financialYearService = financialYearService;
    }

    // =====================================================
    // GENERATE CUSTOMER ID
    // =====================================================
    private String generateCustomerId(Long id) {
        int year = java.time.LocalDate.now().getYear();
        return String.format("TRI%d%05d", year, id);
    }

    // =====================================================
    // GET CURRENT FINANCIAL YEAR
    // =====================================================
    private FinancialYear getCurrentYear() {
        return financialYearRepo
                .findTopByIsActiveTrue()
                .orElseThrow(() -> new RuntimeException("No active financial year found"));
    }

    // =====================================================
    // GET LATEST KYC FORM FOR USER
    // =====================================================
    private KycForm getKycForm(Long userId) {
        return kycFormRepo.findTopByUser_UserIdOrderByKycIdDesc(userId)
                .orElseThrow(() -> new RuntimeException("KYC form not found for userId: " + userId));
    }

    // =====================================================
    // GET CLIENT PROFILE
    // =====================================================
    private ClientProfile getClientProfile(KycForm kycForm) {
        return clientProfileRepo.findByKycForm(kycForm)
                .orElseThrow(() -> new RuntimeException("Client profile not found"));
    }

    // =====================================================
    // INIT OR RESUME STEPPER
    // =====================================================
    public KycStepper getOrCreateStepper(Long userId) {

        KycForm kycForm = getKycForm(userId);

        return stepperRepo.findByKycForm_KycId(kycForm.getKycId())
                .orElseGet(() -> {
                    KycStepper stepper = new KycStepper();
                    stepper.setKycForm(kycForm);
                    stepper.setCurrentStep(0);
                    stepper.setKycStatus(KycStatus.PENDING);
                    return stepperRepo.save(stepper);
                });
    }

   
    
    // =====================================================
    // UPDATE STEP (BASIC / ADDRESS / INCOME / FINAL_SUBMIT)
    // =====================================================
    @Transactional
    public KycStepper updateStep(Long userId, String step) {

        KycStepper stepper = getOrCreateStepper(userId);
        ClientProfile profile = getClientProfile(stepper.getKycForm());

        switch (step.toUpperCase()) {

            case "BASIC" -> {
                stepper.setBasicInfoCompleted(true);
                stepper.setCurrentStep(1);
            }

            case "ADDRESS" -> {
                stepper.setAddressCompleted(true);
                stepper.setCurrentStep(2);
            }

            case "INCOME" -> {
                stepper.setIncomeCompleted(true);
                stepper.setCurrentStep(3);
            }

            case "FINAL_SUBMITTED" -> {
                if (!stepper.isBasicInfoCompleted() ||
                    !stepper.isAddressCompleted() ||
                    !stepper.isIncomeCompleted()) {
                    throw new RuntimeException("Complete all KYC steps first");
                }
                stepper.setFinalSubmitted(true);
                stepper.setCurrentStep(4);
                calculateKycStatus(stepper);
            }

            default -> throw new IllegalArgumentException("Invalid step: " + step);
        }

        // update profile status automatically
        profile.setKycStatus(stepper.getKycStatus());

        clientProfileRepo.save(profile);
        return stepperRepo.save(stepper);
    }

    // =====================================================
    // AUTO CALCULATE KYC STATUS
    // =====================================================
    private void calculateKycStatus(KycStepper stepper) {
        if (stepper.isFinalSubmitted()) {
            stepper.setKycStatus(KycStatus.FINAL_SUBMITTED);
        } else if (stepper.isIncomeCompleted()) {
            stepper.setKycStatus(KycStatus.INCOME_DONE);
        } else if (stepper.isAddressCompleted()) {
            stepper.setKycStatus(KycStatus.ADDRESS_DONE);
        } else if (stepper.isBasicInfoCompleted()) {
            stepper.setKycStatus(KycStatus.BASIC_DONE);
        } else {
            stepper.setKycStatus(KycStatus.PENDING);
        }
    }

    // =====================================================
    // FINAL SUBMIT KYC
    // =====================================================
    @Transactional
    public FinalSubmitResponseDTO finalSubmit(Long userId) {

        KycStepper stepper = getOrCreateStepper(userId);

        if (stepper.isFinalSubmitted()) {
            throw new KycAlreadySubmittedException("KYC already submitted");
        }

        if (!stepper.isBasicInfoCompleted()
                || !stepper.isAddressCompleted()
                || !stepper.isIncomeCompleted()) {
            throw new RuntimeException("Complete all KYC steps first");
        }

        KycForm kycForm = stepper.getKycForm();
        UserEntity user = kycForm.getUser();

        // check or create client
        Client client = clientRepo.findByUser_UserId(userId)
                .stream()
                .findFirst()
                .orElseGet(() -> {
                    Client newClient = new Client();
                    newClient.setUser(user);
                    newClient.setPanId(kycForm.getPanNumber());
                    newClient.setClientName(kycForm.getFullName());
                    newClient.setLegalName(kycForm.getFullName());

                    // save to generate DB ID
                    newClient = clientRepo.save(newClient);

                    // generate formatted customerId
                    String formattedId = generateCustomerId(newClient.getClientId());
                    newClient.setCustomerId(formattedId);

                    return clientRepo.save(newClient);
                });

        // get or create profile
        ClientProfile profile;
        List<ClientProfile> profiles = clientProfileRepo.findByClient(client);

        if (profiles.isEmpty()) {
            profile = new ClientProfile();
            profile.setClient(client);
            profile.setUser(user);
            profile.setKycForm(kycForm);
            profile.setFinancialYear(getCurrentYear());
        } else {
            profile = profiles.get(0);
        }

        // update statuses
        stepper.setFinalSubmitted(true);
        stepper.setCurrentStep(4);
        stepper.setKycStatus(KycStatus.FINAL_SUBMITTED);

        profile.setProfileStatus(ProfileStatus.KYC_SUBMITTED);
        profile.setKycStatus(KycStatus.FINAL_SUBMITTED);

        // save
        stepperRepo.save(stepper);
        clientProfileRepo.save(profile);

        return new FinalSubmitResponseDTO(
                client.getClientId(),
                profile.getProfileId(),
                profile.getProfileStatus().name()
        );
    }

    // =====================================================
    // CREATE CLIENT FROM KYC (if needed separately)
    // =====================================================
 // New helper
    public KycStepper getOrCreateStepperByPan(String panId) {
        KycForm kycForm = kycFormRepo.findByPanNumber(panId)
                .orElseThrow(() -> new IllegalStateException("No KYC form found for PAN: " + panId));

        return stepperRepo.findByKycForm_KycId(kycForm.getKycId())
                .orElseGet(() -> {
                    KycStepper stepper = new KycStepper();
                    stepper.setKycForm(kycForm);
                    stepper.setCurrentStep(0);
                    stepper.setKycStatus(KycStatus.PENDING);
                    return stepperRepo.save(stepper);
                });
    }

    // New helper
   

    // Your new createClientAfterKyc
    @Transactional
    public String createClientAfterKyc(String panId) {

        KycStepper stepper = getOrCreateStepperByPan(panId);

        if (!stepper.isFinalSubmitted()) {
            throw new IllegalStateException("KYC not submitted.");
        }

        if (clientRepo.findByPanId(panId).isPresent()) {
            throw new IllegalStateException("Client already exists.");
        }

        KycPreviewResponse preview = kycPreviewService.getPreviewByPan(panId);

        KycForm kycForm = stepper.getKycForm();

        Client client = new Client();
        client.setClientName(preview.getFullName());
        client.setLegalName(preview.getFullName());
        client.setPanId(preview.getPanNumber());
        client.setUser(kycForm.getUser());

        // ✅ Create Profile properly
        ClientProfile profile = new ClientProfile();
        profile.setClient(client);
        profile.setUser(kycForm.getUser());
        profile.setFinancialYear(kycForm.getFinancialYear());  // ⭐ VERY IMPORTANT
        profile.setKycStatus(KycStatus.COMPLETED);
        profile.setProfileStatus(ProfileStatus.ACTIVE); // or whatever enum you use

        client.setProfile(profile);

        clientRepo.save(client);

        stepper.setKycStatus(KycStatus.COMPLETED);
        stepperRepo.save(stepper);

        return "Client and ClientProfile created successfully for PAN: " + panId;
    }
}