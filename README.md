<p align="center">
  <img src="docs/readme/lab-981-readme-banner.webp" alt="Lab 981, Laboratório Virtual de Física. Ao lado da marca há diagramas de órbita, onda e refração." width="100%">
</p>

# Lab 981

**Um laboratório de Física para aprender na prática.**

[Português (Brasil)](README.md) · [English (US)](README.en-US.md)

O Lab 981 é um projeto open source que ajuda quem está estudando Física no ensino médio a testar conceitos em experimentos interativos. O app roda no computador, com bancadas ilustradas inspiradas no cotidiano brasileiro.

**Faça uma previsão, altere uma variável e observe o que acontece.** As leituras e os gráficos acompanham o experimento. Nos movimentos, você pode revelar a trajetória aos poucos ou exibir o percurso completo.

## O que dá para explorar

| Módulo | Conteúdo |
| --- | --- |
| **1. Fundamentos e Cinemática** | Medidas, unidades, distância e deslocamento, movimento uniforme e acelerado, queda livre, lançamento de projéteis e movimento circular. |
| **2. Dinâmica e Interações Mecânicas** | Leis de Newton, atrito, equilíbrio, trabalho e energia, impulso e colisões, gravitação, pressão e empuxo. |
| **3. Física Térmica, Ondas e Óptica** | Temperatura, calorimetria, mudanças de fase, transferência de calor, dilatação, gases, termodinâmica, oscilações, ondas, som, reflexão, refração, espelhos e lentes. |
| **4. Eletricidade e Magnetismo** | Cargas, campo elétrico, potencial, circuitos CC em série e paralelo, potência, energia, campos e forças magnéticas, indução, geradores e transformadores. |
| **5. Física Moderna** | Efeito fotoelétrico, transições atômicas e espectros, relatividade especial e decaimento nuclear com meia-vida. |

Os cinco módulos terminam com uma revisão interativa. O [guia de experimentos](docs/experiment-guide.md), em inglês, reúne a ordem sugerida de estudo, exemplos para testar e as convenções físicas do app.

## O laboratório em ação

| Lançamento de projéteis | Pressão e empuxo |
| --- | --- |
| <img src="docs/visual-evidence/trajectory-mid.png" alt="Experimento de lançamento com a bola em movimento e o rastro revelado até a posição atual." width="520"> | <img src="docs/visual-evidence/module2-fluid.png" alt="Objeto parcialmente submerso, com vetores de peso e empuxo e leituras de pressão." width="520"> |

[Veja mais capturas das bancadas](docs/visual-evidence)

## Instalação para estudantes · Windows x64

A primeira beta está em validação. O instalador será distribuído aos participantes do piloto pela equipe do projeto. Ainda não há download público da beta.

1. Obtenha o arquivo `Lab-981-0.1.0-beta.1-windows-x64.msi` e o arquivo `.msi.sha256` correspondente. [Confira a soma SHA-256](docs/windows-beta.md#verify-the-download) antes de instalar. A beta **não tem assinatura digital** e o Windows pode exibir um aviso de editor desconhecido.
2. Abra o MSI e siga as instruções com sua conta do Windows. O instalador inclui o Java e o JavaFX. Você pode usar os cinco módulos offline, sem instalar Java ou Maven separadamente.
3. Abra **Iniciar → Lab 981 → Lab 981**. Use **Idioma / Language** no catálogo para alternar entre português e inglês. Para remover o app, acesse **Configurações → Aplicativos → Aplicativos instalados → Lab 981 → Desinstalar**.

## Execução para colaboradores

**Requisitos:** JDK 21 e Maven 3.9 ou superior. O primeiro alvo desktop é Windows. Configure `JAVA_HOME` com o JDK e inclua a pasta `bin` no `PATH`.

Clone o [repositório](https://github.com/tavinhoo/lab981) e execute na raiz:

```powershell
mvn javafx:run
```

O Maven baixa as dependências na primeira execução. Depois disso, use `mvn -o javafx:run` para executar o app e as ilustrações offline. O idioma padrão é português do Brasil. Use **Idioma / Language** no catálogo para alternar para inglês.

### Gerar a beta no Windows

Com PowerShell 7.2+, Windows x64 e o JDK 21 configurado, execute `./packaging/windows/build.ps1 -UiSmoke` na raiz. O MSI e a soma ficam em `target/windows-beta/`. Para obter o artefato do GitHub Actions quando o workflow estiver disponível na branch padrão, execute **Actions → Windows beta → Run workflow** e baixe **Lab-981-0.1.0-beta.1-windows-x64** na execução aprovada. Consulte o [guia de empacotamento e validação](docs/windows-beta.md).

### Piloto opcional de indução em 3D

Em **Mova o ímã**, use **Abrir vista 3D** para observar a bobina pela normal positiva e comparar o sentido da corrente com o gráfico. O [guia do piloto para Windows x64](docs/induction-3d.md) inclui a preparação do visualizador, capturas e medições. A bancada 2D funciona sozinha.

## Licença

O Lab 981 é disponibilizado sob a [licença MIT](LICENSE).

## Como contribuir

Contribuições são bem-vindas, incluindo correções, traduções, ajustes de acessibilidade, novas bancadas e melhorias nas explicações. Para sugerir uma ideia ou relatar um problema, [abra uma issue](https://github.com/tavinhoo/lab981/issues/new). Para enviar uma mudança, abra um pull request com o contexto e os passos para testar. Em mudanças visuais, uma captura ajuda na revisão.

```powershell
mvn test
mvn verify '-Dlab981.uiSmoke=true'
```

O segundo comando executa também o teste da interface e requer um ambiente gráfico. Para gerar capturas em `target/visual-evidence`, acrescente `'-Dlab981.capture=true'`.

Se você usar o Lab 981 para estudar, ensinar ou em outro projeto, **me conte por favor**. Saber onde o projeto está sendo útil seria muito gratificante. [Luiz Otávio no GitHub](https://github.com/tavinhoo)
