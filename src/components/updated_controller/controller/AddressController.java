//package com.controller;
//
//import org.springframework.web.bind.annotation.*;
//import org.springframework.http.ResponseEntity;
//import org.springframework.http.HttpStatus;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import com.dto.AddressRequest;
//import com.dto.AddressResponseDTO;
//import com.service.AddressService;
//
//import java.util.List;
//
//@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
//@RestController
//@RequestMapping("/api/address")
//public class AddressController {
//
//    @Autowired
//    private AddressService addressService;
//
//    // ================= SAVE ADDRESS =================
//    @PostMapping("/save")
//    public ResponseEntity<AddressResponseDTO> saveAddress(
//            @RequestBody AddressRequest dto) {
//
//        AddressResponseDTO saved = addressService.saveByUser(dto);
//        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
//    }
//
//    // ================= GET ADDRESS BY USER ID =================
//    @GetMapping("/{userId}")
//    public ResponseEntity<?> getAddressByUserId(@PathVariable Long userId) {
//
//        try {
//            // ✅ Service already returns DTO list
//            List<AddressResponseDTO> addresses =
//                    addressService.getAddressesByUser(userId);
//
//            if (addresses.isEmpty()) {
//                return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                        .body("No address found for userId: " + userId);
//            }
//
//            return ResponseEntity.ok(addresses);
//
//        } catch (Exception ex) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(ex.getMessage());
//        }
//    }
//
//    // ================= UPDATE ADDRESS =================
//    @PutMapping("/update/{userId}")
//    public ResponseEntity<?> updateAddress(
//            @PathVariable Long userId,
//            @RequestBody AddressRequest dto) {
//
//        try {
//            AddressResponseDTO updated =
//                    addressService.updateAddress(userId, dto);
//
//            return ResponseEntity.ok(updated);
//
//        } catch (RuntimeException ex) {
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                    .body(ex.getMessage());
//        }
//    }
//
//    // ================= GET ADDRESS BY CLIENT PAN =================
//    @GetMapping("/pan/{panId}")
//    public ResponseEntity<?> getAddressByPanId(@PathVariable String panId) {
//
//        try {
//            AddressResponseDTO address =
//                    addressService.getAddressByPan(panId);
//
//            return ResponseEntity.ok(address);
//
//        } catch (RuntimeException ex) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                    .body(ex.getMessage());
//        }
//    }
//}



package com.investment.trinity.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;

import com.dto.AddressRequest;
import com.dto.AddressResponseDTO;
import com.investment.trinity.service.AddressService;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    // ================= SAVE ADDRESS =================
    @PostMapping("/save")
    public ResponseEntity<?> saveAddress(@RequestBody AddressRequest dto) {

        try {
            // ✅ prevent null payload crash
            if (dto == null) {
                return ResponseEntity.badRequest().body("Address payload cannot be null");
            }

            AddressResponseDTO saved = addressService.saveByUser(dto);

            if (saved == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Address could not be saved");
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(saved);

        } catch (Exception ex) {
            ex.printStackTrace(); // helps debugging
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving address: " + ex.getMessage());
        }
    }

    // ================= GET ADDRESS BY USER ID =================
    @GetMapping("/{userId}")
    public ResponseEntity<?> getAddressByUserId(@PathVariable Long userId) {

        try {
            if (userId == null) {
                return ResponseEntity.badRequest().body("UserId cannot be null");
            }

            List<AddressResponseDTO> addresses =
                    addressService.getAddressesByUser(userId);

            if (addresses == null || addresses.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No address found for userId: " + userId);
            }

            return ResponseEntity.ok(addresses);

        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching address: " + ex.getMessage());
        }
    }

    // ================= UPDATE ADDRESS =================
    @PutMapping("/update/{userId}")
    public ResponseEntity<?> updateAddress(
            @PathVariable Long userId,
            @RequestBody AddressRequest dto) {

        try {
            if (userId == null || dto == null) {
                return ResponseEntity.badRequest().body("Invalid request data");
            }

            AddressResponseDTO updated =
                    addressService.updateAddress(userId, dto);

            return ResponseEntity.ok(updated);

        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ex.getMessage());

        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating address: " + ex.getMessage());
        }
    }

    // ================= GET ADDRESS BY CLIENT PAN =================
    @GetMapping("/pan/{panId}")
    public ResponseEntity<?> getAddressByPanId(@PathVariable String panId) {

        try {
            if (panId == null || panId.isBlank()) {
                return ResponseEntity.badRequest().body("PAN cannot be empty");
            }

            AddressResponseDTO address =
                    addressService.getAddressByPan(panId);

            if (address == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No address found for PAN: " + panId);
            }

            return ResponseEntity.ok(address);

        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ex.getMessage());

        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching address: " + ex.getMessage());
        }
    }
}