package pt.poo.margemsul.modelo;

/** Informação pronta para apresentar a carta e o efeito após a sua resolução. */
public record CartaRetirada(
        String nomeBaralho,
        String nomeJogador,
        CartaJogo carta,
        int saldoAnterior,
        int saldoPosterior,
        String destino) {
}
