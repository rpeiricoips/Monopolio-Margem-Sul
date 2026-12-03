package pt.poo.margemsul.modelo;

/** Casa de ação do tabuleiro que não pode ser comprada. */
public abstract class CasaAcao extends CasaTabuleiro {
    /** Cria uma casa de ação com um rótulo curto. */
    protected CasaAcao(String nome, String categoria) {
        super(nome, categoria);
    }
}
