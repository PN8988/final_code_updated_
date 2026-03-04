package com.investment.trinity.service;



	import com.investment.trinity.dao.StatementRepository;
import com.investment.trinity.model.StatementEntry;

import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.stereotype.Service;

	import java.util.List;

	@Service
	public class StatementService {

	    @Autowired
	    private StatementRepository Statementrepository;

	    public List<StatementEntry> saveAll(List<StatementEntry> entries) {
	        return Statementrepository.saveAll(entries);
	    }

	    public StatementEntry saveOne(StatementEntry entry) {
	        return Statementrepository.save(entry);
	    }

	    public List<StatementEntry> getAll() {
	        return Statementrepository.findAll();
	    }
	}


