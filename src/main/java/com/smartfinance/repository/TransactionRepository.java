package com.smartfinance.repository;

import com.smartfinance.entity.Transaction;
import com.smartfinance.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    List<Transaction> findByUserIdAndCategoryOrderByDateDesc(Long userId, String category);

    List<Transaction> findByUserIdOrderByDateDesc(Long userId);

    Optional<Transaction> findByIdAndUserId(Long id, Long userId);

    List<Transaction> findByUserIdAndDateBetweenOrderByDateDesc(
            Long userId, LocalDate start, LocalDate end);

    List<Transaction> findTop10ByUserIdOrderByDateDescCreatedAtDesc(Long userId);

    @Query("""
           SELECT COALESCE(SUM(t.amount), 0)
           FROM Transaction t
           WHERE t.user.id = :userId
             AND t.type = :type
             AND t.date BETWEEN :start AND :end
           """)
    BigDecimal sumByUserIdAndTypeAndDateBetween(
            @Param("userId") Long userId,
            @Param("type") TransactionType type,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    @Query("""
           SELECT t.category AS category, SUM(t.amount) AS total
           FROM Transaction t
           WHERE t.user.id = :userId
             AND t.type = 'EXPENSE'
             AND t.date BETWEEN :start AND :end
           GROUP BY t.category
           ORDER BY SUM(t.amount) DESC
           """)
    List<CategoryTotal> findExpenseTotalsByCategory(
            @Param("userId") Long userId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    interface CategoryTotal {
        String getCategory();
        BigDecimal getTotal();
    }
}
