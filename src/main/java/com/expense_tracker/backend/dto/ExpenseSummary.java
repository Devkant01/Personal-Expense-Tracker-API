package com.expense_tracker.backend.dto;
import com.expense_tracker.backend.model.Expense;
import com.fasterxml.jackson.annotation.JsonInclude;


import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExpenseSummary {
    private double totalExpenditure;
    private long noOfExpenses;
    private List<String> category;
    private List<Expense> expenses;

    // Constructor
    public ExpenseSummary(double totalExpenditure, long noOfExpenses, List<String> category, List<Expense> expenses) {
        this.totalExpenditure = totalExpenditure;
        this.noOfExpenses = noOfExpenses;
        this.category = category;
        this.expenses = expenses;
    }

    // Getters & setters
    public double getTotalExpenditure() { return totalExpenditure; }
    public void setTotalExpenditure(double totalExpenditure) { this.totalExpenditure = totalExpenditure; }

    public long getNoOfExpenses() { return noOfExpenses; }
    public void setNoOfExpenses(long noOfExpenses) { this.noOfExpenses = noOfExpenses; }

    public java.util.List<String> getCategory() {
        return category;
    }

    public void setCategory(java.util.List<String> category) {
        this.category = category;
    }

    public List<Expense> getExpenses() { return expenses; }
    public void setExpenses(List<Expense> expenses) { this.expenses = expenses; }
}
