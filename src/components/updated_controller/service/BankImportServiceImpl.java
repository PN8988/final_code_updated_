package com.investment.trinity.service;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Date;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.investment.trinity.dao.BankImportRepository;
import com.investment.trinity.model.BankImport;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class BankImportServiceImpl implements BankImportService {

    @Autowired
    private BankImportRepository bankImportRepo;

    @Override
    public void generateExcel(HttpServletResponse response) throws IOException {
        List<BankImport> bankImport = bankImportRepo.findAll();
        HSSFWorkbook workbook = new HSSFWorkbook();
        HSSFSheet sheet = workbook.createSheet("Bank_info");
        HSSFRow row = sheet.createRow(0);

        row.createCell(0).setCellValue("importId");
        row.createCell(1).setCellValue("taxMonth");
        row.createCell(2).setCellValue("postingDate");
        row.createCell(3).setCellValue("checkNo");
        row.createCell(4).setCellValue("narration");
        row.createCell(5).setCellValue("deposit");
        row.createCell(6).setCellValue("payment");
        row.createCell(7).setCellValue("balance");

        int dataRowIndex = 1;
        for (BankImport bankimport : bankImport) {
            HSSFRow dataRow = sheet.createRow(dataRowIndex++);
            dataRow.createCell(0).setCellValue(bankimport.getImportId());
            dataRow.createCell(1).setCellValue(bankimport.getTaxMonth());
            dataRow.createCell(2).setCellValue(
                bankimport.getPostingDate() != null ? bankimport.getPostingDate().toString() : ""
            );
            dataRow.createCell(3).setCellValue(bankimport.getCheckNo());
            //dataRow.createCell(4).setCellValue(bankimport.getNarration());
            dataRow.createCell(5).setCellValue(bankimport.getDeposit());
            dataRow.createCell(6).setCellValue(bankimport.getPayment());
            dataRow.createCell(7).setCellValue(bankimport.getBalance());
        }

        ServletOutputStream ops = response.getOutputStream();
        workbook.write(ops);
        workbook.close();
        ops.close();
    }

    @Override
    public void importBankData(MultipartFile file) throws IOException {
        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Skip header row

                BankImport bank = new BankImport();

                if (row.getCell(0) != null)
                    bank.setImportId((long) row.getCell(0).getNumericCellValue());
                if (row.getCell(1) != null)
                    bank.setTaxMonth(row.getCell(1).getStringCellValue());

                if (row.getCell(2) != null) {
                    try {
                        // ✅ Convert Excel date to java.sql.Date
                        java.util.Date utilDate = row.getCell(2).getDateCellValue();
                        bank.setPostingDate(new Date(utilDate.getTime()));
                    } catch (Exception e) {
                        bank.setPostingDate(null);
                    }
                }

                if (row.getCell(3) != null)
                    bank.setCheckNo(row.getCell(3).getStringCellValue());
//                if (row.getCell(4) != null)
//                    bank.setNarration(row.getCell(4).getStringCellValue());
                if (row.getCell(5) != null)
                    bank.setDeposit(row.getCell(5).getNumericCellValue());
                if (row.getCell(6) != null)
                    bank.setPayment(row.getCell(6).getNumericCellValue());
                if (row.getCell(7) != null)
                    bank.setBalance(row.getCell(7).getNumericCellValue());

                bankImportRepo.save(bank);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new IOException("Error reading Excel file: " + e.getMessage());
        }
    }
    
    
    
    
//    @Override
//    public void importBankData(MultipartFile file) throws IOException {
//        try (InputStream inputStream = file.getInputStream();
//             Workbook workbook = new XSSFWorkbook(inputStream)) {
//
//            Sheet sheet = workbook.getSheetAt(0);
//            DataFormatter formatter = new DataFormatter();
//
//            for (Row row : sheet) {
//                if (row.getRowNum() == 0) continue; // Skip header row
//
//                // Skip empty rows
//                if (row == null || row.getCell(0) == null) continue;
//
//                BankImport bank = new BankImport();
//
//                // ✅ Read all cells as formatted strings (no type errors)
//                String importIdStr = formatter.formatCellValue(row.getCell(0));
//                String taxMonth = formatter.formatCellValue(row.getCell(1));
//                String postingDateStr = formatter.formatCellValue(row.getCell(2));
//                String checkNo = formatter.formatCellValue(row.getCell(3));
//                String narration = formatter.formatCellValue(row.getCell(4));
//                String depositStr = formatter.formatCellValue(row.getCell(5));
//                String paymentStr = formatter.formatCellValue(row.getCell(6));
//                String balanceStr = formatter.formatCellValue(row.getCell(7));
//
//                // ✅ Safely parse numbers
//                try {
//                    if (!importIdStr.isEmpty()) {
//                        bank.setImportId(Long.parseLong(importIdStr.replaceAll("[^0-9]", "")));
//                    }
//                } catch (Exception e) {
//                    bank.setImportId(null);
//                }
//
//                bank.setTaxMonth(taxMonth);
//
//                // ✅ Parse date
//                try {
//                    if (!postingDateStr.isEmpty()) {
//                        java.util.Date parsed = DateUtil.parseYYYYMMDDDate(postingDateStr);
//                        bank.setPostingDate(new java.sql.Date(parsed.getTime()));
//                    }
//                } catch (Exception e) {
//                    bank.setPostingDate(null);
//                }
//
//                bank.setCheckNo(checkNo);
//               // bank.setNarration(narration);
//
//                // ✅ Convert numeric strings safely
//                bank.setDeposit(parseDoubleSafe(depositStr));
//                bank.setPayment(parseDoubleSafe(paymentStr));
//                bank.setBalance(parseDoubleSafe(balanceStr));
//
//                bankImportRepo.save(bank);
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            throw new IOException("Error reading Excel file: " + e.getMessage());
//        }
//    }
//
//    // Helper method
//    private double parseDoubleSafe(String value) {
//        try {
//            return value == null || value.isEmpty() ? 0.0 : Double.parseDouble(value.replaceAll(",", ""));
//        } catch (Exception e) {
//            return 0.0;
//        }
//    }

}
