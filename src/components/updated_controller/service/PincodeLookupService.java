//package com.service;
//
//import java.util.Collections;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.RestTemplate;
//
//@Service
//public class PincodeLookupService {
//
//    private final RestTemplate restTemplate = new RestTemplate();
//
//    public Map<String, String> getLocationByPincode(String countryCode, String pincode) {
//        String url = "https://api.zippopotam.us/" + countryCode + "/" + pincode;
//
//        try {
//            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
//            if (response.getStatusCode().is2xxSuccessful()) {
//                Map<String, Object> body = response.getBody();
//                List<Map<String, String>> places = (List<Map<String, String>>) body.get("places");
//
//                if (places != null && !places.isEmpty()) {
//                    Map<String, String> place = places.get(0);
//                    Map<String, String> result = new HashMap<>();
//                    result.put("city", place.get("place name"));
//                    result.put("state", place.get("state"));
//                    result.put("country", (String) body.get("country"));
//                    return result;
//                }
//            }
//        } catch (Exception e) {
//            System.out.println("Invalid/Unsupported pincode or API error: " + e.getMessage());
//        }
//
//        return Collections.emptyMap();
//    }
//}
//
//
//


