package com.investment.trinity.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dto.EmployerMasterDTO;
import com.investment.trinity.dao.EmployerMasterRepository;
import com.investment.trinity.model.EmployerMaster;

@Service
@Transactional
public class EmployerMasterService {

    private final EmployerMasterRepository employerRepo;

    public EmployerMasterService(EmployerMasterRepository employerRepo) {
        this.employerRepo = employerRepo;
    }

    /* =========================
       CREATE
       ========================= */
    public EmployerMaster saveEmployer(EmployerMaster employer) {

        if (employer.getTanNumber() == null || employer.getTanNumber().isBlank()) {
            throw new RuntimeException("TAN Number is required");
        }

        // Prevent duplicate TAN
        employerRepo.findByTanNumber(employer.getTanNumber())
                .ifPresent(e -> {
                    throw new RuntimeException("Employer with this TAN already exists");
                });

        return employerRepo.save(employer);
    }

    /* =========================
       UPDATE
       ========================= */
    public EmployerMaster updateEmployer(String tanNumber, EmployerMaster updatedEmployer) {

        EmployerMaster existing = employerRepo.findById(tanNumber)
                .orElseThrow(() -> new RuntimeException("Employer not found"));

        existing.setPanNumber(updatedEmployer.getPanNumber());
        existing.setEmployerName(updatedEmployer.getEmployerName());
        existing.setEmployerType(updatedEmployer.getEmployerType());
        existing.setHrName(updatedEmployer.getHrName());
        existing.setHrEmailId(updatedEmployer.getHrEmailId());
        existing.setHrContact(updatedEmployer.getHrContact());
        existing.setCompanyWebsite(updatedEmployer.getCompanyWebsite());
        existing.setPincode(updatedEmployer.getPincode());
        existing.setCity(updatedEmployer.getCity());
        existing.setState(updatedEmployer.getState());
        existing.setAddress1(updatedEmployer.getAddress1());
        existing.setAddress2(updatedEmployer.getAddress2());
        existing.setAddress3(updatedEmployer.getAddress3());

        return employerRepo.save(existing);
    }

    /* =========================
       GET BY TAN
       ========================= */
    public EmployerMasterDTO getEmployerByTanNumber(String tanNumber) {
        EmployerMaster emp = employerRepo.findByTanNumber(tanNumber)
                .orElseThrow(() -> new RuntimeException("Employer not found"));
        return new EmployerMasterDTO(emp);
    }

    /* =========================
       GET ALL
       ========================= */
    public List<EmployerMasterDTO> getAllEmployers() {
        return employerRepo.findAll()
                .stream()
                .map(EmployerMasterDTO::new)
                .collect(Collectors.toList());
    }

    /* =========================
       DELETE
       ========================= */
    public void deleteEmployer(String tanNumber) {
        EmployerMaster employer = employerRepo.findById(tanNumber)
                .orElseThrow(() -> new RuntimeException("Employer not found"));
        employerRepo.delete(employer);
    }
}
