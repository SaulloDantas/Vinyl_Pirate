# Vinyl Pirate

> Player de músicas locais para Android — seu acervo, suas regras.

---

## 1. O que é

**Vinyl Pirate** é um aplicativo Android de reprodução de músicas armazenadas no próprio dispositivo. Ele reúne em um único lugar:

- **Home**: acesso rápido às playlists, músicas locais e mini-player fixo.
- **Player**: tela de reprodução com capa, progresso, play/pausa e navegação entre faixas.
- **Todas as Músicas**: lista completa com busca, adição a playlists e exclusão do dispositivo.
- **Minhas Playlists** e **Detalhe da Playlist**: criar, editar, excluir, adicionar/remover músicas e tocar uma playlist inteira.
- **Configurações**: ativação do widget, fixação na tela inicial e status/permissão das notificações e controles de bloqueio.
- **Notificação permanente** + **widget home screen**: controles de música anterior, play/pausa e próxima música sempre disponíveis enquanto uma faixa toca.

Tudo funciona **offline**, sem cadastro, sem servidor e sem serviços de streaming: o catálogo vem do `MediaStore` e as playlists ficam persistidas em banco local (Room).

---

## 2. Problema que resolve

Quem guarda música no celular costuma depender do player do fabricante ou de apps com contas, anúncios e catálogos online. Esses players normalmente não oferecem:

- playlists locais persistentes com edição completa (renomear, excluir, retirar/adicionar faixas);
- gerenciamento das próprias músicas do dispositivo (remover da playlist **ou apagar do celular**);
- notificação de mídia permanente e confiável com controles de anterior/play-pausa/próxima, inclusive na tela de bloqueio;
- widget da tela inicial que acompanhe a faixa atual e possa ser ativado/desativado pelo usuário.

O **Vinyl Pirate** resolve isso com uma interface única em Jetpack Compose, reprodução via Media3 e armazenamento local, mantendo o controle do acervo totalmente nas mãos do usuário.

---

## 3. Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Kotlin 2.2.10 |
| UI | Jetpack Compose (Material 3), Navigation Compose 2.9.6 |
| Reprodução | AndroidX Media3 1.11.2 (`ExoPlayer`, `MediaSession`, `MediaSessionService`) |
| Persistência de playlists | Room 2.8.4 (DAO + Flow) |
| Preferências | DataStore Preferences 1.3.0 |
| Injeção de dependência | Hilt 2.61 + `hilt-navigation-compose` |
| Assíncrono | Kotlin Coroutines + Flow |
| Build | Gradle 9.5.0 (wrapper), Android Gradle Plugin 9.3.3, KSP |
| Configuração Android | `minSdk 24`, `targetSdk 37`, `compileSdk 37`, `applicationId com.example.vynil` |

As versões centralizadas estão em [`gradle/libs.versions.toml`](gradle/libs.versions.toml) e as dependências em [`app/build.gradle.kts`](app/build.gradle.kts).

---

## 4. Como executar

**Requisitos**
- Android Studio (com Android SDK 37 instalado) ou JDK 17+ e Android SDK configurado.
- Dispositivo/emulador Android com API 24 ou superior (para notificação e recursos completos, recomenda-se API 26+).
- Músicas locais no dispositivo (pastas `Music`, `Downloads`, etc.) visíveis no `MediaStore`.

**Passos**
```powershell
# 1. Clonar e abrir o projeto
git clone <url-do-repositorio>
cd Vynil

# 2. Compilar o APK de debug
.\gradlew.bat assembleDebug

# 3. Instalar em um dispositivo/emulador conectado
.\gradlew.bat installDebug
```
No Windows, o APK gerado fica em `app/build/outputs/apk/debug/app-debug.apk`. Também é possível abrir a pasta no Android Studio e usar **Run ▶**.

Para compilar sem acesso à rede (usando o cache local do Gradle):
```powershell
.\gradlew.bat assembleDebug --offline
```

**Permissões declaradas** em [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml):
- `READ_MEDIA_AUDIO` (Android 13+) / `READ_EXTERNAL_STORAGE` (≤ API 32) — listar músicas locais;
- `POST_NOTIFICATIONS` (Android 13+) — exibir a notificação permanente de reprodução;
- `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_MEDIA_PLAYBACK` — manter a reprodução e a notificação ativas em segundo plano;
- `WRITE_EXTERNAL_STORAGE` (≤ API 29) — exclusão legada de arquivos em versões antigas do Android.

> Para validar a versão completa, use a branch mais avançada da cadeia (`feature/readme`, que contém todas as funcionalidades). As branches `feature/*` são encadeadas e devem ser mescladas nessa ordem.

---

## 5. Variáveis de ambiente

**Não há variáveis de ambiente obrigatórias nem chaves de API** — o app não se conecta a serviços externos e não usa `.env`.

Configurações opcionais do ambiente de build:
- `ANDROID_HOME` ou `ANDROID_SDK_ROOT`: caminho do Android SDK (caso não esteja definido, o Android Studio/Gradle cria `local.properties` com `sdk.dir=...` automaticamente);
- `JAVA_HOME`: JDK 17+ (o Android Studio já embedda um JDK compatível);
- `GRADLE_USER_HOME`: cache do Gradle (padrão `%USERPROFILE%\.gradle`).

---

## 6. Como rodar os testes

```powershell
# Testes unitários locais (JVM)
.\gradlew.bat testDebugUnitTest

# Testes instrumentados (requer dispositivo/emulador conectado)
.\gradlew.bat connectedDebugAndroidTest

# Todos os testes + lint da variante debug
.\gradlew.bat check
.\gradlew.bat lintDebug
```

Atualmente o projeto contém apenas os testes de exemplo gerados pelo template do Android Studio:
- `app/src/test/java/com/example/vynil/ExampleUnitTest.kt`
- `app/src/androidTest/java/com/example/vynil/ExampleInstrumentedTest.kt`

Não há ainda testes automatizados cobrindo reprodução, playlists ou exclusão — a validação dessas funcionalidades é feita manualmente no dispositivo.

---

## 7. Demonstração / telas / preview

**Navegação principal** (barra inferior fixa): `Início` · `Músicas` · `Playlists` · `Config.`

| Tela | O que mostra / permite |
|---|---|
| **Home** | Saudação "Vinyl Pirate", cards de playlists clicáveis, "+ Nova", atalho "Ver todas" para músicas locais, configurações e mini-player fixo |
| **Player** | Capa/arte em disco de vinil, título/artista, barra de progresso, play/pausa, anterior/próxima |
| **Todas as Músicas** | Busca por título/artista/álbum, lista com duração, menu por faixa: "Adicionar à playlist" e "Excluir do celular", mini-player |
| **Minhas Playlists** | Lista com contagem de músicas, FAB para criar, menu editar/excluir, clique abre o detalhe |
| **Detalhe da Playlist** | Arte, duração total, tocar playlist, adicionar músicas, editar/excluir playlist, remover música da playlist ou excluí-la do celular |
| **Configurações** | Switch "Ativar widget" (DataStore), "Adicionar widget à tela inicial", status/permissão da notificação e informações dos controles de bloqueio |

**Recursos persistentes**
- **Notificação de mídia**: permanece aberta durante a reprodução, com botões de voltar, pausar/retomar e passar música; integrada à tela de bloqueio via `MediaSession`.
- **Widget**: mostra faixa/artista e controles (anterior, play/pausa, próxima); ao ser desativado nas Configurações, exibe aviso e deixa de atualizar.

**Como visualizar**
- No Android Studio: abra um Composable e use a aba **Design / Preview** (o projeto inclui `androidx.compose.ui.tooling.preview` e `debugImplementation(ui.tooling)`).
- Em dispositivo: instale o APK de debug (`.\gradlew.bat installDebug`), conceda a permissão de músicas e adicione arquivos de áudio ao dispositivo.

> Não há imagens/screenshots versionadas neste repositório; a demonstração visual é obtida executando o APK ou pelos previews do Compose.

---

## 8. Limitações conhecidas

- **Apenas áudio local**: lê arquivos via `MediaStore`; não há streaming, sincronização em nuvem, letras, equalizador nem busca online.
- **Exclusão de arquivos depende da versão do Android**: a partir da API 30 usa `MediaStore.createDeleteRequest` (diálogo do sistema); em API ≤ 29 usa `ContentResolver.delete`, que depende de `WRITE_EXTERNAL_STORAGE` e pode falhar em alguns fabricantes ou em cartões SD.
- **Notificação depende de permissão**: no Android 13+ (`POST_NOTIFICATIONS`), o app solicita a permissão ao abrir; se negada, a notificação/controles de bloqueio não aparecem até ser concedida em Configurações.
- **Widget**: fixar pela tela inicial requer Android 8.0+ (API 26+); quando desativado nas Configurações, o widget mostra um aviso em vez das informações da música.
