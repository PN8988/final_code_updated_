package com.investment.trinity.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dto.AddressRequest;
import com.dto.AddressResponseDTO;
import com.investment.trinity.dao.AddressRepo;
import com.investment.trinity.dao.ClientRepository;
import com.investment.trinity.dao.KycFormRepository;
import com.investment.trinity.dao.KycStepperRepository;
import com.investment.trinity.dao.UserRepository;
import com.investment.trinity.model.Address;
import com.investment.trinity.model.Client;
import com.investment.trinity.model.KycForm;
import com.investment.trinity.model.KycStepper;
import com.investment.trinity.model.UserEntity;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AddressService {

    @Autowired
    private AddressRepo addressRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private ClientRepository clientRepo;

    @Autowired
    private KycStepperRepository kycRepo;

    // ================= SAVE ADDRESS =================
    @Transactional
    public AddressResponseDTO saveByUser(AddressRequest dto) {

        Address address = new Address();

        setAddressFields(address, dto);
        setRelationships(address, dto);

        Address saved = addressRepo.save(address);
        return mapToDTO(saved);
    }

    // ================= UPDATE ADDRESS =================
    @Transactional
    public AddressResponseDTO updateAddress(Long userId, AddressRequest dto) {

        Address address = addressRepo.findFirstByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Address not found for userId: " + userId));

        setAddressFields(address, dto);

        Address updated = addressRepo.save(address);
        return mapToDTO(updated);
    }

    // ================= GET ADDRESS BY USER =================
    public List<AddressResponseDTO> getAddressesByUser(Long userId) {

        return addressRepo.findAllByUser_UserId(userId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ================= GET ADDRESS BY PAN =================
    public AddressResponseDTO getAddressByPan(String panId) {

        Address address = addressRepo.findFirstByClient_PanId(panId)
                .orElseThrow(() ->
                        new RuntimeException("Address not found for PAN: " + panId));

        return mapToDTO(address);
    }

    // ================= COMMON FIELD SETTER =================
    private void setAddressFields(Address address, AddressRequest dto) {

        address.setAddress1(dto.getAddress1());
        address.setAddress2(dto.getAddress2());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setState(dto.getState());
        address.setPincode(dto.getPincode());
    }

    // ================= RELATIONSHIP SETTER =================
    private void setRelationships(Address address, AddressRequest dto) {

        if (dto.getUserId() != null) {
            UserEntity user = userRepo.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            address.setUser(user);
        }

        if (dto.getClientId() != null) {
            Client client = clientRepo.findById(dto.getClientId())
                    .orElseThrow(() -> new RuntimeException("Client not found"));
            address.setClient(client);
        }

        if (dto.getKyc_stepid() != null) {
            KycStepper kycStepper = kycRepo.findByKycStepId(dto.getKyc_stepid())
                    .orElseThrow(() -> new RuntimeException("KYC not found"));
            address.setKycStepper(kycStepper);
        }
    }

    // ================= ENTITY → DTO =================
    public AddressResponseDTO mapToDTO(Address entity) {

        return new AddressResponseDTO(
                entity.getAddressId(),
                entity.getAddress1(),
                entity.getAddress2(),
                entity.getDistrict(),
                entity.getCity(),
                entity.getState(),
                entity.getPincode(),
                entity.getUser() != null ? entity.getUser().getUserId() : null,
                entity.getClient() != null ? entity.getClient().getClientId() : null,
                entity.getKycStepper() != null ? entity.getKycStepper().getKycStepId() : null
        );
    }
}