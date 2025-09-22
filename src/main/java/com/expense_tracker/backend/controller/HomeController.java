package com.expense_tracker.backend.controller;

import com.expense_tracker.backend.model.Expense;
import com.expense_tracker.backend.model.User;
import com.expense_tracker.backend.repository.ExpenseRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class HomeController {

    ExpenseRepository expenseRepository = null;
    HomeController(ExpenseRepository expenseRepository){
        this.expenseRepository = expenseRepository;
    }
    @GetMapping("/")
    public String home() {
        return "Welcome to Personal Expenses Tracker API!";
    }

}
