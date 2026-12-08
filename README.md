# API Inteligente de Orçamento

Projeto do desafio de Spring AI da DIO, feito em cima do módulo `05-spring-ai` da trilha
[dio-spring-boot-learning-track](https://github.com/digitalinnovationone/dio-spring-boot-learning-track).

## O que faz

A API recebe um áudio com um gasto, por exemplo "gastei 25 reais e 50 no mercado", e registra a transação.
O fluxo é:

1. o áudio é transcrito para texto
2. o modelo decide qual função da aplicação chamar (tool calling)
3. a função salva ou consulta a transação no banco
4. a resposta volta em áudio MP3

Os mesmos casos de uso também ficam disponíveis por endpoints REST.

## O que evoluí no projeto base

- **Validação no domínio**: descrição obrigatória, valor maior que zero e categoria obrigatória. Dados inválidos retornam erro 400.
- **Data da transação** (`createdAt`), gerada ao criar.
- **Novas categorias**: lazer, moradia, educação e outros.
- **Tool `sum-transactions-by-category`**: "quanto gastei no mercado?"
- **Tool `monthly-summary`**: total do mês e total por categoria. A data de hoje vai junto da mensagem para o modelo entender "este mês" e "mês passado".
- **Tool `list-recent-transactions`**: últimas 10 transações.
- **Novos endpoints**: `/transactions/recent`, `/transactions/summary` e `/transactions/{category}/total`.
- **Correção de bug**: o valor em centavos não era dividido por 100 na resposta.
- **Prompt do sistema** ajustado e tratamento de erros com `ProblemDetail`.
- **Testes unitários** com repositório em memória, rodando sem OpenAI e sem banco, e **CI** no GitHub Actions.

## Estrutura

```
domain/          Transaction, Category, TransactionRepository, exceções
application/     casos de uso (usados pelo REST e pelas tools da IA)
infrastructure/  controller, handler de erros, entidade e repositório JPA
```

## Tecnologias

Java 25, Spring Boot 4, Spring AI (OpenAI), Spring Data JPA, MySQL com Docker Compose, Gradle, JUnit 5, GitHub Actions.

## Como executar

```bash
export OPENAI_API_KEY="sua_chave"
./gradlew bootRun
./gradlew test
```

O MySQL sobe sozinho pelo `compose.yml`. Na primeira execução com um banco que já tinha dados, o Hibernate adiciona a coluna `created_at`, e as transações antigas ficam sem data (não entram nos resumos mensais). O teste `contextLoads` só roda quando a variável `OPENAI_API_KEY` está definida, e nesse caso precisa do banco no ar. Sem a chave, `./gradlew test` roda só os testes unitários.

## Como testar

O arquivo `requests.http` tem todos os exemplos (VS Code com REST Client ou IntelliJ).

Áudio:

```bash
curl -X POST http://localhost:8080/transactions/ai \
  -F "file=@src/test/resources/audio/recording-1.m4a" \
  --output resposta.mp3
```

REST:

```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"description":"Mercado","category":"GROCERIES","amount":2550}'

curl http://localhost:8080/transactions/summary
curl http://localhost:8080/transactions/GROCERIES/total
curl http://localhost:8080/transactions/recent
```

O valor é enviado em centavos. Com `amount` igual a 0 a API responde 400.

Perguntas para testar por voz: "quanto gastei no mercado?", "resumo dos meus gastos deste mês", "quais foram meus últimos gastos?".

## O que aprendi

- Como usar **tool calling** no Spring AI: os próprios casos de uso viram ferramentas com `@Tool`, então a IA e o REST compartilham a mesma regra de negócio.
- Como encadear **transcrição (Whisper) → chat → texto para fala** para criar uma interface por voz.
- A importância de mandar contexto ao modelo (como a data de hoje) e de escrever um **prompt de sistema** claro e curto.
- Separar **domínio, aplicação e infraestrutura**, o que permite testar as regras com um repositório em memória, sem banco e sem OpenAI.
- Guardar dinheiro em **centavos** (`long`) para evitar erros de arredondamento.
