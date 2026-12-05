# PayFlow API

API REST para gerenciamento e processamento de pagamentos, desenvolvida com Java e Spring Boot. O projeto integra uma aplicação de pagamentos a um gateway externo em ambiente de Staging, mantendo os registros das transações em um banco de dados MySQL.

## Tecnologias utilizadas

- Java 21
- Spring Boot 3.5.7
- Spring Data JPA
- MySQL 8
- Spring RestClient
- Bean Validation
- Maven
- Docker e Docker Compose
- Springdoc OpenAPI / Swagger
- JUnit e Mockito

## Funcionalidades

- Criação de pagamentos.
- Integração com gateway externo de pagamentos.
- Consulta de pagamento por identificador.
- Consulta de pagamentos com filtro por status.
- Persistência dos registros no MySQL.
- Validação dos dados recebidos.
- Tratamento centralizado de exceções.

## Arquitetura do projeto

O projeto utiliza uma organização em camadas, separando as responsabilidades da aplicação:

```text
src/main/java/com/payflow
├── controller
├── dto
│   ├── request
│   └── response
├── entity
├── enums
├── exception
├── integration
│   └── juntossefaz
├── repository
└── service
```

**Responsabilidades das camadas:**

- `controller`: recebe as requisições HTTP e disponibiliza os endpoints.
- `service`: concentra as regras de negócio e o fluxo de processamento.
- `repository`: realiza o acesso e a persistência dos dados.
- `entity`: representa as entidades persistidas no banco.
- `dto`: define os objetos de entrada e saída da API.
- `integration`: concentra a comunicação com serviços externos.
- `exception`: reúne as exceções e o tratamento global de erros.
- `enums`: define os valores utilizados para métodos e status de pagamento.

## Pré-requisitos

Para executar o projeto localmente, é necessário ter:

- JDK 21 instalado.
- Maven instalado ou utilizar o Maven Wrapper, caso disponível no projeto.
- Docker Desktop.
- Git.

## Como executar

### 1. Clonar o repositório

```bash
git clone URL_DO_REPOSITORIO
cd payflow-api
```

### 2. Iniciar o banco de dados

Na raiz do projeto, execute:

```bash
docker compose up -d
```

O Docker Compose inicia o MySQL utilizado pela aplicação.

A configuração local utiliza:

| Configuração | Valor |
|---|---|
| Banco de dados | payflow |
| Usuário | payflow |
| Porta do container | 3306 |
| Porta no computador | 3307 |

### 3. Configurar as variáveis de ambiente

A aplicação utiliza as seguintes variáveis:

| Variável | Finalidade |
|---|---|
| `DB_URL` | URL de conexão com o MySQL |
| `DB_USERNAME` | Usuário do banco |
| `DB_PASSWORD` | Senha do banco |
| `SERVER_PORT` | Porta da aplicação |
| `JUNTOS_SEFAZ_BASE_URL` | Endereço da API de Staging |
| `JUNTOS_SEFAZ_TOKEN` | Token de autenticação do gateway |

Para executar localmente pelo PowerShell, por exemplo:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3307/payflow?createDatabaseIfNotExist=true&serverTimezone=UTC"
$env:DB_USERNAME="payflow"
$env:DB_PASSWORD="payflow123"
```

As credenciais acima correspondem à configuração local de exemplo. Em outros ambientes, devem ser utilizadas credenciais próprias e seguras.

Para a integração com o gateway, configure também o endereço e o token de Staging fornecidos pelo serviço.

### 4. Executar a aplicação

Na raiz do projeto:

```bash
mvn spring-boot:run
```

Por padrão, a aplicação fica disponível em:

```text
http://localhost:8080
```

## Endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/payments` | Cria um pagamento |
| GET | `/api/payments/{id}` | Consulta um pagamento pelo identificador |
| GET | `/api/payments?status=PENDING` | Consulta pagamentos por status |

Os detalhes dos parâmetros, modelos de requisição, respostas e códigos HTTP podem ser consultados na documentação Swagger.

## Documentação da API

Com a aplicação em execução, acesse:

[Swagger UI](http://localhost:8080/swagger-ui/index.html)

A interface permite visualizar os endpoints e realizar requisições para testar a API.

## Integração com gateway

A aplicação utiliza a API de Staging da Juntos Se Faz para simular operações de pagamento por meio do endpoint `POST /payments`.

As operações realizadas nesse ambiente são destinadas a testes e não movimentam dinheiro real.

O processamento é integrado à aplicação por meio do `RestClient`, enquanto os registros das transações são mantidos no banco de dados local.

## Testes

Os testes automatizados são executados com Maven:

```bash
mvn test
```

## Uso de inteligência artificial

Ferramentas de inteligência artificial foram utilizadas como apoio durante o desenvolvimento, contribuindo para a estruturação inicial do projeto, organização do código e revisão de implementações.

## Segurança

- Credenciais e tokens são configurados por variáveis de ambiente.
- Arquivos `.env` não devem ser versionados.
- Tokens reais não devem ser publicados no repositório.

