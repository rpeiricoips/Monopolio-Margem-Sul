package pt.poo.margemsul.modelo;

/** Casa que pode ser comprada, cobrar renda e receber melhorias. */
public final class CasaPropriedade extends CasaTabuleiro {
    private final GrupoPropriedade grupo;
    private final int precoCompra;
    private final int rendaBase;
    private final int custoMelhoria;
    private Jogador proprietario;
    private int nivel;

    /** Cria uma propriedade ou terminal comprável. */
    public CasaPropriedade(String nome, GrupoPropriedade grupo, int precoCompra, int rendaBase, int custoMelhoria) {
        super(nome, grupo == GrupoPropriedade.TRANSPORTES ? "Transporte" : grupo.nomeApresentacao());
        if (precoCompra <= 0 || rendaBase < 0 || custoMelhoria < 0) {
            throw new IllegalArgumentException("Os valores de uma propriedade têm de ser válidos.");
        }
        this.grupo = grupo;
        this.precoCompra = precoCompra;
        this.rendaBase = rendaBase;
        this.custoMelhoria = custoMelhoria;
    }

    /** @return grupo da propriedade */
    public GrupoPropriedade grupo() { return grupo; }

    /** @return preço de compra */
    public int precoCompra() { return precoCompra; }

    /** @return renda sem melhorias nem multiplicadores */
    public int rendaBase() { return rendaBase; }

    /** @return custo de cada melhoria */
    public int custoMelhoria() { return custoMelhoria; }

    /** @return proprietário ou null se a propriedade ainda pertence ao banco */
    public Jogador proprietario() { return proprietario; }

    /** @return número de melhorias, entre zero e três */
    public int nivel() { return nivel; }

    /** Compra a propriedade para um jogador; a validação económica é feita pelo jogo. */
    void definirProprietario(Jogador proprietario) { this.proprietario = proprietario; }

    /** Acrescenta um nível de desenvolvimento. */
    void adicionarMelhoria() {
        if (nivel >= 3) throw new IllegalStateException("A propriedade já atingiu o máximo de melhorias.");
        nivel++;
    }

    /** Devolve a casa ao banco quando um proprietário vai à falência. */
    void devolverAoBanco() {
        proprietario = null;
        nivel = 0;
    }

    /** Calcula a renda aplicando conjunto completo, melhorias e dificuldade. */
    public int renda(NivelDificuldade dificuldade, boolean grupoCompleto) {
        double fatorGrupo = grupoCompleto && grupo != GrupoPropriedade.TRANSPORTES ? 2.0 : 1.0;
        double fatorMelhoria = 1.0 + (0.65 * nivel);
        return (int) Math.round(rendaBase * fatorGrupo * fatorMelhoria * dificuldade.multiplicadorRenda());
    }

    @Override
    public void resolver(SessaoJogo jogo, Jogador jogador) {
        if (proprietario == null) {
            jogo.definirPropriedadePendente(this);
            jogo.adicionarMensagem(jogador.nome() + " encontrou " + nome() + ", disponível por " + precoCompra + " €.");
        } else if (proprietario != jogador && !proprietario.estaFalido()) {
            int renda = renda(jogo.dificuldade(), jogo.possuiGrupoCompleto(proprietario, grupo));
            jogo.cobrar(jogador, renda, proprietario, "renda de " + nome());
        } else {
            jogo.adicionarMensagem(jogador.nome() + " chegou à sua propriedade " + nome() + ".");
        }
    }
}
