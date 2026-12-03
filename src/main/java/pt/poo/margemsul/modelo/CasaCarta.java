package pt.poo.margemsul.modelo;

/** Casa de sorte ou comunidade que retira cartas de um baralho. */
public final class CasaCarta extends CasaAcao {
    private final BaralhoCartas baralho;

    /** Cria uma casa ligada a um baralho. */
    public CasaCarta(String nome, BaralhoCartas baralho) {
        super(nome, "Carta");
        this.baralho = baralho;
    }

    @Override
    public void resolver(SessaoJogo jogo, Jogador jogador) {
        jogo.retirarCarta(baralho, jogador);
    }
}
