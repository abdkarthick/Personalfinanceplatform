package com.finance.personalfinanceplatform.repository;

import com.finance.personalfinanceplatform.entity.Transaction;
import com.finance.personalfinanceplatform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // This method now accepts the User object directly
    List<Transaction> findByUser(User user);
}