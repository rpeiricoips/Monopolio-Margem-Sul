package pt.poo.margemsul.controlo;

import java.util.List;
import pt.poo.margemsul.modelo.DifficultyLevel;
import pt.poo.margemsul.modelo.GameSession;
import pt.poo.margemsul.modelo.HighScore;
import pt.poo.margemsul.modelo.Player;
import pt.poo.margemsul.modelo.TurnResult;
import pt.poo.margemsul.modelo.PropertySpace;

/** Liga as ações da interface ao modelo e mantém o registo da pontuação máxima. */
public final class GameController {
    private final HighScoreStorage armazenamentoRecorde;
    private final GameSession sessao;

    /** Inicia uma nova sessão e avalia o capital inicial para o recorde local. */
    public GameController(List<String> nomesJogadores, DifficultyLevel dificuldade, HighScoreStorage armazenamentoRecorde) {
        this.armazenamentoRecorde = armazenamentoRecorde;
        this.sessao = new GameSession(nomesJogadores, dificuldade);
        atualizarRecorde();
    }

    /** @return sessão ativa, usada pelas vistas para desenhar o estado */
    public GameSession sessao() { return sessao; }

    /** @return recorde atualmente guardado */
    public HighScore recorde() { return armazenamentoRecorde.carregar(); }

    /** @return eventual falha recente de leitura ou gravação */
    public String avisoArmazenamento() { return armazenamentoRecorde.ultimoErro(); }

    /** Lança os dados e atualiza o recorde, se necessário. */
    public TurnResult lancarDados() {
        TurnResult resultado = sessao.lancarDados();
        atualizarRecorde();
        return resultado;
    }

    /** Compra a propriedade pendente e atualiza o recorde. */
    public void comprarPropriedade() {
        sessao.comprarPropriedadePendente();
        atualizarRecorde();
    }

    /** Paga a fiança e liberta o jogador antes do lançamento. */
    public void pagarFianca() {
        sessao.pagarFianca();
        atualizarRecorde();
    }

    /** Paga a renda pendente e atualiza o recorde. */
    public void pagarRendaPendente() {
        sessao.pagarRendaPendente();
        atualizarRecorde();
    }

    /** Vende uma propriedade ao banco para ajudar a pagar uma renda. */
    public int venderPropriedadeParaBanco(PropertySpace propriedade) {
        int valor = sessao.venderPropriedadeParaBanco(propriedade);
        atualizarRecorde();
        return valor;
    }

    /** Transfere uma propriedade ao credor como pagamento da renda pendente. */
    public void entregarPropriedadeComoRenda(PropertySpace propriedade) {
        sessao.entregarPropriedadeComoRenda(propriedade);
        atualizarRecorde();
    }

    /** Declara falência por não conseguir pagar a renda pendente. */
    public void declararFalenciaPorRenda() {
        sessao.declararFalenciaPorRenda();
        atualizarRecorde();
    }

    /** Constrói uma melhoria e atualiza o recorde. */
    public void melhorarPropriedade() {
        sessao.construirPropriedadeAtual();
        atualizarRecorde();
    }

    /** Conclui o trade aceite pelos dois participantes e atualiza os recordes. */
    public void concluirTrade(Player outroJogador, List<PropertySpace> propriedadesOferecidas,
                              int dinheiroOferecido, List<PropertySpace> propriedadesRecebidas,
                              int dinheiroRecebido) {
        sessao.concluirTrade(outroJogador, propriedadesOferecidas, dinheiroOferecido,
                propriedadesRecebidas, dinheiroRecebido);
        atualizarRecorde();
    }

    /** Valida uma proposta antes de ser apresentada ao outro participante. */
    public void validarTrade(Player outroJogador, List<PropertySpace> propriedadesOferecidas,
                             int dinheiroOferecido, List<PropertySpace> propriedadesRecebidas,
                             int dinheiroRecebido) {
        sessao.validarTrade(outroJogador, propriedadesOferecidas, dinheiroOferecido,
                propriedadesRecebidas, dinheiroRecebido);
    }

    /** Termina o turno e atualiza o recorde. */
    public void terminarTurno() {
        sessao.terminarTurno();
        atualizarRecorde();
    }

    private void atualizarRecorde() {
        for (Player jogador : sessao.jogadores()) {
            if (!jogador.estaFalido()) armazenamentoRecorde.registarSeSuperior(
                    jogador.nome(), jogador.patrimonioLiquido(), sessao.dificuldade());
        }
    }
}
