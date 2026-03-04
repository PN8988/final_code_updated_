//package com.controller;
//
//import java.io.IOException;
//import java.util.Optional;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//
//import com.dao.BankRepository;
//import com.dao.ClientProfileRepository;
//import com.model.BankAccount;
//import com.model.ClientProfile;
//import com.service.BankTransactionService;
//
//@RestController
//@RequestMapping("/api/banktransaction")
//@CrossOrigin(origins = "http://localhost:3000")
//public class BankTransactionController {
//
//    @Autowired
//    private BankTransactionService bankTransactionService;
//
//    @Autowired
//    private ClientProfileRepository clientRepo;
//
//    @Autowired
//    private BankRepository bankRepo;
//
//    // ✅ Save Bank details for a specific client PAN
////    @PostMapping("/save")
////    public ResponseEntity<?> saveBank(@RequestBody BankAccount bank, @RequestParam String pan) {
////        try {
////            Optional<ClientProfile> profileOpt = clientRepo.findByPan(pan);
////            if (profileOpt.isEmpty()) {
////                return ResponseEntity.status(HttpStatus.NOT_FOUND)
////                        .body("Client not found for PAN: " + pan);
////            }
////
////            ClientProfile profile = profileOpt.get();
////            bank.setClientProfile(profile);
////
////            BankAccount savedBank = bankRepo.save(bank);
////            return ResponseEntity.ok(savedBank);
////
////        } catch (Exception e) {
////            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
////                    .body("Error saving bank details: " + e.getMessage());
////        }
////    }
//
//    // ✅ Import Bank Transactions from Excel/CSV (optional)
//    @PostMapping("/importBanks")
//    public ResponseEntity<?> importBanks(@RequestParam("file") MultipartFile file) throws IOException {
//        try {
//            if (file.isEmpty()) {
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                        .body("Please upload a valid file");
//            }
//
//            bankTransactionService.importBankData(file);
//            return ResponseEntity.ok("Banks imported successfully");
//
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Import failed: " + e.getMessage());
//        }
//    }
//}


package com.investment.trinity.controller;


import com.investment.trinity.dao.BankTransactionRepository;


import com.investment.trinity.model.BankTransaction;


import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;


import java.util.List;


@RestController
@RequestMapping("/api/banktransactions")
@CrossOrigin(origins = "http://localhost:3000")
public class BankTransactionController {

//	@Autowired ClientRepository clientRepository;
//	
//	@Autowired BankRepository bankRepository;
	
    @Autowired
    private BankTransactionRepository bankTransactionRepository;

    @PostMapping("/bulkSave")
    public List<BankTransaction> saveAll(@RequestBody List<BankTransaction> transactions) {
        return bankTransactionRepository.saveAll(transactions);
    }

    @GetMapping("/all")
    public List<BankTransaction> getAll() {
        return bankTransactionRepository.findAll();
    }
    
//    @GetMapping("/{panId}/bank")
//    public ResponseEntity<Map<String, Object>> getClientAndBank(@PathVariable String panId) {
//        Client client = clientRepository.getClientAndBank(panId);
//        if (client == null) return ResponseEntity.notFound().build();
//
//        // pick first or active bank
//        BankAccount bank = client.getBankAccounts().isEmpty() ? null : client.getBankAccounts().get(0);
//
//        Map<String, Object> response = new HashMap<>();
//        response.put("panId", client.getPanId());
//        response.put("clientName", client.getClientName());
//        if (bank != null) {
//            response.put("bankName", bank.getAccountHolderName());
//            response.put("accountNumber", bank.getAccountNumber());
//        }
//
//        return ResponseEntity.ok(response);
//    }

}
