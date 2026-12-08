package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ListTransactionsByCategoryUseCaseTest {

    @Test
    void should_listOnlyTheRequestedCategory() {
        var repository = new InMemoryTransactionRepository();
        repository.save(new Transaction("Mercado", 2550, Category.GROCERIES));
        repository.save(new Transaction("Remédio", 4000, Category.PHARMA));

        var result = new ListTransactionsByCategoryUseCase(repository).execute(Category.PHARMA);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).description()).isEqualTo("Remédio");
        assertThat(result.get(0).value()).isEqualTo(40.00);
    }
}
