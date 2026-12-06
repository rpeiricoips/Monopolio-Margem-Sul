package pt.poo.margemsul.modelo;

/** Casa de sorte ou comunidade que retira cartas de um baralho. */
public final class CardSpace extends ActionSpace {
    private final CardDeck baralho;

    /** Cria uma casa ligada a um baralho. */
    public CardSpace(String nome, CardDeck baralho) {
        super(nome, "Carta");
        this.baralho = baralho;
    }

    @Override
    public void resolver(GameSession jogo, Player jogador) {
        jogo.retirarCarta(baralho, jogador);
    }
}
