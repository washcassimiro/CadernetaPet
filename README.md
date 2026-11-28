# Caderneta Pet - Vacinas

Aplicativo Android desenvolvido como Atividade Prática da disciplina **Fundamentos do Desenvolvimento Mobile** (Centro Universitário Internacional UNINTER).

## Sobre o Projeto
O **Caderneta Pet** permite que tutores de animais de estimação registrem e consultem o histórico de vacinas e medicamentos aplicados em seus pets de forma simples, rápida e offline, substituindo anotações soltas em papel.

## Tecnologias Utilizadas
- **Linguagem:** Kotlin
- **Interface:** Jetpack Compose (Material 3)
- **Persistência Local:** SharedPreferences com serialização JSON (`org.json`)
- **IDE:** Android Studio

## Funcionalidades
1. **Listagem e Consulta Persistente:** Exibe todos os registros salvos organizados em cartões na tela inicial, mantendo os dados mesmo após o encerramento completo do aplicativo.
2. **Cadastro com Validação:** Formulário para registrar Nome do Pet, Espécie/Raça, Vacina/Medicamento e Data de Aplicação, com validação de campos obrigatórios e feedback visual ao usuário.

## Como Executar o Projeto
1. Clone ou faça o download deste repositório.
2. Abra o **Android Studio** e selecione **Open** apontando para a pasta raiz do projeto (`CadernetaPet`).
3. Aguarde a sincronização automática do Gradle.
4. Selecione um emulador Android (ex.: Medium Phone API 37) ou dispositivo físico compatível e clique em **Run ('app')**.