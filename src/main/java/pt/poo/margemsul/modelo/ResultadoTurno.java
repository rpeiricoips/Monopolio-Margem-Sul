package pt.poo.margemsul.modelo;

/** Resultado de uma ação de lançamento, incluindo os dados e a mensagem gerada. */
public record ResultadoTurno(LancamentoDados dados, String mensagem) { }
