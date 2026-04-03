package demo.finance.dashboard.system.service;

import demo.finance.dashboard.system.dto.DashboardSummaryDTO;
import demo.finance.dashboard.system.models.User;
import demo.finance.dashboard.system.models.enums.RecordType;
import demo.finance.dashboard.system.repository.FinancialRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private FinancialRecordRepository financialRecordRepository;

    @Autowired
    private UserService userService;

    public DashboardSummaryDTO getDashboardSummary(Long userId) {
        User user = userService.findById(userId);
        LocalDate startDate = LocalDate.now().withDayOfMonth(1);
        LocalDate endDate = LocalDate.now();

        Double totalIncome = financialRecordRepository.sumByUserAndTypeAndDateBetween(user, RecordType.INCOME, startDate, endDate);
        Double totalExpenses = financialRecordRepository.sumByUserAndTypeAndDateBetween(user, RecordType.EXPENSE, startDate, endDate);

        totalIncome = totalIncome != null ? totalIncome : 0.0;
        totalExpenses = totalExpenses != null ? totalExpenses : 0.0;

        Map<String, Double> incomeByCategory = getCategoryTotals(user, RecordType.INCOME);
        Map<String, Double> expenseByCategory = getCategoryTotals(user, RecordType.EXPENSE);

        Long totalTransactions = (long) financialRecordRepository.findByUserOrderByDateDesc(user).size();

        DashboardSummaryDTO.MonthlyTrend monthlyTrend = calculateMonthlyTrend(user);

        return DashboardSummaryDTO.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(totalIncome - totalExpenses)
                .incomeByCategory(incomeByCategory)
                .expenseByCategory(expenseByCategory)
                .totalTransactions(totalTransactions.intValue())
                .monthlyTrend(monthlyTrend)
                .build();
    }

    private Map<String, Double> getCategoryTotals(User user, RecordType type) {
        List<Object[]> results = financialRecordRepository.getCategoryWiseTotals(user, type);
        Map<String, Double> categoryTotals = new HashMap<>();

        for (Object[] result : results) {
            String category = (String) result[0];
            Double total = (Double) result[1];
            categoryTotals.put(category, total);
        }

        return categoryTotals;
    }

    private DashboardSummaryDTO.MonthlyTrend calculateMonthlyTrend(User user) {
        Map<String, Double> incomeTrend = new HashMap<>();
        Map<String, Double> expenseTrend = new HashMap<>();

        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        for (int i = 0; i < 6; i++) {
            LocalDate monthStart = currentDate.minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());
            String monthKey = monthStart.format(formatter);

            Double monthlyIncome = financialRecordRepository.sumByUserAndTypeAndDateBetween(user, RecordType.INCOME, monthStart, monthEnd);
            Double monthlyExpense = financialRecordRepository.sumByUserAndTypeAndDateBetween(user, RecordType.EXPENSE, monthStart, monthEnd);

            incomeTrend.put(monthKey, monthlyIncome != null ? monthlyIncome : 0.0);
            expenseTrend.put(monthKey, monthlyExpense != null ? monthlyExpense : 0.0);
        }

        return DashboardSummaryDTO.MonthlyTrend.builder()
                .incomeTrend(incomeTrend)
                .expenseTrend(expenseTrend)
                .build();
    }
}