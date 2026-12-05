package pt.poo.margemsul.modelo;

/** Casa de visita, sem penalização para o jogador que nela pára. */
public final class CasaPrisao extends CasaAcao {
    /** Cria a casa de visita à prisão. */
    public CasaPrisao() { super("Visita à Prisão", "Visita"); }

    @Override
    public void resolver(SessaoJogo jogo, Jogador jogador) {
        jogo.definirMensagemEstado(jogador.nome() + " está apenas de visita à prisão.");
    }
}
