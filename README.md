# Library System

Aplicação desktop de biblioteca feita em Java, com interface em JavaFX e banco de dados MySQL.
Com ela dá pra cadastrar usuários e livros, fazer login, procurar livros no acervo e registrar
empréstimos e devoluções.

## Sobre o projeto

O Library System é um projeto que eu fiz pra aprender e também pra colocar no portfólio.
Escolhi o tema de biblioteca porque dava pra juntar várias coisas que eu queria praticar:
Java, separação em camadas, banco de dados, testes e Docker.

A ideia é que o sistema possa ser usado por uma biblioteca pra controlar acervo, usuários e
empréstimos.

## Funcionalidades

### Usuário

- Login com e-mail e senha (a senha é guardada com hash BCrypt).
- Cadastro de novos usuários, com validação de e-mail e de senha.
- Tela inicial com duas estantes: livros emprestados e ainda não devolvidos, e livros que já
  foram devolvidos.
- Empréstimo de livro informando o ISBN.
- Devolução de livro informando o ISBN.
- Configurações da conta: mudar nome, e-mail e senha, e apagar a conta.

### Funcionário

- Gestão de estoque: adicionar mais exemplares de um livro que já existe.
- Cadastro de livros novos.
- Remoção de livros do acervo.

## Demonstração

### Login

![Tela de login do Library System](docs/images/tela-login.png)

A tela de entrada tem campo de e-mail, campo de senha, a opção de mostrar a senha e o link pra
criar conta.

### Cadastro

![Tela de cadastro de usuário](docs/images/tela-cadastro.png)

O cadastro pede nome, data de aniversário, e-mail e senha. A validação de e-mail e de senha
acontece nessa tela, antes de mandar os dados pro banco.

### Tela principal

![Tela principal com as estantes de livros](docs/images/tela-principal.png)

A tela principal mostra as duas estantes (livros alugados e livros devolvidos), a barra de
busca e o menu lateral com Aluguel, Devolução, Estoque, Ferramentas e Configurações.

> Essas imagens mostram o sistema com o banco vazio. Com livros cadastrados, as estantes
> aparecem preenchidas.

## Tecnologias

| Tecnologia | Pra que uso |
|---|---|
| Java 26 | Linguagem |
| JavaFX | Interface (FXML e CSS) |
| Maven | Build e dependências |
| JDBC | Conversa com o banco |
| MySQL 9.7 | Banco de dados |
| BCrypt (`at.favre.lib`) | Hash das senhas |
| JUnit 5 e Mockito 5.24.0 | Testes |
| Docker | Rodar o banco |

## Como o projeto está organizado

O código está dividido em camadas. A tela chama o controller, o controller chama o service,
o service chama o DAO, e o DAO é quem fala com o banco.

```text
Tela (FXML) -> Controller -> Service -> DAO -> MySQL
```

Explico melhor na [documentação de arquitetura](docs/ARCHITECTURE.md).

## Como executar

### O que precisa ter instalado

- JDK 26
- Maven 3.9 ou mais novo
- Docker

### 1. Subir o banco

```bash
sudo docker run --name library-db \
  -p 127.0.0.1:3306:3306 \
  -e MYSQL_ROOT_PASSWORD=SUA_SENHA \
  -e MYSQL_DATABASE=library_data \
  -d mysql:9.7
```

### 2. Criar as tabelas

```bash
docker exec -i library-db mysql -u root -pSUA_SENHA library_data < db/schema.sql
```

### 3. Configurar a conexão

Copie o `src/exampledb.properties`, renomeie para `src/database.properties` e coloque suas
informações:

```properties
user=root
password=SUA_SENHA
dburl=jdbc:mysql://127.0.0.1:3306/library_data
```

O `database.properties` tem as suas credenciais, então ele está no `.gitignore`. O
`exampledb.properties` é só o modelo, esse sim vai pro repositório.

### 4. Rodar

```bash
mvn clean javafx:run
```

## Banco de dados

O banco se chama `library_data` e tem três tabelas: `Books`, `Users` e `RentOrders`.
O script que cria tudo está em [`db/schema.sql`](db/schema.sql).

Tem mais detalhes na [documentação do banco](docs/DATABASE.md).

Um detalhe: no MySQL rodando em container Linux, o nome da tabela diferencia maiúscula de
minúscula. Por isso as queries usam `Books`, `Users` e `RentOrders` exatamente assim.

## Testes

```bash
mvn test
```

Hoje são 18 testes. Explico o que está coberto e o que não está na
[documentação de testes](docs/TESTING.md).

## Status do projeto

O projeto já faz o que eu queria no começo: login, cadastro, acervo, empréstimo, devolução e
configurações de conta. Pretendo continuar mexendo nele.

Ideias que eu tenho pra frente:

- [ ] Polimento geral: melhorar algumas validações e os testes
- [ ] Novas janelas: página do livro, melhorar a busca de livros e adicionar capas com imagem
- [ ] Refazer a parte de aluguel: transações, verificar se o usuário está em dia e valores de aluguel
- [ ] Dar utilidade pro nível de acesso do usuário (comum, funcionário e administrador), incluindo a tools page

## Documentação

- [Arquitetura](docs/ARCHITECTURE.md)
- [Banco de dados](docs/DATABASE.md)
- [Testes](docs/TESTING.md)

## Autor

Feito por Vinícius Paiva.
