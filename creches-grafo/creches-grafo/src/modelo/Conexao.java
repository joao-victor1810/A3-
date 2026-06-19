package modelo;

/**
 * Representa uma conexao (aresta) do grafo: a creche de destino e a
 * distancia (em Km) entre ela e a creche de origem que guarda esta conexao.
 *
 * Cada Creche mantem uma ListaEncadeada<Conexao> com as suas conexoes.
 */
public class Conexao {

    private Creche destino;
    private double distancia;

    public Conexao(Creche destino, double distancia) {
        this.destino = destino;
        this.distancia = distancia;
    }

    public Creche getDestino() {
        return destino;
    }

    public double getDistancia() {
        return distancia;
    }

    @Override
    public String toString() {
        return destino.getNome() + " (" + distancia + " km)";
    }
}
