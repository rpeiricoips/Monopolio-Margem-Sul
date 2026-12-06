package pt.poo.margemsul.modelo;

/** Casa de ação do tabuleiro que não pode ser comprada. */
public abstract class ActionSpace extends BoardSpace {
    /** Cria uma casa de ação com um rótulo curto. */
    protected ActionSpace(String nome, String categoria) {
        super(nome, categoria);
    }
}
