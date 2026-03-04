package com.investment.trinity.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.investment.trinity.dao.CalendarMasterRepository;
import com.investment.trinity.dao.TaxCalendarMasterRepository;
import com.investment.trinity.model.CalendarMaster;
import com.investment.trinity.model.TaxCalendarMaster;

@RestController
@RequestMapping("/api/tax-calendar")
@CrossOrigin(origins = "http://localhost:3000")
public class TaxCalendarMasterController {

    @Autowired 
    private TaxCalendarMasterRepository taxRepo;
    
    @Autowired 
    private CalendarMasterRepository calRepo;

    // GET all tax masters
    @GetMapping("/getTaxYearMasters")
    public List<TaxCalendarMaster> getAllTaxYearMasters() {
        return taxRepo.findAll();
    }

    // POST new tax master
    @PostMapping("/addTaxYear")
    public ResponseEntity<?> createTaxCalendar(@RequestBody TaxCalendarMaster taxmaster) {
        try {
            if (taxmaster.getCalendarCode() != null && taxmaster.getCalendarCode().getCalendarId() != null) {
                CalendarMaster cm = calRepo.findById(taxmaster.getCalendarCode().getCalendarId())
                        .orElseThrow(() -> new RuntimeException("CalendarMaster not found"));
                taxmaster.setCalendarCode(cm);
            }
            TaxCalendarMaster saved = taxRepo.save(taxmaster);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving TaxCalendarMaster: " + e.getMessage());
        }
        
    }
//    @GetMapping("/financialyear/{fy}")
//    public List<CalendarMaster> getByFinancialYear(@PathVariable String fy) {
//        return calRepo.findAll()
//                   .stream()
//                   .filter(c -> fy.equals(c.getFinancialYear()))
//                   .toList();
//    }

    @GetMapping("/financialyear/{fy}")
    public List<CalendarMaster> getByFinancialYear(@PathVariable String fy) {
        return calRepo.findByFinancialYear(fy);
    }

}
