import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GerenciadorProvas {
    private final Path pastaDisciplinas = Paths.get("disciplinas");
    private final Path pastaResultados = Paths.get("resultados");

    public void adicionarResposta(String disciplina, String respostas, String nomeAluno) throws IOException {
        String r = respostas.trim().toUpperCase();
        if (!r.matches("[VF]{10}")) {
            throw new IllegalArgumentException("As respostas devem conter exatamente 10 letras V ou F.");
        }
        Files.createDirectories(pastaDisciplinas);
        Path arq = pastaDisciplinas.resolve(disciplina.trim() + ".txt");
        String linha = r + "\t" + nomeAluno.trim() + System.lineSeparator();
        Files.writeString(arq, linha, StandardCharsets.UTF_8,
            StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public int corrigir(String respostas, String gabarito) {
        String r = respostas.trim().toUpperCase();
        String g = gabarito.trim().toUpperCase();
        if (r.length() != 10 || g.length() != 10) {
            throw new IllegalArgumentException("Respostas e gabarito devem ter 10 questoes.");
        }
        if (r.equals("VVVVVVVVVV") || r.equals("FFFFFFFFFF")) {
            return 0;
        }
        int pontos = 0;
        for (int i = 0; i < 10; i++) {
            if (r.charAt(i) == g.charAt(i)) pontos++;
        }
        return pontos;
    }

    public void gerarResultados(String disciplina, Path caminhoGabarito) throws IOException {
        Path arqDisc = pastaDisciplinas.resolve(disciplina.trim() + ".txt");
        if (!Files.exists(arqDisc)) {
            throw new IOException("Arquivo da disciplina nao encontrado: " + arqDisc);
        }
        String gabarito = Files.readAllLines(caminhoGabarito, StandardCharsets.UTF_8).get(0).trim();

        List<AlunoResultado> lista = new ArrayList<>();
        for (String linha : Files.readAllLines(arqDisc, StandardCharsets.UTF_8)) {
            if (linha.trim().isEmpty()) continue;
            String[] partes = linha.split("\t");
            String resp = partes[0].trim();
            String nome = partes[1].trim();
            lista.add(new AlunoResultado(nome, resp, corrigir(resp, gabarito)));
        }

        Files.createDirectories(pastaResultados);

        List<AlunoResultado> alfa = new ArrayList<>(lista);
        alfa.sort(Comparator.comparing(AlunoResultado::getNome, String.CASE_INSENSITIVE_ORDER));
        List<String> linhasAlfa = new ArrayList<>();
        for (AlunoResultado a : alfa) {
            linhasAlfa.add(a.getNome() + "\t" + a.getAcertos());
        }
        Files.write(pastaResultados.resolve(disciplina.trim() + "_alfabetico.txt"),
            linhasAlfa, StandardCharsets.UTF_8);

        List<AlunoResultado> porNota = new ArrayList<>(lista);
        porNota.sort(Comparator.comparingInt(AlunoResultado::getAcertos).reversed()
            .thenComparing(AlunoResultado::getNome, String.CASE_INSENSITIVE_ORDER));

        double soma = 0.0;
        List<String> linhasNota = new ArrayList<>();
        for (AlunoResultado a : porNota) {
            linhasNota.add(a.getNome() + "\t" + a.getAcertos());
            soma += a.getAcertos();
        }
        double media = porNota.isEmpty() ? 0.0 : soma / porNota.size();
        linhasNota.add(String.format("Media da turma: %.2f", media));
        Files.write(pastaResultados.resolve(disciplina.trim() + "_notas.txt"),
            linhasNota, StandardCharsets.UTF_8);
    }

    public String lerResultado(String disciplina, String sufixo) throws IOException {
        Path arq = pastaResultados.resolve(disciplina.trim() + "_" + sufixo + ".txt");
        return Files.readString(arq, StandardCharsets.UTF_8);
    }
}
