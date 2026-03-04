package com.investment.trinity.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dto.User.UserRequestDTO;
import com.dto.User.UserResponseDTO;
import com.exception.ResourceNotFoundException;
import com.investment.trinity.dao.UserRepository;
import com.investment.trinity.model.UserEntity;
import com.mapper.User.UserMapper;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /*
     --------------------------------------------------
     CREATE USER
     --------------------------------------------------
    */
    public UserResponseDTO createUser(UserRequestDTO requestDTO) {

        UserEntity user = new UserEntity();

        user.setEmail(requestDTO.getEmail());
        user.setPassword(passwordEncoder.encode(requestDTO.getPassword()));
        user.setFullName(requestDTO.getFullName());
        user.setMobileNumber(requestDTO.getMobileNumber());
        user.setGender(requestDTO.getGender());
        user.setRole(requestDTO.getRole());
        user.setActive(requestDTO.isActive());

        UserEntity savedUser = userRepository.save(user);

        return UserMapper.toDTO(savedUser);
    }

    /*
     --------------------------------------------------
     GET USER BY ID
     --------------------------------------------------
    */
    public UserResponseDTO getUserById(Long userId) {

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + userId));

        return UserMapper.toDTO(user);
    }

    /*
     --------------------------------------------------
     GET ALL USERS
     --------------------------------------------------
    */
    public List<UserResponseDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(UserMapper::toDTO)
                .collect(Collectors.toList());
    }

    
    public UserEntity findByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    /*
     --------------------------------------------------
     UPDATE USER
     --------------------------------------------------
    */
    public UserResponseDTO updateUser(Long userId, UserRequestDTO requestDTO) {

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + userId));

        user.setEmail(requestDTO.getEmail());
        user.setFullName(requestDTO.getFullName());
        user.setMobileNumber(requestDTO.getMobileNumber());
        user.setGender(requestDTO.getGender());
        user.setRole(requestDTO.getRole());
        user.setActive(requestDTO.isActive());

        // update password only if provided
        if (requestDTO.getPassword() != null && !requestDTO.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(requestDTO.getPassword()));
        }

        return UserMapper.toDTO(userRepository.save(user));
    }

    /*
     --------------------------------------------------
     DELETE USER
     --------------------------------------------------
    */
    public void deleteUser(Long userId) {

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + userId));

        userRepository.delete(user);
    }
}
