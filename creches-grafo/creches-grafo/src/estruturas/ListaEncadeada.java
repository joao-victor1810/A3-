package estruturas;


public class ListaEncadeada<T> {

    private No<T> inicio;
    private int tamanho;

    public ListaEncadeada() {
        this.inicio = null;
        this.tamanho = 0;
    }


    public void inserirFim(T dado) {
        No<T> novo = new No<>(dado);
        if (inicio == null) {
            inicio = novo;
        } else {
            No<T> atual = inicio;
            while (atual.getProximo() != null) {
                atual = atual.getProximo();
            }
            atual.setProximo(novo);
        }
        tamanho++;
    }


    public void inserirInicio(T dado) {
        No<T> novo = new No<>(dado);
        novo.setProximo(inicio);
        inicio = novo;
        tamanho++;
    }


    public No<T> getInicio() {
        return inicio;
    }


    public int getTamanho() {
        return tamanho;
    }


    public boolean estaVazia() {
        return inicio == null;
    }


    public T obterNaPosicao(int posicao) {
        if (posicao < 0 || posicao >= tamanho) {
            return null;
        }
        No<T> atual = inicio;
        int indice = 0;
        while (indice < posicao) {
            atual = atual.getProximo();
            indice++;
        }
        return atual.getDado();
    }
}
