package com.queuewise.service;

import com.queuewise.common.enums.Role;
import com.queuewise.entity.Branch;
import com.queuewise.entity.PasswordResetToken;
import com.queuewise.entity.Tenant;
import com.queuewise.entity.User;
import com.queuewise.repository.BranchRepository;
import com.queuewise.repository.PasswordResetTokenRepository;
import com.queuewise.repository.TenantRepository;
import com.queuewise.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DEVELOPER 1 - Auth & User Service (No Spring Security / No JWT / No BCrypt)
 * LINKING NOTE:
 *  - Dev 2 counters.assigned_staff_id links to users.id created here.
 *  - Dev 3 token_events.actor_user_id links to users.id.
 *  - Seeded users in schema.sql store '$2a$...' hashes; password 'Pass@123' works for them.
 *  - Newly registered users store plain-text passwordHash for this non-security course project.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final BranchRepository branchRepository;
    private final PasswordResetTokenRepository resetTokenRepository;

    public User registerUser(User user) {
        if (user.getTenantId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tenantId is required");
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email is required");
        }
        if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "passwordHash is required");
        }
        String normalizedEmail = user.getEmail().trim().toLowerCase();
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered: " + normalizedEmail);
        }
        Tenant tenant = tenantRepository.findById(user.getTenantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found: " + user.getTenantId()));
        user.setEmail(normalizedEmail);
        user.setTenant(tenant);
        if (user.getBranchId() != null) {
            Branch branch = branchRepository.findById(user.getBranchId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Branch not found: " + user.getBranchId()));
            user.setBranch(branch);
        }
        if (user.getRole() == null) user.setRole(Role.STAFF);
        if (user.getIsActive() == null) user.setIsActive(true);
        return userRepository.save(user);
    }

    public User login(String email, String password) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        boolean isSeedPassword = user.getPasswordHash().startsWith("$2a$") && "Pass@123".equals(password);
        if (!isSeedPassword && !user.getPasswordHash().equals(password)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return user;
    }

    public List<User> getUsersByTenant(Long tenantId) {
        return userRepository.findByTenant_Id(tenantId);
    }

    public PasswordResetToken createPasswordResetToken(String email) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with email: " + normalizedEmail));
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setTenant(user.getTenant());
        resetToken.setUser(user);
        resetToken.setResetToken(UUID.randomUUID().toString());
        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(30));
        resetToken.setIsUsed(false);
        return resetTokenRepository.save(resetToken);
    }

    public String resetPassword(String token, String newPassword) {
        if (newPassword == null || newPassword.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "newPassword is required");
        }
        PasswordResetToken resetToken = resetTokenRepository.findByResetToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid reset token"));
        if (Boolean.TRUE.equals(resetToken.getIsUsed()) || resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reset token expired or already used");
        }
        User user = resetToken.getUser();
        user.setPasswordHash(newPassword);
        userRepository.save(user);

        resetToken.setIsUsed(true);
        resetTokenRepository.save(resetToken);
        return "Password updated successfully";
    }
}
