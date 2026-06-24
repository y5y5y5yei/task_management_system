package com.taskmgmt.service;

import com.taskmgmt.dto.*;
import com.taskmgmt.entity.User;
import com.taskmgmt.repository.UserRepository;
import com.taskmgmt.security.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        // 验证角色
        User.Role role;
        try {
            role = User.Role.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("无效的角色类型，应为 MENTOR 或 INTERN");
        }

        // 实习生必须指定导师
        if (role == User.Role.INTERN && request.getMentorId() == null) {
            throw new RuntimeException("实习生必须指定导师");
        }

        // 验证导师存在
        if (request.getMentorId() != null) {
            User mentor = userRepository.findById(request.getMentorId())
                    .orElseThrow(() -> new RuntimeException("指定导师不存在"));
            if (mentor.getRole() != User.Role.MENTOR) {
                throw new RuntimeException("指定用户不是导师");
            }
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .role(role)
                .mentorId(request.getMentorId())
                .build();

        user = userRepository.save(user);

        String token = jwtTokenUtil.generateToken(user.getId(), user.getUsername(), user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .name(user.getName())
                .role(user.getRole().name())
                .userId(user.getId())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("用户名或密码错误"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        String token = jwtTokenUtil.generateToken(user.getId(), user.getUsername(), user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .name(user.getName())
                .role(user.getRole().name())
                .userId(user.getId())
                .build();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    public List<User> getMentors() {
        return userRepository.findByRole(User.Role.MENTOR);
    }

    public List<User> getInternsByMentor(Long mentorId) {
        return userRepository.findByMentorId(mentorId);
    }

    public List<User> getAllInterns() {
        return userRepository.findByRole(User.Role.INTERN);
    }
}
