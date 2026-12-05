package pt.poo.margemsul.modelo;

/** Casa que envia o jogador para a prisão. */
public final class CasaVaiParaPrisao extends CasaAcao {
    /** Cria a casa Vai para a Prisão. */
    public CasaVaiParaPrisao() { super("Vai para a Prisão", "Penalização"); }

    @Override
    public void resolver(SessaoJogo jogo, Jogador jogador) {
        jogador.enviarParaPrisao();
        jogo.definirMensagemEstado(jogador.nome() + " vai para a prisão. Pode tentar lançar duplos ou pagar 50 € para sair.");
    }
}
