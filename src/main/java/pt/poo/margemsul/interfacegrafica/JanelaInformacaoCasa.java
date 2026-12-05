package pt.poo.margemsul.interfacegrafica;

import java.util.Locale;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.geometry.Rectangle2D;
import javafx.stage.Window;
import javafx.util.Duration;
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
import pt.poo.margemsul.modelo.Jogador;

/** Janela com os detalhes da casa selecionada no tabuleiro. */
final class JanelaInformacaoCasa {
    enum Acao { FECHAR, COMPRAR, MELHORAR }

    private JanelaInformacaoCasa() { }

    static void show(Window proprietario, CasaTabuleiro casa, SessaoJogo sessao) {
        mostrar(proprietario, casa, sessao, false);
    }

    static Acao mostrarInteracao(Window proprietario, CasaTabuleiro casa, SessaoJogo sessao) {
        return mostrar(proprietario, casa, sessao, true);
    }

    private static Acao mostrar(Window proprietario, CasaTabuleiro casa, SessaoJogo sessao, boolean incluirAcoes) {
        Dialog<Acao> dialog = new Dialog<>();
        if (proprietario != null) dialog.initOwner(proprietario);
        dialog.setTitle(incluirAcoes ? "Casa onde paraste" : "Detalhes da casa");
        dialog.setResizable(false);
        DialogPane painel = dialog.getDialogPane();
        painel.setGraphic(null);
        painel.getStyleClass().add("janela-informacao-casa");
        painel.getStylesheets().add(
                JanelaInformacaoCasa.class.getResource("/estilos/tema.css").toExternalForm());
        painel.setContent(construirConteudo(casa, sessao, incluirAcoes));
        painel.setPrefWidth(620);
        painel.setMaxWidth(660);
        ButtonType comprar = new ButtonType("Comprar · "
                + formatarDinheiro(sessao.propriedadePendente() == null
                ? 0 : sessao.propriedadePendente().precoCompra()), ButtonBar.ButtonData.OK_DONE);
        ButtonType melhorar = new ButtonType("Melhorar · "
                + formatarDinheiro(casa instanceof CasaPropriedade propriedade
                ? propriedade.custoMelhoria() : 0), ButtonBar.ButtonData.APPLY);
        ButtonType fechar = new ButtonType(incluirAcoes ? "Continuar" : "OK", ButtonBar.ButtonData.CANCEL_CLOSE);
        List<ButtonType> botoes = new ArrayList<>();
        if (incluirAcoes && sessao.podeComprarPropriedadePendente()) botoes.add(comprar);
        if (incluirAcoes && sessao.podeConstruirPropriedadeAtual()) botoes.add(melhorar);
        botoes.add(fechar);
        painel.getButtonTypes().setAll(botoes);
        estilizarBotao(painel, comprar, "botao-acao-casa");
        estilizarBotao(painel, melhorar, "botao-melhoria-casa");
        estilizarBotao(painel, fechar, "botao-continuar-casa");
        dialog.setResultConverter(escolhido -> {
            if (escolhido == comprar) return Acao.COMPRAR;
            if (escolhido == melhorar) return Acao.MELHORAR;
            return Acao.FECHAR;
        });
        dialog.setOnShown(event -> {
            painel.setOpacity(0);
            painel.setTranslateY(9);
            FadeTransition entrada = new FadeTransition(Duration.millis(180), painel);
            entrada.setFromValue(0);
            entrada.setToValue(1);
            entrada.setInterpolator(Interpolator.EASE_OUT);
            TranslateTransition subida = new TranslateTransition(Duration.millis(210), painel);
            subida.setFromY(9);
            subida.setToY(0);
            subida.setInterpolator(Interpolator.EASE_OUT);
            new ParallelTransition(entrada, subida).play();
        });
        return dialog.showAndWait().orElse(Acao.FECHAR);
    }

    private static void estilizarBotao(DialogPane painel, ButtonType tipo, String estilo) {
        if (painel.lookupButton(tipo) instanceof Button botao) botao.getStyleClass().add(estilo);
    }

    private static VBox construirConteudo(CasaTabuleiro casa, SessaoJogo sessao, boolean incluirAcoes) {
        VBox content = new VBox(10);
        content.getStyleClass().add("conteudo-informacao-casa");
        content.setPadding(new Insets(10, 10, 8, 10));

        HBox contexto = new HBox(10);
        contexto.setAlignment(Pos.CENTER_LEFT);
        Label estadoCasa = new Label(incluirAcoes ? "CASA DE DESTINO" : "DETALHES DO TABULEIRO");
        estadoCasa.getStyleClass().add("contexto-informacao-casa");
        Label jogadorAtual = new Label(incluirAcoes ? sessao.jogadorAtual().nome() : "");
        jogadorAtual.getStyleClass().add("jogador-informacao-casa");
        HBox.setHgrow(jogadorAtual, Priority.ALWAYS);
        jogadorAtual.setMaxWidth(Double.MAX_VALUE);
        jogadorAtual.setAlignment(Pos.CENTER_RIGHT);
        contexto.getChildren().addAll(estadoCasa, jogadorAtual);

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
        content.getChildren().addAll(contexto, categoria, nome);
        ImagensProjeto.paraDetalhes(casa)
                .ifPresent(imagem -> content.getChildren().add(criarImagem(imagem, casa)));
        content.getChildren().add(descricao);

        GridPane details = new GridPane();
        details.setHgap(10);
        details.setVgap(10);
        if (casa instanceof CasaPropriedade propriedade) {
            boolean grupoCompleto = propriedade.proprietario() != null
                    && sessao.possuiGrupoCompleto(propriedade.proprietario(), propriedade.grupo());
            adicionarIndicador(details, 0, 0, "Preço de compra", formatarDinheiro(propriedade.precoCompra()));
            boolean transporte = propriedade.grupo() == GrupoPropriedade.TRANSPORTES;
            if (transporte) {
                int quantidadeTransportes = propriedade.transportesDetidosPeloProprietario();
                adicionarIndicador(details, 1, 0, "Transportes do dono",
                        propriedade.proprietario() == null ? "—" : quantidadeTransportes + " / 4");
                adicionarIndicador(details, 0, 1, propriedade.proprietario() == null
                                ? "Renda com 1 transporte" : "Renda atual",
                        formatarDinheiro(propriedade.renda(sessao.dificuldade(), grupoCompleto)));
            } else {
                adicionarIndicador(details, 1, 0, "Renda base", formatarDinheiro(propriedade.rendaBase()));
                adicionarIndicador(details, 0, 1, "Renda nesta dificuldade",
                        formatarDinheiro(propriedade.renda(sessao.dificuldade(), grupoCompleto)));
            }
            adicionarIndicador(details, 1, 1, "Proprietário",
                    propriedade.proprietario() == null ? "Banco" : propriedade.proprietario().nome());
            if (propriedade.grupo() != GrupoPropriedade.TRANSPORTES) {
                adicionarIndicador(details, 0, 2, "Melhorias", propriedade.nivel() + " / 3 níveis");
                adicionarIndicador(details, 1, 2, "Custo por melhoria", formatarDinheiro(propriedade.custoMelhoria()));
            }
        } else if (casa instanceof CasaTaxa fee) {
            adicionarIndicador(details, 0, 0, "Taxa base", formatarDinheiro(fee.valor()));
            adicionarIndicador(details, 1, 0, "Taxa nesta dificuldade", formatarDinheiro(sessao.dificuldade().ajustarEncargo(fee.valor())));
        } else if (casa instanceof CasaEstacionamento) {
            adicionarIndicador(details, 0, 0, "Bónus ao parar", formatarDinheiro(100));
        } else if (casa instanceof CasaInicio) {
            adicionarIndicador(details, 0, 0, "Recebe ao passar", formatarDinheiro(SessaoJogo.BONUS_INICIO));
        } else if (casa instanceof CasaVaiParaPrisao) {
            adicionarIndicador(details, 0, 0, "Destino", "Prisão / visita · casa 10");
            adicionarIndicador(details, 1, 0, "Como sair", "Duplos ou fiança de 50 €");
        } else if (casa instanceof CasaPrisao) {
            Jogador atual = sessao.jogadorAtual();
            adicionarIndicador(details, 0, 0, "Estado", atual.estaPreso() && atual.posicao() == SessaoJogo.POSICAO_PRISAO
                    ? "Preso · tentativa " + atual.tentativasPrisao() + " de 3" : "Só visita · sem penalização");
        } else if (casa instanceof CasaCarta) {
            adicionarIndicador(details, 0, 0, "Efeito", "Retira uma carta do baralho");
        }
        if (!details.getChildren().isEmpty()) content.getChildren().add(details);
        return content;
    }

    private static StackPane criarImagem(Image imagem, CasaTabuleiro casa) {
        ImageView vista = new ImageView(imagem);
        vista.getStyleClass().add("imagem-informacao-casa");
        vista.setAccessibleText("Imagem de " + casa.nome());
        vista.setSmooth(true);
        boolean carta = casa instanceof CasaCarta;
        double largura = carta ? 330 : 550;
        double altura = carta ? 155 : 132;
        vista.setFitWidth(largura);
        vista.setFitHeight(altura);
        vista.setPreserveRatio(carta);
        if (!carta && imagem.getWidth() > 0 && imagem.getHeight() > 0) {
            double proporcao = largura / altura;
            double larguraRecorte = imagem.getWidth();
            double alturaRecorte = imagem.getHeight();
            if (larguraRecorte / alturaRecorte > proporcao) {
                larguraRecorte = alturaRecorte * proporcao;
            } else {
                alturaRecorte = larguraRecorte / proporcao;
            }
            vista.setViewport(new Rectangle2D((imagem.getWidth() - larguraRecorte) / 2,
                    (imagem.getHeight() - alturaRecorte) / 2, larguraRecorte, alturaRecorte));
        }
        StackPane moldura = new StackPane(vista);
        moldura.getStyleClass().add("moldura-informacao-casa");
        moldura.setAlignment(Pos.CENTER);
        moldura.setPrefWidth(570);
        moldura.setPrefHeight(carta ? 165 : 142);
        moldura.setMaxWidth(570);
        if (!carta) {
            Rectangle recorteRedondo = new Rectangle(largura, altura);
            recorteRedondo.setArcWidth(18);
            recorteRedondo.setArcHeight(18);
            vista.setClip(recorteRedondo);
        }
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
            if (sessao.jogadorAtual().estaPreso() && sessao.jogadorAtual().posicao() == SessaoJogo.POSICAO_PRISAO) {
                return "Estás preso nesta casa. Lança duplos para sair, paga 50 € antes de lançar ou paga a fiança depois de três tentativas falhadas.";
            }
            return "Esta é a casa da prisão. Quem aqui chega por uma visita fica livre; quem é enviado para a prisão permanece até sair pelas regras do jogo.";
        }
        if (casa instanceof CasaVaiParaPrisao) {
            return "Vai diretamente para a casa da prisão, na posição 10. Podes tentar lançar duplos até três turnos ou pagar 50 € antes de lançar.";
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
