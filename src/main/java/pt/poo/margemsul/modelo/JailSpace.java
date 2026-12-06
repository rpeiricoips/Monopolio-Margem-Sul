package pt.poo.margemsul.modelo;

/** Casa de visita, sem penalização para o jogador que nela pára. */
public final class JailSpace extends ActionSpace {
    /** Cria a casa de visita à prisão. */
    public JailSpace() { super("Visita à Prisão", "Visita"); }

    @Override
    public void resolver(GameSession jogo, Player jogador) {
        jogo.definirMensagemEstado(jogador.nome() + " está apenas de visita à prisão.");
    }
}
