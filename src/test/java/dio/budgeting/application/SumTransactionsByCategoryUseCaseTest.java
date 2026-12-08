package dio.budgeting.application;

import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SumTransactionsByCategoryUseCaseTest {

    @Test
    void should_sumOnlyTheRequestedCategory() {
        var repository = new InMemoryTransactionRepository();
        repository.save(new Transaction("Mercado", 2550, Category.GROCERIES));
        repository.save(new Transaction("Padaria", 1000, Category.GROCERIES));
        repository.save(new Transaction("Remédio", 4000, Category.PHARMA));

        var result = new SumTransactionsByCategoryUseCase(repository).execute(Category.GROCERIES);

        assertThat(result.category()).isEqualTo("GROCERIES");
        assertThat(result.transactionCount()).isEqualTo(2);
        assertThat(result.totalInReais()).isEqualTo(35.50);
    }

    @Test
    void should_returnZero_when_categoryHasNoTransactions() {
        var result = new SumTransactionsByCategoryUseCase(new InMemoryTransactionRepository())
                .execute(Category.AUTO);

        assertThat(result.transactionCount()).isZero();
        assertThat(result.totalInReais()).isZero();
    }

    @Test
    void should_convertCentsToReais() {
        assertThat(TransactionOutput.centsToReais(2550)).isEqualTo(25.50);
        assertThat(TransactionOutput.centsToReais(5)).isEqualTo(0.05);
    }
}
