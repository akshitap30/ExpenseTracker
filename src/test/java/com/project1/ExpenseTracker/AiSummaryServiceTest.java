package com.project1.ExpenseTracker;

import com.project1.ExpenseTracker.ai.*;
import com.project1.ExpenseTracker.entity.User;
import com.project1.ExpenseTracker.repository.ExpenseRepository;
import com.project1.ExpenseTracker.repository.MonthlyCategoryProjection;
import com.project1.ExpenseTracker.repository.UserRepository;
import com.project1.ExpenseTracker.service.AiSummaryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiSummaryServiceTest {
    @Mock ExpenseRepository expenses;
    @Mock UserRepository users;
    @Mock AiClient aiClient;
    @Mock AiUsageLogger usageLogger;
    private Validator validator;
    private AiProperties properties;
    private AiSummaryService service;

    @BeforeEach void setup() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
        properties = new AiProperties();
        properties.setInputCostPerMillion(0.15);
        properties.setOutputCostPerMillion(0.60);
        service = new AiSummaryService(expenses, users, aiClient, properties, usageLogger,
                new ObjectMapper(), validator);
        User user = new User(); user.setId(12L); user.setUsername("alice");
        lenient().when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("alice", "n/a", List.of()));
    }
    @AfterEach void teardown() { SecurityContextHolder.clearContext(); }

    private MonthlyCategoryProjection row(String category, double amount, long count) {
        MonthlyCategoryProjection p = mock(MonthlyCategoryProjection.class);
        when(p.getCategory()).thenReturn(category); when(p.getTotalAmount()).thenReturn(amount);
        when(p.getExpenseCount()).thenReturn(count); return p;
    }
    private void expenses(MonthlyCategoryProjection... rows) {
        when(expenses.getMonthlyCategoryBreakdown(eq(12L), any(), any())).thenReturn(List.of(rows));
    }

    @Test void successfulSummaryUsesAuthenticatedUsersAggregateAndLogsUsage() {
        expenses(row("Food", 80, 2));
        when(aiClient.generateMonthlySummary(anyString())).thenReturn(new AiResult(
                "{\"month\":\"2026-10\",\"totalSpent\":80.0,\"topCategory\":\"Food\",\"insights\":[\"Food was the largest category.\"],\"suggestions\":[\"Set a food budget.\"]}", 30L, 12L));
        var response = service.summarize("2026-10");
        assertTrue(response.getAiGenerated()); assertEquals("Food", response.getTopCategory());
        assertEquals(80.0, response.getTotalSpent());
        verify(expenses).getMonthlyCategoryBreakdown(eq(12L), any(), any());
        verify(usageLogger).record(eq(12L), eq("MONTHLY_SUMMARY"), anyString(), anyString(), eq(30L), eq(12L), anyDouble(), anyLong(), eq("SUCCESS"));
    }

    @Test void emptyMonthReturnsDeterministicNoExpenses() {
        expenses();
        var response = service.summarize("2026-10");
        assertEquals("NO_EXPENSES", response.getSummaryStatus()); assertEquals(0.0, response.getTotalSpent());
        verifyNoInteractions(aiClient, usageLogger);
    }

    @Test void invalidMonthIsRejectedBeforeDatabaseAccess() {
        assertThrows(RuntimeException.class, () -> service.summarize("2026-13"));
        verifyNoInteractions(expenses);
    }

    @Test void providerFailureReturnsFallbackAndLogsFailureWithoutInventedTokens() {
        expenses(row("Rent", 500, 1)); when(aiClient.generateMonthlySummary(anyString())).thenThrow(new AiProviderException("timeout"));
        var response = service.summarize("2026-10");
        assertFalse(response.getAiGenerated()); assertEquals("AI_UNAVAILABLE", response.getSummaryStatus());
        assertEquals(500.0, response.getTotalSpent()); assertTrue(response.getSuggestions().isEmpty());
        verify(usageLogger).record(eq(12L), eq("MONTHLY_SUMMARY"), anyString(), anyString(), isNull(), isNull(), isNull(), anyLong(), eq("FAILURE"));
    }

    @Test void malformedAndInvalidAiPayloadsUseFallback() {
        expenses(row("Rent", 500, 1));
        when(aiClient.generateMonthlySummary(anyString())).thenReturn(new AiResult("not-json", null, null));
        assertEquals("AI_UNAVAILABLE", service.summarize("2026-10").getSummaryStatus());
        when(aiClient.generateMonthlySummary(anyString())).thenReturn(new AiResult(
                "{\"month\":\"2026-10\",\"totalSpent\":500.0,\"topCategory\":\"Rent\",\"insights\":[],\"suggestions\":[\"\"]}", null, null));
        assertEquals("AI_UNAVAILABLE", service.summarize("2026-10").getSummaryStatus());
    }

    @Test void requestIsScopedToSecurityContextUser() {
        expenses(row("Food", 10, 1));
        when(aiClient.generateMonthlySummary(anyString())).thenReturn(new AiResult(
                "{\"month\":\"2026-10\",\"totalSpent\":10.0,\"topCategory\":\"Food\",\"insights\":[],\"suggestions\":[]}", null, null));
        service.summarize("2026-10");
        verify(expenses).getMonthlyCategoryBreakdown(eq(12L), any(), any());
    }
}
