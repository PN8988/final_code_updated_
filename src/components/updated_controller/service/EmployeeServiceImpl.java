package com.investment.trinity.service;


import java.util.Optional;

import org.springframework.http.ResponseEntity;
//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import com.investment.trinity.dao.EmployeeRepository;
import com.investment.trinity.model.Employee;



@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

   // @Autowired
    public EmployeeServiceImpl(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/nextEmpId")
    public ResponseEntity<String> getNextEmpId() {
        String maxId = employeeRepository.findLatestEmpId();
        String nextId = "EMP001";

        if (maxId != null) {
            int num = Integer.parseInt(maxId.substring(3)) + 1;
            nextId = String.format("EMP%03d", num);
        }
        return ResponseEntity.ok(nextId);
    }

    @Override
    public Employee saveEmployee(Employee employee) {
        String newEmpId = getNextEmployeeId();
        employee.setEmployeeId(newEmpId);

        // Set default password as encoded phone number or fallback
        if (employee.getPhone() != null && !employee.getPhone().isEmpty()) {
            employee.setPassword(passwordEncoder.encode(employee.getPhone()));
        } else {
            employee.setPassword(passwordEncoder.encode("Temp@123"));
        }

        return employeeRepository.save(employee);
    }

    @Override
    public boolean validateLogin(String username, String rawPassword) {
        // ✅ Find user by email
        Optional<Employee> employeeOpt = employeeRepository.findByEmail(username);

        // ✅ Try fallback (employeeId) if not found by email
        if (!employeeOpt.isPresent()) {
            employeeOpt = employeeRepository.findById(username);
        }

        // ✅ Compare passwords
        if (employeeOpt.isPresent()) {
            Employee emp = employeeOpt.get();
            return passwordEncoder.matches(rawPassword, emp.getPassword());
        }
        return false;
    }

	@Override
	public Employee addEmployee(Employee employee) {
		// TODO Auto-generated method stub
		return employeeRepository.save(employee);
	}

	@Override
	public String getNextEmployeeId() {
		// TODO Auto-generated method stub
		return null;
	}
}
