//package com.controller;
//
//import java.util.Map;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.service.PincodeLookupService;
//
//@RestController
//	@RequestMapping("/api/location")
//	public class LocationController {
//
////	    @Autowired
////	    private PincodeLookupService lookupService;
//
//	    @GetMapping("/pincode")
//	    public ResponseEntity<Map<String, String>> getLocation(
//	        @RequestParam(defaultValue = "in") String country,
//	        @RequestParam String pincode
//	    ) {
//	        Map<String, String> result = lookupService.getLocationByPincode(country.toLowerCase(), pincode);
//	        if (result.isEmpty()) {
//	            return ResponseEntity.badRequest().body(Map.of("error", "Invalid pincode"));
//	        }
//	        return ResponseEntity.ok(result);
//	    }
//	}
//
//

