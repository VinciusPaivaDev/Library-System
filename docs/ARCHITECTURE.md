# Arquitetura

## O que o sistema faz

O Library System é um programa de computador com janelas (JavaFX) que guarda os dados num
banco MySQL. Ele controla usuários, livros e empréstimos de uma biblioteca.

A ideia da organização em camadas é simples: a tela não sabe escrever SQL, o service guarda
as regras e o DAO é quem mexe no banco.

## O que está dentro e o que não está

O sistema faz:

- Login e cadastro de usuário.
- Lista de livros emprestados e de livros já devolvidos.
- Empréstimo e devolução usando o ISBN.
- Cadastro de livros, adição de exemplares e remoção de livros (funcionário).
- Configurações da conta.

Ainda não faz:

- Multas e cobrança.
- Reserva de livro.
- Notificação por e-mail.
- Relatórios.
- Busca mais avançada no acervo.

## As camadas

```text
JavaFX / FXML  ->  Controller  ->  Service  ->  DAO  ->  MySQL
```

O que cada uma faz:

| Camada | O que faz | O que não deveria fazer |
|---|---|---|
| Controller | Pega o que o usuário fez na tela, valida a entrada, chama o service e mostra a resposta | Escrever SQL |
| Service | Regras do sistema e chamada aos DAOs | Código de tela |
| DAO (interface) | Diz quais operações de banco existem | Implementação |
| DAO Impl | Escreve o SQL e monta os objetos | Regra de negócio |
| Security | Hash de senha e validação de e-mail (`PasswordTools`, `EmailTools`) | Guardar estado |

## Estrutura das pastas

```text
src/
├── controllers/   # controllers das telas
├── services/      # UserService, BookService, RentService
├── dao/           # interfaces (UserDao, BookDao, RentOrderDao)
│   └── impl/      # implementações com JDBC
├── models/        # User, Book, RentOrder
├── enums/         # UserLevel, UserStatus, BookStatus, RentalStatus, BookGenre
├── security/      # PasswordTools, EmailTools
├── exceptions/    # exceções do projeto
├── database/      # classe Database, que devolve a Connection
├── session/       # guarda o usuário logado
└── resources/     # FXML, CSS, database.properties
```

## As entidades

| Classe | O que representa | Tabela |
|---|---|---|
| `User` | Usuário do sistema | `Users` |
| `Book` | Livro do acervo | `Books` |
| `RentOrder` | Um empréstimo | `RentOrders` |

Os valores que aparecem em campos de texto:

| Campo | Valores | O que significa |
|---|---|---|
| `UserLevel` | `COMMON`, `STAFF`, `ADMINISTRATOR` | Usuário comum, funcionário e administrador |
| `UserStatus` | `GREEN`, `YELLOW`, `RED` | Usuário regular, com restrição e bloqueado |
| `BookStatus` | disponível, alugado, em estoque | Situação do livro |
| `RentalStatus` | `OPEN`, `COMPLETED`, `LATED` | Empréstimo aberto, devolvido e atrasado |
| `BookGenre` | terror, ação, aventura, romance, drama, educativo, comédia | Gênero do livro |

## Como as telas funcionam

- Cada tela é um arquivo FXML que o `FXMLLoader` carrega.
- O controller recebe as dependências que precisa (services e DAOs) na hora que a tela abre.
- O usuário logado fica guardado na `Session`, assim as outras telas conseguem saber quem está
  usando o sistema.
- Cada controller pega a conexão com o banco quando carrega a tela e passa ela pros DAOs.

## Os fluxos principais

### Login

1. O controller confere se o e-mail e a senha têm um formato aceitável.
2. `UserService.userLogin` procura o usuário pelo e-mail.
3. A senha digitada é comparada com o hash guardado no banco.
4. Se der certo, o usuário vai pra `Session` e a tela inicial abre.

### Cadastro

1. O controller valida o e-mail e a senha.
2. A senha é passada por hash antes de ir pro DAO.
3. `UserService` chama o `UserDao.insert`.

A validação de e-mail e senha fica no controller mesmo, não no service. Foi uma escolha minha
e está registrada nas decisões.

### Empréstimo

1. O controller recebe os ISBNs e a data de devolução.
2. O `BookService` procura o livro de cada ISBN.
3. O `RentService.rentBooks` recebe o usuário, a data e a lista de livros e cria o `RentOrder`.
4. Depois disso o estoque é ajustado pelos DAOs.

### Devolução

1. O controller recebe o ISBN.
2. O `RentOrder` daquele empréstimo muda pro status `COMPLETED`.
3. O estoque do livro volta.

## Conexão com o banco

- A classe `Database` tem o método `getConnection()`, que lê o usuário, a senha e a URL do
  `src/database.properties`.
- Cada DAO chama `getConnection()` na hora que precisa, por conta própria.
- A conexão é uma só, criada uma vez e reaproveitada.
- O banco sobe pelo Docker com a imagem `mysql:9.7`, na porta 127.0.0.1:3306.

O que isso implica:

| Escolha | O que muda |
|---|---|
| Sem pool de conexões | É fácil de entender e serve pro uso de um usuário só, mas não aguenta muita gente junto |
| O DAO não recebe a conexão | Não dá pra dois DAOs participarem da mesma transação |
| Conexão única | Se ela cair, tudo para; e precisa tomar cuidado com o estado dela |

## Transações

Ainda não tem transação atômica no empréstimo. O `RentService.rentBooks` recebe o usuário, a
data de devolução e a lista de livros, e cria o `RentOrder` ali mesmo, sem juntar a criação do
pedido e o ajuste de estoque numa transação só.

Na prática, se algo falhar no meio, o pedido pode ficar criado sem o estoque baixar, ou o
contrário. Quando isso acontece, o jeito é corrigir na mão.

## Decisões que eu tomei

| # | Decisão | Por quê | O que isso causa |
|---|---|---|---|
| 1 | Separar em camadas com interface de DAO | Facilita testar e troca o acesso ao banco sem mexer no service | Mais arquivos e mais camadas |
| 2 | Não usar Spring nem outro framework de injeção | Eu queria entender como é montar as coisas na mão | As dependências são passadas manualmente |
| 3 | Validar e-mail e senha no controller | É onde o usuário está, o erro aparece na hora na tela | A regra não é testada no service |
| 4 | Usar BCrypt pra senha | Não guardar senha em texto puro | O login fica um pouco mais lento |
| 5 | Guardar os enums como texto (`VARCHAR`) | É mais simples e dá pra incluir valor novo sem mudar a tabela | Precisa garantir que o valor existe |
| 6 | Cada DAO pega a conexão sozinho | Era mais simples quando comecei | Não dá pra usar transação entre DAOs |
| 7 | Uma conexão só, sem pool | Serve pro uso de uma pessoa por vez | Não escala |
| 8 | `Session` guardando o usuário logado | Não preciso ficar passando o usuário por todas as telas | Fica um estado global |
| 9 | ISBN como chave única | É o número que o usuário conhece e digita | Depende do formato e do dígito verificador |
| 10 | Empréstimo sem transação atômica | Era mais complicado e eu não estava dominando o assunto ainda | Pode deixar pedido e estoque diferentes um do outro |

## Erros

- Erro de integridade (ISBN repetido, e-mail já cadastrado) e erro de SQL são pegos na camada
  de acesso e virados em exceções do projeto (pasta `exceptions`).
- Os controllers pegam essas exceções e mostram uma mensagem na tela.
- Erro que eu não previ aparece como exceção normal e fecha a operação.

O projeto ainda não tem logging configurado.

## Limitações que eu conheço

| Limitação | O que isso causa |
|---|---|
| Empréstimo sem transação | Estoque e pedido podem ficar diferentes |
| Sem pool de conexões | Não dá pra escalar |
| Sem logging | Fica difícil achar o motivo de um erro |
| Schema criado só por script manual | Mudança no banco tem que ser feita na mão |
| `BookStatus` e `BookQuantity` podem se desencontrar | O estado do acervo fica confuso |
| Sem teste de DAO, de controller e de integração | Um erro nessas partes pode passar |
| `Session` em estado global | Atrapalha testar controller |
