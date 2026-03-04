package com.investment.trinity.service;

import com.investment.trinity.model.Employee;

public interface EmployeeService {
	
	//Employee addEmployee(Employee employee);
	String getNextEmployeeId();
	Employee saveEmployee(Employee employee);
	Employee addEmployee(Employee employee);
	boolean validateLogin(String username, String rawPassword) ;

}
