package com.investment.trinity.service;

import java.util.List;

import com.investment.trinity.model.AgreementDetails;


public interface AgreementDetailsService {
	
	AgreementDetails addAquisitionDetails(AgreementDetails Aquision);
//	AgreementDetails saveAquisionDetails(AgreementDetails AcquiId);
//   AgreementDetails updateAquisitionDetails(AgreementDetails aquisitionId);
     List <AgreementDetails> getAllAgreementDetails();
    
     AgreementDetails getAgreementDetailsById(Long id);
// 	AgreementDetails updateAgreementOwners(Long id);
     AgreementDetails deleteAgreementDetailsById(Long aquiId);
     AgreementDetails saveAgreement(AgreementDetails agreementDetails);

}
