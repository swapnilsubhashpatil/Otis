package com.fsd.library.service;

import com.fsd.library.dto.request.LoginRequest;
import com.fsd.library.dto.request.RegisterRequest;
import com.fsd.library.dto.response.AuthResponse;
import com.fsd.library.dto.response.UserProfileResponse;
import com.fsd.library.entity.Interest;
import com.fsd.library.entity.Role;
import com.fsd.library.entity.User;
import com.fsd.library.entity.enums.AccountStatus;
import com.fsd.library.exception.AppException;
import com.fsd.library.repository.InterestRepository;
import com.fsd.library.repository.RoleRepository;
import com.fsd.library.repository.UserRepository;
import com.fsd.library.security.JwtService;
import com.fsd.library.util.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final InterestRepository interestRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuthUtil authUtil;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException("Email already in use", HttpStatus.CONFLICT);
        }

        Role memberRole = roleRepository.findByName("ROLE_MEMBER")
                .orElseThrow(() -> new AppException("ROLE_MEMBER is missing", HttpStatus.INTERNAL_SERVER_ERROR));

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setMemberType(request.getMemberType());
        user.setStatus(AccountStatus.ACTIVE);
        user.getRoles().add(memberRole);

        if (request.getInterestIds() != null && !request.getInterestIds().isEmpty()) {
            Set<Interest> interests = new HashSet<>(interestRepository.findAllById(request.getInterestIds()));
            user.setInterests(interests);
        }

        userRepository.save(user);

        String token = jwtService.generateToken(
                org.springframework.security.core.userdetails.User
                        .withUsername(user.getEmail())
                        .password(user.getPasswordHash())
                        .authorities(user.getRoles().stream().map(Role::getName).toArray(String[]::new))
                        .build()
        );

        return new AuthResponse(token, user.getEmail(), user.getFullName());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        String token = jwtService.generateToken(
                org.springframework.security.core.userdetails.User
                        .withUsername(user.getEmail())
                        .password(user.getPasswordHash())
                        .authorities(user.getRoles().stream().map(Role::getName).toArray(String[]::new))
                        .build()
        );

        return new AuthResponse(token, user.getEmail(), user.getFullName());
    }

    public UserProfileResponse me() {
        User user = authUtil.getCurrentUser();
        return UserProfileResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .memberType(user.getMemberType())
                .status(user.getStatus())
                .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
                .interests(user.getInterests().stream().map(Interest::getName).collect(Collectors.toSet()))
                .build();
    }
}
