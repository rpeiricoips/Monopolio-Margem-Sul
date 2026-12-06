package pt.poo.margemsul.modelo;

/** Casa de estacionamento que atribui um pequeno prémio ao jogador. */
public final class ParkingSpace extends ActionSpace {
    /** Cria a casa Parque Livre. */
    public ParkingSpace() { super("Parque Livre", "Bónus"); }

    @Override
    public void resolver(GameSession jogo, Player jogador) {
        jogo.creditar(jogador, 100, "bónus do Parque Livre");
    }
}
