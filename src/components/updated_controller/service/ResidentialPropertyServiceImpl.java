package com.investment.trinity.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dto.ResidentialPropRequestDTO;
import com.dto.ResidentialPropResponseDTO;
import com.investment.trinity.dao.ClientProfileRepository;
import com.investment.trinity.dao.KycFormRepository;
import com.investment.trinity.dao.ResidentialPropAddRepository;
import com.investment.trinity.model.ClientProfile;
import com.investment.trinity.model.KycForm;
import com.investment.trinity.model.ResidentialProp;
import com.mapper.ResidentialMapper;

@Service
public class ResidentialPropertyServiceImpl implements ResidentialService {

    @Autowired
    private ResidentialPropAddRepository residentialPropAddRepo;

    @Autowired
    private ClientProfileRepository clientRepository;
    
    
    @Autowired
    private KycFormRepository kycFormRepository;


    // ================== GENERATE PROPERTY ID ==================
    public String generatePropId(String panId, String occupancy) {

        String suffix = switch (occupancy.toUpperCase()) {
            case "SELF-OCCUPIED" -> "SO";
            case "LET-OUT" -> "LO";
            case "SOLD" -> "SALE";
            default -> "UNK";
        };

        String proposedId = panId + "_RES_" + suffix;

        int counter = 1;
        String uniqueId = proposedId;

        while (residentialPropAddRepo.existsByAssetId(uniqueId)) {
            uniqueId = proposedId + "_" + counter;
            counter++;
        }

        return uniqueId;
    }

    // ================== SAVE PROPERTY ==================
    @Override
    public ResidentialPropResponseDTO saveProperty(ResidentialPropRequestDTO requestDTO) {

        // 1. Fetch client
        ClientProfile client = clientRepository.findById(requestDTO.getClientProfileId())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        // 2. Get PAN from KYC
        KycForm kycForm = kycFormRepository.findByClientProfile(client)
                .orElseThrow(() -> new RuntimeException("KYC not completed for client"));

        String panId = kycForm.getPanNumber();

        // 3. DTO → Entity mapping
        ResidentialProp property = ResidentialMapper.toEntity(requestDTO);

        // 4. Set relation
        property.setClientProfile(client);

        // 5. Generate asset id if missing
        if (property.getAssetId() == null || property.getAssetId().isEmpty()) {
            String assetId = generatePropId(panId, property.getOccupancy());
            property.setAssetId(assetId);
        }

        // 6. Save
        ResidentialProp saved = residentialPropAddRepo.save(property);

        // 7. Entity → ResponseDTO
        return ResidentialMapper.toResponseDTO(saved);
    }


    // ================== GET ALL ==================
//    @Override
//    public List<ResidentialProp> getAllProperties() {
//        return residentialPropAddRepo.findAll();
//    }

    // ================== GET BY PAN ==================
    // FIXED: earlier returning all records
    @Override
    public List<ResidentialPropResponseDTO> getByPan(String panId) {

        return residentialPropAddRepo.findByClientProfile_KycForm_PanNumber(panId)
                .stream()
                .map(ResidentialMapper::toResponseDTO)
                .toList();
    }

    @Override
    public void deleteProperty(String assetId) {
        residentialPropAddRepo.deleteById(assetId);
    }


    // ================== GET BY ASSET ID ==================
//    @Override
//    public List<ResidentialProp> getPropertiesByAssetId(String assetId) {
//        return residentialPropAddRepo.findByAssetId(assetId);
//    }
//
//    // ================== FIND BY CLIENT PAN ==================
//    @Override
//    public List<ResidentialProp> findByClientPanId(String panId) {
//        return residentialPropAddRepo.findByClientProfilePanNumber(panId);
//    }

    // ================== UPDATE PROPERTY ==================
    @Override
    public ResidentialPropResponseDTO updateProperty(
            String propId,
            ResidentialPropRequestDTO requestDTO) {

        ResidentialProp existing = residentialPropAddRepo.findById(propId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        if (requestDTO.getLedgerId() != null)
            existing.setLedgerId(requestDTO.getLedgerId());

        if (requestDTO.getOccupancy() != null)
            existing.setOccupancy(requestDTO.getOccupancy());

        if (requestDTO.getUnitNo() != null)
            existing.setUnitNo(requestDTO.getUnitNo());

        if (requestDTO.getBuildingName() != null)
            existing.setBuildingName(requestDTO.getBuildingName());

        if (requestDTO.getStreet() != null)
            existing.setStreet(requestDTO.getStreet());

        ResidentialProp updated = residentialPropAddRepo.save(existing);

        return ResidentialMapper.toResponseDTO(updated);
    }

    
    
 // ================== GET BY CLIENT + FINANCIAL YEAR ==================
//    public List<ResidentialProp> getByClientAndFinancialYear(Long clientProfileId, Long financialYearId) {
//        return residentialPropAddRep.(clientProfileId, financialYearId);
//    }

    // ================== GET BY FINANCIAL YEAR ==================
    public List<ResidentialProp> getByFinancialYear(Long financialYearId) {
        return residentialPropAddRepo.findByFinancialYear_FinanceId(financialYearId);
    }

}
