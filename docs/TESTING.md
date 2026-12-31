# Testes

## Visão geral

Uso JUnit 5 e Mockito 5.24.0 pros testes.

```bash
mvn test
```

Hoje são 18 testes em 5 classes.

| Classe | O que testa | Quantos testes |
|---|---|---|
| `EmailToolsTest` | Validação de e-mail | 2 |
| `PasswordToolsTest` | Validação de senha | 2 |
| `BookServiceTest` | `BookService` | 5 |
| `UserServiceTest` | `UserService` | 6 |
| `RentServiceTest` | `RentService` | 3 |

## O que cada classe faz

### EmailToolsTest

Testa `EmailTools.isValidEmail` com dois casos: um e-mail válido é aceito e um e-mail sem
domínio (`dadsdsa@`) é recusado.

### PasswordToolsTest

Testa `PasswordTools` com dois casos: `@Senha123` é considerada forte e `senha123` é
considerada fraca.

`@Senha123` é o mínimo que eu considero uma senha forte: tem maiúscula, minúscula, número e
símbolo.

### BookServiceTest

- `shouldFindBookByTitle`: confere que o service chama o DAO com o título que recebeu.
- `shouldRegisterBook`: confere que o service passa o livro pro DAO.
- `theSizeCorrespondsToTotalOfBooks`: confere o tamanho da lista de livros.
- `theIsbnCodeShouldReturnTrue`: aceita ISBN com dígito verificador válido.
- `theIsbnCodeShouldReturnFalse`: recusa ISBN com dígito verificador inválido.

### UserServiceTest

- `passWhenRegisteringValidUser`: cadastro de usuário válido.
- `shouldFailWhenRegisteringUserWithInvalidEmail`: cadastro com e-mail inválido.
- `shouldFailWhenRegisteringUserWithInvalidPassword`: cadastro com senha fraca.
- `loggedUserMustBeEqualATestUser`: login com e-mail e senha certos.
- `nameShouldBeUpdatedToTester`: mudança de nome.
- `userShouldBeRemovedAndReturnNull`: remoção de usuário.

Os dois testes de dados inválidos mostram uma coisa que é de propósito: a validação de e-mail
e de senha está no controller, não no service. Então o service realmente deixa passar, e é o
controller que barra antes.

### RentServiceTest

- `rentalMustBeInOpenStatus`: o empréstimo é retornado com status `OPEN`.
- `shouldReturnTrueWhenTimeOut`: reconhece um empréstimo vencido pela data de devolução.
- `MustReturnTwentyDays`: calcula 20 dias entre 10/11 e 30/11.

## O que eu ainda não testei

- Os DAOs (o SQL só é testado usando o programa).
- Os controllers (e a validação de e-mail e senha fica justamente neles).
- A integração com o banco de verdade.
- O empréstimo e a devolução do começo ao fim.
- Data no limite: empréstimo vencendo hoje e empréstimo dentro do prazo.
- Login com senha errada.
- Estoque: adicionar exemplar e ISBN repetido.
- Se o `updateUser` realmente gravou a mudança.

Também existem, mas ainda não estão completos: `RegisterReaderControllerFailureTest`, os
testes de `Login` e os testes de `BookDAO`. Deixei de fora do detalhamento porque ainda não
terminei.

## Coisas que eu sei que estão fracas

| Ponto | O que acontece |
|---|---|
| `BookServiceTest.theSizeCorrespondsToTotalOfBooks` | O stub é feito no próprio `bookService`, então a asserção acaba comparando a lista com ela mesma |
| `UserServiceTest.nameShouldBeUpdatedToTester` | O mock devolve o mesmo objeto que o teste altera depois, e não confiro se o DAO recebeu a atualização |
| `UserServiceTest.userShouldBeRemovedAndReturnNull` | O `assertNull` pega o `null` que o mock devolve por padrão, então não prova a remoção |
| `RentServiceTest.rentalMustBeInOpenStatus` | A asserção olha pro objeto que o DAO devolveu, não pro que o `rentBooks` criou |
| `EmailToolsTest`, `PasswordToolsTest` e `shouldReturnTrueWhenTimeOut` | Testam só um dos lados da regra |
| Uso de `new Random()` em alguns testes | O teste roda com dados diferentes a cada vez, aí fica difícil repetir um erro |
| Imports que não uso em `RentServiceTest` | Só sujeira no arquivo |

Registrei esses pontos aqui só pra não esquecer deles depois.
