package com.investment.trinity.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dto.ClientProfileRequestDto;
import com.dto.ClientProfileResponseDTO;
import com.exception.DuplicateResourceException;
import com.exception.ResourceNotFoundException;
import com.investment.trinity.dao.ClientProfileRepository;
import com.investment.trinity.dao.ClientRepository;
import com.investment.trinity.dao.FinancialYearRepository;
import com.investment.trinity.dao.KycFormRepository;
import com.investment.trinity.dao.UserRepository;
import com.investment.trinity.model.Client;
import com.investment.trinity.model.ClientProfile;
import com.investment.trinity.model.FinancialYear;
import com.investment.trinity.model.KycForm;
import com.investment.trinity.model.UserEntity;
import com.mapper.ClientProfileMapper;
import com.enumdata.ProfileStatus;

@Service
@Transactional
public class ClientProfileService {

    private final ClientProfileRepository profileRepo;
    private final UserRepository userRepo;
    private final ClientRepository clientRepo;
    private final FinancialYearRepository fyRepo;
    private final KycFormRepository kycRepo;

    public ClientProfileService(ClientProfileRepository profileRepo,
                                UserRepository userRepo,
                                ClientRepository clientRepo,
                                FinancialYearRepository fyRepo,
                                KycFormRepository kycRepo) {
        this.profileRepo = profileRepo;
        this.userRepo = userRepo;
        this.clientRepo = clientRepo;
        this.fyRepo = fyRepo;
        this.kycRepo = kycRepo;
    }

    // CREATE CLIENT PROFILE
    public ClientProfileResponseDTO createProfile(ClientProfileRequestDto dto) {

        UserEntity user = userRepo.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Client client = clientRepo.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));

        FinancialYear fy = fyRepo.findById(dto.getFinancialYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Financial year not found"));

        // Duplicate check
        if (profileRepo.existsByClientAndFinancialYear(client, fy)) {
            throw new DuplicateResourceException("Client profile already exists for this financial year");
        }

        ClientProfile profile = new ClientProfile();
        profile.setUser(user);
        profile.setClient(client);
        profile.setFinancialYear(fy);

        // Link KYC if provided
     // Link new KYC form if provided
        if (dto.getKycId() != null) {
            KycForm kyc = kycRepo.findById(dto.getKycId())
                    .orElseThrow(() -> new ResourceNotFoundException("KYC form not found"));

            profile.linkKyc(kyc);
        }

   
         

        // Enum conversion with safe handling
        if (dto.getProfileStatus() != null) {
            profile.setProfileStatus(ProfileStatus.valueOf(dto.getProfileStatus().toUpperCase()));
        }

        ClientProfile saved = profileRepo.save(profile);
        return ClientProfileMapper.toDTO(saved);
    }

    // GET BY ID
    @Transactional(readOnly = true)
    public ClientProfileResponseDTO getProfileById(Long profileId) {
        ClientProfile profile = profileRepo.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
        return ClientProfileMapper.toDTO(profile);
    }

    // GET ALL PROFILES
    @Transactional(readOnly = true)
    public List<ClientProfileResponseDTO> getAllProfiles() {
        return profileRepo.findAll().stream()
                .map(ClientProfileMapper::toDTO)
                .collect(Collectors.toList());
    }

    // UPDATE
    public ClientProfileResponseDTO updateProfile(Long profileId, ClientProfileRequestDto dto) {
        ClientProfile profile = profileRepo.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));

        // Update status safely
        if (dto.getProfileStatus() != null) {
            profile.setProfileStatus(ProfileStatus.valueOf(dto.getProfileStatus().toUpperCase()));
        }

        // Link new KYC form if provided
        if (dto.getKycId() != null) {
            KycForm kyc = kycRepo.findById(dto.getKycId())
                    .orElseThrow(() -> new ResourceNotFoundException("KYC form not found"));
            profile.setKycForm(kyc);
            kyc.setClientProfile(profile);

        }

        return ClientProfileMapper.toDTO(profileRepo.save(profile));
    }

    // DELETE
    public void deleteProfile(Long profileId) {
        if (!profileRepo.existsById(profileId)) {
            throw new ResourceNotFoundException("Profile not found");
        }
        profileRepo.deleteById(profileId);
    }

private ProfileStatus parseProfileStatus(String status) {
    try {
        return ProfileStatus.valueOf(status.toUpperCase());
    } catch (Exception e) {
        throw new IllegalArgumentException("Invalid profile status: " + status);
    }
}


public ClientProfileResponseDTO getByUserAndYear(Long userId, Long financialYearId) {

    ClientProfile profile = profileRepo.findByUser_UserIdAndFinancialYear_FinanceId(userId, financialYearId)
            .orElseThrow(() ->
                    new RuntimeException("Profile not found for given user and financial year"));

    return mapToResponse(profile);
}

private ClientProfileResponseDTO mapToResponse(ClientProfile profile) {

    ClientProfileResponseDTO dto = new ClientProfileResponseDTO();

    // Profile ID
    dto.setProfileId(profile.getProfileId());

    // User details
    if (profile.getUser() != null) {
        dto.setUserId(profile.getUser().getUserId());
    }

    // Client details
    if (profile.getClient() != null) {
        dto.setClientId(profile.getClient().getClientId());
    }

    // Financial year
    if (profile.getFinancialYear() != null) {
        dto.setFinancialYearId(profile.getFinancialYear().getFinanceId());
    }

    // KYC
    if (profile.getKycForm() != null) {
        dto.setKycId(profile.getKycForm().getKycId());
    }

    // Profile status (enum → string)
    if (profile.getProfileStatus() != null) {
        dto.setProfileStatus(profile.getProfileStatus().name());
    }

    return dto;
}


}