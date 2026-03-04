package com.investment.trinity.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.dto.LoginRequest;
import com.dto.LoginResponse;
import com.dto.User.UserRequestDTO;
import com.dto.User.UserResponseDTO;
import com.exception.InvalidLoginCredentialsException;
import com.exception.ResourceNotFoundException;
import com.investment.trinity.dao.UserRepository;
import com.investment.trinity.model.UserEntity;
import com.mapper.User.UserMapper;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

   
    
    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    /*
     --------------------------------------------------
     REGISTER USER
     --------------------------------------------------
    */
    public UserResponseDTO register(UserRequestDTO dto) {

        // check duplicate email
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        UserEntity user = new UserEntity();
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setFullName(dto.getFullName());
        user.setMobileNumber(dto.getMobileNumber());
        user.setGender(dto.getGender());
        user.setRole(dto.getRole());
        user.setActive(true);

        return UserMapper.toDTO(userRepository.save(user));
    }

    /*
     --------------------------------------------------
     ROLE BASED LOGIN
     email + password + role must match
     --------------------------------------------------
    */
    public LoginResponse login(LoginRequest request) {

        /*
         --------------------------------------------------
         SPRING SECURITY AUTHENTICATION (creates session)
         --------------------------------------------------
        */
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // ⭐ store authentication in session
        SecurityContextHolder.getContext().setAuthentication(authentication);

        /*
         --------------------------------------------------
         LOAD USER FROM DB (your business logic)
         --------------------------------------------------
        */
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with this email"));

        // check active
        if (!user.isActive()) {
            throw new RuntimeException("User account is inactive");
        }

        // OPTIONAL → role validation (enable if needed)
        /*
        if (!user.getRole().equals(request.getRole())) {
            throw new InvalidLoginCredentialsException("Invalid role for this user");
        }
        */

        /*
         --------------------------------------------------
         BUSINESS FLAGS
         --------------------------------------------------
        */
        boolean kycCompleted = user.getKycForms() != null
                && !user.getKycForms().isEmpty();

        boolean clientCreated = user.getClients() != null
                && !user.getClients().isEmpty();

        /*
         --------------------------------------------------
         PROFILE BASED ON ROLE
         --------------------------------------------------
        */
        Object profile = null;

        switch (user.getRole()) {
            case ADMIN:
                profile = user.getAdminProfile();
                break;
            case EMPLOYEE:
                profile = user.getEmployeeProfile();
                break;
            case CLIENT:
                profile = user.getProfiles();
                break;
        }

        /*
         --------------------------------------------------
         RETURN RESPONSE
         --------------------------------------------------
        */
        UserResponseDTO userDTO = UserMapper.toDTO(user);

        return new LoginResponse(
                userDTO,
                profile,
                kycCompleted,
                clientCreated
        );
    }
  
}
