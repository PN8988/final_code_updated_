//package com.service;
//
//import java.util.Set;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.stereotype.Service;
//
//import com.dao.UserRepository;
//import com.model.UserEntity;
//
//@Service
//public class UserDetailsServiceImpl implements UserDetailService {
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Override
//    public UserEntity loadUserByUsername(String username) throws UsernameNotFoundException {
//        UserEntity user = userRepository.findByUsername(username)
//            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
//        
//        Set<GrantedAuthority> authorities = user.getRoles().stream()
//            .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
//            .collect(Collectors.toSet());
//
//        return new org.springframework.security.core.userdetails.User(
//            user.getUsername(),
//            user.getPassword(),
//            authorities
//        );
//    }
//}



