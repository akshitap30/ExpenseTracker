package com.project1.ExpenseTracker;

import com.project1.ExpenseTracker.entity.*;
import com.project1.ExpenseTracker.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace=AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@EnabledIfEnvironmentVariable(named="RUN_POSTGRES_TESTS", matches="true")
class PostgresSummaryTest {
    @Container static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    @DynamicPropertySource static void database(DynamicPropertyRegistry props) {
        props.add("spring.datasource.url",postgres::getJdbcUrl);
        props.add("spring.datasource.username",postgres::getUsername);
        props.add("spring.datasource.password",postgres::getPassword);
        props.add("spring.datasource.driver-class-name",postgres::getDriverClassName);
    }
    @Autowired UserRepository users;
    @Autowired ExpenseRepository expenses;
    @Test void monthlyQueryScopesByOwnerAndEndExclusiveDate() {
        User alice=users.save(new User()), bob=users.save(new User());
        LocalDate start=LocalDate.of(2026,2,1), end=start.plusMonths(1);
        for (User user: new User[]{alice,bob}) {
            for (LocalDate date: new LocalDate[]{start,start.plusDays(1),end}) {
                Expense expense=new Expense();
                expense.setUser(user); expense.setDate(date); expense.setCategory("Food"); expense.setAmount(4.5);
                expenses.save(expense);
            }
        }
        var rows=expenses.getMonthlyCategoryBreakdown(alice.getId(),start,end);
        assertEquals(1,rows.size());
        assertEquals(9.0,rows.get(0).getTotalAmount());
        assertEquals(2L,rows.get(0).getExpenseCount());
    }
}
