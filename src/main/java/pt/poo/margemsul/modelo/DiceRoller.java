package pt.poo.margemsul.modelo;

import java.util.concurrent.ThreadLocalRandom;

/** Lança dois dados equilibrados de seis faces. */
public final class DiceRoller {
    /** Lança os dois dados. */
    public DiceRoll lancar() {
        return new DiceRoll(lancarUm(), lancarUm());
    }

    private int lancarUm() { return ThreadLocalRandom.current().nextInt(1, 7); }
}
