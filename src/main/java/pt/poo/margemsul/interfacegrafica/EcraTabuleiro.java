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
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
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
import javafx.scene.shape.Rectangle;
import javafx.stage.Screen;
import javafx.util.Duration;
import pt.poo.margemsul.modelo.CasaPropriedade;
import pt.poo.margemsul.modelo.CasaTabuleiro;
import pt.poo.margemsul.modelo.Jogador;
import pt.poo.margemsul.modelo.SessaoJogo;
import pt.poo.margemsul.modelo.Tabuleiro;

/** Desenha o tabuleiro elevado e anima os peões pelo percurso. */
public final class EcraTabuleiro extends StackPane {
    private static final double TILE_SIZE_MINIMO = 42;
    private static final double TILE_SIZE_MAXIMO = 94;
    private static final double PROPORCAO_LARGURA_CASA = 1.45;
    private static final double EXTRUSION_SIZE = 8;

    private final List<CasaVisualTabuleiro> casasVisuais = new ArrayList<>(Tabuleiro.NUMERO_CASAS);
    private final GridPane grelha = new GridPane();
    private final Pane camadaPeoes = new Pane();
    private final Region baseTabuleiro = new Region();
    private final List<Optional<Image>> fotografiasJogadores;
    private StackPane centro;
    private Pane painelImagemCentro;
    private ImageView imagemFundoCentro;
    private ImageView imagemCompletaCentro;
    private Rectangle sombraCentro;
    private Rectangle recorteCentro;
    private double tamanhoCasa = 58;
    private double larguraCasa = 58;
    private Consumer<CasaTabuleiro> aoSelecionarCasa = casa -> { };
    private SessaoJogo sessaoAtual;
    private boolean animacaoEntradaIniciada;

    /** Cria a grelha do percurso, a base com relevo e a imagem central. */
    public EcraTabuleiro(List<Optional<Image>> fotografiasJogadores) {
        this.fotografiasJogadores = List.copyOf(fotografiasJogadores);
        getStyleClass().add("plataforma-tabuleiro");
        setAlignment(Pos.CENTER);

        baseTabuleiro.getStyleClass().add("base-tabuleiro-3d");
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

        centro = new StackPane();
        centro.getStyleClass().add("centro-tabuleiro");
        centro.setAlignment(Pos.CENTER);
        painelImagemCentro = new Pane();
        recorteCentro = new Rectangle();
        painelImagemCentro.setClip(recorteCentro);
        Image logotipo = new Image(getClass().getResource("/imagens/logotipo-margem-sul.png").toExternalForm());

        imagemFundoCentro = new ImageView(logotipo);
        imagemFundoCentro.setManaged(false);
        imagemFundoCentro.setPreserveRatio(true);
        imagemFundoCentro.setSmooth(true);
        imagemFundoCentro.setOpacity(0.36);
        imagemFundoCentro.setEffect(new GaussianBlur(20));

        sombraCentro = new Rectangle();
        sombraCentro.setManaged(false);
        sombraCentro.setFill(Color.rgb(13, 49, 37, 0.16));

        imagemCompletaCentro = new ImageView(logotipo);
        imagemCompletaCentro.setManaged(false);
        imagemCompletaCentro.setPreserveRatio(true);
        imagemCompletaCentro.setSmooth(true);

        painelImagemCentro.getChildren().addAll(imagemFundoCentro, sombraCentro, imagemCompletaCentro);
        centro.getChildren().add(painelImagemCentro);
        painelImagemCentro.widthProperty().addListener((obs, antigo, novo) -> dimensionarImagensCentro());
        painelImagemCentro.heightProperty().addListener((obs, antigo, novo) -> dimensionarImagensCentro());
        grelha.add(centro, 1, 1, 9, 9);
        GridPane.setHgrow(centro, Priority.ALWAYS);
        GridPane.setVgrow(centro, Priority.ALWAYS);

        camadaPeoes.setMouseTransparent(true);
        camadaPeoes.setPickOnBounds(false);

        getChildren().addAll(baseTabuleiro, grelha, camadaPeoes);
        dimensionar(1360, 860);

        sceneProperty().addListener((observable, anterior, novaCena) -> {
            if (novaCena != null) {
                dimensionar(novaCena.getWidth(), novaCena.getHeight());
                novaCena.widthProperty().addListener((escuta, valorAntigo, valorNovo) ->
                        dimensionar(valorNovo.doubleValue(), novaCena.getHeight()));
                novaCena.heightProperty().addListener((escuta, valorAntigo, valorNovo) ->
                        dimensionar(novaCena.getWidth(), valorNovo.doubleValue()));
                if (!animacaoEntradaIniciada) {
                    animacaoEntradaIniciada = true;
                    animarEntrada();
                }
            }
        });
    }

    /** Ajusta o tamanho do percurso ao espaço útil da janela. */
    private void dimensionar(double larguraCena, double alturaCena) {
        Screen monitor = Screen.getPrimary();
        if (getScene() != null && getScene().getWindow() != null) {
            var janela = getScene().getWindow();
            var monitores = Screen.getScreensForRectangle(janela.getX(), janela.getY(),
                    Math.max(1, janela.getWidth()), Math.max(1, janela.getHeight()));
            if (!monitores.isEmpty()) monitor = monitores.get(0);
        }
        Rectangle2D areaVisivel = monitor.getVisualBounds();
        double alturaMoldura = getScene() != null && getScene().getWindow() != null
                && getScene().getWindow().getHeight() > getScene().getHeight()
                ? getScene().getWindow().getHeight() - getScene().getHeight() : 42;
        double larguraUtil = Math.min(larguraCena, Math.max(0, areaVisivel.getWidth() - 16));
        double alturaUtil = Math.min(alturaCena, Math.max(0, areaVisivel.getHeight() - alturaMoldura));
        double limiteHorizontal = (larguraUtil - 396) / 11;
        double limiteVertical = (alturaUtil - 80) / 11;
        double novaAlturaCasa = Math.max(TILE_SIZE_MINIMO, Math.min(TILE_SIZE_MAXIMO, limiteVertical));
        double novaLarguraCasa = Math.max(TILE_SIZE_MINIMO, Math.min(limiteHorizontal,
                Math.min(TILE_SIZE_MAXIMO * PROPORCAO_LARGURA_CASA,
                        novaAlturaCasa * PROPORCAO_LARGURA_CASA)));
        if (Math.abs(novaAlturaCasa - tamanhoCasa) < 0.5
                && Math.abs(novaLarguraCasa - larguraCasa) < 0.5) return;
        tamanhoCasa = novaAlturaCasa;
        larguraCasa = novaLarguraCasa;

        for (CasaVisualTabuleiro casa : casasVisuais) casa.dimensionar(larguraCasa, tamanhoCasa);
        double dimensaoFaceLargura = larguraCasa * 11 + 4;
        double dimensaoFaceAltura = tamanhoCasa * 11 + 4;
        double dimensaoExteriorLargura = dimensaoFaceLargura + EXTRUSION_SIZE;
        double dimensaoExteriorAltura = dimensaoFaceAltura + EXTRUSION_SIZE;
        double dimensaoFaceMinima = TILE_SIZE_MINIMO * 11 + 4;
        double dimensaoExteriorMinima = dimensaoFaceMinima + EXTRUSION_SIZE;
        baseTabuleiro.setMinSize(dimensaoFaceMinima, dimensaoFaceMinima);
        baseTabuleiro.setPrefSize(dimensaoFaceLargura, dimensaoFaceAltura);
        baseTabuleiro.setMaxSize(dimensaoFaceLargura, dimensaoFaceAltura);
        grelha.setMinSize(dimensaoFaceMinima, dimensaoFaceMinima);
        grelha.setPrefSize(dimensaoFaceLargura, dimensaoFaceAltura);
        grelha.setMaxSize(dimensaoFaceLargura, dimensaoFaceAltura);
        camadaPeoes.setMinSize(dimensaoFaceMinima, dimensaoFaceMinima);
        camadaPeoes.setPrefSize(dimensaoFaceLargura, dimensaoFaceAltura);
        camadaPeoes.setMaxSize(dimensaoFaceLargura, dimensaoFaceAltura);
        centro.setMaxSize(larguraCasa * 9, tamanhoCasa * 9);
        setMinSize(dimensaoExteriorMinima, dimensaoExteriorMinima);
        setPrefSize(dimensaoExteriorLargura, dimensaoExteriorAltura);
        setMaxSize(dimensaoExteriorLargura, dimensaoExteriorAltura);
        requestLayout();
        dimensionarImagensCentro();
    }

    /** Preenche o centro com uma versão desfocada e mostra o logótipo inteiro, sem o esticar. */
    private void dimensionarImagensCentro() {
        if (painelImagemCentro == null) return;
        double largura = painelImagemCentro.getWidth();
        double altura = painelImagemCentro.getHeight();
        if (largura <= 0 || altura <= 0) return;

        recorteCentro.setWidth(largura);
        recorteCentro.setHeight(altura);
        sombraCentro.setWidth(largura);
        sombraCentro.setHeight(altura);
        sombraCentro.relocate(0, 0);

        Image imagem = imagemCompletaCentro.getImage();
        if (imagem == null || imagem.getWidth() <= 0 || imagem.getHeight() <= 0) return;

        double escalaFundo = Math.max(largura / imagem.getWidth(), altura / imagem.getHeight());
        double larguraFundo = imagem.getWidth() * escalaFundo;
        double alturaFundo = imagem.getHeight() * escalaFundo;
        imagemFundoCentro.setFitWidth(larguraFundo);
        imagemFundoCentro.setFitHeight(alturaFundo);
        imagemFundoCentro.relocate((largura - larguraFundo) / 2, (altura - alturaFundo) / 2);

        double margem = Math.min(largura, altura) * 0.035;
        double escalaLogotipo = Math.min((largura - margem * 2) / imagem.getWidth(),
                (altura - margem * 2) / imagem.getHeight());
        double larguraLogotipo = imagem.getWidth() * escalaLogotipo;
        double alturaLogotipo = imagem.getHeight() * escalaLogotipo;
        imagemCompletaCentro.setFitWidth(larguraLogotipo);
        imagemCompletaCentro.setFitHeight(alturaLogotipo);
        imagemCompletaCentro.relocate((largura - larguraLogotipo) / 2, (altura - alturaLogotipo) / 2);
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
        double metadePeao = peao.getBoundsInLocal().getWidth() / 2;
        peao.relocate(inicio.getX() - metadePeao, inicio.getY() - metadePeao);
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
        VistaAvatar peao = new VistaAvatar(Math.min(28, tamanhoCasa * 0.48));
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
            double metadePeao = peao.getBoundsInLocal().getWidth() / 2;
            peao.relocate(fim.getX() - metadePeao, fim.getY() - metadePeao);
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
        private final ImageView miniatura = new ImageView();
        private final Label titulo = new Label();
        private final Label preco = new Label();
        private final Label proprietario = new Label();
        private final HBox linhaTitulo = new HBox(2);
        private final HBox linhaInformacao = new HBox(3);
        private final HBox pecas = new HBox(1);
        private final Tooltip dicaCasa = new Tooltip();
        private String corCategoria = "#DCEFE1";
        private String corTextoCategoria = "#173D2D";
        private ScaleTransition animacaoAterragem;

        private CasaVisualTabuleiro() {
            getStyleClass().add("casa-tabuleiro");
            Tooltip.install(this, dicaCasa);
            setAlignment(Pos.TOP_CENTER);
            setSpacing(0);
            dimensionar(larguraCasa, tamanhoCasa);
            categoria.getStyleClass().add("categoria-casa");
            categoria.setMaxWidth(Double.MAX_VALUE);
            categoria.setAlignment(Pos.CENTER);
            miniatura.getStyleClass().add("miniatura-casa-tabuleiro");
            miniatura.setPreserveRatio(true);
            miniatura.setSmooth(true);
            miniatura.setVisible(false);
            miniatura.setManaged(false);
            titulo.getStyleClass().add("nome-casa");
            titulo.setWrapText(true);
            titulo.setMinHeight(0);
            titulo.setMaxHeight(Double.MAX_VALUE);
            titulo.setAlignment(Pos.CENTER);
            titulo.setMaxWidth(larguraCasa - 5);
            HBox.setHgrow(titulo, Priority.ALWAYS);
            linhaTitulo.setAlignment(Pos.CENTER);
            linhaTitulo.setMaxWidth(Double.MAX_VALUE);
            linhaTitulo.getChildren().addAll(miniatura, titulo);
            preco.getStyleClass().add("preco-casa");
            preco.setAlignment(Pos.CENTER);
            preco.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(preco, Priority.ALWAYS);
            proprietario.getStyleClass().add("proprietario-casa");
            proprietario.setAlignment(Pos.CENTER);
            proprietario.setWrapText(false);
            proprietario.setMaxWidth(Double.MAX_VALUE);
            linhaInformacao.setAlignment(Pos.CENTER);
            linhaInformacao.setMaxWidth(Double.MAX_VALUE);
            linhaInformacao.getChildren().addAll(preco, proprietario);
            pecas.getStyleClass().add("pecas-casa");
            pecas.setMaxWidth(larguraCasa - 4);
            pecas.setMinHeight(0);
            pecas.setAlignment(Pos.CENTER);
            pecas.setManaged(false);
            getChildren().addAll(categoria, linhaTitulo, linhaInformacao, pecas);
        }

        @Override
        protected void layoutChildren() {
            Insets insets = getInsets();
            double x = insets.getLeft();
            double largura = Math.max(0, getWidth() - insets.getLeft() - insets.getRight());
            double y = insets.getTop();
            double altura = Math.max(0, getHeight() - insets.getTop() - insets.getBottom());
            if (largura <= 0 || altura <= 0) return;

            double espaco = Math.min(0.7, altura * 0.012);
            double alturaCategoria = Math.min(categoria.prefHeight(largura), altura * 0.22);
            double alturaInformacao = Math.min(linhaInformacao.prefHeight(largura), altura * 0.24);
            double alturaPecas = pecas.isManaged()
                    ? Math.min(pecas.prefHeight(largura), altura * 0.14) : 0;
            int elementosVisiveis = 2 + (linhaInformacao.isManaged() ? 1 : 0)
                    + (pecas.isManaged() ? 1 : 0);
            double alturaTitulo = Math.max(0, altura - alturaCategoria - alturaInformacao
                    - alturaPecas - espaco * (elementosVisiveis - 1));

            categoria.resizeRelocate(x, y, largura, alturaCategoria);
            y += alturaCategoria + espaco;
            double alturaImagem = Math.min(10, altura * 0.18);
            miniatura.setFitHeight(alturaImagem);
            miniatura.setFitWidth(alturaImagem);
            linhaTitulo.resizeRelocate(x, y, largura, alturaTitulo);
            y += alturaTitulo + espaco;
            if (linhaInformacao.isManaged()) {
                linhaInformacao.resizeRelocate(x, y, largura, alturaInformacao);
                y += alturaInformacao + espaco;
            }
            if (pecas.isManaged()) {
                pecas.resizeRelocate(x, y, largura, alturaPecas);
            }
        }

        private void dimensionar(double largura, double altura) {
            double escalaTexto = Math.min(largura, altura);
            setPrefSize(largura, altura);
            setMinSize(TILE_SIZE_MINIMO, TILE_SIZE_MINIMO);
            setMaxSize(largura, altura);
            setSpacing(Math.min(1.8, altura * 0.018));
            miniatura.setFitWidth(Math.min(10, altura * 0.18));
            miniatura.setFitHeight(Math.min(10, altura * 0.18));
            titulo.setStyle("-fx-font-size: " + fonteTitulo(escalaTexto, titulo.getText().length()) + "px;");
            double margemFaixa = Math.max(0.8, Math.min(1.2, altura * 0.022));
            categoria.setPadding(new Insets(margemFaixa, 2, margemFaixa, 2));
            aplicarEstiloCategoria(fonteCategoria(escalaTexto));
            preco.setStyle("-fx-font-size: " + fontePreco(escalaTexto) + "px;");
            proprietario.setStyle("-fx-font-size: " + fonteProprietario(escalaTexto) + "px;");
            titulo.setMaxWidth(largura - 5);
            categoria.setMaxWidth(largura - 4);
            preco.setMaxWidth(largura - 4);
            proprietario.setMaxWidth(largura * 0.58);
            linhaTitulo.setMaxWidth(largura - 2);
            linhaInformacao.setMaxWidth(largura - 2);
            pecas.setMaxWidth(largura - 4);
        }

        private static double fonteTitulo(double tamanho, int comprimento) {
            double base = tamanho < 50 ? 8.0 : tamanho < 62 ? 9.0 : tamanho < 74 ? 10.0 : tamanho < 88 ? 11.2 : 12.0;
            if (comprimento > 22) base -= 1.1;
            else if (comprimento > 17) base -= 0.4;
            return Math.max(7.4, base);
        }

        private static double fonteCategoria(double tamanho) {
            return tamanho < 50 ? 6.7 : tamanho < 62 ? 7.3 : tamanho < 74 ? 8.2 : tamanho < 88 ? 9.0 : 9.4;
        }

        private static double fontePreco(double tamanho) {
            return tamanho < 50 ? 7.2 : tamanho < 62 ? 8.2 : tamanho < 74 ? 8.8 : tamanho < 88 ? 9.5 : 10.0;
        }

        private static double fonteProprietario(double tamanho) {
            return tamanho < 50 ? 6.4 : tamanho < 62 ? 7.2 : tamanho < 74 ? 8.2 : tamanho < 88 ? 9.0 : 9.4;
        }

        private void atualizar(CasaTabuleiro casa, List<Jogador> jogadores, int indice, Jogador jogadorEmAnimacao) {
            titulo.setText(nomeApresentacao(casa) + (casa instanceof CasaPropriedade p && p.nivel() > 0 ? "\nM" + p.nivel() : ""));
            double escalaTexto = Math.min(larguraCasa, tamanhoCasa);
            titulo.setStyle("-fx-font-size: " + fonteTitulo(escalaTexto, titulo.getText().length()) + "px;");
            String textoAcessivel = casa.nome();
            if (casa instanceof CasaPropriedade propriedade) {
                preco.setText(propriedade.precoCompra() + " €");
                preco.setManaged(true);
                textoAcessivel += " · Preço: " + propriedade.precoCompra() + " €";
                if (propriedade.proprietario() != null) {
                    String nomeDono = propriedade.proprietario().nome();
                    String nomeDonoCurto = nomeDono.startsWith("Jogador ")
                            ? nomeDono.replaceFirst("Jogador ", "J") : nomeDono;
                    proprietario.setText("Dono: " + nomeDonoCurto);
            proprietario.setStyle("-fx-font-size: " + fonteProprietario(escalaTexto)
                            + "px; -fx-border-color: transparent transparent transparent "
                            + propriedade.proprietario().cor() + "; -fx-border-width: 0 0 0 2px;");
                    proprietario.setManaged(true);
                    textoAcessivel += " · Dono: " + nomeDono;
                    proprietario.setTooltip(new Tooltip("Dono: " + nomeDono));
                } else {
                    proprietario.setText("");
                    proprietario.setStyle("-fx-font-size: " + fonteProprietario(escalaTexto) + "px;");
                    proprietario.setManaged(false);
                    proprietario.setTooltip(null);
                }
                linhaInformacao.setManaged(true);
            } else {
                preco.setText("");
                preco.setManaged(false);
                proprietario.setText("");
                proprietario.setStyle("-fx-font-size: " + fonteProprietario(escalaTexto) + "px;");
                proprietario.setManaged(false);
                proprietario.setTooltip(null);
                linhaInformacao.setManaged(false);
            }
            setAccessibleText(textoAcessivel);
            dicaCasa.setText(textoAcessivel);
            categoria.setText(categoriaApresentacao(casa));
            var imagem = ImagensProjeto.imagemNoTabuleiro(casa);
            miniatura.setImage(imagem.orElse(null));
            miniatura.setFitHeight(Math.min(10, tamanhoCasa * 0.18));
            miniatura.setFitWidth(Math.min(10, tamanhoCasa * 0.18));
            miniatura.setAccessibleText(imagem.isPresent() ? "Imagem de " + casa.nome() : null);
            miniatura.setVisible(imagem.isPresent());
            miniatura.setManaged(imagem.isPresent());
            corCategoria = casa instanceof CasaPropriedade propriedade ? propriedade.grupo().cor() : "#DCEFE1";
            corTextoCategoria = casa instanceof CasaPropriedade propriedade
                    && propriedade.grupo() == pt.poo.margemsul.modelo.GrupoPropriedade.TRANSPORTES ? "white" : "#173D2D";
            aplicarEstiloCategoria(fonteCategoria(escalaTexto));
            preco.setStyle("-fx-font-size: " + fontePreco(escalaTexto) + "px;");
            pecas.setMaxWidth(larguraCasa - 4);
            List<Jogador> jogadoresNaCasa = jogadores.stream()
                    .filter(jogador -> !jogador.estaFalido() && jogador.posicao() == indice && jogador != jogadorEmAnimacao)
                    .toList();
            pecas.getChildren().clear();
            double tamanhoPeao = Math.min(tamanhoCasa * 0.11, jogadoresNaCasa.size() > 2 ? 6 : 7);
            for (Jogador jogador : jogadoresNaCasa) {
                VistaAvatar avatar = new VistaAvatar(tamanhoPeao);
                avatar.atualizar(fotografiaDoJogador(jogador), jogador.nome(), jogador.cor());
                avatar.setAccessibleText("Peão de " + jogador.nome());
                pecas.getChildren().add(avatar);
            }
            pecas.setManaged(!pecas.getChildren().isEmpty());
            setOpacity(jogadores.stream().anyMatch(jogador -> jogador.estaFalido() && jogador.posicao() == indice) ? 0.60 : 1.0);
        }

        private void aplicarEstiloCategoria(double tamanhoLetra) {
            categoria.setStyle("-fx-font-size: " + tamanhoLetra + "px; -fx-background-color: "
                    + corCategoria + "; -fx-text-fill: " + corTextoCategoria + ";");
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
                case "Alhos Vedros" -> "Alhos\nVedros";
                case "Costa da Caparica" -> "Costa da\nCaparica";
                case "Fernão Ferro" -> "Fernão\nFerro";
                case "Santo André" -> "Santo\nAndré";
                case "Baixa da Banheira" -> "Baixa da\nBanheira";
                case "Vale da Amoreira" -> "Vale da\nAmoreira";
                case "Sarilhos Grandes" -> "Sarilhos\nGrandes";
                case "Quinta do Conde" -> "Quinta do\nConde";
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
                case "Terminal Fluvial de Cacilhas" -> "Terminal Fluvial\nde Cacilhas";
                case "Terminal Fluvial do Barreiro" -> "Terminal Fluvial\ndo Barreiro";
                case "Comboios de Portugal" -> "Comboios de\nPortugal";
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
                    case SESIMBRA -> "SESIMBRA";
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
