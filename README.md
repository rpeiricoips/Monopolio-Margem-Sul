<<<<<<< HEAD
# Monopólio da Margem Sul

Jogo de tabuleiro local para 2 a 4 participantes, inspirado no Monopólio e ambientado em localidades e transportes da Margem Sul. Foi concebido para o projeto de Programação Orientada por Objetos 2026/27: Java, JavaFX, cartas, dados, níveis de dificuldade e recorde máximo persistente.

## Programas necessários

- JDK 21
- Apache Maven 3.9 ou superior
- Ligação à Internet na primeira compilação, para o Maven descarregar JavaFX e os plugins

## Como iniciar o jogo

Na pasta deste projeto, executar:

```powershell
mvn javafx:run
```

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

1. Escolhe 2 a 4 jogadores e o nível **Passeio** ou **Desafio**.
2. Em cada turno, lança dois dados e move o peão pelas 40 casas. Ao passar pelo Início, recebe 200 €.
3. As casas de localidades e transportes podem ser compradas. Quem parar numa propriedade alheia paga renda.
4. Ter todas as propriedades de um grupo duplica a renda desse grupo. Numa propriedade do grupo completo, o proprietário pode comprar até três melhorias; o desenvolvimento tem de ficar equilibrado entre as propriedades do grupo.
5. As cartas da Margem e da Comunidade podem dar ou retirar dinheiro, cobrar por propriedade ou deslocar o jogador. Taxas, rendas e encargos de carta variam com a dificuldade.
6. Quem não conseguir pagar uma dívida entra em falência. As propriedades passam para o credor ou regressam ao banco. Vence o último jogador ainda em jogo.
7. O recorde é o maior património alcançado: dinheiro disponível, preço de compra das propriedades e metade do custo de cada melhoria. Fica guardado em `~/.monopolio-margem-sul/recorde.properties` no computador local. Os registos da versão anterior continuam a ser lidos.

## Estrutura

- Pacote do modelo (`modelo/`): tabuleiro, propriedades, jogadores, cartas, dados e regras da partida; não depende de JavaFX.
- Pacote de controlo (`controlo/`): coordena as ações da interface e guarda o recorde.
- Pacote da interface gráfica (`interfacegrafica/`): menu, tabuleiro e interface JavaFX.
- `src/main/resources/imagens/logotipo-margem-sul.png`: logótipo fornecido pelo grupo, usado no menu, no tabuleiro e no ícone da janela.
- `documentacao/relatorio.md`: relatório editável do projeto.
- `documentacao/diagrama-classes.puml`: diagrama UML em PlantUML.
- `documentacao/esboco-interface.svg`: esboço da janela principal para o relatório.
- `entregaveis/pdf/relatorio-monopolio-margem-sul.pdf`: relatório final em PDF.
- `entregaveis/pptx/apresentacao-monopolio-margem-sul-2026-27.pptx`: apresentação de apoio com cerca de 10 minutos e notas para o apresentador.

## Documentação do projeto

O relatório final em PDF e a apresentação estão em `entregaveis/`. As fontes do diagrama e do esboço estão em `documentacao/`. Antes da entrega académica, preencher a identificação dos autores no relatório, gerar a JavaDoc com o comando mvn javadoc:javadoc e associar/publicar o projeto no repositório GitHub do grupo.
=======
# Monopolio-Margem-Sul
>>>>>>> eda2c83daf5635df611623abf3e08f9498cdc2a5
