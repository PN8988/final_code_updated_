package com.investment.trinity.service;

import java.util.List;

import com.investment.trinity.model.TaxCalendar;

public interface TaxCalendarService {
	
	TaxCalendar addTaxCalendar(TaxCalendar taxCalendar);
	List<TaxCalendar> getAllCalendars();
	TaxCalendar updateTaxCalendar(Long tax_Id, TaxCalendar updatedTax);
	void  deleteTaxCalendar(Long id);
	boolean existsById(Long id);
	TaxCalendar formatAndSave(TaxCalendar calendar);
//	List<TaxCalendar> listByFY(String fy);
//	void deleteById(Long id);

//	List<TaxCalendar> getAll();
//	TaxCalendar getById(Long id);
//	TaxCalendar save(TaxCalendar taxCalendar);
//	void delete(Long id);
//	boolean existsByFY(String financialYear);
}
