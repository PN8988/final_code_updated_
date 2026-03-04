package com.investment.trinity.service;

import java.util.List;
import java.util.Optional;

import com.investment.trinity.model.DematMaster;

public interface DematMasterService {

DematMaster addDematMaster(DematMaster dematMaster);
List<DematMaster> getAllDematMasters();
DematMaster getDematMasterByDpId(Long id);
DematMaster updateDematMasters(Long id, DematMaster dematMasterDetails);
String deleteDematMaster(Long id);
	    
}
