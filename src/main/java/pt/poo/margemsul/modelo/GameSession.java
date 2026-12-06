package pt.poo.margemsul.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Coordena uma partida, valida ações e mantém o estado do tabuleiro. */
public final class GameSession {
    /** Valor recebido ao passar pelo Início. */
    public static final int BONUS_INICIO = 200;
    /** Índice da casa da prisão. */
    public static final int POSICAO_PRISAO = 10;
    /** Fiança para sair da prisão. */
    public static final int FIANCA_PRISAO = 50;
    private static final List<String> CORES_JOGADORES = List.of("#D94F4F", "#287E76", "#4361A6", "#D89122");

    private final Board tabuleiro;
    private final DifficultyLevel dificuldade;
    private final List<Player> jogadores;
    private final DiceRoller lancadorDados = new DiceRoller();
    private String mensagemEstado = "";
    private int indiceJogadorAtual;
    private int ronda = 1;
    private boolean jaLancouDados;
    private PropertySpace propriedadePendente;
    private PropertySpace propriedadeRendaPendente;
    private int valorRendaPendente;
    private DrawnCard ultimaCartaRetirada;
    private GameState estado = GameState.EM_CURSO;

    /** Cria uma partida nova com dois a quatro participantes únicos. */
    public GameSession(List<String> nomesJogadores, DifficultyLevel dificuldade) {
        if (nomesJogadores == null || nomesJogadores.size() < 2 || nomesJogadores.size() > 4) {
            throw new IllegalArgumentException("A partida precisa de 2 a 4 jogadores.");
        }
        if (dificuldade == null) throw new IllegalArgumentException("Escolhe um nível de dificuldade.");
        List<String> nomesNormalizados = nomesJogadores.stream().map(nome -> nome == null ? "" : nome.trim()).toList();
        if (nomesNormalizados.stream().anyMatch(String::isBlank)) {
            throw new IllegalArgumentException("O nome de cada jogador é obrigatório.");
        }
        if (nomesNormalizados.stream().anyMatch(nome -> nome.length() > 18)) {
            throw new IllegalArgumentException("Cada nome pode ter no máximo 18 caracteres.");
        }
        if (nomesNormalizados.stream().map(nome -> nome.toLowerCase(Locale.ROOT)).distinct().count() != nomesNormalizados.size()) {
            throw new IllegalArgumentException("Os nomes dos jogadores têm de ser diferentes.");
        }
        this.dificuldade = dificuldade;
        this.tabuleiro = Board.criarPadrao();
        List<Player> jogadoresCriados = new ArrayList<>();
        for (int i = 0; i < nomesNormalizados.size(); i++) {
            jogadoresCriados.add(new Player(nomesNormalizados.get(i), CORES_JOGADORES.get(i), dificuldade.saldoInicial()));
        }
        this.jogadores = jogadoresCriados;
        definirMensagemEstado("A partida começou no nível " + dificuldade.nomeApresentacao() + ".");
    }

    /** @return o tabuleiro desta partida */
    public Board tabuleiro() { return tabuleiro; }

    /** @return dificuldade ativa */
    public DifficultyLevel dificuldade() { return dificuldade; }

    /** @return participantes, incluindo jogadores eliminados */
    public List<Player> jogadores() { return Collections.unmodifiableList(jogadores); }

    /** @return jogador cujo turno está ativo */
    public Player jogadorAtual() { return jogadores.get(indiceJogadorAtual); }

    /** @return número da ronda atual */
    public int ronda() { return ronda; }

    /** @return estado da partida */
    public GameState estado() { return estado; }

    /** @return mensagem da ação mais recente */
    public String mensagemEstado() { return mensagemEstado; }

    /** @return propriedade pendente de compra, se existir */
    public PropertySpace propriedadePendente() { return propriedadePendente; }

    /** @return propriedade que originou a renda que ainda falta pagar */
    public PropertySpace propriedadeRendaPendente() { return propriedadeRendaPendente; }

    /** @return valor da renda que ainda falta pagar */
    public int valorRendaPendente() { return valorRendaPendente; }

    /** @return se há uma renda por resolver no turno atual */
    public boolean temRendaPendente() { return propriedadeRendaPendente != null; }

    /** @return dados da última carta retirada no lançamento atual, ou null */
    public DrawnCard ultimaCartaRetirada() { return ultimaCartaRetirada; }

    void definirPropriedadePendente(PropertySpace propriedade) { propriedadePendente = propriedade; }

    /** Regista a renda de uma propriedade alheia para a interface a apresentar antes da cobrança. */
    void registarRendaPendente(PropertySpace propriedade, Player devedor) {
        Player credor = propriedade.proprietario();
        propriedadeRendaPendente = propriedade;
        valorRendaPendente = propriedade.renda(dificuldade, possuiGrupoCompleto(credor, propriedade.grupo()));
        definirMensagemEstado(devedor.nome() + " tem de pagar " + valorRendaPendente + " € a " + credor.nome()
                + " pela renda de " + propriedade.nome() + ".");
    }

    /** Paga a renda pendente depois da confirmação do jogador. */
    public void pagarRendaPendente() {
        garantirPartidaAtiva();
        if (propriedadeRendaPendente == null) throw new IllegalStateException("Não há renda pendente para pagar.");
        Player devedor = jogadorAtual();
        if (devedor.saldo() < valorRendaPendente) {
            throw new IllegalStateException("Vende uma propriedade antes de pagar esta renda.");
        }
        Player credor = propriedadeRendaPendente.proprietario();
        cobrar(devedor, valorRendaPendente, credor, "renda de " + propriedadeRendaPendente.nome());
        limparRendaPendente();
    }

    /** Vende uma propriedade do jogador atual ao banco para obter dinheiro antes de pagar a renda. */
    public int venderPropriedadeParaBanco(PropertySpace propriedade) {
        garantirPartidaAtiva();
        if (propriedadeRendaPendente == null) throw new IllegalStateException("Não há renda pendente.");
        Player jogador = jogadorAtual();
        if (propriedade == null || propriedade.proprietario() != jogador
                || !jogador.propriedades().contains(propriedade)) {
            throw new IllegalArgumentException("Escolhe uma propriedade tua para vender.");
        }
        int valor = propriedade.valorLiquidacao();
        jogador.removerPropriedade(propriedade);
        propriedade.devolverAoBanco();
        jogador.creditar(valor);
        definirMensagemEstado(jogador.nome() + " vendeu " + propriedade.nome() + " ao banco por " + valor + " €.");
        return valor;
    }

    /** Entrega uma propriedade ao credor para liquidar a renda quando o saldo não chega. */
    public void entregarPropriedadeComoRenda(PropertySpace propriedade) {
        garantirPartidaAtiva();
        if (propriedadeRendaPendente == null) throw new IllegalStateException("Não há renda pendente.");
        Player devedor = jogadorAtual();
        if (devedor.saldo() >= valorRendaPendente) {
            throw new IllegalStateException("Só podes entregar uma propriedade quando não tens saldo suficiente para a renda.");
        }
        if (propriedade == null || propriedade.proprietario() != devedor
                || !devedor.propriedades().contains(propriedade)) {
            throw new IllegalArgumentException("Escolhe uma propriedade tua para entregar.");
        }
        Player credor = propriedadeRendaPendente.proprietario();
        devedor.removerPropriedade(propriedade);
        propriedade.definirProprietario(credor);
        credor.adicionarPropriedade(propriedade);
        definirMensagemEstado(devedor.nome() + " entregou " + propriedade.nome() + " a " + credor.nome()
                + " para pagar a renda de " + propriedadeRendaPendente.nome() + ".");
        limparRendaPendente();
    }

    /** Declara falência quando o jogador escolhe não vender mais propriedades para cobrir a renda. */
    public void declararFalenciaPorRenda() {
        garantirPartidaAtiva();
        if (propriedadeRendaPendente == null) throw new IllegalStateException("Não há renda pendente.");
        if (jogadorAtual().saldo() >= valorRendaPendente) {
            throw new IllegalStateException("Tens dinheiro suficiente para pagar a renda.");
        }
        Player credor = propriedadeRendaPendente.proprietario();
        cobrar(jogadorAtual(), valorRendaPendente, credor, "renda de " + propriedadeRendaPendente.nome());
        limparRendaPendente();
    }

    private void limparRendaPendente() {
        propriedadeRendaPendente = null;
        valorRendaPendente = 0;
    }

    /** @return se o jogador atual já lançou os dados neste turno */
    public boolean jaLancouDados() { return jaLancouDados; }

    /** @return vencedor quando a partida termina, ou null enquanto decorre */
    public Player vencedor() {
        if (estado != GameState.TERMINADA) return null;
        return jogadores.stream().filter(jogador -> !jogador.estaFalido()).findFirst().orElse(null);
    }

    /** Lança os dados uma vez por turno, move o jogador e resolve a casa de destino. */
    public TurnResult lancarDados() {
        garantirPartidaAtiva();
        if (jaLancouDados) throw new IllegalStateException("Já lançaste os dados neste turno.");
        Player jogador = jogadorAtual();
        propriedadePendente = null;
        ultimaCartaRetirada = null;
        jaLancouDados = true;
        DiceRoll lancar = lancadorDados.lancar();
        if (jogador.estaPreso()) return resolverTentativaPrisao(jogador, lancar);
        moverEResolver(jogador, lancar);
        verificarVencedor();
        return new TurnResult(lancar, mensagemEstado);
    }

    private TurnResult resolverTentativaPrisao(Player jogador, DiceRoll lancar) {
        boolean duplos = lancar.primeiroDado() == lancar.segundoDado();
        if (duplos) {
            jogador.libertarDaPrisao();
            definirMensagemEstado(jogador.nome() + " lançou duplos e saiu da prisão.");
        } else {
            jogador.registarTentativaPrisao();
            if (jogador.tentativasPrisao() < 3) {
                definirMensagemEstado(jogador.nome() + " não lançou duplos e continua preso (tentativa "
                        + jogador.tentativasPrisao() + " de 3).");
                verificarVencedor();
                return new TurnResult(lancar, mensagemEstado);
            }
            definirMensagemEstado(jogador.nome() + " falhou três tentativas e tem de pagar a fiança de "
                    + FIANCA_PRISAO + " €.");
            cobrar(jogador, FIANCA_PRISAO, null, "fiança depois de três tentativas");
            if (jogador.estaFalido()) return new TurnResult(lancar, mensagemEstado);
            jogador.libertarDaPrisao();
        }
        moverEResolver(jogador, lancar);
        verificarVencedor();
        return new TurnResult(lancar, mensagemEstado);
    }

    private void moverEResolver(Player jogador, DiceRoll lancar) {
        int destino = jogador.posicao() + lancar.somaDados();
        if (destino >= Board.NUMERO_CASAS) {
            destino %= Board.NUMERO_CASAS;
            creditar(jogador, BONUS_INICIO, "passagem pelo Início");
        }
        jogador.moverPara(destino);
        definirMensagemEstado(jogador.nome() + " lançou " + lancar.primeiroDado() + " + " + lancar.segundoDado() + " e avançou para "
                + tabuleiro.casaNaPosicao(destino).nome() + ".");
        resolverCasaAtual(jogador);
    }

    /** Paga a fiança antes do lançamento e liberta o jogador. */
    public void pagarFianca() {
        garantirPartidaAtiva();
        if (jaLancouDados) throw new IllegalStateException("A fiança tem de ser paga antes de lançar os dados.");
        Player jogador = jogadorAtual();
        if (!jogador.estaPreso()) throw new IllegalStateException("Só um jogador preso pode pagar a fiança.");
        if (!jogador.debitar(FIANCA_PRISAO)) throw new IllegalStateException("Não tens dinheiro suficiente para pagar a fiança.");
        jogador.libertarDaPrisao();
        definirMensagemEstado(jogador.nome() + " pagou " + FIANCA_PRISAO + " € e saiu da prisão.");
    }

    /** Compra a propriedade onde o jogador atual parou. */
    public void comprarPropriedadePendente() {
        garantirAcaoDoTurno();
        if (propriedadePendente == null || propriedadePendente.proprietario() != null) {
            throw new IllegalStateException("Não há uma propriedade disponível para compra.");
        }
        Player jogador = jogadorAtual();
        if (!jogador.debitar(propriedadePendente.precoCompra())) {
            throw new IllegalStateException("Não tens dinheiro suficiente para esta compra.");
        }
        propriedadePendente.definirProprietario(jogador);
        jogador.adicionarPropriedade(propriedadePendente);
        definirMensagemEstado(jogador.nome() + " comprou " + propriedadePendente.nome() + " por "
                + propriedadePendente.precoCompra() + " €.");
        propriedadePendente = null;
    }

    /** @return se a propriedade atual pode receber uma melhoria */
    public boolean podeConstruirPropriedadeAtual() {
        if (estado != GameState.EM_CURSO || !jaLancouDados || propriedadePendente != null) return false;
        BoardSpace casa = tabuleiro.casaNaPosicao(jogadorAtual().posicao());
        if (!(casa instanceof PropertySpace propriedade) || propriedade.proprietario() != jogadorAtual()
                || propriedade.grupo() == PropertyGroup.TRANSPORTES || propriedade.nivel() >= 3
                || jogadorAtual().saldo() < propriedade.custoMelhoria()) return false;
        List<PropertySpace> grupo = tabuleiro.propriedades().stream()
                .filter(candidata -> candidata.grupo() == propriedade.grupo()).toList();
        if (grupo.stream().anyMatch(candidata -> candidata.proprietario() != jogadorAtual())) return false;
        int nivelMinimo = grupo.stream().mapToInt(PropertySpace::nivel).min().orElse(0);
        return propriedade.nivel() == nivelMinimo;
    }

    /** Compra uma melhoria equilibrada para a propriedade onde o jogador parou. */
    public void construirPropriedadeAtual() {
        garantirAcaoDoTurno();
        if (!podeConstruirPropriedadeAtual()) {
            throw new IllegalStateException("Para construir, completa o grupo e mantém as melhorias equilibradas.");
        }
        PropertySpace propriedade = (PropertySpace) tabuleiro.casaNaPosicao(jogadorAtual().posicao());
        if (!jogadorAtual().debitar(propriedade.custoMelhoria())) {
            throw new IllegalStateException("Não tens dinheiro suficiente para construir.");
        }
        propriedade.adicionarMelhoria();
        definirMensagemEstado(jogadorAtual().nome() + " melhorou " + propriedade.nome() + " para o nível "
                + propriedade.nivel() + ".");
    }

    /** Executa de forma atómica uma troca de dinheiro e propriedades entre o jogador do turno e outro participante. */
    public void concluirTrade(Player outroJogador, List<PropertySpace> propriedadesOferecidas,
                              int dinheiroOferecido, List<PropertySpace> propriedadesRecebidas,
                              int dinheiroRecebido) {
        validarTrade(outroJogador, propriedadesOferecidas, dinheiroOferecido, propriedadesRecebidas, dinheiroRecebido);
        Player jogadorAtual = jogadorAtual();

        jogadorAtual.debitar(dinheiroOferecido);
        outroJogador.debitar(dinheiroRecebido);
        jogadorAtual.creditar(dinheiroRecebido);
        outroJogador.creditar(dinheiroOferecido);
        transferirPropriedades(propriedadesOferecidas, jogadorAtual, outroJogador);
        transferirPropriedades(propriedadesRecebidas, outroJogador, jogadorAtual);
        definirMensagemEstado("Trade concluído entre " + jogadorAtual.nome() + " e " + outroJogador.nome() + ".");
    }

    /** Valida uma proposta antes de a mostrar ao outro jogador, sem alterar a partida. */
    public void validarTrade(Player outroJogador, List<PropertySpace> propriedadesOferecidas,
                             int dinheiroOferecido, List<PropertySpace> propriedadesRecebidas,
                             int dinheiroRecebido) {
        garantirPartidaAtiva();
        Player jogadorAtual = jogadorAtual();
        if (outroJogador == null || outroJogador == jogadorAtual || !jogadores.contains(outroJogador)) {
            throw new IllegalArgumentException("Escolhe outro jogador desta partida.");
        }
        if (jogadorAtual.estaFalido() || outroJogador.estaFalido()) {
            throw new IllegalStateException("Jogadores falidos não podem fazer trades.");
        }
        if (propriedadesOferecidas == null || propriedadesRecebidas == null
                || dinheiroOferecido < 0 || dinheiroRecebido < 0) {
            throw new IllegalArgumentException("Os valores do trade têm de ser válidos.");
        }
        if (dinheiroOferecido == 0 && dinheiroRecebido == 0
                && propriedadesOferecidas.isEmpty() && propriedadesRecebidas.isEmpty()) {
            throw new IllegalArgumentException("Inclui dinheiro ou pelo menos uma propriedade no trade.");
        }
        if (dinheiroOferecido > jogadorAtual.saldo() || dinheiroRecebido > outroJogador.saldo()) {
            throw new IllegalStateException("Um dos jogadores não tem saldo suficiente para cumprir o trade.");
        }
        validarPropriedadesDoTrade(propriedadesOferecidas, jogadorAtual);
        validarPropriedadesDoTrade(propriedadesRecebidas, outroJogador);
        long novoSaldoAtual = (long) jogadorAtual.saldo() - dinheiroOferecido + dinheiroRecebido;
        long novoSaldoOutro = (long) outroJogador.saldo() - dinheiroRecebido + dinheiroOferecido;
        if (novoSaldoAtual > Integer.MAX_VALUE || novoSaldoOutro > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("O saldo final ultrapassaria o limite permitido.");
        }
    }

    private static void validarPropriedadesDoTrade(List<PropertySpace> propriedades, Player proprietarioEsperado) {
        if (propriedades.stream().anyMatch(propriedade -> propriedade == null
                || propriedade.proprietario() != proprietarioEsperado || propriedade.nivel() > 0)) {
            throw new IllegalStateException("Só podes trocar propriedades tuas sem melhorias.");
        }
        if (propriedades.stream().distinct().count() != propriedades.size()) {
            throw new IllegalArgumentException("A mesma propriedade não pode aparecer duas vezes no trade.");
        }
    }

    private static void transferirPropriedades(List<PropertySpace> propriedades, Player de, Player para) {
        for (PropertySpace propriedade : propriedades) {
            de.removerPropriedade(propriedade);
            propriedade.definirProprietario(para);
            para.adicionarPropriedade(propriedade);
        }
    }

    /** Termina o turno e passa ao próximo participante que não esteja eliminado. */
    public void terminarTurno() {
        garantirAcaoDoTurno();
        if (temRendaPendente()) throw new IllegalStateException("Resolve a renda pendente antes de terminar o turno.");
        propriedadePendente = null;
        jaLancouDados = false;
        int indiceAnterior = indiceJogadorAtual;
        do {
            indiceJogadorAtual = (indiceJogadorAtual + 1) % jogadores.size();
            if (indiceJogadorAtual == 0 && indiceAnterior != 0) ronda++;
        } while (jogadores.get(indiceJogadorAtual).estaFalido());
        definirMensagemEstado("Turno de " + jogadorAtual().nome() + ".");
        verificarVencedor();
    }

    /** @return se a propriedade atual está disponível e é comprável pelo jogador */
    public boolean podeComprarPropriedadePendente() {
        return estado == GameState.EM_CURSO && jaLancouDados && propriedadePendente != null
                && propriedadePendente.proprietario() == null && jogadorAtual().saldo() >= propriedadePendente.precoCompra();
    }

    /** Calcula se um proprietário detém todas as propriedades do grupo indicado. */
    public boolean possuiGrupoCompleto(Player proprietario, PropertyGroup grupo) {
        List<PropertySpace> members = tabuleiro.propriedades().stream().filter(propriedade -> propriedade.grupo() == grupo).toList();
        return !members.isEmpty() && members.stream().allMatch(propriedade -> propriedade.proprietario() == proprietario);
    }

    /** Credita dinheiro e regista a origem. */
    public void creditar(Player jogador, int valor, String motivo) {
        if (jogador.estaFalido() || valor <= 0) return;
        jogador.creditar(valor);
        definirMensagemEstado(jogador.nome() + " recebeu " + valor + " €: " + motivo + ".");
    }

    /** Cobra dinheiro; se não chegar, declara falência e transfere ou liberta os bens. */
    public void cobrar(Player devedor, int valor, Player credor, String motivo) {
        if (devedor.estaFalido() || valor <= 0) return;
        int paid = Math.min(devedor.saldo(), valor);
        devedor.debitar(paid);
        if (credor != null && !credor.estaFalido()) credor.creditar(paid);
        if (paid == valor) {
            definirMensagemEstado(devedor.nome() + " pagou " + valor + " €: " + motivo + ".");
            return;
        }
        definirMensagemEstado(devedor.nome() + " não conseguiu pagar " + valor + " € e entrou em falência.");
        List<PropertySpace> held = new ArrayList<>(devedor.propriedades());
        for (PropertySpace propriedade : held) {
            devedor.removerPropriedade(propriedade);
            if (credor == null || credor.estaFalido()) {
                propriedade.devolverAoBanco();
            } else {
                propriedade.definirProprietario(credor);
                credor.adicionarPropriedade(propriedade);
            }
        }
        devedor.declararFalencia();
        propriedadePendente = null;
        verificarVencedor();
    }

    /** Retira e aplica uma carta, escolhida por polimorfismo. */
    public void retirarCarta(CardDeck baralho, Player jogador) {
        GameCard carta = baralho.retirarCarta();
        int saldoAnterior = jogador.saldo();
        int posicaoAnterior = jogador.posicao();
        String nomeBaralho = tabuleiro.casaNaPosicao(posicaoAnterior).nome();
        definirMensagemEstado("Carta: " + carta.descricao());
        carta.aplicar(this, jogador);
        String destino = jogador.posicao() == posicaoAnterior
                ? null : tabuleiro.casaNaPosicao(jogador.posicao()).nome();
        ultimaCartaRetirada = new DrawnCard(nomeBaralho, jogador.nome(), carta, saldoAnterior, jogador.saldo(), destino);
    }

    /** Move o jogador por efeito de carta e resolve a casa de destino. */
    public void viajarPorCarta(Player jogador, int destino, String motivo) {
        int start = jogador.posicao();
        if (destino < start) creditar(jogador, BONUS_INICIO, "passagem pelo Início numa viagem");
        jogador.moverPara(destino);
        definirMensagemEstado(jogador.nome() + " viajou para " + tabuleiro.casaNaPosicao(destino).nome() + ": " + motivo);
        resolverCasaAtual(jogador);
        verificarVencedor();
    }

    /** Atualiza apenas o estado visível da ação atual, sem guardar um histórico. */
    public void definirMensagemEstado(String mensagem) { mensagemEstado = mensagem; }

    private void resolverCasaAtual(Player jogador) {
        propriedadePendente = null;
        limparRendaPendente();
        tabuleiro.casaNaPosicao(jogador.posicao()).resolver(this, jogador);
    }

    private void garantirPartidaAtiva() {
        if (estado != GameState.EM_CURSO) throw new IllegalStateException("A partida já terminou.");
    }

    private void garantirAcaoDoTurno() {
        garantirPartidaAtiva();
        if (!jaLancouDados) throw new IllegalStateException("Lança os dados antes de concluir o turno.");
    }

    private void verificarVencedor() {
        long jogadoresAtivos = jogadores.stream().filter(jogador -> !jogador.estaFalido()).count();
        if (jogadoresAtivos <= 1) estado = GameState.TERMINADA;
    }
}
