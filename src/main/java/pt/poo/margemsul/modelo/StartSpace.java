package pt.poo.margemsul.modelo;

/** Casa de partida; o prémio por passagem é atribuído pela sessão. */
public final class StartSpace extends ActionSpace {
    /** Cria a casa Início. */
    public StartSpace() { super("Início", "Partida"); }

    @Override
    public void resolver(GameSession jogo, Player jogador) {
        jogo.definirMensagemEstado(jogador.nome() + " chegou ao Início.");
    }
}
