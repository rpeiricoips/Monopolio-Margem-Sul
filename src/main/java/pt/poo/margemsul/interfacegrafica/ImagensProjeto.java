package pt.poo.margemsul.interfacegrafica;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import javafx.scene.image.Image;
import pt.poo.margemsul.modelo.CasaCarta;
import pt.poo.margemsul.modelo.CasaPrisao;
import pt.poo.margemsul.modelo.CasaPropriedade;
import pt.poo.margemsul.modelo.CasaTabuleiro;
import pt.poo.margemsul.modelo.CasaVaiParaPrisao;
import pt.poo.margemsul.modelo.CartaDeslocacao;
import pt.poo.margemsul.modelo.CartaMonetaria;
import pt.poo.margemsul.modelo.CartaRetirada;
import pt.poo.margemsul.modelo.GrupoPropriedade;

/** Localiza as fotografias e ilustrações usadas nas cartas e nas propriedades. */
final class ImagensProjeto {
    private static final Map<String, Image> CACHE = new ConcurrentHashMap<>();

    private ImagensProjeto() { }

    static Optional<Image> daCasa(CasaTabuleiro casa) {
        return caminhoDaCasa(casa).flatMap(caminho -> carregar(caminho, true));
    }

    /** Carrega a fotografia do popup de forma imediata para o seu tamanho ficar disponível antes da janela abrir. */
    static Optional<Image> paraDetalhes(CasaTabuleiro casa) {
        return caminhoDaCasa(casa).flatMap(caminho -> carregar(caminho, false));
    }

    private static Optional<String> caminhoDaCasa(CasaTabuleiro casa) {
        if (casa instanceof CasaPropriedade propriedade) {
            if (propriedade.grupo() == GrupoPropriedade.TRANSPORTES) {
                String imagem = switch (propriedade.nome()) {
                    case "Terminal Fluvial de Cacilhas", "Terminal Fluvial do Barreiro" -> "barco.png";
                    case "Fertagus" -> "fertagus.png";
                    case "Comboios de Portugal" -> "cp.png";
                    default -> null;
                };
                return imagem == null ? Optional.empty() : Optional.of("cartas/" + imagem);
            }
            if (propriedade.nome().equals("Sesimbra")) return Optional.of("localidades/sesimbra.jpg");
            if (propriedade.nome().equals("Quinta do Conde")) return Optional.of("localidades/quinta-do-conde.jpg");
            return Optional.of("localidades/" + slug(propriedade.nome()) + ".png");
        }
        if (casa instanceof CasaCarta carta) {
            return Optional.of(caminhoDoBaralho(carta.nome()));
        }
        if (casa instanceof CasaPrisao || casa instanceof CasaVaiParaPrisao) {
            return Optional.of("cartas/prisao.png");
        }
        return Optional.empty();
    }

    static Optional<Image> imagemDoBaralho(String nomeBaralho) {
        return carregar(caminhoDoBaralho(nomeBaralho));
    }

    /** Escolhe a ilustração da carta retirada, usando o destino ou o efeito quando disponível. */
    static Optional<Image> imagemDaCarta(CartaRetirada retirada) {
        if (retirada == null) return Optional.empty();

        if (retirada.carta() instanceof CartaDeslocacao && retirada.destino() != null) {
            Optional<String> imagemDestino = switch (retirada.destino()) {
                case "Cacilhas" -> Optional.of("localidades/cacilhas.png");
                case "Coina" -> Optional.of("localidades/coina.png");
                case "Alto da Guerra" -> Optional.of("localidades/alto-da-guerra.png");
                default -> Optional.empty();
            };
            if (imagemDestino.isPresent()) return carregar(imagemDestino.get());
        }

        if (retirada.carta() instanceof CartaMonetaria monetaria) {
            String descricao = monetaria.descricao().toLowerCase(Locale.ROOT);
            if (descricao.contains("festa da cidade")) return carregar("cartas/sorte.png");
            if (descricao.contains("barco")) return carregar("cartas/barco.png");
            if (monetaria.valor() > 0) return carregar("cartas/cofre.png");
        }

        return imagemDoBaralho(retirada.nomeBaralho());
    }

    static Optional<Image> imagemNoTabuleiro(CasaTabuleiro casa) {
        if ((casa instanceof CasaPropriedade propriedade
                && propriedade.grupo() == GrupoPropriedade.TRANSPORTES)
                || casa instanceof CasaCarta || casa instanceof CasaPrisao || casa instanceof CasaVaiParaPrisao) {
            return daCasa(casa);
        }
        return Optional.empty();
    }

    private static Optional<Image> carregar(String caminho) {
        return carregar(caminho, true);
    }

    private static Optional<Image> carregar(String caminho, boolean emSegundoPlano) {
        if (caminho == null) return Optional.empty();
        var recurso = ImagensProjeto.class.getResource("/imagens/" + caminho);
        if (recurso == null) return Optional.empty();
        if (emSegundoPlano) {
            return Optional.of(CACHE.computeIfAbsent(caminho,
                    ignorado -> new Image(recurso.toExternalForm(), true)));
        }
        return Optional.of(CACHE.compute(caminho, (ignorado, existente) -> {
            if (existente != null && existente.getProgress() >= 1 && !existente.isError()) return existente;
            return new Image(recurso.toExternalForm(), false);
        }));
    }

    private static String caminhoDoBaralho(String nomeBaralho) {
        return nomeBaralho.toLowerCase(Locale.ROOT).contains("comunidade")
                ? "cartas/cofre.png" : "cartas/sorte.png";
    }

    private static String slug(String nome) {
        String simples = Normalizer.normalize(nome, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        return simples.replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }
}
