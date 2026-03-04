//package com.service;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import org.json.JSONArray;
//import org.json.JSONObject;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.RestTemplate;
//
//@Service
//public class PincodeService {
//
//   // private final RestTemplate restTemplate = new RestTemplate();
//
//    public Map<String, String> getLocationByPincode(String pincode) {
//
//        String url = "https://api.postalpincode.in/pincode/" + pincode;
//        RestTemplate rest = new RestTemplate();
//        String response = rest.getForObject(url, String.class);
//        
//        JSONArray arr= new JSONArray(response);
//        JSONObject obj = arr.getJSONObject(0);
//      
//
//        Map<String, String> map = new HashMap<>();
//        if (!obj.getString("Status").equalsIgnoreCase("Success")) {
//        	map.put("error", "Invalid Pincode");
//            return map;
//        }
//        
//        JSONArray postOfficeArr = obj.optJSONArray("PostOffice");
//        
//        if(postOfficeArr == null || postOfficeArr.isEmpty()) {
//        	map.put("error", "No Post Office data found");
//        	return map;
//        }
//
//        
//        JSONObject po = postOfficeArr.getJSONObject(0);
//        
//        map.put("district", po.optString("District", " "));
//        map.put("city", po.optString("City", " "));
//        map.put("state", po.optString("State", " "));
//        return map;
//        
//        
//    }
//}



