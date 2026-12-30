import java.io.IOException;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GerenciadorProvas gp = new GerenciadorProvas();

        while (true) {
            System.out.println("\n1 - Cadastrar respostas de disciplina");
            System.out.println("2 - Gerar resultado com gabarito");
            System.out.println("3 - Visualizar resultados na tela");
            System.out.println("0 - Sair");
            System.out.print("Opcao: ");

            if (!sc.hasNextLine()) break;
            String op = sc.nextLine().trim();
            if (op.equals("0")) break;

            try {
                if (op.equals("1")) {
                    System.out.print("Nome da disciplina: ");
                    String disc = sc.nextLine().trim();
                    while (true) {
                        System.out.print("Nome do aluno (vazio para encerrar): ");
                        if (!sc.hasNextLine()) break;
                        String nome = sc.nextLine().trim();
                        if (nome.isEmpty()) break;
                        System.out.print("10 respostas (V/F): ");
                        if (!sc.hasNextLine()) break;
                        String resp = sc.nextLine().trim();
                        gp.adicionarResposta(disc, resp, nome);
                    }
                    System.out.println("Arquivo da disciplina salvo.");
                } else if (op.equals("2")) {
                    System.out.print("Nome da disciplina: ");
                    String disc = sc.nextLine().trim();
                    System.out.print("Caminho do arquivo de gabarito: ");
                    String gab = sc.nextLine().trim();
                    gp.gerarResultados(disc, Paths.get(gab));
                    System.out.println("Resultados gerados com sucesso.");
                } else if (op.equals("3")) {
                    System.out.print("Nome da disciplina: ");
                    String disc = sc.nextLine().trim();
                    System.out.println("\n--- Ordem Alfabetica ---");
                    System.out.print(gp.lerResultado(disc, "alfabetico"));
                    System.out.println("\n--- Ordem de Notas ---");
                    System.out.print(gp.lerResultado(disc, "notas"));
                }
            } catch (IOException | IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }
}
