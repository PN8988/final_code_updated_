package com.investment.trinity.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.investment.trinity.dao.AgreementDetailsRepository;
import com.investment.trinity.dao.ResidentialPropAddRepository;
import com.investment.trinity.model.AgreementDetails;
import com.investment.trinity.model.Owner;
import com.investment.trinity.model.ResidentialProp;

@Service
public class AgreementDetailsServiceImpl implements AgreementDetailsService {
	
	@Autowired
    private ResidentialPropAddRepository residentialRepo;
	
	@Autowired
	AgreementDetailsRepository agreementDetailsRepo;

	
	

	@Autowired
	private AgreementDetailsRepository agreementRepo;

	@Override
	public AgreementDetails addAquisitionDetails(AgreementDetails aquisition) {
	    String ownerPan = aquisition.getOwnerPan();
	    String assetId = aquisition.getResidentialProp().getAssetId();

	    // Check for existing record based on ownerPan + assetId
	    AgreementDetails existing = agreementRepo.findByOwnerPanAndResidentialProp_AssetId(ownerPan, assetId);

	    if (existing != null) {
	        // Update existing
	        existing.setAgreementValue(aquisition.getAgreementValue());
	        existing.setDate(aquisition.getDate());
	        existing.setGovtValue(aquisition.getGovtValue());
	        existing.setNoOfOwners(aquisition.getNoOfOwners());
	        existing.setOwnerName(aquisition.getOwnerName());
	        existing.setPercentShare(aquisition.getPercentShare());
	        existing.setRegistrationFees(aquisition.getRegistrationFees());
	        existing.setShareAmount(aquisition.getShareAmount());
	        existing.setStampDuty(aquisition.getStampDuty());
	        existing.setTotalAmount(aquisition.getTotalAmount());

	        return agreementRepo.save(existing);
	    }

	    // Save new if no duplicate
	    return agreementRepo.save(aquisition);
	}

	public AgreementDetails saveAgreement(AgreementDetails agreementDetails) {
	    for (Owner owner : agreementDetails.getOwners()) {
	        owner.setAgreementDetails(agreementDetails); // Set the relationship
	    }
	    return agreementRepo.save(agreementDetails);
	}




//		@Override
//		public AgreementDetails updateAquisitionDetails(AgreementDetails assetId) {
//			// TODO Auto-generated method stub
//			return agreementDetailsRepo.save(aquisitionId);
//		}
//















		@Override
		public AgreementDetails getAgreementDetailsById(Long id) {
			// TODO Auto-generated method stub
			return agreementDetailsRepo.findById(id).orElseThrow(()->new RuntimeException("Aquisition not found by ID:" +id));
		}






		@Override
		public List<AgreementDetails> getAllAgreementDetails() {
			// TODO Auto-generated method stub
			return agreementDetailsRepo.findAll();
		}






		@Override
		public AgreementDetails deleteAgreementDetailsById(Long id) {
			if(!agreementDetailsRepo.existsById(id)) {
				throw new RuntimeException("Aquisition not found with ID:"+id);
				
			}
			agreementDetailsRepo.deleteById(id);
		System.out.println("deleted successfully");
			return null;
		}






//		@Override
//		public AgreementDetails updateAgreementOwners(Long id) {
//			// TODO Auto-generated method stub
//			AgreementDetails agreement = agreementDetailsRepo.findById(id).orElseThrow(()->new RuntimeException("Employee not exist with thid ID:" +id));
//			
//			return agreementDetailsRepo.;
//		}


		
		
		
	    }



		





	





		






	


