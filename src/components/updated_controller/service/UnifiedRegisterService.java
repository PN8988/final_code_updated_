//package com.service;
//
//import org.springframework.stereotype.Service;
//
//import com.dto.RegisterRequest;
//import com.model.Client;
//import com.model.UserEntity;
//
//@Service
//public class UnifiedRegisterService {
//
//    private final UserService userService;
//    private final ClientService clientService;
//    private final ClientProfileService clientProfileService;
//    private final EmployeeProfileService employeeProfileService;
//    private final AdminService adminService;
//
//    // ✅ Constructor Injection (Spring recommended)
//    public UnifiedRegisterService(
//            UserService userService,
//            ClientService clientService,
//            ClientProfileService clientProfileService,
//            EmployeeProfileService employeeProfileService,
//            AdminService adminService) {
//
//        this.userService = userService;
//        this.clientService = clientService;
//        this.clientProfileService = clientProfileService;
//        this.employeeProfileService = employeeProfileService;
//        this.adminService = adminService;
//    }
//
//    public Object registerUser(RegisterRequest req) {
//
//        // 1️⃣ Create base user
//        UserEntity user = userService.createUser(req);
//
//        // 2️⃣ Create role-specific profile
//        return switch (req.getRole()) {
//
//            case CLIENT -> registerClient(user);
//
//            case EMPLOYEE -> employeeProfileService.createProfile(user);
//
//            case ADMIN -> adminService.createProfile(user);
//
//            default -> throw new RuntimeException("Invalid role provided");
//        };
//    }
//
//    // ================= CLIENT FLOW =================
//    private Object registerClient(UserEntity user) {
//
//        Client client = clientService.createClientFromKyc(user.getUserId());
//
//        return clientProfileService.createProfile(user, client);
//    }
//}



