package com.fintrack.service;

import com.fintrack.dto.ExpenseDTO;
import com.fintrack.entity.Category;
import com.fintrack.entity.Expense;
import com.fintrack.entity.Profile;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final ProfileService profileService;

    @Transactional
    public ExpenseDTO addExpense(ExpenseDTO expenseDTO){
        Profile profile = profileService.getCurrentProfile();
        Category category = categoryRepository.findByIdAndProfileId(expenseDTO.getCategoryId(), profile.getId())
                .orElseThrow( ()-> new RuntimeException("Category not found"));

        Expense expense = toExpense(expenseDTO, profile, category);
        expense = expenseRepository.save(expense);
        System.out.printf("amount: "+ expense.getAmount());
        System.out.println("Date: "+ expense.getDate());

        return toResponseDTO(expense);
    }

    public List<ExpenseDTO> getCurrentMonthExpense(){
        Profile profile = profileService.getCurrentProfile();
        LocalDate now = LocalDate.now();
        LocalDate start = now.withDayOfMonth(1);
        LocalDate end = now.withDayOfMonth(now.lengthOfMonth());
        List<Expense> expenses = expenseRepository.findByProfileIdAndDateBetween(profile.getId(), start, end);

        return expenses.stream().map(e -> toResponseDTO(e)).toList();
    }

    public List<ExpenseDTO> getTop5LatestExpenses(){
        Profile profile = profileService.getCurrentProfile();
        List<Expense> expenses = expenseRepository.findTop5ByProfileIdOrderByDateDesc(profile.getId());
        return expenses.stream().map(e -> toResponseDTO(e)).toList();
    }

    public BigDecimal getTotalExpense(){
        Profile profile = profileService.getCurrentProfile();
        BigDecimal total = expenseRepository.findTotalExpenseByProfileId(profile.getId());
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<ExpenseDTO> filterExpenses(LocalDate startDate, LocalDate endDate, String keyword, Sort sort){
        Profile profile = profileService.getCurrentProfile();
        List<Expense> expenses = expenseRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(profile.getId(), startDate, endDate, keyword, sort);
        return expenses.stream().map(e -> toResponseDTO(e)).toList();
    }

    public List<ExpenseDTO> getExpensesForUserOnDate(Long profileId, LocalDate date){
        List<Expense> expenses = expenseRepository.findByProfileIdAndDate(profileId, date);
        return expenses.stream().map(e -> toResponseDTO(e)).toList();
    }

    @Transactional
    public void deleteExpense(Long expenseId){
        Profile profile = profileService.getCurrentProfile();
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("expense not found"));

        if (!expense.getProfile().getId().equals(profile.getId())){
            throw new RuntimeException("Unauthorized to delete this expense");
        }

        expenseRepository.delete(expense);
    }

    private Expense toExpense(ExpenseDTO expenseDTO, Profile profile, Category category){
        return Expense.builder()
                .name(expenseDTO.getName())
                .icon(expenseDTO.getIcon())
                .amount(expenseDTO.getAmount())
                .date(expenseDTO.getDate())
                .profile(profile)
                .category(category)
                .build();
    }

    private ExpenseDTO toResponseDTO(Expense expense){
        return ExpenseDTO.builder()
                .categoryName(expense.getCategory() != null? expense.getCategory().getName() : "N/A")
                .categoryId(expense.getCategory() != null ? expense.getCategory().getId() : null )
                .id(expense.getId())
                .name(expense.getName())
                .icon(expense.getIcon())
                .amount(expense.getAmount())
                .date(expense.getDate())
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }
}
