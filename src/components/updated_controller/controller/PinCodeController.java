//package com.controller;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.CrossOrigin;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.client.RestTemplate;
//
//import com.service.PincodeService;
//
//@RestController
//@RequestMapping("/api/pincode")
//@CrossOrigin(origins = "http://localhost:3000")
//public class PinCodeController {
//
//    @Autowired
//    private PincodeService pincodeService;
//
//    @GetMapping("/{pincode}")
//    public ResponseEntity<String> getLocation(@PathVariable String pincode) {
//      RestTemplate restTemplate = new RestTemplate();
//      String url = "https://api.postalpincode.in/pincode/"  +pincode;
//      String response = restTemplate.getForObject(url, String.class);
//        
//        
//        return ResponseEntity.ok(response);
//              
//        
//    }
//}



