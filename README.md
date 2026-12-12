# Dança Comigo

App Android de aulas de dança para a terceira idade, com turmas, chamada, mural, músicas e coreografias montadas passo a passo: o app detecta o corpo no vídeo do professor e desenha setas mostrando cada movimento. Funciona offline, com os dados salvos no próprio aparelho.

![Kotlin 2.0](https://img.shields.io/badge/Kotlin-2.0-7f52ff)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285f4)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3ddc84)
![ML Kit](https://img.shields.io/badge/ML%20Kit-Pose%20Detection-ff6f00)
![Media3](https://img.shields.io/badge/Media3-ExoPlayer-1f6feb)
![Licença MIT](https://img.shields.io/badge/licen%C3%A7a-MIT-green)

**Projeto de Extensão II · Desenvolvimento Mobile** (Curso Superior de Tecnologia, CST, em Desenvolvimento Mobile, Programa de Contexto à Comunidade). Desenvolvi um app para ajudar nas aulas de dança da terceira idade, com o grupo do CPTI Campinas, e usamos o próprio app para ensinar aspectos de segurança da informação. Os dados dos prints são fictícios.

| Splash animada | Perfil, temas e convite de professor |
|:---:|:---:|
| ![Splash](docs/screenshots/01-splash.jpg) | ![Perfil e temas](docs/screenshots/02-perfil-temas.jpg) |
| Luzes neon que envolvem a dançarina, nas cores do tema | 5 temas de cor, modo claro, escuro ou automático |

| Login | Turmas (escuro) |
|:---:|:---:|
| ![Login](docs/screenshots/03-login.jpg) | ![Turmas](docs/screenshots/04-turmas.jpg) |
| Entrada com e-mail e senha | Turmas com dia, horário, alunos e código de convite |

| Turmas (claro) | Relatórios (escuro) |
|:---:|:---:|
| ![Turmas claro](docs/screenshots/05-turmas-claro.jpg) | ![Relatórios](docs/screenshots/06-relatorios.jpg) |
| O mesmo app no tema claro | Frequência, bem-estar e presença por aluno |

| Relatórios (claro) | Coreografias |
|:---:|:---:|
| ![Relatórios claro](docs/screenshots/07-relatorios-claro.jpg) | ![Coreografias](docs/screenshots/08-coreografias.jpg) |
| Presença por aula em gráfico | Coreografias passo a passo, com setas automáticas |

## O problema

Num grupo de dança da terceira idade, a aula costuma viver de memória e de grupo de WhatsApp: quem veio, qual era o passo da semana, onde está o recado do professor. Para quem aprende, falta um jeito simples de rever cada movimento em casa. Para quem ensina, falta organização e um retorno sobre como as alunas se sentiram. E, num público que cada vez mais usa o celular, falta conversa sobre segurança: senha, golpes por e-mail e WhatsApp, dados pessoais.

O Dança Comigo resolve os três: organiza a turma, ensina cada passo com vídeo e setas automáticas e usa o próprio app como exemplo prático de segurança e de proteção de dados.

## Como funciona

- **Professor:** cria turmas (escolhendo o dia no calendário, com o horário opcional), marca aulas, faz a chamada, publica recados no mural, compartilha músicas e acompanha relatórios de presença e de bem-estar.
- **Aluno:** entra na turma com um código de convite, vê as coreografias completas ou passo a passo, comenta os recados, compartilha músicas e conta como se sentiu depois da aula (5 humores).
- **Mural enxuto:** só aparece o que existe, sem seções vazias.
- **Temas:** Neon (padrão), Carnaval, Oceano, Pôr do sol e Floresta, cada um em modo automático, claro ou escuro.

### Coreografias com setas automáticas

O professor monta a coreografia em até **4 steps**. Para cada um, escolhe um vídeo curto da galeria e o app:

1. Detecta o corpo quadro a quadro com o **ML Kit Pose Detection**, direto no aparelho.
2. Compara a pose num instante com a pose 450 ms depois e desenha **setas** na direção de cada movimento.
3. Permite ajustar a **sensibilidade** (Menos, Normal, Mais) na hora, sem reprocessar o vídeo.
4. Deixa o professor **aprovar**, **refazer** ou **terminar** a coreografia. Só coreografias terminadas aparecem para as alunas.

### Segurança e privacidade (LGPD)

- **Convites:** o aluno só entra na turma com o código de convite de 6 caracteres. Outro professor só se cadastra com um código de uso único, gerado por um professor (o primeiro professor do aparelho não precisa de código).
- **Senha com hash:** a senha nunca é guardada em texto puro, apenas um hash SHA-256 com sal aleatório.
- **E-mail:** identifica a conta e não pode se repetir. As orientações do projeto cobrem golpes por e-mail e WhatsApp, links falsos e pedidos de senha ou código.
- **Dados sensíveis:** o registro de bem-estar é dado de saúde, considerado sensível pela LGPD (art. 5º, II). Por isso é opcional e fica só no aparelho.
- **Coleta mínima e controle:** não há servidor nem rastreamento. Em **Perfil > Meus dados** dá para apagar tudo.

## Arquitetura

```
dancacomigo/
├── app/src/main/java/com/leandromiranda/dancacomigo/
│   ├── data/          Modelos, banco local (JSON), repositório e segurança
│   ├── pose/          Análise de pose (ML Kit) e gerador de setas
│   └── ui/
│       ├── theme/       Paletas, tema e cores
│       ├── componentes/ Componentes, calendário, player com setas, splash neon
│       ├── telas/       Professor, aluno, entrada, turmas, coreografias
│       └── navegacao/   Rotas
├── docs/screenshots/  Prints usados neste README
└── gradle/            Catálogo de versões
```

Um único `Repositorio` concentra as regras de negócio e de permissão (por exemplo, só o dono da turma altera a turma). As telas apenas observam o estado (`StateFlow`) e chamam o repositório. O banco é um arquivo `banco.json` gravado de forma atômica no armazenamento interno do app; os vídeos ficam em pastas do próprio app.

## Pilha

Kotlin 2.0 e Jetpack Compose (Material 3) com Navigation Compose. Persistência local com kotlinx.serialization. Estado com StateFlow e ViewModel. Vídeo com Media3 ExoPlayer e seleção pelo Photo Picker. Detecção de pose com ML Kit Pose Detection (modo preciso, no aparelho). Build com Gradle e catálogo de versões.

## Como rodar

**Pré-requisitos:** Android Studio (Ladybug ou mais novo), JDK 17 (já vem no Android Studio) e um emulador ou aparelho com Android 8.0+ (API 26).

```bash
git clone https://github.com/LeandroMirandaDev/dancacomigo-android.git
```

1. Abra a pasta no Android Studio e deixe o Gradle sincronizar. O wrapper é gerado pelo próprio Android Studio, ou rode `gradle wrapper` se tiver o Gradle instalado.
2. Execute o módulo `app` no emulador ou no aparelho.

### Primeiro uso

O app começa **vazio**, sem dados de exemplo:

1. Toque em **Sou Professor** e crie a conta. A primeira conta de professor do aparelho não precisa de código.
2. Crie uma turma. O app gera o **código de convite**.
3. Em outro cadastro, **Sou Aluno** entra com esse código.
4. Para convidar outro professor, use **Perfil > Convidar outro professor**.
5. Para começar do zero, use **Perfil > Meus dados > Apagar todos os dados**.

Na primeira análise de vídeo, o ML Kit pode precisar carregar o modelo de pose. Depois disso, tudo roda no aparelho.

## Testes

Ainda não há testes automatizados. Os testes das regras do repositório (permissões, códigos de convite, chamada) estão entre os próximos passos.

## Limitações conhecidas

- A detecção de pose funciona melhor com **uma pessoa inteira no quadro**, bem iluminada e com a câmera parada.
- Os dados ficam só no aparelho: **não há backup nem sincronização**. Trocar de celular exige refazer o cadastro.
- O hash SHA-256 com sal atende o app local. Se o app ganhar servidor, o recomendado é migrar para bcrypt ou Argon2.
- Só Android. A versão para iOS (SwiftUI) é um projeto separado.
- O app foi pensado para uso por um professor e suas turmas, não para grande escala.

## Próximos passos

- **Estúdio do professor:** mixar a música com a voz da aula e exportar o vídeo com as setas desenhadas, pronto para compartilhar.
- Testes automatizados das regras de negócio.
- Backup e restauração dos dados pelo próprio usuário.
- Calendário também na criação de aulas, com horário opcional.

## Autor

**Leandro Alves Miranda**

Desenvolvedor em formação com foco em IA, automação e segurança.

[LinkedIn](https://linkedin.com/in/leandro-alves-miranda-5a4101367) · [GitHub](https://github.com/LeandroMirandaDev)

## Licença

MIT
