package pt.poo.margemsul.modelo;

/** Casa que envia o jogador para a prisão. */
public final class GoToJailSpace extends ActionSpace {
    /** Cria a casa Vai para a Prisão. */
    public GoToJailSpace() { super("Vai para a Prisão", "Penalização"); }

    @Override
    public void resolver(GameSession jogo, Player jogador) {
        jogador.enviarParaPrisao();
        jogo.definirMensagemEstado(jogador.nome() + " vai para a prisão. Pode tentar lançar duplos ou pagar 50 € para sair.");
    }
}
