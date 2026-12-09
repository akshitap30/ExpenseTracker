package com.project1.ExpenseTracker.repository;


import com.project1.ExpenseTracker.entity.Expense;
import com.project1.ExpenseTracker.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUser(User user);

    Optional<Expense> findByIdAndUser(Long id, User user);

    List<Expense> findByTitleContainingIgnoreCaseAndUser(
            String title,
            User user
    );

    List<Expense> findByCategoryAndUser(
            String category,
            User user
    );

    Page<Expense> findByUser(
            User user,
            Pageable pageable
    );

    @Query("""
    SELECT
        COALESCE(SUM(e.amount), 0.0) AS totalAmount,
        COUNT(e.id) AS expenseCount
    FROM Expense e
    WHERE e.user.id = :userId
""")
    ExpenseSummaryProjection getExpenseSummary(@Param("userId") Long userId);

    @Query("""
        SELECT COALESCE(e.category, 'Uncategorized') AS category,
               COALESCE(SUM(e.amount), 0.0) AS totalAmount,
               COUNT(e.id) AS expenseCount
        FROM Expense e
        WHERE e.user.id = :userId AND e.date >= :startDate AND e.date < :endDate
        GROUP BY e.category
        ORDER BY SUM(e.amount) DESC
        """)
    List<MonthlyCategoryProjection> getMonthlyCategoryBreakdown(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
