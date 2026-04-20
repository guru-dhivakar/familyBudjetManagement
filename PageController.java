package Family.Budget.Management.exmaple.Family.Budget.Management;

import java.time.LocalDate;
import java.time.Month;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PageController {

    @Autowired
    private FamilyRepo familyRepo;

    @Autowired
    private IncomeRepo incomeRepo;

    @Autowired
    private ExpenseRepo expenseRepo;

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) Integer incomeId,
            @RequestParam(required = false) Integer expenseId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) String message,
            Model model) {

        Family family = getOrCreateFamily();
        List<Income> incomes = incomeRepo.findAll().stream()
                .sorted(Comparator.comparing(Income::getDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
        List<Expense> expenses = expenseRepo.findAll().stream()
                .sorted(Comparator.comparing(Expense::getDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        List<Expense> filteredExpenses = expenses.stream()
                .filter(expense -> category == null || category.isBlank()
                        || expense.getCategory() != null
                        && expense.getCategory().equalsIgnoreCase(category))
                .filter(expense -> month == null
                        || expense.getDate() != null && expense.getDate().getMonthValue() == month)
                .toList();

        double totalIncome = incomes.stream().mapToDouble(Income::getAmount).sum();
        double totalExpense = expenses.stream().mapToDouble(Expense::getAmount).sum();
        double balance = totalIncome - totalExpense;
        double currentMonthExpense = expenses.stream()
                .filter(expense -> expense.getDate() != null
                        && expense.getDate().getMonthValue() == LocalDate.now().getMonthValue()
                        && expense.getDate().getYear() == LocalDate.now().getYear())
                .mapToDouble(Expense::getAmount)
                .sum();

        Income formIncome = incomeId == null
                ? createDefaultIncome()
                : incomeRepo.findById(incomeId).orElseGet(() -> createDefaultIncome());
        Expense formExpense = expenseId == null
                ? createDefaultExpense()
                : expenseRepo.findById(expenseId).orElseGet(() -> createDefaultExpense());

        String warningMessage = currentMonthExpense > family.getMonthlyLimit()
                ? "Warning: Current month expense exceeded the monthly limit."
                : null;

        model.addAttribute("family", family);
        model.addAttribute("formIncome", formIncome);
        model.addAttribute("formExpense", formExpense);
        model.addAttribute("incomes", incomes);
        model.addAttribute("expenses", filteredExpenses);
        model.addAttribute("expenseCategories", expenses.stream()
                .map(Expense::getCategory)
                .filter(value -> value != null && !value.isBlank())
                .distinct()
                .sorted()
                .toList());
        model.addAttribute("months", Month.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedMonth", month);
        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("totalExpense", totalExpense);
        model.addAttribute("balance", balance);
        model.addAttribute("currentMonthExpense", currentMonthExpense);
        model.addAttribute("message", message);
        model.addAttribute("warningMessage", warningMessage);
        return "index";
    }

    @PostMapping("/income/save")
    public String saveIncome(
            @RequestParam(required = false) Integer id,
            @RequestParam String source,
            @RequestParam double amount,
            @RequestParam LocalDate date) {

        Income income = new Income();
        income.setId(id);
        income.setSource(source);
        income.setAmount(amount);
        income.setDate(date);
        incomeRepo.save(income);
        return "redirect:/?message=Income saved successfully";
    }

    @GetMapping("/income/edit/{id}")
    public String editIncome(@PathVariable Integer id) {
        return "redirect:/?incomeId=" + id;
    }

    @PostMapping("/income/delete/{id}")
    public String deleteIncome(@PathVariable Integer id) {
        incomeRepo.deleteById(id);
        return "redirect:/?message=Income deleted successfully";
    }

    @PostMapping("/expense/save")
    public String saveExpense(
            @RequestParam(required = false) Integer id,
            @RequestParam String category,
            @RequestParam double amount,
            @RequestParam LocalDate date) {

        Expense expense = new Expense();
        expense.setId(id);
        expense.setCategory(category);
        expense.setAmount(amount);
        expense.setDate(date);
        expenseRepo.save(expense);
        return "redirect:/?message=Expense saved successfully";
    }

    @GetMapping("/expense/edit/{id}")
    public String editExpense(@PathVariable Integer id) {
        return "redirect:/?expenseId=" + id;
    }

    @PostMapping("/expense/delete/{id}")
    public String deleteExpense(@PathVariable Integer id) {
        expenseRepo.deleteById(id);
        return "redirect:/?message=Expense deleted successfully";
    }

    @PostMapping("/budget-limit")
    public String saveBudgetLimit(
            @RequestParam Integer id,
            @RequestParam String familyName,
            @RequestParam double monthlyLimit) {
        Family family = new Family();
        family.setId(id);
        family.setFamilyName(familyName);
        family.setMonthlyLimit(monthlyLimit);
        familyRepo.save(family);
        return "redirect:/?message=Monthly limit updated successfully";
    }

    private Family getOrCreateFamily() {
        return familyRepo.findAll().stream().findFirst().orElseGet(() -> {
            Family family = new Family();
            family.setFamilyName("My Family");
            family.setMonthlyLimit(20000);
            return familyRepo.save(family);
        });
    }

    private Income createDefaultIncome() {
        Income income = new Income();
        income.setDate(LocalDate.now());
        return income;
    }

    private Expense createDefaultExpense() {
        Expense expense = new Expense();
        expense.setDate(LocalDate.now());
        return expense;
    }
}
