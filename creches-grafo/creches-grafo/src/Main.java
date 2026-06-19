import estruturas.ListaEncadeada;
import estruturas.No;
import modelo.Conexao;
import modelo.Creche;
import modelo.Grafo;

import java.io.IOException;
import java.util.Scanner;


public class Main {

    private static final String ARQUIVO_GRAFO = "data/grafo.txt";

    public static void main(String[] args) {
        Grafo grafo = new Grafo();
        Scanner scanner = new Scanner(System.in);

        try {
            grafo.lerDeArquivo(ARQUIVO_GRAFO);
            System.out.println("Grafo carregado com sucesso! Total de creches: " + grafo.getQuantidadeCreches());
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo '" + ARQUIVO_GRAFO + "': " + e.getMessage());
            return;
        }

        int opcao;
        do {
            exibirMenu();
            opcao = lerInteiro(scanner);

            switch (opcao) {
                case 1:
                    opcaoConexoesPorCreche(grafo);
                    break;
                case 2:
                    opcaoListarConexoesOrdenadas(grafo, scanner);
                    break;
                case 3:
                    opcaoDistanciaEntreCreches(grafo, scanner);
                    break;
                case 4:
                    opcaoIncluirConexao(grafo, scanner);
                    break;
                case 5:
                    grafo.imprimirMatrizAdjacencia();
                    break;
                case 6:
                    listarTodasAsCreches(grafo);
                    break;
                case 0:
                    System.out.println("Encerrando o sistema. Ate logo!");
                    break;
                default:
                    System.out.println("Opcao invalida. Tente novamente.");
            }
            System.out.println();
        } while (opcao != 0);

        scanner.close();
    }

    private static void exibirMenu() {
        System.out.println("=========================================");
        System.out.println(" SISTEMA DE GESTAO DO GRAFO DE CRECHES");
        System.out.println("=========================================");
        System.out.println("1 - Numero de conexoes de cada creche");
        System.out.println("2 - Listar conexoes de uma creche (ordem crescente de distancia)");
        System.out.println("3 - Distancia entre duas creches");
        System.out.println("4 - Incluir nova conexao entre creches");
        System.out.println("5 - Exibir matriz de adjacencias");
        System.out.println("6 - Listar todas as creches cadastradas");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opcao: ");
    }


    private static void opcaoConexoesPorCreche(Grafo grafo) {
        System.out.println("\n--- Numero de conexoes por creche ---");
        grafo.imprimirConexoesDeTodasCreches();
    }


    private static void opcaoListarConexoesOrdenadas(Grafo grafo, Scanner scanner) {
        System.out.print("Digite o nome da creche: ");
        String nome = scanner.nextLine().trim();

        if (grafo.buscarCreche(nome) == null) {
            System.out.println("Creche '" + nome + "' nao encontrada.");
            return;
        }

        ListaEncadeada<Conexao> ordenada = grafo.listarConexoesOrdenadas(nome);

        if (ordenada.estaVazia()) {
            System.out.println("A creche '" + nome + "' nao possui conexoes.");
            return;
        }

        System.out.println("\nConexoes de '" + nome + "' em ordem crescente de distancia:");
        No<Conexao> atual = ordenada.getInicio();
        int posicao = 1;
        while (atual != null) {
            System.out.println(posicao + ". " + atual.getDado().getDestino().getNome()
                    + " - " + atual.getDado().getDistancia() + " km");
            atual = atual.getProximo();
            posicao++;
        }
    }


    private static void opcaoDistanciaEntreCreches(Grafo grafo, Scanner scanner) {
        System.out.print("Digite o nome da primeira creche: ");
        String nomeA = scanner.nextLine().trim();
        System.out.print("Digite o nome da segunda creche: ");
        String nomeB = scanner.nextLine().trim();

        if (grafo.buscarCreche(nomeA) == null || grafo.buscarCreche(nomeB) == null) {
            System.out.println("Uma ou ambas as creches informadas nao foram encontradas.");
            return;
        }

        double distancia = grafo.obterDistancia(nomeA, nomeB);

        if (distancia < 0) {
            System.out.println("Nao existe conexao direta entre '" + nomeA + "' e '" + nomeB + "'.");
        } else {
            System.out.println("Distancia entre '" + nomeA + "' e '" + nomeB + "': " + distancia + " km");
        }
    }


    private static void opcaoIncluirConexao(Grafo grafo, Scanner scanner) {
        System.out.print("Digite o nome da creche de origem (se nao existir, sera criada): ");
        String origem = scanner.nextLine().trim();
        System.out.print("Digite o nome da creche de destino (se nao existir, sera criada): ");
        String destino = scanner.nextLine().trim();
        System.out.print("Digite a distancia entre elas (em km): ");
        double distancia = lerDouble(scanner);

        boolean sucesso = grafo.adicionarConexao(origem, destino, distancia);

        if (sucesso) {
            System.out.println("Conexao entre '" + origem + "' e '" + destino + "' incluida com sucesso!");
        } else {
            System.out.println("Nao foi possivel incluir a conexao (verifique se ela ja existe).");
        }
    }

    private static void listarTodasAsCreches(Grafo grafo) {
        System.out.println("\n--- Creches cadastradas ---");
        No<Creche> atual = grafo.getCreches().getInicio();
        int indice = 1;
        while (atual != null) {
            System.out.println(indice + ". " + atual.getDado().getNome());
            atual = atual.getProximo();
            indice++;
        }
    }


    private static int lerInteiro(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Entrada invalida. Digite um numero: ");
            scanner.next();
        }
        int valor = scanner.nextInt();
        scanner.nextLine(); // descarta o restante da linha
        return valor;
    }

    private static double lerDouble(Scanner scanner) {
        while (!scanner.hasNextDouble()) {
            String entrada = scanner.next().replace(",", ".");
            try {
                return Double.parseDouble(entrada);
            } catch (NumberFormatException e) {
                System.out.print("Entrada invalida. Digite um numero (use ponto ou virgula): ");
            }
        }
        double valor = scanner.nextDouble();
        scanner.nextLine();
        return valor;
    }
}
