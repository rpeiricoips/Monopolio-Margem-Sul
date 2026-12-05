package pt.poo.margemsul.modelo;

/** Casa de partida; o prémio por passagem é atribuído pela sessão. */
public final class CasaInicio extends CasaAcao {
    /** Cria a casa Início. */
    public CasaInicio() { super("Início", "Partida"); }

    @Override
    public void resolver(SessaoJogo jogo, Jogador jogador) {
        jogo.definirMensagemEstado(jogador.nome() + " chegou ao Início.");
    }
}
