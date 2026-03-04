package com.investment.trinity.controller;

import java.util.List;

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

import com.investment.trinity.model.SftMaster;
import com.investment.trinity.service.SftMasterService;

@RestController
@RequestMapping("api/sft")
@CrossOrigin(origins="http://localhost:3000")
public class SftMasterController {

	@Autowired
	SftMasterService sftMasterService;
	
	@PostMapping("/addSftMasters")
	public SftMaster addSftMaster(@RequestBody SftMaster sftMasters) {
		return sftMasterService.addSftMaster(sftMasters);
	}
	
	@GetMapping("/getAllSftMaster")
	public List<SftMaster> getAllSftMaster( ){
		return sftMasterService.getAllSftMaster();
	}
	
	@PutMapping("/updateSftMaster/{sftCode}")
    public SftMaster updateSftMaster(@PathVariable String id, @RequestBody SftMaster updatedSft) {
        return sftMasterService.updateSftMaster(id, updatedSft);
    }

    // ✅ Delete SFT
//    @DeleteMapping("/deleteSftMaster/{sftCode}")
//    public String deleteSftMaster(@PathVariable("id") Long id) {
//        return sftMasterService.deleteSftMaster(id);
//    }
}

