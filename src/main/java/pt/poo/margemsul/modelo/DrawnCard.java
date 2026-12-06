package pt.poo.margemsul.modelo;

/** Informação pronta para apresentar a carta e o efeito após a sua resolução. */
public record DrawnCard(
        String nomeBaralho,
        String nomeJogador,
        GameCard carta,
        int saldoAnterior,
        int saldoPosterior,
        String destino) {
}
