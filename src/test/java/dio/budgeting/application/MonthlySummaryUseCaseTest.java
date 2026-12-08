package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.InvalidPeriodException;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MonthlySummaryUseCaseTest {
    private InMemoryTransactionRepository repository;
    private MonthlySummaryUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTransactionRepository();
        useCase = new MonthlySummaryUseCase(repository);

        save("Mercado", 10000, Category.GROCERIES, LocalDateTime.of(2026, 12, 1, 0, 0));
        save("Feira", 5000, Category.GROCERIES, LocalDateTime.of(2026, 12, 15, 10, 30));
        save("Cinema", 8000, Category.LEISURE, LocalDateTime.of(2026, 12, 31, 23, 59));
        save("Remédio", 3000, Category.PHARMA, LocalDateTime.of(2026, 11, 30, 23, 59));
        save("Gasolina", 20000, Category.AUTO, LocalDateTime.of(2027, 1, 1, 0, 0));
    }

    private void save(String description, long amount, Category category, LocalDateTime createdAt) {
        repository.save(new Transaction(new TransactionId(), description, amount, category, createdAt));
    }

    @Test
    void should_sumOnlyTransactionsOfTheMonth() {
        var summary = useCase.execute(12, 2026);

        assertThat(summary.transactionCount()).isEqualTo(3);
        assertThat(summary.total()).isEqualTo(230.00);
    }

    @Test
    void should_groupByCategory_orderedByHighestTotal() {
        var summary = useCase.execute(12, 2026);

        assertThat(summary.categories()).hasSize(2);
        assertThat(summary.categories().get(0).category()).isEqualTo("GROCERIES");
        assertThat(summary.categories().get(0).totalInReais()).isEqualTo(150.00);
        assertThat(summary.categories().get(1).category()).isEqualTo("LEISURE");
    }

    @Test
    void should_returnEmptySummary_when_monthHasNoTransactions() {
        var summary = useCase.execute(2, 2026);

        assertThat(summary.transactionCount()).isZero();
        assertThat(summary.total()).isZero();
        assertThat(summary.categories()).isEmpty();
    }

    @Test
    void should_throw_when_monthIsInvalid() {
        assertThatThrownBy(() -> useCase.execute(13, 2026)).isInstanceOf(InvalidPeriodException.class);
        assertThatThrownBy(() -> useCase.execute(0, 2026)).isInstanceOf(InvalidPeriodException.class);
    }
}
