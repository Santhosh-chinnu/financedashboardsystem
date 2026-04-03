package demo.finance.dashboard.system.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
public class DashboardSummaryDTO {
    private Double totalIncome;
    private Double totalExpenses;
    private Double netBalance;
    private Map<String, Double> incomeByCategory;
    private Map<String, Double> expenseByCategory;
    private Integer totalTransactions;
    private MonthlyTrend monthlyTrend;

    @Data
    @Builder
    public static class MonthlyTrend {
        private Map<String, Double> incomeTrend;
        private Map<String, Double> expenseTrend;
    }
}