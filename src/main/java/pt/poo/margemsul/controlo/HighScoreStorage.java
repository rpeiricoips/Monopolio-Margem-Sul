package pt.poo.margemsul.controlo;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Properties;
import pt.poo.margemsul.modelo.DifficultyLevel;
import pt.poo.margemsul.modelo.HighScore;

/** Lê e grava o recorde local num ficheiro de propriedades codificado em UTF-8. */
public final class HighScoreStorage {
    private final Path ficheiro = Path.of(System.getProperty("user.home"), ".monopolio-margem-sul", "recorde.properties");
    private final Path ficheiroAnterior = Path.of(System.getProperty("user.home"), ".monopoly-margem-sul", "recorde.properties");
    private String ultimoErro = "";

    /** @return recorde guardado, ou um recorde vazio se o ficheiro ainda não existe */
    public HighScore carregar() {
        Path ficheiroDeLeitura = Files.exists(ficheiro) ? ficheiro : ficheiroAnterior;
        if (!Files.exists(ficheiroDeLeitura)) return HighScore.vazio();
        Properties propriedades = new Properties();
        try (Reader reader = Files.newBufferedReader(ficheiroDeLeitura)) {
            propriedades.load(reader);
            HighScore recordeCarregado = new HighScore(
                    propriedades.getProperty("nomeJogador", propriedades.getProperty("player", "Ainda sem recorde")),
                    Integer.parseInt(propriedades.getProperty("pontuacao", propriedades.getProperty("score", "0"))),
                    propriedades.getProperty("dificuldade", propriedades.getProperty("difficulty", "-")),
                    LocalDateTime.parse(propriedades.getProperty("dataConquista", propriedades.getProperty("achievedAt"))));
            ultimoErro = "";
            return recordeCarregado;
        } catch (IOException | RuntimeException exception) {
            ultimoErro = "Não foi possível ler o recorde local: " + exception.getMessage();
            return HighScore.vazio();
        }
    }

    /** Grava a pontuação caso ultrapasse o melhor resultado existente. */
    public boolean registarSeSuperior(String nomeJogador, int pontuacao, DifficultyLevel dificuldade) {
        HighScore atual = carregar();
        if (pontuacao <= atual.pontuacao()) return false;
        Properties propriedades = new Properties();
        propriedades.setProperty("nomeJogador", nomeJogador);
        propriedades.setProperty("pontuacao", Integer.toString(pontuacao));
        propriedades.setProperty("dificuldade", dificuldade.nomeApresentacao());
        propriedades.setProperty("dataConquista", LocalDateTime.now().toString());
        try {
            Files.createDirectories(ficheiro.getParent());
            try (Writer writer = Files.newBufferedWriter(ficheiro)) {
                propriedades.store(writer, "HighScore local - Monopólio da Margem Sul");
            }
            ultimoErro = "";
            return true;
        } catch (IOException exception) {
            ultimoErro = "Não foi possível gravar o recorde: " + exception.getMessage();
            return false;
        }
    }

    /** @return mensagem de erro da última operação, se ocorreu uma falha de disco */
    public String ultimoErro() { return ultimoErro; }
}
