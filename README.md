# Receitas

App Android de receitas culinárias, feito para a etapa Final (Jetpack Compose) da disciplina Programação Mobile.

## Objetivo

Mostrar uma lista de receitas e, ao tocar em uma delas, abrir os detalhes: categoria, tempo de preparo, ingredientes, modo de preparo e, quando existirem, o rendimento e uma observação. Na tela de detalhes, o botão **Favoritar** muda o texto e o status exibido. As receitas favoritadas aparecem na tela **Favoritos** e ficam salvas no aparelho, então continuam lá depois de fechar o app.

Os dados ficam no arquivo `app/src/main/assets/receitas.json`, dentro do próprio app. Não há API nem banco de dados, então o app funciona sem internet.

## Telas

1. **Lista de receitas**: todas as receitas, com um botão para abrir os favoritos.
2. **Detalhes**: dados completos da receita e botão de favoritar.
3. **Favoritos**: só as receitas favoritadas.

## O que o app usa

| Requisito | Onde está |
| --- | --- |
| Telas em Jetpack Compose, sem XML de layout | `Telas.kt` |
| Lista com `LazyColumn` | `Telas.kt` (`ListaDeReceitas`) |
| `ViewModel` com o estado das telas | `ReceitasViewModel.kt` |
| Coroutines (ler as receitas e ler/gravar os favoritos em arquivo) | `ReceitasViewModel.kt` e `RepositorioReceitas.kt` |
| Estados de carregando, erro, vazio e sucesso | `EstadoTela.kt` e `Telas.kt` |
| Navigation 3 em uma única Activity | `MainActivity.kt` e `Navegacao.kt` |
| Valores opcionais (`String?` e `Int?`) | `Receita.kt` (`observacao` e `porcoes`) e `Telas.kt` |
| `kotlinx.serialization` | `Receita.kt` e `RepositorioReceitas.kt` (lê o `receitas.json` e grava os favoritos) |

## Segredos

O projeto não usa chaves de API, senhas nem credenciais, e nenhum dado é escrito no Logcat.

## Pré-requisitos

- Android Studio recente (o projeto usa Android Gradle Plugin 9.4.1 e `compileSdk 37`; se faltar o SDK, o Gradle Sync oferece baixar).
- JDK 17 ou superior (o próprio Android Studio já traz um).
- Emulador com API 24 ou superior, ou um celular com Depuração USB.

## Como rodar localmente

1. Abra o Android Studio e escolha **File > Open**, selecionando esta pasta (`receitas`).
2. Aguarde o **Gradle Sync** terminar (ou clique em **Sync Project with Gradle Files**).
3. Escolha um dispositivo:
   - **Emulador:** crie um em **Device Manager** (API 24 ou superior).
   - **Celular:** ative as *Opções do desenvolvedor* e a *Depuração USB* e conecte via cabo.
4. Clique em **Run 'app'** (▶).

Pelo terminal também é possível gerar o APK de debug:

```bash
./gradlew assembleDebug
```

## Estrutura de pastas

```
receitas/
├── app/
│   ├── build.gradle.kts              # Configuração do módulo (Compose e dependências)
│   └── src/main/
│       ├── AndroidManifest.xml       # Registro da MainActivity
│       ├── assets/receitas.json      # Receitas (dados do app)
│       ├── java/com/example/receitas/
│       │   ├── MainActivity.kt       # Única Activity + navegação (Navigation 3)
│       │   ├── Navegacao.kt          # Rotas das três telas
│       │   ├── Telas.kt              # Telas em Compose (lista, detalhes, favoritos)
│       │   ├── ReceitasViewModel.kt  # Estado das telas e ações do usuário
│       │   ├── EstadoTela.kt         # Carregando, Erro, Vazio e Sucesso
│       │   ├── Receita.kt            # Data class do modelo (@Serializable)
│       │   └── RepositorioReceitas.kt# Lê o receitas.json
│       └── res/values/               # strings.xml e temas
├── gradle/libs.versions.toml         # Versões das bibliotecas
└── README.md
```
