# PayFlow API

API REST para criação e consulta de pagamentos via PIX, integrada ao ambiente de testes (Staging) do gateway Juntos Se Faz.

## Tecnologias
- Java 21 e Spring Boot
- Spring Web, Spring Data JPA e Bean Validation
- MySQL
- Springdoc OpenAPI / Swagger UI
- Maven e Docker Compose

## Configuração
1. Copie `.env.example` para `.env` e informe seu token Staging em `JUNTOS_SEFAZ_TOKEN`.
2. Suba o banco: `docker compose up -d`.
3. Configure as variáveis de ambiente no terminal/IDE (o Spring não carrega `.env` automaticamente).
4. Execute: `./mvnw spring-boot:run` (ou `mvn spring-boot:run`, se tiver Maven instalado).

## Endpoints
- `POST /api/payments` cria uma cobrança PIX.
- `GET /api/payments/{id}` consulta um pagamento local.
- `GET /api/payments` lista pagamentos; aceita `?status=PENDING`, `APPROVED`, `DECLINED` ou `FAILED`.

Exemplo de criação:
```json
{
  "amount": 39.90,
  "description": "Pedido de teste"
}
```

Swagger UI: `http://localhost:8080/swagger-ui/index.html`

## Integração
O projeto utiliza `POST /payments` na API Staging da Juntos Se Faz. As operações do Staging são simuladas e não movimentam dinheiro real. O registro da transação é mantido no banco local.

## Inteligência artificial
O ChatGPT foi utilizado como apoio na estrutura inicial do projeto, organização de arquivos e revisão de implementação. O código deve ser revisado, executado e testado pelo responsável antes da entrega.

## Observações
Não publique tokens ou senhas no repositório. Use variáveis de ambiente e mantenha o arquivo `.env` fora do Git.
