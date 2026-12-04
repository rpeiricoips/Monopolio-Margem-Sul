package pt.poo.margemsul.interfacegrafica;

import java.util.Random;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import javafx.scene.control.Label;
import pt.poo.margemsul.modelo.LancamentoDados;

/** Apresenta e anima os dois dados antes de mostrar o resultado da jogada. */
public final class VistaDados extends HBox {
    private final FaceDado primeiroDado = new FaceDado();
    private final FaceDado segundoDado = new FaceDado();
    private final Label somaDados = new Label("—");
    private final Random aleatorio = new Random();
    private Timeline alteracoesFace;
    private ParallelTransition animacao;

    /** Cria o mostrador com dois dados e o espaço para a soma. */
    public VistaDados() {
        super(9);
        getStyleClass().add("mostrador-dados");
        setAlignment(Pos.CENTER);
        somaDados.getStyleClass().add("soma-dados");
        getChildren().addAll(primeiroDado, segundoDado, somaDados);
        primeiroDado.mostrarValor(1);
        segundoDado.mostrarValor(1);
    }

    /** Mostra valores aleatórios durante a animação e termina no lançamento real. */
    public void animarPara(LancamentoDados resultado, Runnable aoTerminar) {
        if (alteracoesFace != null) alteracoesFace.stop();
        if (animacao != null) animacao.stop();
        primeiroDado.definirAnimacaoAtiva(true);
        segundoDado.definirAnimacaoAtiva(true);

        alteracoesFace = new Timeline(new KeyFrame(Duration.millis(80), event -> {
            primeiroDado.mostrarValor(aleatorio.nextInt(6) + 1);
            segundoDado.mostrarValor(aleatorio.nextInt(6) + 1);
        }));
        alteracoesFace.setCycleCount(15);
        alteracoesFace.play();

        RotateTransition primeiraRotacao = rodar(primeiroDado, 1080 + aleatorio.nextInt(360));
        RotateTransition segundaRotacao = rodar(segundoDado, -(1080 + aleatorio.nextInt(360)));
        ScaleTransition primeiroRessalto = ressaltar(primeiroDado);
        ScaleTransition segundoRessalto = ressaltar(segundoDado);
        animacao = new ParallelTransition(primeiraRotacao, segundaRotacao, primeiroRessalto, segundoRessalto);
        animacao.setOnFinished(event -> {
            alteracoesFace.stop();
            primeiroDado.mostrarValor(resultado.primeiroDado());
            segundoDado.mostrarValor(resultado.segundoDado());
            primeiroDado.definirAnimacaoAtiva(false);
            segundoDado.definirAnimacaoAtiva(false);
            primeiroDado.setRotate(0);
            segundoDado.setRotate(0);
            primeiroDado.setScaleX(1);
            primeiroDado.setScaleY(1);
            segundoDado.setScaleX(1);
            segundoDado.setScaleY(1);
            somaDados.setText("= " + resultado.somaDados());
            somaDados.setAccessibleText("Soma dos dados: " + resultado.somaDados());
            aoTerminar.run();
        });
        animacao.play();
    }

    /** Substitui os dados por uma mensagem, por exemplo, quando o jogador está preso. */
    public void mostrarMensagem(String mensagem) {
        if (alteracoesFace != null) alteracoesFace.stop();
        if (animacao != null) animacao.stop();
        primeiroDado.definirAnimacaoAtiva(false);
        segundoDado.definirAnimacaoAtiva(false);
        somaDados.setText(mensagem);
        somaDados.setAccessibleText(mensagem);
    }

    private static RotateTransition rodar(FaceDado die, double angle) {
        RotateTransition transition = new RotateTransition(Duration.millis(1200), die);
        transition.setByAngle(angle);
        transition.setInterpolator(Interpolator.EASE_OUT);
        return transition;
    }

    private static ScaleTransition ressaltar(FaceDado die) {
        ScaleTransition transition = new ScaleTransition(Duration.millis(420), die);
        transition.setFromX(1);
        transition.setFromY(1);
        transition.setToX(1.14);
        transition.setToY(1.14);
        transition.setAutoReverse(true);
        transition.setCycleCount(2);
        return transition;
    }

    private static final class FaceDado extends StackPane {
        private static final int[][] PATTERNS = {
                {}, {4}, {0, 8}, {0, 4, 8}, {0, 2, 6, 8}, {0, 2, 4, 6, 8}, {0, 2, 3, 5, 6, 8}
        };
        private final Circle[] pips = new Circle[9];

        private FaceDado() {
            getStyleClass().add("face-dado");
            setAlignment(Pos.CENTER);
            GridPane grid = new GridPane();
            grid.setHgap(3);
            grid.setVgap(3);
            grid.setAlignment(Pos.CENTER);
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 3; column++) {
                    int indice = row * 3 + column;
                    Circle pip = new Circle(4.2);
                    pip.getStyleClass().add("ponto-dado");
                    pip.setVisible(false);
                    pips[indice] = pip;
                    GridPane.setHalignment(pip, HPos.CENTER);
                    GridPane.setValignment(pip, VPos.CENTER);
                    grid.add(pip, column, row);
                }
            }
            getChildren().add(grid);
            mostrarValor(1);
        }

        private void mostrarValor(int valor) {
            for (Circle pip : pips) pip.setVisible(false);
            for (int indice : PATTERNS[valor]) pips[indice].setVisible(true);
            setAccessibleText("Dado: " + valor);
        }

        private void definirAnimacaoAtiva(boolean rolling) {
            getStyleClass().remove("rolling");
            if (rolling) getStyleClass().add("rolling");
        }
    }
}
