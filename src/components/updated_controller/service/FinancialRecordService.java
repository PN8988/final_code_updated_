package com.investment.trinity.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dto.FinancialRecordDTO;
import com.dto.FinancialRecordDTO;
import com.dto.FinancialRecordResponseDTO;
import com.enumdata.RecordStatus;
import com.investment.trinity.dao.ClientProfileRepository;
import com.investment.trinity.dao.FinancialRecordRepository;
import com.investment.trinity.dao.FinancialYearRepository;
import com.investment.trinity.model.ClientProfile;
import com.investment.trinity.model.FinancialRecord;
import com.investment.trinity.model.FinancialYear;

@Service
@Transactional
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepo;
    private final ClientProfileRepository clientRepo;
    private final FinancialYearRepository financialYearRepo;

    // ✅ Constructor name must match class name
    public FinancialRecordService(
            FinancialRecordRepository recordRepo,
            ClientProfileRepository clientRepo,
            FinancialYearRepository financialYearRepo) {

        this.recordRepo = recordRepo;
        this.clientRepo = clientRepo;
        this.financialYearRepo = financialYearRepo;
    }

    // ================= CREATE =================
    public FinancialRecordResponseDTO save(FinancialRecordDTO requestDTO) {

        ClientProfile client = clientRepo.findById(requestDTO.getProfileId())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        FinancialYear financialYear = financialYearRepo.findById(requestDTO.getFinanceId())
                .orElseThrow(() -> new RuntimeException("Financial year not found"));

        FinancialRecord record = new FinancialRecord();
        record.setClientProfile(client);
        record.setFinancialYear(financialYear);
        record.setTotalIncome(requestDTO.getTotalIncome());
        record.setInvestmentAmount(requestDTO.getInvestmentAmount());

        if (requestDTO.getStatus() != null) {
            record.setStatus(RecordStatus.valueOf(requestDTO.getStatus().toUpperCase()));
        }

        return mapToResponse(recordRepo.save(record));
    }

    // ================= UPDATE =================
    public FinancialRecordResponseDTO update(Long id, FinancialRecordDTO requestDTO) {

        FinancialRecord record = recordRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Financial record not found"));

        if (requestDTO.getTotalIncome() != null)
            record.setTotalIncome(requestDTO.getTotalIncome());

        if (requestDTO.getInvestmentAmount() != null)
            record.setInvestmentAmount(requestDTO.getInvestmentAmount());

        if (requestDTO.getStatus() != null)
            record.setStatus(RecordStatus.valueOf(requestDTO.getStatus().toUpperCase()));

        return mapToResponse(recordRepo.save(record));
    }

    // ================= GET BY CLIENT =================
    public List<FinancialRecordResponseDTO> getByClient(Long clientProfileId) {

        return recordRepo.findByClientProfile_ProfileId(clientProfileId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ================= GET BY ID =================
    public FinancialRecordResponseDTO getById(Long id) {

        FinancialRecord record = recordRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        return mapToResponse(record);
    }

    // ================= DELETE =================
    public void delete(Long id) {

        if (!recordRepo.existsById(id)) {
            throw new RuntimeException("Record not found");
        }

        recordRepo.deleteById(id);
    }

    // ================= ENTITY → DTO MAPPER =================
    private FinancialRecordResponseDTO mapToResponse(FinancialRecord record) {

        FinancialRecordResponseDTO dto = new FinancialRecordResponseDTO();

        dto.setId(record.getId());
        dto.setTotalIncome(record.getTotalIncome());
        dto.setInvestmentAmount(record.getInvestmentAmount());
        dto.setCreatedAt(record.getCreatedAt());

        if (record.getStatus() != null)
            dto.setStatus(record.getStatus().name());

        if (record.getClientProfile() != null)
            dto.setProfileId(record.getId());

        if (record.getFinancialYear() != null)
            dto.setFinanceId(record.getFinancialYear().getFinanceId());

        return dto;
    }
}
