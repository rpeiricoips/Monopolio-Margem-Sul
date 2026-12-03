package pt.poo.margemsul.modelo;

/** Carta que cobra um valor por cada propriedade que o jogador possui. */
public final class CartaEncargoPropriedade extends CartaJogo {
    private final int taxaPorPropriedade;

    /** Cria uma carta com um encargo por propriedade. */
    public CartaEncargoPropriedade(String descricao, int taxaPorPropriedade) {
        super(descricao);
        if (taxaPorPropriedade < 0) throw new IllegalArgumentException("O encargo não pode ser negativo.");
        this.taxaPorPropriedade = taxaPorPropriedade;
    }

    @Override
    public void aplicar(SessaoJogo jogo, Jogador jogador) {
        int valor = jogo.dificuldade().ajustarEncargo(taxaPorPropriedade * jogador.propriedades().size());
        jogo.cobrar(jogador, valor, null, descricao());
    }
}
