package modelo;

import estruturas.ListaEncadeada;
import estruturas.No;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Representa o grafo de creches.
 *
 * Restricoes tecnicas atendidas:
 *  - As conexoes (existencia de aresta) sao armazenadas em uma MATRIZ
 *    ESTATICA de adjacencias, com valores 0 (nao conectado) e 1 (conectado).
 *  - As creches e as distancias sao armazenadas em LISTA SIMPLESMENTE
 *    ENCADEADA (classe propria ListaEncadeada / No), sem uso de
 *    estruturas nativas do Java (ArrayList, HashMap, LinkedList, etc.).
 *
 * A matriz de adjacencias e usada apenas para responder rapidamente
 * "existe conexao entre A e B?" (0/1). Os DADOS da conexao (para qual
 * creche e qual a distancia) ficam na lista encadeada de cada creche.
 */
public class Grafo {

    public static final int MAX_CRECHES = 100; // tamanho fixo da matriz estatica

    private int[][] matrizAdjacencia; // matriz estatica de adjacencias (0/1)
    private ListaEncadeada<Creche> creches; // lista encadeada de creches (vertices)
    private int quantidadeCreches;

    public Grafo() {
        this.matrizAdjacencia = new int[MAX_CRECHES][MAX_CRECHES];
        this.creches = new ListaEncadeada<>();
        this.quantidadeCreches = 0;
    }

    // ---------------------------------------------------------------
    // Leitura do arquivo .txt com os dados do grafo
    // ---------------------------------------------------------------

    /**
     * Le os dados do grafo (vertices e arestas com distancias) a partir
     * de um arquivo .txt no formato:
     *
     * VERTICES
     * NomeCreche1
     * NomeCreche2
     * ...
     * FIM_VERTICES
     *
     * ARESTAS
     * CrecheA;CrecheB;distancia
     * ...
     * FIM_ARESTAS
     *
     * Linhas iniciadas com '#' sao tratadas como comentario e ignoradas.
     */
    public void lerDeArquivo(String caminhoArquivo) throws IOException {
        try (BufferedReader leitor = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;
            String secaoAtual = "";

            while ((linha = leitor.readLine()) != null) {
                linha = linha.trim();

                if (linha.isEmpty() || linha.startsWith("#")) {
                    continue;
                }

                if (linha.equalsIgnoreCase("VERTICES")) {
                    secaoAtual = "VERTICES";
                    continue;
                }
                if (linha.equalsIgnoreCase("FIM_VERTICES")) {
                    secaoAtual = "";
                    continue;
                }
                if (linha.equalsIgnoreCase("ARESTAS")) {
                    secaoAtual = "ARESTAS";
                    continue;
                }
                if (linha.equalsIgnoreCase("FIM_ARESTAS")) {
                    secaoAtual = "";
                    continue;
                }

                if (secaoAtual.equals("VERTICES")) {
                    adicionarCreche(linha);
                } else if (secaoAtual.equals("ARESTAS")) {
                    String[] partes = linha.split(";");
                    if (partes.length == 3) {
                        String origem = partes[0].trim();
                        String destino = partes[1].trim();
                        double distancia = Double.parseDouble(partes[2].trim().replace(",", "."));
                        adicionarConexao(origem, destino, distancia);
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------
    // Construcao do grafo
    // ---------------------------------------------------------------

    /** Adiciona uma nova creche (vertice) ao grafo, se ainda nao existir. */
    public Creche adicionarCreche(String nome) {
        Creche existente = buscarCreche(nome);
        if (existente != null) {
            return existente;
        }
        if (quantidadeCreches >= MAX_CRECHES) {
            System.out.println("Capacidade maxima de creches (" + MAX_CRECHES + ") atingida.");
            return null;
        }
        Creche nova = new Creche(nome, quantidadeCreches);
        creches.inserirFim(nova);
        quantidadeCreches++;
        return nova;
    }

    /**
     * Adiciona uma conexao (aresta) nao-direcionada entre duas creches,
     * com a distancia informada. Atualiza a matriz estatica de adjacencias
     * (marca 1 nas duas direcoes) e adiciona o respectivo registro
     * (creche destino + distancia) na lista encadeada de cada uma das
     * creches envolvidas.
     *
     * Esta e a funcionalidade "Incluir novas conexoes entre creches".
     */
    public boolean adicionarConexao(String nomeOrigem, String nomeDestino, double distancia) {
        Creche origem = adicionarCreche(nomeOrigem);
        Creche destino = adicionarCreche(nomeDestino);

        if (origem == null || destino == null) {
            return false;
        }

        if (existeConexao(origem.getIndice(), destino.getIndice())) {
            System.out.println("Conexao entre " + nomeOrigem + " e " + nomeDestino + " ja existe.");
            return false;
        }

        // Atualiza a matriz estatica de adjacencias (grafo nao-direcionado)
        matrizAdjacencia[origem.getIndice()][destino.getIndice()] = 1;
        matrizAdjacencia[destino.getIndice()][origem.getIndice()] = 1;

        // Atualiza a lista encadeada de conexoes de cada creche envolvida
        origem.adicionarConexao(destino, distancia);
        destino.adicionarConexao(origem, distancia);

        return true;
    }

    private boolean existeConexao(int indiceA, int indiceB) {
        return matrizAdjacencia[indiceA][indiceB] == 1;
    }

    // ---------------------------------------------------------------
    // Busca auxiliar
    // ---------------------------------------------------------------

    /** Busca uma creche pelo nome (case-insensitive). Retorna null se nao encontrada. */
    public Creche buscarCreche(String nome) {
        No<Creche> atual = creches.getInicio();
        while (atual != null) {
            if (atual.getDado().getNome().equalsIgnoreCase(nome)) {
                return atual.getDado();
            }
            atual = atual.getProximo();
        }
        return null;
    }

    public ListaEncadeada<Creche> getCreches() {
        return creches;
    }

    public int getQuantidadeCreches() {
        return quantidadeCreches;
    }

    // ---------------------------------------------------------------
    // Funcionalidade: numero de conexoes possiveis partindo de cada creche
    // ---------------------------------------------------------------

    /** Retorna o numero de conexoes (grau) de uma creche especifica. */
    public int contarConexoes(String nomeCreche) {
        Creche creche = buscarCreche(nomeCreche);
        if (creche == null) {
            return -1;
        }
        return creche.getConexoes().getTamanho();
    }

    /** Imprime o numero de conexoes de TODAS as creches cadastradas. */
    public void imprimirConexoesDeTodasCreches() {
        No<Creche> atual = creches.getInicio();
        while (atual != null) {
            Creche c = atual.getDado();
            System.out.println(c.getNome() + ": " + c.getConexoes().getTamanho() + " conexao(oes)");
            atual = atual.getProximo();
        }
    }

    // ---------------------------------------------------------------
    // Funcionalidade: listar conexoes de uma creche em ordem crescente
    // de distancia
    // ---------------------------------------------------------------

    /**
     * Retorna uma nova lista encadeada com as conexoes da creche informada,
     * ordenadas em ordem crescente de distancia (ordenacao por insercao,
     * sem usar Collections.sort ou qualquer utilitario nativo de ordenacao).
     */
    public ListaEncadeada<Conexao> listarConexoesOrdenadas(String nomeCreche) {
        Creche creche = buscarCreche(nomeCreche);
        ListaEncadeada<Conexao> ordenada = new ListaEncadeada<>();

        if (creche == null) {
            return ordenada;
        }

        No<Conexao> atual = creche.getConexoes().getInicio();
        while (atual != null) {
            inserirOrdenadoPorDistancia(ordenada, atual.getDado());
            atual = atual.getProximo();
        }
        return ordenada;
    }

    /** Insere uma conexao na lista mantendo a ordem crescente de distancia. */
    private void inserirOrdenadoPorDistancia(ListaEncadeada<Conexao> lista, Conexao novaConexao) {
        if (lista.estaVazia() || novaConexao.getDistancia() <= lista.getInicio().getDado().getDistancia()) {
            lista.inserirInicio(novaConexao);
            return;
        }

        No<Conexao> atual = lista.getInicio();
        while (atual.getProximo() != null
                && atual.getProximo().getDado().getDistancia() < novaConexao.getDistancia()) {
            atual = atual.getProximo();
        }

        No<Conexao> novoNo = new No<>(novaConexao);
        novoNo.setProximo(atual.getProximo());
        atual.setProximo(novoNo);
    }

    // ---------------------------------------------------------------
    // Funcionalidade: distancia entre duas creches informadas
    // ---------------------------------------------------------------

    /**
     * Retorna a distancia direta entre duas creches, se a conexao existir.
     * Retorna -1 caso nao exista conexao direta entre elas (ou alguma das
     * creches nao exista).
     */
    public double obterDistancia(String nomeA, String nomeB) {
        Creche origem = buscarCreche(nomeA);
        Creche destino = buscarCreche(nomeB);

        if (origem == null || destino == null) {
            return -1;
        }

        if (!existeConexao(origem.getIndice(), destino.getIndice())) {
            return -1;
        }

        No<Conexao> atual = origem.getConexoes().getInicio();
        while (atual != null) {
            if (atual.getDado().getDestino().getNome().equalsIgnoreCase(nomeB)) {
                return atual.getDado().getDistancia();
            }
            atual = atual.getProximo();
        }
        return -1;
    }

    // ---------------------------------------------------------------
    // Utilitario: imprimir a matriz de adjacencias (apoio/depuracao)
    // ---------------------------------------------------------------

    public void imprimirMatrizAdjacencia() {
        No<Creche> linhaAtual = creches.getInicio();
        System.out.print("\t");
        No<Creche> cabecalho = creches.getInicio();
        while (cabecalho != null) {
            System.out.print(cabecalho.getDado().getNome().substring(0, Math.min(6, cabecalho.getDado().getNome().length())) + "\t");
            cabecalho = cabecalho.getProximo();
        }
        System.out.println();

        while (linhaAtual != null) {
            Creche c = linhaAtual.getDado();
            System.out.print(c.getNome().substring(0, Math.min(6, c.getNome().length())) + "\t");
            for (int j = 0; j < quantidadeCreches; j++) {
                System.out.print(matrizAdjacencia[c.getIndice()][j] + "\t");
            }
            System.out.println();
            linhaAtual = linhaAtual.getProximo();
        }
    }
}
