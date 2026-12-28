# Sus Fila Zero — Pacientes

API REST para cadastro e gestão de pacientes, desenvolvida com Spring Boot.

## Organização MVC

O código-fonte está separado por responsabilidades:

- `controller` — endpoints REST
- `service` — regras de negócio
- `repository` — acesso a dados com Spring Data JPA
- `model` — entidades persistidas
- `dto` — objetos de entrada da API e validações
- `exception` — exceções de negócio e seus status HTTP

## Requisitos

- Java 21
- Maven 3.8 ou superior

## Executar

Na raiz do projeto:

```bash
mvn spring-boot:run
```

A API ficará disponível em `http://localhost:8080`.

Para gerar o pacote:

```bash
mvn clean package
```

## Persistência

O projeto usa H2 em memória para desenvolvimento. Os dados são perdidos ao encerrar a aplicação.

## API de pacientes

| Método | Endpoint | Ação |
| --- | --- | --- |
| `POST` | `/api/pacientes` | Cadastrar paciente |
| `GET` | `/api/pacientes` | Listar pacientes |
| `GET` | `/api/pacientes/{id}` | Consultar paciente |
| `PUT` | `/api/pacientes/{id}` | Atualizar paciente |
| `DELETE` | `/api/pacientes/{id}` | Excluir paciente |

Exemplo de corpo para cadastro e atualização:

```json
{
  "nome": "Maria da Silva",
  "cpf": "123.456.789-01",
  "dataNascimento": "1990-05-20",
  "email": "maria@example.com",
  "telefone": "11999999999"
}
```

`nome`, `cpf` e `dataNascimento` são obrigatórios. A data deve estar no passado; o CPF deve ter 11 dígitos, pode ser enviado com pontuação e não pode estar associado a outro paciente. `email` e `telefone` são opcionais.

Respostas principais: `201 Created` ao cadastrar, `200 OK` ao consultar/listar/atualizar, `204 No Content` ao excluir, `400 Bad Request` para dados inválidos, `404 Not Found` quando o paciente não existe e `409 Conflict` para CPF duplicado.

## Postman

1. Inicie a aplicação.
2. No Postman, importe `postman/sfz-pacientes.postman_collection.json`.
3. Execute as requisições na ordem apresentada. A collection gera um CPF exclusivo e salva o ID retornado no cadastro para as operações seguintes.

## Testes

Execute os testes unitários e de inicialização com:

```bash
mvn test
```
