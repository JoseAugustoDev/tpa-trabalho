package org.colecoes.biblioteca.grafo;

import java.util.Comparator;
import java.util.Objects;

import org.colecoes.biblioteca.listaencadeada.ListaEncadeada;

public class Grafo<T> {
    private final ListaEncadeada<Vertice<T>> vertices;
    private float[][] adjacencias;
    private int quantidadeVertices;
    private final Comparator<T> comparador;

    public Grafo() {
        this(null);
    }

    public Grafo(Comparator<T> comparador) {
        this.comparador = comparador;
        vertices = new ListaEncadeada<>();
        adjacencias = new float[4][4];
    }

    public boolean adicionarVertice(T novoValor) {
        if (novoValor == null || indiceDoVertice(novoValor) != -1) {
            return false;
        }
        if (quantidadeVertices == adjacencias.length) {
            aumentarCapacidade();
        }
        vertices.adicionar(new Vertice<>(novoValor));
        quantidadeVertices++;
        return true;
    }

    public boolean adicionarAresta(T origem, T destino, float peso) {
        if (!Float.isFinite(peso) || peso == 0) {
            throw new IllegalArgumentException("O peso deve ser finito e diferente de zero.");
        }
        int a = indiceDoVertice(origem);
        int b = indiceDoVertice(destino);
        if (a == -1 || b == -1) {
            return false;
        }
        adjacencias[a][b] = adjacencias[b][a] = peso;
        return true;
    }

    public Vertice<T> pesquisarVertice(T valor) {
        int indice = indiceDoVertice(valor);
        return indice == -1 ? null : vertices.get(indice);
    }

    /** Consulta a matriz e retorna a conexão; null indica vértice ou aresta ausente. */
    public Aresta<T> pesquisarAresta(T origem, T destino) {
        int a = indiceDoVertice(origem);
        int b = indiceDoVertice(destino);
        if (a == -1 || b == -1 || !temAresta(a, b)) return null;
        return new Aresta<>(vertices.get(a), vertices.get(b), adjacencias[a][b]);
    }

    public int indiceDoVertice(T valor) {
        if (valor == null) return -1;
        int indice = 0;
        for (Vertice<T> vertice : vertices) {
            T armazenado = vertice.getValor();
            boolean iguais = comparador == null ? Objects.equals(armazenado, valor)
                    : comparador.compare(armazenado, valor) == 0;
            if (iguais) return indice;
            indice++;
        }
        return -1;
    }

    public int quantidadeVertices() {
        return quantidadeVertices;
    }

    public Vertice<T> getVertice(int indice) {
        validarIndice(indice);
        return vertices.get(indice);
    }

    public boolean temAresta(int origem, int destino) {
        validarIndice(origem);
        validarIndice(destino);
        return adjacencias[origem][destino] != 0;
    }

    public float getPesoAresta(int origem, int destino) {
        if (!temAresta(origem, destino)) {
            throw new IllegalArgumentException("Não existe aresta entre os vértices.");
        }
        return adjacencias[origem][destino];
    }

    private void validarIndice(int indice) {
        if (indice < 0 || indice >= quantidadeVertices) {
            throw new IndexOutOfBoundsException("Índice de vértice inválido: " + indice);
        }
    }

    private void aumentarCapacidade() {
        int capacidade = adjacencias.length * 2;
        float[][] novasAdjacencias = new float[capacidade][capacidade];
        for (int i = 0; i < quantidadeVertices; i++) {
            for (int j = 0; j < quantidadeVertices; j++) {
                novasAdjacencias[i][j] = adjacencias[i][j];
            }
        }
        adjacencias = novasAdjacencias;
    }

    /** BFS a partir da origem: visita somente os vértices alcançáveis. */
    public String caminharEmLargura(T origem) {
        int indice = indiceDoVertice(origem);
        if (indice == -1) return "[]";
        StringBuilder resultado = new StringBuilder("[");
        caminharEmLargura(indice, criarDistancias(), resultado);
        return resultado.append(']').toString();
    }

    /** Percorre também componentes desconectados, na ordem de cadastro. */
    public String caminharEmLargura() {
        int[] distancias = criarDistancias();
        StringBuilder resultado = new StringBuilder("[");
        for (int i = 0; i < quantidadeVertices; i++) {
            if (distancias[i] == -1) caminharEmLargura(i, distancias, resultado);
        }
        return resultado.append(']').toString();
    }

    public int[] distanciasEmLargura(T origem) {
        int[] distancias = criarDistancias();
        int indice = indiceDoVertice(origem);
        if (indice != -1) caminharEmLargura(indice, distancias, null);
        return distancias;
    }

    private int[] criarDistancias() {
        int[] distancias = new int[quantidadeVertices];
        for (int i = 0; i < quantidadeVertices; i++) distancias[i] = -1;
        return distancias;
    }

    private void caminharEmLargura(int origem, int[] distancias, StringBuilder resultado) {
        ListaEncadeada<Integer> fila = new ListaEncadeada<>();
        fila.adicionar(origem);
        distancias[origem] = 0;
        while (!fila.estaVazia()) {
            int atual = fila.removerPrimeiro();
            if (resultado != null) {
                if (resultado.length() > 1) resultado.append(", ");
                resultado.append(vertices.get(atual).getValor());
            }
            for (int vizinho = 0; vizinho < quantidadeVertices; vizinho++) {
                if (adjacencias[atual][vizinho] != 0 && distancias[vizinho] == -1) {
                    distancias[vizinho] = distancias[atual] + 1;
                    fila.adicionar(vizinho);
                }
            }
        }
    }

    @Override
    public String toString() {
        return caminharEmLargura();
    }
}
