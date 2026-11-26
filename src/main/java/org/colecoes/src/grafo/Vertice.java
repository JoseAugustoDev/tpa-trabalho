package org.colecoes.src.grafo;


public class Vertice<T> {
    private final T valor;

    public Vertice(T valor) {
        this.valor = valor;
    }

    public T getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return String.valueOf(valor);
    }
}
