package com.investment.trinity.service;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;

public interface BankImportService {
	void generateExcel(HttpServletResponse response) throws IOException;
	void importBankData(MultipartFile file) throws IOException;
}
