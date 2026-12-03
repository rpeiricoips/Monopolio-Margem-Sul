package pt.poo.margemsul.modelo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/** Baralho embaralhado que volta a circular depois de cada compra. */
public final class BaralhoCartas {
    private final Deque<CartaJogo> cartas = new ArrayDeque<>();

    /** Cria um baralho não vazio e baralha as cartas. */
    public BaralhoCartas(Collection<CartaJogo> cartasIniciais) {
        if (cartasIniciais == null || cartasIniciais.isEmpty()) {
            throw new IllegalArgumentException("O baralho tem de conter cartas.");
        }
        List<CartaJogo> cartasBaralhadas = new ArrayList<>(cartasIniciais);
        Collections.shuffle(cartasBaralhadas);
        cartas.addAll(cartasBaralhadas);
    }

    /** Retira a carta do topo e coloca-a no fundo do baralho. */
    public CartaJogo retirarCarta() {
        CartaJogo carta = cartas.removeFirst();
        cartas.addLast(carta);
        return carta;
    }
}
