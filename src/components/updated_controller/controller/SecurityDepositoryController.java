package com.investment.trinity.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.investment.trinity.model.SecurityDepository;
import com.investment.trinity.service.SecurityDepositoryService;

@RestController
@RequestMapping("api/securities")
@CrossOrigin(origins="http://localhost:3000")
public class SecurityDepositoryController {

	@Autowired
	SecurityDepositoryService securityDepositoryService;
	
	@PostMapping("/addSecurityDepo")
    public SecurityDepository addSecurityDepository(@RequestBody SecurityDepository securityDepository) {
    	return securityDepositoryService.addSecurityDepository(securityDepository);
    }
    
	@GetMapping("/getAllDepository")
    public List<SecurityDepository> getAllDepositories() {
        return securityDepositoryService.getAllDepositories();  // ✅ call service, not repo
    }

    @GetMapping("/get/{depositoryID}")
    public Optional<SecurityDepository> getDepositoryById(@PathVariable String depositoryID) {
        return securityDepositoryService.getDepositoryById(depositoryID);
    }

    @PutMapping("/updateSecurityDepo/{depositoryID}")
    public SecurityDepository updateDepository(@PathVariable String depositoryID, @RequestBody SecurityDepository newData) {
        return securityDepositoryService.updateDepository(depositoryID, newData);
    }

    @DeleteMapping("/deleteDepository/{depositoryID}")
    public String deleteDepository(@PathVariable String depositoryID) {
        securityDepositoryService.deleteDepository(depositoryID);
        return "Depository with ID " + depositoryID + " deleted successfully.";
    }
}



