package pt.poo.margemsul.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Representa uma pessoa participante e o seu estado económico na partida. */
public final class Jogador {
    private final String nome;
    private final String cor;
    private final List<CasaPropriedade> propriedades = new ArrayList<>();
    private int saldo;
    private int posicao;
    private boolean falido;
    private boolean perdeProximoTurno;

    /** Cria um jogador com o capital inicial definido pela dificuldade. */
    public Jogador(String nome, String cor, int saldoInicial) {
        this.nome = nome;
        this.cor = cor;
        this.saldo = saldoInicial;
    }

    /** @return nome escolhido pelo participante */
    public String nome() { return nome; }

    /** @return cor do peão */
    public String cor() { return cor; }

    /** @return dinheiro disponível */
    public int saldo() { return saldo; }

    /** @return casa atual, de 0 a 39 */
    public int posicao() { return posicao; }

    /** @return verdadeiro quando o jogador foi eliminado por falência */
    public boolean estaFalido() { return falido; }

    /** @return propriedades atualmente detidas */
    public List<CasaPropriedade> propriedades() { return Collections.unmodifiableList(propriedades); }

    /** @return se o jogador tem de perder o próximo turno */
    public boolean perdeProximoTurno() { return perdeProximoTurno; }

    /** Credita um valor não negativo. */
    public void creditar(int valor) {
        if (valor < 0) throw new IllegalArgumentException("O crédito não pode ser negativo.");
        saldo = Math.addExact(saldo, valor);
    }

    /** Debita um valor não negativo se houver dinheiro suficiente. */
    public boolean debitar(int valor) {
        if (valor < 0) throw new IllegalArgumentException("O débito não pode ser negativo.");
        if (valor > saldo) return false;
        saldo -= valor;
        return true;
    }

    /** Altera a posição do jogador. */
    public void moverPara(int novaPosicao) { posicao = novaPosicao; }

    /** Regista uma propriedade no património do jogador. */
    void adicionarPropriedade(CasaPropriedade propriedade) { propriedades.add(propriedade); }

    /** Remove uma propriedade do património do jogador. */
    void removerPropriedade(CasaPropriedade propriedade) { propriedades.remove(propriedade); }

    /** Marca a falência e deixa o jogador sem dinheiro. */
    void declararFalencia() { falido = true; saldo = 0; }

    /** Marca ou limpa o turno de suspensão. */
    void definirPerdaProximoTurno(boolean perdeProximoTurno) { this.perdeProximoTurno = perdeProximoTurno; }

    /** @return património calculado com dinheiro, propriedades e melhorias */
    public int patrimonioLiquido() {
        int somaDados = saldo;
        for (CasaPropriedade propriedade : propriedades) {
            somaDados += propriedade.precoCompra() + propriedade.nivel() * (propriedade.custoMelhoria() / 2);
        }
        return somaDados;
    }
}
