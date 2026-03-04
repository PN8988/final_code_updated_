package com.investment.trinity.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.enumdata.UserRole;
import com.investment.trinity.dao.AdminProfileRepository;
import com.investment.trinity.dao.UserRepository;
import com.investment.trinity.model.AdminProfile;
import com.investment.trinity.model.UserEntity;

@Service
public class AdminService {

    @Autowired
    private AdminProfileRepository adminProfileRepo;

    @Autowired
    private UserRepository userRepo;
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AdminProfile createProfile(UserEntity user) {
        UserEntity savedUser = userRepo.save(user);

        AdminProfile profile = new AdminProfile();
        profile.setUser(savedUser);
        //profile.setName(savedUser.getFullName());
        profile.setAccessLevel("FULL");
       // profile.setProfileId("ADM." + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        return adminProfileRepo.save(profile);
    }
    
 

  // Manage Employees (Only Admins create Employees)
  public UserEntity createEmployee(UserEntity employee) {
      employee.setRole(UserRole.EMPLOYEE);
      employee.setPassword(passwordEncoder.encode(employee.getPassword()));
      return userRepository.save(employee);
  }

  // View all staff (Admins and Employees)
  public List<UserEntity> getAllStaff() {
      return userRepository.findAll().stream()
          .filter(user -> user.getRole() != UserRole.CLIENT)
          .collect(Collectors.toList());
      
  }

  // Toggle User Status (Deactivate/Activate)
  public void toggleUserStatus(Long userId, boolean status) {
      UserEntity user = userRepository.findById(userId)
          .orElseThrow(() -> new RuntimeException("User not found"));
      user.setActive(status);
      userRepository.save(user);
  }
}



//package com.service;
//
//import com.dao.UserRepository;
//import com.model.UserEntity;
//import com.enumdata.UserRole;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//public class AdminService {
//
//    
//}
