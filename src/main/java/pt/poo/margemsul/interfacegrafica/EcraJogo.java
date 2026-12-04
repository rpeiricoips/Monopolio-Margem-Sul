package pt.poo.margemsul.interfacegrafica;

import java.util.Locale;
import java.util.List;
import java.util.Optional;
import javafx.application.Platform;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.util.Duration;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import pt.poo.margemsul.controlo.ControladorJogo;
import pt.poo.margemsul.modelo.CasaTabuleiro;
import pt.poo.margemsul.modelo.CartaRetirada;
import pt.poo.margemsul.modelo.SessaoJogo;
import pt.poo.margemsul.modelo.EstadoPartida;
import pt.poo.margemsul.modelo.Recorde;
import pt.poo.margemsul.modelo.Jogador;

/** Vista principal da partida, com o tabuleiro e as ações de turno. */
public final class EcraJogo extends BorderPane {
    private final ControladorJogo controlador;
    private final Runnable aoVoltarAoMenu;
    private final EcraTabuleiro ecraTabuleiro;
    private final List<Optional<Image>> fotografiasJogadores;
    private final VistaAvatar avatarTurno = new VistaAvatar(44);
    private final Label tituloTurno = new Label();
    private final Label rotuloPosicao = new Label();
    private final Label rotuloSaldo = new Label();
    private final Label rotuloPatrimonio = new Label();
    private final Label rotuloCasaAtual = new Label();
    private final Label rotuloRecorde = new Label();
    private final VistaDados vistaDados = new VistaDados();
    private final Label rotuloEstado = new Label();
    private final VBox areaJogadores = new VBox(8);
    private final TextArea activity = new TextArea();
    private final StackPane sobreposicaoCarta = new StackPane();
    private final Button botaoLancamento = new Button("Lançar os dados");
    private final Button botaoPagarFianca = new Button("Pagar fiança · 50 €");
    private final Button botaoCompra = new Button("Comprar propriedade");
    private final Button botaoMelhoria = new Button("Construir melhoria");
    private final Button botaoTerminarTurno = new Button("Terminar turno");
    private CartaRetirada cartaRetiradaAtiva;

    /** Cria a vista principal e recebe a ação de regresso ao menu. */
    public EcraJogo(ControladorJogo controlador, List<Optional<Image>> fotografiasJogadores, Runnable aoVoltarAoMenu) {
        this.controlador = controlador;
        this.aoVoltarAoMenu = aoVoltarAoMenu;
        this.fotografiasJogadores = List.copyOf(fotografiasJogadores);
        this.ecraTabuleiro = new EcraTabuleiro(this.fotografiasJogadores);
        ecraTabuleiro.definirAcaoAoSelecionarCasa(this::mostrarInformacaoCasa);
        getStyleClass().add("ecra-jogo");
        setPadding(new Insets(12));
        setTop(criarCabecalho());
        configurarSobreposicaoCarta();
        StackPane conteudoJogo = new StackPane(criarAreaJogo(), sobreposicaoCarta);
        setCenter(conteudoJogo);
        ligarAcoes();
        atualizar();
    }

    private HBox criarCabecalho() {
        Label brand = new Label("MONOPÓLIO  /  MARGEM SUL");
        brand.getStyleClass().add("marca-jogo");
        Label nivel = new Label(controlador.sessao().dificuldade().rotuloSelecao().toUpperCase(Locale.ROOT));
        nivel.getStyleClass().add("indicador-dificuldade");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button menu = new Button("Menu");
        menu.getStyleClass().add("botao-secundario");
        menu.setOnAction(event -> voltarAoMenu());
        HBox header = new HBox(12, brand, nivel, spacer, menu);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 8, 0));
        return header;
    }

    private HBox criarAreaJogo() {
        ScrollPane colunaInformacao = criarColunaRolavel(criarPainelInformacao());
        colunaInformacao.setPrefWidth(200);
        colunaInformacao.setMinWidth(200);
        colunaInformacao.setMaxWidth(200);

        VBox colunaTabuleiro = new VBox(ecraTabuleiro);
        colunaTabuleiro.setAlignment(Pos.CENTER);
        colunaTabuleiro.getStyleClass().add("coluna-tabuleiro");
        colunaTabuleiro.setMinWidth(0);
        colunaTabuleiro.setMaxWidth(Double.MAX_VALUE);
        colunaTabuleiro.setMaxHeight(Double.MAX_VALUE);
        HBox.setHgrow(colunaTabuleiro, Priority.ALWAYS);

        ScrollPane colunaAcoes = criarColunaRolavel(criarPainelAcoes());
        colunaAcoes.setPrefWidth(200);
        colunaAcoes.setMinWidth(200);
        colunaAcoes.setMaxWidth(200);

        HBox area = new HBox(10, colunaInformacao, colunaTabuleiro, colunaAcoes);
        area.setAlignment(Pos.CENTER);
        return area;
    }

    private ScrollPane criarColunaRolavel(VBox conteudo) {
        ScrollPane scroll = new ScrollPane(conteudo);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.getStyleClass().add("rolagem-painel-lateral");
        scroll.setMinHeight(0);
        scroll.prefHeightProperty().bind(ecraTabuleiro.prefHeightProperty());
        scroll.setMaxHeight(Double.MAX_VALUE);
        return scroll;
    }

    private VBox criarPainelInformacao() {
        VBox coluna = new VBox(12);
        coluna.getStyleClass().add("painel-lateral");
        coluna.setPadding(new Insets(4, 2, 8, 2));

        VBox cartaoRecorde = new VBox(7);
        cartaoRecorde.getStyleClass().add("cartao-recorde");
        cartaoRecorde.setPadding(new Insets(15));
        Label tituloPontuacao = new Label("RECORDE MÁXIMO");
        tituloPontuacao.getStyleClass().add("etiqueta");
        rotuloRecorde.getStyleClass().add("recorde-em-linha");
        rotuloRecorde.setWrapText(true);
        cartaoRecorde.getChildren().addAll(tituloPontuacao, rotuloRecorde);

        VBox cartaoHistorico = new VBox(8);
        cartaoHistorico.getStyleClass().add("cartao-informacao");
        cartaoHistorico.setPadding(new Insets(13));
        Label tituloHistorico = new Label("HISTÓRICO DA PARTIDA");
        tituloHistorico.getStyleClass().add("etiqueta");
        activity.setEditable(false);
        activity.setWrapText(true);
        activity.setPrefRowCount(15);
        activity.setPrefHeight(440);
        activity.getStyleClass().add("historico-atividade");
        cartaoHistorico.getChildren().addAll(tituloHistorico, activity);

        coluna.getChildren().addAll(cartaoRecorde, cartaoHistorico);
        return coluna;
    }

    private VBox criarPainelAcoes() {
        VBox coluna = new VBox(12);
        coluna.getStyleClass().add("painel-lateral");
        coluna.setPadding(new Insets(4, 2, 8, 2));

        VBox cartaoJogador = new VBox(7);
        cartaoJogador.getStyleClass().add("cartao-jogador");
        cartaoJogador.setPadding(new Insets(16));
        tituloTurno.getStyleClass().add("titulo-jogador");
        rotuloPosicao.getStyleClass().add("texto-secundario");
        VBox identidadeJogador = new VBox(3, tituloTurno, rotuloPosicao);
        HBox cabecalhoJogador = new HBox(10, avatarTurno, identidadeJogador);
        cabecalhoJogador.setAlignment(Pos.CENTER_LEFT);
        HBox finances = new HBox(8);
        VBox saldo = metric("DINHEIRO", rotuloSaldo);
        VBox assets = metric("PATRIMÓNIO", rotuloPatrimonio);
        HBox.setHgrow(saldo, Priority.ALWAYS);
        HBox.setHgrow(assets, Priority.ALWAYS);
        rotuloCasaAtual.getStyleClass().add("casa-atual");
        cartaoJogador.getChildren().addAll(cabecalhoJogador, finances, rotuloCasaAtual);
        finances.getChildren().addAll(saldo, assets);

        VBox cartaoDados = new VBox(8);
        cartaoDados.getStyleClass().add("cartao-informacao");
        cartaoDados.setPadding(new Insets(14));
        Label tituloDados = new Label("DADOS");
        tituloDados.getStyleClass().add("etiqueta");
        vistaDados.setAlignment(Pos.CENTER);
        botaoLancamento.getStyleClass().add("botao-principal");
        botaoLancamento.setMaxWidth(Double.MAX_VALUE);
        botaoPagarFianca.getStyleClass().add("botao-secundario");
        botaoPagarFianca.setMaxWidth(Double.MAX_VALUE);
        botaoPagarFianca.setVisible(false);
        botaoPagarFianca.setManaged(false);
        botaoCompra.getStyleClass().add("botao-secundario");
        botaoCompra.setMaxWidth(Double.MAX_VALUE);
        botaoMelhoria.getStyleClass().add("botao-secundario");
        botaoMelhoria.setMaxWidth(Double.MAX_VALUE);
        botaoTerminarTurno.getStyleClass().add("botao-terminar");
        botaoTerminarTurno.setMaxWidth(Double.MAX_VALUE);
        cartaoDados.getChildren().addAll(tituloDados, vistaDados, botaoLancamento, botaoPagarFianca,
                botaoCompra, botaoMelhoria, botaoTerminarTurno);

        VBox cartaoJogadores = new VBox(8);
        cartaoJogadores.getStyleClass().add("cartao-informacao");
        cartaoJogadores.setPadding(new Insets(14));
        Label tituloJogadores = new Label("JOGADORES");
        tituloJogadores.getStyleClass().add("etiqueta");
        cartaoJogadores.getChildren().addAll(tituloJogadores, areaJogadores);

        rotuloEstado.getStyleClass().add("texto-estado");
        rotuloEstado.setWrapText(true);
        Label ajuda = new Label("Conjunto completo duplica a renda. As melhorias vão do nível 1 ao 3.");
        ajuda.getStyleClass().add("texto-secundario");
        ajuda.setWrapText(true);
        coluna.getChildren().addAll(cartaoJogador, cartaoDados, cartaoJogadores, rotuloEstado, new Separator(), ajuda);
        return coluna;
    }

    private static VBox metric(String titulo, Label valor) {
        Label rotulo = new Label(titulo);
        rotulo.getStyleClass().add("etiqueta");
        valor.getStyleClass().add("valor-indicador");
        VBox box = new VBox(3, rotulo, valor);
        box.getStyleClass().add("caixa-indicador");
        return box;
    }

    private void ligarAcoes() {
        botaoLancamento.setOnAction(event -> {
            try {
                Jogador jogadorDaJogada = controlador.sessao().jogadorAtual();
                int posicaoInicial = jogadorDaJogada.posicao();
                var resultado = controlador.lancarDados();
                CartaRetirada cartaRetirada = controlador.sessao().ultimaCartaRetirada();
                if (resultado.dados() != null) {
                    int indiceCasaDosDados = Math.floorMod(posicaoInicial + resultado.dados().somaDados(),
                            controlador.sessao().tabuleiro().casas().size());
                    CasaTabuleiro casaAterrada = controlador.sessao().tabuleiro().casaNaPosicao(indiceCasaDosDados);
                    boolean ficouPreso = jogadorDaJogada.estaPreso() && jogadorDaJogada.posicao() == posicaoInicial;
                    boolean falidoNaPrisaoSemAvancar = jogadorDaJogada.estaFalido()
                            && posicaoInicial == SessaoJogo.POSICAO_PRISAO
                            && jogadorDaJogada.posicao() == posicaoInicial;
                    rotuloEstado.setText("Os dados estão a rolar…");
                    botaoLancamento.setDisable(true);
                    vistaDados.animarPara(resultado.dados(), () -> {
                        rotuloEstado.setText(resultado.mensagem());
                        atualizar(jogadorDaJogada);
                        botaoCompra.setDisable(true);
                        botaoMelhoria.setDisable(true);
                        botaoTerminarTurno.setDisable(true);
                        if (ficouPreso) {
                            atualizar();
                            Platform.runLater(() -> mostrarInteracaoCasa(controlador.sessao().tabuleiro()
                                    .casaNaPosicao(SessaoJogo.POSICAO_PRISAO)));
                            return;
                        }
                        if (falidoNaPrisaoSemAvancar) {
                            atualizar();
                            Platform.runLater(() -> mostrarAviso("Falência na prisão", resultado.mensagem()));
                            return;
                        }
                        ecraTabuleiro.animarMovimento(jogadorDaJogada, posicaoInicial, resultado.dados().somaDados(), () -> {
                            atualizar();
                            if (cartaRetirada != null) mostrarCartaRetirada(cartaRetirada);
                            else Platform.runLater(() -> mostrarInteracaoCasa(casaAterrada));
                        });
                    });
                } else {
                    vistaDados.mostrarMensagem("Preso");
                    rotuloEstado.setText(resultado.mensagem());
                    atualizar();
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                mostrarErro(exception.getMessage());
            }
        });
        botaoCompra.setOnAction(event -> perform(controlador::comprarPropriedade));
        botaoMelhoria.setOnAction(event -> perform(controlador::melhorarPropriedade));
        botaoPagarFianca.setOnAction(event -> perform(controlador::pagarFianca));
        botaoTerminarTurno.setOnAction(event -> perform(controlador::terminarTurno));
    }

    private void perform(Runnable action) {
        try {
            action.run();
            atualizar();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            mostrarErro(exception.getMessage());
        }
    }

    private void atualizar() {
        atualizar(null);
    }

    private void atualizar(Jogador jogadorEmAnimacao) {
        SessaoJogo sessao = controlador.sessao();
        Jogador atual = sessao.jogadorAtual();
        ecraTabuleiro.atualizar(sessao, jogadorEmAnimacao);
        tituloTurno.setText(atual.nome());
        rotuloPosicao.setText(atual.estaPreso()
                ? "Preso · " + atual.tentativasPrisao() + " de 3 tentativas"
                : "Ronda " + sessao.ronda() + "  ·  " + sessao.dificuldade().nomeApresentacao());
        rotuloSaldo.setText(formatarDinheiro(atual.saldo()));
        rotuloPatrimonio.setText(formatarDinheiro(atual.patrimonioLiquido()));
        avatarTurno.atualizar(fotografiaDoJogador(sessao.jogadores().indexOf(atual)), atual.nome(), atual.cor());
        CasaTabuleiro casaAtual = sessao.tabuleiro().casaNaPosicao(atual.posicao());
        rotuloCasaAtual.setText("Casa atual  ·  " + casaAtual.nome());
        botaoLancamento.setText(atual.estaPreso() ? "Tentar lançar duplos" : "Lançar os dados");
        botaoLancamento.setDisable(sessao.estado() != EstadoPartida.EM_CURSO || sessao.jaLancouDados());
        boolean mostrarFianca = atual.estaPreso() && !sessao.jaLancouDados()
                && sessao.estado() == EstadoPartida.EM_CURSO;
        botaoPagarFianca.setVisible(mostrarFianca);
        botaoPagarFianca.setManaged(mostrarFianca);
        botaoPagarFianca.setDisable(atual.saldo() < SessaoJogo.FIANCA_PRISAO);
        botaoCompra.setDisable(!sessao.podeComprarPropriedadePendente());
        botaoMelhoria.setDisable(!sessao.podeConstruirPropriedadeAtual());
        botaoTerminarTurno.setDisable(sessao.estado() != EstadoPartida.EM_CURSO || !sessao.jaLancouDados());
        areaJogadores.getChildren().clear();
        for (int indice = 0; indice < sessao.jogadores().size(); indice++) {
            Jogador jogador = sessao.jogadores().get(indice);
            VistaAvatar avatar = new VistaAvatar(30);
            avatar.atualizar(fotografiaDoJogador(indice), jogador.nome(), jogador.cor());
            Label nome = new Label((jogador == atual ? "▶  " : "") + jogador.nome());
            nome.getStyleClass().add("nome-jogador-linha");
            Label saldoJogador = new Label(formatarDinheiro(jogador.saldo())
                    + (jogador.estaFalido() ? "   ·   Falido" : ""));
            saldoJogador.getStyleClass().add("saldo-jogador-linha");
            VBox identificacao = new VBox(2, nome, saldoJogador);
            HBox row = new HBox(8, avatar, identificacao);
            row.getStyleClass().add("linha-jogador");
            if (jogador == atual) row.getStyleClass().add("jogador-ativo");
            if (jogador.estaFalido()) row.getStyleClass().add("falido");
            row.setStyle("-fx-border-color: transparent transparent transparent " + jogador.cor() + ";");
            row.setMaxWidth(Double.MAX_VALUE);
            areaJogadores.getChildren().add(row);
        }
        Recorde pontuacao = controlador.recorde();
        rotuloRecorde.setText(pontuacao.temRegisto()
                ? pontuacao.nomeJogador() + "  ·  " + formatarDinheiro(pontuacao.pontuacao()) + "  ·  " + pontuacao.dificuldade()
                : "Ainda sem recorde");
        activity.setText(String.join("\n", sessao.historicoRecente()));
        activity.positionCaret(activity.getLength());
        if (sessao.estado() == EstadoPartida.TERMINADA && sessao.vencedor() != null) {
            rotuloEstado.setText("🏆 " + sessao.vencedor().nome() + " vence a partida!");
            botaoLancamento.setText("Partida terminada");
        } else if (!controlador.avisoArmazenamento().isBlank()) {
            rotuloEstado.setText(controlador.avisoArmazenamento());
        }
    }

    private Image fotografiaDoJogador(int indice) {
        return indice >= 0 && indice < fotografiasJogadores.size()
                ? fotografiasJogadores.get(indice).orElse(null) : null;
    }

    private void voltarAoMenu() {
        if (controlador.sessao().estado() == EstadoPartida.EM_CURSO) {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                    "A partida atual será terminada. O recorde já foi guardado localmente.",
                    ButtonType.CANCEL, ButtonType.OK);
            confirmation.setTitle("Regressar ao menu");
            confirmation.setHeaderText("Terminar esta partida?");
            if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        }
        aoVoltarAoMenu.run();
    }

    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Ação não disponível");
        alert.setHeaderText("Verifica o estado do turno");
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void mostrarAviso(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void mostrarInformacaoCasa(CasaTabuleiro casa) {
        JanelaInformacaoCasa.show(getScene().getWindow(), casa, controlador.sessao());
    }

    private void mostrarInteracaoCasa(CasaTabuleiro casa) {
        JanelaInformacaoCasa.Acao acao = JanelaInformacaoCasa.mostrarInteracao(
                getScene().getWindow(), casa, controlador.sessao());
        if (acao == JanelaInformacaoCasa.Acao.COMPRAR) perform(controlador::comprarPropriedade);
        else if (acao == JanelaInformacaoCasa.Acao.MELHORAR) perform(controlador::melhorarPropriedade);
    }

    private void configurarSobreposicaoCarta() {
        sobreposicaoCarta.getStyleClass().add("sobreposicao-carta");
        sobreposicaoCarta.setAlignment(Pos.CENTER);
        sobreposicaoCarta.setPickOnBounds(true);
        sobreposicaoCarta.setVisible(false);
        sobreposicaoCarta.setManaged(false);
        sobreposicaoCarta.setOnMouseClicked(event -> {
            if (event.getTarget() == sobreposicaoCarta) ocultarCartaRetirada();
        });
    }

    private void mostrarCartaRetirada(CartaRetirada retirarCarta) {
        cartaRetiradaAtiva = retirarCarta;
        Label monogram = new Label("MS");
        monogram.getStyleClass().add("monograma-carta");
        Label baralho = new Label(retirarCarta.nomeBaralho().toUpperCase(Locale.ROOT));
        baralho.getStyleClass().add("nome-baralho-carta");
        Label jogador = new Label("RETIRADA POR " + retirarCarta.nomeJogador().toUpperCase(Locale.ROOT));
        jogador.getStyleClass().add("nome-jogador-carta");
        VBox titulo = new VBox(4, baralho, jogador);
        titulo.setAlignment(Pos.CENTER_LEFT);
        HBox cabecalhoCarta = new HBox(13, monogram, titulo);
        cabecalhoCarta.setAlignment(Pos.CENTER_LEFT);

        StackPane ilustracao = ImagensProjeto.imagemDoBaralho(retirarCarta.nomeBaralho())
                .map(this::criarIlustracaoCarta)
                .orElseGet(StackPane::new);

        Label descricao = new Label("“" + retirarCarta.carta().descricao() + "”");
        descricao.getStyleClass().add("descricao-carta-retirada");
        descricao.setWrapText(true);
        descricao.setMaxWidth(360);

        Label tituloResultado = new Label("EFEITO APLICADO");
        tituloResultado.getStyleClass().add("titulo-resultado-carta");
        Label balance = new Label("Saldo: " + formatarDinheiro(retirarCarta.saldoAnterior())
                + "  →  " + formatarDinheiro(retirarCarta.saldoPosterior()));
        balance.getStyleClass().add("valor-resultado-carta");
        balance.setWrapText(true);
        VBox resultado = new VBox(7, tituloResultado, balance);
        resultado.getStyleClass().add("caixa-resultado-carta");
        resultado.setMaxWidth(Double.MAX_VALUE);
        if (retirarCarta.destino() != null) {
            Label destino = new Label("Nova casa: " + retirarCarta.destino());
            destino.getStyleClass().add("valor-resultado-carta");
            destino.setWrapText(true);
            resultado.getChildren().add(destino);
        }
        if (controlador.sessao().jogadorAtual().estaFalido()) {
            Label falido = new Label("O jogador declarou falência.");
            falido.getStyleClass().add("valor-resultado-carta");
            resultado.getChildren().add(falido);
        }

        Button botaoContinuar = new Button("Continuar partida");
        botaoContinuar.getStyleClass().add("botao-principal");
        botaoContinuar.setMaxWidth(Double.MAX_VALUE);
        botaoContinuar.setOnAction(event -> ocultarCartaRetirada());

        VBox carta = new VBox(14, cabecalhoCarta, ilustracao, descricao, resultado, botaoContinuar);
        carta.getStyleClass().add("carta-retirada");
        carta.setAlignment(Pos.CENTER_LEFT);
        carta.setMaxWidth(430);
        carta.setOnMouseClicked(event -> event.consume());
        sobreposicaoCarta.getChildren().setAll(carta);
        sobreposicaoCarta.setOpacity(0);
        sobreposicaoCarta.setManaged(true);
        sobreposicaoCarta.setVisible(true);
        carta.setOpacity(0);
        carta.setScaleX(0.78);
        carta.setScaleY(0.78);
        carta.setTranslateY(28);
        carta.setRotate(3.5);

        FadeTransition animacaoFundo = new FadeTransition(Duration.millis(220), sobreposicaoCarta);
        animacaoFundo.setFromValue(0);
        animacaoFundo.setToValue(1);
        FadeTransition animacaoCarta = new FadeTransition(Duration.millis(380), carta);
        animacaoCarta.setFromValue(0);
        animacaoCarta.setToValue(1);
        ScaleTransition scale = new ScaleTransition(Duration.millis(480), carta);
        scale.setFromX(0.78);
        scale.setFromY(0.78);
        scale.setToX(1);
        scale.setToY(1);
        TranslateTransition lift = new TranslateTransition(Duration.millis(480), carta);
        lift.setFromY(28);
        lift.setToY(0);
        RotateTransition straighten = new RotateTransition(Duration.millis(480), carta);
        straighten.setFromAngle(3.5);
        straighten.setToAngle(0);
        new ParallelTransition(animacaoFundo, animacaoCarta, scale, lift, straighten).play();
    }

    private StackPane criarIlustracaoCarta(Image imagem) {
        ImageView vista = new ImageView(imagem);
        vista.setFitWidth(350);
        vista.setFitHeight(180);
        vista.setPreserveRatio(true);
        vista.setSmooth(true);
        vista.getStyleClass().add("imagem-carta-retirada");
        StackPane moldura = new StackPane(vista);
        moldura.getStyleClass().add("moldura-imagem-carta");
        moldura.setAlignment(Pos.CENTER);
        moldura.setMinHeight(180);
        moldura.setPrefHeight(180);
        moldura.setMaxWidth(Double.MAX_VALUE);
        return moldura;
    }

    private void ocultarCartaRetirada() {
        CartaRetirada cartaFechada = cartaRetiradaAtiva;
        cartaRetiradaAtiva = null;
        FadeTransition fade = new FadeTransition(Duration.millis(180), sobreposicaoCarta);
        fade.setFromValue(sobreposicaoCarta.getOpacity());
        fade.setToValue(0);
        fade.setOnFinished(event -> {
            sobreposicaoCarta.setVisible(false);
            sobreposicaoCarta.setManaged(false);
            sobreposicaoCarta.getChildren().clear();
            if (cartaFechada != null && cartaFechada.destino() != null
                    && controlador.sessao().estado() == EstadoPartida.EM_CURSO) {
                Jogador jogador = controlador.sessao().jogadorAtual();
                Platform.runLater(() -> mostrarInteracaoCasa(controlador.sessao().tabuleiro().casaNaPosicao(jogador.posicao())));
            }
        });
        fade.play();
    }

    private static String formatarDinheiro(int valor) {
        return String.format(Locale.forLanguageTag("pt-PT"), "%,d €", valor);
    }
}
