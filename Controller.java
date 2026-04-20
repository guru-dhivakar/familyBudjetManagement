package Family.Budget.Management.exmaple.Family.Budget.Management;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class Controller {

    @Autowired
    private IncomeRepo incomeRepo;

    @Autowired
    private ExpenseRepo expenseRepo;

    @PostMapping("/income")
    public String addIncome(@RequestBody Income income) {
        incomeRepo.save(income);
        return "Income added successfully";
    }

    @GetMapping("/income")
    public List<Income> viewAllIncome() {
        return incomeRepo.findAll();
    }

    @GetMapping("/income/{id}")
    public Income viewOneIncome(@PathVariable Integer id) {
        return incomeRepo.findById(id).orElse(null);
    }

    @PutMapping("/income/{id}")
    public String updateIncome(@PathVariable Integer id, @RequestBody Income income) {
        income.setId(id);
        incomeRepo.save(income);
        return "Income updated";
    }

    @DeleteMapping("/income/{id}")
    public String deleteIncome(@PathVariable Integer id) {
        incomeRepo.deleteById(id);
        return "Income deleted";
    }

    @PostMapping("/expense")
    public String addExpense(@RequestBody Expense expense) {
        expenseRepo.save(expense);
        return "Expense added successfully";
    }

    @GetMapping("/expense")
    public List<Expense> viewAllExpense(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer month) {
        return expenseRepo.findAll().stream()
                .filter(expense -> category == null || category.isBlank()
                        || expense.getCategory() != null
                        && expense.getCategory().equalsIgnoreCase(category))
                .filter(expense -> month == null
                        || expense.getDate() != null && expense.getDate().getMonthValue() == month)
                .toList();
    }

    @GetMapping("/expense/{id}")
    public Expense viewOneExpense(@PathVariable Integer id) {
        return expenseRepo.findById(id).orElse(null);
    }

    @PutMapping("/expense/{id}")
    public String updateExpense(@PathVariable Integer id, @RequestBody Expense expense) {
        expense.setId(id);
        expenseRepo.save(expense);
        return "Expense updated";
    }

    @DeleteMapping("/expense/{id}")
    public String deleteExpense(@PathVariable Integer id) {
        expenseRepo.deleteById(id);
        return "Expense deleted";
    }
}
