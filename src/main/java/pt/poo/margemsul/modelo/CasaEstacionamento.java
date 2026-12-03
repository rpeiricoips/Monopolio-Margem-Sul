package pt.poo.margemsul.modelo;

/** Casa de estacionamento que atribui um pequeno prémio ao jogador. */
public final class CasaEstacionamento extends CasaAcao {
    /** Cria a casa Parque Livre. */
    public CasaEstacionamento() { super("Parque Livre", "Bónus"); }

    @Override
    public void resolver(SessaoJogo jogo, Jogador jogador) {
        jogo.creditar(jogador, 100, "bónus do Parque Livre");
    }
}
