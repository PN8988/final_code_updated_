package com.investment.trinity.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.dto.FinancialYearRequestDTO;
import com.dto.FinancialYearResponseDTO;
import com.investment.trinity.dao.FinancialYearRepository;
import com.investment.trinity.model.FinancialYear;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class FinancialYearService {

    private final FinancialYearRepository financialYearRepository;

    public FinancialYearService(FinancialYearRepository repository) {
        this.financialYearRepository = repository;
    }

    // CREATE
    public FinancialYearResponseDTO create(FinancialYearRequestDTO dto) {

        // if new FY is active → deactivate others
        if (dto.isActive()) {
            financialYearRepository.deactivateAll();
        }

        FinancialYear entity = new FinancialYear();
        entity.setYearLabel(dto.getYearLabel());
        entity.setActive(dto.isActive());

        return mapToDTO(financialYearRepository.save(entity));
    }

    // GET BY ID
    public FinancialYearResponseDTO getById(Long id) {
        FinancialYear entity = financialYearRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Financial Year not found"));

        return mapToDTO(entity);
    }

    // GET CURRENT ACTIVE FINANCIAL YEAR (SAFE)
  

    public FinancialYear getCurrentYear() {
        return financialYearRepository.findTopByIsActiveTrue()
                .orElseThrow(() -> new RuntimeException("No active financial year found"));
    }

    // GET ALL
    public List<FinancialYearResponseDTO> getAll() {
        return financialYearRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // UPDATE
    public FinancialYearResponseDTO update(Long id, FinancialYearRequestDTO dto) {

        FinancialYear entity = financialYearRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Financial Year not found"));

        // if setting active → deactivate others
        if (dto.isActive()) {
            financialYearRepository.deactivateAll();
        }

        entity.setYearLabel(dto.getYearLabel());
        entity.setActive(dto.isActive());

        return mapToDTO(financialYearRepository.save(entity));
    }

    // DELETE
    public void delete(Long id) {
        if (!financialYearRepository.existsById(id)) {
            throw new RuntimeException("Financial Year not found");
        }
        financialYearRepository.deleteById(id);
    }

    // MAPPER
    private FinancialYearResponseDTO mapToDTO(FinancialYear entity) {
        FinancialYearResponseDTO dto = new FinancialYearResponseDTO();
        dto.setFinanceId(entity.getFinanceId());
        dto.setYearLabel(entity.getYearLabel());
        dto.setActive(entity.isActive());
        return dto;
    }
}
