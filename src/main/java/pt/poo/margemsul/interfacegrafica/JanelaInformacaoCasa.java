package pt.poo.margemsul.interfacegrafica;

import java.util.Locale;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import pt.poo.margemsul.modelo.CasaTabuleiro;
import pt.poo.margemsul.modelo.CasaCarta;
import pt.poo.margemsul.modelo.CasaTaxa;
import pt.poo.margemsul.modelo.SessaoJogo;
import pt.poo.margemsul.modelo.CasaVaiParaPrisao;
import pt.poo.margemsul.modelo.CasaPrisao;
import pt.poo.margemsul.modelo.CasaEstacionamento;
import pt.poo.margemsul.modelo.GrupoPropriedade;
import pt.poo.margemsul.modelo.CasaPropriedade;
import pt.poo.margemsul.modelo.CasaInicio;

/** Janela com os detalhes da casa selecionada no tabuleiro. */
final class JanelaInformacaoCasa {
    private JanelaInformacaoCasa() { }

    static void show(Window proprietario, CasaTabuleiro casa, SessaoJogo sessao) {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION, "", ButtonType.OK);
        if (proprietario != null) dialog.initOwner(proprietario);
        dialog.setTitle("Informação da casa");
        dialog.setHeaderText(null);
        dialog.getDialogPane().getStyleClass().add("janela-informacao-casa");
        dialog.getDialogPane().getStylesheets().add(
                JanelaInformacaoCasa.class.getResource("/estilos/tema.css").toExternalForm());
        dialog.getDialogPane().setContent(construirConteudo(casa, sessao));
        dialog.getDialogPane().setPrefWidth(500);
        dialog.showAndWait();
    }

    private static VBox construirConteudo(CasaTabuleiro casa, SessaoJogo sessao) {
        VBox content = new VBox(13);
        content.getStyleClass().add("conteudo-informacao-casa");
        content.setPadding(new Insets(8, 4, 4, 4));

        Label categoria = new Label(casa.categoria().toUpperCase(Locale.ROOT));
        categoria.getStyleClass().add("categoria-informacao-casa");
        if (casa instanceof CasaPropriedade propriedade) {
            String foreground = propriedade.grupo() == GrupoPropriedade.TRANSPORTES ? "white" : "#183b3c";
            categoria.setStyle("-fx-background-color: " + propriedade.grupo().cor()
                    + "; -fx-text-fill: " + foreground + ";");
        }

        Label nome = new Label(casa.nome());
        nome.getStyleClass().add("titulo-informacao-casa");
        nome.setWrapText(true);
        Label descricao = new Label(descricaoDe(casa, sessao));
        descricao.getStyleClass().add("descricao-informacao-casa");
        descricao.setWrapText(true);
        content.getChildren().addAll(categoria, nome);
        ImagensProjeto.daCasa(casa).ifPresent(imagem -> content.getChildren().add(criarImagem(imagem)));
        content.getChildren().add(descricao);

        GridPane details = new GridPane();
        details.setHgap(10);
        details.setVgap(10);
        if (casa instanceof CasaPropriedade propriedade) {
            boolean grupoCompleto = propriedade.proprietario() != null
                    && sessao.possuiGrupoCompleto(propriedade.proprietario(), propriedade.grupo());
            adicionarIndicador(details, 0, 0, "Preço de compra", formatarDinheiro(propriedade.precoCompra()));
            adicionarIndicador(details, 1, 0, "Renda base", formatarDinheiro(propriedade.rendaBase()));
            adicionarIndicador(details, 0, 1, "Renda nesta dificuldade",
                    formatarDinheiro(propriedade.renda(sessao.dificuldade(), grupoCompleto)));
            adicionarIndicador(details, 1, 1, "Proprietário",
                    propriedade.proprietario() == null ? "Banco" : propriedade.proprietario().nome());
            adicionarIndicador(details, 0, 2, "Melhorias",
                    propriedade.grupo() == GrupoPropriedade.TRANSPORTES ? "Não disponíveis" : propriedade.nivel() + " / 3 níveis");
            adicionarIndicador(details, 1, 2, "Custo por melhoria",
                    propriedade.grupo() == GrupoPropriedade.TRANSPORTES ? "—" : formatarDinheiro(propriedade.custoMelhoria()));
        } else if (casa instanceof CasaTaxa fee) {
            adicionarIndicador(details, 0, 0, "Taxa base", formatarDinheiro(fee.valor()));
            adicionarIndicador(details, 1, 0, "Taxa nesta dificuldade", formatarDinheiro(sessao.dificuldade().ajustarEncargo(fee.valor())));
        } else if (casa instanceof CasaEstacionamento) {
            adicionarIndicador(details, 0, 0, "Bónus ao parar", formatarDinheiro(100));
        } else if (casa instanceof CasaInicio) {
            adicionarIndicador(details, 0, 0, "Recebe ao passar", formatarDinheiro(SessaoJogo.BONUS_INICIO));
        } else if (casa instanceof CasaVaiParaPrisao) {
            adicionarIndicador(details, 0, 0, "Próxima posição", "Prisão · casa 10");
            adicionarIndicador(details, 1, 0, "Efeito", "Perde o turno seguinte");
        } else if (casa instanceof CasaPrisao) {
            adicionarIndicador(details, 0, 0, "Efeito", "Sem penalização");
        } else if (casa instanceof CasaCarta) {
            adicionarIndicador(details, 0, 0, "Efeito", "Retira uma carta do baralho");
        }
        if (!details.getChildren().isEmpty()) content.getChildren().add(details);
        return content;
    }

    private static StackPane criarImagem(Image imagem) {
        ImageView vista = new ImageView(imagem);
        vista.getStyleClass().add("imagem-informacao-casa");
        vista.setFitWidth(450);
        vista.setFitHeight(205);
        vista.setPreserveRatio(true);
        vista.setSmooth(true);
        StackPane moldura = new StackPane(vista);
        moldura.getStyleClass().add("moldura-informacao-casa");
        moldura.setAlignment(Pos.CENTER);
        moldura.setPrefWidth(450);
        moldura.setPrefHeight(215);
        moldura.setMaxWidth(450);
        return moldura;
    }

    private static void adicionarIndicador(GridPane grid, int column, int row, String titulo, String valor) {
        VBox carta = new VBox(4);
        carta.getStyleClass().add("indicador-informacao-casa");
        carta.setAlignment(Pos.CENTER_LEFT);
        Label rotulo = new Label(titulo.toUpperCase(Locale.ROOT));
        rotulo.getStyleClass().add("rotulo-indicador-informacao-casa");
        Label detail = new Label(valor);
        detail.getStyleClass().add("valor-indicador-informacao-casa");
        detail.setWrapText(true);
        carta.getChildren().addAll(rotulo, detail);
        carta.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(carta, Priority.ALWAYS);
        grid.add(carta, column, row);
    }

    private static String descricaoDe(CasaTabuleiro casa, SessaoJogo sessao) {
        if (casa instanceof CasaPropriedade propriedade) {
            if (propriedade.grupo() == GrupoPropriedade.TRANSPORTES) {
                return "Ligação de transporte comprável que cobra renda a quem nela parar. Os transportes não recebem melhorias nem duplicam a renda por grupo completo.";
            }
            return "Localidade do grupo " + propriedade.grupo().nomeApresentacao()
                    + ". Pode ser comprada e desenvolvida; completar o grupo duplica a renda. As melhorias, até nível 3, devem ser distribuídas de forma equilibrada.";
        }
        if (casa instanceof CasaInicio) {
            return "Recebe " + formatarDinheiro(SessaoJogo.BONUS_INICIO)
                    + " quando passa pelo Início. Parar nesta casa não atribui um segundo bónus.";
        }
        if (casa instanceof CasaTaxa) {
            return "Ao parar nesta casa, paga a taxa ajustada pelo nível "
                    + sessao.dificuldade().nomeApresentacao() + ".";
        }
        if (casa instanceof CasaEstacionamento) {
            return "Parar no Parque Livre atribui um bónus de " + formatarDinheiro(100) + ".";
        }
        if (casa instanceof CasaPrisao) {
            return "Estás apenas de visita. Esta casa não aplica penalização nem suspende turnos.";
        }
        if (casa instanceof CasaVaiParaPrisao) {
            return "Avança diretamente para a prisão, na casa 10, e perdes o próximo turno.";
        }
        if (casa instanceof CasaCarta) {
            return casa.nome().contains("Comunidade")
                    ? "Retira uma carta da Comunidade e aplica o efeito indicado. A carta volta ao fundo do baralho."
                    : "Retira uma Carta da Margem e aplica o efeito indicado. A carta volta ao fundo do baralho.";
        }
        return "Casa especial do tabuleiro.";
    }

    private static String formatarDinheiro(int valor) {
        return String.format(Locale.forLanguageTag("pt-PT"), "%,d €", valor);
    }
}
