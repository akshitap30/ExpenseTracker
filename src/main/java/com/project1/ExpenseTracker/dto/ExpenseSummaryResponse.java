package com.project1.ExpenseTracker.dto;

public class ExpenseSummaryResponse {

    private Double totalAmount;
    private Long expenseCount;

    public ExpenseSummaryResponse() {
    }

    public ExpenseSummaryResponse(Double totalAmount, Long expenseCount) {
        this.totalAmount = totalAmount;
        this.expenseCount = expenseCount;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Long getExpenseCount() {
        return expenseCount;
    }

    public void setExpenseCount(Long expenseCount) {
        this.expenseCount = expenseCount;
    }
}