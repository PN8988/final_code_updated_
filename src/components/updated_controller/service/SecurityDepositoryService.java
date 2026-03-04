package com.investment.trinity.service;

import java.util.List;
import java.util.Optional;

import com.investment.trinity.model.SecurityDepository;

public interface SecurityDepositoryService {
	
	SecurityDepository addSecurityDepository(SecurityDepository securityDepository);
	List<SecurityDepository> getAllDepositories();
	Optional<SecurityDepository> getDepositoryById(String depositoryID);
	SecurityDepository updateDepository(String depositoryID, SecurityDepository updatedDepository);
	void deleteDepository(String depositoryID);
}
