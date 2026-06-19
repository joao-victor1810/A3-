package modelo;

import estruturas.ListaEncadeada;

/**
 * Representa uma creche (vertice do grafo).
 *
 * Cada creche guarda:
 *  - seu nome (identificador);
 *  - o indice correspondente na matriz estatica de adjacencias;
 *  - uma lista simplesmente encadeada (propria, sem estruturas nativas)
 *    contendo as conexoes (Creche destino + distancia) que partem dela.
 */
public class Creche {

    private String nome;
    private int indice; // posicao desta creche na matriz de adjacencias
    private ListaEncadeada<Conexao> conexoes;

    public Creche(String nome, int indice) {
        this.nome = nome;
        this.indice = indice;
        this.conexoes = new ListaEncadeada<>();
    }

    public String getNome() {
        return nome;
    }

    public int getIndice() {
        return indice;
    }

    public ListaEncadeada<Conexao> getConexoes() {
        return conexoes;
    }

    public void adicionarConexao(Creche destino, double distancia) {
        conexoes.inserirFim(new Conexao(destino, distancia));
    }

    @Override
    public String toString() {
        return nome;
    }
}
