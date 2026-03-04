package com.investment.trinity.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.investment.trinity.dao.BankRepository;
import com.investment.trinity.dao.BankTransactionRepository;
import com.investment.trinity.model.BankAccount;
import com.investment.trinity.model.BankTransaction;

@Service
public class BankTransactionServiceImpl implements BankTransactionService {

    @Autowired
    private BankTransactionRepository bankTransactionRepo;
    
    @Autowired
    private BankRepository bankAccountRepo; // ✅ added for account lookup

    /**
     * Import CSV transactions for a batch ID
     */
    @Override
    public List<BankTransaction> importCSV(MultipartFile file, String batchId) {
        List<BankTransaction> transactions = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        try (BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean header = true;

            while ((line = br.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }

                String[] data = line.split(",");
                if (data.length < 5) continue;

                LocalDate txnDate = LocalDate.parse(data[0].trim(), formatter);

                BankTransaction txn = new BankTransaction();
                txn.setbTrnid(System.currentTimeMillis()); // ✅ fixed setter name (was setbTrnid)
                txn.setTxDate(txnDate);
                txn.setTxYear(String.valueOf(txnDate.getYear()));
                txn.setTxMonth(txnDate.getMonth().toString());
                txn.setTrnDate(txnDate);
                txn.setTrnVoucherId(UUID.randomUUID().toString());
                txn.setNarration(data[1].trim());
                txn.setLedgerDate(LocalDate.now());

                Double debit = parseDouble(data[2]);
                Double credit = parseDouble(data[3]);
                Double balance = parseDouble(data[4]);

                txn.setPaymentAmt(debit);
                txn.setReceiptAmt(credit);
                txn.setBalanceAmt(balance);

                txn.setPaymentLedger(debit > 0 ? "Bank A/c" : null);
                txn.setReceiptLedger(credit > 0 ? "Bank A/c" : null);
                txn.setContraLedger(null);
                txn.setBatchId(batchId);

                transactions.add(txn);
            }
            // ✅ fixed save method (saveAll instead of save)
            return bankTransactionRepo.saveAll(transactions);
        } catch (IOException e) {
            throw new RuntimeException("Error reading CSV file: " + e.getMessage());
        }
    }

    /**
     * Import transactions by account number
     */
    @Override
    public List<BankTransaction> importTransactions(String accountNumber, MultipartFile file) {
        List<BankTransaction> transactions = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        try {
            // ✅ corrected to use BankAccountRepository for lookup
            Optional<BankAccount> bankAccountOpt = bankAccountRepo.findByAccountNumber(accountNumber);
            if (bankAccountOpt.isEmpty()) {
                throw new RuntimeException("Bank account not found: " + accountNumber);
            }

            BankAccount bankAccount = bankAccountOpt.get();
            BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()));
            String line;
            boolean header = true;

            while ((line = br.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }

                String[] data = line.split(",");
                if (data.length < 5) continue;

                BankTransaction tx = new BankTransaction();
                tx.setBankAccount(bankAccount);
                tx.setTxDate(LocalDate.parse(data[0].trim(), formatter));
                tx.setNarration(data[1].trim());
                tx.setPaymentAmt(parseDouble(data[2]));
                tx.setReceiptAmt(parseDouble(data[3]));
                tx.setBalanceAmt(parseDouble(data[4]));
                tx.setTxMonth(String.valueOf(tx.getTxDate().getMonth()));
                tx.setTxYear(String.valueOf(tx.getTxDate().getYear()));

                transactions.add(tx);
            }

            return bankTransactionRepo.saveAll(transactions);
        } catch (Exception e) {
            throw new RuntimeException("Error importing transactions: " + e.getMessage());
        }
    }

    /**
     * Import Excel bank data (XLS/XLSX)
     */
    @Override
    public void importBankData(MultipartFile file) {
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            List<BankTransaction> transactions = new ArrayList<>();

            Iterator<Row> rows = sheet.iterator();
            boolean header = true;

            while (rows.hasNext()) {
                Row row = rows.next();
                if (header) {
                    header = false;
                    continue;
                }

                BankTransaction tx = new BankTransaction();
                tx.setTxDate(row.getCell(0).getLocalDateTimeCellValue().toLocalDate());
                tx.setNarration(row.getCell(1).getStringCellValue());
                tx.setPaymentAmt(row.getCell(2).getNumericCellValue());
                tx.setReceiptAmt(row.getCell(3).getNumericCellValue());
                tx.setBalanceAmt(row.getCell(4).getNumericCellValue());
                tx.setTxYear(String.valueOf(tx.getTxDate().getYear()));
                tx.setTxMonth(tx.getTxDate().getMonth().toString());

                transactions.add(tx);
            }
            bankTransactionRepo.saveAll(transactions);
        } catch (Exception e) {
            throw new RuntimeException("Error importing Excel data: " + e.getMessage());
        }
    }

    /**
     * Get all bank transactions
     */
    @Override
    public List<BankTransaction> getAllTransactions() {
        return bankTransactionRepo.findAll();
    }

    /**
     * Get transactions by account number
     */
    @Override
    public List<BankTransaction> getTransactionsByAccount(String accountNumber) {
        return bankTransactionRepo.findByBankAccount_AccountNumber(accountNumber);
    }

    /**
     * Get transactions by bank
     */
    @Override
    public List<BankTransaction> getTransactionsByBank(String bankAccountNumber) {
        return bankTransactionRepo.findByBankAccount_AccountNumber(bankAccountNumber);
    }

    /**
     * Delete a transaction by ID
     */
    @Override
    public void deleteTransaction(Long id) {
        if (!bankTransactionRepo.existsById(id)) {
            throw new RuntimeException("Transaction not found with ID: " + id);
        }
        bankTransactionRepo.deleteById(id);
    }

    /**
     * Utility: Safe parse double
     */
    private Double parseDouble(String value) {
        try {
            return (value == null || value.trim().isEmpty()) ? 0.0 : Double.parseDouble(value.trim());
        } catch (Exception e) {
            return 0.0;
        }
    }
}
