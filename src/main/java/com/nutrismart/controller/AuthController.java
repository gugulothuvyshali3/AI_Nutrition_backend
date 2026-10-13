package com.nutrismart.controller;

import com.nutrismart.model.User;
import com.nutrismart.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(originPatterns = "*")
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, Object> request) {
        String name = (String) request.get("name");
        String email = (String) request.get("email");
        String password = (String) request.get("password");

        if (name == null || name.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Full name is required"));
        }
        if (email == null || !email.contains("@")) {
            return ResponseEntity.badRequest().body(Map.of("message", "A valid email address is required"));
        }
        if (password == null || password.trim().length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("message", "Password must be at least 6 characters"));
        }

        email = email.trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Email is already registered. Please log in instead."));
        }

        User user = new User();
        user.setName(name.trim());
        user.setEmail(email);
        user.setPassword(hashPassword(password));

        if (request.containsKey("college") && request.get("college") != null) {
            user.setCollege(request.get("college").toString());
        }
        if (request.containsKey("hostelName") && request.get("hostelName") != null) {
            user.setHostelName(request.get("hostelName").toString());
        }
        if (request.containsKey("foodPreference") && request.get("foodPreference") != null) {
            user.setFoodPreference(request.get("foodPreference").toString());
        }
        if (request.containsKey("healthGoal") && request.get("healthGoal") != null) {
            user.setHealthGoal(request.get("healthGoal").toString());
        }
        if (request.containsKey("dailyBudget") && request.get("dailyBudget") != null) {
            try {
                user.setDailyBudget(Double.parseDouble(request.get("dailyBudget").toString()));
            } catch (Exception ignored) {}
        }

        User savedUser = userRepository.save(user);

        String token = "usr_" + UUID.randomUUID().toString().replace("-", "");

        Map<String, Object> userData = new HashMap<>();
        userData.put("id", savedUser.getId());
        userData.put("name", savedUser.getName());
        userData.put("email", savedUser.getEmail());
        userData.put("college", savedUser.getCollege());
        userData.put("hostelName", savedUser.getHostelName());
        userData.put("foodPreference", savedUser.getFoodPreference());
        userData.put("dailyBudget", savedUser.getDailyBudget());
        userData.put("healthGoal", savedUser.getHealthGoal());

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "Registration successful! Welcome to NutriSmart AI.",
                "token", token,
                "user", userData
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");

        if (email == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email and password are required"));
        }

        email = email.trim().toLowerCase();
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty() || !userOpt.get().getPassword().equals(hashPassword(password))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password. Please try again."));
        }

        User user = userOpt.get();
        String token = "usr_" + UUID.randomUUID().toString().replace("-", "");

        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId());
        userData.put("name", user.getName());
        userData.put("email", user.getEmail());
        userData.put("college", user.getCollege());
        userData.put("hostelName", user.getHostelName());
        userData.put("foodPreference", user.getFoodPreference());
        userData.put("dailyBudget", user.getDailyBudget());
        userData.put("healthGoal", user.getHealthGoal());

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Login successful! Welcome back, " + user.getName() + "!",
                "token", token,
                "user", userData
        ));
    }
}
