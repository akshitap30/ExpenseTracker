package com.project1.ExpenseTracker;

import com.project1.ExpenseTracker.dto.ExpenseRequest;
import com.project1.ExpenseTracker.dto.ExpenseResponse;
import com.project1.ExpenseTracker.dto.ExpenseSummaryResponse;
import com.project1.ExpenseTracker.entity.Expense;
import com.project1.ExpenseTracker.entity.User;
import com.project1.ExpenseTracker.exception.ResourceNotFoundException;
import com.project1.ExpenseTracker.repository.ExpenseRepository;
import com.project1.ExpenseTracker.repository.UserRepository;
import com.project1.ExpenseTracker.service.ExpenseService;
import com.project1.ExpenseTracker.service.ExpenseSummaryCacheService;
import com.project1.ExpenseTracker.service.FileStorageService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private ExpenseSummaryCacheService cacheService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ExpenseService expenseService;


    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private User createUser(String username) {
        User user = new User();
        user.setId(1L);
        user.setUsername(username);
        user.setEmail(username + "@gmail.com");
        user.setPassword("encodedPassword");
        return user;
    }

    private User mockLoggedInUser(String username) {
        User user = createUser(username);
        when(authentication.getName()).thenReturn(username);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        return user;
    }

    // =========================================================================
    // CRUD tests
    // =========================================================================

    @Test
    @DisplayName("addExpense: should create expense and evict cache")
    void addExpense_shouldCreateExpenseSuccessfully() {
        // ARRANGE
        mockLoggedInUser("akshita");

        ExpenseRequest request = new ExpenseRequest();
        request.setTitle("Laptop");
        request.setAmount(50000.0);
        request.setCategory("Electronics");
        request.setDate(LocalDate.of(2026, 8, 15));
        request.setDescription("New laptop");

        Expense savedExpense = new Expense();
        savedExpense.setId(1L);
        savedExpense.setTitle("Laptop");
        savedExpense.setAmount(50000.0);
        savedExpense.setCategory("Electronics");
        savedExpense.setDate(LocalDate.of(2026, 8, 15));
        savedExpense.setDescription("New laptop");

        when(expenseRepository.save(any(Expense.class))).thenReturn(savedExpense);

        // ACT
        ExpenseResponse response = expenseService.addExpense(request);

        // ASSERT
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Laptop", response.getTitle());
        assertEquals(50000.0, response.getAmount());
        assertEquals("Electronics", response.getCategory());

        verify(expenseRepository).save(any(Expense.class));

        // Cache must be invalidated after a new expense is created
        verify(cacheService).evict(1L);
    }

    @Test
    @DisplayName("getExpenseById: should return expense when it exists")
    void getExpenseById_shouldReturnExpense_whenExpenseExists() {
        // ARRANGE
        User user = mockLoggedInUser("akshita");

        Expense expense = new Expense();
        expense.setId(10L);
        expense.setTitle("Food");
        expense.setAmount(500.0);
        expense.setCategory("Food");
        expense.setDate(LocalDate.of(2026, 8, 15));
        expense.setDescription("Lunch");
        expense.setUser(user);

        when(expenseRepository.findByIdAndUser(10L, user)).thenReturn(Optional.of(expense));

        // ACT
        ExpenseResponse response = expenseService.getExpenseById(10L);

        // ASSERT
        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Food", response.getTitle());
        assertEquals(500.0, response.getAmount());

        verify(expenseRepository).findByIdAndUser(10L, user);
    }

    @Test
    @DisplayName("getExpenseById: should throw when expense does not exist")
    void getExpenseById_shouldThrowException_whenExpenseDoesNotExist() {
        // ARRANGE
        User user = mockLoggedInUser("akshita");

        when(expenseRepository.findByIdAndUser(999L, user)).thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.getExpenseById(999L)
        );

        verify(expenseRepository).findByIdAndUser(999L, user);
    }

    @Test
    @DisplayName("updateExpense: should update expense and evict cache")
    void updateExpense_shouldUpdateExistingExpense() {
        // ARRANGE
        User user = mockLoggedInUser("akshita");

        Expense existingExpense = new Expense();
        existingExpense.setId(10L);
        existingExpense.setTitle("Old Title");
        existingExpense.setAmount(100.0);
        existingExpense.setCategory("Food");
        existingExpense.setDate(LocalDate.of(2026, 8, 10));
        existingExpense.setDescription("Old");
        existingExpense.setUser(user);

        ExpenseRequest request = new ExpenseRequest();
        request.setTitle("New Title");
        request.setAmount(200.0);
        request.setCategory("Shopping");
        request.setDate(LocalDate.of(2026, 8, 15));
        request.setDescription("Updated");

        when(expenseRepository.findByIdAndUser(10L, user)).thenReturn(Optional.of(existingExpense));
        when(expenseRepository.save(existingExpense)).thenReturn(existingExpense);

        // ACT
        ExpenseResponse response = expenseService.updateExpense(10L, request);

        // ASSERT
        assertEquals("New Title", response.getTitle());
        assertEquals(200.0, response.getAmount());
        assertEquals("Shopping", response.getCategory());
        assertEquals("Updated", response.getDescription());

        verify(expenseRepository).save(existingExpense);

        // Cache must be invalidated after an update
        verify(cacheService).evict(1L);
    }

    @Test
    @DisplayName("updateExpense: should throw when expense does not exist")
    void updateExpense_shouldThrowException_whenExpenseDoesNotExist() {
        // ARRANGE
        User user = mockLoggedInUser("akshita");

        ExpenseRequest request = new ExpenseRequest();
        request.setTitle("New Title");
        request.setAmount(200.0);
        request.setCategory("Food");
        request.setDate(LocalDate.of(2026, 8, 15));
        request.setDescription("Updated");

        when(expenseRepository.findByIdAndUser(999L, user)).thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.updateExpense(999L, request)
        );

        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    @DisplayName("deleteExpense: should delete expense and evict cache")
    void deleteExpense_shouldDeleteExistingExpense() {
        // ARRANGE
        User user = mockLoggedInUser("akshita");

        Expense expense = new Expense();
        expense.setId(10L);
        expense.setTitle("Food");
        expense.setAmount(500.0);
        expense.setUser(user);

        when(expenseRepository.findByIdAndUser(10L, user)).thenReturn(Optional.of(expense));

        // ACT
        expenseService.deleteExpense(10L);

        // ASSERT
        verify(expenseRepository).delete(expense);

        // Cache must be invalidated after delete
        verify(cacheService).evict(1L);
    }

    @Test
    @DisplayName("deleteExpense: should throw when expense does not exist")
    void deleteExpense_shouldThrowException_whenExpenseDoesNotExist() {
        // ARRANGE
        User user = mockLoggedInUser("akshita");

        when(expenseRepository.findByIdAndUser(999L, user)).thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.deleteExpense(999L)
        );

        verify(expenseRepository, never()).delete(any(Expense.class));
    }

    @Test
    @DisplayName("deleteExpense: should reject when expense belongs to another user")
    void deleteExpense_shouldReject_whenExpenseBelongsToAnotherUser() {
        // ARRANGE
        User rahul = mockLoggedInUser("rahul");

        // findByIdAndUser(10, rahul) returns empty because the expense belongs to akshita
        when(expenseRepository.findByIdAndUser(10L, rahul)).thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.deleteExpense(10L)
        );

        // Rahul must NOT be able to delete another user's expense
        verify(expenseRepository, never()).delete(any(Expense.class));
    }

    // =========================================================================
    // Cache-aside tests
    // =========================================================================

    @Test
    @DisplayName("getExpenseSummary: should return cached summary on cache HIT (no DB call)")
    void getExpenseSummary_cacheHit_shouldReturnCachedValue_withoutQueryingDb() {
        // ARRANGE
        User user = mockLoggedInUser("akshita");

        ExpenseSummaryResponse cached = new ExpenseSummaryResponse(12500.0, 18L);
        when(cacheService.get(user.getId())).thenReturn(cached);

        // ACT
        ExpenseSummaryResponse result = expenseService.getExpenseSummary();

        // ASSERT
        assertNotNull(result);
        assertEquals(12500.0, result.getTotalAmount());
        assertEquals(18L, result.getExpenseCount());

        // Cache hit → DB must NOT be consulted
        verify(cacheService, never()).computeFromDb(any());
        verify(cacheService, never()).put(any(), any());
    }

    @Test
    @DisplayName("getExpenseSummary: should query DB and populate cache on cache MISS")
    void getExpenseSummary_cacheMiss_shouldQueryDbAndPopulateCache() {
        // ARRANGE
        User user = mockLoggedInUser("akshita");
        Long userId = user.getId();

        // Cache miss
        when(cacheService.get(userId)).thenReturn(null);

        // DB returns a summary
        ExpenseSummaryResponse dbSummary = new ExpenseSummaryResponse(7000.0, 5L);
        when(cacheService.computeFromDb(userId)).thenReturn(dbSummary);

        // ACT
        ExpenseSummaryResponse result = expenseService.getExpenseSummary();

        // ASSERT
        assertNotNull(result);
        assertEquals(7000.0, result.getTotalAmount());
        assertEquals(5L, result.getExpenseCount());

        // Must have stored result in cache
        verify(cacheService).put(eq(userId), eq(dbSummary));
    }

    @Test
    @DisplayName("getExpenseSummary: should fall back to DB when Redis returns null (Redis unavailable)")
    void getExpenseSummary_redisUnavailable_shouldFallBackToDb() {
        // ARRANGE
        User user = mockLoggedInUser("akshita");
        Long userId = user.getId();

        // Simulates Redis unavailability — cacheService.get() returns null
        // (ExpenseSummaryCacheService catches Redis exceptions and returns null)
        when(cacheService.get(userId)).thenReturn(null);

        ExpenseSummaryResponse dbSummary = new ExpenseSummaryResponse(3000.0, 3L);
        when(cacheService.computeFromDb(userId)).thenReturn(dbSummary);

        // ACT
        ExpenseSummaryResponse result = expenseService.getExpenseSummary();

        // ASSERT — correct response despite Redis being unavailable
        assertNotNull(result);
        assertEquals(3000.0, result.getTotalAmount());
        assertEquals(3L, result.getExpenseCount());
    }

    @Test
    @DisplayName("addExpense: should evict only the correct user's cache (not globally)")
    void addExpense_shouldEvict_onlyCorrectUser() {
        // ARRANGE — akshita (userId=1) is logged in
        mockLoggedInUser("akshita");

        ExpenseRequest request = new ExpenseRequest();
        request.setTitle("Coffee");
        request.setAmount(150.0);
        request.setCategory("Food");
        request.setDate(LocalDate.now());
        request.setDescription("Morning coffee");

        Expense saved = new Expense();
        saved.setId(5L);
        saved.setTitle("Coffee");
        saved.setAmount(150.0);
        when(expenseRepository.save(any(Expense.class))).thenReturn(saved);

        // ACT
        expenseService.addExpense(request);

        // ASSERT — only evict(1) must be called, never evict(anything_else)
        verify(cacheService, times(1)).evict(1L);
        verify(cacheService, never()).evict(argThat(id -> !id.equals(1L)));
    }

}
