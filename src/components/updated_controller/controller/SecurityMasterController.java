package com.investment.trinity.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.investment.trinity.dao.SecurityDepositoryRepo;
import com.investment.trinity.model.SecurityDepository;
import com.investment.trinity.model.SecurityMaster;
import com.investment.trinity.service.SecurityMasterService;

@RestController
@RequestMapping("api/securities")
@CrossOrigin(origins="http://localhost:3000")
public class SecurityMasterController {
	
	@Autowired
	SecurityMasterService securityMasterService;
	
    @PostMapping("/addSecurityMaster")
	public SecurityMaster addSecurityMasters(@RequestBody SecurityMaster securityMaster) {
		return securityMasterService.addSecurityMasters(securityMaster);
	}
    
    
    
    @GetMapping("/getAllSecurity")
    public List<SecurityMaster> getAllSecurities() {
        return securityMasterService.getAllSecurities();
    }

    // Get by ISIN
    @GetMapping("/{isinNo}")
    public ResponseEntity<SecurityMaster> getSecurityById(@PathVariable String isinNo) {
        return securityMasterService.getSecurityById(isinNo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update by ISIN
//    @PutMapping("/{isinNo}")
//    public ResponseEntity<SecurityMaster> updateSecurity(@PathVariable String isinNo,
//                                                         @RequestBody SecurityMaster updatedSecurity) {
//        try {
//            SecurityMaster updated = securityMasterService.updateSecurity(isinNo, updatedSecurity);
//            return ResponseEntity.ok(updated);
//        } catch (RuntimeException e) {
//            return ResponseEntity.notFound().build();
//        }
//    }

    // Delete by ISIN
    @DeleteMapping("/{isinNo}")
    public ResponseEntity<Void> deleteSecurity(@PathVariable String isinNo) {
        try {
        	securityMasterService.deleteSecurity(isinNo);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    
    
    
    
}

