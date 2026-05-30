package com.dessert.controller;

import com.dessert.dto.MessageResponse;
import com.dessert.entity.Role;
import com.dessert.entity.User;
import com.dessert.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    // 将普通用户提升为管理员（仅用于演示）
    @PutMapping("/set-admin/{userId}")
    public MessageResponse setAdmin(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRole(Role.ROLE_ADMIN);
        userRepository.save(user);
        return new MessageResponse("User promoted to ADMIN");
    }
}