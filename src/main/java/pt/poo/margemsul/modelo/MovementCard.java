package pt.poo.margemsul.modelo;

/** Carta que desloca o jogador para uma casa específica do tabuleiro. */
public final class MovementCard extends GameCard {
    private final int destino;

    /** Cria uma carta de deslocação para uma posição válida. */
    public MovementCard(String descricao, int destino) {
        super(descricao);
        if (destino < 0 || destino >= Board.NUMERO_CASAS) {
            throw new IllegalArgumentException("Destino da carta fora do tabuleiro.");
        }
        this.destino = destino;
    }

    @Override
    public void aplicar(GameSession jogo, Player jogador) {
        jogo.viajarPorCarta(jogador, destino, descricao());
    }
}
