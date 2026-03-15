# 🍺 Beer Stock API
Uma API REST desenvolvida em Spring Boot para o gerenciamento de estoque de cervejas. O projeto permite a criação, listagem, exclusão e, principalmente, o controle dinâmico de estoque (incremento e decremento) com validações rigorosas.

## 🚀 Recursos e Tecnologias
### Aplicação (Core)
* __Java 11+__: Linguagem base.
* __Spring Boot__: Framework principal para agilidade no desenvolvimento.
* __Spring Data JPA__: Para persistência de dados e interação com o banco.
* __H2 Database__: Banco de dados em memória para rápido desenvolvimento e testes.
* __Lombok__: Para redução de código boilerplate (Getters, Setters, Builders).
* __MapStruct__: Para mapeamento eficiente entre Entidades e DTOs.
* __Swagger (Springfox)__: Documentação interativa da API.

### Testes e Qualidade
* __JUnit 5__: Framework de testes unitários.
* __Mockito__: Para criação de Mocks e isolamento de camadas.
* __Hamcrest__: Para asserções de teste mais legíveis (estilo descritivo).
* __MockMvc__: Para testes de integração da camada Controller (Simulação de chamadas HTTP).

## 🧠 Habilidades Desenvolvidas
Este projeto exigiu e consolidou os seguintes conhecimentos:
1. __Desenvolvimento Orientado a Testes (TDD)__: Escrita de testes que validam falhas e sucessos antes/durante a implementação.
2. __Tratamento Global de Exceções__: Uso de _@ControllerAdvice_ para capturar erros de negócio (como estoque excedido) e retornar mensagens claras ao usuário.
3. __Clean Code__: Organização de pacotes por responsabilidade (Controller, Service, DTO, Entity, Exception).
4. __Mapeamento de Objetos__: Separação da camada de visualização (DTO) da camada de persistência (Entity) usando MapStruct.

## 🛠️ Como executar os Testes
Para garantir que a aplicação está funcionando corretamente, siga os passos abaixo:

### Pré-requisitos
* Java 11 ou superior instalado.
* Maven 3.6+ instalado.

### Passo a Passo
1. __Clonar o Repositório__:
```Bash
git clone https://github.com/seu-usuario/beer-stock-api.git
cd beer-stock-api
```

2. __Executar todos os testes via Terminal__:
```Bash
mvn clean test
```
O Maven irá compilar o projeto e rodar as suítes de teste no _BeerServiceTest_ e _BeerControllerTest_.

3. __Verificar os resultados__:
* No console, você deverá ver uma mensagem como: _Tests run: X_, _Failures: 0_, _Errors: 0_, _Skipped: 0_.

4. __Executar a aplicação__:
```Bash
mvn spring-boot:run
```

5. __Acessar a Documentação (Swagger)__:
Com a aplicação rodando, acesse:
http://localhost:8080/swagger-ui.html

## 📁 Estrutura de Testes Destacada
* __Incremento de Estoque__: Valida se a soma da quantidade atual + incremento não ultrapassa o _max_ definido. Lança _BeerStockExceededException_ em caso de erro.
* __Decremento de Estoque__: Valida se há saldo suficiente para a retirada. Lança _BeerStockEmptyException_ se o resultado for menor que zero.
* __Validação de Nome__: Impede o cadastro de cervejas com nomes duplicados via _BeerAlreadyRegisteredException_.

### Desenvolvido por Giliano G. Novais. 🚀