package com.investment.trinity.service;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.dto.BankMasterRequestDTO;
import com.dto.BankMasterResponseDTO;
import com.exception.InvalidIfscCodeException;
import com.investment.trinity.dao.BankMasterRepository;
import com.investment.trinity.model.BankMaster;

@Service
public class BankMasterService {

    private final BankMasterRepository bankMasterRepository;

    public BankMasterService(BankMasterRepository bankMasterRepository) {
        this.bankMasterRepository = bankMasterRepository;
    }

    // ================= ADD BANK =================
    public BankMasterResponseDTO saveBankMaster(BankMasterRequestDTO dto) {

        if (bankMasterRepository.existsByIfscCode(dto.getIfscCode())) {
            throw new RuntimeException("Bank already exists with IFSC: " + dto.getIfscCode());
        }

        BankMaster bank = new BankMaster();

        bank.setIfscCode(dto.getIfscCode());
        bank.setBankName(dto.getBankName());
        bank.setAddress(dto.getAddress());
        bank.setBranchAddress(dto.getBranchAddress());
        bank.setPinCode(dto.getPinCode());
        bank.setCity(dto.getCity());
        bank.setState(dto.getState());
        bank.setMicrCode(dto.getMicrCode());
        bank.setSwiftCode(dto.getSwiftCode());
        bank.setManagerName(dto.getManagerName());
        bank.setManagerEmail(dto.getManagerEmail());
        bank.setManagerContact(dto.getManagerContact());
        bank.setBankWebsite(dto.getBankWebsite());
        bank.setInfoSourceName(dto.getInfoSourceName());
        bank.setInfoSourceCode(dto.getInfoSourceCode());

        bank.setHasDematAccount(dto.isHasDematAccount());

        BankMaster saved = bankMasterRepository.save(bank);

        // ENTITY → RESPONSE DTO
        BankMasterResponseDTO response = new BankMasterResponseDTO();
        response.setIfscCode(saved.getIfscCode());
        response.setBankName(saved.getBankName());
        response.setCity(saved.getCity());
        response.setState(saved.getState());
        response.setHasDematAccount(saved.isHasDematAccount());

        return response;
    }

    // ================= GET BY IFSC =================
    public BankMasterResponseDTO getByIfscCode(String ifscCode) {

        if (!StringUtils.hasText(ifscCode)) {
            throw new InvalidIfscCodeException("IFSC code must not be null or empty");
        }

        BankMaster bank = bankMasterRepository
                .findByIfscCode(ifscCode)
                .orElseThrow(() ->
                        new InvalidIfscCodeException("Invalid IFSC Code: " + ifscCode));

        return mapToResponse(bank);
    }

    // ================= MAPPERS =================
    private BankMaster mapToEntity(BankMasterRequestDTO dto) {

        BankMaster bank = new BankMaster();

        bank.setIfscCode(dto.getIfscCode());
        bank.setBankName(dto.getBankName());
        bank.setAddress(dto.getAddress());
        bank.setBranchAddress(dto.getBranchAddress());
        bank.setPinCode(dto.getPinCode());
        bank.setCity(dto.getCity());
        bank.setState(dto.getState());
        bank.setMicrCode(dto.getMicrCode());
        bank.setSwiftCode(dto.getSwiftCode());

        bank.setManagerName(dto.getManagerName());
        bank.setManagerEmail(dto.getManagerEmail());
        bank.setManagerContact(dto.getManagerContact());

        bank.setBankWebsite(dto.getBankWebsite());
        bank.setInfoSourceName(dto.getInfoSourceName());
        bank.setInfoSourceCode(dto.getInfoSourceCode());

       
        bank.setHasDematAccount(dto.isHasDematAccount());

        return bank;
    }

    private BankMasterResponseDTO mapToResponse(BankMaster bank) {

        BankMasterResponseDTO response = new BankMasterResponseDTO();

        response.setIfscCode(bank.getIfscCode());
        response.setBankName(bank.getBankName());
        response.setAddress(bank.getAddress());
        response.setBranchAddress(bank.getBranchAddress());
        response.setPinCode(bank.getPinCode());
        response.setCity(bank.getCity());
        response.setState(bank.getState());
        response.setMicrCode(bank.getMicrCode());
        response.setSwiftCode(bank.getSwiftCode());

        response.setManagerName(bank.getManagerName());
        response.setManagerEmail(bank.getManagerEmail());
        response.setManagerContact(bank.getManagerContact());

        response.setBankWebsite(bank.getBankWebsite());
        response.setInfoSourceName(bank.getInfoSourceName());
        response.setInfoSourceCode(bank.getInfoSourceCode());

        
        response.setHasDematAccount(bank.isHasDematAccount());

        return response;
    }
}
