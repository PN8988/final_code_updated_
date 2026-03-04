package com.investment.trinity.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.investment.trinity.dao.EmployeeProfileRepository;
import com.investment.trinity.dao.UserRepository;
import com.investment.trinity.model.EmployeeProfile;
import com.investment.trinity.model.UserEntity;

@Service
public class EmployeeProfileService {

    @Autowired
    private EmployeeProfileRepository employeeProfileRepo;

    @Autowired
    private UserRepository userRepo;

    // ✅ Create EmployeeProfile
    public EmployeeProfile createProfile(UserEntity user) {
        UserEntity savedUser = userRepo.save(user);

        EmployeeProfile profile = new EmployeeProfile();
        profile.setUser(savedUser);
        profile.setEmployeeCode("EMP-" + System.currentTimeMillis());
        profile.setProfileId("EMP." + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        return employeeProfileRepo.save(profile);
    }
}
