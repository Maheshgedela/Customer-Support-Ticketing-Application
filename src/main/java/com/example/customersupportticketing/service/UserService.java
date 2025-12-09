package com.example.customersupportticketing.service;


import com.example.customersupportticketing.entity.Role;
import com.example.customersupportticketing.entity.User;
import com.example.customersupportticketing.repository.RoleRepository;
import com.example.customersupportticketing.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
        private final RoleRepository roleRepository;
        private final PasswordEncoder passwordEncoder;

        public User registerUser(String username, String rawPassword, boolean isAgent) {

            if (userRepository.findByUsername(username).isPresent()) {
                throw new RuntimeException("Username already taken");
            }

            User user = new User();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(rawPassword));
            user.setEnabled(true);

            Role userRole = roleRepository.findByName("ROLE_USER")
                    .orElseGet(() -> roleRepository.save(
                            Role.builder().name("ROLE_USER").build()));

            user.getRoles().add(userRole);

            if (isAgent) {
                Role agentRole = roleRepository.findByName("ROLE_AGENT")
                        .orElseGet(() -> roleRepository.save(
                                Role.builder().name("ROLE_AGENT").build()));
                user.getRoles().add(agentRole);
            }

            return userRepository.save(user);
        }
    }


