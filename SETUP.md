# Setup do Ambiente

## Pre-requisitos
- JDK 21 configurado em JAVA_HOME
- Git
- IntelliJ IDEA (ou IDE compativel com Gradle)

## Como Rodar
1. Clonar o repositorio e entrar na pasta do projeto.
2. Rodar ./gradlew build para compilar, rodar os testes JUnit 5 e gerar o WAR.
3. Subir a aplicacao no Open Liberty com liberty-dev.bat (Windows), ./liberty-dev.sh (Linux/macOS) ou ./gradlew libertyStart.
4. Acessar http://localhost:9080/big-bad-monolith/.
