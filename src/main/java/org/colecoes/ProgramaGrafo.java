package org.colecoes;

import java.util.Scanner;

import org.colecoes.src.grafo.ComponentesConexas;
import org.colecoes.src.grafo.Grafo;

public class ProgramaGrafo {
    private final Scanner scanner;
    private final Grafo<String> grafo;

    public ProgramaGrafo(Scanner scanner) {
        this.scanner = scanner;
        grafo = new Grafo<>();
    }

    public void executar() {
        System.out.println("Grafo não direcionado criado. Identifique os vértices por texto (ex.: A, B, C).");
        while (true) {
            exibirMenu();
            if (!scanner.hasNextLine()) return;
            String opcao = scanner.nextLine().trim();
            switch (opcao) {
                case "1" -> adicionarVertice();
                case "2" -> adicionarAresta();
                case "3" -> listarConexoes();
                case "4" -> consultarVizinhos();
                case "5" -> caminharEmLargura();
                case "6" -> System.out.println("Grupos conectados: " + ComponentesConexas.agrupar(grafo));
                case "7" -> exibirMatrizAdjacencia();
                case "0" -> {
                    System.out.println("Quantidade atual de vértices: " + grafo.quantidadeVertices());
                    return;
                }
                default -> System.out.println("Opção inválida. Tente novamente.");
            }
        }
    }

    private void exibirMenu() {
        System.out.println("Escolha uma opção do grafo:");
        System.out.println("1 - Adicionar vértice (nó)");
        System.out.println("2 - Adicionar ou atualizar aresta");
        System.out.println("3 - Listar vértices, conexões e pesos");
        System.out.println("4 - Consultar vizinhos de um vértice");
        System.out.println("5 - Caminhamento em largura (BFS)");
        System.out.println("6 - Mostrar grupos conectados");
        System.out.println("7 - Mostrar matriz de adjacência");
        System.out.println("0 - Sair");
    }

    private void adicionarVertice() {
        System.out.println("Digite o identificador do vértice:");
        String valor = scanner.nextLine().trim();
        if (valor.isEmpty()) {
            System.out.println("O identificador não pode ser vazio.");
        } else if (grafo.adicionarVertice(valor)) {
            System.out.println("Vértice adicionado: " + valor);
        } else {
            System.out.println("Já existe um vértice com esse identificador.");
        }
    }

    private void adicionarAresta() {
        System.out.println("Digite o identificador do vértice de origem:");
        String origem = scanner.nextLine().trim();
        System.out.println("Digite o identificador do vértice de destino:");
        String destino = scanner.nextLine().trim();
        System.out.println("Digite o peso da conexão, diferente de zero (ex.: 10 ou 2,5):");
        String entradaPeso = scanner.nextLine().trim();
        try {
            float peso = Float.parseFloat(entradaPeso.replace(',', '.'));
            if (grafo.adicionarAresta(origem, destino, peso)) {
                System.out.println("Conexão criada ou atualizada: " + grafo.pesquisarAresta(origem, destino));
            } else {
                System.out.println("Origem ou destino não encontrado. Cadastre os dois vértices antes de criar a aresta.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Peso inválido. Digite um número (ex.: 2,5).");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void listarConexoes() {
        if (grafo.quantidadeVertices() == 0) {
            System.out.println("O grafo está vazio.");
            return;
        }
        for (int i = 0; i < grafo.quantidadeVertices(); i++) {
            exibirVizinhos(i);
        }
    }

    private void exibirMatrizAdjacencia() {
        int n = grafo.quantidadeVertices();
        if (n == 0) {
            System.out.println("O grafo está vazio.");
            return;
        }
        int largura = 1;
        for (int i = 0; i < n; i++) {
            largura = Math.max(largura, grafo.getVertice(i).getValor().length());
            for (int j = 0; j < n; j++) {
                largura = Math.max(largura, pesoComoTexto(i, j).length());
            }
        }
        String formato = "%" + (largura + 2) + "s";
        System.out.println("Matriz de adjacência (0 = sem conexão):");
        System.out.printf(formato, "");
        for (int i = 0; i < n; i++) System.out.printf(formato, grafo.getVertice(i).getValor());
        System.out.println();
        for (int i = 0; i < n; i++) {
            System.out.printf(formato, grafo.getVertice(i).getValor());
            for (int j = 0; j < n; j++) System.out.printf(formato, pesoComoTexto(i, j));
            System.out.println();
        }
    }

    private String pesoComoTexto(int origem, int destino) {
        return grafo.temAresta(origem, destino)
                ? Float.toString(grafo.getPesoAresta(origem, destino)) : "0";
    }

    private void consultarVizinhos() {
        System.out.println("Digite o identificador do vértice a consultar:");
        String valor = scanner.nextLine().trim();
        for (int i = 0; i < grafo.quantidadeVertices(); i++) {
            if (grafo.getVertice(i).getValor().equals(valor)) {
                exibirVizinhos(i);
                return;
            }
        }
        System.out.println("Vértice não encontrado.");
    }

    private void exibirVizinhos(int indice) {
        System.out.println("Conexões de " + grafo.getVertice(indice).getValor() + ":");
        boolean temVizinho = false;
        for (int vizinho = 0; vizinho < grafo.quantidadeVertices(); vizinho++) {
            if (grafo.temAresta(indice, vizinho)) {
                System.out.println("  -> " + grafo.getVertice(vizinho).getValor()
                        + " (peso: " + grafo.getPesoAresta(indice, vizinho) + ")");
                temVizinho = true;
            }
        }
        if (!temVizinho) System.out.println("  Sem conexões (vértice isolado).");
    }

    private void caminharEmLargura() {
        System.out.println("Digite a origem da BFS ou pressione Enter para percorrer todo o grafo:");
        String origem = scanner.nextLine().trim();
        if (origem.isEmpty()) {
            System.out.println("BFS: " + grafo.caminharEmLargura());
        } else if (grafo.pesquisarVertice(origem) == null) {
            System.out.println("Vértice não encontrado.");
        } else {
            System.out.println("BFS: " + grafo.caminharEmLargura(origem));
        }
    }
}
