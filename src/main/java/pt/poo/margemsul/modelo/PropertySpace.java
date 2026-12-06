package pt.poo.margemsul.modelo;

/** Casa que pode ser comprada, cobrar renda e receber melhorias. */
public final class PropertySpace extends BoardSpace {
    private final PropertyGroup grupo;
    private final int precoCompra;
    private final int rendaBase;
    private final int custoMelhoria;
    private Player proprietario;
    private int nivel;

    /** Cria uma propriedade ou terminal comprável. */
    public PropertySpace(String nome, PropertyGroup grupo, int precoCompra, int rendaBase, int custoMelhoria) {
        super(nome, grupo == PropertyGroup.TRANSPORTES ? "Transporte" : grupo.nomeApresentacao());
        if (precoCompra <= 0 || rendaBase < 0 || custoMelhoria < 0) {
            throw new IllegalArgumentException("Os valores de uma propriedade têm de ser válidos.");
        }
        this.grupo = grupo;
        this.precoCompra = precoCompra;
        this.rendaBase = rendaBase;
        this.custoMelhoria = custoMelhoria;
    }

    /** @return grupo da propriedade */
    public PropertyGroup grupo() { return grupo; }

    /** @return preço de compra */
    public int precoCompra() { return precoCompra; }

    /** @return renda sem melhorias nem multiplicadores */
    public int rendaBase() { return rendaBase; }

    /** @return custo de cada melhoria */
    public int custoMelhoria() { return custoMelhoria; }

    /** @return proprietário ou null se a propriedade ainda pertence ao banco */
    public Player proprietario() { return proprietario; }

    /** @return número de melhorias, entre zero e três */
    public int nivel() { return nivel; }

    /** Compra a propriedade para um jogador; a validação económica é feita pelo jogo. */
    void definirProprietario(Player proprietario) { this.proprietario = proprietario; }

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

    /** Calcula o valor recebido ao vender a propriedade ao banco durante uma dívida. */
    public int valorLiquidacao() {
        return (precoCompra + nivel * custoMelhoria) / 2;
    }

    /** Calcula a renda; os transportes seguem a tabela por quantidade de cartas detidas. */
    public int renda(DifficultyLevel dificuldade, boolean grupoCompleto) {
        if (grupo == PropertyGroup.TRANSPORTES) {
            int quantidade = Math.max(1, transportesDetidosPeloProprietario());
            return switch (quantidade) {
                case 2 -> 50;
                case 3 -> 100;
                case 4 -> 200;
                default -> 25;
            };
        }
        double fatorGrupo = grupoCompleto ? 2.0 : 1.0;
        double fatorMelhoria = 1.0 + (0.65 * nivel);
        return (int) Math.round(rendaBase * fatorGrupo * fatorMelhoria * dificuldade.multiplicadorRenda());
    }

    /** @return quantos transportes pertencem ao proprietário desta carta */
    public int transportesDetidosPeloProprietario() {
        if (grupo != PropertyGroup.TRANSPORTES || proprietario == null) return 0;
        return (int) proprietario.propriedades().stream()
                .filter(propriedade -> propriedade.grupo() == PropertyGroup.TRANSPORTES)
                .count();
    }

    @Override
    public void resolver(GameSession jogo, Player jogador) {
        if (proprietario == null) {
            jogo.definirPropriedadePendente(this);
            jogo.definirMensagemEstado(jogador.nome() + " encontrou " + nome() + ", disponível por " + precoCompra + " €.");
        } else if (proprietario != jogador && !proprietario.estaFalido()) {
            jogo.registarRendaPendente(this, jogador);
        } else {
            jogo.definirMensagemEstado(jogador.nome() + " chegou à sua propriedade " + nome() + ".");
        }
    }
}
