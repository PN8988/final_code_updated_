//package com.controller;
//
//import java.util.List;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import com.dto.DematRequestDTO;
//import com.dto.DematResponseDTO;
//import com.service.DematService;
//
//@RestController
//@RequestMapping("/api/demat")
//@CrossOrigin(origins = "http://localhost:3000")
//public class DematController {
//
//    @Autowired
//    private DematService dematService;
//
//    // ✅ ADD DEMAT
//    @PostMapping("/add/{panNumber}")
//    public ResponseEntity<?> addDemat(
//            @PathVariable String panNumber,
//            @RequestBody DematRequestDTO dto) {
//
//        dto.setPanNumber(panNumber); // 💥 THIS LINE IS CRITICAL
//
//        return ResponseEntity.ok(dematService.saveDemat(dto));
//    }
//
//
//    // ✅ GET ALL DEMAT
//    @GetMapping("/all")
//    public ResponseEntity<List<DematResponseDTO>> getAllDemat() {
//
//        return ResponseEntity.ok(dematService.getAllDemat());
//    }
//
//    // ✅ GET DEMAT BY PAN
//    @GetMapping("/by-pan/{panNumber}")
//    public ResponseEntity<List<DematResponseDTO>> getDematByPan(
//            @PathVariable String panNumber) {
//
//        return ResponseEntity.ok(dematService.getDematByPan(panNumber));
//    }
//
//    // ✅ GET DEMAT BY PAN + DPID (FIXED & SAFE)
//    @GetMapping("/by-pan-dpid")
//    public ResponseEntity<DematResponseDTO> getDematByPanAndDpid(
//            @RequestParam String panNumber,
//            @RequestParam String dpid) {
//
//        return ResponseEntity.ok(
//                dematService.getDematByPanAndDpid(panNumber, dpid)
//        );
//    }
//}



package com.investment.trinity.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.investment.trinity.model.Demat;
import com.investment.trinity.service.DematService;

@RestController
@RequestMapping("/api/demat-accounts")
public class DematController {

    private final DematService dematService;

    public DematController(DematService dematService) {
        this.dematService = dematService;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<Demat> createDemat(@RequestBody Demat demat) {
        return ResponseEntity.ok(dematService.createDemat(demat));
    }

    // READ BY ID
    @GetMapping("/{dematAccountNo}")
    public ResponseEntity<Demat> getDemat(@PathVariable String dematAccountNo) {
        return ResponseEntity.ok(dematService.getDematById(dematAccountNo));
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<List<Demat>> getAllDemats() {
        return ResponseEntity.ok(dematService.getAllDemats());
    }

    // UPDATE
    @PutMapping("/{dematAccountNo}")
    public ResponseEntity<Demat> updateDemat(
            @PathVariable String dematAccountNo,
            @RequestBody Demat demat) {

        return ResponseEntity.ok(
                dematService.updateDemat(dematAccountNo, demat)
        );
    }

    // DELETE
    @DeleteMapping("/{dematAccountNo}")
    public ResponseEntity<String> deleteDemat(@PathVariable String dematAccountNo) {
        dematService.deleteDemat(dematAccountNo);
        return ResponseEntity.ok("Demat account deleted successfully");
    }
}

