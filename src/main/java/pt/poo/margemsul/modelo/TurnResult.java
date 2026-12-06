package pt.poo.margemsul.modelo;

/** Resultado de uma ação de lançamento, incluindo os dados e a mensagem gerada. */
public record TurnResult(DiceRoll dados, String mensagem) { }
