package org.colecoes.biblioteca.grafo;

import java.util.Objects;

public class Aresta<T> {
    private final Vertice<T> origem;
    private final Vertice<T> destino;
    private final float peso;

    public Aresta(Vertice<T> origem, Vertice<T> destino, float peso) {
        this.origem = Objects.requireNonNull(origem, "A origem não pode ser nula.");
        this.destino = Objects.requireNonNull(destino, "O destino não pode ser nulo.");
        this.peso = peso;
    }

    public Vertice<T> getOrigem() {
        return origem;
    }

    public Vertice<T> getDestino() {
        return destino;
    }

    public float getPeso() {
        return peso;
    }

    @Override
    public String toString() {
        return origem + " <-> " + destino + " (peso: " + peso + ")";
    }
}
