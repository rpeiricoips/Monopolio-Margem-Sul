package pt.poo.margemsul.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Tabuleiro com quarenta casas inspiradas em localidades e transportes da Margem Sul. */
public final class Tabuleiro {
    /** Número de casas do percurso. */
    public static final int NUMERO_CASAS = 40;
    private final List<CasaTabuleiro> casas;
    private final BaralhoCartas baralhoMargem;
    private final BaralhoCartas baralhoComunidade;

    private Tabuleiro() {
        baralhoMargem = new BaralhoCartas(List.of(
                new CartaMonetaria("A festa da cidade correu bem: recebe 120 €.", 120),
                new CartaMonetaria("Reparação do barco: paga 90 €.", -90),
                new CartaMonetaria("Recebeste um prémio de turismo: recebe 180 €.", 180),
                new CartaDeslocacao("Segue para Cacilhas.", 1),
                new CartaDeslocacao("Visita Setúbal. Se passares pelo Início, recebe 200 €.", 31),
                new CartaEncargoPropriedade("Obras nas propriedades: paga 25 € por cada uma.", 25),
                new CartaMonetaria("Um evento local trouxe 70 €.", 70),
                new CartaMonetaria("Taxa de licenciamento: paga 110 €.", -110)));
        baralhoComunidade = new BaralhoCartas(List.of(
                new CartaMonetaria("Recebeste uma bolsa comunitária de 100 €.", 100),
                new CartaMonetaria("Paga 60 € para uma iniciativa local.", -60),
                new CartaMonetaria("Devolução de impostos: recebe 140 €.", 140),
                new CartaDeslocacao("Segue para o Barreiro.", 16),
                new CartaDeslocacao("Volta ao Início e recebe 200 €.", 0),
                new CartaEncargoPropriedade("Pequenas reparações: paga 15 € por propriedade.", 15),
                new CartaMonetaria("Ganhaste um concurso municipal: recebe 80 €.", 80),
                new CartaMonetaria("Paga 130 € de despesas inesperadas.", -130)));

        List<CasaTabuleiro> casasCriadas = new ArrayList<>(NUMERO_CASAS);
        casasCriadas.add(new CasaInicio());
        casasCriadas.add(propriedade("Cacilhas", GrupoPropriedade.ALMADA, 60, 12, 50));
        casasCriadas.add(carta("Carta da Comunidade", baralhoComunidade));
        casasCriadas.add(propriedade("Almada Velha", GrupoPropriedade.ALMADA, 80, 16, 50));
        casasCriadas.add(new CasaTaxa("Taxa Municipal", 120));
        casasCriadas.add(propriedade("Terminal Fluvial de Cacilhas", GrupoPropriedade.TRANSPORTES, 200, 25, 0));
        casasCriadas.add(propriedade("Costa da Caparica", GrupoPropriedade.PRAIAS, 100, 20, 50));
        casasCriadas.add(carta("Carta da Margem", baralhoMargem));
        casasCriadas.add(propriedade("Trafaria", GrupoPropriedade.PRAIAS, 100, 20, 50));
        casasCriadas.add(propriedade("Fonte da Telha", GrupoPropriedade.PRAIAS, 120, 24, 60));
        casasCriadas.add(new CasaPrisao());
        casasCriadas.add(propriedade("Corroios", GrupoPropriedade.SEIXAL, 140, 28, 70));
        casasCriadas.add(propriedade("Metro Sul do Tejo", GrupoPropriedade.TRANSPORTES, 200, 25, 0));
        casasCriadas.add(propriedade("Amora", GrupoPropriedade.SEIXAL, 140, 28, 70));
        casasCriadas.add(propriedade("Seixal", GrupoPropriedade.SEIXAL, 160, 32, 80));
        casasCriadas.add(propriedade("Fertagus do Fogueteiro", GrupoPropriedade.TRANSPORTES, 200, 25, 0));
        casasCriadas.add(propriedade("Barreiro", GrupoPropriedade.BARREIRO_MOITA, 180, 36, 90));
        casasCriadas.add(carta("Carta da Comunidade", baralhoComunidade));
        casasCriadas.add(propriedade("Lavradio", GrupoPropriedade.BARREIRO_MOITA, 180, 36, 90));
        casasCriadas.add(propriedade("Moita", GrupoPropriedade.BARREIRO_MOITA, 200, 40, 100));
        casasCriadas.add(new CasaEstacionamento());
        casasCriadas.add(propriedade("Montijo", GrupoPropriedade.MONTIJO, 220, 44, 110));
        casasCriadas.add(carta("Carta da Margem", baralhoMargem));
        casasCriadas.add(propriedade("Alcochete", GrupoPropriedade.MONTIJO, 220, 44, 110));
        casasCriadas.add(propriedade("Samouco", GrupoPropriedade.MONTIJO, 240, 48, 120));
        casasCriadas.add(propriedade("Terminal Fluvial do Barreiro", GrupoPropriedade.TRANSPORTES, 200, 25, 0));
        casasCriadas.add(propriedade("Sesimbra", GrupoPropriedade.SESIMBRA, 260, 52, 130));
        casasCriadas.add(propriedade("Azeitão", GrupoPropriedade.SESIMBRA, 260, 52, 130));
        casasCriadas.add(new CasaTaxa("Taxa Turística", 150));
        casasCriadas.add(propriedade("Palmela", GrupoPropriedade.PALMELA_SETUBAL, 280, 56, 140));
        casasCriadas.add(new CasaVaiParaPrisao());
        casasCriadas.add(propriedade("Setúbal", GrupoPropriedade.PALMELA_SETUBAL, 300, 60, 150));
        casasCriadas.add(carta("Carta da Comunidade", baralhoComunidade));
        casasCriadas.add(propriedade("Quinta do Conde", GrupoPropriedade.SESIMBRA, 280, 56, 140));
        casasCriadas.add(propriedade("Pinhal Novo", GrupoPropriedade.PALMELA_SETUBAL, 300, 60, 150));
        casasCriadas.add(propriedade("Fertagus de Setúbal", GrupoPropriedade.TRANSPORTES, 200, 25, 0));
        casasCriadas.add(carta("Carta da Margem", baralhoMargem));
        casasCriadas.add(propriedade("Afonsoeiro", GrupoPropriedade.MONTIJO, 350, 70, 175));
        casasCriadas.add(carta("Carta da Comunidade", baralhoComunidade));
        casasCriadas.add(propriedade("Quinta do Anjo", GrupoPropriedade.PALMELA_SETUBAL, 400, 80, 200));
        casas = Collections.unmodifiableList(casasCriadas);
    }

    /** Cria a configuração padrão de tabuleiro e baralhos. */
    public static Tabuleiro criarPadrao() { return new Tabuleiro(); }

    /** @return casas do tabuleiro, na ordem do percurso */
    public List<CasaTabuleiro> casas() { return casas; }

    /** @return casa na posição indicada */
    public CasaTabuleiro casaNaPosicao(int posicao) { return casas.get(posicao); }

    /** @return todas as propriedades, incluindo os transportes */
    public List<CasaPropriedade> propriedades() {
        return casas.stream().filter(CasaPropriedade.class::isInstance).map(CasaPropriedade.class::cast).toList();
    }

    private static CasaPropriedade propriedade(String nome, GrupoPropriedade grupo, int preco, int renda, int custoMelhoria) {
        return new CasaPropriedade(nome, grupo, preco, renda, custoMelhoria);
    }

    private static CasaCarta carta(String nome, BaralhoCartas baralho) { return new CasaCarta(nome, baralho); }

}
