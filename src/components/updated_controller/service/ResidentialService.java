package com.investment.trinity.service;

import java.util.List;

import com.dto.ResidentialPropRequestDTO;
import com.dto.ResidentialPropResponseDTO;

public interface ResidentialService {

    ResidentialPropResponseDTO saveProperty(ResidentialPropRequestDTO requestDTO);

    List<ResidentialPropResponseDTO> getByPan(String panId);

    ResidentialPropResponseDTO updateProperty(String propId, ResidentialPropRequestDTO requestDTO);

    void deleteProperty(String assetId);
}

