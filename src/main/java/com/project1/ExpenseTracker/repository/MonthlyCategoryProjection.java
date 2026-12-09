package com.project1.ExpenseTracker.repository;

public interface MonthlyCategoryProjection {
    String getCategory();
    Double getTotalAmount();
    Long getExpenseCount();
}
