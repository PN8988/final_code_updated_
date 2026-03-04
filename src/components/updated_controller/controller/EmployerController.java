package com.investment.trinity.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dto.EmployerDTO;
import com.investment.trinity.model.Employer;
import com.investment.trinity.service.EmployerService;

@RestController
@RequestMapping("/api/employer")
@CrossOrigin(origins = "http://localhost:3000")
public class EmployerController {

    private final EmployerService employerService;

    public EmployerController(EmployerService employerService) {
        this.employerService = employerService;
    }

    @PostMapping("/employerForm")
    public ResponseEntity<Employer> createEmployer(@RequestBody EmployerDTO dto) {
        return ResponseEntity.ok(employerService.addEmployer(dto));
    }

    @PutMapping("/updateEmployer/{empId}")
    public ResponseEntity<Employer> updateEmployer(
            @PathVariable Long empId,
            @RequestBody EmployerDTO dto) {

        return ResponseEntity.ok(
                employerService.updateEmployer(empId, dto)
        );
    }

    @GetMapping("/employerForm")
    public ResponseEntity<List<Employer>> getAll() {
        return ResponseEntity.ok(employerService.getAllEmployers());
    }

    @DeleteMapping("/deleteEmployer/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        employerService.deleteEmployer(id);
        return ResponseEntity.ok("Employer deleted successfully");
    }

    @GetMapping("/getEmployerByTan/{tan}")
    public Employer getByTan(@PathVariable String tan) {
        return employerService.getEmployerByTan(tan);
    }
}
