package com.investment.trinity.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.investment.trinity.model.Employee;
import com.investment.trinity.service.EmployeeService;

@RestController
@RequestMapping("api/employees")
@CrossOrigin(origins="http://localhost:3000")
public class EmployeeController {
	
	@Autowired
	EmployeeService employeeService;
	
	 @Autowired
	    private PasswordEncoder passwordEncoder;
	
//	@PostMapping("/addEmployee")
//	public Employee addEmployee(@RequestBody Employee employee) {
//		return employeeService.addEmployee(employee);
////	}
	

	@PostMapping("/saveEmployee")
	public ResponseEntity<Employee> saveEmployee(@RequestBody Employee emp) {
	    if (emp.getPassword() == null || emp.getPassword().isEmpty()) {
	        emp.setPassword(passwordEncoder.encode(emp.getPhone())); // Default password = phone
	    }
	    Employee saved = employeeService.saveEmployee(emp);
	    return ResponseEntity.ok(saved);
	}
	
	@PostMapping("/addEmployee")
	public ResponseEntity<Employee> addEmployee(@RequestBody Employee employee) {
	    Employee saved = employeeService.addEmployee(employee);
	    return ResponseEntity.ok(saved);
	}


    // ✅ Login Endpoint
//    @PostMapping("/login")
//    public ResponseEntity<String> login(@RequestBody Login loginRequest) {
//        boolean isValid = employeeService.validateLogin(
//                loginRequest.getUserId(),
//             loginRequest.getPassword()
//        );
//
//        if (isValid) {
//            return ResponseEntity.ok("Login successful!");
//        } else {
//            return ResponseEntity.status(401).body("Invalid credentials!");
//        }
//    }

	 @GetMapping("/nextEmpId")
	    public ResponseEntity<String> getNextEmployeeId() {
	        String nextId = employeeService.getNextEmployeeId();
	        return ResponseEntity.ok(nextId);
	    }

}
