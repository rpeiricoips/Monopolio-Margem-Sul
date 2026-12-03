package pt.poo.margemsul.modelo;

/** Carta que desloca o jogador para uma casa específica do tabuleiro. */
public final class CartaDeslocacao extends CartaJogo {
    private final int destino;

    /** Cria uma carta de deslocação para uma posição válida. */
    public CartaDeslocacao(String descricao, int destino) {
        super(descricao);
        if (destino < 0 || destino >= Tabuleiro.NUMERO_CASAS) {
            throw new IllegalArgumentException("Destino da carta fora do tabuleiro.");
        }
        this.destino = destino;
    }

    @Override
    public void aplicar(SessaoJogo jogo, Jogador jogador) {
        jogo.viajarPorCarta(jogador, destino, descricao());
    }
}
