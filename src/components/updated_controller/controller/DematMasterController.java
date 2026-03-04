package com.investment.trinity.controller;

import java.util.List;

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

import com.investment.trinity.dao.DematMasterRepository;
import com.investment.trinity.model.Demat;
import com.investment.trinity.model.DematMaster;
import com.investment.trinity.service.DematMasterService;

@RestController
@CrossOrigin(origins="http://localhost:3000")
@RequestMapping("api/dematmaster")
public class DematMasterController {
	
	@Autowired
	DematMasterRepository  dematMasterRepo;
	
	@Autowired
	DematMasterService  dematMasterService;
	
	 @PostMapping("/adddemat")
	    public DematMaster createDematMaster(@RequestBody DematMaster dematMaster) {
	        return dematMasterService.addDematMaster(dematMaster);
	    }

	    // GET - All
	    @GetMapping("/getAllDemat")
	    public List<DematMaster> getAllDematMasters() {
	        return dematMasterService.getAllDematMasters();
	    }

//	    // GET - By ID
//	    @GetMapping("/getDematmaster/{id}")
//	    public DematMaster getDematMasterById(@PathVariable Long id) {
//	        return dematMasterService.getDematMasterById(id);
//	    }

	    // PUT - Update
	    @PutMapping("/updateDematmaster/{id}")
	    public DematMaster updateDematMaster(@PathVariable Long id, @RequestBody DematMaster dematMaster) {
	        return dematMasterService.updateDematMasters(id, dematMaster);
	    }
	    
	    @GetMapping("/getByDpid/{dpid}")
	    public ResponseEntity<DematMaster> getByDpid(@PathVariable String dpid) {

	        DematMaster dematMaster = dematMasterRepo.findByDpid(dpid)
	                .orElseThrow(() -> new RuntimeException("Invalid DPID: " + dpid));

	        return ResponseEntity.ok(dematMaster);
	    }



	    // DELETE
	    @DeleteMapping("/deleteDematmaster/{id}")
	    public String deleteDematMaster(@PathVariable Long id) {
	        return dematMasterService.deleteDematMaster(id);
	    }

}
