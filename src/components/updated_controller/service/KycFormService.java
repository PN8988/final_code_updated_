package com.investment.trinity.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dto.KycFormRequestDTO;
import com.dto.KycFormResponseDTO;
import com.enumdata.KycStatus;
import com.exception.DuplicateResourceException;
import com.exception.ResourceNotFoundException;
import com.investment.trinity.dao.FinancialYearRepository;
import com.investment.trinity.dao.KycFormRepository;
import com.investment.trinity.dao.UserRepository;
import com.investment.trinity.model.KycForm;
import com.investment.trinity.model.UserEntity;
import com.mapper.KycFormMapper;

@Service
@Transactional
public class KycFormService {

    private final KycFormRepository kycRepo;
    private final UserRepository userRepo;
    private final FinancialYearRepository fyRepo;

    public KycFormService(KycFormRepository kycRepo,
                          UserRepository userRepo,
                          FinancialYearRepository fyRepo) {
        this.kycRepo = kycRepo;
        this.userRepo = userRepo;
        this.fyRepo = fyRepo;
    }

    /* ================================
       CREATE KYC (BASIC STEP SAVE)
    ================================= */
    public KycFormResponseDTO createKyc(KycFormRequestDTO dto) {

        String pan = dto.getPanNumber().toUpperCase();

        if (kycRepo.existsByPanNumberAndFinancialYear_FinanceId(pan, dto.getFinancialYearId())) {
            throw new DuplicateResourceException("KYC already exists with PAN " + pan + " for this FY");
        }

        UserEntity user = userRepo.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        var fy = fyRepo.findById(dto.getFinancialYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Financial year not found"));

        KycForm kyc = KycFormMapper.toEntity(dto);
        kyc.setUser(user);
        kyc.setFinancialYear(fy);

        // ⭐ mark basic step completed
        kyc.setBasicInfoCompleted(true);

        // ⭐ auto update status
        updateKycStatus(kyc);

        return KycFormMapper.toDTO(kycRepo.save(kyc));
    }

    //get kyc details using userId //
    
    
    public KycFormResponseDTO getKycByUserId(Long userId) {
        KycForm kyc = kycRepo.findTopByUser_UserIdOrderByKycIdDesc(userId)
                .orElseThrow(() -> new ResourceNotFoundException("KYC not found"));

        return KycFormMapper.toDTO(kyc);
    }
    
    
    /* ================================
       UPDATE KYC (STEP UPDATE)
    ================================= */
    public KycFormResponseDTO updateKyc(Long kycId, KycFormRequestDTO dto) {

        KycForm kyc = kycRepo.findById(kycId)
                .orElseThrow(() -> new ResourceNotFoundException("KYC not found"));

        String pan = dto.getPanNumber().toUpperCase();

        if (!kyc.getPanNumber().equals(pan)
                && kycRepo.existsByPanNumberAndFinancialYear_FinanceId(pan, dto.getFinancialYearId())) {
            throw new DuplicateResourceException("Another KYC exists with PAN " + pan);
        }

        KycFormMapper.updateEntity(kyc, dto);

        // ⭐ recalculate status after update
        updateKycStatus(kyc);

        return KycFormMapper.toDTO(kycRepo.save(kyc));
    }

    /* ================================
       STATUS FLOW LOGIC (CORE)
    ================================= */
    private void updateKycStatus(KycForm kyc) {

        boolean basic = Boolean.TRUE.equals(kyc.getKycStatus().BASIC_DONE);
        boolean address = Boolean.TRUE.equals(kyc.getKycStatus().ADDRESS_DONE);
        boolean income = Boolean.TRUE.equals(kyc.getKycStatus().INCOME_DONE);

        if (!basic) {
            kyc.setKycStatus(KycStatus.PENDING);
        }

        else if (basic && !address) {
            kyc.setKycStatus(KycStatus.BASIC_DONE);
        }

        else if (basic && address && !income) {
            kyc.setKycStatus(KycStatus.ADDRESS_DONE);
        }

        else if (basic && address && income) {
            kyc.setKycStatus(KycStatus.COMPLETED);
        }
    }

    /* ================================
       GET BY ID
    ================================= */
    @Transactional(readOnly = true)
    public KycFormResponseDTO getKycById(Long kycId) {
        KycForm kyc = kycRepo.findById(kycId)
                .orElseThrow(() -> new ResourceNotFoundException("KYC not found"));
        return KycFormMapper.toDTO(kyc);
    }

    /* ================================
       GET ALL
    ================================= */
    @Transactional(readOnly = true)
    public List<KycFormResponseDTO> getAllKyc() {
        return kycRepo.findAll()
                .stream()
                .map(KycFormMapper::toDTO)
                .collect(Collectors.toList());
    }

    /* ================================
       GET STATUS BY USER
    ================================= */
    public String getKycStatus(Long userId) {

        Optional<KycForm> kycOpt =
                kycRepo.findTopByUser_UserIdOrderByKycIdDesc(userId);

        if (kycOpt.isEmpty()) return KycStatus.PENDING.name();

        return Optional.ofNullable(kycOpt.get().getKycStatus())
                .orElse(KycStatus.PENDING)
                .name();
    }

    /* ================================
       DELETE
    ================================= */
    public void deleteKyc(Long kycId) {
        KycForm kyc = kycRepo.findById(kycId)
                .orElseThrow(() -> new ResourceNotFoundException("KYC not found"));

        kyc.setBasicInfoCompleted(false);
        kyc.setKycStatus(KycStatus.PENDING);
    }
}