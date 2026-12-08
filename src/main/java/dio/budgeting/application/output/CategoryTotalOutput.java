package dio.budgeting.application.output;

public record CategoryTotalOutput(String category, int transactionCount, double totalInReais) {
}
