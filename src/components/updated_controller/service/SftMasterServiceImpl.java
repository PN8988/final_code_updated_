package com.investment.trinity.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.investment.trinity.dao.SftMasterRepository;
import com.investment.trinity.model.SftMaster;

@Service
public class SftMasterServiceImpl implements SftMasterService {
	
	@Autowired
	SftMasterRepository sftMasterRepo;

	@Override
	public SftMaster addSftMaster(SftMaster sftMasters) {
		// TODO Auto-generated method stub
		return sftMasterRepo.save(sftMasters);
	}

	@Override
	public List<SftMaster> getAllSftMaster() {
		// TODO Auto-generated method stub
		return sftMasterRepo.findAll();
	}

	
	@Override
	public SftMaster updateSftMaster(String id, SftMaster updatedSft) {
	    return sftMasterRepo.findById(id).map(existing -> {
	        existing.setSftCode(updatedSft.getSftCode());
	        existing.setSftDescription(updatedSft.getSftDescription());
	        return sftMasterRepo.save(existing); // ✅ use the same repo object
	    }).orElseThrow(() -> new RuntimeException("SFT Master not found with id " + id));
	}

}
