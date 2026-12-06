package pt.poo.margemsul.modelo;

/** Carta de evento que credita ou cobra dinheiro. */
public final class CartaMonetaria extends CartaJogo {
    private final int valor;

    /** @param descricao mensagem da carta @param valor positivo para prémio, negativo para encargo */
    public CartaMonetaria(String descricao, int valor) {
        super(descricao);
        this.valor = valor;
    }

    /** @return valor base da carta, positivo para prémio e negativo para encargo */
    public int valor() { return valor; }

    @Override
    public void aplicar(SessaoJogo jogo, Jogador jogador) {
        if (valor >= 0) {
            jogo.creditar(jogador, valor, descricao());
        } else {
            jogo.cobrar(jogador, jogo.dificuldade().ajustarEncargo(-valor), null, descricao());
        }
    }
}
