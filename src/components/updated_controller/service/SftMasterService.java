package com.investment.trinity.service;

import java.util.List;

import com.investment.trinity.model.SftMaster;

public interface SftMasterService {
	
	SftMaster addSftMaster(SftMaster sftMasters);
	List<SftMaster> getAllSftMaster();
	SftMaster updateSftMaster( String sftCode, SftMaster updatedSft);
}
