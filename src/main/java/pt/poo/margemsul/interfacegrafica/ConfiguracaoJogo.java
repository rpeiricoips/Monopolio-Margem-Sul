package pt.poo.margemsul.interfacegrafica;

import java.util.List;
import java.util.Optional;
import javafx.scene.image.Image;
import pt.poo.margemsul.modelo.NivelDificuldade;

/** Configuração validada que a vista inicial entrega ao controlador. */
public record ConfiguracaoJogo(List<String> nomesJogadores, List<Optional<Image>> fotografiasJogadores,
                               NivelDificuldade dificuldade) {
    public ConfiguracaoJogo {
        nomesJogadores = List.copyOf(nomesJogadores);
        fotografiasJogadores = List.copyOf(fotografiasJogadores);
    }
}
