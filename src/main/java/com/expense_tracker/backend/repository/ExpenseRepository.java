package com.expense_tracker.backend.repository;

import com.expense_tracker.backend.model.Expense;
import com.expense_tracker.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUser(User user);

    List<Expense> findByUserAndCategory(User user, String category);



    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user = :user")
    Double sumTotalByUser(@Param("user") User user);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user = :user AND YEAR(e.date) = :year AND MONTH(e.date) = :month")
    Double sumByUserAndMonthYear(@Param("user") User user, @Param("month") int month, @Param("year") int year);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user = :user AND e.category = :category")
    Double sumByUserAndCategory(@Param("user") User user, @Param("category") String category);

    @Query("""
           SELECT e FROM Expense e
           WHERE e.user = :user
             AND (:categories IS NULL OR e.category IN :categories)
             AND (:month IS NULL OR FUNCTION('MONTH', e.date) = :month)
             AND (:year IS NULL OR FUNCTION('YEAR', e.date) = :year)
           """)
    List<Expense> findByUserAndOptionalFilters(
            @Param("user") User user,
            @Param("categories") List<String> categories,
            @Param("month") Integer month,
            @Param("year") Integer year
    );
}
