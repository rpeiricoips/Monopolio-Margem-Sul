package pt.poo.margemsul;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import java.util.List;
import java.util.Optional;
import pt.poo.margemsul.controlo.ControladorJogo;
import pt.poo.margemsul.controlo.ArmazenamentoRecorde;
import pt.poo.margemsul.interfacegrafica.EcraJogo;
import pt.poo.margemsul.interfacegrafica.EcraInicial;

/** Ponto de entrada da aplicação JavaFX Monopólio da Margem Sul. */
public final class AplicacaoPrincipal extends Application {
    private Stage stage;
    private final ArmazenamentoRecorde armazenamentoRecorde = new ArmazenamentoRecorde();

    @Override
    public void start(Stage janelaPrincipal) {
        stage = janelaPrincipal;
        stage.setTitle("Monopólio da Margem Sul");
        var logo = getClass().getResource("/imagens/logotipo-margem-sul.png");
        if (logo != null) stage.getIcons().add(new Image(logo.toExternalForm()));
        mostrarEcraInicial();
        stage.setMinWidth(1200);
        stage.setMinHeight(760);
        stage.setMaximized(true);
        stage.show();
    }

    private void mostrarEcraInicial() {
        EcraInicial ecra = new EcraInicial(armazenamentoRecorde.carregar(), configuracao -> {
            ControladorJogo controlador = new ControladorJogo(configuracao.nomesJogadores(), configuracao.dificuldade(), armazenamentoRecorde);
            mostrarEcraJogo(controlador, configuracao.fotografiasJogadores());
        });
        stage.setScene(new Scene(ecra, 1080, 760));
        stage.getScene().getStylesheets().add(getClass().getResource("/estilos/tema.css").toExternalForm());
    }

    private void mostrarEcraJogo(ControladorJogo controlador, List<Optional<Image>> fotografiasJogadores) {
        EcraJogo ecra = new EcraJogo(controlador, fotografiasJogadores, this::mostrarEcraInicial);
        stage.setScene(new Scene(ecra, 1360, 860));
        stage.getScene().getStylesheets().add(getClass().getResource("/estilos/tema.css").toExternalForm());
    }

    /** Arranca a aplicação JavaFX. */
    public static void main(String[] args) {
        launch(args);
    }
}
