package com.investment.trinity.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.investment.trinity.dao.DematMasterRepository;
import com.investment.trinity.model.DematMaster;

@Service
public class DematMasterServiceImpl implements DematMasterService {

    @Autowired
    private DematMasterRepository dematMasterRepository;

    @Override
    public DematMaster addDematMaster(DematMaster dematMaster) {
        return dematMasterRepository.save(dematMaster);
    }

    @Override
    public List<DematMaster> getAllDematMasters() {
        return dematMasterRepository.findAll();
    }

    /* 🔧 FIXED: return type matches interface */
    @Override
    public DematMaster getDematMasterByDpId(Long id) {
        return dematMasterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Demat Master not found"));
    }

    @Override
    public DematMaster updateDematMasters(Long id, DematMaster dematMasterDetails) {
        return dematMasterRepository.findById(id).map(demat -> {
            demat.setLoginId(dematMasterDetails.getLoginId());
            demat.setPassword(dematMasterDetails.getPassword());
            demat.setDepository(dematMasterDetails.getDepository());
            demat.setBrokerName(dematMasterDetails.getBrokerName());
            demat.setRegisteredMobileNo(dematMasterDetails.getRegisteredMobileNo());
            demat.setWebsite(dematMasterDetails.getWebsite());
            demat.setSupportNumber(dematMasterDetails.getSupportNumber());
            demat.setOpeningDate(dematMasterDetails.getOpeningDate());
            return dematMasterRepository.save(demat);
        }).orElseThrow(() -> new RuntimeException("Demat Master not found"));
    }

    @Override
    public String deleteDematMaster(Long id) {
        dematMasterRepository.deleteById(id);
        return "DematMaster deleted with id: " + id;
    }
}
