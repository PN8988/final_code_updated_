package com.investment.trinity.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dto.EmployerMasterDTO;
import com.investment.trinity.model.EmployerMaster;
import com.investment.trinity.service.EmployerMasterService;

@RestController
@RequestMapping("/api/employer-master")
@CrossOrigin(origins = "http://localhost:3000")
public class EmployerMasterController {

    private final EmployerMasterService employerService;

    public EmployerMasterController(EmployerMasterService employerService) {
        this.employerService = employerService;
    }

    /* =========================
       CREATE
       ========================= */
    @PostMapping("/addEmployer")
    public ResponseEntity<EmployerMaster> addEmployer(@RequestBody EmployerMaster employer) {
        EmployerMaster saved = employerService.saveEmployer(employer);
        return ResponseEntity.ok(saved);
    }

    /* =========================
       UPDATE
       ========================= */
    @PutMapping("/update/{tanNumber}")
    public ResponseEntity<EmployerMaster> updateEmployer(
            @PathVariable String tanNumber,
            @RequestBody EmployerMaster employer
    ) {
        return ResponseEntity.ok(
                employerService.updateEmployer(tanNumber, employer)
        );
    }

    /* =========================
       GET BY TAN
       ========================= */
    @GetMapping("/{tanNumber}")
    public ResponseEntity<EmployerMasterDTO> getEmployerByTan(
            @PathVariable String tanNumber
    ) {
        return ResponseEntity.ok(
                employerService.getEmployerByTanNumber(tanNumber)
        );
    }

    /* =========================
       GET ALL
       ========================= */
    @GetMapping("/all")
    public ResponseEntity<List<EmployerMasterDTO>> getAllEmployers() {
        return ResponseEntity.ok(employerService.getAllEmployers());
    }

    /* =========================
       DELETE
       ========================= */
    @DeleteMapping("/delete/{tanNumber}")
    public ResponseEntity<String> deleteEmployer(
            @PathVariable String tanNumber
    ) {
        employerService.deleteEmployer(tanNumber);
        return ResponseEntity.ok("Employer deleted successfully");
    }
}
