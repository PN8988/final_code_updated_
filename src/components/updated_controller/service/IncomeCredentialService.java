package com.investment.trinity.service;

import org.springframework.stereotype.Service;

import com.dto.IncomeCredentialResponseDTO;
import com.dto.IncomeCredentialsRequestDTO;
import com.exception.DuplicateResourceException;
import com.exception.ResourceNotFoundException;
import com.investment.trinity.dao.IncomeCredentialRepository;
import com.investment.trinity.model.IncomeCredentials;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class IncomeCredentialService {

    private final IncomeCredentialRepository incomeRepo;

    public IncomeCredentialService(IncomeCredentialRepository incomeRepo) {
        this.incomeRepo = incomeRepo;
    }

    // ================= CREATE =================
    public IncomeCredentialResponseDTO create(IncomeCredentialsRequestDTO dto) {

        if (incomeRepo.existsByIncomeCredentialId(dto.getIncomeCredentialId())) {
            throw new DuplicateResourceException(
                "Income credentials already exist for this PAN");
        }

        IncomeCredentials entity = new IncomeCredentials();
        entity.setIncomeCredentialId(dto.getIncomeCredentialId());
        entity.setIncomeCredentialPassword(dto.getIncomeCredentialPassword());

        return mapToDTO(incomeRepo.save(entity));
    }

    // ================= GET BY PAN =================
    public IncomeCredentialResponseDTO getByPan(String panNumber) {

        IncomeCredentials entity = incomeRepo
                .findByIncomeCredentialId(panNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Income credentials not found for PAN: " + panNumber));

        return mapToDTO(entity);
    }

    // ================= UPDATE =================
    public IncomeCredentialResponseDTO update(Long id, IncomeCredentialsRequestDTO dto) {

        IncomeCredentials entity = incomeRepo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Income credentials not found"));

        entity.setIncomeCredentialId(dto.getIncomeCredentialId());
        entity.setIncomeCredentialPassword(dto.getIncomeCredentialPassword());

        return mapToDTO(incomeRepo.save(entity));
    }

    // ================= DELETE =================
    public void deleteByPan(String panNumber) {

        IncomeCredentials entity = incomeRepo
                .findByIncomeCredentialId(panNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Income credentials not found for PAN: " + panNumber));

        incomeRepo.delete(entity);
    }

    private IncomeCredentialResponseDTO mapToDTO(IncomeCredentials entity) {
        IncomeCredentialResponseDTO dto = new IncomeCredentialResponseDTO();
        dto.setIncomeId(entity.getIncomeId());
        dto.setIncomeCredentialId(entity.getIncomeCredentialId());
        dto.setIncomeCredentialPassword(entity.getIncomeCredentialPassword());
        return dto;
    }
}