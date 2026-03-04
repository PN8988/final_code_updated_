

package com.investment.trinity.controller;

import com.investment.trinity.model.TaxCalendar;
import com.investment.trinity.service.TaxCalendarService;
import com.investment.trinity.utility.TaxCalendarUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/calendar")
@CrossOrigin(origins = "http://localhost:3000") // React frontend
public class TaxCalendarController {

    @Autowired
    private TaxCalendarService taxService;

//    public TaxCalendarController(TaxCalendarService service) {
//        this.taxService = service;
//    }
    
    @PostMapping("/addTaxCalendar")
    public TaxCalendar addTaxCalendar(@RequestBody TaxCalendar taxCalendar) {
		return taxService.addTaxCalendar(taxCalendar);
    
    }
    
    @GetMapping("/getAllCalendarDetails")
    public List<TaxCalendar> getAllCalendars(){
		return taxService.getAllCalendars();
    	
    }
    @PutMapping("/update/{id}")
    public TaxCalendar updateTaxCalendar(@PathVariable("id") Long tax_Id,
                                         @RequestBody TaxCalendar updatedTax) {
        return taxService.updateTaxCalendar(tax_Id, updatedTax);
    }

    @DeleteMapping("/deleteTax/{id}")
    public ResponseEntity<String> deleteTax(@PathVariable Long id) {
        try {
            if (!taxService.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Record not found");
            }
            taxService.deleteTaxCalendar(id);   // ✅ call service delete
            return ResponseEntity.ok("Deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
    @GetMapping("/financial-month")
    public String getFinancialMonth(@RequestParam String date) {
        LocalDate localDate = LocalDate.parse(date);
        return TaxCalendarUtil.getFinancialMonth(localDate);
    }

    @GetMapping("/financial-date")
    public String getFinancialDate(@RequestParam String date) {
        LocalDate localDate = LocalDate.parse(date);
        return TaxCalendarUtil.getFinancialDate(localDate);
    }

    @GetMapping("/quarter")
    public String getQuarter(@RequestParam String date) {
        LocalDate localDate = LocalDate.parse(date);
        return TaxCalendarUtil.getQuarter(localDate);
    }

    @GetMapping("/half-year")
    public String getHalfYear(@RequestParam String date) {
        LocalDate localDate = LocalDate.parse(date);
        return TaxCalendarUtil.getHalfYear(localDate);
    }
    
    @GetMapping("/convert")
    public Map<String, String> convertDate(@RequestParam String date) {
        LocalDate localDate = LocalDate.parse(date);

        Map<String, String> result = new HashMap<>();
        result.put("financialMonth", TaxCalendarUtil.getFinancialMonth(localDate));
        result.put("financialDate", TaxCalendarUtil.getFinancialDate(localDate));
        result.put("quarter", TaxCalendarUtil.getQuarter(localDate));
        result.put("halfYear", TaxCalendarUtil.getHalfYear(localDate));

        return result;
    }
    
    @GetMapping("/years")
    public List<String> getYears() {
        return Arrays.asList("2022-23", "2023-24", "2024-25");
    }

    @GetMapping("/months/{year}")
    public List<String> getMonths(@PathVariable String year) {
        return Arrays.asList("April", "May", "June", "July", "August", 
                             "September", "October", "November", 
                             "December", "January", "February", "March");
    }

    @GetMapping("/dates/{year}/{month}")
    public List<Map<String, String>> getDates(@PathVariable String year, @PathVariable String month) {
        List<Map<String, String>> dates = new ArrayList<>();

        if (month.equals("April")) {
            dates.add(Map.of("date", "07-Apr-" + year, "event", "Payment of TDS"));
            dates.add(Map.of("date", "15-Apr-" + year, "event", "Advance Tax Payment"));
        } else if (month.equals("May")) {
            dates.add(Map.of("date", "31-May-" + year, "event", "Statement of Financial Transactions"));
        }

        return dates;
    }
}






   


