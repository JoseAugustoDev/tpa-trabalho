package org.colecoes.biblioteca.grafo;

import org.colecoes.biblioteca.listaencadeada.ListaEncadeada;

public class ComponentesConexas {
    private final int[] pais;
    private final int[] ranks;

    private ComponentesConexas(int quantidade) {
        pais = new int[quantidade];
        ranks = new int[quantidade];
        for (int i = 0; i < quantidade; i++) pais[i] = i;
    }

    private int encontrar(int vertice) {
        if (pais[vertice] != vertice) pais[vertice] = encontrar(pais[vertice]);
        return pais[vertice];
    }

    private void unir(int a, int b) {
        int raizA = encontrar(a), raizB = encontrar(b);
        if (raizA == raizB) return;
        if (ranks[raizA] < ranks[raizB]) pais[raizA] = raizB;
        else {
            pais[raizB] = raizA;
            if (ranks[raizA] == ranks[raizB]) ranks[raizA]++;
        }
    }

    /** Retorna grupos de valores conectados, incluindo vértices isolados. */
    public static <T> ListaEncadeada<ListaEncadeada<T>> agrupar(Grafo<T> grafo) {
        int n = grafo.quantidadeVertices();
        boolean[] participantes = new boolean[n];
        for (int i = 0; i < n; i++) participantes[i] = true;
        return agrupar(grafo, participantes);
    }

    /** Agrupa somente os índices habilitados, sem usar os demais como pontes. */
    @SuppressWarnings("unchecked")
    public static <T> ListaEncadeada<ListaEncadeada<T>> agrupar(Grafo<T> grafo, boolean[] participantes) {
        int n = grafo.quantidadeVertices();
        if (participantes == null || participantes.length != n) {
            throw new IllegalArgumentException("A seleção deve ter uma posição para cada vértice.");
        }
        ComponentesConexas componentes = new ComponentesConexas(n);
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (participantes[i] && participantes[j] && grafo.temAresta(i, j)) componentes.unir(i, j);
            }
        }
        ListaEncadeada<T>[] grupos = (ListaEncadeada<T>[]) new ListaEncadeada<?>[n];
        ListaEncadeada<ListaEncadeada<T>> resultado = new ListaEncadeada<>();
        for (int i = 0; i < n; i++) {
            if (!participantes[i]) continue;
            int raiz = componentes.encontrar(i);
            if (grupos[raiz] == null) {
                grupos[raiz] = new ListaEncadeada<>();
                resultado.adicionar(grupos[raiz]);
            }
            grupos[raiz].adicionar(grafo.getVertice(i).getValor());
        }
        return resultado;
    }
}
