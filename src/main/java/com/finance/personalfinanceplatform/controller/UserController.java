package com.finance.personalfinanceplatform.controller;

import com.finance.personalfinanceplatform.entity.User;
import com.finance.personalfinanceplatform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:3000", maxAge = 3600)
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // GET income: Returns the current logged-in user's income
    @GetMapping("/income")
    public ResponseEntity<?> getIncome() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(Map.of("monthlyIncome", user.getMonthlyIncome() != null ? user.getMonthlyIncome() : 0.0));
    }

    // PUT income: Updates the current logged-in user's income
    @PutMapping("/income")
    public ResponseEntity<?> updateIncome(@RequestBody Map<String, Double> incomeRequest) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Double newIncome = incomeRequest.get("monthlyIncome");
        user.setMonthlyIncome(newIncome != null ? newIncome : 0.0);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Income updated successfully"));
    }

    // --- New Goal Endpoints ---

    // GET goal: Returns the current logged-in user's savings goal
    @GetMapping("/goal")
    public ResponseEntity<?> getGoal() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(Map.of("savingsGoal", user.getSavingsGoal() != null ? user.getSavingsGoal() : 0.0));
    }

    // PUT goal: Updates the current logged-in user's savings goal
    @PutMapping("/goal")
    public ResponseEntity<?> updateGoal(@RequestBody Map<String, Double> goalRequest) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Double newGoal = goalRequest.get("savingsGoal");
        user.setSavingsGoal(newGoal != null ? newGoal : 0.0);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Goal updated successfully"));
    }
}