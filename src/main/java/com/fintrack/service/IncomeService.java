package com.fintrack.service;

import com.fintrack.dto.ExpenseDTO;
import com.fintrack.dto.IncomeDTO;
import com.fintrack.entity.Category;
import com.fintrack.entity.Expense;
import com.fintrack.entity.Income;
import com.fintrack.entity.Profile;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.ExpenseRepository;
import com.fintrack.repository.IncomeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final CategoryRepository categoryRepository;
    private final ProfileService profileService;

    @Transactional
    public IncomeDTO addIncome(IncomeDTO incomeDTO){
        Profile profile = profileService.getCurrentProfile();
        Category category = categoryRepository.findByIdAndProfileId(incomeDTO.getCategoryId(), profile.getId())
                .orElseThrow( ()-> new RuntimeException("Category not found"));

        Income income = toIncome(incomeDTO, profile, category);
        income = incomeRepository.save(income);

        return toResponseDTO(income);
    }

    public List<IncomeDTO> getCurrentMonthIncome(){
        Profile profile = profileService.getCurrentProfile();
        LocalDate now = LocalDate.now();
        LocalDate start = now.withDayOfMonth(1);
        LocalDate end = now.withDayOfMonth(now.lengthOfMonth());
        List<Income> incomes = incomeRepository.findByProfileIdAndDateBetween(profile.getId(), start, end);

        return incomes.stream().map(e -> toResponseDTO(e)).toList();
    }

    public List<IncomeDTO> getTop5LatestIncomes(){
        Profile profile = profileService.getCurrentProfile();
        List<Income> incomes = incomeRepository.findTop5ByProfileIdOrderByDateDesc(profile.getId());
        return incomes.stream().map(e -> toResponseDTO(e)).toList();
    }

    public BigDecimal getTotalIncome(){
        Profile profile = profileService.getCurrentProfile();
        BigDecimal total = incomeRepository.findTotalIncomeByProfileId(profile.getId());
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<IncomeDTO> filterIncomes(LocalDate startDate, LocalDate endDate, String keyword, Sort sort){
        Profile profile = profileService.getCurrentProfile();
        List<Income> incomes = incomeRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(profile.getId(), startDate, endDate, keyword, sort);
        return incomes.stream().map(e -> toResponseDTO(e)).toList();
    }

    @Transactional
    public void deleteIncome(Long incomeId){
        Profile profile = profileService.getCurrentProfile();
        Income income = incomeRepository.findById(incomeId)
                .orElseThrow(() -> new RuntimeException("income not found"));
        if (!income.getProfile().getId().equals(profile.getId())){
            throw new RuntimeException("Unauthorized to delete this income");
        }

        incomeRepository.delete(income);
    }

    private Income toIncome(IncomeDTO incomeDTO, Profile profile, Category category){
        return Income.builder()
                .name(incomeDTO.getName())
                .icon(incomeDTO.getIcon())
                .amount(incomeDTO.getAmount())
                .date(incomeDTO.getDate())
                .profile(profile)
                .category(category)
                .build();
    }

    private IncomeDTO toResponseDTO(Income income){
        return IncomeDTO.builder()
                .categoryId(income.getCategory() != null ? income.getCategory().getId() : null )
                .categoryName(income.getCategory() != null ? income.getCategory().getName() : "N/A")
                .id(income.getId())
                .name(income.getName())
                .icon(income.getIcon())
                .amount(income.getAmount())
                .date(income.getDate())
                .createdAt(income.getCreatedAt())
                .updatedAt(income.getUpdatedAt())
                .build();
    }
}
