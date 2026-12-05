# Monopólio da Margem Sul

**Relatório do projeto — Programação Orientada por Objetos 2026/27**  
**Autores:** a indicar pelo grupo  
**Unidade curricular:** Programação Orientada por Objetos  
**Aplicação:** Java 21 e JavaFX

> O campo dos autores deve ser preenchido pelo grupo antes da entrega. Este relatório descreve a versão implementada no repositório.

## 1. Descrição do jogo

Monopólio da Margem Sul é um jogo de tabuleiro local, para duas a quatro pessoas, inspirado na compra e gestão de propriedades. As casas representam localidades, praias e ligações de transporte da margem sul do Tejo. A partida decorre por turnos: cada participante lança dois dados, move o peão, resolve o efeito da casa e decide se compra ou desenvolve uma propriedade.

O objetivo é permanecer como último jogador sem falir. Os participantes começam com dinheiro, podem adquirir propriedades ao banco, cobram rendas aos adversários e compram melhorias quando completam um grupo. O jogo termina quando resta um único jogador solvente.

### 1.1 Regras principais

- A partida tem entre dois e quatro participantes. Cada jogador escolhe um nome com até 18 caracteres; nomes repetidos e campos vazios são rejeitados.
- O tabuleiro tem 40 casas. Ao passar pelo Início, o jogador recebe 200 €.
- Uma propriedade sem dono pode ser comprada por quem nela parar, se tiver dinheiro suficiente. A compra é opcional.
- Quem parar numa propriedade alheia paga renda. Completar um grupo duplica a renda base; as melhorias aumentam-na até ao nível 3.
- As melhorias só podem ser compradas em grupos completos e têm de ser distribuídas de forma equilibrada. Os transportes não recebem melhorias.
- As cartas da Margem e da Comunidade são baralhadas e voltam ao fundo do baralho depois de retiradas. Podem atribuir ou retirar dinheiro, cobrar um encargo por propriedade ou deslocar o jogador.
- As taxas, rendas e encargos negativos das cartas são ajustados pela dificuldade. O bónus por passar pelo Início permanece em 200 €.
- A casa Visita à Prisão não tem penalização. A casa Vai para a Prisão envia o jogador para a posição 10. Para sair, pode lançar duplos em até três turnos ou pagar 50 € antes de lançar; após três tentativas falhadas, paga a fiança e avança com o terceiro lançamento.
- Se um jogador não puder pagar uma dívida, é declarado falido. As propriedades passam para o credor; se a dívida for ao banco, regressam ao banco e perdem as melhorias. Vence o último participante ativo.

### 1.2 Casas e grupos

As 22 localidades compráveis estão distribuídas por oito grupos de cor, um por concelho: Almada (Cacilhas e Costa da Caparica); Seixal (Amora, Corroios e Fernão Ferro); Barreiro (Lavradio, Santo André e Coina); Moita (Alhos Vedros, Baixa da Banheira e Vale da Amoreira); Montijo (Canha, Sarilhos Grandes e Afonsoeiro); Setúbal (Azeitão, Praias do Sado e Alto da Guerra); Palmela (Pinhal Novo, Quinta do Anjo e Palmela); e Sesimbra (Quinta do Conde e Sesimbra).

Os quatro transportes formam um grupo próprio: Terminal Fluvial de Cacilhas, Comboios de Portugal, Fertagus e Terminal Fluvial do Barreiro. O restante percurso contém Início, cartas, taxas — incluindo a Portagem da Ponte —, estacionamento e prisão.

### 1.3 Cartas, dados e dificuldade

Os dados são dois dados de seis faces. A soma determina o movimento, tornando o lançamento central à progressão e à resolução das casas. As cartas alteram dinheiro ou posição e, por isso, também podem causar uma compra, renda ou passagem pelo Início.

| Nível | Capital inicial | Multiplicador da renda | Multiplicador de taxas e encargos |
|---|---:|---:|---:|
| Passeio | 1 800 € | 0,80 | 0,75 |
| Desafio | 1 400 € | 1,25 | 1,20 |

### 1.4 Pontuação e recorde

A pontuação de um jogador é o património atual: dinheiro disponível, preço de compra das propriedades e metade do custo de cada melhoria. O recorde guarda a maior pontuação observada numa partida, o nome do jogador, o nível de dificuldade e a data. O ficheiro local fica em `~/.monopolio-margem-sul/recorde.properties`; não contém dados de acesso nem informação externa. Os registos da versão anterior continuam a ser lidos.

## 2. Modelo do domínio

| Entidade | Responsabilidade |
|---|---|
| `SessaoJogo` | Guarda a ronda, o turno, dificuldade, estado da partida, ações disponíveis e histórico; valida lançamentos, compras, melhorias e fim de turno. |
| `Tabuleiro` | Cria e disponibiliza as 40 casas e os baralhos da partida. |
| `CasaTabuleiro` | Define o contrato comum para resolução de uma casa. |
| `CasaPropriedade` | Guarda grupo, preço, renda, melhorias e proprietário; resolve compras e rendas. |
| `CasaAcao` | Base para casas de ação não compráveis, como cartas, taxas, Início e prisão. |
| `Jogador` | Encapsula nome, dinheiro, posição, propriedades e estado de falência. Calcula o património. |
| `CartaJogo` | Define a operação polimórfica de aplicação de uma carta. |
| `BaralhoCartas` | Baralha e faz circular as cartas. |
| `LancadorDados` e `LancamentoDados` | Geram e representam os resultados dos dois dados. |
| `NivelDificuldade` e `GrupoPropriedade` | Enumeram as regras económicas e a classificação regional das propriedades. |
| `ControladorJogo` | Liga os eventos da interface ao modelo e atualiza o recorde. |
| `ArmazenamentoRecorde` | Lê e guarda o recorde local num ficheiro de propriedades do Java. |
| `EcraInicial`, `EcraJogo`, `EcraTabuleiro` | Implementam o menu, os controlos da partida e a representação do tabuleiro em JavaFX. |

`SessaoJogo` compõe um tabuleiro, um lançador de dados e dois a quatro jogadores. O tabuleiro compõe 40 casas. `CasaPropriedade` mantém uma referência opcional ao proprietário e cada jogador mantém a lista das suas propriedades. Esta relação é atualizada conjuntamente nas compras e transferências por falência.

### 2.1 Herança e polimorfismo

`CasaTabuleiro` é a classe abstrata base. `CasaPropriedade` e `CasaAcao` especializam a resolução de casas; `CasaAcao` tem subclasses para cartas, taxas, Início, estacionamento e prisão. O tabuleiro chama `resolver` sobre a casa de destino sem precisar de conhecer o seu subtipo.

`CartaJogo` é uma segunda hierarquia. `CartaMonetaria`, `CartaDeslocacao` e `CartaEncargoPropriedade` implementam `aplicar` com efeitos diferentes. O baralho e a sessão tratam as cartas pelo tipo base, o que permite acrescentar efeitos sem alterar o código que faz a retirada da carta.

## 3. Diagrama de classes UML

O diagrama identifica a hierarquia, as associações, as composições e os pontos de despacho polimórfico descritos no relatório. O ficheiro editável PlantUML está em `documentacao/diagrama-classes.puml`.

## 4. Interface gráfica

A janela inicial permite indicar o número de participantes, os nomes e o nível de dificuldade. Apresenta também o recorde local e um resumo das regras. A janela principal mostra o tabuleiro, a casa atual, dinheiro e património do jogador, os participantes, o recorde, o histórico e os controlos para lançar os dados, comprar, construir e terminar o turno.

O esboço seguinte representa a disposição da janela principal. Na aplicação, a grelha e os dados são atualizados depois de cada ação; botões indisponíveis ficam desativados.

![Esboço da interface principal](esboco-interface.svg)

## 5. Organização e implementação

O código está separado em três camadas: `modelo` contém as regras sem dependência de JavaFX; `controlo` coordena as ações e a persistência; `interfacegrafica` apresenta o estado e encaminha os eventos para o controlador. A interface não altera diretamente os campos do modelo.

O encapsulamento é aplicado com campos privados, métodos de acesso e listas não modificáveis. A herança é usada nas casas e cartas; o polimorfismo resolve uma casa ou uma carta através dos métodos abstratos `resolver` e `aplicar`. O `SessaoJogo` valida as ações e lança exceções explícitas quando o turno não permite uma operação. A interface captura essas exceções e apresenta uma mensagem ao utilizador. A leitura e escrita do recorde tratam erros de ficheiro sem terminar a aplicação.

## 6. Correspondência aos requisitos do enunciado

| Requisito | Implementação |
|---|---|
| Aplicação desktop em Java e JavaFX | `AplicacaoPrincipal`, `EcraInicial`, `EcraJogo` e `EcraTabuleiro` |
| Jogo não baseado na memória; cartas e dados relevantes | Tabuleiro de percurso, dois dados e dois baralhos com efeitos económicos e de movimento |
| Modelo orientado a objetos e hierarquia com herança | `CasaTabuleiro`/`CasaAcao` e `CartaJogo` com subclasses |
| Polimorfismo | `CasaTabuleiro.resolver` e `CartaJogo.aplicar` |
| Separação entre modelo, interface e controlo | Pacotes `modelo`, `interfacegrafica` e `controlo` |
| Dois níveis de dificuldade | `NivelDificuldade.PASSEIO` e `NivelDificuldade.DESAFIO` |
| Iniciar nova partida e validar ações | Menu inicial e validações em `SessaoJogo` e `EcraInicial` |
| Pontuação atual e máxima persistente | Património em `Jogador.patrimonioLiquido`; recorde em `ArmazenamentoRecorde` |
| Condições de vitória e derrota | Vitória do último jogador ativo; falência por dívida não paga |
| Tratamento de exceções e organização modular | Exceções de domínio, captura na interface e pacotes separados |
| JavaDoc | Comentários JavaDoc nas classes e operações públicas |

## 7. Execução e documentação

O projeto requer JDK 21 e Maven 3.9 ou superior. A partir da pasta do projeto, `mvn javafx:run` compila e inicia a interface. `mvn clean package` gera o pacote; `mvn javadoc:javadoc` gera a documentação HTML em `target/site/apidocs/`. O Maven descarrega JavaFX e os plugins na primeira execução.

## 8. Decisões de âmbito

Esta implementação é uma adaptação académica simplificada do género Monopólio para partidas presenciais no mesmo computador. Mantém compra de propriedades, renda, grupos, melhorias, cartas, dados, prisão, falência e vitória. Não inclui leilões, troca negociada entre jogadores, casas/hotéis da versão comercial nem participantes automáticos. Esta redução mantém o ciclo principal jogável e permite explicar com clareza o modelo de classes e as regras.

## Referências

- Enunciado do Projeto de Programação Orientada por Objetos 2026/27, fornecido para este trabalho.
- [Câmara Municipal de Palmela - Junta de Freguesia de Quinta do Anjo](https://www.cm-palmela.pt/municipio/juntas-de-freguesia/quinta-do-anjo).
- [Câmara Municipal do Montijo - União das Freguesias de Montijo e Afonsoeiro](https://www.mun-montijo.pt/municipio/freguesias/uniao-das-freguesias-de-montijo-e-afonsoeiro).
