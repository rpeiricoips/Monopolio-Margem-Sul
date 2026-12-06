package pt.poo.margemsul.modelo;

/** Casa abstrata do tabuleiro; subclasses definem a resolução da respetiva casa. */
public abstract class BoardSpace {
    private final String nome;
    private final String categoria;

    /** Cria uma casa com nome e categoria para apresentação. */
    protected BoardSpace(String nome, String categoria) {
        this.nome = nome;
        this.categoria = categoria;
    }

    /** @return nome da casa */
    public final String nome() { return nome; }

    /** @return categoria apresentada na interface */
    public final String categoria() { return categoria; }

    /** Resolve a chegada de um jogador a esta casa. */
    public abstract void resolver(GameSession jogo, Player jogador);
}
