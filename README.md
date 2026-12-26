# Robô de Livros

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-4.54-43B02A?style=for-the-badge&logo=selenium&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-5-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Chrome](https://img.shields.io/badge/Chrome-4285F4?style=for-the-badge&logo=googlechrome&logoColor=white)

Robô que coleta dados de livros em um site de treino e salva em uma planilha CSV. Fiz este projeto para praticar automação com Java, Selenium e Spring Boot.

## O que ele faz

- Lê título, preço, nota e disponibilidade de cada livro.
- Percorre todas as páginas da categoria.
- Se um livro falhar, registra um aviso e continua.
- Se nenhum livro for coletado, termina com erro em vez de gerar uma planilha vazia.
- Grava o log em `logs/robo.log`.

## Como funciona

```mermaid
flowchart TD
    A([Início]) --> B["Abre o Chrome na URL de robo.url"]
    B --> C["Lê os livros da página"]
    C --> D{"Livro com falha?"}
    D -- sim --> E["Registra aviso no log e pula"]
    D -- não --> F["Guarda título, preço, nota e disponibilidade"]
    E --> G{"Tem próxima página?"}
    F --> G
    G -- sim --> C
    G -- não --> H{"Coletou algum livro?"}
    H -- não --> I(["Erro: nenhum livro coletado"])
    H -- sim --> J["Gera livros.csv"]
    J --> K([Fim])

    classDef inicio fill:#6DB33F,color:#fff,stroke:#4a7d2b
    classDef erro fill:#E53935,color:#fff,stroke:#a32724
    classDef decisao fill:#FFC107,color:#000,stroke:#b38600
    class A,K inicio
    class I erro
    class D,G,H decisao
```

## Como rodar

Você precisa do Java 25 e do Google Chrome.

1. Clone o repositório:

   ```bash
   git clone https://github.com/nayaractezza/robo-livros.git
   ```

2. Abra a pasta no IntelliJ e espere o Maven baixar as dependências.
3. Execute a classe `Main`.

O resultado fica no arquivo `livros.csv`, na raiz do projeto.

## Configuração

No arquivo `application.properties`:

- `robo.url`: página que o robô vai ler
- `robo.arquivo`: nome da planilha gerada

## Como está organizado

- `RoboLivros`: passo a passo da coleta
- `PaginaLivros`: seletores e leitura da página
- `ExportadorCsv`: geração da planilha
- `NavegadorConfig`: criação do navegador
- `Livro`: dados de um livro

## Tecnologias

- **Java 25**: linguagem do projeto
- **Spring Boot**: inicia o robô e lê as configurações
- **Selenium**: controla o Chrome e lê a página
- **JUnit**: testes automatizados
- **Maven**: dependências e build

Os dados vêm do [Books to Scrape](https://books.toscrape.com/), um site feito para treinar coleta de dados.
