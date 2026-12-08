package dio.budgeting.application;

import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListRecentTransactionsUseCase {
    private final TransactionRepository transactionRepository;

    public ListRecentTransactionsUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "list-recent-transactions", description = "Lista as 10 transações mais recentes")
    public List<TransactionOutput> execute() {
        return transactionRepository.findRecent().stream().map(TransactionOutput::from).toList();
    }
}
