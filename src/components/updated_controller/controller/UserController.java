package com.investment.trinity.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.dto.User.UserRequestDTO;
import com.dto.User.UserResponseDTO;
import com.investment.trinity.model.UserEntity;
import com.investment.trinity.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /*
     --------------------------------------------------
     CREATE USER
     POST /api/users
     --------------------------------------------------
    */
    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(
            @RequestBody UserRequestDTO requestDTO) {

        UserResponseDTO response = userService.createUser(requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /*
     --------------------------------------------------
     GET USER BY ID
     GET /api/users/{id}
     --------------------------------------------------
    */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(
            @PathVariable Long id) {

        return ResponseEntity.ok(userService.getUserById(id));
    }

    /*
     --------------------------------------------------
     GET ALL USERS
     GET /api/users
     --------------------------------------------------
    */
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {

        return ResponseEntity.ok(userService.getAllUsers());
    }
    
    
    @GetMapping("/me")
    public ResponseEntity<?> getLoggedUser(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Not logged in");
        }

        String email = authentication.getName();
        UserEntity user = userService.findByEmail(email);

        return ResponseEntity.ok(user);
    }

    /*
     --------------------------------------------------
     UPDATE USER
     PUT /api/users/{id}
     --------------------------------------------------
    */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable Long id,
            @RequestBody UserRequestDTO requestDTO) {

        return ResponseEntity.ok(userService.updateUser(id, requestDTO));
    }

    /*
     --------------------------------------------------
     DELETE USER
     DELETE /api/users/{id}
     --------------------------------------------------
    */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(
            @PathVariable Long id) {

        userService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }
}
