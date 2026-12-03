package pt.poo.margemsul.modelo;

import java.util.Locale;

/** Configura os valores económicos usados durante uma partida. */
public enum NivelDificuldade {
    /** Mais capital inicial e rendas e encargos mais baixos. */
    FACIL("Fácil", 1_800, 0.80, 0.75),
    /** Capital e regras económicas equilibrados. */
    NORMAL("Normal", 1_500, 1.00, 1.00),
    /** Menos capital inicial e rendas e encargos mais elevados. */
    DIFICIL("Difícil", 1_000, 1.25, 1.20);

    private final String nomeApresentacao;
    private final int saldoInicial;
    private final double multiplicadorRenda;
    private final double multiplicadorEncargo;

    NivelDificuldade(String nomeApresentacao, int saldoInicial, double multiplicadorRenda, double multiplicadorEncargo) {
        this.nomeApresentacao = nomeApresentacao;
        this.saldoInicial = saldoInicial;
        this.multiplicadorRenda = multiplicadorRenda;
        this.multiplicadorEncargo = multiplicadorEncargo;
    }

    /** @return nome apresentado na interface */
    public String nomeApresentacao() { return nomeApresentacao; }

    /** @return dinheiro inicial de cada jogador */
    public int saldoInicial() { return saldoInicial; }

    /** @return nome e capital inicial apresentados no seletor de dificuldade */
    public String rotuloSelecao() {
        return nomeApresentacao + " · " + String.format(Locale.forLanguageTag("pt-PT"), "%,d €", saldoInicial);
    }

    /** @return multiplicador de rendas */
    public double multiplicadorRenda() { return multiplicadorRenda; }

    /** @return multiplicador de taxas e cartas negativas */
    public double multiplicadorEncargo() { return multiplicadorEncargo; }

    /** Aplica o fator do nível a um encargo, arredondando ao euro. */
    public int ajustarEncargo(int valor) {
        return (int) Math.round(valor * multiplicadorEncargo);
    }
}
