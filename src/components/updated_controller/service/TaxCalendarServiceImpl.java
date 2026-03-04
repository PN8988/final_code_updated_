//package com.service;
//
//import com.dao.TaxCalendarRepository;
//import com.model.TaxCalendar;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class TaxCalendarServiceImpl implements TaxCalendarService {
//
//	@Autowired
//    private TaxCalendarRepository taxRepo;

//    public TaxCalendarService(TaxCalendarRepository repo) {
//        this.repo = repo;
//    }

//    public List<TaxCalendar> getAll() {
//        return taxRepo.findAll();
//    }
//
//    public TaxCalendar getById(Long id) {
//        return taxRepo.findById(id).orElse(null);
//    }
//
//    public TaxCalendar save(TaxCalendar taxCalendar) {
//        return taxRepo.save(taxCalendar);
//    }

//    public TaxCalendar update(Long id, TaxCalendar updated) {
//        return taxRepo.findById(id).map(existing -> {
//            existing.setFinancialYear(updated.getFinancialYear());
//            existing.setAssessmentYear(updated.getAssessmentYear());
//            existing.setFromDate(updated.getFromDate());
//            existing.setToDate(updated.getToDate());
//            return repo.save(existing);
//        }).orElse(null);
//    }

//    public void delete(Long id) {
//    	taxRepo.deleteById(id);
//    }
//
//    public boolean existsByFY(String financialYear) {
//        return taxRepo.existsByFinancialYear(financialYear);
//    }
	
//	package com.service;
//
//	import com.dao.TaxCalendarRepository;
//	import com.model.TaxCalendar;
//	import org.springframework.stereotype.Service;
//
//	import java.util.List;

	//@Service
	//public class TaxCalendarServiceImpl implements TaxCalendarService {

//	    private final TaxCalendarRepository repo;
//
//	    public TaxCalendarService(TaxCalendarRepository repo) {
//	        this.repo = repo;
	   // }

//	    public List<TaxCalendar> getAll() {
//	        return taxRepo.findAll();
//	    }
//
//	    public TaxCalendar getById(Long id) {
//	        return taxRepo.findById(id).orElse(null);
//	    }
//
//	    public TaxCalendar save(TaxCalendar taxCalendar) {
//	        // Auto-generate Assessment Year from Financial Year
//	        taxCalendar.setAssessmentYear(generateAY(taxCalendar.getFinancialYear()));
//	        return taxRepo.save(taxCalendar);
//	    }

//	    public TaxCalendar update(Long id, TaxCalendar updated) {
//	        return taxRepo.findById(id).map(existing -> {
//	            existing.setFinancialYear(updated.getFinancialYear());
//	            existing.setAssessmentYear(generateAY(updated.getFinancialYear())); // recalc AY
//	            existing.setFromDate(updated.getFromDate());
//	            existing.setToDate(updated.getToDate());
//	            return repo.save(existing);
//	        }).orElse(null);
//	    }


	    package com.investment.trinity.service;

	    import com.investment.trinity.dao.TaxCalendarRepository;
import com.investment.trinity.model.TaxCalendar;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

	    @Service
	    public class TaxCalendarServiceImpl implements TaxCalendarService {

	    	@Autowired
	        private TaxCalendarRepository taxRepo;

	       

//	        public List<TaxCalendar> getAll() {
//	            return taxRepo.findAll();
//	        }
//
//	        public TaxCalendar getById(Long id) {
//	            return taxRepo.findById(id).orElse(null);
//	        }
//
//	        // 🔹 Save new or update existing record
//	        public TaxCalendar saveOrUpdate(TaxCalendar taxCalendar) {
//	            Optional<TaxCalendar> existing = taxRepo.findByFinancialYear(taxCalendar.getFinancialYear());
//
//	            if (existing.isPresent()) {
//	                TaxCalendar record = existing.get();
//	                record.setAssessmentYear(taxCalendar.getAssessmentYear());
//	                record.setFromDate(taxCalendar.getFromDate());
//	                record.setToDate(taxCalendar.getToDate());
//	                record.setLongName(taxCalendar.getLongName());
//	                return taxRepo.save(record);
//	            } else {
//	                return taxRepo.save(taxCalendar);
//	            }
//	        }

			@Override
			public TaxCalendar addTaxCalendar(TaxCalendar taxCalendar) {
				// TODO Auto-generated method stub
				return taxRepo.save(taxCalendar);
			}

			@Override
			public List<TaxCalendar> getAllCalendars() {
				// TODO Auto-generated method stub
				return taxRepo.findAll();
			}

			@Override
			public TaxCalendar updateTaxCalendar(Long tax_Id, TaxCalendar updatedTax) {
			    return taxRepo.findById(tax_Id).map(existingTax -> {
			        existingTax.setFinancialYear(updatedTax.getFinancialYear());
			        existingTax.setAssessmentYear(updatedTax.getAssessmentYear());
			        existingTax.setFromDate(updatedTax.getFromDate());
			        existingTax.setToDate(updatedTax.getToDate());
			        existingTax.setLongName(updatedTax.getLongName());
			        return taxRepo.save(existingTax);
			    }).orElseThrow(() -> new RuntimeException("TaxCalendar not found with id " + tax_Id));
			}


		    // Delete TaxCalendar
		    
			@Override
		    public void deleteTaxCalendar(Long id) {
		        if (!taxRepo.existsById(id)) {
		            throw new RuntimeException("TaxCalendar not found with id " + id);
		        }
		        taxRepo.deleteById(id);
		    }

		    @Override
		    public boolean existsById(Long id) {
		        return taxRepo.existsById(id);
		    }
		 // TaxCalendarService.java
		    public TaxCalendar formatAndSave(TaxCalendar calendar) {
		        // Convert input dates into Tax-Calendar format
		        LocalDate start = LocalDate.parse(calendar.getFromDate());
		        LocalDate end = LocalDate.parse(calendar.getToDate());

		        // Example: format month as M01.APR
		        DateTimeFormatter monthFmt = DateTimeFormatter.ofPattern("MMM").withLocale(Locale.ENGLISH);
		        String startMonth = "M" + String.format("%02d", start.getMonthValue()) + "." + start.format(monthFmt).toUpperCase();
		        String endMonth = "M" + String.format("%02d", end.getMonthValue()) + "." + end.format(monthFmt).toUpperCase();

		        // Example: date as M01.01...
		        String startDay = "M" + String.format("%02d", start.getMonthValue()) + "." + String.format("%02d", start.getDayOfMonth());
		        String endDay = "M" + String.format("%02d", end.getMonthValue()) + "." + String.format("%02d", end.getDayOfMonth());

		        // Add quarters / half-year as needed
		        String quarter = "Q" + ((start.getMonthValue()-1) / 3 + 1);
		        String halfYear = (start.getMonthValue() <= 6) ? "H1" : "H2";

//		        calendar.setStartMonth(startMonth);
//		        calendar.setEndMonth(endMonth);
//		        calendar.setStartDay(startDay);
//		        calendar.setEndDay(endDay);
//		        calendar.setQuarter(quarter);
//		        calendar.setHalfYear(halfYear);

		        return taxRepo.save(calendar);
		    }


	    }



