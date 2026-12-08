package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

class InMemoryTransactionRepository implements TransactionRepository {
    private final List<Transaction> store = new ArrayList<>();

    @Override
    public Transaction save(Transaction transaction) {
        store.add(transaction);
        return transaction;
    }

    @Override
    public List<Transaction> findAllByCategory(Category category) {
        return store.stream().filter(t -> t.getCategory() == category).toList();
    }

    @Override
    public List<Transaction> findAllByPeriod(LocalDateTime start, LocalDateTime end) {
        return store.stream()
                .filter(t -> t.getCreatedAt() != null)
                .filter(t -> !t.getCreatedAt().isBefore(start) && t.getCreatedAt().isBefore(end))
                .toList();
    }

    @Override
    public List<Transaction> findRecent() {
        return store.stream()
                .sorted(Comparator.comparing(Transaction::getCreatedAt).reversed())
                .limit(10)
                .toList();
    }
}
