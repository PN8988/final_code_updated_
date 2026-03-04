package com.investment.trinity.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dto.ClientRequestDto;
import com.dto.ClientResponseDTO;
import com.investment.trinity.service.ClientService;
import com.response.ApiResponse;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    /*
     --------------------------------------------------
     CREATE CLIENT
     Only ADMIN / EMPLOYEE
     --------------------------------------------------
    */
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @PostMapping
    public ResponseEntity<ApiResponse<ClientResponseDTO>> createClient(
            @Valid @RequestBody ClientRequestDto request) {

        ClientResponseDTO client = clientService.createClient(request);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Client created successfully", client)
        );
    }

    /*
     --------------------------------------------------
     GET CLIENT BY ID
     --------------------------------------------------
    */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ClientResponseDTO>> getClient(@PathVariable Long id) {

        ClientResponseDTO client = clientService.getClientById(id);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Client fetched successfully", client)
        );
    }

    /*
     --------------------------------------------------
     GET CLIENTS BY USER ID ⭐ UPDATED
     USER -> MULTIPLE CLIENTS
     --------------------------------------------------
    */
    @GetMapping("/by-user/{userId}")
    public ResponseEntity<ApiResponse<List<ClientResponseDTO>>> getClientsByUser(
            @PathVariable Long userId) {

        List<ClientResponseDTO> clients =
                clientService.getClientsByUserId(userId);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "User clients fetched successfully", clients)
        );
    }

    /*
     --------------------------------------------------
     GET ALL CLIENTS
     --------------------------------------------------
    */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ClientResponseDTO>>> getAllClients() {

        List<ClientResponseDTO> clients = clientService.getAllClients();

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Clients fetched successfully", clients)
        );
    }

    /*
     --------------------------------------------------
     UPDATE CLIENT
     Only ADMIN / EMPLOYEE
     --------------------------------------------------
    */
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ClientResponseDTO>> updateClient(
            @PathVariable Long id,
            @Valid @RequestBody ClientRequestDto request) {

        ClientResponseDTO updatedClient =
                clientService.updateClient(id, request);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Client updated successfully", updatedClient)
        );
    }

    /*
     --------------------------------------------------
     DELETE CLIENT (SOFT DELETE)
     Only ADMIN / EMPLOYEE
     --------------------------------------------------
    */
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteClient(@PathVariable Long id) {

        clientService.deleteClient(id);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Client deleted successfully", null)
        );
    }
}