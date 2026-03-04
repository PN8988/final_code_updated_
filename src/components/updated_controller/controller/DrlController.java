package com.investment.trinity.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/drl")
public class DrlController {

    @PostMapping
    public Map<String, Object> getDrlList(@RequestBody Map<String, String> body) {
        String year = body.get("year");

        Map<String, Object> response = new HashMap<>();
        response.put("financialYear", year);

        Map<String, List<Map<String, String>>> drlData = new HashMap<>();

        drlData.put("Bank Statements", List.of(
            Map.of("id", "1", "document", "Bank Statement (12 months)", "formats", "PDF / Excel", "status", "not_uploaded"),
            Map.of("id", "2", "document", "Passbook Copy", "formats", "PDF / JPG", "status", "uploaded")
        ));

        drlData.put("Demat Statements", List.of(
            Map.of("id", "1", "document", "Demat Statement", "formats", "PDF", "status", "confirmed")
        ));

        drlData.put("Yearly", List.of(
            Map.of("id", "1", "document", "Consolidated Statement", "formats", "PDF", "status", "not_uploaded")
        ));

        response.put("drlData", drlData);

        return response;
    }
}
