package com.project1.ExpenseTracker.repository;

public interface ExpenseSummaryProjection {

    Double getTotalAmount();

    Long getExpenseCount();
}