package com.investment.trinity.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dto.BankAccountRequestDTO;
import com.dto.BankAccountResponseDTO;
import com.exception.DuplicateResourceException;
import com.exception.ResourceNotFoundException;
import com.investment.trinity.dao.BankMasterRepository;
import com.investment.trinity.dao.BankRepository;
import com.investment.trinity.dao.ClientProfileRepository;
import com.investment.trinity.dao.FinancialRecordRepository;
import com.investment.trinity.dao.KycFormRepository;
import com.investment.trinity.model.BankAccount;
import com.investment.trinity.model.BankMaster;
import com.investment.trinity.model.ClientProfile;
import com.investment.trinity.model.KycForm;
import com.mapper.BankAccountMapper;

@Service
@Transactional
public class BankService {

    private final BankRepository bankRepo;
    private final ClientProfileRepository profileRepo;
    private final KycFormRepository kycRepo;
    private final BankMasterRepository bankMasterRepo;
    private final FinancialRecordRepository financialRecordRepo;

    public BankService(
            BankRepository bankRepo,
            ClientProfileRepository profileRepo,
            KycFormRepository kycRepo,
            BankMasterRepository bankMasterRepo,
            FinancialRecordRepository financialRecordRepo) {
        this.bankRepo = bankRepo;
        this.profileRepo = profileRepo;
        this.kycRepo = kycRepo;
        this.bankMasterRepo = bankMasterRepo;
        this.financialRecordRepo = financialRecordRepo;
    }

    // ================= CREATE =================
    public BankAccountResponseDTO createAccount(BankAccountRequestDTO dto) {

        ClientProfile profile = profileRepo.findById(dto.getClientProfileId())
                .orElseThrow(() -> new ResourceNotFoundException("Client profile not found"));

        if (bankRepo.existsByAccountNumberAndClientProfile(dto.getAccountNumber(), profile)) {
            throw new DuplicateResourceException("Bank account already exists for this profile");
        }

        BankAccount account = new BankAccount();
        mapRequestToEntity(dto, account, profile);

        return BankAccountMapper.toDTO(bankRepo.save(account));
    }

    // ================= GET BY ID =================
    public BankAccountResponseDTO getAccountById(Long id) {
        BankAccount account = bankRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));

        return BankAccountMapper.toDTO(account);
    }

    // ================= GET ALL =================
    public List<BankAccountResponseDTO> getAllAccounts() {
        return bankRepo.findAll()
                .stream()
                .map(BankAccountMapper::toDTO)
                .collect(Collectors.toList());
    }

    
 // ================= GET BY PAN =================
    public List<BankAccountResponseDTO> getAccountsByPan(String panNumber) {

        List<BankAccount> accounts = bankRepo.findByClientProfile_KycForm_PanNumber(panNumber);

        if (accounts.isEmpty()) {
            throw new ResourceNotFoundException("No bank accounts found for PAN: " + panNumber);
        }

        return accounts.stream()
                .map(BankAccountMapper::toDTO)
                .collect(Collectors.toList());
    }

    
    // ================= UPDATE =================
    public BankAccountResponseDTO updateAccount(Long id, BankAccountRequestDTO dto) {

        BankAccount account = bankRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));

        ClientProfile profile = profileRepo.findById(dto.getClientProfileId())
                .orElseThrow(() -> new ResourceNotFoundException("Client profile not found"));

        mapRequestToEntity(dto, account, profile);

        return BankAccountMapper.toDTO(bankRepo.save(account));
    }

    // ================= DELETE =================
    public void deleteAccount(Long id) {
        BankAccount account = bankRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));

        bankRepo.delete(account);
    }
    
    
    @Transactional
    public BankAccountResponseDTO createBankAccountByPan(
            String panNumber,
            BankAccountRequestDTO request
    ) {

        // 1. Find KYC using PAN
        KycForm kyc = kycRepo.findByPanNumber(panNumber)
                .orElseThrow(() -> new ResourceNotFoundException("PAN not found"));

        // 2. Get client from KYC (VERY IMPORTANT)
        ClientProfile client = profileRepo.findByKycForm(kyc)
                .orElseThrow(() -> new ResourceNotFoundException("Client profile not found for this PAN"));


        if (client == null) {
            throw new ResourceNotFoundException("Client profile not linked with this PAN");
        }

        // 3. Fetch BankMaster using IFSC
        BankMaster bankMaster = bankMasterRepo
                .findByIfscCode(request.getIfscCode())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid IFSC"));

        // 4. Create bank account
        BankAccount account = new BankAccount();
        account.setAccountNumber(request.getAccountNumber());
        account.setAccountHolderName(request.getAccountHolderName());
        account.setAccountType(request.getAccountType());
        account.setRefund(request.getRefund());
        account.setNominee(request.getNominee());

        // ⭐ MUST SET THESE (or DB error happens)
        account.setClientProfile(client);   // sets profile_id
        account.setKycForm(kyc);            // sets kyc_id
        account.setBankMaster(bankMaster);

        // 5. Save
        BankAccount saved = bankRepo.save(account);

        return BankAccountMapper.toDTO(saved);
    }



    // ================= GET BY IFSC =================
    public List<BankAccountResponseDTO> getAccountsByIfsc(String ifscCode) {

        List<BankAccount> accounts = bankRepo.findByBankMaster_IfscCode(ifscCode);

        if (accounts.isEmpty()) {
            throw new ResourceNotFoundException("No bank accounts found for IFSC: " + ifscCode);
        }

        return accounts.stream()
                .map(BankAccountMapper::toDTO)
                .collect(Collectors.toList());
    }

    // ================= HELPER METHOD =================
    private void mapRequestToEntity(BankAccountRequestDTO dto,
                                    BankAccount account,
                                    ClientProfile profile) {

        account.setAccountNumber(dto.getAccountNumber());
        account.setAccountHolderName(dto.getAccountHolderName());
        account.setAccountType(dto.getAccountType());
        account.setRefund(dto.getRefund());
        account.setNominee(dto.getNominee());
        account.setClientProfile(profile);

        if (dto.getKycFormId() != null) {
            account.setKycForm(kycRepo.findById(dto.getKycFormId())
                    .orElseThrow(() -> new ResourceNotFoundException("KYC not found")));
        }

        if (dto.getFinancialRecordId() != null) {
            account.setFinancialRecord(financialRecordRepo.findById(dto.getFinancialRecordId())
                    .orElseThrow(() -> new ResourceNotFoundException("Financial record not found")));
        }

        if (dto.getIfscCode() != null) {
            account.setBankMaster(bankMasterRepo.findByIfscCode(dto.getIfscCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Bank master not found")));
        }
    }
}
