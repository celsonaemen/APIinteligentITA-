package dio.budgeting.application.output;

import java.util.List;

public record MonthlySummaryOutput(int month, int year, double total, int transactionCount,
                                   List<CategoryTotalOutput> categories) {
}
