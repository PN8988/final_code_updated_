package com.investment.trinity.controller;

import com.investment.trinity.dao.AssetListRepository;
import com.investment.trinity.model.AssetList;
import com.investment.trinity.service.AssetListService;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetListService assetService;
    private final AssetListRepository assetRepo;

    public AssetController(
            AssetListService assetService,
            AssetListRepository assetRepo) {
        this.assetService = assetService;
        this.assetRepo = assetRepo;
    }

    @PostMapping
    public ResponseEntity<?> addAsset(@RequestBody AssetList asset) {

        Optional<AssetList> existing =
                assetRepo.findByPanIdAndAssetId(asset.getPanId(), asset.getAssetId());

        if (existing.isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Duplicate Asset");

        return ResponseEntity.ok(assetRepo.save(asset));
    }

    @GetMapping
    public ResponseEntity<List<AssetList>> getAll() {
        return ResponseEntity.ok(assetService.getAllAssetList());
    }

    @GetMapping("/pan/{panId}")
    public List<AssetList> getAssetsByPan(@PathVariable String panId) {
        return assetRepo.getAssetsByPanId(panId);
    }
}
