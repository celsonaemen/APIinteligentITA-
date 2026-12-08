package dio.budgeting.domain;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository {
    Transaction save(Transaction transaction);

    List<Transaction> findAllByCategory(Category category);

    List<Transaction> findAllByPeriod(LocalDateTime start, LocalDateTime end);

    List<Transaction> findRecent();
}
