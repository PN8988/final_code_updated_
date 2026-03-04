package com.investment.trinity.service;

import java.util.List;
import java.util.Optional;

import com.investment.trinity.model.SecurityMaster;

public interface SecurityMasterService {
	SecurityMaster addSecurityMasters(SecurityMaster securityMaster);
	List<SecurityMaster> getAllSecurities();
	Optional<SecurityMaster> getSecurityById(String isinNo);
//	SecurityMaster updateSecurity(String isinNo, SecurityMaster updatedSecurity);
	void deleteSecurity(String isinNo);

}
