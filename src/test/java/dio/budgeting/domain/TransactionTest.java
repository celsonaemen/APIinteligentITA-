package dio.budgeting.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionTest {

    @Test
    void should_createTransaction_when_dataIsValid() {
        var transaction = new Transaction("  Mercado  ", 2550, Category.GROCERIES);

        assertThat(transaction.getId()).isNotNull();
        assertThat(transaction.getDescription()).isEqualTo("Mercado");
        assertThat(transaction.getAmount()).isEqualTo(2550);
        assertThat(transaction.getCategory()).isEqualTo(Category.GROCERIES);
        assertThat(transaction.getCreatedAt()).isNotNull();
    }

    @Test
    void should_throw_when_amountIsZeroOrNegative() {
        assertThatThrownBy(() -> new Transaction("Mercado", 0, Category.GROCERIES))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageContaining("maior que zero");
        assertThatThrownBy(() -> new Transaction("Mercado", -100, Category.GROCERIES))
                .isInstanceOf(InvalidTransactionException.class);
    }

    @Test
    void should_throw_when_descriptionIsBlank() {
        assertThatThrownBy(() -> new Transaction("   ", 1000, Category.PHARMA))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageContaining("descrição");
        assertThatThrownBy(() -> new Transaction(null, 1000, Category.PHARMA))
                .isInstanceOf(InvalidTransactionException.class);
    }

    @Test
    void should_throw_when_categoryIsNull() {
        assertThatThrownBy(() -> new Transaction("Farmácia", 1000, null))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageContaining("categoria");
    }
}
