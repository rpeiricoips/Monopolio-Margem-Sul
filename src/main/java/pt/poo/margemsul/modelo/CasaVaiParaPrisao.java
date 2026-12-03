package pt.poo.margemsul.modelo;

/** Casa que envia o jogador para a prisão e suspende o seu próximo turno. */
public final class CasaVaiParaPrisao extends CasaAcao {
    /** Cria a casa Vai para a Prisão. */
    public CasaVaiParaPrisao() { super("Vai para a Prisão", "Penalização"); }

    @Override
    public void resolver(SessaoJogo jogo, Jogador jogador) {
        jogador.moverPara(SessaoJogo.POSICAO_PRISAO);
        jogador.definirPerdaProximoTurno(true);
        jogo.adicionarMensagem(jogador.nome() + " vai para a prisão e perde o próximo turno.");
    }
}
