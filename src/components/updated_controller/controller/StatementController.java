package com.investment.trinity.controller;

import com.investment.trinity.model.StatementEntry;
import com.investment.trinity.service.StatementService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000") // ✅ React Frontend
@RestController
@RequestMapping("/api/statements")
public class StatementController {

    @Autowired
    private StatementService service;

    // ✅ Save all statement entries (manual + imported)
    @PostMapping("/save")
    public List<StatementEntry> saveEntries(@RequestBody List<StatementEntry> entries) {
        return service.saveAll(entries);
    }

    // ✅ Save single entry (manual form)
    @PostMapping("/saveOne")
    public StatementEntry saveEntry(@RequestBody StatementEntry entry) {
        return service.saveOne(entry);
    }

    // ✅ Get all saved statement entries
    @GetMapping("/all")
    public List<StatementEntry> getAllEntries() {
        return service.getAll();
    }

    // ✅ Simulated "Post to Ledger" action
    @PostMapping("/postToLedger")
    public String postToLedger(@RequestBody List<StatementEntry> entries) {
        // TODO: Add your business logic to post to client_suspense_ledger table
        return "Successfully posted " + entries.size() + " entries to Client Suspense Ledger!";
    }
}
