public class AlunoResultado {
    private final String nome;
    private final String respostas;
    private final int acertos;

    public AlunoResultado(String nome, String respostas, int acertos) {
        this.nome = nome;
        this.respostas = respostas;
        this.acertos = acertos;
    }

    public String getNome() { return nome; }
    public String getRespostas() { return respostas; }
    public int getAcertos() { return acertos; }
}
