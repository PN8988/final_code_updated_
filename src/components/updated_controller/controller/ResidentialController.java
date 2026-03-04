package com.investment.trinity.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dto.ResidentialPropRequestDTO;
import com.dto.ResidentialPropResponseDTO;
import com.investment.trinity.service.ResidentialService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/residential")
@CrossOrigin(origins = "http://localhost:3000")
public class ResidentialController {

    private final ResidentialService residentialService;

    public ResidentialController(ResidentialService residentialService) {
        this.residentialService = residentialService;
    }

    // ✅ SAVE PROPERTY
    @PostMapping("/addProperty")
    public ResponseEntity<ResidentialPropResponseDTO> saveResidential(
            @RequestBody @Valid ResidentialPropRequestDTO requestDTO) {

        ResidentialPropResponseDTO response =
                residentialService.saveProperty(requestDTO);

        return ResponseEntity.ok(response);
    }
    

    // ✅ GET BY PAN
    @GetMapping("/pan/{panId}")
    public ResponseEntity<List<ResidentialPropResponseDTO>> getByPan(
            @PathVariable String panId) {

        return ResponseEntity.ok(residentialService.getByPan(panId));
    }

    // ✅ UPDATE
    @PutMapping("/update/{propId}")
    public ResponseEntity<ResidentialPropResponseDTO> updateProperty(
            @PathVariable String propId,
            @RequestBody ResidentialPropRequestDTO requestDTO) {

        return ResponseEntity.ok(
                residentialService.updateProperty(propId, requestDTO)
        );
    }

    // ✅ DELETE
    @DeleteMapping("/delete/{assetId}")
    public ResponseEntity<String> deleteProperty(@PathVariable String assetId) {
        residentialService.deleteProperty(assetId);
        return ResponseEntity.ok("Property deleted successfully");
    }
    
}
