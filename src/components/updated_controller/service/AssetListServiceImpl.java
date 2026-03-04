package com.investment.trinity.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.investment.trinity.dao.AssetListRepository;
import com.investment.trinity.model.AssetList;

@Service
public class AssetListServiceImpl implements AssetListService{
	
@Autowired
AssetListRepository assetListRepo;

@Override
public AssetList addAssetList(AssetList assets) {
	// TODO Auto-generated method stub
	return assetListRepo.save(assets);
}


@Override
public AssetList getAllAssetList(String assetid) {
	// TODO Auto-generated method stub
	
	return assetListRepo.findById(assetid).orElseThrow(()-> new RuntimeException("Assetlist not fount with given id:" +assetid));
}

@Override
public AssetList deleteAssetById(String assetId) {
	// TODO Auto-generated method stub
	if(!assetListRepo.existsById(assetId)) {
		throw new RuntimeException("Assets not found for following ID:" +assetId);
	}
	assetListRepo.deleteById(assetId);
	System.out.println("assets deleted successfully");
	return null;
}

@Override
public List<AssetList> getAllAssetList() {
	// TODO Auto-generated method stub
	return assetListRepo.findAll();
}


@Override
public List<AssetList> getAssetsByPanId(String panId) {
	// TODO Auto-generated method stub
	return assetListRepo.findAll();
}







}
