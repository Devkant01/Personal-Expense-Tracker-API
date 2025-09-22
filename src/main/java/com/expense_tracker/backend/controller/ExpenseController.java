package com.expense_tracker.backend.controller;

import com.expense_tracker.backend.dto.CategoryExpenseSummary;
import com.expense_tracker.backend.dto.ExpenseRequest;
import com.expense_tracker.backend.dto.ExpenseSummary;
import com.expense_tracker.backend.model.Expense;
import com.expense_tracker.backend.model.User;
import com.expense_tracker.backend.repository.ExpenseRepository;
import com.expense_tracker.backend.repository.UserRepository;
import com.expense_tracker.backend.service.ExpenseService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final LocalDate date = LocalDate.now();

    public ExpenseController(ExpenseRepository expenseRepository, UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
    }

    private User getLoggedInUser() {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @PostMapping
    public ResponseEntity<Expense> addExpense(@RequestBody ExpenseRequest req) {
        User user = getLoggedInUser();
        Expense e = new Expense();
        e.setTitle(req.title());
        e.setAmount(req.amount());
        e.setCategory(req.category());
        e.setDate(LocalDate.parse(req.date())); // expect YYYY-MM-DD
        e.setUser(user);
        Expense saved = expenseRepository.save(e);
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ExpenseSummary getExpenses(
            @RequestParam(required = false) List<String> category,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {

        User user = getLoggedInUser();

        List<Expense> exp;

        if ((category == null || category.isEmpty()) && month == null && year == null) {
            exp = expenseRepository.findByUser(user);
        } else {
            exp = expenseRepository.findByUserAndOptionalFilters(
                    user,
                    (category == null || category.isEmpty()) ? null : category,
                    month,
                    year
            );
        }

        double totalExpenditure = 0.0;
        for(Expense e: exp){
            totalExpenditure += e.getAmount();
        }
        long noOfExpenses = exp.size();

        return new ExpenseSummary(
                totalExpenditure,
                noOfExpenses,
                category == null ? new ArrayList<>() : category,
                exp
        );
    }




    @GetMapping("/total")
    public ExpenseSummary getTotals(@RequestParam(required = false) List<String> category,
                                       @RequestParam(required = false) Integer month,
                                       @RequestParam(required = false) Integer year) {
        User user = getLoggedInUser();

        List<Expense> exp;

        if ((category == null || category.isEmpty()) && month == null && year == null) {
            exp = expenseRepository.findByUser(user);
        } else {
            exp = expenseRepository.findByUserAndOptionalFilters(
                    user,
                    (category == null || category.isEmpty()) ? null : category,
                    month,
                    year
            );
        }

        double totalExpenditure = 0.0;
        for(Expense e: exp){
            totalExpenditure += e.getAmount();
        }
        long noOfExpenses = exp.size();

        return new ExpenseSummary(
                totalExpenditure,
                noOfExpenses,
                (category == null || category.isEmpty()) ? null : category,
                null
        );
    }

    @GetMapping("totalByCategory")
    public List<CategoryExpenseSummary> getTotalByCategory(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {

        User user = getLoggedInUser();
        int queryYear = (year != null) ? year : LocalDate.now().getYear();

        // Fetch expenses based on filters
        List<Expense> expenses = (month != null)
                ? expenseRepository.findByUserAndOptionalFilters(user, null, month, queryYear)
                : expenseRepository.findByUserAndOptionalFilters(user, null, null, queryYear);

        // Group by category and sum amounts, also count transactions
        List<CategoryExpenseSummary> perCategory = expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> new CategoryExpenseSummary(
                                        list.get(0).getCategory(),
                                        list.stream().mapToDouble(Expense::getAmount).sum(),
                                        list.size()
                                )
                        )
                ))
                .values()
                .stream()
                .toList();

        // Add overall total as a special entry
        double overallTotal = expenses.stream().mapToDouble(Expense::getAmount).sum();
        perCategory = new ArrayList<>(perCategory); // make it mutable
        perCategory.add(new CategoryExpenseSummary("Overall", overallTotal, expenses.size()));

        return perCategory;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExpense(@PathVariable Long id) {
        User user = getLoggedInUser();
        return expenseRepository.findById(id)
                .map(expense -> {
                    if (!expense.getUser().getId().equals(user.getId())) {
                        return ResponseEntity.status(403).body(Map.of("error", "Not allowed"));
                    }
                    expenseRepository.delete(expense);
                    return ResponseEntity.ok(Map.of("message", "Deleted"));
                }).orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Not found")));
    }


}
