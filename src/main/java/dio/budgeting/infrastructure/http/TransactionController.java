package dio.budgeting.infrastructure.http;

import dio.budgeting.application.ListRecentTransactionsUseCase;
import dio.budgeting.application.ListTransactionsByCategoryUseCase;
import dio.budgeting.application.MonthlySummaryUseCase;
import dio.budgeting.application.PersistTransactionUseCase;
import dio.budgeting.application.SumTransactionsByCategoryUseCase;
import dio.budgeting.application.output.CategoryTotalOutput;
import dio.budgeting.application.output.MonthlySummaryOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.infrastructure.http.request.TransactionRequest;
import dio.budgeting.infrastructure.http.response.TransactionResponse;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {
    private final PersistTransactionUseCase persistTransactionUseCase;
    private final ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase;
    private final SumTransactionsByCategoryUseCase sumTransactionsByCategoryUseCase;
    private final MonthlySummaryUseCase monthlySummaryUseCase;
    private final ListRecentTransactionsUseCase listRecentTransactionsUseCase;

    private final TranscriptionModel transcriptionModel;
    private final ChatClient chatClient;
    private final TextToSpeechModel textToSpeechModel;

    public TransactionController(PersistTransactionUseCase persistTransactionUseCase,
                                 ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase,
                                 SumTransactionsByCategoryUseCase sumTransactionsByCategoryUseCase,
                                 MonthlySummaryUseCase monthlySummaryUseCase,
                                 ListRecentTransactionsUseCase listRecentTransactionsUseCase,
                                 TranscriptionModel transcriptionModel,
                                 @Value("classpath:prompts/system-message.st") Resource systemPrompt,
                                 ChatClient.Builder chatClientBuilder,
                                 TextToSpeechModel textToSpeechModel) throws IOException {
        this.persistTransactionUseCase = persistTransactionUseCase;
        this.listTransactionsByCategoryUseCase = listTransactionsByCategoryUseCase;
        this.sumTransactionsByCategoryUseCase = sumTransactionsByCategoryUseCase;
        this.monthlySummaryUseCase = monthlySummaryUseCase;
        this.listRecentTransactionsUseCase = listRecentTransactionsUseCase;
        this.transcriptionModel = transcriptionModel;
        this.chatClient = chatClientBuilder
                .defaultSystem(systemPrompt.getContentAsString(StandardCharsets.UTF_8))
                .defaultTools(persistTransactionUseCase,
                        listTransactionsByCategoryUseCase,
                        sumTransactionsByCategoryUseCase,
                        monthlySummaryUseCase,
                        listRecentTransactionsUseCase)
                .build();
        this.textToSpeechModel = textToSpeechModel;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(@RequestBody TransactionRequest request) {
        var transaction = persistTransactionUseCase.execute(request.toInput());
        return TransactionResponse.from(transaction);
    }

    @GetMapping("/recent")
    public List<TransactionResponse> readRecentTransactions() {
        return listRecentTransactionsUseCase.execute().stream().map(TransactionResponse::from).toList();
    }

    @GetMapping("/summary")
    public MonthlySummaryOutput readMonthlySummary(@RequestParam(required = false) Integer month,
                                                   @RequestParam(required = false) Integer year) {
        var now = YearMonth.now();
        return monthlySummaryUseCase.execute(
                month != null ? month : now.getMonthValue(),
                year != null ? year : now.getYear());
    }

    @GetMapping("/{category}")
    public List<TransactionResponse> readTransactions(@PathVariable Category category) {
        return listTransactionsByCategoryUseCase.execute(category).stream().map(TransactionResponse::from).toList();
    }

    @GetMapping("/{category}/total")
    public CategoryTotalOutput readCategoryTotal(@PathVariable Category category) {
        return sumTransactionsByCategoryUseCase.execute(category);
    }

    @PostMapping(value = "/ai", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "audio/mp3")
    ResponseEntity<Resource> transcribe(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie um arquivo de áudio.");
        }

        var transcription = transcriptionModel.transcribe(file.getResource());
        var userMessage = "Hoje é " + LocalDate.now() + ". " + transcription;
        var result = chatClient.prompt().user(userMessage).call().content();

        byte[] audio = textToSpeechModel.call(result);
        var resource = new ByteArrayResource(audio);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename("audio.mp3")
                                .build()
                                .toString())
                .body(resource);
    }
}
