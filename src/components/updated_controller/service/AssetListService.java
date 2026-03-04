package com.investment.trinity.service;




import java.util.List;
import java.util.Optional;

import org.springframework.web.bind.annotation.PathVariable;

import com.investment.trinity.model.AssetList;

public interface AssetListService {
	
	
	
	AssetList addAssetList(AssetList newAsset);
	List<AssetList> getAllAssetList();
	AssetList getAllAssetList(String assetid);
//	AssetList updateAssetList(String assetID);
	AssetList deleteAssetById(String assetId);
//	Optional<AssetList> findByAssetIdAndClient_PanId(String assetId, String panId);
//
//    boolean existsByAssetIdAndPanId(String assetId, String panId);
//   List<AssetList> findByAssetId(String assetId);
	
	List<AssetList> getAssetsByPanId(@PathVariable String panId);

	 
}
