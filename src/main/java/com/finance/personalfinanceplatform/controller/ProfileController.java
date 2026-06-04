package com.finance.personalfinanceplatform.controller;

import com.finance.personalfinanceplatform.entity.Transaction;
import com.finance.personalfinanceplatform.entity.User;
import com.finance.personalfinanceplatform.repository.TransactionRepository;
import com.finance.personalfinanceplatform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "http://localhost:3000")
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/profile")
    public ResponseEntity<User> getProfile(Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(user);
    }

    @GetMapping("/profile/summary")
    public ResponseEntity<?> getAccountSummary(Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Transaction> transactions = transactionRepository.findByUser(user);
        double monthlyIncome = user.getMonthlyIncome() != null ? user.getMonthlyIncome() : 0.0;
        double totalExpenses = transactions.stream()
                .mapToDouble(t -> t.getAmount() != null ? t.getAmount().doubleValue() : 0.0)
                .sum();

        Map<String, Object> summary = new HashMap<>();
        summary.put("name", user.getName());
        summary.put("currency", user.getCurrency());
        summary.put("totalBalance", monthlyIncome - totalExpenses);
        summary.put("transactionCount", transactions.size());

        return ResponseEntity.ok(summary);
    }

    // New endpoint for Dashboard to get consistent financial data
    @GetMapping("/dashboard-summary")
    public ResponseEntity<?> getDashboardSummary(Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Transaction> transactions = transactionRepository.findByUser(user);
        double monthlyIncome = user.getMonthlyIncome() != null ? user.getMonthlyIncome() : 0.0;
        double totalSpent = transactions.stream()
                .mapToDouble(t -> t.getAmount() != null ? t.getAmount().doubleValue() : 0.0)
                .sum();

        Map<String, Object> data = new HashMap<>();
        data.put("income", monthlyIncome);
        data.put("spent", totalSpent);
        data.put("currency", user.getCurrency());

        return ResponseEntity.ok(data);
    }

    @PutMapping("/profile/currency")
    public ResponseEntity<?> updateCurrency(@RequestBody Map<String, String> request, Authentication authentication) {
        String newCurrency = request.get("currency");
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setCurrency(newCurrency);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Currency updated to " + newCurrency));
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody User updatedUser, Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setName(updatedUser.getName());
        user.setEmail(updatedUser.getEmail());
        userRepository.save(user);

        return ResponseEntity.ok("Profile updated successfully!");
    }

    @PutMapping("/password")
    public ResponseEntity<?> updatePassword(@RequestBody Map<String, String> request, Authentication authentication) {
        String newPassword = request.get("password");
        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return ResponseEntity.ok("Password updated successfully!");
    }
}