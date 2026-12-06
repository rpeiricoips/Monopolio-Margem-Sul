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
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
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
        ScrollPane rolagem = new ScrollPane(construirConteudo(casa, sessao, incluirAcoes));
        rolagem.setFitToWidth(true);
        rolagem.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        rolagem.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        rolagem.setPrefViewportHeight(430);
        rolagem.setMaxHeight(430);
        rolagem.getStyleClass().add("rolagem-informacao-casa");
        painel.setContent(rolagem);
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
        if (casa instanceof CasaPropriedade propriedadeDaCarta) {
            content.getStyleClass().add("carta-casa-propriedade");
            content.setStyle("-fx-background-color: #fffdf7; -fx-border-color: "
                    + propriedadeDaCarta.grupo().cor()
                    + "; -fx-border-width: 2px; -fx-border-radius: 14px; -fx-background-radius: 14px;");
        } else if (casa instanceof CasaTaxa) {
            content.getStyleClass().add("carta-casa-imposto");
        } else if (casa instanceof CasaCarta carta) {
            content.getStyleClass().add(carta.nome().contains("Comunidade")
                    ? "carta-casa-cofre" : "carta-casa-sorte");
        } else if (casa instanceof CasaVaiParaPrisao || casa instanceof CasaPrisao) {
            content.getStyleClass().add("carta-casa-prisao");
        }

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
            categoria.getStyleClass().add("cabecalho-grupo-propriedade");
            categoria.setMaxWidth(Double.MAX_VALUE);
            categoria.setAlignment(Pos.CENTER);
        } else if (casa instanceof CasaCarta carta) {
            boolean comunidade = carta.nome().contains("Comunidade");
            categoria.setText(comunidade ? "COFRE" : "SORTE");
            categoria.setStyle("-fx-background-color: " + (comunidade ? "#0877bd" : "#ed7909")
                    + "; -fx-text-fill: white;");
            categoria.getStyleClass().add("cabecalho-grupo-propriedade");
            categoria.setMaxWidth(Double.MAX_VALUE);
            categoria.setAlignment(Pos.CENTER);
        } else if (casa instanceof CasaTaxa || casa instanceof CasaVaiParaPrisao || casa instanceof CasaPrisao) {
            categoria.setStyle("-fx-background-color: #202020; -fx-text-fill: white;");
            categoria.getStyleClass().add("cabecalho-grupo-propriedade");
            categoria.setMaxWidth(Double.MAX_VALUE);
            categoria.setAlignment(Pos.CENTER);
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
        if (casa instanceof CasaTaxa) {
            Label simboloTaxa = new Label("€");
            simboloTaxa.getStyleClass().add("icone-taxa-casa");
            StackPane molduraTaxa = new StackPane(simboloTaxa);
            molduraTaxa.getStyleClass().add("moldura-taxa-casa");
            content.getChildren().add(molduraTaxa);
        }
        content.getChildren().add(descricao);

        GridPane details = new GridPane();
        details.setHgap(10);
        details.setVgap(10);
        if (casa instanceof CasaPropriedade propriedade) {
            boolean grupoCompleto = propriedade.proprietario() != null
                    && sessao.possuiGrupoCompleto(propriedade.proprietario(), propriedade.grupo());
            adicionarIndicador(details, 0, 0, "Preço de compra", formatarDinheiro(propriedade.precoCompra()));
            adicionarIndicador(details, 1, 0, "Proprietário",
                    propriedade.proprietario() == null ? "Banco" : propriedade.proprietario().nome());
            if (propriedade.grupo() != GrupoPropriedade.TRANSPORTES) {
                adicionarIndicador(details, 0, 1, "Melhorias", propriedade.nivel() + " / 3 níveis");
                adicionarIndicador(details, 1, 1, "Custo por melhoria", formatarDinheiro(propriedade.custoMelhoria()));
            }
            content.getChildren().add(content.getChildren().size() - 1,
                    criarTabelaRendas(propriedade, sessao, grupoCompleto));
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
        boolean cartaBaralho = casa instanceof CasaCarta;
        boolean transporte = casa instanceof CasaPropriedade propriedade
                && propriedade.grupo() == GrupoPropriedade.TRANSPORTES;
        boolean fotografia = casa instanceof CasaPropriedade && !transporte;
        double largura = cartaBaralho ? 360 : 480;
        double altura = cartaBaralho ? 200 : 230;
        vista.setFitWidth(largura);
        vista.setFitHeight(altura);
        vista.setPreserveRatio(!fotografia);
        if (fotografia && imagem.getWidth() > 0 && imagem.getHeight() > 0) {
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
        moldura.setPrefWidth(cartaBaralho ? 390 : 500);
        moldura.setPrefHeight(cartaBaralho ? 215 : 245);
        moldura.setMaxWidth(cartaBaralho ? 390 : 500);
        if (fotografia) {
            Rectangle recorteRedondo = new Rectangle(largura, altura);
            recorteRedondo.setArcWidth(18);
            recorteRedondo.setArcHeight(18);
            vista.setClip(recorteRedondo);
        }
        return moldura;
    }

    private static VBox criarTabelaRendas(CasaPropriedade propriedade, SessaoJogo sessao,
                                          boolean grupoCompleto) {
        VBox tabela = new VBox(1);
        tabela.getStyleClass().add("tabela-rendas-casa");
        boolean transporte = propriedade.grupo() == GrupoPropriedade.TRANSPORTES;
        Label titulo = new Label(transporte
                ? "RENDA POR TRANSPORTES DO PROPRIETÁRIO"
                : "RENDA POR NÍVEL DE MELHORIA");
        titulo.getStyleClass().add("titulo-tabela-rendas-casa");
        tabela.getChildren().add(titulo);

        if (transporte) {
            int transportesAtuais = propriedade.proprietario() == null ? 1
                    : Math.max(1, propriedade.transportesDetidosPeloProprietario());
            int[] valores = {25, 50, 100, 200};
            for (int i = 0; i < valores.length; i++) {
                HBox linha = criarLinhaRenda("" + (i + 1) + (i == 0 ? " transporte" : " transportes"),
                        formatarDinheiro(valores[i]), transportesAtuais == i + 1);
                tabela.getChildren().add(linha);
            }
            Label nota = new Label("A renda depende do número de transportes que o dono possui.");
            nota.getStyleClass().add("nota-tabela-rendas-casa");
            nota.setWrapText(true);
            tabela.getChildren().add(nota);
            return tabela;
        }

        double fatorGrupo = grupoCompleto ? 2.0 : 1.0;
        for (int nivel = 0; nivel <= 3; nivel++) {
            double fatorMelhoria = 1.0 + (0.65 * nivel);
            int renda = (int) Math.round(propriedade.rendaBase() * fatorGrupo
                    * fatorMelhoria * sessao.dificuldade().multiplicadorRenda());
            String nomeNivel = nivel == 0 ? "Sem melhoria"
                    : nivel + (nivel == 1 ? " melhoria" : " melhorias");
            tabela.getChildren().add(criarLinhaRenda(nomeNivel, formatarDinheiro(renda),
                    propriedade.nivel() == nivel));
        }
        Label nota = new Label("Rendas calculadas para " + sessao.dificuldade().nomeApresentacao()
                + (grupoCompleto ? " · grupo completo" : " · grupo incompleto") + ".");
        nota.getStyleClass().add("nota-tabela-rendas-casa");
        tabela.getChildren().add(nota);
        return tabela;
    }

    private static HBox criarLinhaRenda(String nome, String valor, boolean atual) {
        HBox linha = new HBox(8);
        linha.getStyleClass().add("linha-renda-casa");
        if (atual) linha.getStyleClass().add("nivel-atual");
        Label etiqueta = new Label(nome);
        etiqueta.getStyleClass().add("etiqueta-renda-casa");
        HBox.setHgrow(etiqueta, Priority.ALWAYS);
        Label montante = new Label(valor);
        montante.getStyleClass().add("valor-renda-casa");
        linha.getChildren().addAll(etiqueta, new Region(), montante);
        return linha;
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
