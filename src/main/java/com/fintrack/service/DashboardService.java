package com.fintrack.service;

import com.fintrack.dto.ExpenseDTO;
import com.fintrack.dto.IncomeDTO;
import com.fintrack.dto.RecentTransactionDTO;
import com.fintrack.entity.Profile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ExpenseService expenseService;
    private final IncomeService incomeService;
    private final ProfileService profileService;

    public Map<String, Object> getDashboard(){
        Profile profile = profileService.getCurrentProfile();
        Map<String, Object> response = new LinkedHashMap<>();
        List<IncomeDTO> incomes = incomeService.getTop5LatestIncomes();
        List<ExpenseDTO> expenses = expenseService.getTop5LatestExpenses();

        Stream<RecentTransactionDTO> incomeStream = incomes.stream().map( income -> RecentTransactionDTO.builder()
                .id(income.getId())
                .profileId(profile.getId())
                .icon(income.getIcon())
                .name(income.getName())
                .amount(income.getAmount())
                .date(income.getDate())
                .type("Incomes")
                .createdAt(income.getCreatedAt())
                .updatedAt(income.getUpdatedAt())
                .build()
        );

        Stream<RecentTransactionDTO> expenseStream = expenses.stream().map( expense -> RecentTransactionDTO.builder()
                .id(expense.getId())
                .profileId(profile.getId())
                .icon(expense.getIcon())
                .name(expense.getName())
                .amount(expense.getAmount())
                .date(expense.getDate())
                .type("Expenses")
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build()
        );

        List<RecentTransactionDTO> recentTransactions = Stream.concat(incomeStream, expenseStream)
                .sorted((a,b) -> {
                    int cmp = b.getDate().compareTo(a.getDate());
                    if (cmp == 0 && a.getCreatedAt() != null && b.getCreatedAt() != null){
                        return b.getCreatedAt().compareTo(a.getCreatedAt());
                    }
                    return cmp;
                })
                .toList();

        response.put("totalBalance", incomeService.getTotalIncome().subtract(expenseService.getTotalExpense()));
        response.put("totalIncome", incomeService.getTotalIncome());
        response.put("totalExpense", expenseService.getTotalExpense());
        response.put("recent5Incomes", incomes);
        response.put("recent5Expenses", expenses);
        response.put("RecentTransaction",recentTransactions);

        return response;

    }
}
