package pt.poo.margemsul.modelo;

/** Grupos de propriedades que podem ser completados e desenvolvidos. */
public enum GrupoPropriedade {
    ALMADA("Almada", "#D7B8A6"),
    SEIXAL("Seixal", "#E88AA8"),
    BARREIRO("Barreiro", "#F39A54"),
    MOITA("Moita", "#E8D35B"),
    MONTIJO("Montijo", "#8AC17D"),
    SETUBAL("Setúbal", "#6799D2"),
    PALMELA("Palmela", "#A993D5"),
    SESIMBRA("Sesimbra", "#405D9B"),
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
