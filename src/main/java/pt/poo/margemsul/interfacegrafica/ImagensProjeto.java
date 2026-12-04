package pt.poo.margemsul.interfacegrafica;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;
import javafx.scene.image.Image;
import pt.poo.margemsul.modelo.CasaCarta;
import pt.poo.margemsul.modelo.CasaPrisao;
import pt.poo.margemsul.modelo.CasaPropriedade;
import pt.poo.margemsul.modelo.CasaTabuleiro;
import pt.poo.margemsul.modelo.CasaVaiParaPrisao;
import pt.poo.margemsul.modelo.GrupoPropriedade;

/** Localiza as fotografias e ilustrações usadas nas cartas e nas propriedades. */
final class ImagensProjeto {
    private ImagensProjeto() { }

    static Optional<Image> daCasa(CasaTabuleiro casa) {
        if (casa instanceof CasaPropriedade propriedade) {
            if (propriedade.grupo() == GrupoPropriedade.TRANSPORTES) {
                return carregar(switch (propriedade.nome()) {
                    case "Terminal Fluvial de Cacilhas", "Terminal Fluvial do Barreiro" -> "barco.png";
                    case "Fertagus" -> "fertagus.png";
                    case "Comboios de Portugal" -> "cp.png";
                    default -> null;
                });
            }
            return carregar("localidades/" + slug(propriedade.nome()) + ".png");
        }
        if (casa instanceof CasaCarta carta) {
            return imagemDoBaralho(carta.nome());
        }
        if (casa instanceof CasaPrisao || casa instanceof CasaVaiParaPrisao) {
            return carregar("cartas/prisao.png");
        }
        return Optional.empty();
    }

    static Optional<Image> imagemDoBaralho(String nomeBaralho) {
        return carregar(nomeBaralho.toLowerCase(Locale.ROOT).contains("comunidade")
                ? "cartas/cofre.png" : "cartas/sorte.png");
    }

    private static Optional<Image> carregar(String caminho) {
        if (caminho == null) return Optional.empty();
        var recurso = ImagensProjeto.class.getResource("/imagens/" + caminho);
        return recurso == null ? Optional.empty() : Optional.of(new Image(recurso.toExternalForm(), true));
    }

    private static String slug(String nome) {
        String simples = Normalizer.normalize(nome, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        return simples.replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }
}
