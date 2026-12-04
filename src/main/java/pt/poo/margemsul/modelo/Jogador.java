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
    private boolean preso;
    private int tentativasPrisao;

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

    /** @return verdadeiro quando o jogador está preso na casa da prisão */
    public boolean estaPreso() { return preso; }

    /** @return tentativas falhadas para sair da prisão */
    public int tentativasPrisao() { return tentativasPrisao; }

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
    void declararFalencia() {
        falido = true;
        saldo = 0;
        libertarDaPrisao();
    }

    /** Envia o jogador para a prisão e reinicia as tentativas de saída. */
    void enviarParaPrisao() {
        posicao = SessaoJogo.POSICAO_PRISAO;
        preso = true;
        tentativasPrisao = 0;
    }

    /** Regista uma tentativa falhada de lançamento de duplos. */
    void registarTentativaPrisao() {
        if (preso) tentativasPrisao++;
    }

    /** Liberta o jogador e limpa as tentativas de prisão. */
    void libertarDaPrisao() {
        preso = false;
        tentativasPrisao = 0;
    }

    /** @return património calculado com dinheiro, propriedades e melhorias */
    public int patrimonioLiquido() {
        int somaDados = saldo;
        for (CasaPropriedade propriedade : propriedades) {
            somaDados += propriedade.precoCompra() + propriedade.nivel() * (propriedade.custoMelhoria() / 2);
        }
        return somaDados;
    }
}
