package com.investment.trinity.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.investment.trinity.dao.SecurityDepositoryRepo;
import com.investment.trinity.model.SecurityDepository;

@Service
public class SecurityDepositoryServiceImpl implements SecurityDepositoryService {
	
	
	@Autowired
    SecurityDepositoryRepo securityDepositoryRepo;
	
	

	@Override
	public List<SecurityDepository> getAllDepositories() {
		// TODO Auto-generated method stub
		return securityDepositoryRepo.findAll();
	}

	@Override
	public Optional<SecurityDepository> getDepositoryById(String depositoryID) {
		// TODO Auto-generated method stub
		
		return securityDepositoryRepo.findById(depositoryID);
		
	}

	@Override
	public SecurityDepository updateDepository(String depositoryID, SecurityDepository updatedDepository) {
		// TODO Auto-generated method stub
		return securityDepositoryRepo.findById(depositoryID).map(depoId ->{
			depoId.setDepositoryName(updatedDepository.getDepositoryName());
			depoId.setShortName(updatedDepository.getShortName());
			return securityDepositoryRepo.save(depoId);
			
		}).orElseThrow(() -> new RuntimeException("Depository not found with ID: " + depositoryID));
	}

	@Override
	public void deleteDepository(String depositoryID) {
		if(!securityDepositoryRepo.existsById(depositoryID)) {
			throw new RuntimeException("Depository not found with ID:" +depositoryID);
		}
		securityDepositoryRepo.deleteById(depositoryID);
		
	}

	@Override
	public SecurityDepository addSecurityDepository(SecurityDepository securityDepository) {
		// TODO Auto-generated method stub
		return securityDepositoryRepo.save(securityDepository);
	}

}
