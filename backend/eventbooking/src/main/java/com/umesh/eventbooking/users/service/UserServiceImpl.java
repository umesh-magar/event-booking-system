package com.umesh.eventbooking.users.service;

import com.umesh.eventbooking.common.exception.EmailAlreadyExistsException;
import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.users.dto.UserRegistrationRequest;
import com.umesh.eventbooking.users.dto.UserResponse;
import com.umesh.eventbooking.users.entity.Role;
import com.umesh.eventbooking.users.entity.RoleName;
import com.umesh.eventbooking.users.entity.User;
import com.umesh.eventbooking.users.mapper.UserMapper;
import com.umesh.eventbooking.users.repository.RoleRepository;
import com.umesh.eventbooking.users.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;


public class UserServiceImpl {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder,UserMapper userMapper){
        this.userRepository=userRepository;
        this.roleRepository=roleRepository;
        this.passwordEncoder=passwordEncoder;
        this.userMapper=userMapper;
    }
    public UserResponse register(UserRegistrationRequest request){
        String email=request.email().trim().toLowerCase();
        if(userRepository.existsByEmail(email)){
            throw new EmailAlreadyExistsException("email already exists");
        }
        String encodedPassword =passwordEncoder.encode(request.password());
        Role customerRole=roleRepository.findByName(RoleName.CUSTOMER).orElseThrow(()->
                new IllegalStateException("CUSTOMER role not found"));
        User user=userMapper.toEntity(request,encodedPassword);
        user.addRole(customerRole);
        User savedUser=userRepository.save(user);
        return  userMapper.toResponse(savedUser);
    }
    public UserResponse getUserById(Long id){
        User user=userRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("user not found with id " +id ));
        return userMapper.toResponse(user);
    }
}
