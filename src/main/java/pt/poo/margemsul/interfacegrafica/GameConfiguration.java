package pt.poo.margemsul.interfacegrafica;

import java.util.List;
import java.util.Optional;
import javafx.scene.image.Image;
import pt.poo.margemsul.modelo.DifficultyLevel;

/** Configuração validada que a vista inicial entrega ao controlador. */
public record GameConfiguration(List<String> nomesJogadores, List<Optional<Image>> fotografiasJogadores,
                               DifficultyLevel dificuldade) {
    public GameConfiguration {
        nomesJogadores = List.copyOf(nomesJogadores);
        fotografiasJogadores = List.copyOf(fotografiasJogadores);
    }
}
