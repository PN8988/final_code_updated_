package com.investment.trinity.controller;

import com.investment.trinity.dao.BankMasterRepository;
import com.investment.trinity.model.BankMaster;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bank-master")
public class BankMasterController {

    private final BankMasterRepository bankMasterRepo;

    public BankMasterController(BankMasterRepository bankMasterRepo) {
        this.bankMasterRepo = bankMasterRepo;
    }

    @GetMapping
    public ResponseEntity<List<BankMaster>> getAllBanks() {
        return ResponseEntity.ok(bankMasterRepo.findAll());
    }

    @PostMapping
    public ResponseEntity<String> saveBank(@RequestBody BankMaster bank) {
        bankMasterRepo.save(bank);
        return ResponseEntity.ok("Bank saved successfully");
    }

    @GetMapping("/{ifscCode}")
    public ResponseEntity<?> getBankByIfsc(@PathVariable String ifscCode) {
        return bankMasterRepo.findByIfscCode(ifscCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
