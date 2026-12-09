package com.project1.ExpenseTracker.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;

public class MonthlySummaryResponse {
    @NotBlank @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])")
    private String month;
    @NotNull @DecimalMin("0.0")
    private Double totalSpent;
    @NotBlank
    private String topCategory;
    @NotNull @Size(max = 8)
    private List<@NotBlank @Size(max = 400) String> insights;
    @NotNull @Size(max = 8)
    private List<@NotBlank @Size(max = 400) String> suggestions;
    @NotNull
    private Map<@NotBlank String, @NotNull @DecimalMin("0.0") Double> categoryBreakdown;
    @NotNull
    private Boolean aiGenerated;
    @NotBlank
    private String summaryStatus;

    public MonthlySummaryResponse() { }
    public MonthlySummaryResponse(String month, Double totalSpent, String topCategory,
                                  List<String> insights, List<String> suggestions,
                                  Map<String, Double> categoryBreakdown,
                                  Boolean aiGenerated, String summaryStatus) {
        this.month = month; this.totalSpent = totalSpent; this.topCategory = topCategory;
        this.insights = insights; this.suggestions = suggestions;
        this.categoryBreakdown = categoryBreakdown; this.aiGenerated = aiGenerated;
        this.summaryStatus = summaryStatus;
    }
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
    public Double getTotalSpent() { return totalSpent; }
    public void setTotalSpent(Double totalSpent) { this.totalSpent = totalSpent; }
    public String getTopCategory() { return topCategory; }
    public void setTopCategory(String topCategory) { this.topCategory = topCategory; }
    public List<String> getInsights() { return insights; }
    public void setInsights(List<String> insights) { this.insights = insights; }
    public List<String> getSuggestions() { return suggestions; }
    public void setSuggestions(List<String> suggestions) { this.suggestions = suggestions; }
    public Map<String, Double> getCategoryBreakdown() { return categoryBreakdown; }
    public void setCategoryBreakdown(Map<String, Double> categoryBreakdown) { this.categoryBreakdown = categoryBreakdown; }
    public Boolean getAiGenerated() { return aiGenerated; }
    public void setAiGenerated(Boolean aiGenerated) { this.aiGenerated = aiGenerated; }
    public String getSummaryStatus() { return summaryStatus; }
    public void setSummaryStatus(String summaryStatus) { this.summaryStatus = summaryStatus; }
}
