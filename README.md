# Monopólio da Margem Sul

Jogo de tabuleiro local para 2 a 4 participantes, inspirado no Monopólio e ambientado em localidades e transportes da Margem Sul. Foi concebido para o projeto de Programação Orientada por Objetos 2026/27: Java, JavaFX, cartas, dados, níveis de dificuldade e recorde máximo persistente.

## Programas necessários

- JDK 21
- Apache Maven 3.9 ou superior
- Ligação à Internet na primeira execução, para o Maven descarregar JavaFX e os plugins

## Como iniciar no Windows

1. Extrai o ficheiro ZIP para uma pasta.
2. Abre o PowerShell nessa pasta, onde está o ficheiro `pom.xml`.
3. Executa:

```powershell
mvn -version
mvn javafx:run
```

O primeiro comando confirma que o Maven está disponível. O segundo compila e abre o jogo. Mantém essa janela do PowerShell aberta enquanto jogas; quando fechares o jogo, o comando termina.

### Se aparecer «mvn não é reconhecido»

O Maven pode não estar adicionado ao `PATH` do Windows. Se foi instalado na pasta `C:\Users\admin\Tools\apache-maven-3.10.0`, usa estes comandos:

```powershell
& 'C:\Users\admin\Tools\apache-maven-3.10.0\bin\mvn.cmd' -version
& 'C:\Users\admin\Tools\apache-maven-3.10.0\bin\mvn.cmd' javafx:run
```

Se instalaste o Maven noutra pasta, substitui esse caminho pela localização da tua pasta `bin\mvn.cmd`. Em alternativa, adiciona a pasta `bin` do Maven ao `PATH` e volta a abrir o PowerShell.

### Iniciar pelo IntelliJ IDEA

Abre como projeto a pasta que contém `pom.xml`, configura o JDK 21 e aguarda que o Maven descarregue as dependências. Depois executa a classe principal `pt.poo.margemsul.AplicacaoPrincipal`.

Para gerar o pacote compilado:

```powershell
mvn clean package
```

Para gerar a documentação JavaDoc:

```powershell
mvn javadoc:javadoc
```

A documentação HTML é criada em `target/site/apidocs/`.

## Regras resumidas

1. Escolhe 2 a 4 jogadores e a dificuldade **Fácil**, **Normal** ou **Difícil**. Podes também selecionar uma fotografia opcional para cada participante; as fotografias só ficam em memória durante a partida e não são guardadas.
2. Em cada turno, lança dois dados e move o peão pelas 40 casas. Ao passar pelo Início, recebe 200 €.
3. As casas de localidades e transportes podem ser compradas. Quem parar numa propriedade alheia paga renda.
4. Ter todas as propriedades de um grupo duplica a renda desse grupo. Numa propriedade do grupo completo, o proprietário pode comprar até três melhorias; o desenvolvimento tem de ficar equilibrado entre as propriedades do grupo.
5. As cartas da Margem e da Comunidade podem dar ou retirar dinheiro, cobrar por propriedade ou deslocar o jogador. Taxas, rendas e encargos de carta variam com a dificuldade.
6. Quem não conseguir pagar uma dívida entra em falência. As propriedades passam para o credor ou regressam ao banco. Vence o último jogador ainda em jogo.
7. O recorde é o maior património alcançado: dinheiro disponível, preço de compra das propriedades e metade do custo de cada melhoria. Fica guardado em `~/.monopolio-margem-sul/recorde.properties` no computador local. Os registos da versão anterior continuam a ser lidos.

## Grupos de localidades

As 22 localidades compráveis estão divididas por oito grupos de cor, um por concelho: Almada (Cacilhas e Costa da Caparica), Seixal, Barreiro, Moita, Montijo, Setúbal, Palmela e Sesimbra (Quinta do Conde e Sesimbra). Os outros seis grupos têm três localidades cada. Os quatro transportes formam um grupo separado: os terminais fluviais de Cacilhas e do Barreiro, a Fertagus e Comboios de Portugal.

## Estrutura

- Pacote do modelo (`modelo/`): tabuleiro, propriedades, jogadores, cartas, dados e regras da partida; não depende de JavaFX.
- Pacote de controlo (`controlo/`): coordena as ações da interface e guarda o recorde.
- Pacote da interface gráfica (`interfacegrafica/`): menu, tabuleiro e interface JavaFX.
- `src/main/resources/imagens/logotipo-margem-sul.png`: logótipo fornecido pelo grupo, usado no menu, no tabuleiro e no ícone da janela.
- `documentacao/relatorio.md`: relatório editável do projeto.
- `documentacao/diagrama-classes.puml`: diagrama UML em PlantUML.
- `documentacao/esboco-interface.svg`: esboço da janela principal para o relatório.

## Documentação do projeto

As fontes do diagrama e do esboço estão em `documentacao/`. Para gerar a documentação JavaDoc, executa `mvn javadoc:javadoc`; os ficheiros HTML são criados em `target/site/apidocs/`.
