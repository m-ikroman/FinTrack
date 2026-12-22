package com.fintrack.controller;

import com.fintrack.dto.ExpenseDTO;
import com.fintrack.dto.FilterDTO;
import com.fintrack.dto.IncomeDTO;
import com.fintrack.service.ExpenseService;
import com.fintrack.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.cglib.core.Local;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/filter")
public class FilterController {
    private final ExpenseService expenseService;
    private final IncomeService incomeService;

    @PostMapping
    public ResponseEntity<?> filterTransactions(@RequestBody FilterDTO filterRequest){
        LocalDate startDate = filterRequest.getStartDate() != null ? filterRequest.getStartDate() : LocalDate.MIN;
        LocalDate endDate = filterRequest.getEndDate() != null ? filterRequest.getEndDate() : LocalDate.now();
        String keyword = filterRequest.getKeyword() != null ? filterRequest.getKeyword() : "";
        String sortField = filterRequest.getSortField() != null ? filterRequest.getSortField() : "date";
        Sort.Direction direction = "desc".equalsIgnoreCase(filterRequest.getSortOrder()) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, sortField);

        if ("income".equals(filterRequest.getType())){
            List<IncomeDTO> incomes = incomeService.filterIncomes(startDate, endDate, keyword, sort);
            return ResponseEntity.ok(incomes);
        } else if("expense".equalsIgnoreCase(filterRequest.getType())){
            List<ExpenseDTO> expenses = expenseService.filterExpenses(startDate, endDate, keyword, sort);
            return ResponseEntity.ok(expenses);
        } else {
            return ResponseEntity.badRequest().body("Invalid type: Must  be 'income' of 'expense' ");
        }
    }
}
