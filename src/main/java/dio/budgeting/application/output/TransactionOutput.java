package dio.budgeting.application.output;

import dio.budgeting.domain.Transaction;

import java.math.BigDecimal;

public record TransactionOutput(String id, String description, String category, double value, String createdAt) {
    public static TransactionOutput from(Transaction transaction) {
        return new TransactionOutput(
                transaction.getId().uuid().toString(),
                transaction.getDescription(),
                transaction.getCategory().name(),
                centsToReais(transaction.getAmount()),
                transaction.getCreatedAt() == null ? null : transaction.getCreatedAt().toString());
    }

    public static double centsToReais(long cents) {
        return BigDecimal.valueOf(cents, 2).doubleValue();
    }
}
