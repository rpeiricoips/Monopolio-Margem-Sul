package pt.poo.margemsul.modelo;

/** Grupos de propriedades que podem ser completados e desenvolvidos. */
public enum GrupoPropriedade {
    ALMADA("Almada", "#D7B8A6"),
    PRAIAS("Praias", "#89CFF0"),
    SEIXAL("Seixal", "#E88AA8"),
    BARREIRO_MOITA("Barreiro e Moita", "#F39A54"),
    MONTIJO("Montijo e Alcochete", "#E8D35B"),
    SESIMBRA("Sesimbra e Azeitão", "#8AC17D"),
    PALMELA_SETUBAL("Palmela e Setúbal", "#6799D2"),
    TRANSPORTES("Transportes", "#707A89");

    private final String nomeApresentacao;
    private final String cor;

    GrupoPropriedade(String nomeApresentacao, String cor) {
        this.nomeApresentacao = nomeApresentacao;
        this.cor = cor;
    }

    /** @return nome do grupo */
    public String nomeApresentacao() { return nomeApresentacao; }

    /** @return cor hexadecimal usada no tabuleiro */
    public String cor() { return cor; }
}
