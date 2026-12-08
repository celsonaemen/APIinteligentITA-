package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.InvalidTransactionException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PersistTransactionUseCaseTest {

    @Test
    void should_saveTransaction_andReturnValueInReais() {
        var repository = new InMemoryTransactionRepository();
        var useCase = new PersistTransactionUseCase(repository);

        var output = useCase.execute(new PersistTransactionInput("Mercado", 2550, Category.GROCERIES));

        assertThat(output.id()).isNotBlank();
        assertThat(output.description()).isEqualTo("Mercado");
        assertThat(output.category()).isEqualTo("GROCERIES");
        assertThat(output.value()).isEqualTo(25.50);
        assertThat(output.createdAt()).isNotNull();
        assertThat(repository.findAllByCategory(Category.GROCERIES)).hasSize(1);
    }

    @Test
    void should_notSave_when_inputIsInvalid() {
        var repository = new InMemoryTransactionRepository();
        var useCase = new PersistTransactionUseCase(repository);

        assertThatThrownBy(() -> useCase.execute(new PersistTransactionInput("Mercado", 0, Category.GROCERIES)))
                .isInstanceOf(InvalidTransactionException.class);
        assertThat(repository.findAllByCategory(Category.GROCERIES)).isEmpty();
    }
}
