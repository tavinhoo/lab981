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

## Como executar

**Requisitos:** JDK 21 e Maven 3.9 ou superior. O primeiro alvo desktop é Windows. Configure `JAVA_HOME` com o JDK e inclua a pasta `bin` no `PATH`.

Clone o [repositório](https://github.com/tavinhoo/lab981) e execute na raiz:

```powershell
mvn javafx:run
```

O Maven baixa as dependências na primeira execução. Depois disso, use `mvn -o javafx:run` para executar o app e as ilustrações offline. O idioma padrão é português do Brasil. Use **Idioma / Language** no catálogo para alternar para inglês.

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
