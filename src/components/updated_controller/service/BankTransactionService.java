package com.investment.trinity.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.investment.trinity.model.BankTransaction;

public interface BankTransactionService {

	List<BankTransaction> importCSV(MultipartFile file, String batchId);

	void importBankData(MultipartFile file);
	List<BankTransaction> importTransactions(String accountNumber, MultipartFile file);
	    List<BankTransaction> getTransactionsByBank(String bankAccountNumber);
	    
	    List<BankTransaction> getTransactionsByAccount(String accountNumber);
	    List<BankTransaction> getAllTransactions();
	    void deleteTransaction(Long id);

	//void importBankData(MultipartFile file);

}
