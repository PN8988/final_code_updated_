package com.investment.trinity.service;

import java.util.List;

import com.dto.EmployerDTO;
import com.investment.trinity.model.Employer;

public interface EmployerService {

    // CREATE
    Employer addEmployer(EmployerDTO employerDTO);

    // UPDATE
    Employer updateEmployer(Long empId, EmployerDTO employerDTO);

    // DELETE
    void deleteEmployer(Long empId);

    // READ
    Employer getEmployerByTan(String tanNumber);

    List<Employer> getAllEmployers();
}
