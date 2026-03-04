package com.investment.trinity.controller;

import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.web.bind.annotation.*;

import com.investment.trinity.dao.ClientRepository;
import com.investment.trinity.dao.UserRepository;
import com.investment.trinity.model.UserEntity;
import com.investment.trinity.service.AdminService;

import org.springframework.http.ResponseEntity;
	import org.springframework.security.access.prepost.PreAuthorize;
	

	@RestController
	@RequestMapping("/api/v1/admin")
	@PreAuthorize("hasRole('ADMIN')") // Strict security for Admin Module
	public class AdminController {

	    @Autowired
	    private AdminService adminService;
	    
	    @Autowired
	    private ClientRepository clientRepo;
	    
	    @Autowired
	    private UserRepository userRepo;

	    // Manage Employee Accounts
	    @PostMapping("/employees")
	    public ResponseEntity<?> addEmployee(@RequestBody UserEntity employee) {
	        return ResponseEntity.ok(adminService.createEmployee(employee));
	    }

	    @GetMapping("/staff")
	    public ResponseEntity<?> listStaff() {
	        return ResponseEntity.ok(adminService.getAllStaff());
	    }

	    // Manage Financial Year (Critical for CA firm logic)
	    @PostMapping("/financial-year/toggle")
	    public ResponseEntity<?> updateFinancialYear(@RequestParam Long fyId) {
	        // Logic to switch the active financial year for the whole firm
	        return ResponseEntity.ok("Global Financial Year Updated");
	    }

	    // Admin Dashboard Statistics
	    @GetMapping("/stats")
	    public ResponseEntity<?> getFirmStats() {
	        // logic to count total clients, total investments this month, etc.
	        return ResponseEntity.ok("Statistics Data");
	    }
	    
//	    @PutMapping("/admin/assign-client")
//	    @PreAuthorize("hasRole('ADMIN')")
//	    public ResponseEntity<?> assignClient(
//	            @RequestParam Long clientId,
//	            @RequestParam Long employeeUserId
//	    ) {
//
//	        Client client = clientRepo.findByPanId(clientId)
//	            .orElseThrow();
//
//	        UserEntity employee = userRepo.findById(employeeUserId)
//	            .orElseThrow();
//
//	        if (employee.getRole() != UserRole.EMPLOYEE) {
//	            throw new RuntimeException("Not an employee");
//	        }
//
//	        client.setAssignedEmployee(employee);
//	        clientRepo.save(client);
//
//	        return ResponseEntity.ok("Assigned");
//	    }

	}
//	@Autowired
//	private MasterItemRepository masterRepo;


	// Employees
//	@GetMapping("/employees") public List<Employee> getEmployees(){ return employeeRepo.findAll(); }
//	@PostMapping("/employees") public Employee saveEmployee(@RequestBody Employee e){ return employeeRepo.save(e); }
//	@PutMapping("/employees/{id}") public Employee updateEmployee(@PathVariable Long id, @RequestBody Employee e){ e.setId(id); return employeeRepo.save(e); }
//	@DeleteMapping("/employees/{id}") public void deleteEmployee(@PathVariable Long id){ employeeRepo.deleteById(id); }


	// Clients
//	@GetMapping("/clients") public List<Client> getClients(){ return clientRepo.findAll(); }
//	@PostMapping("/clients") public Client saveClient(@RequestBody Client c){ return clientRepo.save(c); }
	//@PutMapping("/clients/{id}") public Client updateClient(@PathVariable Long id, @RequestBody Client c){ c.setId(id); return clientRepo.save(c); }
	//@DeleteMapping("/clients/{id}") public void deleteClient(@PathVariable Long id){ clientRepo.deleteById(id); }


	// Masters
//	@GetMapping("/masters/{category}") public List<MasterItem> getMasters(@PathVariable String category){ return masterRepo.findByCategory(category); }
//	@PostMapping("/masters") public MasterItem saveMaster(@RequestBody MasterItem m){ return masterRepo.save(m); }
//	@DeleteMapping("/masters/{id}") public void deleteMaster(@PathVariable Long id){ masterRepo.deleteById(id); }
//	}


