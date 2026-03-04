package com.investment.trinity.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.investment.trinity.dao.SecurityMasterRepository;
import com.investment.trinity.model.SecurityMaster;

@Service
public class SecurityMasterServiceImpl implements SecurityMasterService {
	
	
	@Autowired
	SecurityMasterRepository securityMasterRepo;

	@Override
	public SecurityMaster addSecurityMasters(SecurityMaster securityMaster) {
		// TODO Auto-generated method stub
		return securityMasterRepo.save(securityMaster);
	}
	
	
	public List<SecurityMaster> getAllSecurities() {
        return securityMasterRepo.findAll();
    }

    // Get by ISIN
    public Optional<SecurityMaster> getSecurityById(String isinNo) {
        return securityMasterRepo.findById(isinNo);
    }

    // Update
//    public SecurityMaster updateSecurity(String isinNo, SecurityMaster updatedSecurity) {
//        return securityMasterRepo.findById(isinNo).map(existing -> {
//            existing.setSecurityName(updatedSecurity.getSecurityName());
//            existing.setSecClass(updatedSecurity.getSecClass());
//            existing.setSecurityType(updatedSecurity.getSecurityType());
//            existing.setSecCodeTax(updatedSecurity.getSecCodeTax());
//            existing.setPanNo(updatedSecurity.getPanNo());
//            existing.setInfoSourceAbbr(updatedSecurity.getInfoSourceAbbr());
//            existing.setTanNo(updatedSecurity.getTanNo());
//            return repository.save(existing);
//        }).orElseThrow(() -> new RuntimeException("Security not found with ISIN: " + isinNo));
//    }

    // Delete
    public void deleteSecurity(String isinNo) {
        if (!securityMasterRepo.existsById(isinNo)) {
            throw new RuntimeException("Security not found with ISIN: " + isinNo);
        }
        securityMasterRepo.deleteById(isinNo);
    }


//	@Override
//	public SecurityMaster updateSecurity(String isinNo, SecurityMaster updatedSecurity) {
//		// TODO Auto-generated method stub
//		return securityMasterRepo.findById(isinNo);
//	}

}
