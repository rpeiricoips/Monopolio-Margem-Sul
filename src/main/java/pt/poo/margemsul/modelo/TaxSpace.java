package pt.poo.margemsul.modelo;

/** Casa que cobra uma taxa municipal ou turística. */
public final class TaxSpace extends ActionSpace {
    private final int valor;

    /** Cria uma casa de taxa com o valor base em euros. */
    public TaxSpace(String nome, int valor) {
        super(nome, "Taxa");
        if (valor < 0) throw new IllegalArgumentException("A taxa não pode ser negativa.");
        this.valor = valor;
    }

    /** @return valor base da taxa */
    public int valor() { return valor; }

    @Override
    public void resolver(GameSession jogo, Player jogador) {
        jogo.cobrar(jogador, jogo.dificuldade().ajustarEncargo(valor), null, nome());
    }
}
