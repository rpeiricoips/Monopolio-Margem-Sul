package pt.poo.margemsul;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;
import java.util.List;
import java.util.Optional;
import pt.poo.margemsul.controlo.GameController;
import pt.poo.margemsul.controlo.HighScoreStorage;
import pt.poo.margemsul.interfacegrafica.GameScreen;
import pt.poo.margemsul.interfacegrafica.StartScreen;

/** Ponto de entrada da aplicação JavaFX Monopólio da Margem Sul. */
public final class MainApplication extends Application {
    private Stage stage;
    private final HighScoreStorage armazenamentoRecorde = new HighScoreStorage();

    @Override
    public void start(Stage janelaPrincipal) {
        stage = janelaPrincipal;
        stage.setTitle("Monopólio da Margem Sul");
        var logo = getClass().getResource("/imagens/logotipo-margem-sul.png");
        if (logo != null) stage.getIcons().add(new Image(logo.toExternalForm()));
        mostrarEcraInicial();
        // Keep the window within the usable screen area while allowing smaller displays.
        stage.setMinWidth(950);
        stage.setMinHeight(560);
        stage.setMaximized(true);
        stage.show();
    }

    private void mostrarEcraInicial() {
        StartScreen ecra = new StartScreen(armazenamentoRecorde.carregar(), configuracao -> {
            GameController controlador = new GameController(configuracao.nomesJogadores(), configuracao.dificuldade(), armazenamentoRecorde);
            mostrarEcraJogo(controlador, configuracao.fotografiasJogadores());
        });
        stage.setScene(new Scene(ecra, 1080, 760));
        stage.getScene().getStylesheets().add(getClass().getResource("/estilos/tema.css").toExternalForm());
    }

    private void mostrarEcraJogo(GameController controlador, List<Optional<Image>> fotografiasJogadores) {
        GameScreen ecra = new GameScreen(controlador, fotografiasJogadores, this::mostrarEcraInicial);
        Rectangle2D areaUtil = Screen.getPrimary().getVisualBounds();
        double largura = Math.min(1360, Math.max(950, areaUtil.getWidth() - 16));
        double altura = Math.min(860, Math.max(560, areaUtil.getHeight() - 42));
        stage.setScene(new Scene(ecra, largura, altura));
        stage.getScene().getStylesheets().add(getClass().getResource("/estilos/tema.css").toExternalForm());
    }

    /** Arranca a aplicação JavaFX. */
    public static void main(String[] args) {
        launch(args);
    }
}
