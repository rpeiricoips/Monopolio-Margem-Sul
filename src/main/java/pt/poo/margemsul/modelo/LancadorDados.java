package pt.poo.margemsul.modelo;

import java.util.concurrent.ThreadLocalRandom;

/** Lança dois dados equilibrados de seis faces. */
public final class LancadorDados {
    /** Lança os dois dados. */
    public LancamentoDados lancar() {
        return new LancamentoDados(lancarUm(), lancarUm());
    }

    private int lancarUm() { return ThreadLocalRandom.current().nextInt(1, 7); }
}
