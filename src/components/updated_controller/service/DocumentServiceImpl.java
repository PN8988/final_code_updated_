//package com.service;
//
//import java.io.File;
//import java.io.IOException;
//import java.time.LocalDate;
//import java.time.Month;
//import java.util.ArrayList;
//import java.util.List;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//
//import com.dao.DocumentRepository;
//import com.model.Document;
//import com.model.MonthlyStatus;
//
//@Service
//public class DocumentServiceImpl {
//	
	

//	    @Autowired
//	    private DocumentRepository documentRepository;

//	    public List<MonthlyStatus> getMonthlyStatus(Long userId) {
//	        List<MonthlyStatus> statusList = new ArrayList<>();
//
//	        for (int i = 1; i <= 12; i++) {
//	            String month = String.format("M%02d", i);
//	            String monthLabel = Month.of(i).name().substring(0,3); // JAN, FEB...
//	            boolean uploaded = documentRepository.existsByUserIdAndMonth(userId, month);
//
//	            statusList.add(new MonthlyStatus(month, monthLabel, null, uploaded));
//	        }
//
//	        // Set colors: uploaded = green, first not-uploaded = yellow, rest = red
//	        boolean nextFound = false;
//	        for (MonthlyStatus m : statusList) {
//	            if (m.isUploaded()) {
//	                m.setColor("green");
//	            } else if (!nextFound) {
//	                m.setColor("yellow");
//	                nextFound = true;
//	            } else {
//	                m.setColor("red");
//	            }
//	        }
//
//	        return statusList;
//	    }

//	    public Document saveDocument(Long userId, String type, String month, MultipartFile file) throws IOException {
//	        String filePath = "uploads/" + file.getOriginalFilename();
//	        file.transferTo(new File(filePath));
//
//	        Document doc = new Document();
//	        doc.setUserId(userId);
//	        doc.setType(type);
//	        doc.setMonth(month);
//	        doc.setFilePath(filePath);
//	        doc.setUploadedAt(LocalDate.now());
//
//	        return documentRepository.save(doc);
//	    }
//	}





