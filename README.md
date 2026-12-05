# PayFlow API

API REST para criação e consulta de pagamentos via PIX, desenvolvida com Java e Spring Boot, utilizando MySQL para persistência dos dados e integração com o gateway Juntos Se Faz.

## Tecnologias

- Java 21
- Spring Boot 3.5.7
- Spring Web
- Spring Data JPA
- Bean Validation
- MySQL
- Springdoc OpenAPI / Swagger UI
- Maven
- Docker Compose
- JUnit 5 e Mockito

## Funcionalidades

- Criação de pagamentos via PIX.
- Consulta de pagamento por identificador.
- Listagem de pagamentos.
- Filtro de pagamentos por status.
- Persistência dos pagamentos no MySQL.
- Tratamento de erros e validação de dados.
- Testes unitários da camada de serviço.

## Pré-requisitos

- Java 21
- Maven
- Docker e Docker Compose
- Credenciais de acesso ao ambiente Staging do gateway Juntos Se Faz.

## Configuração e execução

1. Clone o repositório:

   ```bash
   git clone https://github.com/LeoFreitasM/payflow-api.git
   cd payflow-api
   ```

2. Copie o arquivo `.env.example` para `.env` e configure as variáveis necessárias.

3. Suba o banco de dados:

   ```bash
   docker compose up -d
   ```

4. Configure as variáveis de ambiente no terminal ou na IDE. O Spring Boot não carrega arquivos `.env` automaticamente.

5. Execute a aplicação:

   ```bash
   mvn spring-boot:run
   ```

A API ficará disponível em `http://localhost:8080`.

## Endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/payments` | Cria um pagamento PIX |
| GET | `/api/payments/{id}` | Consulta um pagamento pelo ID |
| GET | `/api/payments` | Lista os pagamentos cadastrados |

A listagem aceita o parâmetro opcional `status`:

- `PENDING`
- `APPROVED`
- `DECLINED`
- `FAILED`

Exemplo:

```http
GET /api/payments?status=PENDING
```

### Exemplo de criação de pagamento

Requisição:

```json
{
  "amount": 39.90,
  "description": "Pedido de teste"
}
```

## Documentação da API

A documentação interativa está disponível pelo Swagger UI:

http://localhost:8080/swagger-ui/index.html

## Integração com o gateway

O projeto possui uma implementação de integração com a API do gateway Juntos Se Faz, utilizando o endpoint de criação de pagamentos PIX no ambiente Staging.

**Observação:** a validação de uma transação real no ambiente Staging está pendente de liberação de acesso à conta. Portanto, a integração ainda não foi validada de ponta a ponta.

As credenciais devem ser fornecidas por variáveis de ambiente e nunca devem ser versionadas.

## Testes automatizados

Os testes unitários utilizam JUnit 5 e Mockito para verificar comportamentos da camada de serviço, incluindo criação de pagamentos, tratamento de erros e consultas.

Para executar os testes:

```bash
mvn clean test
```

## Inteligência artificial

O ChatGPT foi utilizado como ferramenta de apoio durante o desenvolvimento, auxiliando na estruturação inicial do projeto, organização de arquivos, implementação e revisão de código.

As decisões de implementação, execução e validação do projeto foram acompanhadas pelo responsável pelo desenvolvimento.

## Segurança

- Não versione tokens ou senhas.
- Utilize variáveis de ambiente para configurações sensíveis.
- Mantenha o arquivo `.env` fora do controle de versão.
- Utilize o `.env.example` apenas como modelo de configuração.
