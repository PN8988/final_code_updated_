package com.investment.trinity.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.investment.trinity.dao.DematRepository;
import com.investment.trinity.model.Demat;

@Service
@Transactional
public class DematService {

    private final DematRepository dematRepository;

    public DematService(DematRepository dematRepository) {
        this.dematRepository = dematRepository;
    }

    // CREATE
    public Demat createDemat(Demat demat) {
        return dematRepository.save(demat);
    }

    // READ BY ID
    public Demat getDematById(String dematAccountNo) {
        return dematRepository.findById(dematAccountNo)
                .orElseThrow(() -> new RuntimeException("Demat account not found"));
    }

    // READ ALL
    public List<Demat> getAllDemats() {
        return dematRepository.findAll();
    }

    // UPDATE
    public Demat updateDemat(String dematAccountNo, Demat updatedDemat) {
        Demat existing = getDematById(dematAccountNo);

        existing.setAccountHolderName(updatedDemat.getAccountHolderName());
        existing.setNomineeDetails(updatedDemat.getNomineeDetails());
        existing.setClientProfile(updatedDemat.getClientProfile());
        existing.setDematMaster(updatedDemat.getDematMaster());
        existing.setFinancialRecord(updatedDemat.getFinancialRecord());

        return dematRepository.save(existing);
    }

    // DELETE
    public void deleteDemat(String dematAccountNo) {
        if (!dematRepository.existsById(dematAccountNo)) {
            throw new RuntimeException("Demat account not found");
        }
        dematRepository.deleteById(dematAccountNo);
    }
}
