package com.investment.trinity.controller;
//
//import com.dao.AgreementDetailsRepository;
//import com.model.AgreementDetails;
//import com.service.AgreementDetailsService;
//
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/agreements")
//public class AgreementController {
//
//    private final AgreementDetailsService agreementService;
//    private final AgreementDetailsRepository agreementRepo;
//
//    public AgreementController(
//            AgreementDetailsService agreementService,
//            AgreementDetailsRepository agreementRepo) {
//        this.agreementService = agreementService;
//        this.agreementRepo = agreementRepo;
//    }
//
//    @PostMapping("/add")
//    public ResponseEntity<AgreementDetails> add(@RequestBody AgreementDetails agreement) {
//        return ResponseEntity.ok(agreementService.addAquisitionDetails(agreement));
//    }
//
//    @GetMapping
//    public ResponseEntity<List<AgreementDetails>> getAll() {
//        return ResponseEntity.ok(agreementService.getAllAgreementDetails());
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<AgreementDetails> getById(@PathVariable Long id) {
//        return ResponseEntity.ok(agreementService.getAgreementDetailsById(id));
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<String> delete(@PathVariable Long id) {
//        agreementService.deleteAgreementDetailsById(id);
//        return ResponseEntity.ok("Deleted successfully");
//    }
//}


