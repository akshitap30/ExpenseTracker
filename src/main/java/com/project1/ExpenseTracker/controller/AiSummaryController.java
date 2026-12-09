package com.project1.ExpenseTracker.controller;

import com.project1.ExpenseTracker.dto.MonthlySummaryResponse;
import com.project1.ExpenseTracker.service.AiSummaryService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/ai")
@SecurityRequirement(name = "bearerAuth")
public class AiSummaryController {
    private final AiSummaryService service;
    public AiSummaryController(AiSummaryService service) { this.service = service; }
    @GetMapping("/monthly-summary")
    public MonthlySummaryResponse getMonthlySummary(
            @RequestParam @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "month must use YYYY-MM format") String month) {
        return service.summarize(month);
    }
}
