package com.investment.trinity.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.investment.trinity.dao.BankImportRepository;
import com.investment.trinity.model.BankImport;
import com.investment.trinity.service.BankImportServiceImpl;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/bankimport")
@CrossOrigin(origins = "http://localhost:3000") // ✅ Allow React frontend
public class BankImportController {

    @Autowired
    private BankImportServiceImpl bankImportService;

    @Autowired
    private BankImportRepository bankImportRepo;

    // ✅ Import Excel File
    @PostMapping("/import")
    public ResponseEntity<String> saveBankData(@RequestBody List<BankImport> transactions) {
        try {
            for (BankImport trn : transactions) {
                bankImportRepo.save(trn);
            }
            return ResponseEntity.ok("Transactions saved successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body("Error saving transactions: " + e.getMessage());
        }
    }


    // ✅ Export to Excel
    @GetMapping("/export")
    public void exportToExcel(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setHeader("Content-Disposition", "attachment; filename=Bank_Report.xls");
        bankImportService.generateExcel(response);
    }

    // ✅ Fetch all data (for table display)
    @GetMapping("/list")
    public ResponseEntity<List<BankImport>> getAllBankImports() {
        return ResponseEntity.ok(bankImportRepo.findAll());
    }
}
