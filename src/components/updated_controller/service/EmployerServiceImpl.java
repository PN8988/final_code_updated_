package com.investment.trinity.service;

import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dto.EmployerDTO;
import com.investment.trinity.dao.ClientProfileRepository;
import com.investment.trinity.dao.EmployerMasterRepository;
import com.investment.trinity.dao.EmployerRepository;
import com.investment.trinity.model.ClientProfile;
import com.investment.trinity.model.Employer;
import com.investment.trinity.model.EmployerMaster;

@Service
@Transactional
public class EmployerServiceImpl implements EmployerService {

    private final EmployerRepository employerRepo;
    private final ClientProfileRepository profileRepo;
    private final EmployerMasterRepository employerMasterRepo;

    public EmployerServiceImpl(EmployerRepository employerRepo,
                               ClientProfileRepository profileRepo,
                               EmployerMasterRepository employerMasterRepo) {
        this.employerRepo = employerRepo;
        this.profileRepo = profileRepo;
        this.employerMasterRepo = employerMasterRepo;
    }

    @Override
    public Employer addEmployer(EmployerDTO dto) {

        ClientProfile clientProfile = profileRepo
            .findById(dto.getProfileId())
            .orElseThrow(() -> new RuntimeException("Client profile not found"));

        EmployerMaster employerMaster = employerMasterRepo
            .findByTanNumber(dto.getTanNumber())
            .orElseThrow(() -> new RuntimeException("Employer master not found"));

        
        
        Employer employer = new Employer();
        employer.setEmployerName(dto.getEmployerName());
        employer.setPanNumber(dto.getPanNumber());
        employer.setDesignation(dto.getDesignation());
        employer.setFromDate(dto.getFromDate());
        employer.setToDate(dto.getToDate());
//        employer.setFormA(dto.getFormA());
//        employer.setFormB(dto.getFormB());

        employer.setClientProfile(clientProfile);
        employer.setEmployerMaster(employerMaster);
        
        if (dto.getProfileId() == null) {
            throw new IllegalArgumentException("profileId is required");
        }

        if (dto.getTanNumber() == null || dto.getTanNumber().isBlank()) {
            throw new IllegalArgumentException("tanNumber is required");
        }


        return employerRepo.save(employer);
    }


    @Override
    public Employer updateEmployer(Long empId, EmployerDTO dto) {

        Employer employer = employerRepo.findById(empId)
                .orElseThrow(() -> new RuntimeException("Employer not found"));

        mapDtoToEntity(dto, employer);
        return employerRepo.save(employer);
    }

    private void mapDtoToEntity(EmployerDTO dto, Employer employer) {

        employer.setEmployerName(dto.getEmployerName());
        employer.setPanNumber(dto.getPanNumber());
        employer.setDesignation(dto.getDesignation());
        employer.setFromDate(dto.getFromDate());
        employer.setToDate(dto.getToDate());

        try {
            if (dto.getFormA() != null && !dto.getFormA().isBlank()) {
                employer.setFormA(Base64.getDecoder().decode(dto.getFormA()));
            }
            if (dto.getFormB() != null && !dto.getFormB().isBlank()) {
                employer.setFormB(Base64.getDecoder().decode(dto.getFormB()));
            }
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid Base64 file data", e);
        }
    }

    @Override
    public List<Employer> getAllEmployers() {
        return employerRepo.findAll();
    }

    @Override
    public void deleteEmployer(Long empId) {
        employerRepo.deleteById(empId);
    }

    @Override
    public Employer getEmployerByTan(String tanNumber) {
        return employerRepo
                .findByEmployerMaster_TanNumber(tanNumber)
                .stream()
                .findFirst()
                .orElse(null);
    }
}
