package dio.budgeting.application;

import dio.budgeting.application.output.CategoryTotalOutput;
import dio.budgeting.application.output.MonthlySummaryOutput;
import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.InvalidPeriodException;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.stream.Collectors;

@Service
public class MonthlySummaryUseCase {
    private final TransactionRepository transactionRepository;

    public MonthlySummaryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "monthly-summary",
            description = "Resumo dos gastos de um mês: total geral, quantidade de transações e total por categoria")
    public MonthlySummaryOutput execute(@ToolParam(description = "Mês de 1 a 12") int month,
                                        @ToolParam(description = "Ano com 4 dígitos") int year) {
        if (month < 1 || month > 12) {
            throw new InvalidPeriodException("O mês deve estar entre 1 e 12.");
        }
        if (year < 2000 || year > 2100) {
            throw new InvalidPeriodException("Ano inválido.");
        }

        var yearMonth = YearMonth.of(year, month);
        var start = yearMonth.atDay(1).atStartOfDay();
        var end = yearMonth.plusMonths(1).atDay(1).atStartOfDay();

        var transactions = transactionRepository.findAllByPeriod(start, end);

        var categories = transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getCategory))
                .entrySet().stream()
                .map(entry -> new CategoryTotalOutput(
                        entry.getKey().name(),
                        entry.getValue().size(),
                        TransactionOutput.centsToReais(entry.getValue().stream().mapToLong(Transaction::getAmount).sum())))
                .sorted(Comparator.comparingDouble(CategoryTotalOutput::totalInReais).reversed())
                .toList();

        long totalCents = transactions.stream().mapToLong(Transaction::getAmount).sum();

        return new MonthlySummaryOutput(month, year, TransactionOutput.centsToReais(totalCents),
                transactions.size(), categories);
    }
}
