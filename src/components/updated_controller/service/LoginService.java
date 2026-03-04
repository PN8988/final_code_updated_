package com.investment.trinity.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.dto.LoginRequest;
import com.dto.LoginResponse;
import com.exception.InvalidLoginCredentialsException;
import com.investment.trinity.dao.ClientRepository;
import com.investment.trinity.dao.UserRepository;
import com.investment.trinity.model.Client;
import com.investment.trinity.model.ClientProfile;
import com.investment.trinity.model.UserEntity;
import com.mapper.User.UserMapper;
import com.enumdata.UserRole;

@Service
public class LoginService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ClientRepository clientRepository;

//    public LoginResponse validateLogin(LoginRequest req) {
//
//        // 1️⃣ Validate user
//        UserEntity user = userRepository.findByEmail(req.getEmail())
//                .orElseThrow(() ->
//                        new InvalidLoginCredentialsException("Invalid Email or Password!")
//                );
//
//        System.out.println("Email from request: " + req.getEmail());
//        System.out.println("Password from request: " + req.getPassword());
//
//        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
//            throw new InvalidLoginCredentialsException("Invalid Email or Password!");
//        }
//
//        if (!user.isActive()) {
//            throw new InvalidLoginCredentialsException("Account is deactivated!");
//        }
//
//        // 2️⃣ Load profile based on role
//        Object profile = null;
//
//        switch (user.getRole()) {
//            case CLIENT:
//                profile = user.getProfiles(); // List<ClientProfile>
//                break;
//
//            case ADMIN:
//                profile = user.getAdminProfile();
//                break;
//
//            case EMPLOYEE:
//                profile = user.getEmployeeProfile();
//                break;
//
//            default:
//                profile = null;
//        }
//
//        // 3️⃣ Flags
//        boolean kycCompleted = false;
//        boolean clientCreated = false;
//
//        // 4️⃣ CLIENT-specific checks
//        if (user.getRole() == UserRole.CLIENT) {
//
//            // ✅ FIX: handle List<ClientProfile>
//            List<ClientProfile> profiles = user.getProfiles();
//
//            ClientProfile clientProfile = null;
//
//            if (profiles != null && !profiles.isEmpty()) {
//                clientProfile = profiles.get(0); // take first profile
//            }
//
//            // ✅ KYC COMPLETION CHECK
//            if (clientProfile != null &&
//                clientProfile.getClient() != null &&
//                clientProfile.getClient().getPanId() != null &&
//                !clientProfile.getClient().getPanId().isBlank()) {
//
//                kycCompleted = true;
//            }
//
//            // ✅ CLIENT CREATION CHECK
//            Client client = clientRepository.findByUser(user).orElse(null);
//            clientCreated = (client != null);
//        }
//
//        // 5️⃣ Response
//        return new LoginResponse(
//                UserMapper.toDTO(user),   // ✅ FIX
//                profile,
//                kycCompleted,
//                clientCreated
//        );
//
//    }
}
