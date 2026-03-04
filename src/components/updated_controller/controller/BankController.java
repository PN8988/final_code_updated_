package com.investment.trinity.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dto.BankAccountRequestDTO;
import com.dto.BankAccountResponseDTO;
import com.investment.trinity.service.BankService;
import com.response.ApiResponse;

@RestController
@RequestMapping("/api/bank-accounts")
public class BankController {

    private final BankService bankService;

    // ✅ Fixed constructor name
    public BankController(BankService bankService) {
        this.bankService = bankService;
    }

    // ================= CREATE =================
    @PostMapping
    public ResponseEntity<ApiResponse<BankAccountResponseDTO>> createBankAccount(
            @Valid @RequestBody BankAccountRequestDTO dto) {

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Bank account created successfully",
                        bankService.createAccount(dto))
        );
    }
    
    @PostMapping("/by-pan/{panNumber}")
    public ResponseEntity<ApiResponse<BankAccountResponseDTO>> addBankByPan(
            @PathVariable String panNumber,
            @RequestBody BankAccountRequestDTO request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Bank account added successfully",
                        bankService.createBankAccountByPan(panNumber, request)
                )
        );
    }


    // ================= GET BY ID =================
    @GetMapping("/byAccount/{id}")
    public ResponseEntity<ApiResponse<BankAccountResponseDTO>> getBankAccount(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Bank account fetched successfully",
                        bankService.getAccountById(id))
        );
    }
    
    
 // ================= GET BY PAN =================
    @GetMapping("/by-pan/{panNumber}")
    public ResponseEntity<ApiResponse<List<BankAccountResponseDTO>>> getAccountsByPan(
            @PathVariable String panNumber) {

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Bank accounts fetched by PAN successfully",
                        bankService.getAccountsByPan(panNumber))
        );
    }


    // ================= GET ALL =================
    @GetMapping
    public ResponseEntity<ApiResponse<List<BankAccountResponseDTO>>> getAllBankAccounts() {

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "All bank accounts fetched successfully",
                        bankService.getAllAccounts())
        );
    }
    
   

    // ================= UPDATE =================
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BankAccountResponseDTO>> updateBankAccount(
            @PathVariable Long id,
            @Valid @RequestBody BankAccountRequestDTO dto) {

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Bank account updated successfully",
                        bankService.updateAccount(id, dto))
        );
    }

    // ================= DELETE =================
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBankAccount(
            @PathVariable Long id) {

        bankService.deleteAccount(id);

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Bank account deleted successfully",
                        null)
        );
    }

    // ================= GET BY IFSC =================
    @GetMapping("/by-ifsc/{ifscCode}")
    public ResponseEntity<ApiResponse<List<BankAccountResponseDTO>>> getAccountsByIfsc(
            @PathVariable String ifscCode) {

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Bank accounts fetched by IFSC successfully",
                        bankService.getAccountsByIfsc(ifscCode))
        );
    }
}
