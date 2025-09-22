package com.expense_tracker.backend.dto;

public record ExpenseRequest(String title, Double amount, String category, String date) {}
