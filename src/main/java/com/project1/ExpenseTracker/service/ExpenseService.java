package com.project1.ExpenseTracker.service;

import com.project1.ExpenseTracker.dto.ExpenseRequest;
import com.project1.ExpenseTracker.dto.ExpenseResponse;
import com.project1.ExpenseTracker.dto.ExpenseSummaryResponse;
import com.project1.ExpenseTracker.entity.Expense;
import com.project1.ExpenseTracker.entity.User;
import com.project1.ExpenseTracker.exception.ResourceNotFoundException;
import com.project1.ExpenseTracker.repository.ExpenseRepository;
import com.project1.ExpenseTracker.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;


@Service
public class ExpenseService {
    private static final Logger logger =
            LoggerFactory.getLogger(ExpenseService.class);

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final ExpenseSummaryCacheService cacheService;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            UserRepository userRepository,
            FileStorageService fileStorageService,
            ExpenseSummaryCacheService cacheService) {

        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.cacheService = cacheService;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private User getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository
                .findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ExpenseResponse mapToResponse(Expense expense) {
        ExpenseResponse response = new ExpenseResponse();
        response.setId(expense.getId());
        response.setTitle(expense.getTitle());
        response.setAmount(expense.getAmount());
        response.setCategory(expense.getCategory());
        response.setDate(expense.getDate());
        response.setDescription(expense.getDescription());
        response.setReceiptPath(expense.getReceiptPath());
        return response;
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    /**
     * Creates a new expense and invalidates the user's cached summary so the
     * next call to {@link #getExpenseSummary()} reflects the new total.
     */
    public ExpenseResponse addExpense(ExpenseRequest request) {
        User user = getCurrentUser();
        logger.info("Creating expense for user: {}", user.getUsername());

        Expense expense = new Expense();
        expense.setTitle(request.getTitle());
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setDate(request.getDate());
        expense.setDescription(request.getDescription());
        expense.setUser(user);

        logger.debug("Expense Title: {}", request.getTitle());
        Expense savedExpense = expenseRepository.save(expense);
        logger.info("Expense created successfully with id: {}", savedExpense.getId());

        // Invalidate cached summary — user's totals have changed.
        cacheService.evict(user.getId());

        return mapToResponse(savedExpense);
    }

    public List<ExpenseResponse> getAllExpenses() {
        User user = getCurrentUser();
        List<Expense> expenses = expenseRepository.findByUser(user);
        return expenses.stream().map(this::mapToResponse).toList();
    }

    public ExpenseResponse getExpenseById(Long id) {
        User user = getCurrentUser();
        Expense expense = expenseRepository
                .findByIdAndUser(id, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Expense not found with id : " + id));
        return mapToResponse(expense);
    }

    /**
     * Updates an existing expense and invalidates the user's cached summary.
     */
    public ExpenseResponse updateExpense(Long id, ExpenseRequest request) {
        logger.info("Updating expense id {}", id);
        User user = getCurrentUser();

        Expense expense = expenseRepository
                .findByIdAndUser(id, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Expense not found with id : " + id));

        expense.setTitle(request.getTitle());
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setDate(request.getDate());
        expense.setDescription(request.getDescription());

        Expense updatedExpense = expenseRepository.save(expense);
        logger.info("Expense {} updated successfully", id);

        // Invalidate cached summary — amount may have changed.
        cacheService.evict(user.getId());

        return mapToResponse(updatedExpense);
    }

    /**
     * Deletes an expense and invalidates the user's cached summary.
     */
    public void deleteExpense(Long id) {
        logger.info("Deleting expense id {}", id);
        User user = getCurrentUser();

        Expense expense = expenseRepository
                .findByIdAndUser(id, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Expense not found with id : " + id));

        expenseRepository.delete(expense);
        logger.info("Expense {} deleted successfully", id);

        // Invalidate cached summary — count and total have changed.
        cacheService.evict(user.getId());
    }

    // ── Search / Filter / Pagination ──────────────────────────────────────────

    public List<ExpenseResponse> searchExpenses(String title) {
        logger.info("Searching expenses with title {}", title);
        User user = getCurrentUser();
        return expenseRepository
                .findByTitleContainingIgnoreCaseAndUser(title, user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<ExpenseResponse> getExpensesByCategory(String category) {
        logger.info("Filtering expenses by category {}", category);
        User user = getCurrentUser();
        return expenseRepository
                .findByCategoryAndUser(category, user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public Page<ExpenseResponse> getExpenses(int page, int size) {
        logger.info("Fetching page {} with size {}", page, size);
        User user = getCurrentUser();
        Pageable pageable = PageRequest.of(page, size);
        return expenseRepository.findByUser(user, pageable).map(this::mapToResponse);
    }

    // ── Receipts ──────────────────────────────────────────────────────────────

    public ExpenseResponse uploadReceipt(Long expenseId, MultipartFile file) {
        User user = getCurrentUser();
        logger.info("Uploading receipt for expense {} by user {}", expenseId, user.getUsername());

        Expense expense = expenseRepository
                .findByIdAndUser(expenseId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Expense not found with id : " + expenseId));

        String filePath = fileStorageService.storeFile(file);
        expense.setReceiptPath(filePath);
        Expense savedExpense = expenseRepository.save(expense);
        logger.info("Receipt uploaded successfully for expense {}", expenseId);

        return mapToResponse(savedExpense);
    }

    public ResponseEntity<Resource> downloadReceipt(Long expenseId) {
        User user = getCurrentUser();
        logger.info("Downloading receipt for expense {} by user {}", expenseId, user.getUsername());

        Expense expense = expenseRepository
                .findByIdAndUser(expenseId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Expense not found with id : " + expenseId));

        if (expense.getReceiptPath() == null || expense.getReceiptPath().isBlank()) {
            throw new ResourceNotFoundException("No receipt found for expense : " + expenseId);
        }

        Path filePath = fileStorageService.loadFile(expense.getReceiptPath());
        Resource resource = new FileSystemResource(filePath);

        String contentType;
        try {
            contentType = Files.probeContentType(filePath);
        } catch (Exception e) {
            contentType = null;
        }
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        logger.info("Receipt downloaded successfully for expense {}", expenseId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filePath.getFileName() + "\"")
                .body(resource);
    }

    // ── Summary (cache-aside) ─────────────────────────────────────────────────

    /**
     * Returns the expense summary for the currently authenticated user.
     *
     * <p><b>Cache-aside flow:</b>
     * <ol>
     *   <li>Try Redis — if HIT, return immediately.</li>
     *   <li>On MISS (or Redis unavailable), query PostgreSQL.</li>
     *   <li>Store result in Redis (skipped silently if Redis is down).</li>
     *   <li>Return result.</li>
     * </ol>
     *
     * Redis failure never causes this method to throw — it falls back to
     * PostgreSQL transparently.
     */
    public ExpenseSummaryResponse getExpenseSummary() {
        User user = getCurrentUser();
        Long userId = user.getId();

        logger.info("Fetching expense summary for user: {}", user.getUsername());

        // 1 — Check Redis cache
        ExpenseSummaryResponse cached = cacheService.get(userId);
        if (cached != null) {
            logger.debug("Returning cached summary for userId: {}", userId);
            return cached;
        }

        // 2 — Cache miss → query PostgreSQL
        logger.debug("Cache miss — querying PostgreSQL for userId: {}", userId);
        ExpenseSummaryResponse summary = cacheService.computeFromDb(userId);

        // 3 — Populate cache (failure is handled inside cacheService.put)
        cacheService.put(userId, summary);

        return summary;
    }
}
