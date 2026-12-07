package com.umesh.eventbooking.users.service;

import com.umesh.eventbooking.users.entity.User;
import com.umesh.eventbooking.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.attribute.UserPrincipal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(Long id)
            throws UsernameNotFoundException {

//        User user = userRepository.findByEmail(email.trim().toLowerCase())
//                .orElseThrow(() ->
//                        new UsernameNotFoundException(
//                                "User not found with email: " + email
//                        )
//                );
        User user=userRepository.findById(id).orElseThrow(()->new UsernameNotFoundException("User not found with id :" + id));
        List<SimpleGrantedAuthority> authorities=user.getRoles().stream().map(role->new SimpleGrantedAuthority(
                role.getName().name()
        )).toList();

        return new UserPrincipal(
                user.getUserId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getEnabled(),
                authorities
        )
    }

}