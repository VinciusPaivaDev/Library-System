# Banco de dados

## Visão geral

Uso o MySQL 9.7, no banco `library_data`, rodando por Docker. Tem três tabelas: `Books`,
`Users` e `RentOrders`. O script que cria tudo está em [`db/schema.sql`](../db/schema.sql).

Como o banco roda em container Linux, nome de tabela diferencia maiúscula de minúscula.
Todas as queries usam `Books`, `Users` e `RentOrders` exatamente assim.

## Relacionamento entre as tabelas

```mermaid
erDiagram
    USERS ||--o{ RENTORDERS : "faz"
    BOOKS ||--o{ RENTORDERS : "é emprestado em"

    USERS {
        bigint unsigned Id PK
        varchar Name
        date Birthday
        varchar Email UK
        varchar Password
        varchar UserStatus
        varchar UserLevel
    }

    BOOKS {
        bigint unsigned Id PK
        varchar Isbn UK
        varchar Title
        varchar Author
        varchar Publisher
        date ReleaseDate
        tinyint RecommendAge
        varchar BookGenre
        varchar BookStatus
        tinyint BookQuantity
    }

    RENTORDERS {
        bigint unsigned Id PK
        bigint unsigned UserId FK
        bigint unsigned BookId FK
        date StartRent
        date Deadline
        tinyint unsigned BookQuantity
        varchar RentalStatus
        decimal Price
    }
```

Um usuário pode ter vários empréstimos e um livro pode aparecer em vários empréstimos. Cada
empréstimo aponta pra um usuário e pra um livro.

## As colunas de cada tabela

### Books

| Coluna | Tipo | Aceita nulo | Regra | O que é |
|---|---|---|---|---|
| `Id` | `BIGINT UNSIGNED` | não | PK, auto incremento | Número interno do livro |
| `Isbn` | `VARCHAR(30)` | sim | único | ISBN que o usuário digita |
| `Title` | `VARCHAR(255)` | sim | — | Título |
| `Author` | `VARCHAR(255)` | sim | — | Autor |
| `Publisher` | `VARCHAR(255)` | sim | — | Editora |
| `ReleaseDate` | `DATE` | sim | — | Data de lançamento |
| `RecommendAge` | `TINYINT` | sim | 0 = livre; 10, 12, 14, 16, 18 | Classificação indicativa |
| `BookGenre` | `VARCHAR(255)` | sim | terror, ação, aventura, romance, drama, educativo, comédia | Gênero |
| `BookStatus` | `VARCHAR(255)` | sim | disponível, alugado, em estoque | Situação do livro |
| `BookQuantity` | `TINYINT` | sim | — | Quantos exemplares tem disponível |

### Users

| Coluna | Tipo | Aceita nulo | Regra | O que é |
|---|---|---|---|---|
| `Id` | `BIGINT UNSIGNED` | não | PK, auto incremento | Número interno do usuário |
| `Name` | `VARCHAR(255)` | sim | — | Nome |
| `Birthday` | `DATE` | sim | — | Data de nascimento |
| `Email` | `VARCHAR(255)` | não | único | E-mail, usado pra entrar no sistema |
| `Password` | `VARCHAR(255)` | não | — | Hash da senha, nunca a senha em si |
| `UserStatus` | `VARCHAR(255)` | sim | `GREEN`, `YELLOW`, `RED` | Situação do usuário |
| `UserLevel` | `VARCHAR(255)` | sim | `COMMON`, `STAFF`, `ADMINISTRATOR` | Nível de acesso |

### RentOrders

| Coluna | Tipo | Aceita nulo | Regra | O que é |
|---|---|---|---|---|
| `Id` | `BIGINT UNSIGNED` | não | PK, auto incremento | Número do empréstimo |
| `UserId` | `BIGINT UNSIGNED` | não | FK pra `Users.Id` | Quem emprestou |
| `BookId` | `BIGINT UNSIGNED` | não | FK pra `Books.Id` | Qual livro |
| `StartRent` | `DATE` | sim | — | Data do empréstimo |
| `Deadline` | `DATE` | sim | — | Data de devolução |
| `BookQuantity` | `TINYINT UNSIGNED` | sim | — | Quantidade de exemplares no empréstimo |
| `RentalStatus` | `VARCHAR(255)` | sim | `OPEN`, `COMPLETED`, `LATED` | Situação do empréstimo |
| `Price` | `DECIMAL(10,2)` | sim | — | Valor do empréstimo |

## Os valores que cada campo aceita

| Campo | Valor | O que significa |
|---|---|---|
| `UserLevel` | `COMMON` | Usuário comum |
| `UserLevel` | `STAFF` | Funcionário |
| `UserLevel` | `ADMINISTRATOR` | Administrador |
| `UserStatus` | `GREEN` | Usuário em dia |
| `UserStatus` | `YELLOW` | Usuário com restrição |
| `UserStatus` | `RED` | Usuário bloqueado |
| `BookStatus` | disponível | Dá pra emprestar |
| `BookStatus` | alugado | Todos os exemplares estão emprestados |
| `BookStatus` | em estoque | Livro cadastrado e guardado |
| `RentalStatus` | `OPEN` | Empréstimo em andamento |
| `RentalStatus` | `COMPLETED` | Livro devolvido |
| `RentalStatus` | `LATED` | Empréstimo atrasado |

## O que o banco garante e o que o programa garante

O banco garante:

- Id automático em todas as tabelas.
- E-mail único em `Users` e ISBN único em `Books`.
- E-mail e senha obrigatórios em `Users`.
- Os empréstimos apontam pra usuários e livros que existem.

O programa garante:

- A senha vai pro banco com hash BCrypt.
- E-mail e senha são validados no controller.
- O ISBN é procurado antes de criar o empréstimo.
- A devolução muda o status pra `COMPLETED`.
- O atraso (`LATED`) é calculado comparando a data de devolução com a data de hoje.

O banco não garante (eu sei que dá pra melhorar):

- Que os campos que deveriam ser obrigatórios não fiquem nulos (tipo `Isbn`, `Title`, `Author`,
  `UserStatus`, `UserLevel`, `RentalStatus`).
- Que `BookQuantity` e `BookStatus` fiquem certos um com o outro.

## Por que eu fiz o banco assim

| Escolha | Por quê |
|---|---|
| Um `Id` próprio em cada tabela | Se o ISBN ou o e-mail mudar, as ligações não quebram |
| `Isbn` único | É o número que o usuário usa nas telas |
| `Email` único e obrigatório | É com ele que a pessoa entra no sistema |
| Enum guardado como `VARCHAR` | É o nome da constante Java, fica mais fácil de mexer |
| `DECIMAL(10,2)` no preço | Evita erro de arredondamento de número quebrado |
| `DATE` nas datas | O sistema só usa dia, não hora |
| `BIGINT UNSIGNED` nos ids | Dá bastante espaço pro contador |

## Como o banco é criado

- O script fica em `db/schema.sql` e é rodado na mão.
- O `src/database.properties` tem usuário, senha e URL, e está no `.gitignore`.
- O `src/exampledb.properties` é o modelo que vai pro repositório.
- Não uso ferramenta de migration, então cada mudança de banco é feita rodando script na mão.
