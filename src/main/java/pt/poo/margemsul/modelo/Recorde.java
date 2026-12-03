package pt.poo.margemsul.modelo;

import java.time.LocalDateTime;

/** Recorde local persistido entre partidas. */
public record Recorde(String nomeJogador, int pontuacao, String dificuldade, LocalDateTime dataConquista) {
    /** @return valor vazio usado quando ainda não existe recorde */
    public static Recorde vazio() { return new Recorde("Ainda sem recorde", 0, "-", null); }

    /** @return verdadeiro se existe uma pontuação gravada */
    public boolean temRegisto() { return dataConquista != null; }
}
