package pt.poo.margemsul.interfacegrafica;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import pt.poo.margemsul.modelo.NivelDificuldade;
import pt.poo.margemsul.modelo.Recorde;

/** Menu inicial com escolha de participantes e dificuldade. */
public final class EcraInicial extends BorderPane {
    private final ComboBox<Integer> numeroJogadores = new ComboBox<>();
    private final ComboBox<NivelDificuldade> dificuldade = new ComboBox<>();
    private final VBox camposNomes = new VBox(12);
    private final List<TextField> nomesJogadores = new ArrayList<>();
    private final List<Image> fotografiasJogadores = new ArrayList<>();
    private final List<VistaAvatar> avataresJogadores = new ArrayList<>();
    private final List<Button> botoesRemoverFotografia = new ArrayList<>();
    private final Label mensagemValidacao = new Label(" ");
    private final Consumer<ConfiguracaoJogo> aoIniciar;

    /** Cria o menu inicial e recebe a ação de início de partida. */
    public EcraInicial(Recorde recorde, Consumer<ConfiguracaoJogo> aoIniciar) {
        this.aoIniciar = aoIniciar;
        getStyleClass().add("ecra-inicial");
        setPadding(new Insets(24, 40, 24, 40));
        setTop(construirIdentidadeVisual());
        setCenter(construirConteudo(recorde));
    }

    private HBox construirIdentidadeVisual() {
        Label eyebrow = new Label("JOGO DE TABULEIRO  ·  MARGEM SUL");
        eyebrow.getStyleClass().add("etiqueta");
        Label titulo = new Label("Monopólio da Margem Sul");
        titulo.getStyleClass().add("titulo-destaque");
        Label subtitle = new Label("Percorre a margem sul, compra localidades e constrói o teu império junto ao Tejo.");
        subtitle.getStyleClass().add("subtitulo-destaque");
        subtitle.setWrapText(true);
        VBox copy = new VBox(8, eyebrow, titulo, subtitle);
        copy.getStyleClass().add("texto-destaque");

        ImageView logo = new ImageView(new Image(getClass().getResource("/imagens/logotipo-margem-sul.png").toExternalForm()));
        logo.setFitWidth(316);
        logo.setFitHeight(172);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
        StackPane cartaoLogotipo = new StackPane(logo);
        cartaoLogotipo.getStyleClass().add("cartao-logotipo-destaque");
        cartaoLogotipo.setPadding(new Insets(8));
        cartaoLogotipo.setMinWidth(332);
        cartaoLogotipo.setPrefWidth(332);
        cartaoLogotipo.setMinHeight(190);

        HBox brand = new HBox(24, copy, cartaoLogotipo);
        brand.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(copy, Priority.ALWAYS);
        brand.setPadding(new Insets(0, 0, 18, 0));
        return brand;
    }

    private HBox construirConteudo(Recorde recorde) {
        VBox configuracao = new VBox(18);
        configuracao.getStyleClass().add("painel");
        configuracao.setPadding(new Insets(28));
        configuracao.setMaxWidth(540);

        Label titulo = new Label("Preparar partida");
        titulo.getStyleClass().add("titulo-seccao");
        numeroJogadores.getItems().setAll(2, 3, 4);
        numeroJogadores.setValue(2);
        numeroJogadores.setMaxWidth(Double.MAX_VALUE);
        numeroJogadores.valueProperty().addListener((observable, anterior, atual) -> renderizarCamposNomes());
        dificuldade.getItems().setAll(NivelDificuldade.values());
        dificuldade.setValue(NivelDificuldade.FACIL);
        dificuldade.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
            @Override protected void updateItem(NivelDificuldade item, boolean vazio) {
                super.updateItem(item, vazio);
                setText(vazio || item == null ? null : item.rotuloSelecao());
            }
        });
        dificuldade.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override protected void updateItem(NivelDificuldade item, boolean vazio) {
                super.updateItem(item, vazio);
                setText(vazio || item == null ? null : item.rotuloSelecao());
            }
        });
        dificuldade.setMaxWidth(Double.MAX_VALUE);

        GridPane settings = new GridPane();
        settings.setHgap(18);
        settings.setVgap(12);
        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(50);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(50);
        settings.getColumnConstraints().setAll(left, right);
        settings.add(rotuloCampo("Número de jogadores"), 0, 0);
        settings.add(rotuloCampo("Dificuldade"), 1, 0);
        settings.add(numeroJogadores, 0, 1);
        settings.add(dificuldade, 1, 1);

        Label tituloNomes = new Label("Participantes");
        tituloNomes.getStyleClass().add("rotulo-campo");
        Label notaFotografias = new Label("Fotografias opcionais: ficam disponíveis apenas durante esta partida.");
        notaFotografias.getStyleClass().add("texto-secundario");
        notaFotografias.setWrapText(true);
        renderizarCamposNomes();
        Button start = new Button("Começar partida  →");
        start.getStyleClass().add("botao-principal");
        start.setMaxWidth(Double.MAX_VALUE);
        start.setOnAction(event -> iniciarPartida());
        mensagemValidacao.getStyleClass().add("mensagem-validacao");
        configuracao.getChildren().addAll(titulo, settings, tituloNomes, camposNomes, notaFotografias, mensagemValidacao, start);

        VBox information = new VBox(18);
        information.setMaxWidth(330);
        VBox cartaoRecorde = new VBox(10);
        cartaoRecorde.getStyleClass().add("cartao-recorde");
        cartaoRecorde.setPadding(new Insets(24));
        Label etiquetaRecorde = new Label("RECORDE");
        etiquetaRecorde.getStyleClass().add("etiqueta");
        Label pontuacaoRecorde = new Label(recorde.temRegisto() ? String.format(Locale.forLanguageTag("pt-PT"), "%,d €", recorde.pontuacao()) : "— €");
        pontuacaoRecorde.getStyleClass().add("pontuacao-recorde");
        Label jogadorRecordista = new Label(recorde.temRegisto() ? recorde.nomeJogador() : "Ainda sem pontuação máxima");
        jogadorRecordista.getStyleClass().add("jogador-recordista");
        Label informacaoRecorde = new Label(recorde.temRegisto()
                ? recorde.dificuldade() + "  ·  " + recorde.dataConquista().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : "O melhor resultado fica guardado neste computador.");
        informacaoRecorde.getStyleClass().add("texto-secundario");
        cartaoRecorde.getChildren().addAll(etiquetaRecorde, pontuacaoRecorde, jogadorRecordista, informacaoRecorde);

        VBox cartaoRegras = new VBox(12);
        cartaoRegras.getStyleClass().add("cartao-informacao");
        cartaoRegras.setPadding(new Insets(24));
        Label tituloRegras = new Label("Como se joga");
        tituloRegras.getStyleClass().add("titulo-seccao");
        cartaoRegras.getChildren().addAll(tituloRegras,
                marcadorLista("Lança dois dados e percorre as 40 casas."),
                marcadorLista("Compra cidades e meios de transportes para cobrar rendas."),
                marcadorLista("Completa bairros para construir casas."),
                marcadorLista("Evita a falência: vence o último jogador em jogo."));
        Label notaDificuldade = new Label("Fácil · 1 800 €: mais capital e encargos leves.\n"
                + "Normal · 1 500 €: regras equilibradas.\n"
                + "Difícil · 1 000 €: rendas e encargos mais altos.");
        notaDificuldade.getStyleClass().add("texto-secundario");
        notaDificuldade.setWrapText(true);
        cartaoRegras.getChildren().add(notaDificuldade);
        information.getChildren().addAll(cartaoRecorde, cartaoRegras);

        HBox content = new HBox(26, configuracao, information);
        content.setAlignment(Pos.TOP_CENTER);
        HBox.setHgrow(configuracao, Priority.ALWAYS);
        return content;
    }

    private void renderizarCamposNomes() {
        int count = numeroJogadores.getValue() == null ? 2 : numeroJogadores.getValue();
        List<String> nomesExistentes = nomesJogadores.stream().map(TextField::getText).toList();
        List<Image> fotografiasExistentes = new ArrayList<>(fotografiasJogadores);
        nomesJogadores.clear();
        fotografiasJogadores.clear();
        avataresJogadores.clear();
        botoesRemoverFotografia.clear();
        camposNomes.getChildren().clear();
        for (int i = 0; i < count; i++) {
            final int indice = i;
            String nome = i < nomesExistentes.size() ? nomesExistentes.get(i) : "Jogador " + (i + 1);
            Image fotografia = i < fotografiasExistentes.size() ? fotografiasExistentes.get(i) : null;
            fotografiasJogadores.add(fotografia);
            TextField field = new TextField(nome);
            field.setPromptText("Nome do jogador " + (i + 1));
            field.setMaxWidth(Double.MAX_VALUE);
            VistaAvatar avatar = new VistaAvatar(42);
            avatar.atualizar(fotografia, nome, corJogador(i));
            avataresJogadores.add(avatar);

            Button escolherFotografia = new Button(fotografia == null ? "Escolher foto" : "Alterar foto");
            escolherFotografia.getStyleClass().add("botao-foto");
            escolherFotografia.setOnAction(event -> escolherFotografia(indice, escolherFotografia));
            Button removerFotografia = new Button("×");
            removerFotografia.getStyleClass().add("botao-remover-foto");
            removerFotografia.setTooltip(new Tooltip("Remover fotografia"));
            removerFotografia.setAccessibleText("Remover fotografia de " + nome);
            removerFotografia.setDisable(fotografia == null);
            removerFotografia.setOnAction(event -> {
                fotografiasJogadores.set(indice, null);
                avatar.atualizar(null, field.getText(), corJogador(indice));
                escolherFotografia.setText("Escolher foto");
                removerFotografia.setDisable(true);
            });
            botoesRemoverFotografia.add(removerFotografia);

            Button removerJogador = new Button("−");
            removerJogador.getStyleClass().add("botao-remover-jogador");
            removerJogador.setAccessibleText("Remover jogador " + nome);
            removerJogador.setDisable(count <= 2);
            removerJogador.setTooltip(new Tooltip(count <= 2
                    ? "A partida precisa de pelo menos 2 jogadores."
                    : "Remover jogador " + nome));
            removerJogador.setOnAction(event -> removerParticipante(indice));
            field.textProperty().addListener((observable, anterior, atual) -> {
                avatar.atualizar(fotografiasJogadores.get(indice), atual, corJogador(indice));
                removerFotografia.setAccessibleText("Remover fotografia de " + atual);
                removerJogador.setAccessibleText("Remover jogador " + atual);
                if (count > 2) removerJogador.setTooltip(new Tooltip("Remover jogador " + atual));
            });

            HBox linha = new HBox(8, avatar, field, escolherFotografia, removerFotografia, removerJogador);
            linha.getStyleClass().add("linha-participante-configuracao");
            linha.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(field, Priority.ALWAYS);
            nomesJogadores.add(field);
            camposNomes.getChildren().add(linha);
        }
    }

    private void removerParticipante(int indice) {
        int quantidadeAtual = numeroJogadores.getValue() == null ? 2 : numeroJogadores.getValue();
        if (quantidadeAtual <= 2 || indice < 0 || indice >= nomesJogadores.size()) return;

        nomesJogadores.remove(indice);
        fotografiasJogadores.remove(indice);
        mensagemValidacao.setText(" ");
        numeroJogadores.setValue(quantidadeAtual - 1);
    }

    private void escolherFotografia(int indice, Button botaoEscolher) {
        FileChooser seletor = new FileChooser();
        seletor.setTitle("Escolher fotografia do jogador " + (indice + 1));
        seletor.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Imagens suportadas", "*.png", "*.jpg", "*.jpeg", "*.bmp"));
        java.io.File ficheiro = seletor.showOpenDialog(getScene() == null ? null : getScene().getWindow());
        if (ficheiro == null) return;

        Image fotografia = new Image(ficheiro.toURI().toString(), 256, 256, true, true, false);
        if (fotografia.isError()) {
            mensagemValidacao.setText("Não foi possível abrir essa imagem. Escolhe um ficheiro PNG, JPG ou BMP.");
            return;
        }
        fotografiasJogadores.set(indice, fotografia);
        avataresJogadores.get(indice).atualizar(fotografia, nomesJogadores.get(indice).getText(), corJogador(indice));
        botaoEscolher.setText("Alterar foto");
        botoesRemoverFotografia.get(indice).setDisable(false);
        mensagemValidacao.setText(" ");
    }

    private void iniciarPartida() {
        List<String> names = nomesJogadores.stream().map(TextField::getText).map(valor -> valor == null ? "" : valor.trim()).toList();
        if (names.stream().anyMatch(String::isBlank)) {
            mensagemValidacao.setText("Preenche o nome de todos os jogadores.");
            return;
        }
        if (names.stream().anyMatch(nome -> nome.length() > 18)) {
            mensagemValidacao.setText("Cada nome pode ter no máximo 18 caracteres.");
            return;
        }
        Set<String> unique = new HashSet<>();
        if (names.stream().map(nome -> nome.toLowerCase(Locale.ROOT)).anyMatch(nome -> !unique.add(nome))) {
            mensagemValidacao.setText("Escolhe nomes diferentes para cada jogador.");
            return;
        }
        mensagemValidacao.setText(" ");
        List<Optional<Image>> fotografias = fotografiasJogadores.stream().map(Optional::ofNullable).toList();
        aoIniciar.accept(new ConfiguracaoJogo(names, fotografias, dificuldade.getValue()));
    }

    private static String corJogador(int indice) {
        return List.of("#D94F4F", "#287E76", "#4361A6", "#D89122").get(indice);
    }

    private static Label rotuloCampo(String texto) {
        Label label = new Label(texto);
        label.getStyleClass().add("rotulo-campo");
        return label;
    }

    private static Label marcadorLista(String texto) {
        Label label = new Label("•  " + texto);
        label.getStyleClass().add("linha-regra");
        label.setWrapText(true);
        return label;
    }
}
