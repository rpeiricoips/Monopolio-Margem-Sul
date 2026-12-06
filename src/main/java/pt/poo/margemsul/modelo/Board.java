package pt.poo.margemsul.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Board com quarenta casas inspiradas em localidades e transportes da Margem Sul. */
public final class Board {
    /** Número de casas do percurso. */
    public static final int NUMERO_CASAS = 40;
    private final List<BoardSpace> casas;
    private final CardDeck baralhoMargem;
    private final CardDeck baralhoComunidade;

    private Board() {
        baralhoMargem = new CardDeck(List.of(
                new MoneyCard("A festa da cidade correu bem: recebe 120 €.", 120),
                new MoneyCard("Reparação do barco: paga 90 €.", -90),
                new MoneyCard("Recebeste um prémio de turismo: recebe 180 €.", 180),
                new MovementCard("Segue para Cacilhas.", 1),
                new MovementCard("Segue para Alto da Guerra. Se passares pelo Início, recebe 200 €.", 29),
                new PropertyChargeCard("Obras nas propriedades: paga 25 € por cada uma.", 25),
                new MoneyCard("Um evento local trouxe 70 €.", 70),
                new MoneyCard("Taxa de licenciamento: paga 110 €.", -110)));
        baralhoComunidade = new CardDeck(List.of(
                new MoneyCard("Recebeste uma bolsa comunitária de 100 €.", 100),
                new MoneyCard("Paga 60 € para uma iniciativa local.", -60),
                new MoneyCard("Devolução de impostos: recebe 140 €.", 140),
                new MovementCard("Segue para Coina, no concelho do Barreiro.", 13),
                new MovementCard("Volta ao Início e recebe 200 €.", 0),
                new PropertyChargeCard("Pequenas reparações: paga 15 € por propriedade.", 15),
                new MoneyCard("Ganhaste um concurso municipal: recebe 80 €.", 80),
                new MoneyCard("Paga 130 € de despesas inesperadas.", -130)));

        List<BoardSpace> casasCriadas = new ArrayList<>(NUMERO_CASAS);
        casasCriadas.add(new StartSpace());
        casasCriadas.add(propriedade("Cacilhas", PropertyGroup.ALMADA, 60, 12, 50));
        casasCriadas.add(carta("Carta da Comunidade", baralhoComunidade));
        casasCriadas.add(propriedade("Costa da Caparica", PropertyGroup.ALMADA, 80, 16, 50));
        casasCriadas.add(new TaxSpace("Taxa Turística", 150));
        casasCriadas.add(propriedade("Terminal Fluvial de Cacilhas", PropertyGroup.TRANSPORTES, 200, 25, 0));
        casasCriadas.add(propriedade("Amora", PropertyGroup.SEIXAL, 120, 24, 60));
        casasCriadas.add(carta("Carta da Margem", baralhoMargem));
        casasCriadas.add(propriedade("Corroios", PropertyGroup.SEIXAL, 140, 28, 70));
        casasCriadas.add(propriedade("Fernão Ferro", PropertyGroup.SEIXAL, 160, 32, 80));
        casasCriadas.add(new JailSpace());
        casasCriadas.add(propriedade("Lavradio", PropertyGroup.BARREIRO, 180, 36, 90));
        casasCriadas.add(new TaxSpace("Taxa Municipal", 120));
        casasCriadas.add(propriedade("Santo André", PropertyGroup.BARREIRO, 200, 40, 100));
        casasCriadas.add(propriedade("Coina", PropertyGroup.BARREIRO, 220, 44, 110));
        casasCriadas.add(propriedade("Fertagus", PropertyGroup.TRANSPORTES, 200, 25, 0));
        casasCriadas.add(propriedade("Alhos Vedros", PropertyGroup.MOITA, 220, 44, 110));
        casasCriadas.add(carta("Carta da Comunidade", baralhoComunidade));
        casasCriadas.add(propriedade("Baixa da Banheira", PropertyGroup.MOITA, 240, 48, 120));
        casasCriadas.add(propriedade("Vale da Amoreira", PropertyGroup.MOITA, 260, 52, 130));
        casasCriadas.add(new ParkingSpace());
        casasCriadas.add(propriedade("Canha", PropertyGroup.MONTIJO, 260, 52, 130));
        casasCriadas.add(carta("Carta da Margem", baralhoMargem));
        casasCriadas.add(propriedade("Sarilhos Grandes", PropertyGroup.MONTIJO, 280, 56, 140));
        casasCriadas.add(propriedade("Afonsoeiro", PropertyGroup.MONTIJO, 300, 60, 150));
        casasCriadas.add(propriedade("Terminal Fluvial do Barreiro", PropertyGroup.TRANSPORTES, 200, 25, 0));
        casasCriadas.add(propriedade("Azeitão", PropertyGroup.SETUBAL, 300, 60, 150));
        casasCriadas.add(propriedade("Praias do Sado", PropertyGroup.SETUBAL, 320, 64, 160));
        casasCriadas.add(new TaxSpace("Portagem da Ponte", 100));
        casasCriadas.add(propriedade("Alto da Guerra", PropertyGroup.SETUBAL, 350, 70, 175));
        casasCriadas.add(new GoToJailSpace());
        casasCriadas.add(propriedade("Pinhal Novo", PropertyGroup.PALMELA, 350, 70, 175));
        casasCriadas.add(propriedade("Quinta do Anjo", PropertyGroup.PALMELA, 380, 76, 190));
        casasCriadas.add(carta("Carta da Comunidade", baralhoComunidade));
        casasCriadas.add(propriedade("Palmela", PropertyGroup.PALMELA, 400, 80, 200));
        casasCriadas.add(propriedade("Comboios de Portugal", PropertyGroup.TRANSPORTES, 200, 25, 0));
        casasCriadas.add(carta("Carta da Margem", baralhoMargem));
        casasCriadas.add(propriedade("Quinta do Conde", PropertyGroup.SESIMBRA, 450, 90, 225));
        casasCriadas.add(new TaxSpace("Taxa de Luxo", 250));
        casasCriadas.add(propriedade("Sesimbra", PropertyGroup.SESIMBRA, 500, 100, 250));
        casas = Collections.unmodifiableList(casasCriadas);
    }

    /** Cria a configuração padrão de tabuleiro e baralhos. */
    public static Board criarPadrao() { return new Board(); }

    /** @return casas do tabuleiro, na ordem do percurso */
    public List<BoardSpace> casas() { return casas; }

    /** @return casa na posição indicada */
    public BoardSpace casaNaPosicao(int posicao) { return casas.get(posicao); }

    /** @return todas as propriedades, incluindo os transportes */
    public List<PropertySpace> propriedades() {
        return casas.stream().filter(PropertySpace.class::isInstance).map(PropertySpace.class::cast).toList();
    }

    private static PropertySpace propriedade(String nome, PropertyGroup grupo, int preco, int renda, int custoMelhoria) {
        return new PropertySpace(nome, grupo, preco, renda, custoMelhoria);
    }

    private static CardSpace carta(String nome, CardDeck baralho) { return new CardSpace(nome, baralho); }

}
