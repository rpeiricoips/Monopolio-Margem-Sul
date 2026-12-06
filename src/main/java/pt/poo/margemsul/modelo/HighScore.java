package pt.poo.margemsul.modelo;

import java.time.LocalDateTime;

/** HighScore local persistido entre partidas. */
public record HighScore(String nomeJogador, int pontuacao, String dificuldade, LocalDateTime dataConquista) {
    /** @return valor vazio usado quando ainda não existe recorde */
    public static HighScore vazio() { return new HighScore("Ainda sem recorde", 0, "-", null); }

    /** @return verdadeiro se existe uma pontuação gravada */
    public boolean temRegisto() { return dataConquista != null; }
}
