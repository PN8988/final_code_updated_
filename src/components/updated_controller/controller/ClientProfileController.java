package com.investment.trinity.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dto.ClientProfileRequestDto;
import com.dto.ClientProfileResponseDTO;
import com.investment.trinity.service.ClientProfileService;
import com.response.ApiResponse;

@RestController
@RequestMapping("/api/client-profiles")
public class ClientProfileController {

    private final ClientProfileService profileService;

    public ClientProfileController(ClientProfileService profileService) {
        this.profileService = profileService;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<ApiResponse<ClientProfileResponseDTO>> createProfile(
            @Valid @RequestBody ClientProfileRequestDto dto) {

        ClientProfileResponseDTO response = profileService.createProfile(dto);
        return ResponseEntity.ok(new ApiResponse<>(true, "Profile created successfully", response));
    }

    // GET BY ID
 // GET BY USER ID
    @GetMapping("/by-user/{userId}")
    public ResponseEntity<ApiResponse<ClientProfileResponseDTO>> getProfileByUserId(
            @PathVariable Long userId) {

        ClientProfileResponseDTO response = profileService.getProfileById(userId);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Profile fetched successfully", response)
        );
    }

    @GetMapping("/by-user-and-year")
    public ResponseEntity<ApiResponse<ClientProfileResponseDTO>> getByUserAndYear(
            @RequestParam Long userId,
            @RequestParam Long financialYearId) {

        ClientProfileResponseDTO response =
                profileService.getByUserAndYear(userId, financialYearId);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Profile fetched", response)
        );
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<ApiResponse<List<ClientProfileResponseDTO>>> getAllProfiles() {
        List<ClientProfileResponseDTO> profiles = profileService.getAllProfiles();
        return ResponseEntity.ok(new ApiResponse<>(true, "All profiles fetched successfully", profiles));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ClientProfileResponseDTO>> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody ClientProfileRequestDto dto) {

        ClientProfileResponseDTO updated = profileService.updateProfile(id, dto);
        return ResponseEntity.ok(new ApiResponse<>(true, "Profile updated successfully", updated));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProfile(@PathVariable Long id) {
        profileService.deleteProfile(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Profile deleted successfully", null));
    }
}
