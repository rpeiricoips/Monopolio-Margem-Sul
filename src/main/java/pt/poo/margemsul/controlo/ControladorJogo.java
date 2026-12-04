package pt.poo.margemsul.controlo;

import java.util.List;
import pt.poo.margemsul.modelo.NivelDificuldade;
import pt.poo.margemsul.modelo.SessaoJogo;
import pt.poo.margemsul.modelo.Recorde;
import pt.poo.margemsul.modelo.Jogador;
import pt.poo.margemsul.modelo.ResultadoTurno;

/** Liga as ações da interface ao modelo e mantém o registo da pontuação máxima. */
public final class ControladorJogo {
    private final ArmazenamentoRecorde armazenamentoRecorde;
    private final SessaoJogo sessao;

    /** Inicia uma nova sessão e avalia o capital inicial para o recorde local. */
    public ControladorJogo(List<String> nomesJogadores, NivelDificuldade dificuldade, ArmazenamentoRecorde armazenamentoRecorde) {
        this.armazenamentoRecorde = armazenamentoRecorde;
        this.sessao = new SessaoJogo(nomesJogadores, dificuldade);
        atualizarRecorde();
    }

    /** @return sessão ativa, usada pelas vistas para desenhar o estado */
    public SessaoJogo sessao() { return sessao; }

    /** @return recorde atualmente guardado */
    public Recorde recorde() { return armazenamentoRecorde.carregar(); }

    /** @return eventual falha recente de leitura ou gravação */
    public String avisoArmazenamento() { return armazenamentoRecorde.ultimoErro(); }

    /** Lança os dados e atualiza o recorde, se necessário. */
    public ResultadoTurno lancarDados() {
        ResultadoTurno resultado = sessao.lancarDados();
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

    /** Constrói uma melhoria e atualiza o recorde. */
    public void melhorarPropriedade() {
        sessao.construirPropriedadeAtual();
        atualizarRecorde();
    }

    /** Termina o turno e atualiza o recorde. */
    public void terminarTurno() {
        sessao.terminarTurno();
        atualizarRecorde();
    }

    private void atualizarRecorde() {
        for (Jogador jogador : sessao.jogadores()) {
            if (!jogador.estaFalido() && armazenamentoRecorde.registarSeSuperior(
                    jogador.nome(), jogador.patrimonioLiquido(), sessao.dificuldade())) {
                sessao.adicionarMensagem("Novo recorde local: " + jogador.nome() + " com " + jogador.patrimonioLiquido() + " €.");
            }
        }
    }
}
