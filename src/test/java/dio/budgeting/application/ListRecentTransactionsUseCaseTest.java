package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ListRecentTransactionsUseCaseTest {

    @Test
    void should_returnNewestFirst_andLimitToTen() {
        var repository = new InMemoryTransactionRepository();
        for (int i = 1; i <= 12; i++) {
            repository.save(new Transaction(new TransactionId(), "Gasto " + i, i * 100L,
                    Category.OTHER, LocalDateTime.of(2026, 12, i, 12, 0)));
        }

        var result = new ListRecentTransactionsUseCase(repository).execute();

        assertThat(result).hasSize(10);
        assertThat(result.get(0).description()).isEqualTo("Gasto 12");
        assertThat(result.get(9).description()).isEqualTo("Gasto 3");
    }
}
