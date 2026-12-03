package pt.poo.margemsul.modelo;

/** Resultado imutável do lançamento dos dois dados. */
public record LancamentoDados(int primeiroDado, int segundoDado) {
    /** @return soma dos dados */
    public int somaDados() { return primeiroDado + segundoDado; }
}
