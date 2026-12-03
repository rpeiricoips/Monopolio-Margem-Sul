package pt.poo.margemsul.modelo;

/** Carta abstrata; cada subtipo implementa um efeito diferente no jogo. */
public abstract class CartaJogo {
    private final String descricao;

    /** Cria uma carta com o texto que será mostrado ao jogador. */
    protected CartaJogo(String descricao) { this.descricao = descricao; }

    /** @return texto da carta */
    public final String descricao() { return descricao; }

    /** Aplica o efeito da carta à sessão e ao jogador. */
    public abstract void aplicar(SessaoJogo jogo, Jogador jogador);
}
