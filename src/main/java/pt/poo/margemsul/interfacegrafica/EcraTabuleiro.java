package pt.poo.margemsul.interfacegrafica;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import pt.poo.margemsul.modelo.CasaPropriedade;
import pt.poo.margemsul.modelo.CasaTabuleiro;
import pt.poo.margemsul.modelo.EstadoPartida;
import pt.poo.margemsul.modelo.Jogador;
import pt.poo.margemsul.modelo.SessaoJogo;
import pt.poo.margemsul.modelo.Tabuleiro;

/** Desenha o tabuleiro elevado e anima os peões pelo percurso. */
public final class EcraTabuleiro extends StackPane {
    private static final double TILE_SIZE = 58;
    private static final double FACE_SIZE = TILE_SIZE * 11 + 4;
    private static final double EXTRUSION_SIZE = 10;

    private final List<CasaVisualTabuleiro> casasVisuais = new ArrayList<>(Tabuleiro.NUMERO_CASAS);
    private final GridPane grelha = new GridPane();
    private final Pane camadaPeoes = new Pane();
    private final List<Optional<Image>> fotografiasJogadores;
    private final Label rotuloRondaCentro = new Label();
    private final Label rotuloTurnoCentro = new Label();
    private Consumer<CasaTabuleiro> aoSelecionarCasa = casa -> { };
    private SessaoJogo sessaoAtual;
    private boolean animacaoEntradaIniciada;

    /** Cria a grelha do percurso, a base com relevo e o painel central. */
    public EcraTabuleiro(List<Optional<Image>> fotografiasJogadores) {
        this.fotografiasJogadores = List.copyOf(fotografiasJogadores);
        getStyleClass().add("plataforma-tabuleiro");
        setAlignment(Pos.CENTER);

        Region baseTabuleiro = new Region();
        baseTabuleiro.getStyleClass().add("base-tabuleiro-3d");
        baseTabuleiro.setMinSize(FACE_SIZE, FACE_SIZE);
        baseTabuleiro.setPrefSize(FACE_SIZE, FACE_SIZE);
        baseTabuleiro.setMaxSize(FACE_SIZE, FACE_SIZE);
        baseTabuleiro.setTranslateX(8);
        baseTabuleiro.setTranslateY(10);
        baseTabuleiro.setMouseTransparent(true);

        grelha.getStyleClass().add("grelha-tabuleiro");
        grelha.setHgap(0);
        grelha.setVgap(0);
        grelha.setAlignment(Pos.CENTER);
        grelha.setPadding(new Insets(2));
        for (int i = 0; i < Tabuleiro.NUMERO_CASAS; i++) {
            CasaVisualTabuleiro tile = new CasaVisualTabuleiro();
            casasVisuais.add(tile);
            int[] location = coordenadasDaCasa(i);
            grelha.add(tile, location[1], location[0]);
            int posicao = i;
            tile.setOnMouseClicked(event -> {
                if (sessaoAtual != null) {
                    aoSelecionarCasa.accept(sessaoAtual.tabuleiro().casaNaPosicao(posicao));
                    event.consume();
                }
            });
        }

        VBox center = new VBox(12);
        center.getStyleClass().add("centro-tabuleiro");
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(26));
        center.setMaxSize(TILE_SIZE * 9, TILE_SIZE * 9);
        ImageView logo = new ImageView(new Image(getClass().getResource("/imagens/logotipo-margem-sul.png").toExternalForm()));
        logo.setFitWidth(238);
        logo.setFitHeight(132);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
        StackPane molduraLogotipo = new StackPane(logo);
        molduraLogotipo.getStyleClass().add("moldura-logotipo-centro");
        molduraLogotipo.setPadding(new Insets(4));
        rotuloRondaCentro.getStyleClass().add("ronda-centro");
        rotuloTurnoCentro.getStyleClass().add("turno-centro");
        rotuloTurnoCentro.setWrapText(true);
        Label descricao = new Label("Lança os dados, escolhe as tuas propriedades e percorre a margem do Tejo.");
        descricao.getStyleClass().add("descricao-centro");
        descricao.setWrapText(true);
        descricao.setMaxWidth(350);
        center.getChildren().addAll(molduraLogotipo, rotuloRondaCentro, rotuloTurnoCentro, descricao);
        grelha.add(center, 1, 1, 9, 9);
        GridPane.setHgrow(center, Priority.ALWAYS);
        GridPane.setVgrow(center, Priority.ALWAYS);
        grelha.setMinSize(FACE_SIZE, FACE_SIZE);
        grelha.setPrefSize(FACE_SIZE, FACE_SIZE);
        grelha.setMaxSize(FACE_SIZE, FACE_SIZE);

        camadaPeoes.setMinSize(FACE_SIZE, FACE_SIZE);
        camadaPeoes.setPrefSize(FACE_SIZE, FACE_SIZE);
        camadaPeoes.setMaxSize(FACE_SIZE, FACE_SIZE);
        camadaPeoes.setMouseTransparent(true);
        camadaPeoes.setPickOnBounds(false);

        getChildren().addAll(baseTabuleiro, grelha, camadaPeoes);
        double dimensaoExterior = FACE_SIZE + EXTRUSION_SIZE;
        setMinSize(dimensaoExterior, dimensaoExterior);
        setPrefSize(dimensaoExterior, dimensaoExterior);
        setMaxSize(dimensaoExterior, dimensaoExterior);

        sceneProperty().addListener((observable, anterior, novaCena) -> {
            if (novaCena != null && !animacaoEntradaIniciada) {
                animacaoEntradaIniciada = true;
                animarEntrada();
            }
        });
    }

    /** Atualiza proprietários e peões segundo o estado atual da sessão. */
    public void atualizar(SessaoJogo sessao) {
        atualizar(sessao, null);
    }

    /** Atualiza a vista, podendo esconder temporariamente o peão em movimento. */
    public void atualizar(SessaoJogo sessao, Jogador jogadorEmAnimacao) {
        sessaoAtual = sessao;
        for (int i = 0; i < sessao.tabuleiro().casas().size(); i++) {
            casasVisuais.get(i).atualizar(sessao.tabuleiro().casaNaPosicao(i), sessao.jogadores(), i, jogadorEmAnimacao);
        }
        rotuloRondaCentro.setText("RONDA " + sessao.ronda());
        rotuloTurnoCentro.setText(sessao.estado() == EstadoPartida.TERMINADA && sessao.vencedor() != null
                ? "🏆 " + sessao.vencedor().nome() + " venceu!"
                : "Turno: " + sessao.jogadorAtual().nome());
    }

    /** Percorre visualmente as casas lançadas e aplica um efeito se a casa resolver outro destino. */
    public void animarMovimento(Jogador jogador, int posicaoInicial, int casasLancadas, Runnable aoTerminar) {
        Runnable quandoTerminar = aoTerminar == null ? () -> { } : aoTerminar;
        int destinoDepoisDosDados = Math.floorMod(posicaoInicial + casasLancadas, Tabuleiro.NUMERO_CASAS);
        int destinoFinal = jogador.posicao();
        if (jogador.estaFalido() || getScene() == null || grelha.getWidth() <= 0 || grelha.getHeight() <= 0) {
            destacarCasa(destinoFinal, quandoTerminar);
            return;
        }

        grelha.applyCss();
        grelha.layout();
        camadaPeoes.applyCss();
        camadaPeoes.layout();

        StackPane peao = criarPeaoAnimado(jogador);
        Point2D inicio = centroDaCasa(posicaoInicial);
        peao.relocate(inicio.getX() - 14, inicio.getY() - 14);
        camadaPeoes.getChildren().add(peao);

        SequentialTransition percurso = new SequentialTransition();
        int posicaoAtual = posicaoInicial;
        Point2D pontoAtual = inicio;
        for (int passo = 0; passo < casasLancadas; passo++) {
            int proximaPosicao = (posicaoAtual + 1) % Tabuleiro.NUMERO_CASAS;
            Point2D proximoPonto = centroDaCasa(proximaPosicao);
            TranslateTransition deslocacao = new TranslateTransition(Duration.millis(105), peao);
            deslocacao.setByX(proximoPonto.getX() - pontoAtual.getX());
            deslocacao.setByY(proximoPonto.getY() - pontoAtual.getY());
            deslocacao.setInterpolator(Interpolator.EASE_BOTH);

            ScaleTransition ressalto = new ScaleTransition(Duration.millis(52), peao);
            ressalto.setFromX(1);
            ressalto.setFromY(1);
            ressalto.setToX(1.13);
            ressalto.setToY(1.13);
            ressalto.setAutoReverse(true);
            ressalto.setCycleCount(2);
            percurso.getChildren().add(new ParallelTransition(deslocacao, ressalto));
            posicaoAtual = proximaPosicao;
            pontoAtual = proximoPonto;
        }

        percurso.setOnFinished(event -> {
            if (destinoDepoisDosDados == destinoFinal) {
                terminarMovimento(peao, destinoFinal, quandoTerminar);
            } else {
                destacarCasa(destinoDepoisDosDados, () -> animarDeslocacaoEspecial(peao, destinoFinal, quandoTerminar));
            }
        });
        percurso.play();
    }

    /** Define a ação executada quando o utilizador seleciona uma casa. */
    public void definirAcaoAoSelecionarCasa(Consumer<CasaTabuleiro> aoSelecionarCasa) {
        this.aoSelecionarCasa = aoSelecionarCasa == null ? casa -> { } : aoSelecionarCasa;
    }

    private void animarEntrada() {
        setOpacity(0);
        setScaleX(0.96);
        setScaleY(0.96);
        FadeTransition aparecer = new FadeTransition(Duration.millis(420), this);
        aparecer.setFromValue(0);
        aparecer.setToValue(1);
        ScaleTransition crescer = new ScaleTransition(Duration.millis(460), this);
        crescer.setFromX(0.96);
        crescer.setFromY(0.96);
        crescer.setToX(1);
        crescer.setToY(1);
        crescer.setInterpolator(Interpolator.EASE_OUT);
        new ParallelTransition(aparecer, crescer).play();
    }

    private StackPane criarPeaoAnimado(Jogador jogador) {
        VistaAvatar peao = new VistaAvatar(28);
        peao.atualizar(fotografiaDoJogador(jogador), jogador.nome(), jogador.cor());
        peao.setMouseTransparent(true);
        peao.setAccessibleText("Peão de " + jogador.nome());
        peao.setEffect(new DropShadow(9, 0, 3, Color.color(0, 0, 0, 0.38)));
        return peao;
    }

    private Image fotografiaDoJogador(Jogador jogador) {
        if (sessaoAtual == null) return null;
        int indice = sessaoAtual.jogadores().indexOf(jogador);
        return indice >= 0 && indice < fotografiasJogadores.size()
                ? fotografiasJogadores.get(indice).orElse(null) : null;
    }

    private Point2D centroDaCasa(int indice) {
        CasaVisualTabuleiro casa = casasVisuais.get(indice);
        Point2D centroNaCena = casa.localToScene(casa.getWidth() / 2, casa.getHeight() / 2);
        return camadaPeoes.sceneToLocal(centroNaCena);
    }

    private void animarDeslocacaoEspecial(StackPane peao, int destino, Runnable aoTerminar) {
        Point2D fim = centroDaCasa(destino);
        FadeTransition desaparecer = new FadeTransition(Duration.millis(150), peao);
        desaparecer.setFromValue(1);
        desaparecer.setToValue(0.12);
        ScaleTransition encolher = new ScaleTransition(Duration.millis(150), peao);
        encolher.setFromX(1);
        encolher.setFromY(1);
        encolher.setToX(0.55);
        encolher.setToY(0.55);
        ParallelTransition sair = new ParallelTransition(desaparecer, encolher);
        sair.setOnFinished(event -> {
            peao.relocate(fim.getX() - 14, fim.getY() - 14);
            peao.setTranslateX(0);
            peao.setTranslateY(0);
            FadeTransition aparecer = new FadeTransition(Duration.millis(220), peao);
            aparecer.setFromValue(0.12);
            aparecer.setToValue(1);
            ScaleTransition crescer = new ScaleTransition(Duration.millis(220), peao);
            crescer.setFromX(0.55);
            crescer.setFromY(0.55);
            crescer.setToX(1.12);
            crescer.setToY(1.12);
            crescer.setAutoReverse(true);
            crescer.setCycleCount(2);
            ParallelTransition chegar = new ParallelTransition(aparecer, crescer);
            chegar.setOnFinished(fimEvento -> terminarMovimento(peao, destino, aoTerminar));
            chegar.play();
        });
        sair.play();
    }

    private void terminarMovimento(StackPane peao, int destino, Runnable aoTerminar) {
        camadaPeoes.getChildren().remove(peao);
        destacarCasa(destino, aoTerminar);
    }

    private void destacarCasa(int indice, Runnable aoTerminar) {
        if (indice < 0 || indice >= casasVisuais.size()) {
            aoTerminar.run();
            return;
        }
        casasVisuais.get(indice).destacarAterragem(aoTerminar);
    }

    private static int[] coordenadasDaCasa(int indice) {
        if (indice == 0) return new int[]{10, 10};
        if (indice <= 9) return new int[]{10, 10 - indice};
        if (indice == 10) return new int[]{10, 0};
        if (indice <= 19) return new int[]{20 - indice, 0};
        if (indice == 20) return new int[]{0, 0};
        if (indice <= 29) return new int[]{0, indice - 20};
        if (indice == 30) return new int[]{0, 10};
        return new int[]{indice - 30, 10};
    }

    private final class CasaVisualTabuleiro extends VBox {
        private final Label categoria = new Label();
        private final Label titulo = new Label();
        private final Label proprietario = new Label();
        private final HBox pecas = new HBox(1);
        private ScaleTransition animacaoAterragem;

        private CasaVisualTabuleiro() {
            getStyleClass().add("casa-tabuleiro");
            setAlignment(Pos.TOP_CENTER);
            setSpacing(2);
            setPrefSize(TILE_SIZE, TILE_SIZE);
            setMinSize(TILE_SIZE, TILE_SIZE);
            setMaxSize(TILE_SIZE, TILE_SIZE);
            categoria.getStyleClass().add("categoria-casa");
            categoria.setMaxWidth(Double.MAX_VALUE);
            categoria.setAlignment(Pos.CENTER);
            titulo.getStyleClass().add("nome-casa");
            titulo.setWrapText(true);
            titulo.setAlignment(Pos.CENTER);
            titulo.setMaxWidth(TILE_SIZE - 5);
            VBox.setVgrow(titulo, Priority.ALWAYS);
            proprietario.getStyleClass().add("proprietario-casa");
            pecas.getStyleClass().add("pecas-casa");
            pecas.setMaxWidth(TILE_SIZE - 4);
            pecas.setMinHeight(14);
            pecas.setAlignment(Pos.CENTER);
            getChildren().addAll(categoria, titulo, proprietario, pecas);
        }

        private void atualizar(CasaTabuleiro casa, List<Jogador> jogadores, int indice, Jogador jogadorEmAnimacao) {
            titulo.setText(nomeApresentacao(casa));
            categoria.setText(categoriaApresentacao(casa));
            String cor = casa instanceof CasaPropriedade propriedade ? propriedade.grupo().cor() : "#DCEFE1";
            String textoCategoria = casa instanceof CasaPropriedade propriedade
                    && propriedade.grupo() == pt.poo.margemsul.modelo.GrupoPropriedade.TRANSPORTES ? "white" : "#173D2D";
            categoria.setStyle("-fx-background-color: " + cor + "; -fx-text-fill: " + textoCategoria + ";");
            if (casa instanceof CasaPropriedade propriedade) {
                proprietario.setText(propriedade.proprietario() == null ? propriedade.precoCompra() + " €" : propriedade.proprietario().nome());
            } else {
                proprietario.setText("");
            }
            List<Jogador> jogadoresNaCasa = jogadores.stream()
                    .filter(jogador -> !jogador.estaFalido() && jogador.posicao() == indice && jogador != jogadorEmAnimacao)
                    .toList();
            pecas.getChildren().clear();
            double tamanhoPeao = jogadoresNaCasa.size() > 2 ? 12 : 17;
            for (Jogador jogador : jogadoresNaCasa) {
                VistaAvatar avatar = new VistaAvatar(tamanhoPeao);
                avatar.atualizar(fotografiaDoJogador(jogador), jogador.nome(), jogador.cor());
                avatar.setAccessibleText("Peão de " + jogador.nome());
                pecas.getChildren().add(avatar);
            }
            setOpacity(jogadores.stream().anyMatch(jogador -> jogador.estaFalido() && jogador.posicao() == indice) ? 0.60 : 1.0);
        }

        private void destacarAterragem(Runnable aoTerminar) {
            if (animacaoAterragem != null) animacaoAterragem.stop();
            if (!getStyleClass().contains("casa-destino")) getStyleClass().add("casa-destino");
            ScaleTransition ressalto = new ScaleTransition(Duration.millis(210), this);
            ressalto.setFromX(1);
            ressalto.setFromY(1);
            ressalto.setToX(1.1);
            ressalto.setToY(1.1);
            ressalto.setAutoReverse(true);
            ressalto.setCycleCount(2);
            ressalto.setInterpolator(Interpolator.EASE_BOTH);
            ressalto.setOnFinished(event -> {
                getStyleClass().remove("casa-destino");
                aoTerminar.run();
            });
            animacaoAterragem = ressalto;
            ressalto.play();
        }

        private static String nomeApresentacao(CasaTabuleiro casa) {
            return switch (casa.nome()) {
                case "Costa da Caparica" -> "Costa da\nCaparica";
                case "Fernão Ferro" -> "Fernão\nFerro";
                case "Santo André" -> "Santo\nAndré";
                case "Baixa da Banheira" -> "Baixa da\nBanheira";
                case "Vale da Amoreira" -> "Vale da\nAmoreira";
                case "Sarilhos Grandes" -> "Sarilhos\nGrandes";
                case "Praias do Sado" -> "Praias do\nSado";
                case "Alto da Guerra" -> "Alto da\nGuerra";
                case "Parque Livre" -> "Parque\nLivre";
                case "Taxa Municipal" -> "Taxa\nMunicipal";
                case "Taxa Turística" -> "Taxa\nTurística";
                case "Portagem da Ponte" -> "Portagem da\nPonte";
                case "Carta da Margem" -> "Carta da\nMargem";
                case "Carta da Comunidade" -> "Carta da\nComunidade";
                case "Visita à Prisão" -> "Visita à\nPrisão";
                case "Vai para a Prisão" -> "Vai para a\nPrisão";
                case "Terminal Fluvial de Cacilhas" -> "Terminal\nCacilhas";
                case "Terminal Fluvial do Barreiro" -> "Terminal\nBarreiro";
                case "Fertagus do Fogueteiro" -> "Fertagus\nFogueteiro";
                case "Fertagus de Setúbal" -> "Fertagus\nSetúbal";
                case "Metro Sul do Tejo" -> "Metro Sul\nTejo";
                case "Quinta do Anjo" -> "Quinta do\nAnjo";
                default -> casa.nome();
            };
        }

        private static String categoriaApresentacao(CasaTabuleiro casa) {
            if (casa instanceof CasaPropriedade propriedade) {
                return switch (propriedade.grupo()) {
                    case ALMADA -> "ALMADA";
                    case SEIXAL -> "SEIXAL";
                    case BARREIRO -> "BARREIRO";
                    case MOITA -> "MOITA";
                    case MONTIJO -> "MONTIJO";
                    case SETUBAL -> "SETÚBAL";
                    case PALMELA -> "PALMELA";
                    case TRANSPORTES -> "TRANSP.";
                };
            }
            return switch (casa.categoria()) {
                case "Partida" -> "INÍCIO";
                case "Visita" -> "VISITA";
                case "Penalização" -> "PRISÃO";
                default -> casa.categoria().toUpperCase(Locale.ROOT);
            };
        }
    }
}
